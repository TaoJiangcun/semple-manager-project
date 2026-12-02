package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.MessageType;
import com.semple.manager.base.mapper.ocean.MessageTypeMapper;
import com.semple.manager.base.service.ocean.MessageTypeService;
import com.semple.manager.base.vo.resp.QueryMessageTypeRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className MessageTypeServiceImpl
 * @date 2024/8/26
 * @description 消息类型服务实现类
 */
@Service
public class MessageTypeServiceImpl extends ServiceImpl<MessageTypeMapper, MessageType> implements MessageTypeService {
    @Autowired
    private MessageTypeMapper messageTypeMapper;
    @Override
    public List<QueryMessageTypeRespVo> findAll() {
        return messageTypeMapper.list();
    }
}
