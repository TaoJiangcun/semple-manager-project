package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年08月13日 18:28
 * @description  关联统计
 */
@Data
public class QueryRelatedCount {
    private Long relatedId;
    private Integer count;
}
