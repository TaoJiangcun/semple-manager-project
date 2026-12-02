package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/9/24 10:05
 * @description: 打款统计查询入参
 */
@Data
public class PayRecordStatisticsReqVo {

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 客户标签 1巨量、2小红书、3快手、4腾讯
     */
    private String tags;

    /**
     * 日期范围 0今日、1昨日、3本周、4本月 5自定义
     */
    private Integer dateType;


    private String startDay;

    private String endDay;
}
