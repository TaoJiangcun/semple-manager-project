package com.semple.manager.base.service.ocean.impl;

import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.service.ocean.FeishuImService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuImServiceImpl
 * @date 2024/9/5
 * @description 飞书消息相关服务
 */
@Slf4j
@Service
public class FeishuImServiceImpl implements FeishuImService {

    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public FeiShuGetChatListRespVo getUserOrBotGroupList(Long corporateId, String pageToken) {
        // 获取公司租户key
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.isEmpty(tenantAccessToken)){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"租户token获取失败");
        }
        Result<FeiShuGetChatListRespVo> userOrBotGroupList = feiShuImFeignService.getUserOrBotGroupList(tenantAccessToken, pageToken,false);
        if (!userOrBotGroupList.getCode().equals("000000")){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), userOrBotGroupList.getMsg());
        }
        return userOrBotGroupList.getData();
    }

    @Override
    public Boolean sendMessage(Long corporateId, String chatId, String title, String message, Boolean isGroup) {
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, chatId, title, message, isGroup);
        if (!booleanResult.getCode().equals("000000")){
            log.error("飞书消息发送失败，原因：{}", booleanResult.getMsg());
            return false;
        }
        if(!booleanResult.getData()){
            log.error("飞书消息发送失败，原因：{}", booleanResult);
            return false;
        }
        return true;
    }
}
