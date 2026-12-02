package com.semple.manager.data.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryTaskListRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 17:06
 * @Version 1.0
 */
@Data
public class QueryMonitorTaskListRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String downloadUrl;

    private String downloadFailUrl;

    private String downloadDetailUrl;

    private String downloadAccountUrl;

    private String taskStatus;

    private String endTime;

    private String startTime;

    private String acctType;

    private String countTime;

    private String remark;

    private String accts;

    private String createTime;
}
