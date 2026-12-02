package com.semple.manager.payrecord.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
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

    // 所诉代理商
//    @Deprecated
//    @JsonSerialize(using = ToStringSerializer.class)
//    private Long agentId;

    /**
     * 公司ID
     */
    private Long corporateId;


    private String recipientIds;

    @Version
    private Integer version;

}
