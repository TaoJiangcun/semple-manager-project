package com.semple.manager.base.vo.req;

import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordDetailReqVo;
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
public class UpdateTransStatusSuccessReqVo implements Serializable {


    //交易id
    private String id;

    //备款账户id
    private String customerReserveId;

    //交易凭证
    private String tranVoucher;

    //交易编号
    private String transNo;


    //资金类型
    private String tranCapitalType;

    //交易状态
    private Integer tranStatus;

    //转账交易唯一编号
    private String bizRequestNo;

    //返点后金额
    private BigDecimal reabteAmount;

    //真实支付后金额
    private BigDecimal truthAmount;

    private BigDecimal payRebateAmount;

    private BigDecimal collectRebateAmount;

    private String tranTime;

    private String reason;

    //交易类型
    private Integer transType;

    private List<AddTransRecordDetailReqVo> detailList;

    private List<AddTransRecordCapitalReqVo> capitalList;

    /**
     * 小红书转账详情
     */
    private List<AddXhsTransRecordDetailReqVo> xhsDetailList;



}
