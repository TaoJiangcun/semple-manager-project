package com.semple.manager.feign.hotmaterialderive;

import com.semple.manager.feign.hotmaterialderive.hystrix.HotMaterialAdertiserHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(value = "semple-manager-gateway", contextId = "hotMaterialAdertiserFeignService", fallback = HotMaterialAdertiserHystrix.class,path = "/api")
public interface HotMaterialAdertiserFeignService {



    @GetMapping("/hotmaterial/adv/synAgentAdvertiser")
    Result synAgentAdvertiser(@RequestParam("corporateId") Long corporateId);


    @GetMapping("/hotmaterial/adv/synAdvertiserMaterial")
    Result synAdvertiserMaterial(@RequestParam("corporateId") Long corporateId);
}
