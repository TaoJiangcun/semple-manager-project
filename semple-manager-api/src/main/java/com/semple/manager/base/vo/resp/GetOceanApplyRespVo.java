package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName GetOceanApplyRespVo
 * @Description 获取巨量开户申请详情返回vo
 * @Author aofaming
 * @Date 2024/7/5 16:11
 * @Version 1.0
 */
@Data
public class GetOceanApplyRespVo  implements Serializable {



    //营销平台
    private String platformName;

    //所属客户
    private String custName;

    //开户媒介
    private String mediumName;

    //开户代理商
    private String agentName;


    //账户分类
    private String acctTypeName;


    //系统标签
    private String systemTagName;


    //店铺id
    private String shopId;

    //店铺id
    private String shopName;

    //对公验证方式
    private String publicValidateMethod;


    //开户主体
    private String acctSubject;

    //开户行业
    private String acctIndustry;

    //投放内容
    private String putContent;

    //法人电话
    private String legalPersonPhone;

    //开户邮件
    private String acctEmail;

    //备注
    private String remark;

    //开户信息
    private List<String> acctInfo;

    //行业资质
    private List<String> industryQualification;
}
