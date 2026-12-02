package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

/**
 * @author feilong
 * @date 2026年03月26日 15:18
 * @classname QueryAdvancesStatusCount
 * @description 垫款状态数量统计
 */
@Data
public class QueryAdvancesStatusCount {
    private Long advancesId;

    private Integer advancesStatusCount;
}
