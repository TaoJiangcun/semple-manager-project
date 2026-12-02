package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年06月16日 15:03
 * @description
 */
@Data
public class AccountViolationDetailsPushDataReqVo {
    private Long advertiserId;
    private String event;
    private AccountViolationDetailsPushDataContentReqVo content;
}
