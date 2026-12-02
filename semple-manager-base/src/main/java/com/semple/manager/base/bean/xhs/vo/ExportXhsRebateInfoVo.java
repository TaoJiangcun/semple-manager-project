package com.semple.manager.base.bean.xhs.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoRespVo
 * @date 2024/7/3
 * @description TODO
 */
@Data
public class ExportXhsRebateInfoVo implements Serializable {


    @ExcelColumn(value = 0, title = "ID")
    private String id;


    @ExcelColumn(value = 1, title = "所属客户")
    private String custName;

    // 生效时间
    @ExcelColumn(value = 2, title = "生效时间")
    private String effectiveTime;

    // 结束时间
    @ExcelColumn(value = 3, title = "子账户名称")
    private String subAdvertiserName;

    // 结束时间
    @ExcelColumn(value = 4, title = "子账户ID")
    private String subAdvertiserId;

    @ExcelColumn(value = 5, title = "代理商")
    private String agentName;


    @ExcelColumn(value = 6, title = "返点类型")
    private String rebateTypeName;


    @ExcelColumn(value = 7, title = "对公政策")
    private BigDecimal publicPolicy;


    @ExcelColumn(value = 8, title = "对私政策")
    private BigDecimal privatePolicy;


    // 对公后返
    @ExcelColumn(value = 9, title = "对公后返")
    private BigDecimal publicAfter;


    @ExcelColumn(value = 10, title = "对私后返")
    private BigDecimal privateAfter;


    @ExcelColumn(value = 11, title = "创建人")
    private String createName;
}
