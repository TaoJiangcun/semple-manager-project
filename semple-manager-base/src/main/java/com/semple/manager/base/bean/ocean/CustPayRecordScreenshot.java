package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName CustPayRecordScreenshot
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/25 15:00
 * @Version 1.0
 */
@Data
public class CustPayRecordScreenshot extends BaseEntity {

    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String  payRecordId;

    private String screenshotUrl;
}
