package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:42
 * @description: 小红书账号分类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_acct_type_info")
public class XhsAcctTypeInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账户分类名称
     */
    private String acctTypeName;

    /**
     * 账户id
     */
    private String acctId;

    /**
     * 代理商vsellerId
     */
    private String virtualSellerId;

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}
