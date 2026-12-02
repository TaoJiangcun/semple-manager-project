package com.semple.manager.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName GateWayConfig
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/14 13:01
 * @Version 1.0
 */
@Component
@ConfigurationProperties(prefix = "gateway")
public class GateWayConfig {

    /** 不需要拦截的路径 */
    public List<String> allowedPaths;

    public String headerParam;



    public List<String> getAllowedPaths() {
        return allowedPaths;
    }

    public void setAllowedPaths(List<String> allowedPaths) {
        this.allowedPaths = allowedPaths;
    }


    public String getHeaderParam() {
        return headerParam;
    }

    public void setHeaderParam(String headerParam) {
        this.headerParam = headerParam;
    }
}
