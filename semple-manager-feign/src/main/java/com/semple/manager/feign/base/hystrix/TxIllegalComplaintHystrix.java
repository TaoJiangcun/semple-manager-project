package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.TxIllegalComplaintFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年12月10日 15:48
 * @description
 */
@Component
public class TxIllegalComplaintHystrix implements TxIllegalComplaintFeignService {
    @Override
    public Result<String> syncIllegalComplaint(Integer  type) {
        return Result.error();
    }
}
