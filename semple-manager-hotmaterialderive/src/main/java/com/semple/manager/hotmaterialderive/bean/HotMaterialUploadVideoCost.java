package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotMaterialUploadVideoCost extends BaseEntity{

    @TableId(type = IdType.AUTO)
    private Long id;

    //广告主id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;


    //账户类型
    private String acctType;

    //素材id
    private String materialId;

    //素材名称
    private String materialName;

    //视频id
    private String videoId;

    //视频地址
    private String videoUrl;

    //视频手针
    private String posterUrl;

    //视频类型 1，裂变视频 ，2 二创视频
    private String videoType;

    //视频文件名称
    private String fileName;

    //累计消耗
    private BigDecimal statCost;

    //支付roi
    private BigDecimal roi;

    //成本
    private BigDecimal cost;

    //代理商id
    private Long agentId;

    //公司id
    private Long corporateId;


    private Long acctTypeId;
}
