package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/***
 * 巨量钱包余额预警设置请求vo
 */
@Data
public class WalletBalanceReqVo implements Serializable {

    //代理商id
    private String agentId;

    //钱包业务线
    private List<String> platforms;

    //预警余额
    private BigDecimal balance;

    //预警通知飞书群id
    private String groupId;
}
