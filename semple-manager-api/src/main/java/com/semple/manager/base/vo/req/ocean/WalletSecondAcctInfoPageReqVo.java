package com.semple.manager.base.vo.req.ocean;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/2 16:28
 * @description: 分页入参
 */
@Data
public class WalletSecondAcctInfoPageReqVo extends PageReqVo {

    /**
     * 客户id
     */
    private String custId;

    /**
     * 账户分类
     */
    private Integer acctType;

    /**
     * 钱包ID/名称
     */
    private String info;

    /**
     * 公司id
     */
    private Long corporateId;
}
