package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerInfoRespVo
 * @date 2024/6/28
 * @description TODO
 */
@Data
public class CustomerInfoRespVo implements Serializable {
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
    private String custTypeCode;
    private String  custTypeName;

    // 打款类型id
    private String paymentTypeCode;
    private String paymentTypeDesc;

    // 客户商务id
    private String businessId;

    private String businessName;

    //客户负责人
    private String responsId;

    private String responsName;

    // 客户媒介id
    private String mediumId;

    private String mediumName;

    // 客户部门id
    private String deptName;

    // 客户所属公司id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    private String agentName;

    // 客户平台id
    private String platformId;
    private String platformName;

    private String tagStr;

    private List<String> tags;

    private String createBy;
    // 客户群数量
    private Integer customerGroupNum;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date updateTime;

    // 合同数量
    private Integer contractNum;

    private String recipientIdsStr;

    private List<String> recipientIds;

    //关联商机
    private Long followUpId;
    private String followUpName;

    List<Map<String,Object>> recipientInfo;

}
