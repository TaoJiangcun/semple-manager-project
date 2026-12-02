package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName kuaishouAcctApply
 * @Description 快手开户申请
 * @Author aofaming
 * @Date 2024/6/28 9:48
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KuaishouAcctApply {


    @TableId(type= IdType.AUTO)
    private Long id;

    //审批id
    private String approvalId;

    //审批状态
    private String approvalStatus;

    //所属客户id
    private String custId;

    //客户负责人
    private String responsId;

    //客户负责人部门
    private String responsDeptId;

    //媒介用户id
    private String mediumId;

    //代理商
    private String agentCode;

    //平台分类
    private String platformCode;

    //账户分类
    private String acctTypeCode;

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
