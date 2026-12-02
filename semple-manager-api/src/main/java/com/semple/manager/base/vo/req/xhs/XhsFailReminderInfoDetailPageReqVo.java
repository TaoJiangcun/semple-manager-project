package com.semple.manager.base.vo.req.xhs;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/3/24 11:09
 * @description:
 */
@Data
public class XhsFailReminderInfoDetailPageReqVo extends PageReqVo {

    /**
     * 规则ID
     */
    private Long reminderId;

    /**
     * 触发时间（格式:yyyy-MM-dd HH:mm:ss）
     */
    private String triggerTime;

    /**
     * 客户id
     */
    private String custId;
}
