package com.semple.manager.out.vo.resp;

import lombok.Data;
import org.json.JSONArray;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月11日 18:13
 * @description
 */
@Data
public class OceanAdRiskPromotionListRespVo {

    private Long promotionId;

    private String promotionName;

    private String promotionStatus;

    private Long advertiserId;

    private String advertiserName;

    private Long companyId;

    private String companyName;

    private Long agentId;

    private String agentName;

    private Long agentCompanyId;

    private String agentCompanyName;

    private Long firstAgentCompanyId;

    private String firstAgentCompanyName;

    private String businessType;

    private String finalOperatorTag;

    private Long optimizerId;

    private String optimizerName;

    private List<Long> collaboratorIds;

    private List<String> collaboratorNames;

    private String sendTime;

    private JSONArray materialList;

}
