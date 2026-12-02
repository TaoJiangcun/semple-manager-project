package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddOceanIndustryInfo;
import com.semple.manager.feign.base.hystrix.OceanIndustryInfoHystrix;
import com.semple.manager.feign.base.hystrix.PlatformTransferDetailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfoFeignService
 * @date 2024/7/29
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanIndustryInfoFeignService", fallback = OceanIndustryInfoHystrix.class,path = "/api")
public interface OceanIndustryInfoFeignService {
    @PostMapping("/base/oceanIndustryInfo")
    Result<String> insert(@RequestBody AddOceanIndustryInfo oceanIndustryInfo);

    @GetMapping("/base/oceanIndustryInfo/refreshOceanIndustryInfo")
    Result<String> refreshOceanIndustryInfo();
}
