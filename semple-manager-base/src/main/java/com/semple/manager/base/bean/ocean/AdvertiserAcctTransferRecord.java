package com.semple.manager.base.bean.ocean;

import lombok.Data;

@Data
public class AdvertiserAcctTransferRecord extends BaseEntity{


    private Long id;


    private Long advertiserId;


    private Long agentId;


    //转户类型1.转出 2 转入
    private Integer transferType;
}
