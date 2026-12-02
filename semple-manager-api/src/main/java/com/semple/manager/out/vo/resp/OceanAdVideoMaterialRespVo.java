package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author feilong
 * @date 2025年06月10日 17:12
 * @description
 */
@Data
public class OceanAdVideoMaterialRespVo {
    // 视频ID
    private String videoId;

    // 素材id，即多合一报表中的素材id，一个素材唯一对应一个素材id
    private Long materialId;

    // 视频大小
    private Integer size;

    // 视频宽度
    private Integer  width;

    // 视频高度
    private Integer height;

    // 视频地址，仅限同主体进行素材预览查看，若非同主体会返回“素材所属主体与开发者主体不一致无法获取URL”
    //链接仅做预览使用，预览链接有效期为1小时
    private String url;

    // 视频格式
    private String format;

    // 视频md5值
    private String signature;

    // 视频首帧截图，仅限同主体进行素材预览查看，若非同主体会返回“素材所属主体与开发者主体不一致无法获取URL”
    private String posterUrl;

    // 视频时长
    private BigDecimal duration;

    // 码率，单位bps
    private Integer bitRate;

    // 素材来源
    private String source;
    // 素材的上传时间，格式："yyyy-mm-dd HH:MM:SS"
    private String createTime;

    // 素材的文件名
    private String filename;

    // 视频标签
    private List<String> labels;

    // 星图达人ID
    private String starAuthorId;
}
