package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddRecipientAgentReqVo
 * @date 2024/8/13
 * @description TODO
 */
@Data
public class AddRecipientAgentReqVo implements Serializable {
    //收款账户id
    private Long recipientId;


    //代理商id
    private Long agentId;
}
