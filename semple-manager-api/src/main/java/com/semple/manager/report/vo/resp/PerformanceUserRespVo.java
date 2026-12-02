package com.semple.manager.report.vo.resp;


import lombok.Data;

@Data
public class PerformanceUserRespVo implements java.io.Serializable{



    private Long id;

    // 用户id
    private String userId;

    // 用户名称
    private String userName;

    // 身份 1 商务 2 媒介
    private String role;


    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
