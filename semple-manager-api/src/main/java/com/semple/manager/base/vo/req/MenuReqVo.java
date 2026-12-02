package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName MenuReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/17 11:12
 * @Version 1.0
 */
@Data
public class MenuReqVo implements Serializable {



    //菜单名称
    private String menuName;

    //路径key
    private String pathKey;

    //地址路径path
    private String path;
}
