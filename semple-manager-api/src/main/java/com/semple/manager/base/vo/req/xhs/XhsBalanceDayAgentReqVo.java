package com.semple.manager.base.vo.req.xhs;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/7 10:30
 * @description:
 */
@Data
public class XhsBalanceDayAgentReqVo extends PageReqVo {

    /**
     * 公司id
     */
    private Long corporateId;
}
