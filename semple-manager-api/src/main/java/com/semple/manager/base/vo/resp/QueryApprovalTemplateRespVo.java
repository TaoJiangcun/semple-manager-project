package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryApprovalTemplateRespVo
 * @date 2024/8/5
 * @description 审批模版返回值
 */

@Data
public class QueryApprovalTemplateRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 审批模版类型
    private Long approvalTypeId;

    // 审批模版类型描述
    private String approvalTypeDes;

    // 模版名称
    private String templateName;

    // 飞书模版id
    private String templateCode;

    // 控件信息
    private String form;
    // 所属平台id
    private String platformId;

    private String platformName;

    //创建人
    private String createBy;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
