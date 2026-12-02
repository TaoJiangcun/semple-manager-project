package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.feign.base.hystrix.CorporateConfigHystrix;
import com.semple.manager.feign.base.hystrix.PlatformTransferDetailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName CorporateConfigFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/18 11:07
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "corporateConfigFeignService", fallback = CorporateConfigHystrix.class,path = "/api")
public interface CorporateConfigFeignService {



    @GetMapping("/base/corporate/config/findOne")
    Result<CorporateConfigRespVo> findOne(@RequestHeader("corporateId") Long corporateId, @RequestParam("corporationConfigTypeName") String corporationConfigTypeName);


    @GetMapping("/base/corporate/config/selectOne")
    Result<CorporateConfigRespVo> selectOne(@RequestParam("corporateId") Long corporateId, @RequestParam("corporationConfigTypeName") String corporationConfigTypeName);
}
