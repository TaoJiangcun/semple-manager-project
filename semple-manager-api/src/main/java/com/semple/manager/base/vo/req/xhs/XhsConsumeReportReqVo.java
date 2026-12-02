package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年09月05日 9:11
 * @description
 */
@Data
public class XhsConsumeReportReqVo {
    private String startDate;
    private String endDate;
    private String custId;
    private String subAdvertiserId;
    // 子账户名称
    private String subAdvertiserName;

    List<String> subAdvertiserIds;
    private String openSubject;
    private String businessId;
    private String mediumId;
    private Integer pageIndex;
    private Integer pageSize;
    private Long corporateId;
    /**
     * 导出类型（1：消耗列表导出 2：明细导出） 默认1
     */
    private Integer exportType;

    // 运营类型
    private Integer operationType;

    //客户类型id
    private String custTypeCode;
}
