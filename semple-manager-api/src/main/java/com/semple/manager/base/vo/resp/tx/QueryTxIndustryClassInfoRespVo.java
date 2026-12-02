package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年08月18日 9:13
 * @description
 */
@Data
public class QueryTxIndustryClassInfoRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 代理商id
    private Long agentId;
    private String agentName;
    // 行业分类名称
    private String industryClassName;

    private String createBy;

    private String createUser;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
