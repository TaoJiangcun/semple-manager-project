package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月17日 21:53
 * @description未及时申述消息提醒
 */
@Data
public class AppealReminderMessageReqVo {
    private Integer hour;

    private String groupId;
}
