package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetAdvertiserInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 17:37
 * @Version 1.0
 */
@Data
public class GetWalletInfoRespVo implements Serializable {


    private Long id;
    //所属客户
    private String custId;

    //账户名称
    private String walletName;

    //账户id
    private Long walletId;

    //账户类型id
    private String acctTypeId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;

    /** 数据库 JSON 原文，仅供服务端转换使用。 */
    @JsonIgnore
    private String businessLinesStr;

    /** 业务线编码，例如 AD、ECP、LOCAL_ADS。 */
    private List<String> businessLines;

    //账户类型列表
    private List<AcctTypeInfoRespVo> acctTypeList;
}
