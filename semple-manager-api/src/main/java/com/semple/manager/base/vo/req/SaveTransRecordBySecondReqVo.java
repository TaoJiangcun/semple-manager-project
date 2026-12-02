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
public class SaveTransRecordBySecondReqVo {

    /**
     * 转账类型 {@link TransferTypeEnum#getCode()}
     */
    @NotBlank(message = "转账类型不能为空")
    private String transferType;

    /**
     * 转账单号
     */
    @NotBlank(message = "转账单号不能为空")
    private String transferSerial;

    /**
     * 客户id
     */
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    /**
     * 代理商id（当前平台2级代理商）
     */
    @NotNull(message = "代理商id不能为空")
    private Long agentId;

    /**
     * 转入账户id
     */
    private Long tranInAdvId;

    /**
     * 转出账户id
     */
    private Long tranOutAdvId;

    /**
     * 金额
     */
    @NotBlank(message = "金额不能为空")
    private String amount;

    /**
     * 操作时间 （格式:yyyy-MM-dd HH:mm:ss）
     */
    @NotBlank(message = "操作时间不能为空")
    private String tranTime;

    /**
     * 资金账户
     */
    private String customerReserveId;

    /**
     * 交易凭证
     */
    private String payVoucher;

    /**
     * 是否改变资金账户余额 0:不改变  1:改变
     */
    @NotNull(message = "资金选项不能为空")
    private Integer changeFundAccount;


//    /**
//     * 返点政策（仅用在充值场景 需要能手动编辑返点）
//     */
//    @JsonIgnore
//    private String rebatePoint;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 退款|转账时，手动补充信息
     */
    @JsonIgnore
    private TransactionDetailsReqVo transactionDetailsReqVo;

    /**
     * 适配前端，把上面customerReserveId和transactionDetailsReqVo数据都放在这个里面，自己抽取
     * key是打款账户id+收款账户id
     */
    private Map<String, List<TransactionDetailsPointReqVo>> pointReqVoListMap;
}
