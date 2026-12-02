package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.RecipientContentType;
import com.semple.manager.base.bean.ocean.RecipientReceivedNotification;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.RecipientContentTypeMapper;
import com.semple.manager.base.mapper.ocean.RecipientReceivedNotificationMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.RecipientReceivedNotificationService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRecipientReceivedNotificationReqVo;
import com.semple.manager.base.vo.resp.xhs.RecipientReceivedNotificationRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName RecipientReceivedNotificationServiceImpl
 * @Author feilong
 * @Date 2026/5/13 11:16
 * @Description
 */
@Service
public class RecipientReceivedNotificationServiceImpl extends ServiceImpl<RecipientReceivedNotificationMapper, RecipientReceivedNotification> implements RecipientReceivedNotificationService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private RecipientContentTypeMapper recipientContentTypeMapper;

    @Override
    @Transactional
    public boolean saveOrUpdate(Long recipientInfoId, List<AddRecipientReceivedNotificationReqVo> addRecipientReceivedNotificationReqVos, String userId) {
        List<RecipientReceivedNotification> recipientReceivedNotifications = new ArrayList<>();
        List<RecipientReceivedNotification> recipientReceivedNotificationsUpdate = new ArrayList<>();
        addRecipientReceivedNotificationReqVos.forEach(addRecipientReceivedNotificationReqVo -> {
            String[] messageRecipients = addRecipientReceivedNotificationReqVo.getMessageRecipient().split(",");
            // 判断消息接收人是否重复
            List<String> newMessageRecipients = Arrays.stream(messageRecipients).distinct().collect(Collectors.toList());
            if (messageRecipients.length!=newMessageRecipients.size()){
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"消息接收人不能重复");
            }
            // 判断是更新还是新增
            if (addRecipientReceivedNotificationReqVo.getId() != null) {
                // 更新
                RecipientReceivedNotification recipientReceivedNotification = this.getById(addRecipientReceivedNotificationReqVo.getId());
                if (recipientReceivedNotification == null){
                    throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"更新是失败,为找到要更新的记录");
                }
                recipientReceivedNotification.setMessageRecipientContentType(addRecipientReceivedNotificationReqVo.getMessageRecipientContentType());
                recipientReceivedNotification.setMessageRecipient(addRecipientReceivedNotificationReqVo.getMessageRecipient());
                recipientReceivedNotification.setUpdateBy(userId);
                recipientReceivedNotificationsUpdate.add(recipientReceivedNotification);
            } else {
                // 新增
                RecipientReceivedNotification recipientReceivedNotification = new RecipientReceivedNotification();
                recipientReceivedNotification.setRecipientInfoId(recipientInfoId);
                recipientReceivedNotification.setMessageRecipientContentType(addRecipientReceivedNotificationReqVo.getMessageRecipientContentType());
                recipientReceivedNotification.setMessageRecipient(addRecipientReceivedNotificationReqVo.getMessageRecipient());
                recipientReceivedNotification.setCreateBy(userId);
                recipientReceivedNotification.setUpdateBy(userId);
                recipientReceivedNotifications.add(recipientReceivedNotification);
            }
        });
        if (!CollectionUtils.isEmpty(recipientReceivedNotifications)){
            this.saveBatch(recipientReceivedNotifications);
        }
        if (!CollectionUtils.isEmpty(recipientReceivedNotificationsUpdate)){
            this.updateBatchById(recipientReceivedNotificationsUpdate);
        }
        return true;
    }

    @Override
    public boolean delete(List<Long> ids,String userId) {
        LambdaUpdateWrapper<RecipientReceivedNotification> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(RecipientReceivedNotification::getId, ids)
                .set(RecipientReceivedNotification::getCreateBy, userId)
                .set(RecipientReceivedNotification::getDeleted, 0);
        return this.update(updateWrapper);
    }

    @Override
    public List<RecipientReceivedNotificationRespVo> list(Long recipientInfoId) {
        LambdaQueryWrapper<RecipientReceivedNotification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecipientReceivedNotification::getRecipientInfoId, recipientInfoId)
                .eq(RecipientReceivedNotification::getDeleted, 1);
        List<RecipientReceivedNotification> list = this.list(queryWrapper);
        List<RecipientReceivedNotificationRespVo> recipientReceivedNotificationRespVos = Collections.emptyList();
        if (!CollectionUtils.isEmpty(list)){
            // 处理用户信息
            List<String> userIds = list.stream().flatMap(recipientReceivedNotification ->Arrays.stream(recipientReceivedNotification.getMessageRecipient().split(","))).distinct().collect(Collectors.toList());
            List<SysUser> sysUsers = sysUserMapper.selectBatchIds(userIds);
            Map<String, String> userMap;
            if (!CollectionUtils.isEmpty(sysUsers)){
                userMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
            } else {
                userMap = Collections.emptyMap();
            }
            List<RecipientContentType> recipientContentTypes = recipientContentTypeMapper.selectList(new LambdaQueryWrapper<>(RecipientContentType.class).eq(RecipientContentType::getDeleted, 1));
            Map<Integer, String> contentTypeMap;
            if (!CollectionUtils.isEmpty(recipientContentTypes)){
                contentTypeMap = recipientContentTypes.stream().collect(Collectors.toMap(RecipientContentType::getId, RecipientContentType::getName));
            } else {
                contentTypeMap = Collections.emptyMap();
            }
            recipientReceivedNotificationRespVos = list.stream().map(recipientReceivedNotification -> {
                RecipientReceivedNotificationRespVo recipientReceivedNotificationRespVo = new RecipientReceivedNotificationRespVo();
                recipientReceivedNotificationRespVo.setId(recipientReceivedNotification.getId());
                // 将用户ID转换为用户名，构建 Map<userId, userName>
                Map<String, String> messageRecipientMap = Arrays.stream(recipientReceivedNotification.getMessageRecipient().split(","))
                        .map(String::trim)
                        .filter(userId -> !userId.isEmpty())
                        .distinct()
                        .collect(Collectors.toMap(
                                userId -> userId,
                                userId -> {
                                    String userName = userMap.get(userId);
                                    return userName != null ? userName : "";
                                }
                        ));

                recipientReceivedNotificationRespVo.setMessageRecipient(messageRecipientMap);
                Map<Integer, String> messageRecipientContentTypeMap = Arrays.stream(recipientReceivedNotification.getMessageRecipientContentType().split(","))
                                .map(String::trim)
                        .filter(contentTypeId -> !contentTypeId.isEmpty())
                        .distinct()
                        .collect(Collectors.toMap(
                                Integer::parseInt,
                                contentTypeId -> {
                                    String contentTypeName = contentTypeMap.get(Integer.parseInt(contentTypeId));
                                    return contentTypeName != null ? contentTypeName : "";
                                }
                        ));
                recipientReceivedNotificationRespVo.setMessageRecipientContentType(messageRecipientContentTypeMap);
                return recipientReceivedNotificationRespVo;
            }).collect(Collectors.toList());
        }
        return recipientReceivedNotificationRespVos;
    }
}
