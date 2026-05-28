package io.github.liaolinyuan.javainframcp.redis;

import io.github.liaolinyuan.javainframcp.redis.config.RedisMcpProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.redis"
})
@EnableConfigurationProperties(RedisMcpProperties.class)
public class RedisMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedisMcpServerApplication.class, args);
    }
}
