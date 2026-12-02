package com.semple.manager.base.vo.req;


import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AddAgentReservUpdateRecordReqVo implements java.io.Serializable{

    //资金操作类型 1加款 2减款
    @NotNull(message = "操作类型不能为空")
    private Integer optType;


    //所属客户
    @NotNull(message = "所属客户不能为空")
    private Long agentId;

    //金额
    @NotNull(message = "操作金额不能为空")
    private BigDecimal amount;


    //操作原因
    @NotEmpty(message = "操作原因不能为空")
    private String reason;

    //上传凭证文件列表
    private List<String> fileList;
}
