package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/2/27 14:39
 * @description:
 */
@Data
public class XhsReportDarkSpotDataReqVo {

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序类型 1:ASC 2:DESC
     */
    private Integer sortType;
}
