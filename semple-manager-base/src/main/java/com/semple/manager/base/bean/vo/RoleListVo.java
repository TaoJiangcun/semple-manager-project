package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName RoleListVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 18:03
 * @Version 1.0
 */
@Data
public class RoleListVo {


    //公司id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    //角色id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    //用户名称
    private String userName;
}
