package com.semple.manager.data.vo.req;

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
public class AddTaskReqVo  implements Serializable {


    private String accts;

    private String startTime;

    private String endTime;


    private String agentType;

    private String acctType;


    private String remark;
}
