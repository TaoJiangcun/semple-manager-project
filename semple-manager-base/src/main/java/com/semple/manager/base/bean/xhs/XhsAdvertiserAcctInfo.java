package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月18日 17:53
 * @description 小红书广告账户
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsAdvertiserAcctInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 子账户名称
    private String subAdvertiserName;

    // 子账户id
    private String subAdvertiserId;

    // 投放账号id
    private String campaignAccountId;

    // 品牌广告主
    private String brandAdvertiser;

    // 广告主用户id
    private String brandUserId;

    // 开户主体
    private String openSubject;

    // 账户行业
    private String accountIndustry;

    // 邮箱
    private String email;

    // 状态
    private Integer status;

    // 代理商
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 开户时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date openTime;

    // 所属客户
    private String custId;
    // 运营类型
    private Integer operationType;
}
