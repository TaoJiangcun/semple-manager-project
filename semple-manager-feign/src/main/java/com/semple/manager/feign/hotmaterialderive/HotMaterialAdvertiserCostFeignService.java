package com.semple.manager.feign.hotmaterialderive;


import com.semple.manager.feign.hotmaterialderive.hystrix.HotMaterialAdvertiserCostHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "hotMaterialAdvertiserCostFeignService", fallback = HotMaterialAdvertiserCostHystrix.class,path = "/api")
public interface HotMaterialAdvertiserCostFeignService {



    @GetMapping("/hotmaterial/cost/synAdAdvertiserCost")
    Result synAdAdvertiserCost(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/cost/synQianchuanAdvertiserCost")
    Result synQianchuanAdvertiserCost(@RequestParam("corporateId") Long corporateId);

    @GetMapping("/hotmaterial/cost/synAdAdvertiserMaterialData")
    Result  synAdAdvertiserMaterialData(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/cost/synQianchuanAdvertiserMaterialData")
    Result  synQianchuanAdvertiserMaterialData(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/cost/synAllVideo")
    Result  synAllVideo(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/cost/synUploadAdAdvertiserCost")
    Result synUploadAdAdvertiserCost(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/cost/synUploadQianchuanAdvertiserCost")
     Result synUploadQianchuanAdvertiserCost(@RequestParam("corporateId") Long corporateId);
}
