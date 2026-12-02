package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/4 15:19
 * @description: 钱包转账查询
 */
@Data
public class QueryWalletTransferInfoReqVo {
    /**
     * 代理商账户id，acct_type_info表acct_id
     */
    @NotNull(message = "代理商账户id不能为空")
    private Long acctId;

    /**
     * 转账单号
     */
    @NotBlank(message = "转账单号不能为空")
    private String transferSerial;

//    /**
//     * 目标账户id列表，仅用在转账场景，没查到充值记录的时候，计算充值记录信息需要指定资金账户id
//     * key：目标账户id
//     * value：目标账户id对应的资金账户id
//     */
//    private Map<String, String> targetAccountIdMap;

}
