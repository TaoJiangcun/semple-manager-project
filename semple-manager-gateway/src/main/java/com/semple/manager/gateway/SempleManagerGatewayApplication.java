package com.semple.manager.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * @ClassName SempleManagerGatewayApplication
 * @Description 网关服务
 * @Author aofaming
 * @Date 2023/12/11 10:44
 * @Version 1.0
 */
@Slf4j
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class

})
@ComponentScan(basePackages = { "com.semple.manager","com.semple.common"})
@EnableDiscoveryClient
public class SempleManagerGatewayApplication implements CommandLineRunner {




    public static void main(String[] args) {
        SpringApplication.run(SempleManagerGatewayApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("网关服务已启动!");
    }
}
