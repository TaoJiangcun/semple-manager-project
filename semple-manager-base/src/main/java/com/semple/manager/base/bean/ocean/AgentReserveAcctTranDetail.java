package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("agent_reserve_acct_tran_detail")
public class AgentReserveAcctTranDetail extends BaseEntity{

    @TableId(type= IdType.AUTO)
    private Long id;


    /**
     * 所属备款账户id
     */
    private String reserveFundId;


    /***
     * 交易类型 TRAN_TYPE_INIT 初始化 TRAN_TYPE_MANUAL 手动
     */
    private String tranType;


    /***
     * 交易编号
     */
    private String tranNo;


    /***
     * 备款账户即时总金额
     */
    private BigDecimal totalAmount;


    /***
     * 交易金额
     */
    private BigDecimal tranAmount;


    /***
     * 平台id
     */
    private String platformId;
}
