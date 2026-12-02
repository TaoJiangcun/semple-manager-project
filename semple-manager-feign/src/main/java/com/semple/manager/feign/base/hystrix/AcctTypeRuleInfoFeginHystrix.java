package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AcctTypeRuleInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeRuleInfoFeginHystrix
 * @date 2024/8/21
 * @description TODO
 */
@Component
public class AcctTypeRuleInfoFeginHystrix implements AcctTypeRuleInfoFeginService {
    @Override
    public Result<String> updateEffectiveStatusById(Long id) {
        return Result.error();
    }
}
