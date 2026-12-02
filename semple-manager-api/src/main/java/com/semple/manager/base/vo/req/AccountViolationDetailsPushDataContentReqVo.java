package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年06月16日 15:04
 * @description
 */
@Data
public class AccountViolationDetailsPushDataContentReqVo {
    private Long eventId;
    private Long advertiserId;
    private String businessLine;
    private Long adId;
    private String materialId;
    private BigDecimal score;
    private String rejectReason;
    private String createTime;
    private String status;
    private String illegalType;
    private String violationEvidenceImg;
}
