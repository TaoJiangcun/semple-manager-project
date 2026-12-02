package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetPayRecordReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/6 16:53
 * @Version 1.0
 */
@Data
public class GetPayRecordReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    //对公打款类型
    @NotEmpty(message = "打款类型不能为空")
    private String bussinessType;

    //打款账户账户
    @NotNull(message = "打款账户不能为空")
    private Long payAcctId;

    //打款账户账号
    @NotNull(message = "打款账号不能为空")
    private Long payAcctNoId;

    //收款账户名称
    @NotNull(message = "收款账户不能为空")
    private Long receiptId;

    //收款账户账号
    @NotNull(message = "收款账号不能为空")
    private Long receiptNoId;

    //打款金额
    @NotNull(message = "打款金额不能为空")
    private BigDecimal payAmount;

    @NotEmpty(message = "打款时间不能为空")
    private String time;

    private String payAcctName;

    private String payAcctNo;

    private String collectAcctName;

    private String collectAcctNo;
}
