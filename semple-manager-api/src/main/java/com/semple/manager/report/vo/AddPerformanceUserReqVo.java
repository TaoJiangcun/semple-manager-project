package com.semple.manager.report.vo;


import lombok.Data;

import java.util.List;

@Data
public class AddPerformanceUserReqVo implements java.io.Serializable{


    private List<String> users;

    // 身份 1 商务 2 媒介
    private String role;
}
