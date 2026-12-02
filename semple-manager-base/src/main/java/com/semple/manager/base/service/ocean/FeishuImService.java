package com.semple.manager.base.service.ocean;

import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface FeishuImService
 * @date 2024/9/5
 * @description 飞书消息服务
 */
public interface FeishuImService {

    /***
     * @author feilong
     * @description //获取飞书用户或者机器人的群组列表
     * @date  2024/9/5 上午9:46
     * @param corporateId 公司id
     * @return * @return {@link FeiShuGetChatListRespVo }
     **/
    FeiShuGetChatListRespVo getUserOrBotGroupList(Long corporateId, String pageToken);


    /**
     * @param corporateId
     * @param chatId
     * @param title
     * @param message
     * @param isGroup  true群消息
     * @author longfei
     * @date 2024-10-09 09:56:07
     */
    Boolean sendMessage(Long corporateId, String chatId, String title, String message,Boolean isGroup);
}
