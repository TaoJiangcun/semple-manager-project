package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:46
 * @description:
 */
@Data
public class CustFollowUpDataAllRespVo {

    /**
     * 员工名称
     */
    private String userName;

    /**
     * 新增商机数：统计时间内，商机负责人创建的商机数量
     *
     */
    private String quota1;

    /**
     * 已开户主体：先找商机绑定的客户（可能多个），然后客户在指定日期新建了客户，那么这个开户主体数就+1。
     *               （这个商机必须是首次开户的，一个商机只会存在同一个首次开户的日期，已开户的后面别的日期不参与计算）
     */
    private String quota2;

    /**
     * 已充值主体：同上，不过是找商机绑定的客户对应的广告账户“首次充值”日期，如果当日是首冲的话，主体数+1
     */
    private String quota3;

    /**
     * 已消耗主体 同上，不过是查询广告账户消耗表
     */
    private String quota4;

    /**
     * 已充值金额 基于第2步（已开户主体）结果，查询当日已开户商机（当天开户的商机），然后商机（商机对应客户对应广告账户）+日期范围 查询交易记录充值金额
     */
    private String quota5;

    /**
     * 已消耗金额 基于第2步（已开户主体）结果，查询当日已开户商机（当天开户的商机），然后商机（商机对应客户对应广告账户）+日期范围 查询消耗报表金额
     */
    private String quota6;

    /**
     * 总商机数 员工创建的商机总数（该数据不会根据统计时间进行变更）
     */
    private String quota7;

    /**
     * 总消耗金额 查询消耗报表，员工负责的广告账户的消耗总额（员工是广告账户客户所属负责人的）
     */
    private String quota8;
}
