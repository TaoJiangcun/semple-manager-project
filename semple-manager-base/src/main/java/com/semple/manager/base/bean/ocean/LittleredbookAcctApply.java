package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName littleRedbookAcctApply
 * @Description 小红书开户申请
 * @Author aofaming
 * @Date 2024/6/28 10:06
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LittleredbookAcctApply  implements Serializable {


    @TableId(type= IdType.AUTO)
    private Long id;

    //审批id
    private String approvalId;

    //审批状态
    private String approvalStatus;

    //所属客户
    private String custId;

    //客户负责人
    private String responsId;

    //客户负责人部门
    private String responsDeptId;

    //营销平台
    private String platformCode;

    //代理商
    private String agentCode;

    //开户媒介
    private String mediumId;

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
    @TableLogic
    private Integer deleted;

    //创建人
    private String createBy;

    //创建时间
    private Date createTime;

    //更新人
    private String updateBy;

    //更新时间
    private Date updateTime;
}
