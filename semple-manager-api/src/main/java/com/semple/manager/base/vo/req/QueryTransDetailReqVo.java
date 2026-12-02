package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryTransDetailReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 14:48
 * @Version 1.0
 */
@Data
public class QueryTransDetailReqVo implements Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    private String tranType;

    private String custId;


    private List<String> tranTime;

    private String tranStartTime;

    private String tranEndTime;

    private Long agentId;

    private Long acctTypeId;

    private Long industryClassId;

    //系统标签Id
    private Long systemTagId;

    private String transNo;

    private String advAcct;

    private String advertiserName;

    private Long advertiserId;

    private List<Long> agents;

    private Long corporateId;
}
