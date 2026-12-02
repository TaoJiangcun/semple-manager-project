package com.semple.manager.hotmaterialderive;


import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/***
 * @description:爆款裂变服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = { "com.semple.manager", "com.semple.common" })
@EnableFeignClients(basePackages = "com.semple.manager.feign.base")
@MapperScan("com.semple.manager.hotmaterialderive.mapper")
@EnableDiscoveryClient
@Slf4j
@EnableScheduling
public class SempleManagerHotMaterialDeriveApplication {


    public static void main(String[] args) {
        SpringApplication.run(SempleManagerHotMaterialDeriveApplication.class);
        log.info("爆款裂变服务启动成功");
    }
}
