package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.utils.enums.TransferTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author zzw
 * @date 2025/1/12 1:11
 * @description: 手动补录订单入参
 */
@Data
public class SaveTransRecordReqVo {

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

    /**
     * 转账日期 yyyy-MM-dd
     */
    @NotBlank(message = "转账日期不能为空")
    private String queryDateStr;

    /**
     * 转账类型 {@link TransferTypeEnum#getCode()}
     */
    @NotBlank(message = "转账类型不能为空")
    private String transferType;

    /**
     * 是否改变资金账户余额 0:不改变  1:改变
     */
    @NotNull(message = "资金选项不能为空")
    private Integer changeFundAccount;

    /**
     * 扣除资金备注
     */
    private String deductFundRemark;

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
    private TransactionDetailsReqVo transactionDetailsReqVo;

    /**
     * 适配前端，把上面fundAccountId和transactionDetailsReqVo数据都放在这个里面，自己抽取
     * key是打款账户id+收款账户id
     */
    private Map<String, List<TransactionDetailsPointReqVo>> pointReqVoListMap;

    /**
     * 创建人
     */
    @JsonIgnore
    private String userId;

    private Long corporateId;
}
