package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/6/17 17:48
 * @description: 巨量消耗接口入参
 */
@Data
public class OceanConsumeReqVo {

    /**
     * 账户id（对应巨量那边代理商id）
     */
    private Long acctId;

    /**
     * 查询日期
     */
    private String queryDay;

    /**
     * 广告账户id列表
     */
    private List<Long> advertiserIdList;

    /**
     * token
     */
    private String accessToken;
}
