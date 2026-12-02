package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.MessageType;
import com.semple.manager.base.vo.resp.QueryMessageTypeRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface MessageTypeService
 * @date 2024/8/26
 * @description 消息类型
 */
public interface MessageTypeService extends IService<MessageType> {

    List<QueryMessageTypeRespVo> findAll();
}
