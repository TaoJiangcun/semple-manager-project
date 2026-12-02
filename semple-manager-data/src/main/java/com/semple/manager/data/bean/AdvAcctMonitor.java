package com.semple.manager.data.bean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class AdvAcctMonitor implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String advId;

    private Long taskId;

    private String platform;

    private String addType;

    private String advertiserSubject;


    private String advChannel;


    private String advBusiness;


    private String advMedium;


    private String advSupport;

    private String addTime;

    private String acctType;

    private String agentType;
}
