package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPayAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/12 14:22
 * @Version 1.0
 */
@Data
public class QueryPayAcctRespVo implements Serializable {

    private String id;

    private String name;

    private String bankNo;
}
