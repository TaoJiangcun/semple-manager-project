package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuGetChatRespVo
 * @date 2024/8/22
 * @description 飞书群
 */
@Data
public class FeiShuGetChatRespVo implements Serializable {
    // 群id
    private String chatId;

    //群名称
    private String name;

    //是否外部群
    private Boolean external;
}
