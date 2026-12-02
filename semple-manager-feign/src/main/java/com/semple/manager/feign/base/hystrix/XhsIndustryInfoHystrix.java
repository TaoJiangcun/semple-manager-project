package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsIndustryInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年09月08日 17:27
 * @description
 */
@Component
public class XhsIndustryInfoHystrix implements XhsIndustryInfoFeginService {
    @Override
    public Result<String> syncIndustryInfo() {
        return Result.error();
    }
}
