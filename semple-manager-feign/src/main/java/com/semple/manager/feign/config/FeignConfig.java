package com.semple.manager.feign.config;

import cn.hutool.core.util.ObjectUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;
/**
 * Feign配置
 * 使用FeignClient进行服务间调用，传递headers信息
 */
@Configuration
public class FeignConfig implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        try {
            ServletRequestAttributes attributes = null;

            // 首先尝试从普通 RequestContextHolder 获取
            try {
                attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            } catch (IllegalStateException e) {

            }

            // 如果普通获取失败，尝试从可继承的 RequestContextHolder 获取
            if (ObjectUtil.isEmpty(attributes)) {
                try {
                    attributes = (ServletRequestAttributes) InheritableRequestContextHolder.getRequestAttributes();
                } catch (IllegalStateException e) {

                }
            }

            // 如果没有请求上下文（如异步调用、定时任务等），直接返回
            if (ObjectUtil.isEmpty(attributes)) {

                return;
            }

            HttpServletRequest request = attributes.getRequest();

            // 检查 request 是否有效
            if (request == null) {

                return;
            }

            // 添加 token
            String accesstoken = request.getHeader("accesstoken");
            if (StringUtils.hasLength(accesstoken)) {
                requestTemplate.header("accesstoken", accesstoken);
            }

            // 添加 corporateId
            String corporateId = request.getHeader("corporateId");
            if (StringUtils.hasLength(corporateId)) {
                requestTemplate.header("corporateId", corporateId);
            }

        } catch (Exception e) {
        }
    }
}
