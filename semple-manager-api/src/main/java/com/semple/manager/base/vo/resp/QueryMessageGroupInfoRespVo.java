package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryMessageGroupInfoRespVo
 * @date 2024/8/26
 * @description 消息群返回信息
 */
@Data
public class QueryMessageGroupInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long messageTypeId;
    private String messageTypeName;
    private String groupId;
    private String groupName;
    private String extendData;
}
