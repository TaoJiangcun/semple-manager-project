package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryCustomerReserveAcctDetailReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/29 14:48
 * @Version 1.0
 */
@Data
public class QueryCustomerReserveAcctDetailReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    //备款账户id
    @NotEmpty(message = "备款账户不能为空")
    private String reserveFundId;

    //交易类型
    private String tranType;

    //交易类型
    private String startTime;

    //交易类型
    private String endTime;
}
