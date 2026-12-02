package com.semple.manager.data.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;

/**
 * @ClassName AdOptLogTask
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 14:56
 * @Version 1.0
 */
@Data
public class AdOptLogTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String accts;

    private String startTime;

    private String endTime;

    private Integer taskStatus;

    private String downloadUrl;

    private String acctType;


    private String agentType;


    private String remark;

    @TableLogic
    private Integer deleted;

    //创建人
    private String createBy;

    //创建时间
    private Date createTime;

    //更新人
    private String updateBy;

    //更新时间
    private Date updateTime;
}
