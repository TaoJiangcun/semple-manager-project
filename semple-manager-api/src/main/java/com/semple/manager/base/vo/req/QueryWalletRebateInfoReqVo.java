package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryRebateInfoReqVo
 * @Description 查询钱包id返点信息请求参数
 * @Author aofaming
 * @Date 2024/8/30 11:10
 * @Version 1.0
 */
@Data
public class QueryWalletRebateInfoReqVo implements Serializable {

    private String custId;

    private Long agentId;

    private Long acctTypeId;

    private List<Long> walletId;
}
