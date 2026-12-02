package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryAllPayAcctResp
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 11:21
 * @Version 1.0
 */
@Data
public class QueryAllPayAcctRespVo implements Serializable {


    private String id;

    private String name;

    private String businessType;

    private String bankNo;

    private String bankName;

    private String bankCode;

    private List<Long> agents;

    private String reserveName;
}
