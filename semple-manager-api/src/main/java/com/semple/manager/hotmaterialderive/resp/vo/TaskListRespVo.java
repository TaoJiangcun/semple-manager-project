package com.semple.manager.hotmaterialderive.resp.vo;


import lombok.Data;

import java.util.List;

@Data
public class TaskListRespVo implements java.io.Serializable{


    //id
    private String id;

    //广告账户id
    private String  advertiserId;

    //广告账户名称
    private String advertiserName;

    //素材文件名
    private String filename;

    //裂变的是视频数量
    private Integer videoCount;

    //任务状态  FAILED 任务失败 INIT 任务初始化 PART_SUCCESS 任务部分成功 PPOCESSING 任务处理中 SUCCESS 任务成功
    private String taskStatus;


    private String taskStatusDes;

    //任务状态码
    private String statusCode;

    //任务状态信息
    private String statusMessage;

    //添加人
    private String createBy;

    //添加时间
    private String createTime;


    //
    private List<TaskVideoRespVo> taskViddeos;
}
