package com.semple.manager.quartz;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
@Slf4j
@SpringBootApplication
@MapperScan("com.semple.manager.quartz.mapper")
@EnableFeignClients(basePackages = {"com.semple.manager.feign.out","com.semple.manager.feign.base",
        "com.semple.manager.feign.data","com.semple.manager.feign.payrecord"})
@EnableScheduling
public class SempleManagerQuartzApplication {

    public static void main(String[] args) {
        SpringApplication.run(SempleManagerQuartzApplication.class, args);
        log.info("SempleManagerQuartzApplication started....");
    }

}
