package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AddLittleRedBookAcctApplyReqVo
 * @Description 小红书开户申请请求vo
 * @Author aofaming
 * @Date 2024/6/28 18:03
 * @Version 1.0
 */
@Data
public class AddLittleRedBookAcctApplyReqVo implements Serializable {



    //所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;


    //开户媒介id
    @NotBlank(message = "开户媒介不能为空")
    private String mediumId;

    //代理商
    @NotBlank(message = "代理商不能为空")
    private String agentCode;

    //开户主体
    private String acctSubject;

    //账户名称
    private String acctName;

    //开户邮件
    private String email;

    //子账号名称
    private String sonAcctName;

    //截图
    private String screenshot;
}
