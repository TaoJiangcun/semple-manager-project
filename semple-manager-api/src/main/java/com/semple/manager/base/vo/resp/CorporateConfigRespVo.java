package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className CorporateConfigRespVo
 * @date 2024/6/27
 * @description TODO
 */
@Data
public class CorporateConfigRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     *
     * 公司配置类型管理ID
     */
    private Long corporateConfigTypeId;
    /**
     * 关联公司ID
     */
    private Long corporateId;
    /**
     * 配置信息，使用时需要转成JSON
     */
    private String config;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date updateTime;
}
