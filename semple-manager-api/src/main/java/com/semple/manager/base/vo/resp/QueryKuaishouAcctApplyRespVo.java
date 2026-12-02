package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName QueryKuaishouAcctApplyVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/1 11:35
 * @Version 1.0
 */
@Data
public class QueryKuaishouAcctApplyRespVo implements Serializable {


    private Integer id;

    //审批状态
    private String approvalStatus;

    //所属客户id
    private String custName;

    //媒介用户id
    private String mediumName;

    //代理商
    private String agentName;

    //平台分类
    private String platformName;

    //账户分类
    private String acctTypeName;

    //快手id
    private String ksId;

    //快手手机号
    private String ksPhone;

    //小店链接
    private String shopUrl;

    //商品链接
    private String goodUrl;

    //营业执照
    private String businessLicense;

    //商标注册证
    private String trademarkRegister;

    //商标授权书
    private String trademarkAuthBook;

    //对公认证信息
    private String publicAuthInfo;

    //身份证号
    private String certNo;

    //省份证正面
    private String certPositive;

    //省份证反面
    private String certOpposite;

    //法人名称
    private String legalPersonName;

    //银行及支行信息
    private String bankInfo;

    //银行账号
    private String bankNo;

    //记录状态 0 不可用，1 可用
    private Integer deleted;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
