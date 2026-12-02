package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname AddvancesDelayApproval
 * @date 2024-10-15 11:47
 * @description 垫款延期审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdvancesDelayApproval extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long advancesId;

    private String applicantId;

    private String custId;

    private String reserveAcctId;

    private BigDecimal usedAmount;

    private BigDecimal addAmount;

    private Date returnTime;

    private Date delayReturnTime;

    private String approvalCode;

    private String des;

    private String approvalStatusCode;

    // 1-生效中 2-已失效
    private Integer status;
}
