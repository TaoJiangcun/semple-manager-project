package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeRuleInfoRespVo
 * @date 2024/7/25
 * @description TODO
 */
@Data
public class AcctTypeRuleInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    private String agentName;
    // 行业分类ID
    private Long acctTypeId;
    // 行业分类名称
    private String acctTypeName;
    // 规则名称
    private String ruleName;

    // 生效状态编码
    private String effectiveStatusCode;

    // 生效状态描述
    private String effectiveStatusDes;

    // 是否立即生效
    private String immediateEffectiveCode;

    // 是否立即生描述
    private String immediateEffectiveDes;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date effectiveTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date endTime;

    // 创建人
    private String createBy;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
