package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPendingApprovalVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 14:18
 * @Version 1.0
 */
@Data
public class QueryPendingApprovalVo implements Serializable {

    private String approvalCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String type;

}
