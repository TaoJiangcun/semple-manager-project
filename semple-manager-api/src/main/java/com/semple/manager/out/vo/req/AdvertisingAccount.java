package com.semple.manager.out.vo.req;

import lombok.Data;

/**
 * @ClassName: AdvertisingAccount
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/29 16:21
 * @Version: 1.0
 */
@Data
public class AdvertisingAccount {
    //客户名称
    private String customerName;
    //账户名称
    private String accountTitle;
    //账户主体
    private String accountSubject;
    //账户Id
    private String advertiserId;
    //账户分类
    private String classificationOfAccount;
    //运营负责人
    private String productManagement;
    //操作
    private String operation;



}
