package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname QueryAdvancesStatusRecordRespVo
 * @date 2024-10-26 15:18
 * @description 垫款状态记录返回值
 */
@Data
public class QueryAdvancesStatusRecordRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 垫款记录id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advancesId;

    // 历史垫款状态
    private Integer historyAdvancesStatus;

    // 新垫款状态
    private Integer newAdvancesStatus;

    // 操作原因
    private String operationBecause;

    // 备注
    private String remark;


    // 应回款时间
    private String returnTime;

    // 已垫款金额
    private BigDecimal usedAmount;

    // 已回款金额
    private BigDecimal returnAmount;

    // 未回款金额
    private BigDecimal notReturnAmount;

    // 延迟垫款回款时间
    private String delayReturnTime;

    private BigDecimal addAdvancesAmount;

    //规则结束时间
    private String endTime;

    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private String createTime;

    private Integer advancesType;
    private Integer advancesStatus;
    private Integer returnTimeType;
    private String returnTimeStr;
}
