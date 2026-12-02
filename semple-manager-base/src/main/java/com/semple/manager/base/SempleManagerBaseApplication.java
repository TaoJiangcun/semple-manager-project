package com.semple.manager.base;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * @ClassName SempleManagerBaseApplication
 * @Description 基础服务启动类
 * @Author aofaming
 * @Date 2023/11/29 14:35
 * @Version 1.0
 */

@SpringBootApplication
@ComponentScan(basePackages = { "com.semple.manager", "com.semple.common" })
@MapperScan("com.semple.manager.base.mapper")
@EnableFeignClients(basePackages = {"com.semple.manager.feign.out","com.semple.manager.feign.quartz","com.semple.manager.feign.report"})
@EnableDiscoveryClient
@Slf4j
public class SempleManagerBaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(SempleManagerBaseApplication.class,args);
        log.info("基础服务启动成功");
    }
}