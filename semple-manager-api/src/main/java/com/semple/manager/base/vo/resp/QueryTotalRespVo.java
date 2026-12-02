package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年11月21日 16:49
 * @description  分组统计响应对象
 */
@Data
public class QueryTotalRespVo {
    private String name;
    private Integer total;
}
