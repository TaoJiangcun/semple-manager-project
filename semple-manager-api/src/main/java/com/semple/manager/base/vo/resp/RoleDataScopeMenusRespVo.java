package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName RoleDataScopeMenusRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/5 14:45
 * @Version 1.0
 */
@Data
public class RoleDataScopeMenusRespVo  implements Serializable {

    private String name;

    private Integer isSelect;
}
