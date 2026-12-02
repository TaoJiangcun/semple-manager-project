package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月16日 11:40
 * @description 违规素材原因
 */
@Data
public class RiskPromotionListRespVo {
    private Long advertiserId;
    private Long promotionId;
    // 违规原因
    private String riskContent;
}
