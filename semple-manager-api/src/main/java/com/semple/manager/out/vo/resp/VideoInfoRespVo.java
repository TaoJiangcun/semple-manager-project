package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class VideoInfoRespVo implements Serializable {


    //视频素材id
    private String videoId;

    //视频大小
    private Long size;

    //视频宽度
    private Long width;

    //视频高度
    private Long height;

    // 视频播放url
    private String videoUrl;


    //视频播放时长
    private Double duration;


    //素材id，视频素材唯一标识
    private String materialId;

    //视频md5
    private String videoSignature;
}
