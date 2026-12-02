package com.semple.manager.common.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AccountInfoBean
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/17 18:14
 * @Version 1.0
 */
@Data
public class AccountInfoBean implements Serializable {


    private String status;
    private String address;
    private String licenseUrl;
    private String licenseNo;
    private String licenseProvince;

}
