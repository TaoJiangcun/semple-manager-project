package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月16日 14:57
 * @description
 */
@Data
public class AccountViolationDetailsPushReqVo {
    @JsonProperty("message_id")
    private String messageId;
    @JsonProperty("subscribe_task_id")
    private String subscribeTaskId;
    @JsonProperty("service_label")
    private String serviceLabel;
    @JsonProperty("publish_time")
    private Long publishTime;
    @JsonProperty("timestamp")
    private Long timestamp;
    @JsonProperty("nonce")
    private Long nonce;
    @JsonProperty("app_id")
    private Long appId;
    @JsonProperty("data")
    private AccountViolationDetailsPushDataReqVo data;
}
