package com.semple.manager.base.bean.ocean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("agent_reserve_acct_update_record")
public class AgentReserveAcctUpdateRecord extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;


    //所属代理商
    private Long agentId;


    //备款账户id
    private String reserveFundId;


    //交易金额
    private BigDecimal amount;
    
    //资金操作类型 1加款 2减款
    private Integer optType;

    //操作原因
    private String reason;


    /***
     * 版本
     */
    @Version
    private Integer version;
}
