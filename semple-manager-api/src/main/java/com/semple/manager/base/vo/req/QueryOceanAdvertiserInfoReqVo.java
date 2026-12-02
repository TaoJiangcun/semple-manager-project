package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月04日 17:32
 * @description
 */
@Data
public class QueryOceanAdvertiserInfoReqVo {
    Long corporateId;
    List<Long> walletIds;
    Integer pageIndex;
    Integer pageSize;
}
