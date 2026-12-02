package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdAgentAccountAdminFeigenService;
import com.semple.manager.out.vo.req.OceanAdGetAgentInfoReqVo;
import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.out.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className OceanAdAgentAccountAdminHystrix
 * @date 2024/7/23
 * @description TODO
 */

@Component
public class OceanAdAgentAccountAdminHystrix implements OceanAdAgentAccountAdminFeigenService {
    @Override
    public Result<OceanAdAgentInfoRespVo> getAgentInfo(OceanAdGetAgentInfoReqVo request) {
        return Result.error();
    }
}
