package com.semple.manager.feign.hotmaterialderive.hystrix;


import com.semple.manager.feign.hotmaterialderive.HotMaterialAdertiserFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class HotMaterialAdertiserHystrix implements HotMaterialAdertiserFeignService {

    @Override
    public Result synAgentAdvertiser(Long corporateId) {
        return Result.error();
    }

    @Override
    public Result synAdvertiserMaterial(Long corporateId) {
        return Result.error();
    }
}
