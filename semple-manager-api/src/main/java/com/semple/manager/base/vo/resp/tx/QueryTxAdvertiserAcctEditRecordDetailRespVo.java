package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年12月26日 14:21
 * @description
 */
@Data
public class QueryTxAdvertiserAcctEditRecordDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserAcctEditRecordId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    private String advertiserName;

    /**
     * 更新前一级分类
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long beforeIndustryClassId;
    private String beforeIndustryClassName;

    /**
     * 更新前客户ID
     */
    private String beforeCustId;
    private String beforeCustName;
}
