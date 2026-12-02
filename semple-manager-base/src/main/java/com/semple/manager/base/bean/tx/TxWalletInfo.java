package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年11月03日 10:33
 * @description 腾讯钱包账户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxWalletInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long Id;
    private String custId;
    // '钱包账户名称'
    private String walletName;
    // 腾讯钱包id
    private Long walletId;
    // 代理商id
    private Long agentId;
    // 腾讯钱包代理商名称
    private String txAgentName;
    // 绑定的广告账户数量
    private Integer bindAdvertiserCnt;
}
