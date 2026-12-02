package com.semple.manager.out;

import com.lark.oapi.sdk.servlet.ext.ServletAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @ClassName SempleManagerOutApplication
 * @Description 对外接口服务
 * @Author aofaming
 * @Date 2023/12/1 13:32
 * @Version 1.0
 */

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class
})
@ComponentScan(basePackages = { "com.semple.manager",  "com.semple.common" })
@EnableFeignClients(basePackages = "com.semple.manager.feign.base")
@EnableDiscoveryClient
@Slf4j
public class SempleManagerOutApplication {
    public static void main(String[] args) {
        SpringApplication.run(SempleManagerOutApplication.class,args);
        log.info("对外接口服务启动成功");
    }

    @Bean
    public ServletAdapter getServletAdapter() {
        return new ServletAdapter();
    }
}
