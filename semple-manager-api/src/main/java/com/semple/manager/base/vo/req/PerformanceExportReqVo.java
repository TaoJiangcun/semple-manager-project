package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author zengzhewen
 * @date 2026/1/28 10:57
 * @description:
 */
@Data
public class PerformanceExportReqVo extends PageReqVo {

    /**
     * 平台id
     */
    private String platformId;

    /**
     * 账户分类
     */
    private String acctType;

    /**
     * 时间周期 {link com.semple.common.core.constants.enums.PeriodType}
     */
    @NotEmpty(message = "时间周期不可为空")
    private String periodType;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 统计类型 1:账户消耗排行 2:首充客户排行 3:新开主体排行 4:新开账户排行
     */
    @NotNull(message = "统计类型不可为空")
    private Integer queryType;
}
