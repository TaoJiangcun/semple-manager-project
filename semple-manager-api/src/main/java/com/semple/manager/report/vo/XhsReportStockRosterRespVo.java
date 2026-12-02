package com.semple.manager.report.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/10 10:33
 * @description: 存量名单返回
 */
@Data
public class XhsReportStockRosterRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 名称
     */
    private String name;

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
     * 月份
     */
    private List<String> monthList;

    /**
     * 主体名称
     */
    private List<String> subjectName;

    /**
     * 总主体数
     */
    private Integer count;

    /**
     * 是否可删除
     */
    private Boolean canRemove;
}
