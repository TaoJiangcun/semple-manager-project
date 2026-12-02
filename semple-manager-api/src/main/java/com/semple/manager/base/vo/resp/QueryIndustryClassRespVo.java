package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName QueryIndustryClassRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:54
 * @Version 1.0
 */
@Data
public class QueryIndustryClassRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 行业分类代码
    private String industryClassName;

    // 账户分类规则id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeRuleId;

    // 账户分类规则名称
    private String acctTypeRuleName;

    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
