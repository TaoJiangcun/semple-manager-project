package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @ClassName QueryXhsGroupMessageRespVo
 * @Author feilong
 * @Date 2026/3/31 14:30
 * @Description
 */
@Data
public class QueryXhsGroupMessageRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 群聊消息类型 1. 绑定群聊 2. 发送口令
     */
    private Integer groupMessageType;

    private String groupMessageTypeName;

    /**
     * 是否开启
     */
    private Integer isOpen;

    /**
     * 口令
     */
    private String passphrase;

    /**
     * 内容
     */
    private String content;
    //创建人
    private String createBy;

    private String createByName;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
