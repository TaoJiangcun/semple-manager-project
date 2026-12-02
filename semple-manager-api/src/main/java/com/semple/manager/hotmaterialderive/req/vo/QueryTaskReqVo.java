package com.semple.manager.hotmaterialderive.req.vo;


import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class QueryTaskReqVo implements java.io.Serializable{

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    //广告账户id
    private String advertiserId;

    //素材视频id
    private String materialId;

    //开始时间
    private String startTime;

    //结束时间
    private String endTime;

    //任务状态
    private String taskStatus;


    private Long corporateId;
}
