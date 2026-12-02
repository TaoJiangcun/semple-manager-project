package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoMaterialAuditFile extends BaseEntity{


    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 视频文件名称
     */
    private String videoName;

    /**
     * 视频文件首帧地址
     */
    private String posterUrl;

    /**
     * 视频素材id
     */
    private String videoId;

    /**
     * 代理商
     */
    private Long agentId;


    /**
     * 账户类型id
     */
    private Long acctTypeId;


    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 素材id
     */
    private String materialId;

    /**
     * 视频播放url
     */
    private String videoUrl;

    /**
     * 素材url
     */
    private String url;

    /**
     * 上传人
     */
    private String uploader;

    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;

    /**
     * 上传状态code
     */
    private String uploadStatusCode;

    /**
     * 上传状态msg
     */
    private String uploadStatusMsg;

    /**
     * 视频文件地址
     */
    private String videoFileUrl;

    /**
     * 公司id
     */
    private Long corporateId;
}
