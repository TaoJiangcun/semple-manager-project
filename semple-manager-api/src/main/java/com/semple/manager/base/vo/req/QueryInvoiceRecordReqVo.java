package com.semple.manager.base.vo.req;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:53
 * @description: 开票记录分页查询入参
 */
@Data
public class QueryInvoiceRecordReqVo {
    /**
     * 公司id
     */
    private Long corporateId;
    /**
     * 客户id
     */
    private String custId;
    /**
     * 分页参数
     */
    private Integer pageIndex;
    /**
     * 分页参数
     */
    private Integer pageSize;
}
