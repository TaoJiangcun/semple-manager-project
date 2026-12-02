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
 * @className CustomerGroupInfoRespVo
 * @date 2024/7/1
 * @description 客户群返回值
 */
@Data
public class CustomerGroupInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 客户id
    private  String custName;

    // 消息平台名称
    private String messagePlatformCode;

    private String messagePlatformName;

    // 群名称
    private String groupName;

    // 群id
    private String groupId;

    private Integer clientId;


    private String xbotName;


    private String xbotAvatar;


    private String wechatUserId;

    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date createTime;
}
