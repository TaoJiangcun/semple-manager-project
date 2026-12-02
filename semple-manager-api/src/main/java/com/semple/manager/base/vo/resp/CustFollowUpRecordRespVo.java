package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/18 11:36
 * @description:
 */
@Data
public class CustFollowUpRecordRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 客户主体
     */
    private String subjectName;

    /**
     * 客户属性
     */
    private Integer attribute;

    /**
     * 负责人
     */
    private String responId;
    private String responName;

    /**
     * 客户产品
     */
    private String product;

    /**
     * 联系人
     */
    private String liaison;

    /**
     * 联系方式
     */
    private String liaisonMobile;

    /**
     * 客户职位
     */
    private String position;

    /**
     * 客户行业
     */
    private Integer industry;

    /**
     * 客户需求
     */
    private String demand;

    /**
     * 客户预算
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal budget;

    /**
     * 跟进阶段
     */
    private Integer followStatus;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 用户id
     */
    private String createBy;

    /**
     * 创建人
     */
    private String createName;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 平台列表
     */
    private List<Integer> platformIds;

    /**
     * 平台列表
     */
    private List<String> platformNames;

    /**
     * 是否关联客户
     */
    private Boolean isBindCust;
}
