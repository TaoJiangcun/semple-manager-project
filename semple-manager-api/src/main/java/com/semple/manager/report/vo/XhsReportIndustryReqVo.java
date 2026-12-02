package com.semple.manager.report.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/9 17:28
 * @description: 小红书报表 行业分类
 */
@Data
public class XhsReportIndustryReqVo {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 类型
     */
    private String type;

    /**
     * 行业属性（1:重点行业 2:其他行业）
     */
    private Integer industryAttribute;

    /**
     * 创建人
     */
    private String createName;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createDay;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date updateDay;

    /**
     * 详情 例：生活服务：摄影写真、美容美发
     */
    private List<Industry> details;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Industry{
        /**
         * 父级行业名称
         */
        private String first;

        /**
         * 子行业名称
         */
        private List<String> second;
    }
}
