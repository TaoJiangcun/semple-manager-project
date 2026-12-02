package com.semple.manager.base.vo.enums;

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

    PARAM_ERROR("100002","参数有误！"),
    TRANPIC_ERROR("100003","转换成图片异常！"),
    DELETE_ERROR("100004","删除失败，请稍后再试"),
    UPDATE_ERROR("100005","更新失败，请稍后再试"),
    INSERT_ERROR("100006","添加失败，请稍后再试"),
    FEISHU_TENANT_ACCESS_TOKEN_ERROR("100007","获取飞书租户tenantAccessToken异常"),
    FILE_SUFFIX_ERROR("100008","文件后缀不符合"),
    EXCEL_TITLE_ERROR("100009","EXCEL表头不符合"),
    FILE_EMPTY_ERROR("100010","文件为空"),
    FILE_UPLOAD_ERROR("100011","文件上传失败"),
    FILE_NOT_EXISTS("100012","文件不存在"),
    FILE_EXPORT_ERROR("100013","文件导出失败"),
    FILE_SIZE_LIMIT_ERROR("100014","文件上传失败，大小超过20M"),


    RECORD_NO_FOUNT("200001","记录不存在"),
    RECORD_FOUNT("200002","记录已存在"),
    AMOUNT_ERROR("200003","金额输入有误，不可为负数"),

    BALANCE_NOT_ENOUGH_ERROR("200004","资金账户余额不足"),

    LOGIN_ERROR("300001","登录失败，请联系技术人员"),
    NOT_LOGIN("300002","用户未登录, 请重新登录"),

    USER_NOT_EXISTS("400001","用户不存在" ),

    TOKEN_EXPIRE("500001","用户token已失效，请重新授权！"),
    REFRESH_TOKEN_ERROR("500002","refresh_token错误"),
    REFRESH_TOKEN_EXPIRE("500002","refresh_token已失效"),


    PLATFORM_USER_TOKEN_EXPIRE("600001","用户token已失效"),

    OCEAN_ACCESS_TOKEN_NOT_EXIST("700001","巨量accessToken不存在"),
    OCEAN_ACCESS_TOKEN_EXPIRE("700002","巨量accessToken已过期"),


    AUTH_FAIL("800001","无权限访问"),
    ADMIN_ROLE_UPDATE_ERROR("800002","超级管理员不允许更新操作"),
    USER_ROLE_UPDATE_ERROR("800003","用户已存在相同角色"),
    DEPT_ROLE_UPDATE_ERROR("800004","部门已存在相同角色"),
    ADMIN_ROLE_DELETE_ERROR("800002","超级管理员不允许删除操作"),
    ROLE_NOTEXISTIS_ERROR("800003","角色已删除"),

    ROLE_NAME_EXISTS_ERROR("800005","角色名已存在"),

    BANK_NO_EXIST("900001","银行卡账号存在"),
    PAYRECORD_CLAIMED_ERROR("900002","打款记录已经为认领状态"),
    PAYRECORD_CLAIMED_UPDATE_ERROR("900003","打款记录认领失败"),
    PAYRECORD_EXIST("900004","打款记录已存在"),

    PAYRECORD_NOT_EXIST("900005","打款记录不存在"),
    CUST_RESERVEACCT_NOT_EXIST("900006","当前客户无对私备款账户，请添加后再认领"),

    PAYRECORD_EXIST_CONFIRM("900007","打款记录已存在,请确认是否提交"),

    APPROVAL_CHECK_FAIL("1000001","审批校验失败" ),
    APPROVAL_CHECK_UNKNOWN_FAIL("1000002","校验审批发生未知异常，请联系技术人员" ),
    APPROVAL_SUBSCRIBE_FAIL("1000003","订阅审批失败"),
    APPROVAL_UNSUBSCRIBE_FAIL("1000004","取消订阅审批失败"),
    APPROVAL_INSTANCE_CREATE_FAIL("1000005","创建审批实例失败"),

    REBATE_EFFECTIVE_STATUS_NOT_DELETE("1100001","返点已失效，不可删除"),

    ADVANCES_APPROVAL_TASK_ERROR("1200001","垫款定时任务错误"),
    ADVANCES_APPROVAL_STATUS_ERROR("1200002","垫款审批状态错误"),

    XBOT_EXIST_ERROR("1200003","xbot配置 已存在");



    private final String code;
    private final String msg;
}
