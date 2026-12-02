package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/4/22 16:12
 * @description: 小红书账户列表分页
 */
@Data
public class XhsAdvertiserAcctInfoPageReqVo {

    private String custId;

    private String subAdvertiserName;

    private Integer pageIndex;

    private Integer pageSize;

    private Long corporateId;
}
