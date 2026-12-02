package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.TxAccountViolationDetailsFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年12月10日 15:17
 * @description
 */
@Component
public class TxAccountViolationDetailsHystrix implements TxAccountViolationDetailsFeginService {
    @Override
    public Result<String> syncAccountViolationDetails(Integer type) {
        return Result.error();
    }
}
