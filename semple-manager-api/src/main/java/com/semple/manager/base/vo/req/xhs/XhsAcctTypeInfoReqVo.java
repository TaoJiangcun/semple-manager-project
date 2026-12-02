package com.semple.manager.base.vo.req.xhs;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * @author zengzhewen
 * @date 2025/5/7 17:42
 * @description: 小红书账号分类
 */
@Data
public class XhsAcctTypeInfoReqVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 账户分类名称
     */
    private String acctTypeName;

    /**
     * 账户id
     */
    private String acctId;

    /**
     * 代理商vsellerId
     */
    private String virtualSellerId;
}
