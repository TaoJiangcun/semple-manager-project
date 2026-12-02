package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月03日 16:39
 * @description
 */
@Data
public class XhsConsumeReportRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String startDay;
    private String endDay;
    // 子账户名称
    private String subAdvertiserName;

    // 子账户id
    private String subAdvertiserId;
    // 投放账号id
    private String campaignAccountId;

    // 开户主体
    private String openSubject;

    // 消耗
    private BigDecimal fee;


    private String responsName;
    // 客户部门id
    private String deptName;
    private String businessName;

}
