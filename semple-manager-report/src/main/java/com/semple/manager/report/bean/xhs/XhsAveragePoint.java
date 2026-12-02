package com.semple.manager.report.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年09月15日 18:31
 * @description 小红书平均点位
 */
@Data
public class XhsAveragePoint {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Date dataDate;
    private BigDecimal averagePoint;
    private Long corporateId;
    private Date createTime;
}
