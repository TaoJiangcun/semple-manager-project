package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月11日 15:45
 * @description
 */
@Data
public class TransRecordCapitalDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date tranTime;

    private String tranType;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutAdvId;

    private String tranOutAdvName;
    private String tranOutAdvType;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInAdvId;

    private String tranInAdvName;
    private String tranInAdvType;
    private BigDecimal amount;
    private String tranCapitalType;
    private Integer tranStatus;
    private String reason;
}
