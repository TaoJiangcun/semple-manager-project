package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/3/4 17:03
 * @description: 保存钱包补录
 */
@Data
public class SaveWalletTransRecordReqVo {

    /**
     * 代理商账户id，acct_type_info表acct_id
     */
    private Long acctId;

    /**
     * 代理商账户id，用于鉴权
     */
    private String transferSerial;

    /**
     * 是否改变资金账户余额 0:不改变  1:改变
     */
    private Integer changeFundAccount;

    /**
     * 资金账户ID（仅用在充值场景 并且 对公对私账户都配置的场景）
     * 用于获取返点政策和返点类型计算实付金额
     */
    @JsonIgnore
    private String fundAccountId;

    /**
     * 返点政策（仅用在充值场景 需要能手动编辑返点）
     */
    @JsonIgnore
    private String rebatePoint;

    /**
     * 退款|转账时，手动补充信息
     */
    @JsonIgnore
    private TransactionWalletDetailsReqVo transactionDetailsReqVo;

    /**
     * 适配前端，把上面fundAccountId和transactionDetailsReqVo数据都放在这个里面，自己抽取
     * key是子钱包id
     */
    private Map<Long, List<TransactionDetailsPointReqVo>> pointReqVoListMap;
}
