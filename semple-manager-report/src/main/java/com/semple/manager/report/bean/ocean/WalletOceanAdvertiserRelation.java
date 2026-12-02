package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.report.bean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年06月04日 10:44
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WalletOceanAdvertiserRelation extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long walletAcctInfoId;

    private Long oceanAdvertiserInfoId;
}
