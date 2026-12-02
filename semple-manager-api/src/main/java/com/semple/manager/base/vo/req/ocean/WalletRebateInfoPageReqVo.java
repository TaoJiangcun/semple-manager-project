package com.semple.manager.base.vo.req.ocean;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/12 16:21
 * @description:
 */
@Data
public class WalletRebateInfoPageReqVo extends PageReqVo {

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 生效状态 {link EffectiveStatusEnum#getCode()}
     */
    private String effectiveStatus;

    /**
     * id
     */
    private Long rePointId;
}
