package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.CustFollowUpRecordFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2026/1/19 17:01
 * @description:
 */
@Component
public class CustFollowUpRecordFeignHystrix implements CustFollowUpRecordFeignService {

    @Override
    public Result refreshTime() {
        return Result.error();
    }

    @Override
    public Result<Boolean> refreshPublic() {
        return Result.error();
    }
}
