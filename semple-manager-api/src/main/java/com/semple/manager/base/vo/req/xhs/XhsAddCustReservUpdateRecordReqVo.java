package com.semple.manager.base.vo.req.xhs;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class XhsAddCustReservUpdateRecordReqVo implements java.io.Serializable{


    //所属客户
    @NotEmpty(message = "所属客户不能为空")
    private String custId;

    //所属资金账户id
    @NotEmpty(message = "资金账户不能为空")
    private String reserveFundId;

    //金额
    @NotNull(message = "操作金额不能为空")
    private BigDecimal amount;

    //资金操作类型 1加款 2减款
    @NotNull(message = "操作类型不能为空")
    private Integer optType;

    //操作原因
    @NotEmpty(message = "操作原因不能为空")
    private String reason;

    //广告账户id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;

    //返点类型名称
    private String rebateTypeName;

    //返点政策
    private BigDecimal rebatePolicy;

    //实际金额
    private BigDecimal rebateAmount;

    //上传凭证文件列表
    private List<String> fileList;
}
