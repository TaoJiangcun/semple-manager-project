package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryCustomerPayAcctListReqVo
 * @Description 查询客户打款账户列表请求vo
 * @Author aofaming
 * @Date 2024/7/26 14:46
 * @Version 1.0
 */
@Data
public class QueryCustomerPayAcctListReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    private String bankName;


    private String bankNo;


    private String custId;

    private String name;

    private List<Long> agents;

    /**
     * 公司id
     */
    private Long corporateId;



}
