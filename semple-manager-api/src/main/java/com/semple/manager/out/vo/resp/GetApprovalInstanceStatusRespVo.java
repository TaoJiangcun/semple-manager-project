package com.semple.manager.out.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName GetApprovalInstanceStatusRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 15:51
 * @Version 1.0
 */
@Data
public class GetApprovalInstanceStatusRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String type;

    private String feishuAppravleStatus;

    private String approvalCode;
}
