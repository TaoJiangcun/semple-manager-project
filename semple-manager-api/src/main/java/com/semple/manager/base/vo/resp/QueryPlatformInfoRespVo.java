package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName QueryPlatformInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/9 11:40
 * @Version 1.0
 */
@Data
public class QueryPlatformInfoRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //平台名称
    private String platformName;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
