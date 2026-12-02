package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddFeiShuMessageCardInfoReqVo
 * @date 2024/9/18
 * @description 飞书消息卡片新增更新请求参数
 */
@Data
public class FeiShuMessageCardInfoReqVo implements Serializable {
    private Long id;
    private Long messageCardTypeId;
    private String templateId;
}
