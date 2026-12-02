package com.semple.manager.hotmaterialderive.req.vo;


import lombok.Data;

import java.util.List;

@Data
public class TaskStatusContentReqVo implements java.io.Serializable {


    private Long task_id;


    private String status;


    private String message;


    private List<String> video_ids;

    private Long advertiser_id;

}
