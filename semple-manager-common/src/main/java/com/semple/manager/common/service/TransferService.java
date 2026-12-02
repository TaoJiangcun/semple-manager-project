package com.semple.manager.common.service;

import com.semple.manager.out.vo.req.UserRechargeReqVo;
import com.semple.manager.out.vo.req.UserRefundReqVo;
import com.semple.manager.out.vo.resp.RpaCallbackReqVo;

import java.math.BigDecimal;

/**
 * @ClassName TransferService
 * @Description 转账交易
 * @Author aofaming
 * @Date 2024/5/22 15:50
 * @Version 1.0
 */
public interface TransferService {

    void callback(RpaCallbackReqVo reqVo);
}
