package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className RebateUpdateApproval
 * @date 2024/8/19
 * @description 更新返点审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxRebateUpdateSecondApproval extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;

    private Date effectiveTime;

    private BigDecimal publicPolicy;

    private BigDecimal publicAfter;

    private BigDecimal privatePolicy;

    private BigDecimal privateAfter;

    private String approvalCode;

    private String approvalStatusCode;

    private String applicantId;
}
