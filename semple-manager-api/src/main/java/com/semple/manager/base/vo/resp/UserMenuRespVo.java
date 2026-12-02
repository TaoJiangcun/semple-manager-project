package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName UserMenuRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/18 13:08
 * @Version 1.0
 */
@Data
public class UserMenuRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;

    //地址
    private String menuName;

    //地址
    private String path;

    //地址key
    private String pathKey;

    //表单类型
    private String menuType;


    //子菜单
    private List<UserMenuRespVo> children;
}
