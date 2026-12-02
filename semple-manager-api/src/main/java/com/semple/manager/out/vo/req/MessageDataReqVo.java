package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName MessageDataReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/2 15:52
 * @Version 1.0
 */
@Data
public class MessageDataReqVo implements Serializable {

    private String appinfo;

    private List at_list;

    private String cdn_data;

    private String content;

    private Integer content_type;

    private String conversation_id;

    private Integer is_pc;

    private String local_id;

    private String receiver;

    private String send_time;

    private String sender;

    private String sender_name;

    private String server_id;
}
