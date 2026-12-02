package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.MessageGroupInfo;
import com.semple.manager.base.bean.ocean.MessageType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerPrivatePayRecordMapper;
import com.semple.manager.base.mapper.ocean.MessageGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.MessageTypeMapper;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddMessageGroupInfoReqVo;
import com.semple.manager.base.vo.req.PrivatePayMsgConfigReqVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryMessageGroupInfoRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className MessageGroupInfoServiceImpl
 * @date 2024/8/26
 * @description 消息群信息服务实现类
 */
@Service
@Slf4j
public class MessageGroupInfoServiceImpl extends ServiceImpl<MessageGroupInfoMapper, MessageGroupInfo> implements MessageGroupInfoService {

    @Autowired
    private MessageGroupInfoMapper messageGroupInfoMapper;

    @Autowired
    private MessageTypeMapper messageTypeMapper;

    @Autowired
    private FeiShuImFeignService feiShuImFeignService;

    @Autowired
    private CustomerPrivatePayRecordMapper customerPrivatePayRecordMapper;

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 定时任务缓存
     */
    private Map<Long, ScheduledThreadPoolExecutor> SCHEDULED_THREADPOOL_EXECUTOR_MAP = new HashMap<>();

    @Override
    public List<QueryMessageGroupInfoRespVo> findAll(Long corporateId, Long id, Long messageTypeId) {
        return messageGroupInfoMapper.findAll(corporateId, id, messageTypeId);
    }

