package com.semple.manager.feign.out.hystrix;

import com.semple.manager.base.vo.req.OceanConsumeReqVo;
import com.semple.manager.feign.out.OceanConsumeReportFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2025/6/17 18:34
 * @description: 巨量消耗熔断器
 */
@Component
public class OceanConsumeReportHystrix implements OceanConsumeReportFeignService {

    @Override
    public Result<String> queryByAcctIdAndAcctId(OceanConsumeReqVo oceanConsumeReqVo) {
        return Result.error();
    }
}
