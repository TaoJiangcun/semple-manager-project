package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/24 10:01
 * @description: 二代收款账户返回
 */
@Data
public class RecipientInfoSecondaryRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_CONSUMER对私
     */
    private String businessType;

    /**
     * 收款名称
     */
    private String receiptName;

    /**
     * 银行卡账号
     */
    private String bankNo;

    /**
     * 开户行
     */
    private String bankName;

    /**
     * 代理商ID
     */
    private String agentName;

    @JsonIgnore
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;


    /**
     * 创建人
     */
    private String createName;
    @JsonIgnore
    private String createBy;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

}
