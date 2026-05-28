package io.github.liaolinyuan.javainframcp.common.masking;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.config.McpMaskingProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Recursively masks sensitive data in Map, List, POJO, and JSON strings.
 */
@Slf4j
@Component
public class McpDataMasker {

    private final McpMaskingProperties maskingProperties;
    private final ObjectMapper objectMapper;
    private final Set<String> sensitiveFieldNames;

    public McpDataMasker(McpMaskingProperties maskingProperties, ObjectMapper objectMapper) {
        this.maskingProperties = maskingProperties;
        this.objectMapper = objectMapper;
        this.sensitiveFieldNames = new HashSet<>();
        if (maskingProperties.getSensitiveFields() != null) {
            for (String field : maskingProperties.getSensitiveFields()) {
                sensitiveFieldNames.add(field.toLowerCase());
            }
        }
    }

    /**
     * Mask sensitive data in the given object.
     * Supports Map, List, POJO, and String (JSON).
     */
    public Object mask(Object data) {
        if (!maskingProperties.isEnabled()) {
            return data;
        }
        if (data == null) {
            return null;
        }
        if (data instanceof Map) {
            return maskMap((Map<String, Object>) data);
        }
        if (data instanceof List) {
            return maskList((List<?>) data);
        }
        if (data instanceof String) {
            return maskString((String) data);
        }
        // For POJO, convert to Map and mask
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = objectMapper.convertValue(data, Map.class);
            return maskMap(map);
        } catch (Exception e) {
            return data;
        }
    }

    /**
     * Mask sensitive fields in a Map.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> maskMap(Map<String, Object> map) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (isSensitiveField(key)) {
                result.put(key, maskFieldValue(key, value));
            } else if (value instanceof Map) {
                result.put(key, maskMap((Map<String, Object>) value));
            } else if (value instanceof List) {
                result.put(key, maskList((List<?>) value));
            } else {
                result.put(key, value);
            }
        }
        return result;
    }

    /**
     * Mask sensitive data in a List.
     */
    public List<?> maskList(List<?> list) {
        List<Object> result = new ArrayList<>();
        for (Object item : list) {
            result.add(mask(item));
        }
        return result;
    }

    /**
     * Mask sensitive patterns in a string value.
     */
    public String maskString(String value) {
        if (value == null) {
            return null;
        }
        String result = value;
        result = McpMaskingUtils.PHONE_PATTERN.matcher(result)
                .replaceAll(m -> McpMaskingUtils.maskPhone(m.group()));
        result = McpMaskingUtils.EMAIL_PATTERN.matcher(result)
                .replaceAll(m -> McpMaskingUtils.maskEmail(m.group()));
        result = McpMaskingUtils.ID_CARD_PATTERN.matcher(result)
                .replaceAll(m -> McpMaskingUtils.maskIdCard(m.group()));
        return result;
    }

    private boolean isSensitiveField(String fieldName) {
        return sensitiveFieldNames.contains(fieldName.toLowerCase());
    }

    private Object maskFieldValue(String fieldName, Object value) {
        if (value == null) {
            return null;
        }
        String lowerName = fieldName.toLowerCase();
        String strValue = String.valueOf(value);

        if (lowerName.contains("phone") || lowerName.contains("mobile")) {
            return McpMaskingUtils.maskPhone(strValue);
        }
        if (lowerName.contains("email")) {
            return McpMaskingUtils.maskEmail(strValue);
        }
        if (lowerName.contains("id_card") || lowerName.contains("idcard")) {
            return McpMaskingUtils.maskIdCard(strValue);
        }
        if (lowerName.contains("credit_card") || lowerName.contains("creditcard") || lowerName.contains("card_number")) {
            return McpMaskingUtils.maskCreditCard(strValue);
        }
        // Default: fully mask
        return McpMaskingUtils.maskFully(strValue);
    }
}
