package com.semple.manager.common.service.ocean.ad;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月12日 13:59
 * @description 巨量广告管理模块
 */
public interface OceanPromotionService {

     /**
       * @author feilong
       * @date 2025/6/12 14:01
      * @param advertiserId 广告账户ID
      * @param promotionId 广告ID
      * @param promotionStatus 操作，ENABLE 启用广告、DISABLE 暂停广告
      * @return null
       * @description 更新广告账户状态
       */
    Long updatePromotionStatus(String accessToken, Long advertiserId, Long promotionId, String promotionStatus);

    Boolean deletePromotionMaterial(String accessToken, Long advertiserId, Long promotionId, Long materialId);

}
