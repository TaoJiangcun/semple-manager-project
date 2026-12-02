package com.semple.manager.report.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年09月10日 15:14
 * @description 小红书日累计消耗
 */
@Data
public class XhsDailyConsumption {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Date dataDate;
    private BigDecimal fee;
    private Date createTime;
    private Long corporateId;
}
