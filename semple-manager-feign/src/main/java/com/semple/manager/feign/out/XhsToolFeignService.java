package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.XhsToolHystrix;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "xhsToolFeignService",fallback = XhsToolHystrix.class,path = "/api")
public interface XhsToolFeignService {

    @GetMapping("/out/xhs/tool/getXhsIndustryInfos")
    Result<List<XhsIndustryInfoRespVo>> getXhsIndustryInfos(@RequestParam(value = "token")String token,
                                                                    @RequestParam(value = "advertiserId") Long advertiserId);
}
