package com.semple.manager.feign.out;

import com.semple.manager.base.vo.req.OceanConsumeReqVo;
import com.semple.manager.feign.out.hystrix.OceanConsumeReportHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zengzhewen
 * @date 2025/6/17 18:31
 * @description: 查询巨量消耗
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "oceanConsumeReportFeignService", fallback = OceanConsumeReportHystrix.class, path = "/api")
public interface OceanConsumeReportFeignService {

    /**
     * 根据广告账户id和账户类型id查询
     * @return
     */
    @PostMapping("/out/ocean/consume/queryByAcctIdAndAcctId")
    Result<String> queryByAcctIdAndAcctId(@RequestBody OceanConsumeReqVo oceanConsumeReqVo);

}
