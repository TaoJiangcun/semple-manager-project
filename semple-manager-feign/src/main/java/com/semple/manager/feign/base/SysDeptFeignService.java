package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.SysDeptFeignHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface SysDeptFenginService
 * @date 2024/7/12
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "sysDeptFenginService", fallback= SysDeptFeignHystrix.class,path = "/api")
public interface SysDeptFeignService {
    @PostMapping("/base/sysDept")
    Result<String> insert(@RequestBody Map<String, Object> body);

    @PutMapping("/base/sysDept")
    Result<String> update(@RequestBody Map<String, Object> body);

}
