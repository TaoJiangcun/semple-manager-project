package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/5/13 09:22
 * @description: 小红书广告账户列表返回
 */
@Data
public class GetXhsAdvertiserInfoRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //所属客户
    private String custId;

    //子账户名称
    private String subAdvertiserName;

    //子账户id
    private String subAdvertiserId;

    //开户主体
    private String openSubject;

    //公司id
    private Long corporateId;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //邮箱
    private String email;

    //代理商名称
    private String agentName;

    //代理商类型 1.一级代理商 2. 二级代理商
    private Integer agentType;

    // 投放账号id
    private String campaignAccountId;

    private Integer status;

    /**
     * 类型名称 区别聚光、乘风...
     */
    private String appTypeCode;
    private String appTypeName;

    //代理商负责人id
    private String agentResponId;

    /**
     * 代理商账户信息
     */
    private List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList;

}
