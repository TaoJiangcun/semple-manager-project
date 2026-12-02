package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryRoleListRespVo
 * @Description 查询角色列表请求返回vo
 * @Author aofaming
 * @Date 2024/7/15 16:54
 * @Version 1.0
 */
@Data
public class QueryRoleListRespVo implements Serializable {

    //用户id/部门id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;


    //用户名称/部门名称
    private String name;

    // 员工所属部门
    private String deptName;

    //角色名称
    private String roleName;

    //角色id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    //上级名称
    private String leaderUserName;

    //创建时间
    private String createTime;

    //角色类型
    private String roleType;
}
