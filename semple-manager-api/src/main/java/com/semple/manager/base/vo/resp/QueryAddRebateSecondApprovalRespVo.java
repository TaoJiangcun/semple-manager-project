package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryRebateApprovalRespVo
 * @date 2024/8/19
 * @description TODO
 */
@Data
public class QueryAddRebateSecondApprovalRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 申请人
    private String applicantId;
    private String applicantName;
    // 代理商信息
    private String agentId;
    private String agentName;
    // 生效类型
    private Integer effectiveType;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;
    // 审批编号
    private String approvalCode;

    private String approvalStatusCode;
    private String approvalStatusDesc;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
