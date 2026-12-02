package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddKuaishouAcctApplyReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/28 18:30
 * @Version 1.0
 */
@Data
public class AddKuaishouAcctApplyReqVo implements Serializable {



    //所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;


    //开户媒介id
    @NotBlank(message = "开户媒介不能为空")
    private String mediumId;

    //代理商
    @NotBlank(message = "代理商不能为空")
    private String agentCode;

    //账户分类
    @NotBlank(message = "账户类型不能为空")
    private String acctTypeCode;

    //快手id
    private String ksId;

    //快手手机号
    private String ksPhone;

    //小店链接
    private String shopUrl;

    //营业执照
    private String businessLicense;

    //商标注册证
    private String trademarkRegister;

    //对公认证信息
    private String publicAuthInfo;
}
