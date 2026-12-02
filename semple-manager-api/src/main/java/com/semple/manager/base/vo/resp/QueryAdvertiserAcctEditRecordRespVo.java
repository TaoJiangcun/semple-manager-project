package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年08月08日 14:51
 * @description
 */
@Data
public class  QueryAdvertiserAcctEditRecordRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String agentName;

    private String custName;

    // 编辑内容 json字符串
    private String editContent;

    private  Integer editTotal;
    private Integer status;
    private String createUser;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm" , timezone = "GMT+8")
    private Date createTime;
}
