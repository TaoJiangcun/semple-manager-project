package com.semple.manager.base.bean.ocean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("agent_reserve_acct")
public class AgentReserveAcct extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;


    /**
     * 所属代理商
     */
    private Long agentId;


    /***
     * 备款账户名称
     */
    private String name;


    /***
     * 备款账户金额
     */
    private BigDecimal reserveAmount;


    /***
     * 版本
     */
    @Version
    private Integer version;
}
