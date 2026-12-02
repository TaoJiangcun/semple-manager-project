package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPayRecordApproveListRespVo
 * @Description 查询打款审核列表返回vo
 * @Author aofaming
 * @Date 2024/8/5 14:58
 * @Version 1.0
 */
@Data
public class QueryPayRecordApprovalListRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //上传人用户id
    private String uploader;

    //上传时间
    private String uploadTime;

    //上传文件名称
    private String fileName;

    //到账开始时间
    private String receivedTime;

    //匹配状态 1 处理中，2 已完成
    private Integer matchStatus;

    //匹配成功数量
    private Integer matchSuccessCount;

    //匹配失败数量
    private Integer matchFailCount;
}
