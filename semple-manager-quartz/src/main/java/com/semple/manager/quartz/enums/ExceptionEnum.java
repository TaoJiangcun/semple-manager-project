package com.semple.manager.quartz.enums;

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

    RECORD_NO_FOUNT("200001","记录不存在"),
    RECORD_FOUNT("200002","记录已存在"),

    INVALID_CRON_EXPRESSION("300001","cron表达式无效"),
    START_TIME_EXPRESSION("300002","开始时间必须晚于当前时间一分钟"),
    JOB_NOT_EXIST("400001","任务不存在"),
    DELETE_JOB_FAIL("400002","删除任务失败");






    private final String code;
    private final String msg;
}
