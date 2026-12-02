package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/7 10:38
 * @description: 客户列表分页入参
 */
@Data
public class QueryCustomerInfoPageReqVo {

    /**
     * 公司id
     */
    private Long corporateId;
    /**
     * 客户类型code
     */
    private String custTypeCode;
    /**
     * 客户名称
     */
    private String custName;

    String paymentTypeCode;

    String startTime;

    String endTime;

    List<String> tags;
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
     * 分页参数：页码
     */
    private Integer pageIndex;
    /**
     * 分页参数：每页大小
     */
    private Integer pageSize;
}
