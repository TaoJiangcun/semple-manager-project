package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName AddOceanAcctApplyReqVo
 * @Description 添加开户申请请求vo
 * @Author aofaming
 * @Date 2024/6/28 15:33
 * @Version 1.0
 */
@Data
public class AddOceanAcctApplyReqVo implements Serializable {

    //所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    //开户媒介id
    @NotBlank(message = "开户媒介不能为空")
    private String mediumId;

    //代理商
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    //账户分类
    @NotNull(message = "账户类型不能为空")
    private Long acctTypeId;

    //系统标签
    @NotNull(message = "系统标签不能为空")
    private Long systemTagId;

    //店铺id
    private String shopId;

    //店铺名称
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

    //开户信息
    private List<String> acctInfo;

    //行业资质
    private List<String> industryQualification;

    //备注
    private String remark;
}


