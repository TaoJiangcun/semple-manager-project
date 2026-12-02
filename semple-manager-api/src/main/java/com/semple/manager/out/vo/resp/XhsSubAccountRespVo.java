package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年09月01日 17:21
 * @description 小红书子账户信息
 */
@Data
public class XhsSubAccountRespVo {
    // 子账号id
    private String virtualSellerId;
    // 子账号名称
    private String virtualSellerName;
    // 子账号状态
    private String virtualSellerStatus;
    // 子账号创建时间
    private String createTime;

    // 广告主用户id
    private String brandUserId;
    // 广告主账户名称
    private String brandUserName;
    // 	广告主账号类型
    private String brandType;
    // 广告主账号状态
    private String brandStatus;
    // 广告主主体名称
    private String companyName;
    //投放账号ID
    private Long advertiserId;
}
