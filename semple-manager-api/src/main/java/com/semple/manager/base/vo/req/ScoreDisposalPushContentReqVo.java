package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月16日 17:20
 * @description
 */
@Data
public class ScoreDisposalPushContentReqVo {
    private Long disposalId;
    private Long advertiserId;
    private String businessLine;
    private String disposalTerm;
    private String disposalStartTime;
    private String disposalEndTime;
    private String disposalReason;
}
