package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zengzhewen
 * @date 2026/5/21 15:23
 * @description:
 */
@Data
public class XhsCustPaySettingRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 创建人
     */
    private String createBy;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    /**
     * 客户名称
     */
    private String custName;

    /**
     * 负责人名称
     */
    private String responseName;

    /**
     * 负责人部门
     */
    private String responseDept;

    /**
     * 创建人名称
     */
    private String createByName;
}
