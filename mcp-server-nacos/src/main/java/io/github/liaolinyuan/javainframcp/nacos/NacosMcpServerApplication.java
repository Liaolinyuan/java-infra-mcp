package io.github.liaolinyuan.javainframcp.nacos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.nacos"
})
public class NacosMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NacosMcpServerApplication.class, args);
    }
}
