package com.semple.manager.out.vo.req;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName GetApprovalInstanceReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 15:44
 * @Version 1.0
 */
@Data
public class GetApprovalInstanceStatusReqVo implements Serializable {


    private String tenantAccessToken;

    private String approvalCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String type;
}
