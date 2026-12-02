package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/9/18 11:30
 * @description:
 */
@Data
public class CustFollowUpRecordPageReqVo extends PageReqVo {

    /**
     * 客户主体
     */
    private String subjectName;

    /**
     * 客户属性
     */
    private Integer attribute;

    /**
     * 客户行业
     */
    private Integer industry;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 跟进阶段
     */
    private Integer followStatus;

    /**
     * 平台ID
     */
    private Long corporateId;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 负责人
     */
    private String responId;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 是否公海池（0：是  1：否）
     */
    private Integer isPublic;
}