    @Override
    public Boolean insert(String createBy, Long corporateId, List<AddMessageGroupInfoReqVo> addMessageGroupInfoReqVos) {
        addMessageGroupInfoReqVos.forEach(
                addMessageGroupInfoReqVo -> {
                    List<MessageType> messageTypes = messageTypeMapper.selectByMessageTypeName(addMessageGroupInfoReqVo.getMessageTypeName());
                    if (messageTypes.isEmpty()) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到消息类型");
                    }

                    MessageType messageType = messageTypes.get(0);

                    //是否对私打款审核
                    boolean isPrivatePayMsg = false;
                    if (ObjectUtil.equal(messageType.getMessageTypeName(), "对私打款审核提醒")) {
                        isPrivatePayMsg = true;
                        addMessageGroupInfoReqVo.setPrivatePayMsgConfig(addMessageGroupInfoReqVo.getPrivatePayMsgConfig() != null ? addMessageGroupInfoReqVo.getPrivatePayMsgConfig() : new PrivatePayMsgConfigReqVo());
                        addMessageGroupInfoReqVo.getPrivatePayMsgConfig().setSetTingDay(LocalDate.now());
                    }

                    LambdaQueryWrapper<MessageGroupInfo> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(MessageGroupInfo::getMessageTypeId, messageType.getId())
                            .eq(MessageGroupInfo::getCorporateId, corporateId);
                    MessageGroupInfo messageGroupInfo = messageGroupInfoMapper.selectOne(queryWrapper);

                    if (messageGroupInfo != null) {
                        messageGroupInfo.setUpdateBy(createBy);
                        messageGroupInfo.setUpdateTime(new Date());
                        messageGroupInfo.setGroupId(addMessageGroupInfoReqVo.getGroupId());
                        messageGroupInfo.setGroupName(addMessageGroupInfoReqVo.getGroupName());
                        if (!CollectionUtils.isEmpty(addMessageGroupInfoReqVo.getAppealReminderMessages())){
                            messageGroupInfo.setExtendData(JsonUtils.toJson(addMessageGroupInfoReqVo.getAppealReminderMessages()));
                        }
                        if (isPrivatePayMsg) {
                            messageGroupInfo.setExtendData(JSONUtil.toJsonStr(addMessageGroupInfoReqVo.getPrivatePayMsgConfig()));
                            //停止任务
                            this.shutdown(SCHEDULED_THREADPOOL_EXECUTOR_MAP.get(messageGroupInfo.getId()));
                        }
                        if(addMessageGroupInfoReqVo.getOceanBalanceMsg()!=null){
                            messageGroupInfo.setExtendData(JSONUtil.toJsonStr(addMessageGroupInfoReqVo.getOceanBalanceMsg()));
                        }

                        messageGroupInfoMapper.updateById(messageGroupInfo);
                    } else {
                        messageGroupInfo = new MessageGroupInfo();
                        messageGroupInfo.setMessageTypeId(messageType.getId());
                        messageGroupInfo.setGroupId(addMessageGroupInfoReqVo.getGroupId());
                        messageGroupInfo.setGroupName(addMessageGroupInfoReqVo.getGroupName());
                        messageGroupInfo.setCorporateId(corporateId);
                        if (!CollectionUtils.isEmpty(addMessageGroupInfoReqVo.getAppealReminderMessages())){
                            messageGroupInfo.setExtendData(JsonUtils.toJson(addMessageGroupInfoReqVo.getAppealReminderMessages()));
                        }
                        if (isPrivatePayMsg) {
                            messageGroupInfo.setExtendData(JSONUtil.toJsonStr(addMessageGroupInfoReqVo.getPrivatePayMsgConfig()));
                        }
                        if(addMessageGroupInfoReqVo.getOceanBalanceMsg()!=null){
                            messageGroupInfo.setExtendData(JSONUtil.toJsonStr(addMessageGroupInfoReqVo.getOceanBalanceMsg()));
                        }
                        messageGroupInfo.setCreateBy(createBy);
                        messageGroupInfo.setUpdateBy(createBy);
                        messageGroupInfoMapper.insert(messageGroupInfo);
                    }

                    if (isPrivatePayMsg) {
                        this.executeTask(messageGroupInfo);
                    }
                }
        );
        return true;
    }

    @Override
    public List<MessageGroupInfoRespVo> getByMsgType(Long corporateId, String messageTypeName) {
        return messageGroupInfoMapper.getByMsgType(corporateId, messageTypeName);
    }

    /**
     * 服务重启后检查配置
     */
    @PostConstruct
    public void start() {
        log.info("服务启动执行-检查对私打款审核消息提醒");
        //查询对私打款审核消息配置，这里默认messageTypeId = 8是对私对私打款审核消息类型
        List<MessageGroupInfo> messageGroupInfoList = baseMapper.selectList(new LambdaQueryWrapper<MessageGroupInfo>().eq(MessageGroupInfo::getMessageTypeId, 12));
        //清洗数据，过滤无效配置
        messageGroupInfoList = messageGroupInfoList.stream().filter(x -> {
            PrivatePayMsgConfigReqVo privatePayMsgConfig = JSONUtil.toBean(x.getExtendData(), PrivatePayMsgConfigReqVo.class);
            if (StringUtils.isBlank(privatePayMsgConfig.getTimeStr()) || privatePayMsgConfig.getDay() == null || privatePayMsgConfig.getSetTingDay() == null) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(messageGroupInfoList)) {
            return;
        }

        try {
            Thread.sleep(30);
            messageGroupInfoList.forEach(x -> this.executeTask(x));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    /**
     * 执行
     * @param messageGroupInfo
     */
    public void executeTask(MessageGroupInfo messageGroupInfo) {
        if (StringUtils.isBlank(messageGroupInfo.getExtendData())) {
            return;
        }
        PrivatePayMsgConfigReqVo privatePayMsgConfig = JSONUtil.toBean(messageGroupInfo.getExtendData(), PrivatePayMsgConfigReqVo.class);

        if (privatePayMsgConfig == null || StringUtils.isBlank(privatePayMsgConfig.getTimeStr()) || privatePayMsgConfig.getDay() == null || privatePayMsgConfig.getSetTingDay() == null) {
            return;
        }

        String[] timeArr = privatePayMsgConfig.getTimeStr().split(":");
        LocalDateTime startTime = LocalDateTime.of(privatePayMsgConfig.getSetTingDay().plusDays(privatePayMsgConfig.getDay() - 1), LocalTime.of(Integer.valueOf(timeArr[0]), Integer.valueOf(timeArr[1]), 0));

        Runnable task = () -> {
            Long count = customerPrivatePayRecordMapper.queryByCorporateIdAndApprovalStatus(messageGroupInfo.getCorporateId(), 1);
            if (count > 0) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, messageGroupInfo.getCorporateId()));
                if (StringUtils.isBlank(tenantAccessToken)) {
                    log.error("对私打款审核提醒定时任务-获取租户token失败,corporateId={}", messageGroupInfo.getCorporateId());
                }
                feiShuImFeignService.sendInteractiveTextMessage(messageGroupInfo.getCorporateId(), tenantAccessToken, messageGroupInfo.getGroupId(), "对私打款审核提醒", "对私打款存在待审核打款单，请及时处理！", true);
            }
        };

        //执行定时任务
        scheduleTask(task, startTime, (long) privatePayMsgConfig.getDay(), messageGroupInfo.getId());
    }

    /**
     * 动态定时任务 从指定时间开始，每隔多少天执行一次
     * @param task
     * @param startTime
     * @param periodDays
     */
    public void scheduleTask(Runnable task, LocalDateTime startTime, long periodDays, Long id) {
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 计算初始延迟（毫秒级）
        long initialDelay = java.time.Duration.between(now, startTime).toMillis();

        // 如果初始延迟为负数，说明指定的开始时间已经过去，需要调整到下一个周期
        if (initialDelay < 0) {
            // 计算下一个周期的开始时间
            LocalDateTime nextStartTime = startTime.plusDays(periodDays);
            while (nextStartTime.isBefore(now)) {
                nextStartTime = nextStartTime.plusDays(periodDays);
            }
            initialDelay = java.time.Duration.between(now, nextStartTime).toMillis();
        }

        ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1);

        // 调度任务  initialDelay:首次执行时间 period:间隔执行时间
        scheduledThreadPoolExecutor.scheduleAtFixedRate(task, initialDelay, periodDays * 24 * 60 * 60 * 1000, TimeUnit.MILLISECONDS);

        SCHEDULED_THREADPOOL_EXECUTOR_MAP.put(id,scheduledThreadPoolExecutor);
    }

    /**
     * 停止任务
     */
    public void shutdown(ScheduledThreadPoolExecutor executor) {
        if (executor != null) {
            executor.shutdownNow();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }


    @Override
    public MessageGroupInfoRespVo queryMessageInfo(Long corporateId, String messageTypeName) {
        List<MessageGroupInfoRespVo> list = baseMapper.getByMsgType(corporateId, messageTypeName);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

}
