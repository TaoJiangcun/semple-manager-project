package com.semple.manager.base.vo.req;


import lombok.Data;

import java.util.List;

@Data
public class SubmitRefundReqVo {

    //所属客户
    private String custId;

    //资金账户id
    private String customerReserveId;

    //广告账户id
    private Long advertiserId;

    //公司id
    private Long corporateId;

    //退款列表
    private List<RefundReqVo> refundList;
}
