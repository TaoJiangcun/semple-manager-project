package com.semple.manager.out.service.feishu;

import com.semple.manager.utils.util.JsonUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * packageName com.semple.manager.out.service.feishu
 *
 * @author feilong
 * @version JDK 8
 * @interface EventListenerService
 * @date 2024/7/12
 * @description 飞书事件监听服务
 */
public interface FeiShuEventListenerService {
    String event(String timestamp, String nonce, String signature, String body, Long corporateId);

}
