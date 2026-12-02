package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryCustomerReserveAcctListRespVo
 * @Description 查询备款账户列表返回参数vo
 * @Author aofaming
 * @Date 2024/7/29 11:36
 * @Version 1.0
 */
@Data
public class QueryAgentReserveAcctListRespVo implements Serializable {


    /**所属客户**/
    private Long agentId;

    /**所属客户名称**/
    private String agentName;

    /**备款账户名称**/
    private String name;

    /**备款账户id**/
    private String id;

    // 备款金额
    private BigDecimal reserveAmount;

    //创建人
    private String createBy;


    //创建时间
    private String createTime;
}
