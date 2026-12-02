package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName QueryCustPriPayRecordRespVo
 * @Description 查询客户对私打款列表返回vo
 * @Author aofaming
 * @Date 2024/10/25 15:42
 * @Version 1.0
 */
@Data
public class QueryCustPriPayRecordRespVo implements Serializable {

    private String id;

    //所属客户
    private String custId;

    private String custName;

    //负责人
    private String responsId;
    private String responsName;

    //负责人部门
    private String responsDept;

    private String payAcctName;

    private String payAcctNo;

    private String payUserName;

    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;

    //打款金额
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal payAmount;

    //备款账户
    private String reserveFundId;

    //补充金额
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal extraAmount;

    //补充原因
    private String reason;

    //备款账户名称
    private String reserveFundName;

    //打款日期
    private String receivedTime;

    //认领人
    private String claimById;
    private String claimBy;

    //认领时间
    private String claimTime;

    private String  screenshot;

    /**
     * 审核状态 (1:待审核 2:已审核 3:已驳回)
     */
    private Integer approvalStatus;

    /**
     * 驳回原因
     */
    private String rejectReason;

    /**
     * 打款账号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payAcctId;

    /**
     * 收款账号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long receiptId;

    //打款截图
    private List<String> screenshotList;
}
