package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年08月08日 17:31
 * @description
 */
@Data
public class QueryAdvertiserAcctEditRecordDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    private String advertiserName;

    /**
     * 更新前一级分类
     */
    @JsonIgnore
    private Long beforeFirstIndustryId;
    private String firstIndustryName;

    /**
     * 更新前二级分类
     */
    @JsonIgnore
    private Long beforeSecondIndustryId;
    private String secondIndustryName;

    /**
     * 更新前客户ID
     */
    @JsonIgnore
    private String beforeCustId;
    private String custName;

    /**
     * 更新前系统标签
     */
    @JsonIgnore
    private Long beforeSystemTagId;
    private String systemTagName;
}
