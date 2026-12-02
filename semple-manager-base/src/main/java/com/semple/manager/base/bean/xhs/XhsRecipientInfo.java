package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/3/18 10:04
 * @description: 小红书收款信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_recipient_info")
public class XhsRecipientInfo extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 收款账户名称
     */
    private String receiptName;

    /**
     * 账户类型 （字典值：BUSINESS_TYPE）
     * BaseConstant.BUSINESS_TYPE_BUSINESS
     */
    private String accountTypeCode;

    /**
     * 收款账号
     */
    private String bankCardNum;

    /**
     * 开户行
     */
    private String openingBank;

    /**
     * 开户行号
     */
    private String openingBankNum;

    /**
     * 开户行所属银行
     */
    private String openingBankCode;

    /**
     * 收件邮箱
     */
    private String inbox;

    /**
     * 邮箱密码
     */
    private String emailPassword;

    /**
     * 负责人id {@link SysUser#getId()}
     */
    private String headId;

    /**
     * 收款账户对应token值
     */
    private String comToken;
}
