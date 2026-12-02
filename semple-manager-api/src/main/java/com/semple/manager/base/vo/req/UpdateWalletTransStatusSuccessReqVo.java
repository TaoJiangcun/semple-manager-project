package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName UpdateTransStatusSuccessReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/29 10:13
 * @Version 1.0
 */
@Data
public class UpdateWalletTransStatusSuccessReqVo implements Serializable {


    //交易id
    private String id;

    //备款账户id
    private String customerReserveId;

    //交易凭证
    private String tranVoucher;

    //交易凭证list
    private List<String> tranVouchers;

    //交易编号
    private String transNo;

    //交易状态
    private Integer tranStatus;

    //失败原因
    private String reason;

    //返点后金额
    private BigDecimal reabteAmount;

    //真实支付后金额
    private BigDecimal truthAmount;

    private BigDecimal payRebateAmount;

    private BigDecimal collectRebateAmount;

    private String tranTime;

    private String bizRequestNo;

    //交易类型
    private Integer transType;

    private List<AddWalletTransRecordDetailReqVo> detailList;

    private List<AddWalletTransRecordCapitalReqVo> capitalList;
}
