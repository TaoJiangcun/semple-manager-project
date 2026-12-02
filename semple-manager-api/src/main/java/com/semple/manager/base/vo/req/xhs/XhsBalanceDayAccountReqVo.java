package com.semple.manager.base.vo.req.xhs;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/7 10:30
 * @description:
 */
@Data
public class XhsBalanceDayAccountReqVo extends PageReqVo {

    /**
     * 子账户ID
     */
    private String subAdvertiserId;

    /**
     * 子账户名称
     */
    private String subAdvertiserName;

    /**
     * 公司id
     */
    private Long corporateId;
}
