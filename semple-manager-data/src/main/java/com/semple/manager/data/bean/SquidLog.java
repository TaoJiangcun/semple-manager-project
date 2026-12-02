package com.semple.manager.data.bean;


import lombok.Data;

import java.util.Date;

@Data
public class SquidLog {


    private Long id;

    private String serverIp;

    private Date time;

    private String statusCode;

    private String method;

    private String url;

    private String contentType;

    private String clientIp;

    private Long bytes;

    private String hierarchy;

    private String rfc931;

    private Long duration;

    private String message;
}
