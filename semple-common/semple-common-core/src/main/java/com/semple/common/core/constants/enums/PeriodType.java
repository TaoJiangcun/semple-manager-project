package com.semple.common.core.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PeriodType {

    TODAY("today", "今日"),
    YESTERDAY("yesterday", "昨日"),

    BEFORE_YESTERDAY("beforeYesterday", "前日"),
    THIS_WEEK("thisWeek", "本周"),
    LAST_WEEK("lastWeek", "上周"),
    THIS_MONTH("thisMonth", "本月"),
    LAST_MONTH("lastMonth", "上月"),


    BEFORE_LAST_WEEK("beforeLastWeek", "上上周"),

    BEFORE_LAST_MONTH("beforeLastMonth", "上上月"),

    LAST_YEAR_THIS_WEEK("lastYearThisWeek", "去年本周"),
    LAST_YEAR_LAST_WEEK("lastYearLastWeek", "去年上周"),
    LAST_YEAR_THIS_MONTH("lastYearThisMonth", "去年本月"),
    LAST_YEAR_LAST_MONTH("lastYearLastMonth", "去年上月"),
    LAST_YEAR_YESTERDAY("lastYearYesterday", "去年昨日"),
    LAST_YEAR_TODAY("lastYearToday", "去年今日");

    private String code;

    private String name;
}
