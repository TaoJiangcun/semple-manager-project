package com.semple.manager.base.vo.req.tx;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryAdvAcctReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 15:42
 * @Version 1.0
 */
@Data
public class QueryTxAdvAcctReqVo implements Serializable {


    // 第几页
    private Integer pageIndex;

    // 每页条数
    private Integer pageSize;

    private Long corporateId;
    private String custId;
    private String advertiserName;
}
