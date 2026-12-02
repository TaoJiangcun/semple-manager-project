package com.semple.manager.gateway.config;

import com.semple.manager.gateway.filter.GrayFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.client.loadbalancer.LoadBalancerProperties;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName GrayGatewayReactiveLoadBalancerClientAutoConfiguration
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/15 13:53
 * @Version 1.0
 */
@Configuration
public class GrayGatewayReactiveLoadBalancerClientAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean({GrayFilter.class})
    public GrayFilter grayReactiveLoadBalancerClientFilter(LoadBalancerClientFactory clientFactory,
                                                           LoadBalancerProperties properties) {
        return new GrayFilter(clientFactory,properties);
    }
}
