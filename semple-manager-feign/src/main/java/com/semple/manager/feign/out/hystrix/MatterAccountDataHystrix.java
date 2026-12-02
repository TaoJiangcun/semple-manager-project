package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.AdAccountDataFeignService;
import com.semple.manager.feign.out.MatterAccountDataFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName: MatterAccountDataHystrix
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 18:49
 * @Version: 1.0
 */
@Component
public class MatterAccountDataHystrix  implements MatterAccountDataFeignService {

    @Override
    public Result material() {
        return Result.error();
    }
    @Override
    public Result advertiser() {
        return Result.error();
    }
    @Override
    public Result materDesigner() {
        return Result.error();
    }
    @Override
    public Result getAdMaterialAttributesList() {
        return Result.error();
    }
    @Override
    public Result getQianChuanMaterialAttributesList() {
        return Result.error();
    }
}
