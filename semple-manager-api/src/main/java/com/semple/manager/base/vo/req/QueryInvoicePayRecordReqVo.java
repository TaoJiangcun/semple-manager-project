package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/***
 * 查询发票打款记录请求参数
 * @author aofaming
 */
@Data
public class QueryInvoicePayRecordReqVo implements Serializable {


    //开票客户
    @NotEmpty(message = "开票客户不能为空")
    private String custId;

    //开票主体
    private String invoiceSubject;

    //开票主体对应的账户
    private String invoiceSubjectNo;

    //开票抬头
    private Long invoiceTitleId;

    private List<String> invoiceTitles;

    //开票抬头对应的账户
    private String invoiceTitleNo;


    //时间类型 1 本月 2 上月 3 近 3个月  4 自定义时间
    private String dateType;

    //开始时间
    private String startTime;

    //结束时间
    private String endTime;

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    //当前登录用户
    private String userId;

    /**
     * 发票id queryType=2 反查时用
     */
    private Long invoiceId;

    /**
     * 查询类型（1：开票前查询（默认） 2：详情反查）
     */
    @JsonIgnore
    private Integer queryType;

    /**
     * 打款记录id
     */
    @JsonIgnore
    private List<String> payRecordIds;

    /**
     * 开票时间
     */
    @JsonIgnore
    private Date invoiceTime;

    private String payer;

}
