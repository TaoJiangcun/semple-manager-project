package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


import java.io.Serializable;

/**
 * @ClassName QueryClaimListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/6 15:36
 * @Version 1.0
 */
@Data
public class QueryClaimListReqVo implements Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    private String id;



    private String custId;


    private String payAcctNo;


    private String collectAcctNo;


    private Long corporateId;




}
