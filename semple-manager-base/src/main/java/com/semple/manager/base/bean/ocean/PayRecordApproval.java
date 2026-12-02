package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

/**
 * @ClassName PayRecordApprove
 * @Description 打款审批
 * @Author aofaming
 * @Date 2024/8/2 14:59
 * @Version 1.0
 */
@Data
public class PayRecordApproval extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    //上传人用户id
    private String uploader;

    //上传时间
    private Date uploadTime;

    //上传文件名称
    private String fileName;


    //到账开始时间
    private Date receivedStartTime;

    //到账结束时间
    private Date receivedEndTime;

    //匹配状态 1 处理中，2 已完成
    private String matchStatus;

    //匹配成功数量
    private Integer matchSuccessCount;

    //匹配失败数量
    private Integer matchFailCount;
}
