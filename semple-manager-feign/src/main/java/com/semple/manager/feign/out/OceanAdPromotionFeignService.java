package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdPromotionHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdPromotionFeignService", fallback = OceanAdPromotionHystrix.class,path = "/api")
public interface OceanAdPromotionFeignService {
    @GetMapping("/out/ocean/ad/promotion/updatePromotionStatus")
    Result<Long> updatePromotionStatus(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId, @RequestParam("promotionId") Long promotionId, @RequestParam("promotionStatus") String promotionStatus);

    @GetMapping("/out/ocean/ad/promotion/deletePromotionMaterial")
    Result<Boolean> deletePromotionMaterial(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId, @RequestParam("promotionId") Long promotionId, @RequestParam("materialId") Long materialId);

    }
