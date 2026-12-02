package com.semple.manager.data;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @ClassName SempleManagerDataApplication
 * @Description 数据服务
 * @Author aofaming
 * @Date 2024/7/23 11:00
 * @Version 1.0
 */
@SpringBootApplication
@MapperScan("com.semple.manager.data.mapper")
@ComponentScan(basePackages = { "com.semple.manager","com.semple.common"})
@Slf4j
public class SempleManagerDataApplication {
    public static void main(String[] args) {
        SpringApplication.run(SempleManagerDataApplication.class,args);
        log.info("数据服务启动成功");
    }
}
