package com.semple.manager.report.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/9/15 10:18
 * @description: 暗点考核返回列表
 */
@Data
public class XhsReportDarkSpotAssessmentRespVo {

    /**
     * 日期
     */
    public String dateStr;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    public Date createTime;

    /**
     * 列表数据
     */
    private List<DarkSpot> dataList;


    @Data
    public static class DarkSpot{
        /**
         * ID
         */
        @JsonSerialize(using = ToStringSerializer.class)
        @TableId(type = IdType.ASSIGN_ID)
        private Long id;

        /**
         * 日期 (yyyy-MM-dd)
         */
        private String dateStr;

        /**
         * 行业分类ID
         */
        @JsonSerialize(using = ToStringSerializer.class)
        private Long industryTypeId;

        /**
         * 行业分类名称
         */
        private String industryTypeName;

        /**
         * 行业属性名称
         */
        private String industryAttributeName;

        /**
         * 双月绑定spu赛道行业竞价消耗
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal data1;

        /**
         * 双月赛道行业竞价消耗
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal data2;

        /**
         * 重点行业业绩（双月≥50万）
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal data3;

        /**
         * 其他行业业绩（双月≥30万）
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal data4;

        /**
         * 上双月且本双月总消耗均≥18万客户数
         */
        private Integer data5;

        /**
         * 上双月总消耗均≥18万客户数
         */
        private Integer data6;

        /**
         * spu业绩占比（指标完成）=双月绑定spu赛道行业竞价消耗/双月赛道行业竞价消耗*100%
         */
        private String data7;

        /**
         * 有效客户留存率（指标完成）：上双月且本双月总消耗均≥18万客户数/上双月总消耗≥18万客户数*100%
         */
        private String data8;

    }
}
