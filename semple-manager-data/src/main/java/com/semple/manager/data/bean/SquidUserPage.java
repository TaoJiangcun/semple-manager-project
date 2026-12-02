package com.semple.manager.data.bean;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: aofaming
 * @date: 2025/12/26 14:05
 * @description: squid用户访问页面
  */
@Data
public class SquidUserPage implements Serializable {

    private Long id;

    private String userAccount;

    private String url;

    private Date time;

    private String serverIp;
}
