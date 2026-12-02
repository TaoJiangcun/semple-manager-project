package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName FeishuApprovalInstanceRespVo
 * @Description 飞书审批实例详情
 * @Author aofaming
 * @Date 2024/11/29 11:06
 * @Version 1.0
 */
@Data
public class FeishuApprovalInstanceRespVo implements Serializable {

    private String  approvalName;

    private String  startTime;

    private String  endTime;

    private String userId;

    private String openId;

    private String serialNumber;

    private String departmentId;

    private String status;

    private String uuid;

    private String form;
}
