package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName OceanAcctApplyApprovalReqVo
 * @Description 巨量开户申请审批请求vo
 * @Author aofaming
 * @Date 2024/8/15 18:49
 * @Version 1.0
 */
@Data
public class OceanAcctApplyApprovalReqVo implements Serializable {




    @NotNull(message = "申请id必填！")
    private Long id;


    //审批状态
    @NotEmpty(message = "审批状态必填！")
    private String approvalStatus;


    //广告账户集合
    private List<AdvAcctInfoReqVo> advList;
}
