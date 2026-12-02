package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 小红书客户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_info")
public class XhsCustomerInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 客户名称
     */
    private String custName;

    /**
     * 所属代理商 {@link AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 客户类型 （字典值：CUSTOMER_TYPE）
     */
    private String custTypeCode;

    /**
     * 客户负责人 {@link SysUser#getId()}
     */
    private String responsId;

    /**
     * 客户媒介id {@link SysUser#getId()}
     */
    private String mediumId;

    /**
     * 客户联系人
     */
    private String liaison;

    /**
     * 客户联系电话
     */
    private String phone;

    /**
     * 打款类型（字典值：CUST_PAYMENT_TYPE）
     */
    private String paymentTypeCode;

    /**
     * 客户商务id {@link SysUser#getId()}
     */
    private String businessId;

    /**
     * 版本号
     */
    @Version
    private Integer version;

}
