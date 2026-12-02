package com.semple.manager.quartz.utils;

import com.semple.manager.utils.util.DateUtils;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

public class CronUtils {

    /**
     * @author feilong
     * @description //时间转换cron表达式
     * @date  2024/7/29 下午3:28
     * @param date
     * @return * @return {@link String }
     **/
    public static String convertToCron(Date date) {
        if(date == null) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return String.format("%d %d %d %d %d ? %d",
                calendar.get(Calendar.SECOND),
                calendar.get(Calendar.MINUTE),
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH)+1,
                calendar.get(Calendar.YEAR));
    }




}
