package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdPromotionFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年06月12日 18:25
 * @description
 */
@Component
public class OceanAdPromotionHystrix implements OceanAdPromotionFeignService {
    @Override
    public Result<Long> updatePromotionStatus(String accessToken, Long advertiserId, Long promotionId, String promotionStatus) {
        return Result.error();
    }

    @Override
    public Result<Boolean> deletePromotionMaterial(String accessToken, Long advertiserId, Long promotionId, Long materialId) {
        return Result.error();
    }
}
