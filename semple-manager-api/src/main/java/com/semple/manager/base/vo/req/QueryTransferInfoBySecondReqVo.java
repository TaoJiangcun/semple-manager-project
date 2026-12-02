package com.semple.manager.base.vo.req;

import com.semple.manager.utils.enums.TransferTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/2 16:47
 * @description: 手获取转账记录 2代入参
 */
@Data
public class QueryTransferInfoBySecondReqVo {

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
     * 公司id
     */
    private Long corporateId;

}
