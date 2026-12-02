package com.semple.manager.base.vo.req;


import lombok.Data;

@Data
public class UpdateTransferStatusReqVo {

    private String id;

    //交易凭证
    private String tranVoucher;

    //交易编号
    private String transNo;

    //公司id
    private Long corporateId;
}
