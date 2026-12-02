package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/22 10:16
 * @description: 分页入参
 */
@Data
public class PageReqVo {

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 第几页
     */
    @NotNull(message = "pageIndex不可为空")
    private Integer pageIndex;

    /**
     * 每页条数
     */
    @NotNull(message = "pageSize不可为空")
    private Integer pageSize;
}
