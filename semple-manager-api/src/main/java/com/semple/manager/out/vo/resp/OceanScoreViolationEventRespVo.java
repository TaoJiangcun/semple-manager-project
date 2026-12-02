package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年06月10日 13:55
 * @description 巨量违规积分明细
 */
@Data
public class OceanScoreViolationEventRespVo {
    // 违规单id
    private Long eventId;
    // 广告主id
    private Long advertiserId;
    // 计划id
    private Long adId;
    // 素材id
    private String materialId;
    // 违规证据截图
    private String violationEvidenceImg;
    // 扣罚分值
    private BigDecimal score;
    // 拒绝理由
    private String rejectReason;
    // 创建时间
    private String createTime;
    //状态 可选值:
    //APPEAL 已申诉（失效）
    //FAILAPPEAL 申诉失败
    //ONAPPEAL 申诉中
    //VALID 生效
    private String status;

    //违规类型 可选值:
    //ONECLASS 一类违规（千川）
    //TWOTHREECLASS 二三类违规（千川）
    private String illegalType;
}
