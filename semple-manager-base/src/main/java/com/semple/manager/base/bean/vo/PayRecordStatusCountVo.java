package com.semple.manager.base.bean.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName PayRecordStatusCountVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/31 13:48
 * @Version 1.0
 */
@Data
public class PayRecordStatusCountVo implements Serializable {


    private Long approvalPendingCount;

    private Long approvedCount;

    private Long totalCount;
}
