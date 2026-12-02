package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName RoleMenusRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/22 16:13
 * @Version 1.0
 */
@Data
public class RoleMenusRespVo implements Serializable {


    private String name;

    private Integer isSelect;

    private List<String> children;
}
