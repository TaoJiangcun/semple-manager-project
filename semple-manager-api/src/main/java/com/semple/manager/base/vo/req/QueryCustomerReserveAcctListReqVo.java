package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryCustomerReserveListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/29 11:33
 * @Version 1.0
 */
@Data
public class QueryCustomerReserveAcctListReqVo  implements Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    /**所属客户**/
    private String custId;


    /**备款账户名称或者账号**/
    private String name;

    private String id;

    private List<Long> agents;
}
