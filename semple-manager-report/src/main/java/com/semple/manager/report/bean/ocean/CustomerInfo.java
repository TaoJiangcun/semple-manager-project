package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerInfo
 * @date 2024/6/28
 * @description 客户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerInfo extends BaseEntity implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    // 客户名称
    private String custName;

    // 客户标识
    private String custMarker;

    // 客户联系电话
    private String phone;

    //客户联系人
    private String liaison;

    //客户类型id
    private String  custTypeCode;

    // 打款类型id
    private String paymentTypeCode;

    // 客户商务id
    private String businessId;

    //客户负责人
    private String responsId;

    // 客户媒介id
    private String mediumId;

    // 客户标签 1巨量、2小红书、3快手、4腾讯
    private String tags;

    /**
     * 公司ID
     */
    private Long corporateId;


    private String recipientIds;

    /**
     * 商机ID {@link CustFollowUpRecord#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long followUpId;

    @Version
    private Integer version;

}
