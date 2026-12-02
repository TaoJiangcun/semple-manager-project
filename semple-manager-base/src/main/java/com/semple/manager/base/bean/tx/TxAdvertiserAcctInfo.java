package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import jakarta.validation.constraints.Max;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author feilong
 * @date 2025年08月11日 14:25
 * @description 腾讯广告账户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxAdvertiserAcctInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //所属客户id
    private String custId;

    //账户名称
    private String advertiserName;

    //广告账户
    private Long advertiserId;

    //代理商
    private Long agentId;

    //行业分类id
    private Long industryClassId;

    // 投放形式id
    @Max(value = 20, message = "投放形式不能大于20个字符")
    private String distributionMode;

    //一级分类
    @Max(value = 20, message = "一级行业不能大于20个字符")
    private String firstIndustry;

    //二级分类
    @Max(value = 20, message = "二级行业不能大于20个字符")
    private String secondIndustry;

}
