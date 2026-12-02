package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年03月04日 15:20
 * @description 巨量钱包账户信息
 */
@Data
@TableName("wallet_acct_info")
public class WalletAcctInfo extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link CustomerInfo#getId}
     */
    private String custId;

    /**
     * 钱包账户名称
     */
    private String walletName;

    /**
     * 钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 代理商ID {link AgentInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 业务线
     */
    private String businessLines;
}
