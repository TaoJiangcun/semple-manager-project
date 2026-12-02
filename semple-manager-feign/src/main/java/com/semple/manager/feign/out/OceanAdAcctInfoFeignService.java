package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdAcctInfoHystrix;
import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author longfei
 * @classname OceanAdAcctInfoFeignService
 * @date 2024-09-26 16:47
 * @description 巨量广告账户信息
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdAcctInfoFeignService", fallback = OceanAdAcctInfoHystrix.class,path = "/api")
public interface OceanAdAcctInfoFeignService {
    @GetMapping("/out/oceanAdAcctInfo/getOneOceanAdAcctPublicInfo")
    Result<OceanAdAcctPublicInfoRespVo> getOneOceanAdAcctPublicInfo(
            @RequestParam(value = "acctClassTypeName") String acctClassTypeName, @RequestParam(value = "agentId") Long agentId,
            @RequestParam(value = "userId") String userId, @RequestParam(value = "advertiserId") Long advertiserId);
}
