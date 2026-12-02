package com.semple.manager.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.DefaultResponse;
import org.springframework.cloud.client.loadbalancer.EmptyResponse;
import org.springframework.cloud.client.loadbalancer.Request;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.cloud.loadbalancer.core.NoopServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class VersionGrayLoadBalancer implements ReactorServiceInstanceLoadBalancer {

    private final ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider;
    private final String serviceId;
    private final AtomicInteger position;

    public VersionGrayLoadBalancer(ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider,
                                   String serviceId) {
        this(serviceInstanceListSupplierProvider, serviceId, new AtomicInteger(new java.util.Random().nextInt(1000)));
    }

    public VersionGrayLoadBalancer(ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider,
                                   String serviceId,
                                   AtomicInteger position) {
        this.serviceId = serviceId;
        this.serviceInstanceListSupplierProvider = serviceInstanceListSupplierProvider;
        this.position = position;
    }

    @Override
    public Mono<Response<ServiceInstance>> choose(Request request) {
        ServiceInstanceListSupplier supplier = serviceInstanceListSupplierProvider.getIfAvailable(NoopServiceInstanceListSupplier::new);

        return supplier.get()
                .next()
                .map(instances -> {
                    // lambda 内部处理 headers，避免 final 变量问题
                    HttpHeaders headers = null;
                    try {
                        headers = (HttpHeaders) request.getContext();
                    } catch (Exception e) {
                        log.warn("无法获取请求上下文，将使用默认轮询策略");
                    }
                    return getInstanceResponse(instances, headers);
                });
    }

    private Response<ServiceInstance> getInstanceResponse(List<ServiceInstance> instances, HttpHeaders headers) {
        if (instances == null || instances.isEmpty()) {
            log.warn("服务 [{}] 没有可用的实例", serviceId);
            return new EmptyResponse();
        }

        if (headers == null) {
            log.debug("服务 [{}] 无请求上下文，使用默认轮询", serviceId);
            return getRoundRobinResponse(instances);
        }

        String reqVersion = headers.getFirst("version");

        if (StringUtils.isEmpty(reqVersion)) {
            log.debug("服务 [{}] 请求头 version 为空，使用默认轮询", serviceId);
            return getRoundRobinResponse(instances);
        }

        log.debug("服务 [{}] 请求版本: {}", serviceId, reqVersion);

        List<ServiceInstance> versionMatches = instances.stream()
                .filter(instance -> {
                    String instanceVersion = instance.getMetadata().get("version");
                    boolean match = reqVersion.equals(instanceVersion);
                    if (match) {
                        log.debug("匹配到实例: {}, version: {}", instance.getInstanceId(), instanceVersion);
                    }
                    return match;
                })
                .collect(Collectors.toList());

        if (!versionMatches.isEmpty()) {
            log.info("服务 [{}] 找到 {} 个匹配版本 [{}] 的实例", serviceId, versionMatches.size(), reqVersion);
            return getRoundRobinResponse(versionMatches);
        } else {
            log.warn("服务 [{}] 未找到匹配版本 [{}] 的实例，降级使用所有实例", serviceId, reqVersion);
            return getRoundRobinResponse(instances);
        }
    }

    private Response<ServiceInstance> getRoundRobinResponse(List<ServiceInstance> instances) {
        int pos = Math.abs(this.position.incrementAndGet());
        ServiceInstance instance = instances.get(pos % instances.size());

        log.debug("轮询选择实例: instanceId={}, host={}, port={}, version={}",
                instance.getInstanceId(),
                instance.getHost(),
                instance.getPort(),
                instance.getMetadata().get("version"));

        return new DefaultResponse(instance);
    }
}