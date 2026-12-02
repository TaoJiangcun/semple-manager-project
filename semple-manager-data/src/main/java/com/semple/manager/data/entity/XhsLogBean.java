package com.semple.manager.data.entity;

import lombok.Data;

import java.io.Serializable;


@Data
public class XhsLogBean implements Serializable {

    private Long id;

    private String optTime;

    private String  optAccountName;

    private String optIp;

    private String optLevelName;

    private String optObject;

    private Long optObjectId;

    private String optTypeName;

    private String oldValue;

    private String newValue;
}
