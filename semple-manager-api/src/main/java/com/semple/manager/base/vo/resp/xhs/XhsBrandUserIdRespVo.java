package com.semple.manager.base.vo.resp.xhs;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/3/25 16:13
 * @description: 小红书主体信息
 */
@Data
@AllArgsConstructor
public class XhsBrandUserIdRespVo {

    /**
     * 投放账号id
     */
    private Long advertiserId;

    /**
     * 广告主userId
     */
    private String brandUserId;

    /**
     * 广告主主体名称
     */
    private String companyName;
}
