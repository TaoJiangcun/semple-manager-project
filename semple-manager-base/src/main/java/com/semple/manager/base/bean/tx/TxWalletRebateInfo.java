package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年11月03日 14:12
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletRebateInfo  extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    // 客户Id
    private String custId;
    // '所属钱包'
    private Long walletId;
    // 代理商id
    private Long agentId;
    private String effectiveStatusCode;
    // 生效时间
    private Date effectiveTime;
    private Date endTime;
    // 对公政策
    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    // 对私政策
    private BigDecimal privatePolicy;
    // 对私后返
    private BigDecimal privateAfter;
    // 返点类型
    private Integer rebateTypeId;
}
