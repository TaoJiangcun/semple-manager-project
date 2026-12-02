package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname QueryAdvancesInfoRespVo
 * @date 2024-10-28 11:21
 * @description 获取垫款信息
 */
@Data
public class QueryAdvancesInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 申请人
    private String applicantId;

    private String applicantName;

    // 垫款客户
    private String custId;

    private String custName;

    //客户负责人
    private String deptName;

    private String responsName;


    // 客户标签
    private String tagStr;

    //备款账户id
    private String reserveAcctId;

    private String reserveAcctName;

    // 垫款类型 金额 时间
    private Integer advancesType;

    // 垫款金额
    private BigDecimal amount;

    // 回款时间类型 次日 次周 次月 自定义
    private Integer returnTimeType;

    // 回款时间
    private String returnTime;
    // '应回款时间'
    private String expectedPaymentTime;

    // '非垫款时间类型' 1.按月（默认）2.按周
    private Integer noAdvanceType;
    //  '非垫款时间'
    private String noAdvanceTime;

    // 逾期天数
    private Long overdueHours;

    private Integer advancesStatus;

    // 附件列表
    private String files;

    //客户联系人
    private String custLiaison;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date nextTaskTime;
    // 联系方式
    private String phoneNumber;
    private Integer collectionType;
    // 主体名称
    private String companyName;
    //1.立即生效，2.指定时间
    private Integer effectiveType;

    //  生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date effectiveTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;
}
