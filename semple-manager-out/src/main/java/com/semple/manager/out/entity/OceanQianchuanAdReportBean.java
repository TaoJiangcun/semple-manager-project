package com.semple.manager.out.entity;

import lombok.Data;

/**
 * @ClassName OceanQianchuanAdReportBean
 * @Description 巨量千川广告计划数据实体bean
 * @Author aofaming
 * @Date 2024/3/14 15:04
 * @Version 1.0
 */
@Data
public class OceanQianchuanAdReportBean {


    //广告主id
    private Long advertiserId;

    //计划id
    private Long adId;

    //消耗
    private Double statCost;

    //展示次数
    private Double showCnt;


}
