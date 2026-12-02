package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className QueryMessageType
 * @date 2024/8/26
 * @description 消息类型返回值
 */
@Data
public class QueryMessageTypeRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String messageTypeName;
}
