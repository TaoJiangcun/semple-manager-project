package com.semple.manager.out.controller.ocean;

import com.semple.manager.common.service.ocean.ad.OceanPromotionService;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author feilong
 * @date 2025年06月12日 18:12
 * @description
 */
@RestController
@RequestMapping("/ocean/ad/promotion")
public class OceanAdPromotionController {
    private OceanPromotionService  oceanPromotionService;

    @GetMapping("/updatePromotionStatus")
    public Result<Long> updatePromotionStatus(@RequestParam String accessToken, @RequestParam Long advertiserId, @RequestParam Long promotionId, @RequestParam String promotionStatus){
        return Result.success(oceanPromotionService.updatePromotionStatus(accessToken,advertiserId,promotionId,promotionStatus));
    }
    @GetMapping("/deletePromotionMaterial")
    public Result<Boolean> deletePromotionMaterial(@RequestParam String accessToken, @RequestParam Long advertiserId, @RequestParam Long promotionId, @RequestParam Long materialId){
        return Result.success(oceanPromotionService.deletePromotionMaterial(accessToken,advertiserId,promotionId,materialId));
    }
}
