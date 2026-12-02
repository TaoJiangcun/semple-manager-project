package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SettleListRespVo implements Serializable {


    private String id;


    private String approvalStatus;

    private String approvalStatusDes;

    private String calculateType;

    private String custId;


    private String custName;

    // 客户标签
    private String tagStr;

    private String responsName;

    private String responsId;

    private String deptName;

    private String settleTime;

    private Integer advCount;

    private String addAdvType;


    private BigDecimal totalAmount;


    private String reserveFundId;

    private String reserveFundName;

    List<SettleAdvInfoRespVo> advInfoList;

    private List<String> fileList;

    private String remark;

    private String submitPerson;

    private String submitPersonName;

    private String submitTime;

    private String createBy;

    private String createByName;

    private String createTime;
}
