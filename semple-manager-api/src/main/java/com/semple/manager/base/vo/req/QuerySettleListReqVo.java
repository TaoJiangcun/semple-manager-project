package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
public class QuerySettleListReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    //是否草稿
    private String isDraft;


    private String id;


    private Long corporateId;

    //审批状态
    private String approvalStatus;


    //所属客户
    private String custId;

    // 客户标签
    private Integer custTag;


    private String advertiserId;


    //结算开始时间
    private String settleStartTime;


    //结算结束时间
    private String settleEndTime;
}
