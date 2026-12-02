package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName VideoUploadRespVo
 * @Description 上传视频返回vo
 * @Author aofaming
 * @Date 2024/2/23 10:16
 * @Version 1.0
 */
@Data
public class VideoUploadRespVo implements Serializable {

    private String videoId;

    private Integer size;

    private Integer width;

    private Integer height;

    private String videoUrl;

    private Integer duration;

    private String videoSignature;

    private Integer materialId;

}
