package com.semple.manager.payrecord;


import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = { "com.semple.manager", "com.semple.common" })
@MapperScan("com.semple.manager.payrecord.mapper")
@EnableFeignClients(basePackages = {"com.semple.manager.feign.out","com.semple.manager.feign.base"})
@EnableDiscoveryClient
@Slf4j
public class SempleManagerPayRecordApplication {


    public static void main(String[] args) {
        SpringApplication.run(SempleManagerPayRecordApplication.class,args);
        log.info("对公打款服务启动成功");
    }
}
