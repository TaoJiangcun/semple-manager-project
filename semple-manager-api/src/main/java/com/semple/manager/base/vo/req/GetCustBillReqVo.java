package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetCustBillReqVo implements java.io.Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    // 客户ID
    private String custId;

    //资金账户
    private String reserveFundId;

    //交易开始时间
    private String tranStartTime;

    //交易结束时间
    private String tranEndTime;

    //交易内容
    private String tranContent;

    //公司ID
    private Long corporateId;
}
