package com.semple.manager.base.vo.req.xhs;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author feilong
 * @date 2026/6/2
 * @description 小红书消耗数据手动更新入参
 */
@Data
public class XhsConsumeReportUpdateReqVo {

    /**
     * 开始日期（yyyy-MM-dd）
     */
    @NotBlank(message = "开始时间不能为空")
    private String startDate;

    /**
     * 结束日期（yyyy-MM-dd）
     */
    @NotBlank(message = "结束时间不能为空")
    private String endDate;
}
