package com.semple.manager.base.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.TransactionManagementConfigurer;
import org.springframework.transaction.support.TransactionTemplate;


/**
 * @author zengzhewen
 * @date 2025/4/16 16:09
 * @description: test
 */

@Configuration
@EnableAspectJAutoProxy(exposeProxy = true) // 启用 AspectJ 代理
@EnableTransactionManagement // 启用事务管理
@MapperScan("com.semple.manager.base.mapper")
public class AppConfig implements TransactionManagementConfigurer {

    private final PlatformTransactionManager transactionManager;

    public AppConfig(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public PlatformTransactionManager annotationDrivenTransactionManager() {
        return transactionManager;
    }

    @Bean
    public TransactionTemplate transactionTemplate() {
        return new TransactionTemplate(transactionManager);
    }

}
