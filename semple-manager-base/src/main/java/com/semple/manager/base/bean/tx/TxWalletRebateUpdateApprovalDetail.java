package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年11月03日 14:09
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletRebateUpdateApprovalDetail extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long txWalletRebateUpdateApprovalId;
    private Long TxWalletRebateInfoId;
}
