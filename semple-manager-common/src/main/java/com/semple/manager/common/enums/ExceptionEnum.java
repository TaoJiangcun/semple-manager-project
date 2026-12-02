package com.semple.manager.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName ExceptionEnum
 * @Description 异常定义
 * @Author aofaming
 * @Date 2023/12/4 18:10
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum ExceptionEnum {



    SYSTEM_ERROR("111111","系统异常"),
    AD_TOKEN_EXPIRE("100001","用户ADtoken已失效，请重新授权！"),
    PARAM_ERROR("100002","参数有误！"),
    TRANPIC_ERROR("100003","转换成图片异常！"),
    BALANCE_ERROR("100004","代理商余额不足！"),
//    DEPT_TOKEN_EXPIRE("100005","部门负责人token已失效，请重新授权！"),
    QIANCHUAN_TOKEN_EXPIRE("100007","用户千川 token已失效，请重新授权！"),
    FEISHU_TENANT_ACCESS_TOKEN_ERROR("400016","获取租户access_token 失败！"),
    WORK_WECHAT_ERROR("400000","获取access_token 失败！"),
    VALIDATESIGNATURE_ERROR("400001","签名验证错误"),
    PARSEJSON_ERROR("400002","json解析失败"),
    COMPUTESIGNATURE_ERROR("400003","sha加密生成签名失败"),
    ILLEGALAESKEY("400004","SymmetricKey非法"),
    VALIDATECORPID_ERROR("400005","corpid校验失败"),
    ENCRYPTAES_ERROR("400006","aes加密失败"),
    DECRYPTAES_ERROR("400007","aes解密失败"),
    ILLEGALBUFFER("400008","解密后得到的buffer非法"),
    ENCODEBASE64_ERROR("400009","base64加密错误"),
    DECODEBASE64_ERROR("400010","base64解密错误"),
    GENRETURNJSON_ERROR("400011","json生成失败"),


    RECHARGE_EXPIRE_ERROR("400012","当前充值单您已点击链接确认充值，无需重复点击"),
    REFUND_EXPIRE_ERROR("400013","当前退款单您已点击链接确认退款，无需重复点击"),
    TRANSFER_EXPIRE_ERROR("400015","当前转账单您已点击链接确认转账，无需重复点击"),
    RECLICKS_ERROR("400014","请勿重复点击！");


    private final String code;
    private final String msg;
}
