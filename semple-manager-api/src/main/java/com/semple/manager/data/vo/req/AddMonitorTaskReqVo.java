package com.semple.manager.data.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;


import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddTaskReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 14:38
 * @Version 1.0
 */
@Data
public class AddMonitorTaskReqVo implements Serializable {



    @NotEmpty(message = "账户必填")
    private String accts;

    @NotEmpty(message = "开始时间必填")
    private String startTime;

    @NotEmpty(message = "结束时间必填")
    private String endTime;

    @NotEmpty(message = "代理商必填")
    private String agentType;

    private String acctType;

    private String platform;

    private String remark;

    List<AdvAcctMonitorReqVo> advAcctList;
}
