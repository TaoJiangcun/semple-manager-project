package com.semple.manager.file;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;


@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@ComponentScan(basePackages = { "com.semple.manager" })
@Slf4j
public class SempleManagerFileApplication {

    public static void main(String[] args) {
        SpringApplication.run(SempleManagerFileApplication.class,args);
        log.info("文件服务启动成功");
    }
}
