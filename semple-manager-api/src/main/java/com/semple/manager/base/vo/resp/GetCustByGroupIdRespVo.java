package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetCustByGroupIdRespVo
 * @Description 通过群id 获取客户信息
 * @Author aofaming
 * @Date 2024/8/22 16:01
 * @Version 1.0
 */
@Data
public class GetCustByGroupIdRespVo implements Serializable {


    private String id;
    //客户名称
    private String custName;
    // 客户标识
    private String custMarker;

    //客户名称
    private String custTypeCode;

    //客户联系人
    private String liaison;

    //客户联系电话
    private String phone;

    //打款类型
    private String paymentTypeCode;

    //客户商务
    private String businessId;

    //客户负责人 openUserId
    private String responsOpenUserId;

    //客户负责人
    private String responsId;

    //客户媒介  openUserId
    private String mediumOpenUserId;

    //客户负责人所属公司
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    //客户媒介
    private String mediumId;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //绑定的群名称
    private String groupName;

    private List<String> tags;

    private String tagStr;

    private String wechatUserId;
}
