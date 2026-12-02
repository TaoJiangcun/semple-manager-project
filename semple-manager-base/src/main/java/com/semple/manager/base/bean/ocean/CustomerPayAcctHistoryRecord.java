package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年03月27日 11:38
 * @description 客户打款账户历史名称记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerPayAcctHistoryRecord extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long customerPayAcctId;

    private String historyBankName;
}
