package com.semple.manager.hotmaterialderive.resp.vo;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class TaskVideoRespVo implements java.io.Serializable{


    private Long id;

    //视频 ID
    private String videoId;

    //预览链接
    private String videoUrl;

    //视频首帧截图
    private String  posterUrl;

    //视频大小
    private String  videoSize;

    //预览链接
    private BigDecimal duration;

    //视频标题
    private String title;

    //策略
    private String strategy;

    //生效策略名称
    private String strategyName;

    //策略描述
    private String strategyDescription;

    //策略生效视频时间戳
    private String applyTimes;
}
