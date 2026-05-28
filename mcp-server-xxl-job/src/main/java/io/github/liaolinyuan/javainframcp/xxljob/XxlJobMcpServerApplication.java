package io.github.liaolinyuan.javainframcp.xxljob;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "io.github.liaolinyuan.javainframcp.common",
        "io.github.liaolinyuan.javainframcp.xxljob"
})
public class XxlJobMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(XxlJobMcpServerApplication.class, args);
    }
}
