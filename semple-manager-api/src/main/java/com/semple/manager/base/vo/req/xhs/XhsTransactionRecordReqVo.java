package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import java.util.List;

/**
 * 小红书资金流水消耗批量查询请求参数。
 *
 * @author zengzhewen
 */
@Data
public class XhsTransactionRecordReqVo {
    /**
     * 小红书 token。
     */
    private String token;
    /**
     * 代理商主账号ID。
     */
    private String userId;
    /**
     * 子账号ID列表。
     */
    private List<String> virtualSellerIds;
    /**
     * 开始日期。
     */
    private String startTime;
    /**
     * 结束日期。
     */
    private String endTime;
    /**
     * 页码。
     */
    private Integer page;
    /**
     * 每页数量。
     */
    private Integer pageSize;
    /**
     * 日期口径。
     */
    private Integer dateKey;
    /**
     * 钱包类型。
     */
    private List<Integer> walletTypeList;
    /**
     * 交易类型。
     */
    private List<Integer> tradeTypeList;
}
