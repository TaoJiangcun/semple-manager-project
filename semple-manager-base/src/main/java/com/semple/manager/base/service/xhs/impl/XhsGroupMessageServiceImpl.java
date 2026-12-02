package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.xhs.XhsGroupMessage;
import com.semple.manager.base.enums.XhsGroupMessageTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.xhs.XhsGroupMessageMapper;
import com.semple.manager.base.service.xhs.XhsGroupMessageService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.SaveXhsGroupMessageReqVo;
import com.semple.manager.base.vo.req.xhs.UpdateXhsGroupMessageReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @ClassName XhsGroupMessageServiceImpl
 * @Author feilong
 * @Date 2026/3/30 17:20
 * @Description
 */
@Service
public class XhsGroupMessageServiceImpl extends ServiceImpl<XhsGroupMessageMapper, XhsGroupMessage> implements XhsGroupMessageService {
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean saveXhsGroupMessage(Long corporateId,String userId, SaveXhsGroupMessageReqVo reqVo) {
        if (reqVo.getGroupMessageType().equals(2) && StringUtils.isEmpty(reqVo.getPassphrase())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "发送口令不可为空");
        }
        XhsGroupMessage xhsGroupMessage = null;
        LambdaQueryWrapper<XhsGroupMessage> queryWrapper = new LambdaQueryWrapper<>();
        if (reqVo.getGroupMessageType().equals(1)) {
            queryWrapper.eq(XhsGroupMessage::getCorporateId, corporateId)
                    .eq(XhsGroupMessage::getGroupMessageType, reqVo.getGroupMessageType())
                    .eq(XhsGroupMessage::getDeleted, 1);
        } else {
            queryWrapper.eq(XhsGroupMessage::getCorporateId, corporateId)
                    .eq(XhsGroupMessage::getGroupMessageType, reqVo.getGroupMessageType())
                    .eq(XhsGroupMessage::getPassphrase, reqVo.getPassphrase())
                    .eq(XhsGroupMessage::getDeleted, 1);
        }
        xhsGroupMessage = this.getOne(queryWrapper);
        if (xhsGroupMessage != null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该群聊消息已存在");
        }
        xhsGroupMessage = new XhsGroupMessage();
        xhsGroupMessage.setCorporateId(corporateId);
        xhsGroupMessage.setGroupMessageType(reqVo.getGroupMessageType());
        xhsGroupMessage.setIsOpen(reqVo.getIsOpen());
        xhsGroupMessage.setContent(reqVo.getContent());
        xhsGroupMessage.setCreateBy(userId);
        if (reqVo.getGroupMessageType().equals(2)){
            this.syncRedis(xhsGroupMessage);
        }
        return this.save(xhsGroupMessage);

    }

    @Override
    public boolean updateXhsGroupMessage(Long corporateId, String userId,UpdateXhsGroupMessageReqVo reqVo) {
        XhsGroupMessage xhsGroupMessage = this.getById(reqVo.getId());
        if (xhsGroupMessage == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "记录不存在");
        }
        xhsGroupMessage.setCorporateId(corporateId);
        xhsGroupMessage.setIsOpen(reqVo.getIsOpen());
        xhsGroupMessage.setContent(reqVo.getContent());
        xhsGroupMessage.setUpdateBy(userId);
        if (xhsGroupMessage.getGroupMessageType().equals(2)){
            this.syncRedis(xhsGroupMessage);
        }
        return this.updateById(xhsGroupMessage);
    }

    @Override
    public boolean deletedById(String userId, Long id) {
        return this.update(new LambdaUpdateWrapper<>(XhsGroupMessage.class).eq(XhsGroupMessage::getId,id).set(XhsGroupMessage::getDeleted,0).set(XhsGroupMessage::getUpdateBy,userId));
    }

    @Override
    public Page<QueryXhsGroupMessageRespVo> queryXhsGroupMessagePage(Long corporateId, Integer pageIndex, Integer pageSize) {
        Page<QueryXhsGroupMessageRespVo> queryXhsGroupMessageRespVos = baseMapper.queryXhsGroupMessagePage(new Page<>(pageIndex, pageSize),corporateId);
        if (!CollectionUtils.isEmpty(queryXhsGroupMessageRespVos.getRecords())) {
            queryXhsGroupMessageRespVos.getRecords().forEach(queryXhsGroupMessageRespVo -> {
                queryXhsGroupMessageRespVo.setGroupMessageTypeName(XhsGroupMessageTypeEnum.getByCode(queryXhsGroupMessageRespVo.getGroupMessageType()).getValue());
            });
        }
        return queryXhsGroupMessageRespVos;
    }

    @Override
    public QueryXhsGroupMessageRespVo queryXhsGroupMessageById(Long corporateId, Long id) {
        QueryXhsGroupMessageRespVo queryXhsGroupMessageRespVo = baseMapper.queryXhsGroupMessageById(corporateId, id);
        if (queryXhsGroupMessageRespVo != null) {
            queryXhsGroupMessageRespVo.setGroupMessageTypeName(XhsGroupMessageTypeEnum.getByCode(queryXhsGroupMessageRespVo.getGroupMessageType()).getValue());
        }
        return queryXhsGroupMessageRespVo;
    }

    @Override
    public QueryXhsGroupMessageRespVo queryXhsGroupMessage(Long corporateId, Integer groupMessageType, String passphrase) {
        QueryXhsGroupMessageRespVo queryXhsGroupMessageRespVo = baseMapper.queryXhsGroupMessage(corporateId, groupMessageType, passphrase);
        if (queryXhsGroupMessageRespVo != null) {
            queryXhsGroupMessageRespVo.setGroupMessageTypeName(XhsGroupMessageTypeEnum.getByCode(queryXhsGroupMessageRespVo.getGroupMessageType()).getValue());
        }
        return queryXhsGroupMessageRespVo;
    }

    private void syncRedis(XhsGroupMessage xhsGroupMessage) {
        if (xhsGroupMessage.getGroupMessageType().equals(1)) {
            return;
        }
        // 处理口令去除字符串中[],[],空格
        String cleanedPassphrase = xhsGroupMessage.getPassphrase().replaceAll("[\\[\\]\\s]", "");
        String key = String.format(RedisKeyConstant.XHS_GROUP_MESSAGE_KEY, xhsGroupMessage.getCorporateId());
        // 判断是否存在
        if (!redisUtils.exists(key) && xhsGroupMessage.getIsOpen().equals(1)) {
            redisUtils.lpush(key, cleanedPassphrase);
        } else {
            List<String> passphraseList = redisUtils.lrange(key, 0, -1);
            if (passphraseList.contains(cleanedPassphrase) && xhsGroupMessage.getIsOpen().equals(2)) {
                redisUtils.lrem(key, cleanedPassphrase);
            } else if (!passphraseList.contains(cleanedPassphrase) && xhsGroupMessage.getIsOpen().equals(1)) {
                redisUtils.lpush(key, cleanedPassphrase);
            }
        }
    }
}
