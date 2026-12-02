package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月05日 17:51
 * @description
 */
@Data
public class QueryTxAccountViolationDetailsRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 腾讯违规单id
    private String orderId;
    // 账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long uid;

    //  公司名称
    private String companyName;

    private String custId;
    // 客户名称
    private String custName;

    private String responsName;

    // 客户部门id
    private String deptName;
    // 违规 TID
    private String tid;

    // 违规 DCID
    private String dcid;

    // 违规时间
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date illegalTime;
    // 违规节点/对象
    private String newIllegalObj;
    // 账户处罚动作
    private Integer actionType;

    private String actionTypeDesc;

    // 处罚比例
    private Integer punishRatio;

    // 处罚金额
    private Integer punishMoney;

    // 保证金扣罚单号
    private Integer deductId;

    // 扣除保证金金额
    private Integer deductMoney;

    // 处罚时间，如 2025-08-01 18:01:07
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date pushTime;

    // 处罚等级
    private Integer level;

    private String levelDesc;
    //处罚原因
    private String reason;

    // 处罚场景
    private String illegalScene;

    // 处罚凭证列表
    private String certificateList;

}
