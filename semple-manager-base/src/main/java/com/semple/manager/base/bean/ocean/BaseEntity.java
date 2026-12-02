package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @ClassName BaseEntity
 * @Description 基础实体
 * @Author aofaming
 * @Date 2024/7/8 17:34
 * @Version 1.0
 */
@Data
public class BaseEntity {


    //记录状态 0 不可用，1 可用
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
