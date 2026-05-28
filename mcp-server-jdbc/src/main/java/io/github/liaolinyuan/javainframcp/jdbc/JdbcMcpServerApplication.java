package io.github.liaolinyuan.javainframcp.jdbc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.jdbc"
})
public class JdbcMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(JdbcMcpServerApplication.class, args);
    }
}
