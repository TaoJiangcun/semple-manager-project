package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateApprovalInfo
 * @date 2024/8/16
 * @description TODO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxRebateInsertApprovalDetail extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long rebateInsertApprovalId;

    private Long agentId;


    private Long industryClassId;

    private Long rebateTypeId;
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
}
