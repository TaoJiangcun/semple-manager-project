package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName RoleMenuVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/12 17:56
 * @Version 1.0
 */
@Data
public class RoleMenuVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;

    private String menuName;

    private String menuType;

    private String pathKey;

    private Integer isSelect;
}
