package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName QueryLittleRedBookAcctApplyReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/1 11:36
 * @Version 1.0
 */
@Data
public class QueryLittleRedBookAcctApplyRespVo implements Serializable {


    private Integer id;

    //审批状态
    private String approvalStatus;

    //所属客户
    private String custName;

    //营销平台
    private String platformName;

    //代理商
    private String agentName;

    //开户媒介
    private String mediumName;

    //开户信息
    private String acctInfo;

    //账户名称
    private String acctName;

    //开户主体
    private String acctSubject;

    //开户邮件
    private String email;

    //子账号名称
    private String sonAcctName;

    //截图
    private String screenshot;

    //记录状态 0 不可用，1 可用
    private Integer deleted;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
