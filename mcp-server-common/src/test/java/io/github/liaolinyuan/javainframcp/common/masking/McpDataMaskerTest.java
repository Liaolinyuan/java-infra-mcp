package io.github.liaolinyuan.javainframcp.common.masking;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.config.McpMaskingProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

class McpDataMaskerTest {

    private McpDataMasker masker;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        McpMaskingProperties properties = new McpMaskingProperties();
        properties.setEnabled(true);
        properties.setSensitiveFields(Arrays.asList(
                "phone", "mobile", "email", "password", "secret",
                "token", "id_card", "credit_card"
        ));
        masker = new McpDataMasker(properties, objectMapper);
    }

    @Test
    void shouldMaskPhoneNumber() {
        String masked = McpMaskingUtils.maskPhone("13812345678");
        assertThat(masked).isEqualTo("138****5678");
    }

    @Test
    void shouldMaskEmail() {
        String masked = McpMaskingUtils.maskEmail("user@example.com");
        assertThat(masked).isEqualTo("us***@example.com");
    }

    @Test
    void shouldMaskIdCard() {
        String masked = McpMaskingUtils.maskIdCard("110101199001011234");
        assertThat(masked).isEqualTo("110101********1234");
    }

    @Test
    void shouldMaskCreditCard() {
        String masked = McpMaskingUtils.maskCreditCard("4111111111111111");
        assertThat(masked).isEqualTo("**** **** **** 1111");
    }

    @Test
    void shouldMaskFully() {
        String masked = McpMaskingUtils.maskFully("secretpassword");
        assertThat(masked).isEqualTo("******");
    }

    @Test
    void shouldMaskSensitiveFieldsInMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "John");
        data.put("phone", "13812345678");
        data.put("email", "john@example.com");
        data.put("password", "secret123");

        Map<String, Object> masked = masker.maskMap(data);

        assertThat(masked.get("name")).isEqualTo("John");
        assertThat(masked.get("phone")).isEqualTo("138****5678");
        assertThat(masked.get("email")).isEqualTo("jo***@example.com");
        assertThat(masked.get("password")).isEqualTo("******");
    }

    @Test
    void shouldMaskNestedMap() {
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("phone", "13900001111");

        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("user", inner);

        @SuppressWarnings("unchecked")
        Map<String, Object> masked = (Map<String, Object>) masker.mask(outer);

        @SuppressWarnings("unchecked")
        Map<String, Object> maskedInner = (Map<String, Object>) masked.get("user");
        assertThat(maskedInner.get("phone")).isEqualTo("139****1111");
    }

    @Test
    void shouldMaskListElements() {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("phone", "13800001111");

        List<Map<String, Object>> list = new ArrayList<>();
        list.add(item);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> masked = (List<Map<String, Object>>) masker.mask(list);

        assertThat(masked.get(0).get("phone")).isEqualTo("138****1111");
    }

    @Test
    void shouldMaskPhoneInString() {
        String masked = masker.maskString("User phone is 13812345678 and email is test@example.com");
        assertThat(masked).contains("138****5678");
        assertThat(masked).contains("te***@example.com");
    }

    @Test
    void shouldHandleNullInput() {
        assertThat(masker.mask(null)).isNull();
        assertThat(masker.maskString(null)).isNull();
    }

    @Test
    void shouldNotMaskWhenDisabled() {
        McpMaskingProperties disabledProps = new McpMaskingProperties();
        disabledProps.setEnabled(false);
        McpDataMasker disabledMasker = new McpDataMasker(disabledProps, objectMapper);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("phone", "13812345678");

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) disabledMasker.mask(data);
        assertThat(result.get("phone")).isEqualTo("13812345678");
    }

    @Test
    void shouldHandleShortPhone() {
        assertThat(McpMaskingUtils.maskPhone("123")).isEqualTo("******");
    }

    @Test
    void shouldHandleInvalidEmail() {
        assertThat(McpMaskingUtils.maskEmail("notanemail")).isEqualTo("***@***");
    }
}
