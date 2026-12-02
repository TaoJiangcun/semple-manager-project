package com.semple.manager.payrecord.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.payrecord.bean.MessageGroupInfo;

/**
 * @author zengzhewen
 * @date 2025/6/26 16:21
 * @description: 消息群设置
 */
public interface MessageGroupInfoService extends IService<MessageGroupInfo> {

    /**
     * 查询消息设置（代理商配置逻辑，代理商有配置就取代理商配置 没有就取平台配置）
     * @param corporateId
     * @param messageTypeName
     * @param platformId
     * @param agentId
     * @return
     */
    MessageGroupInfoRespVo queryMessageInfo(Long corporateId, String messageTypeName);
}
