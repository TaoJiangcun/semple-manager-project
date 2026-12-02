package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import java.io.Serializable;

@Data
public class QueryXhsRebateInfoListReqVo implements Serializable {
    private String custId;

    private String subAdvertiserIds;
}
