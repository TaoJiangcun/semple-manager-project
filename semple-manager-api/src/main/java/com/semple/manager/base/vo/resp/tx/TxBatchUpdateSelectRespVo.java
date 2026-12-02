package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年12月25日 18:27
 * @description
 */
@Data
public class TxBatchUpdateSelectRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //客户id
    private String custId;
    //客户名称
    private String custName;
    //账户名称
    private String advertiserName;

    //广告账户
    private String advertiserId;
    //代理商
    private String agentName;
    //代理商ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    //行业类型
    private String industryClassName;

    //行业类型id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryClassId;
}
