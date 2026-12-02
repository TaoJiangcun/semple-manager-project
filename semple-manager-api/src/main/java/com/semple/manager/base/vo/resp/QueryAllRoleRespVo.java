package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryAllRoleRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/10 16:41
 * @Version 1.0
 */
@Data
public class QueryAllRoleRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    private String roleName;

    private String roleKey;

}
