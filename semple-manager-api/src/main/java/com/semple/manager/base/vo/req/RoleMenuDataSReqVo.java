package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName RoleMenuDataSReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/5 15:20
 * @Version 1.0
 */
@Data
public class RoleMenuDataSReqVo implements Serializable {

    //目录名称
    private String name;
    //数据权限
    private Integer isSelect;
}
