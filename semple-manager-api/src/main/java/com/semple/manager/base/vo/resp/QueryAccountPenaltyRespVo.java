package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年07月30日 16:26
 * @description
 */
@Data
public class QueryAccountPenaltyRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String custName;

    //客户负责人
    private String responsName;

    // 负责人部门
    private String deptName;

    // 巨量广告账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    //账户名称
    private String advertiserName;

    // 消耗金额
    private BigDecimal consumptionAmount;

    //扣罚倍数
    private BigDecimal penaltyMulti;

    // 返点政策
    private BigDecimal rebatePolicy;

    //罚金
    private BigDecimal fine;

    // 红黄牌扣罚金额（审批通过的累计金额）
    private BigDecimal redYellowPenaltyAmount;

    // 累计罚金 = 实际罚金 + 红黄牌扣罚
    private BigDecimal totalFine;

    // 记录ID（系统自动生成）
    private String recordId;

    private String voucherStr;

    // 凭证
    private List<String> voucher;

    //备注
    private String remark;

    private String customerReserveAcctName;

    private Integer approvalStatus;

    private String createName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
