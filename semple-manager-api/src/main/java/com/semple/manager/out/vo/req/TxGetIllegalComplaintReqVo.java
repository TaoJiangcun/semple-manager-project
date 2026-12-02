package com.semple.manager.out.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 18:35
 * @description
 */
@Data
public class TxGetIllegalComplaintReqVo {
    private String accessToken;
    private String startTime;
    private String endTime;
    private List<Long> accountIdList;
    private Integer page;
    private Integer pageSize;
}
