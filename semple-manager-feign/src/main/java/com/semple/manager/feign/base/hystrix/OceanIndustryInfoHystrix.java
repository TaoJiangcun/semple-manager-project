package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddOceanIndustryInfo;
import com.semple.manager.feign.base.OceanIndustryInfoFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfoHystrix
 * @date 2024/7/29
 * @description TODO
 */
@Component
public class OceanIndustryInfoHystrix implements OceanIndustryInfoFeignService {
    @Override
    public Result<String> insert(AddOceanIndustryInfo oceanIndustryInfo) {
        return Result.error();
    }

    @Override
    public Result<String> refreshOceanIndustryInfo() {
        return Result.error();
    }
}
