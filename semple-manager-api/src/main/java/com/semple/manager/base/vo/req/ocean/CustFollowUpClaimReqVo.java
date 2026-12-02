package com.semple.manager.base.vo.req.ocean;

import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/10 16:08
 * @description: 商机管理_认领公海数据
 */
@Data
public class CustFollowUpClaimReqVo {

    /**
     * 跟进记录ID
     */
    private Long id;

    /**
     * 操作人
     */
    private String userId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 凭证（上限10个）
     */
    private List<String> files;
}
