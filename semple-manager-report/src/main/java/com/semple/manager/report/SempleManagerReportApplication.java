package com.semple.manager.report;


import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = { "com.semple.manager",  "com.semple.common" })
@MapperScan("com.semple.manager.report.mapper")
@EnableFeignClients(basePackages = {"com.semple.manager.feign.base","com.semple.manager.feign.out"})
@Slf4j
@EnableScheduling
@EnableAsync
public class SempleManagerReportApplication {


    public static void main(String[] args) {
        SpringApplication.run(SempleManagerReportApplication.class,args);
        log.info("报表服务启动成功");
    }
}
