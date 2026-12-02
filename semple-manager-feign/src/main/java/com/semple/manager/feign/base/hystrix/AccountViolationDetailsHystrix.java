package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AccountViolationDetailsFeginService;
import com.semple.manager.utils.util.Result;

/**
 * @author feilong
 * @date 2025年06月19日 17:31
 * @description
 */
public class AccountViolationDetailsHystrix implements AccountViolationDetailsFeginService {
    @Override
    public Result<Boolean> checkUnAppealViolation() {
        return Result.error();
    }

    @Override
    public Result<Boolean> syncAccountViolationDetails() {
        return Result.error();
    }
}
