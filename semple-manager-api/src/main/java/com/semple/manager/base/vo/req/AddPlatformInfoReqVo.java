package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddPlatformInfoReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 19:31
 * @Version 1.0
 */
@Data
public class AddPlatformInfoReqVo implements Serializable {

    //平台名称
    private String platformName;

}
