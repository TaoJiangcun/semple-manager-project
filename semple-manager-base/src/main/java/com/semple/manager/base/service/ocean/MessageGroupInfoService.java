package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.MessageGroupInfo;
import com.semple.manager.base.vo.req.AddMessageGroupInfoReqVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryMessageGroupInfoRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface MessageGroupInfoService
 * @date 2024/8/26
 * @description 消息群信息
 */
public interface MessageGroupInfoService extends IService<MessageGroupInfo>  {
    List<QueryMessageGroupInfoRespVo> findAll(Long corporateId, Long id, Long messageTypeId);

    Boolean insert(String createBy, Long corporateId, List<AddMessageGroupInfoReqVo> addMessageGroupInfoReqVos);


    /***
     * 根据飞书群名获群信息
     * @param corporateId
     * @param messageTypeName
     * @return
     */
    List<MessageGroupInfoRespVo> getByMsgType(Long corporateId, String messageTypeName);

    /**
     * 查询消息设置（代理商配置逻辑，代理商有配置就取代理商配置 没有就取平台配置）
     * @param corporateId
     * @param messageTypeName
     * @return
     */
    MessageGroupInfoRespVo queryMessageInfo(Long corporateId, String messageTypeName);
}
