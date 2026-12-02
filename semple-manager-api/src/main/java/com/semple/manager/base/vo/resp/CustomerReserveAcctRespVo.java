package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/1/9 15:53
 * @description: 客户备款账户
 */
@Data
public class CustomerReserveAcctRespVo {

    private String id;

    /**所属客户**/
    private String custId;

    /**备款账户名称**/
    private String name;

    /**打款账户类型**/
    private String businessType;
}
