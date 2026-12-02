package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年11月03日 10:50
 * @description 腾讯账户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletAcctInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long Id;
    // 账户id
    private Long accountId;

    private String accountName;

    // 腾讯行业id
    private Long txIndustryId;
    // 广告主行业
    private String txIndustryName;
    /**
     * 关联钱包记录id
     * {@link TxWalletInfo#getId()}
     */
    private Long associatedWalletId;
}
