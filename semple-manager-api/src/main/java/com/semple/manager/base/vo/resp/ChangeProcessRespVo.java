package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class ChangeProcessRespVo  implements Serializable {


    private Integer execStatus;

    /**更换成功**/
    private Integer successNum;

    /**更换失败**/
    private Integer failNum;

    /**总数量**/
    private Integer totalNum;

    /**执行***/
    private Integer index;
}
