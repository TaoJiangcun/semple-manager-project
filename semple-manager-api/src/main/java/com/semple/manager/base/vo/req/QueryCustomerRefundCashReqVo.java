package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:31
 * @description: 退款记录分页查询入参
 */
@Data
public class QueryCustomerRefundCashReqVo {

    /**
     * 公司id
     */
    private Long corporateId;
    /**
     * 客户id
     */
    private String custId;
    /**
     * 打款账户
     */
    private String payAcct;
    /**
     * 收款账户
     */
    private String recipientAcct;
    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date startTime;
    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date endTime;
    /**
     * 分页参数
     */
    private Integer pageIndex;
    /**
     * 分页参数
     */
    private Integer pageSize;
}
