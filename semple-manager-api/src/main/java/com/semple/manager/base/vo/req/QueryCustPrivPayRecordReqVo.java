package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryCustPrivPayRecordReqVo
 * @Description 查询客户对私打款列表请求参数
 * @Author aofaming
 * @Date 2024/10/25 15:37
 * @Version 1.0
 */
@Data
public class QueryCustPrivPayRecordReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 打款账号
     */
    private Long payAcctId;

    /**
     * 收款账号
     */
    private Long receiptId;

    /**
     * 打款账户
     */
    private String payAcctNo;

    /**
     * 打款人
     */
    private String payAcctName;

    /**
     * 收款账户
     */
    private String collectAcctNo;

    /**
     * 公司id
     */
    private Long corporateId;

    //开始时间
    private String startTime;

    //结束时间
    private String endTime;

    //备款账户id
    private String reserveId;

    //资金账户名称
    private String reserveFundName;

    /**
     * 打款人名称
     */
    private String payUserName;

    private String userId;

    /**
     * 审核状态 (1:待审核 2:已审核 3:已驳回)
     */
    private Integer approvalStatus;

    private String id;


}
