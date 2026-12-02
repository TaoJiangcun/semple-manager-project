package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 客户打款账户历史名称记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_pay_acct_history_record")
public class XhsCustomerPayAcctHistoryRecord extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 打款账户ID {@link XhsCustomerPayAcct#getId()}
     */
    private Long customerPayAcctId;

    /**
     * 打款账户名称 {@link XhsCustomerPayAcct#getName()}
     */
    private String historyBankName;
}
