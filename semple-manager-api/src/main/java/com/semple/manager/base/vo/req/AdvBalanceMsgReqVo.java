package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AdvBalanceMsgReqVo implements Serializable {

    //代理商id
    private String agentId;

    //账户类型id
    private List<String> acctTypeIds;

    //预警余额
    private BigDecimal balance;

    //预警通知飞书群id
    private String groupId;
}
