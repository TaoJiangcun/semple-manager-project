package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdatePlatformTransferReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 10:18
 * @Version 1.0
 */
@Data
public class UpdatePlatformTransferReqVo implements Serializable {


    /**
     * 交易状态
     */
    private String tranStatus;

    /**
     * 交易凭证
     */
    private String tranVoucher;


    /**
     * 失败原因
     */
    private String reason;


    private String id;


    private String returnPointType;


    /**
     * 交易id
     */
    private String tranId;
}
