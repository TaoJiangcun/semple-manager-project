package com.semple.manager.report.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/***
 * 业务统计——用户表
 */
@Data
public class PerformanceUser extends BaseEntity  {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    // 用户id
    private String userId;

    // 用户名称
    private String userName;

    // 身份 1 商务 2 媒介
    private String role;

    // 公司id
    private Long corporateId;
}
