package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AgentReserveUpdateRecordRespVo implements Serializable {


    private String id;

    //所属代理商
    private Long agentId;

    //所属代理商名称
    private String agentName;

    //所属资金账户id
    private String reserveFundId;

    //资金账户名称
    private String reserveFundName;

    //金额
    private BigDecimal amount;

    //资金操作类型 1加款 2减款
    private String optType;

    //操作原因
    private String reason;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;

    //凭证截图
    private List<String> fileList;
}
