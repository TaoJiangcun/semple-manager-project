package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName AdvertiserInfo
 * @Description 广告账户返点信息表
 * @Author aofaming
 * @Date 2024/6/27 17:42
 * @Version 1.0
 */
@Data
public class TxAdvertiserAcctRebateInfo extends BaseEntity implements Serializable {


    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /// 广告账户记录id
    private Long advAcctId;

    //所属客户id
    private String custId;

    //账户名称
    private String advertiserName;

    //广告账户
    private Long advertiserId;


    //代理商
    private Long agentId;


    // 投放形式id
    private String distributionMode;

    //一级分类
    private String firstIndustry;

    //二级分类
    private String secondIndustry;

    private Long industryClassId;
    private String industryClassName;
    private Long rebateId;
    private Long rebateTypeId;
    private String rebateTypeDesc;
    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点结束时间
    private Date endTime;

}
