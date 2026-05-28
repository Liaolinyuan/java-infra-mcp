package io.github.liaolinyuan.javainframcp.jdbc;

import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.jdbc.config.JdbcMcpProperties;
import io.github.liaolinyuan.javainframcp.jdbc.tools.JdbcTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

import io.github.liaolinyuan.javainframcp.common.exception.McpSecurityException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcToolsTest {

    private JdbcTools jdbcTools;

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL, " +
                "email VARCHAR(200), " +
                "phone VARCHAR(20), " +
                "age INT)");
        jdbcTemplate.execute("MERGE INTO users KEY(id) VALUES (1, 'alice', 'alice@example.com', '13812345678', 30)");
        jdbcTemplate.execute("MERGE INTO users KEY(id) VALUES (2, 'bob', 'bob@example.com', '13900001111', 25)");

        JdbcMcpProperties properties = new JdbcMcpProperties();
        properties.setAllowFreeSql(true);
        properties.setMaxRows(100);
        properties.setSampleRows(20);
        jdbcTools = new JdbcTools(jdbcTemplate, properties);
    }

    @Test
    void shouldListTables() {
        McpToolResponse response = jdbcTools.listTables(null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldDescribeTable() {
        McpToolResponse response = jdbcTools.describeTable("USERS", null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldSampleRows() {
        McpToolResponse response = jdbcTools.sampleRows("USERS", null, 10);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldCountTable() {
        McpToolResponse response = jdbcTools.countTable("USERS", null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldExecuteSelectQuery() {
        McpToolResponse response = jdbcTools.executeReadonlyQuery("SELECT * FROM USERS", null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectUpdateStatement() {
        assertThatThrownBy(() -> jdbcTools.executeReadonlyQuery("UPDATE USERS SET age=31", null))
                .isInstanceOf(McpSecurityException.class);
    }

    @Test
    void shouldRejectDeleteStatement() {
        assertThatThrownBy(() -> jdbcTools.executeReadonlyQuery("DELETE FROM USERS", null))
                .isInstanceOf(McpSecurityException.class);
    }

    @Test
    void shouldRejectDropStatement() {
        assertThatThrownBy(() -> jdbcTools.executeReadonlyQuery("DROP TABLE USERS", null))
                .isInstanceOf(McpSecurityException.class);
    }

    @Test
    void shouldRejectMultiStatement() {
        assertThatThrownBy(() -> jdbcTools.executeReadonlyQuery("SELECT * FROM USERS; DROP TABLE USERS", null))
                .isInstanceOf(McpSecurityException.class);
    }

    @Test
    void shouldExplainQuery() {
        McpToolResponse response = jdbcTools.explainQuery("SELECT * FROM USERS WHERE id = 1");
        assertThat(response.isSuccess()).isTrue();
    }
}
