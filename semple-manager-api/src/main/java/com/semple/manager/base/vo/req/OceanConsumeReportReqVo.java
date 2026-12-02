package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/6/18 15:18
 * @description: 请求参数
 */
@Data
public class OceanConsumeReportReqVo {

    /**
     * 开始日期（yyyy-MM-dd）
     */
    @NotBlank(message = "开始时间不能为空")
    private String startDay;

    /**
     * 结束日期（yyyy-MM-dd）
     */
    @NotBlank(message = "结束日期不能为空")
    private String endDay;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 账户ID
     */
    private Long advertiserId;

    /**
     * 账户名称
     */
    private String advertiserName;

    /**
     * 公司ID
     */
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 商务
     */
    private String businessId;

    /**
     * 客户联系人
     */
    private String liaison;

    /**
     * 页码
     */
    private Integer pageIndex;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 导出类型（1：消耗列表导出 2：明细导出） 默认1
     */
    private Integer exportType;

    /**
     * 广告账户id列表（金额统计时用|客户联系人 商务查询时间用）
     */
    private List<Long> advertiserIds;

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 代理商Id
     */
    private Long agentId;

    /**
     * 账户分类ID
     */
    private Long acctId;

    /**
     * 账户分类ID列表
     */
    private List<Long> acctIds;

    /**
     * 系统标签
     */
    private List<Long> systemTagIds;
}
