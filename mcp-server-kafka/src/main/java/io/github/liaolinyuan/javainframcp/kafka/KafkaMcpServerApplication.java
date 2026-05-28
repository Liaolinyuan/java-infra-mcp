package io.github.liaolinyuan.javainframcp.kafka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.kafka"
})
public class KafkaMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(KafkaMcpServerApplication.class, args);
    }
}
