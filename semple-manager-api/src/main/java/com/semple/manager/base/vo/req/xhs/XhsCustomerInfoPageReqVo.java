package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/13 14:47
 * @description: 小红书客户信息分页
 */
@Data
public class XhsCustomerInfoPageReqVo {
    /**
     * 公司id
     */
    private Long corporateId;
    /**
     * 客户类型 （字典值：CUSTOMER_TYPE）
     */
    private String custTypeCode;
    /**
     * 客户名称
     */
    private String custName;
    /**
     * 负责人
     */
    private String responsId;
    /**
     * 媒介
     */
    private String mediumId;
    /**
     * 商务
     */
    private String businessId;
    /**
     * 分页参数
     */
    private Integer pageIndex;
    /**
     * 分页参数
     */
    private Integer pageSize;
}
