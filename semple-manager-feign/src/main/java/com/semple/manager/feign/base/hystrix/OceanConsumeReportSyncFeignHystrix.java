package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.OceanConsumeReportSyncFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/6/20 16:24
 * @description: 熔断器
 */
@Component
public class OceanConsumeReportSyncFeignHystrix implements OceanConsumeReportSyncFeignService {

    @Override
    public Result syncData(String dayStr) {
        return Result.error();
    }

    @Override
    public Result<List<String>> syncRecentData() {
        return Result.error();
    }
}
