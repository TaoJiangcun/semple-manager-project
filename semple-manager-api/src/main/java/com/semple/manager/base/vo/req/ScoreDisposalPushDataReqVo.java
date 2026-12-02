package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月16日 17:18
 * @description
 */
@Data
public class ScoreDisposalPushDataReqVo {
    private String advertiserId;
    private String event;
    private ScoreDisposalPushContentReqVo content;
}
