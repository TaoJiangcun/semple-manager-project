package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class HotMaterialDeriveTask extends BaseEntity{


    @TableId(type = IdType.AUTO)
    private Long id;

    //素材id
    private String  materialId;

    //广告账户id
    private String  advertiserId;

    //广告账户名称
    private String advertiserName;

    //素材文件名称
    private String materialFileName;

    //生效策略
    private String strategies;

    //禁止策略
    private String excludeStrategies;

    //提交裂变返回状态
    private Long submitStatusCode;

    //提交裂变返回信息
    private String submitStatusMessage;

    //任务id
    private String taskId;

    //任务状态
    private String taskStatus;

    //任务返回码
    private String statusCode;

    //任务返回信息
    private String statusMessage;

    //原爆款素材 ID
    private Long originMaterialId;

    //公司id
    private Long corporateId;
}
