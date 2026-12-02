package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotMaterialAdvertiserCost extends BaseEntity {


    @TableId(type = IdType.AUTO)
    private Long id;

    //广告账户id
    private String advertiserId;


    //累计消耗
    private String materialId;

    //素材名称
    private String materialName;

    //累计消耗
    private BigDecimal statCost;


    //累计点击次数
    private Long clickCnt;

    //转化数
    private Long attributionConvertCnt;

    //转化率
    private BigDecimal attributionConversionRate;


    //点击率
    private BigDecimal ctr;

    //roi
    private BigDecimal roi;

    //开始日期
    private String startTime;


    //截止日期
    private String endTime;

    private String videoId;

    private String videoUrl;

    private String posterUrl;

    private String fileName;

    private String format;

    private BigDecimal duration;
}
