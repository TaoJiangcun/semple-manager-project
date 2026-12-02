package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.feign.base.hystrix.CorporateHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;


/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface CorporateFeignService
 * @date 2024/7/18
 * @description 公司服务
 */
@FeignClient(value = "semple-manager-gateway", contextId = "corporateFeignService", fallback = CorporateHystrix.class,path = "/api")
public interface CorporateFeignService {

    @GetMapping("/base/corporate/find/list")
    Result<List<CorporateRespVo>> find();
}
