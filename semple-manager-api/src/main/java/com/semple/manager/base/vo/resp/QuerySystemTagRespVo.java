package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QuerySystemTagRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:18
 * @Version 1.0
 */
@Data
public class QuerySystemTagRespVo  implements Serializable  {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //系统标签名称
    private String systemTagName;

    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //代理商名称
    private String agentName;

    //创建人
    private String createBy;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private String createTime;
}
