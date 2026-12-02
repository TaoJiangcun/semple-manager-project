package com.semple.manager.report.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年09月10日 17:04
 * @description 小红书每日消耗主体
 */
@Data
public class XhsDailyConsumptionSubject {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Date dataDate;

    // 在投主体数
    private Integer activeSubjectNum;

    // 日销3K主体数
    private Integer DailySales3kActiveSubjectNum;

    // 日销1W主体数
    private Integer DailySales1wActiveSubjectNum;

    private Date createTime;

    private Long corporateId;

}
