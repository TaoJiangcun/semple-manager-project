package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryTransRecordListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 12:39
 * @Version 1.0
 */
@Data
public class QueryTransRecordListReqVo implements Serializable {

    // 第几页
    private Integer pageIndex;

    // 每页条数
    private Integer pageSize;

    private Integer tranStatus;

    private String tranType;

    private List<String> tranTime;

    private String tranStartTime;

    private String tranEndTime;

    private String custId;

    private Long acctTypeClassId;

    private String tranOutAcct;

    private String tranOutName;

    private Long tranOutAdvId;

    private String tranInAcct;

    private String tranInName;

    private Long tranInAdvId;

    private String tranNo;

    private Long agentId;

    private List<Long> agents;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    private Long corporateId;

    /**
     * sql是否连表
     */
    private boolean join;
}
