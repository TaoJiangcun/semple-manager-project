package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryAllIndustryReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:52
 * @Version 1.0
 */
@Data
public class QueryAllIndustryReqVo implements Serializable {

    private Long platformId;


    private Long acctTypeId;


}
