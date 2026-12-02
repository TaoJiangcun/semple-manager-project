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
 * @className QueryAgentInfoListReqVo
 * @date 2024/8/13
 * @description TODO
 */
@Data
public class QueryAgentInfoShortRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    private String agentName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientId;
}
