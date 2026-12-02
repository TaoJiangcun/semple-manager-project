package com.semple.manager.data.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @ClassName AdvAcct
 * @Description 广告账户表
 * @Author aofaming
 * @Date 2024/11/5 10:31
 * @Version 1.0
 */
@Data
public class AdvAcct {

    //id
    @TableId(type= IdType.AUTO)
    private Long id;

    private String advId;

    private String addTime;

    private String acctType;

    private String agentType;
}
