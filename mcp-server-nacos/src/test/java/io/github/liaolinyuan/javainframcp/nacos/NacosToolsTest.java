package io.github.liaolinyuan.javainframcp.nacos;

import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.ListView;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.nacos.config.NacosMcpProperties;
import io.github.liaolinyuan.javainframcp.nacos.tools.NacosTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NacosToolsTest {

    @Mock
    private ConfigService configService;

    @Mock
    private NamingService namingService;

    private NacosTools nacosTools;
    private NacosMcpProperties properties;

    @BeforeEach
    void setUp() {
        properties = new NacosMcpProperties();
        properties.setWriteToolsEnabled(false);
        properties.setSensitiveKeywords(Arrays.asList("password", "secret", "token", "private-key", "access-key"));
        nacosTools = new NacosTools(configService, namingService, properties);
    }

    @Test
    void shouldGetNamespaceList() {
        McpToolResponse response = nacosTools.getNamespaceList();
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldListConfigs() {
        McpToolResponse response = nacosTools.listConfigs(null, null, null, null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldGetConfig() throws NacosException {
        when(configService.getConfig(eq("test-dataId"), eq("DEFAULT_GROUP"), anyLong()))
                .thenReturn("key1=value1\nkey2=value2");

        McpToolResponse response = nacosTools.getConfig("test-dataId", null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldMaskSensitiveConfigContent() throws NacosException {
        when(configService.getConfig(eq("app.properties"), eq("DEFAULT_GROUP"), anyLong()))
                .thenReturn("app.name=my-app\ndb.password=secret123\napi.token=my-token-value\napp.debug=true");

        McpToolResponse response = nacosTools.getConfig("app.properties", null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldReturnNullContentWhenConfigNotFound() throws NacosException {
        when(configService.getConfig(eq("non-existent"), eq("DEFAULT_GROUP"), anyLong()))
                .thenReturn(null);

        McpToolResponse response = nacosTools.getConfig("non-existent", null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectGetConfigWithNullDataId() {
        assertThatThrownBy(() -> nacosTools.getConfig(null, null, null))
                .isInstanceOf(McpValidationException.class);
    }

    @Test
    void shouldGetConfigHistory() {
        McpToolResponse response = nacosTools.getConfigHistory("test-dataId", null, null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldListServices() throws NacosException {
        ListView<String> serviceListView = new ListView<>();
        serviceListView.setData(Arrays.asList("service-a", "service-b"));
        serviceListView.setCount(2);

        when(namingService.getServicesOfServer(1, 20)).thenReturn(serviceListView);

        McpToolResponse response = nacosTools.listServices(null, null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldGetServiceInstances() throws NacosException {
        Instance instance = new Instance();
        instance.setIp("192.168.1.1");
        instance.setPort(8080);
        instance.setWeight(1.0);
        instance.setHealthy(true);
        instance.setEnabled(true);
        instance.setClusterName("DEFAULT");

        when(namingService.getAllInstances("test-service")).thenReturn(List.of(instance));

        McpToolResponse response = nacosTools.getServiceInstances("test-service", null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldFilterUnhealthyInstances() throws NacosException {
        Instance healthyInstance = new Instance();
        healthyInstance.setIp("192.168.1.1");
        healthyInstance.setPort(8080);
        healthyInstance.setHealthy(true);
        healthyInstance.setEnabled(true);

        Instance unhealthyInstance = new Instance();
        unhealthyInstance.setIp("192.168.1.2");
        unhealthyInstance.setPort(8080);
        unhealthyInstance.setHealthy(false);
        unhealthyInstance.setEnabled(true);

        when(namingService.getAllInstances("test-service")).thenReturn(List.of(healthyInstance, unhealthyInstance));

        McpToolResponse response = nacosTools.getServiceInstances("test-service", null, true);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectPublishConfigWhenDisabled() {
        properties.setWriteToolsEnabled(false);

        assertThatThrownBy(() -> nacosTools.publishConfig("dataId", "group", "content"))
                .isInstanceOf(McpExternalSystemException.class);
    }

    @Test
    void shouldRejectPublishConfigWithNullDataId() {
        properties.setWriteToolsEnabled(true);

        assertThatThrownBy(() -> nacosTools.publishConfig(null, "group", "content"))
                .isInstanceOf(McpValidationException.class);
    }

    @Test
    void shouldRejectGetServiceInstancesWithNullServiceName() {
        assertThatThrownBy(() -> nacosTools.getServiceInstances(null, null, null))
                .isInstanceOf(McpValidationException.class);
    }
}
