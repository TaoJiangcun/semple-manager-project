package com.semple.manager.data.entity;

import com.semple.manager.data.bean.SquidUserPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * @description: squid用户每日统计数据
 * @author: afaming
 * @date: 2025-12-26 16:05:05
 */
@Data
public class SquidLogUserCountBean implements Serializable {


    //最新登录时间
    private String latestLoginTime;

    //登录总次数
    private Integer loginTotalNum;

    //总流量
    private Long totalTraffic;


    List<SquidUserPage> squidUserPages;
}
