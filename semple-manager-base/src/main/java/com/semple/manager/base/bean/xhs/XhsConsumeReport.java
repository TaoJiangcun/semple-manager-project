package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月03日 9:49
 * @description 小红书消耗报表
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsConsumeReport extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 日期
    private String dateStr;

    // 子账户名称
    private String subAdvertiserName;

    // 子账户id
    private String subAdvertiserId;
    // 投放账号id
    private String campaignAccountId;

    // 开户主体
    private String openSubject;

    // 广告主用户id
    private String brandUserId;


    // 消耗
    private BigDecimal fee;

    private Long corporateId;
    /**
     * 表名
     */
    @TableField(exist = false)
    private String tableName;

    /**
     * 客户ID
     */
    @TableField(exist = false)
    private String custId;
}
