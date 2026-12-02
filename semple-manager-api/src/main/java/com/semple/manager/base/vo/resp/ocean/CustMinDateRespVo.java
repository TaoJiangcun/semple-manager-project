package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

import java.util.Date;

/**
 * @author zengzhewen
 * @date 2026/1/15 17:39
 * @description: 客户最早时间（开户、支付）
 */
@Data
public class CustMinDateRespVo {

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 时间
     */
    private Date minTime;
}
