package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName GetPayRecordStatusRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/31 13:35
 * @Version 1.0
 */
@Data
public class GetPayRecordStatusRespVo implements Serializable {

    private String approvalStatusName;

    private Long total;

    private String approvalStatus;
}
