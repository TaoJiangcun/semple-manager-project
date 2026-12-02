package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdHystrix;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName OceanAdService
 * @Description 巨量广告fegin接口
 * @Author aofaming
 * @Date 2024/3/21 11:03
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanStarFeignService",fallback = OceanAdHystrix.class,path = "/api")
public interface OceanStarFeignService {

     /***
      * 获取账户信息
      * @param accessToken
      * @param starId
      * @return
      */
     @GetMapping("/out/oceanstar/getStarInfo")
     Result<GetAdvAcctInfoRespVo> getAccountInfo(@RequestParam("accessToken") String accessToken, @RequestParam("starId") Long starId);
}
