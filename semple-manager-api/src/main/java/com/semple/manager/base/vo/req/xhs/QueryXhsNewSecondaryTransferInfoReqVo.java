package com.semple.manager.base.vo.req.xhs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/20 15:05
 * @description: 小红书补录订单查询入参
 */
@Data
public class QueryXhsNewSecondaryTransferInfoReqVo {

    /**
     * 交易类型 {@link TransferTypeEnum#getType()}
     */
    @NotNull(message = "交易类型不能为空")
    private Integer transferType;

    /**
     * 客户id
     */
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    /**
     * 子账户id
     */
    @NotBlank(message = "子账户id不能为空")
    private String subAdvertiserId;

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
//    @NotBlank(message = "资金账户不能为空")
    private String customerReserveId;

    /**
     * 交易凭证
     */
    private String payVoucher;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 返点政策（仅用在充值场景 需要能手动编辑返点）
     */
    @JsonIgnore
    private String rebatePoint;

    //============= 提交时用 =============
    /**
     * 手动添加退款单
     */
    private List<XhsTransactionDetailsPointReqVo> pointReqVoList;

    /**
     * 是否改变资金账户余额 0:不改变  1:改变
     */
    private Integer changeFundAccount;

    /**
     * 创建人
     */
    @JsonIgnore
    private String userId;

}
