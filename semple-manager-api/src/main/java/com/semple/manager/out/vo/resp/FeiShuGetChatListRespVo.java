package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.out.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuGetChatListRespVo
 * @date 2024/8/22
 * @description TODO
 */
@Data
public class FeiShuGetChatListRespVo implements Serializable {
    private String pageToken;
    private List<FeiShuGetChatRespVo> chats;
}
