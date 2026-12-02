package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdAgentAccountAdminHystrix;
import com.semple.manager.out.vo.req.OceanAdGetAgentInfoReqVo;
import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface OceanAdAgentAccountAdminFeigenService
 * @date 2024/7/23
 * @description 巨量广告账户管理
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdAgentAccountAdminFeigenService", fallback = OceanAdAgentAccountAdminHystrix.class,path = "/api")
public interface OceanAdAgentAccountAdminFeigenService {
    @PostMapping("/out/ocean/agentAccountAdmin/getAgentInfo")
    Result<OceanAdAgentInfoRespVo> getAgentInfo(@RequestBody OceanAdGetAgentInfoReqVo request);
}
