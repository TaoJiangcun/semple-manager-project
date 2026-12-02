package com.semple.manager.out.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 18:38
 * @description
 */
@Data
public class TxGetPunishmentReqVo {
    private String accessToken;
    private Long illegalStartTime;
    private Long illegalEndTime;
    private List<Long> accountIdList;
    private Integer page;
    private Integer pageSize;
}
