package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class HotMaterialAdvertiser extends BaseEntity{

    @TableId(type = IdType.AUTO)
    private Long id;

    //广告账户id
    private String  advertiserId;

    //广告账户名称
    private String advertiserName;

    //账户类型 ad,qianchuan,benditui
    private String acctType;

    //代理商id
    private Long agentId;

    //公司id
    private Long corporateId;
}
