package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className QueryRebateEffectiveStatusCountReqVo
 * @date 2024/9/7
 * @description 查询生效状态统计请求参数
 */
@Data
public class QueryRebateEffectiveStatusCountRespVo implements Serializable {
    private Long total;
    private String effectiveStatusCode;
}
