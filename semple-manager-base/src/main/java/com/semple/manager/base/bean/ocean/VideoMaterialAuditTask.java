package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class VideoMaterialAuditTask extends BaseEntity {


    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 预审任务id
     */
    private Long taskId;


    /**
     * 审核文件id
     */
    private Long auditFileId;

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
     * 视频地址
     */
    private String videoUrl;


    /**
     * 素材地址
     */
    private String url;



    private Long objectId;

    /**
     * 账户ID
     */
    private Long advertiserId;

    /**
     * 账户名称
     */
    private String advertiserName;

    /**
     * 账户主体
     */
    private String advertiserSubject;

    /**
     * 账户类型id
     */
    private Long acctTypeId;


    /**
     * 代理id
     */
    private Long agentId;

    /**
     * 审核状态 (APPROVE/REJECT/AUDITING)
     *
     */
    private String auditStatus;

    /**
     * 审核建议文案
     *
     */
    private String reasonText;

    /**
     * 公司id
     */
    private Long corporateId;
}
