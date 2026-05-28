package io.github.liaolinyuan.javainframcp.elasticsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.elasticsearch"
})
public class ElasticsearchMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElasticsearchMcpServerApplication.class, args);
    }
}
