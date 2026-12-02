package com.semple.manager.base.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengzhewen
 * @date 2025/9/24 10:35
 * @description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataOverviewRespVo {

    /**
     * 数据类型
     */
    private Integer type;

    /**
     * 上一周期数据
     */
    private String before;

    /**
     * 当前周期数据
     */
    private String current;

    /**
     * 环比
     */
    private String ratio;
}
