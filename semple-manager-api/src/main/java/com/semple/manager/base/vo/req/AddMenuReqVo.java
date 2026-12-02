package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddMenuReqVo
 * @Description 添加菜单请求参数vo
 * @Author aofaming
 * @Date 2024/7/16 10:53
 * @Version 1.0
 */
@Data
public class AddMenuReqVo implements Serializable {


    /** 菜单类型 **/
    private String menuType;

    /**
     * 父级id
     **/
    private Long parentMenuId;



    private List<MenuReqVo> menuList;
}
