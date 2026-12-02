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
 * @className QueryFeiShuMessageCardInfoRespVo
 * @date 2024/9/18
 * @description 飞书消息卡片信息查询返回对象
 */

@Data
public class QueryFeiShuMessageCardInfoRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long messageCardTypeId;
    private String templateId;
}
