package com.semple.manager.feign.hotmaterialderive.hystrix;

import com.semple.manager.feign.hotmaterialderive.HotMaterialAdvertiserCostFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class HotMaterialAdvertiserCostHystrix implements HotMaterialAdvertiserCostFeignService {

    @Override
    public Result synAdAdvertiserCost(Long corporateId) {
        return Result.error();
    }


    @Override
    public Result synQianchuanAdvertiserCost(Long corporateId) {
        return Result.error();
    }


    @Override
    public Result synAdAdvertiserMaterialData(Long corporateId) {
        return Result.error();
    }

    @Override
    public Result synQianchuanAdvertiserMaterialData(Long corporateId) {
        return Result.error();
    }

    @Override
    public Result synAllVideo(Long corporateId) {
        return Result.error();
    }

    @Override
    public Result synUploadAdAdvertiserCost(Long corporateId) {
        return Result.error();
    }

    @Override
    public Result synUploadQianchuanAdvertiserCost(Long corporateId) {
        return Result.error();
    }
}
