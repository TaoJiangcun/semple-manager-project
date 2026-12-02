package com.semple.manager.payrecord.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.payrecord.bean.MessageGroupInfo;
import com.semple.manager.payrecord.mapper.MessageGroupInfoMapper;
import com.semple.manager.payrecord.service.MessageGroupInfoService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/6/26 16:21
 * @description: 消息群设置
 */
@Service
public class MessageGroupInfoServiceImpl extends ServiceImpl<MessageGroupInfoMapper, MessageGroupInfo> implements MessageGroupInfoService {

    @Override
    public MessageGroupInfoRespVo queryMessageInfo(Long corporateId, String messageTypeName) {
        List<MessageGroupInfoRespVo> list = baseMapper.getByMsgType(corporateId, messageTypeName);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }
}
