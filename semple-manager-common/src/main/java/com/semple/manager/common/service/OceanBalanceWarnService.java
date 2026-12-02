package com.semple.manager.common.service;

/***
 * 巨量账户余额预警
 */
public interface OceanBalanceWarnService {


    /***
     * 代理商账户余额预警
     * @param corporateId
     */
    void agentBalanceWarn(Long corporateId);
}
