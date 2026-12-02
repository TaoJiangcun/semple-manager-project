package com.semple.manager.utils.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @filename DateUtils
 * @description 日期工具类
 * @autor aofaming
 * @date 2023/5/30 9:01
 */
@Slf4j
public class DateUtils {

    private static final ZoneId ZONE = ZoneId.systemDefault();

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String DATETIME_FORMAT_SSS = "yyyy-MM-dd HH:mm:ss:SSS";

    public static final String DATETIME_FORMAT_SHORT = "yyyyMMddHHmmss";

    public static final String DATE_DEFAULT_LONG_FORMAT = "yyyyMMddHHmmssSSS";

    public static final String DATE_DEFAULT_SHORT_FORMAT = "yyyyMMdd";

    public static final String DATE_FORMAT_YM = "yyyyMM";


    public static final String DATETIME_FORMAT_CHINESE = "yyyy年MM月dd日HH时mm分";


    public static final String DATETIME_FORMAT_YANDT = "yyyyMMdd-HHmmss";


    public static final String DATETIME_FORMAT_ZEROS = "yyyy-MM-dd HH:mm:00";

    public static final String DATETIME_FORMAT_NOTSECONDS = "yyyy-MM-dd HH:mm";

    public static final String DATETIME_FORMAT_NOBLANK = "yyyy-MM-ddHH:mm:ss";

    public static final String DATETIME_FORMAT_CHINESE_SEMPLE = "yyyy年MM月dd日";


    public static final String DATETIME_FORMAT_CHINESE_BLANK = "yyyy-MM-ddHH: mm: ss";


    public static final String DATETIME_SHORT_FORMAT = "yyyy-MM-dd HH:mm";

    public static final String DATETIME_FORMAT_SLASH = "yyyy/MM/dd HH:mm:ss";

    /**
     * 获取当前日期
     *
     * @return java.time.LocalDate
     * @author aofaming
     * @date 2023/5/30 9:32
     */
    public static LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    /**
     * 获取当前日期时间
     *
     * @return java.time.LocalDateTime
     * @author aofaming
     * @date 2023/5/30 9:36
     */
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    /**
     * 日期字符串转化为日期类型
     *
     * @param dateStr
     * @return java.time.LocalDate
     * @author aofaming
     * @date 2023/5/30 9:13
     */
    public static LocalDate strToLocalDate(String dateStr) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDate date = LocalDate.parse(dateStr);
        return date;
    }

    /**
     * 将style格式的日期字符串转化为日期类型
     *
     * @param dateStr
     * @param style
     * @return java.time.LocalDate
     * @author aofaming
     * @date 2023/5/30 9:15
     */
    public static LocalDate strToLocalDate(String dateStr, String style) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(style));
        return date;
    }

    /**
     * 日期字符串转化为日期时间类型
     *
     * @param dateStr
     * @return java.time.LocalDateTime
     * @author aofaming
     * @date 2023/5/30 9:13
     */
    public static LocalDateTime strToLocalDateTime(String dateStr) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDateTime date = LocalDateTime.parse(dateStr);
        return date;
    }

    /**
     * 将style格式的日期字符串转化为日期类型
     *
     * @param dateStr
     * @param style
     * @return java.time.LocalDateTime
     * @author aofaming
     * @date 2023/5/30 9:15
     */
    public static LocalDateTime strToLocalDateTime(String dateStr, String style) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDateTime date = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(style));
        return date;
    }

    /**
     * 将localDate转化为yyyy-MM-dd格式日期字符串
     *
     * @param date
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String localDateToStr(LocalDate date) {
        if (null == date) {
            return null;
        }
        String strDate = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        return strDate;
    }

    /**
     * 将localDate转化为style格式的日期字符串
     *
     * @param date
     * @param style
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String localDateToStr(LocalDate date, String style) {
        if (null == date) {
            return null;
        }
        String strDate = date.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }

    /**
     * 将localDateTime转化为yyyy-MM-dd HH:mm:ss格式日期字符串
     *
     * @param dateTime
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String localDateTimeToStr(LocalDateTime dateTime) {
        if (null == dateTime) {
            return null;
        }
        String strDate = dateTime.format(DateTimeFormatter.ofPattern(DATETIME_FORMAT));
        return strDate;
    }

    /**
     * 将localDateTime转化为style格式的日期字符串
     *
     * @param dateTime
     * @param style
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String localDateTimeToStr(LocalDateTime dateTime, String style) {
        if (null == dateTime) {
            return null;
        }
        String strDate = dateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }

    /**
     * 日期字符串转化为日期类型
     *
     * @param dateStr
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:13
     */
    public static Date strToDate(String dateStr) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDate date = LocalDate.parse(dateStr);
        return localDateToDate(date);
    }

    /**
     * 将style格式的日期字符串转化为日期类型
     *
     * @param dateStr
     * @param style
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:15
     */
    public static Date strToDate(String dateStr, String style) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(style));
        return localDateToDate(date);
    }

    /**
     * 日期字符串转化为日期时间类型
     *
     * @param dateStr
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:13
     */
    public static Date strToDateTime(String dateStr) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDateTime date = LocalDateTime.parse(dateStr);
        return localDateTimeToDate(date);
    }

    /**
     * 将style格式的日期字符串转化为日期类型
     *
     * @param dateStr
     * @param style
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:15
     */
    public static Date strToDateTime(String dateStr, String style) {
        if (null == dateStr || dateStr.length() == 0) {
            return null;
        }
        LocalDateTime date = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(style));
        return localDateTimeToDate(date);
    }

    /**
     * 将localDate转化为yyyy-MM-dd格式日期字符串
     *
     * @param date
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String dateToStr(Date date) {
        if (null == date) {
            return null;
        }
        LocalDate localDate = dateToLocalDate(date);
        String strDate = localDate.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        return strDate;
    }


    public static String transForDate5(Integer ms){
        String str = "";
        if(ms!=null){
            long msl=(long)ms*1000;
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            if(ms!=null){
                try {
                    str=sdf.format(msl);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return str;
    }



    /**
     * 将Date转化为style格式的日期字符串
     *
     * @param date
     * @param style
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String dateToStr(Date date, String style) {
        if (null == date) {
            return null;
        }
        LocalDate localDate = dateToLocalDate(date);
        String strDate = localDate.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }


    public static void main(String[] args) {
//		System.out.printf(DateUtils.dateTimeToStr(new Date()));

        try {



            System.out.println(              timestampToDateString(1769759346,"yyyy-MM-dd HH:mm:ss"));
//			test.setStartTime(date);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    /**
     * 将时间戳（单位为秒）转换为字符串时间
     *
     * @param timestampInSeconds 时间戳（单位为秒）
     * @param style 日期时间格式
     * @return 字符串时间
     */
    public static String timestampToDateString(long timestampInSeconds, String style) {
        // 将秒转换为毫秒
        long timestampInMillis = timestampInSeconds * 1000L;
        // 创建日期对象
        Date date = new Date(timestampInMillis);
        // 转换为字符串时间
        return dateTimeToStr(date, style);
    }

    /**
     * 将dateTime转化为日期时间yyyy-MM-dd HH:mm:ss字符串
     *
     * @param dateTime
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String dateTimeToStr(Date dateTime) {
        if (null == dateTime) {
            return null;
        }
        LocalDateTime localDateTime = dateToLocalDateTime(dateTime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(DATETIME_FORMAT));
        return strDate;
    }

    /**
     * 将dateTime转化为 style格式的 字符串
     *
     * @param dateTime
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String dateTimeToStr(Date dateTime,String style) {
        if (null == dateTime) {
            return null;
        }
        LocalDateTime localDateTime = dateToLocalDateTime(dateTime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }


    /***
     * 获取上个月的第一天的时间
     * @param date
     * @return
     */
    public static Date getFirstDayOfLastMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, -1);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTime();
    }

    /***
     * 获取上个月的最后一天的时间
     * @param date
     * @return
     */
    public static Date getLastDayOfLastMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, -1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }


    /***
     * 获取上三个月的第一天的时间
     * @param date
     * @return
     */
    public static Date getFirstDayOfThreeMonthsAgo(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, -3);
        return calendar.getTime();
    }

    public static Date getLastDayOfThreeMonthsAgo(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, -1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

    /**
     * 将dateTime转化为style格式的日期字符串
     *
     * @param dateTime
     * @param style
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/30 9:14
     */
    public static String localDateTimeToStr(Date dateTime, String style) {
        if (null == dateTime) {
            return null;
        }
        LocalDateTime localDateTime = dateToLocalDateTime(dateTime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }


    /***
     * 获取30分钟之前的时间
     * @author aofaming
     * @date 2024/2/26 16:37
       * @param style 
       * @return String 
     */
    public static String currentbeforeThirtyMin(String style){
        Calendar calendar = Calendar.getInstance();
        Date currentTime =calendar.getTime();
        calendar.setTime(currentTime);
        calendar.add(Calendar.MINUTE,-30);
        Date newtime =calendar.getTime();
        LocalDateTime localDateTime = dateToLocalDateTime(newtime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }


    /***
     * 获取3个月之前的日期
     * @author aofaming
     * @date 2024/2/26 16:39
       * @param style 
       * @return String 
     */
    public static String currentbeforeThreeMoth(String style){
        Calendar calendar = Calendar.getInstance();
        Date currentTime =calendar.getTime();
        calendar.setTime(currentTime);
        calendar.add(Calendar.MONTH,-3);
        Date newtime =calendar.getTime();
        LocalDateTime localDateTime = dateToLocalDateTime(newtime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }




    /***
     * 获取昨天的日期
     * @author aofaming
     * @date 2024/3/14 10:32
       * @param style
       * @return String
     */
    public static String getYesterDay(String style){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY,-1);
        Date newtime =calendar.getTime();
        LocalDateTime localDateTime = dateToLocalDateTime(newtime);
        String strDate = localDateTime.format(DateTimeFormatter.ofPattern(style));
        return strDate;
    }

    public static Date getYesterDay(){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY,-1);
        Date newtime =calendar.getTime();
        return newtime;
    }






    /**
     * 将Date转换成LocalDate
     *
     * @param date
     * @return java.time.LocalDate
     * @author aofaming
     * @date 2023/5/30 9:20
     */
    public static LocalDate dateToLocalDate(Date date) {
        return date.toInstant().atZone(ZONE).toLocalDate();
    }

    /**
     * 将Date转换成LocalDateTime
     *
     * @param date
     * @return java.time.LocalDate
     * @author aofaming
     * @date 2023/5/30 9:20
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZONE).toLocalDateTime();
    }

    /**
     * 将LocalDate转换成Date
     *
     * @param localDate
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:28
     */
    public static Date localDateToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 将LocalDateTime转换成Date
     *
     * @param localDateTime
     * @return java.util.Date
     * @author aofaming
     * @date 2023/5/30 9:28
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZONE).toInstant());
    }

    /**
     * 获取两个日期相差的天数
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return int
     * @author justin
     * @date 2023/8/1 15:49
     */
    public static int daysBetween(Date startDate, Date endDate) {
        Calendar calst = Calendar.getInstance();
        Calendar caled = Calendar.getInstance();
        calst.setTime(startDate);
        caled.setTime(endDate);
        calst.set(11, 0);
        calst.set(12, 0);
        calst.set(13, 0);
        caled.set(11, 0);
        caled.set(12, 0);
        caled.set(13, 0);
        long days = (caled.getTime().getTime() / 1000L - calst.getTime().getTime() / 1000L) / 3600L / 24L;
        return (int) days;
    }

    public static String strDateFormat(String dateStr, String oldPattern, String newPattern) {
        SimpleDateFormat df = new SimpleDateFormat(oldPattern);

        try {
            Date date = df.parse(dateStr);
            df = new SimpleDateFormat(newPattern);
            String str = df.format(date);
            return str;
        } catch (ParseException var6) {
            var6.printStackTrace();
            return null;
        }
    }

    /**
     * 将时间戳转换为日期
     *
     * @param timestamp
     * @return java.util.Date
     * @author aofaming
     * @date 2023/7/26 13:43
     */
    public static Date timestampToDate(Timestamp timestamp) {
        LocalDateTime localDateTime = timestamp.toLocalDateTime();
        return localDateTimeToDate(localDateTime);
    }

    public static boolean isToday(Date date) {
        Calendar today = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTime(date);

        return today.get(Calendar.YEAR) == target.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR);
    }


    /****
     * 获取时间段 周一至周日
     * @author aofaming
     * @date 2023/12/22 9:40
     * @param startDate
     * @param endDate
     * @return List<StringBuilder>
     */
    public static List<String> dateSplit(String startDate, String endDate){

        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            List<Date> dateList = new ArrayList();
//        开始日期
            Date start = simpleDateFormat.parse(startDate);
//        结束日期
            Date end = simpleDateFormat.parse(endDate);

            Calendar c = Calendar.getInstance();
            c.setTime(start);
            if (c.get(Calendar.DAY_OF_WEEK) == 1) {
                c.add(Calendar.DAY_OF_MONTH, -1);
            }
            c.add(Calendar.DATE, c.getFirstDayOfWeek() - c.get(Calendar.DAY_OF_WEEK) + 1);
            Date time = c.getTime();
            Long spi = end.getTime() - start.getTime();
            Long step = spi / (24 * 60 * 60 * 1000);// 相隔天数

            dateList.add(start);
            for (int i = 1; i <= step; i++) {
                // 比上一天加1
                dateList.add(new Date(dateList.get(i - 1).getTime() + (24 * 60 * 60 * 1000)));
            }

            ArrayList<String> dateLists = new ArrayList();
            String startFormat = simpleDateFormat.format(start);
            StringBuilder stringBuilder = null;
            if (!LocalDate.parse(startFormat).getDayOfWeek().toString().equals("MONDAY")) {
                stringBuilder = new StringBuilder();
                stringBuilder.append(startFormat).append("~");
            }
            for (Date date : dateList) {
                String day = simpleDateFormat.format(date);
                String s = LocalDate.parse(day).getDayOfWeek().toString();

                if ("MONDAY".equals(s)) {
                    stringBuilder = new StringBuilder();
                    stringBuilder.append(day).append("~");
                }

                if ("SUNDAY".equals(s)) {
                    stringBuilder.append(day);
                    dateLists.add(stringBuilder.toString());
                }
            }

            String endFormat = simpleDateFormat.format(end);
            if (!LocalDate.parse(endFormat).getDayOfWeek().toString().equals("SUNDAY")) {
                stringBuilder.append(endFormat);
                dateLists.add(stringBuilder.toString());
            }
            return dateLists;
        }catch (Exception e){
            log.error("时间转换异常,异常信息：{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }


    /***
     * 获取所在月第一天的日期
     * @author aofaming
     * @date 2024/3/15 16:19
       * @param date
 * @param style
       * @return String
     */
    public static String getFirstDayDateOfMonth(final Date date,String style) {
        final Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        final int last = cal.getActualMinimum(Calendar.DAY_OF_MONTH);
        cal.set(Calendar.DAY_OF_MONTH, last);
        Date time = cal.getTime();
        LocalDateTime localDateTime = dateToLocalDateTime(time);
        return localDateTime.format(DateTimeFormatter.ofPattern(style));
    }


    /***
     *
     * @author aofaming
     * @date 2024/3/15 16:19
       * @param dateStr
       * @return String
     */
    public static String getFirstDayOfWeek(String dateStr) {
        LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(DATE_FORMAT));
        Date time = localDateToDate(date);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_DEFAULT_SHORT_FORMAT); // 设置时间格式
        Calendar cal = Calendar.getInstance();
        cal.setTime(time);
        // 判断要计算的日期是否是周日，如果是则减一天计算周六的，否则会出问题，计算到下一周去了
        int dayWeek = cal.get(Calendar.DAY_OF_WEEK);// 获得当前日期是一个星期的第几天
        if (1 == dayWeek) {
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }
        cal.setFirstDayOfWeek(Calendar.MONDAY);// 设置一个星期的第一天，按中国的习惯一个星期的第一天是星期一
        int day = cal.get(Calendar.DAY_OF_WEEK);// 获得当前日期是一个星期的第几天
        cal.add(Calendar.DATE, cal.getFirstDayOfWeek() - day);// 根据日历的规则，给当前日期减去星期几与一个星期第一天的差值

        return sdf.format(cal.getTime());
    }


    public static String getFirstDayOfWeek(Date time,String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format); // 设置时间格式
        Calendar cal = Calendar.getInstance();
        cal.setTime(time);
        // 判断要计算的日期是否是周日，如果是则减一天计算周六的，否则会出问题，计算到下一周去了
        int dayWeek = cal.get(Calendar.DAY_OF_WEEK);// 获得当前日期是一个星期的第几天
        if (1 == dayWeek) {
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }
        cal.setFirstDayOfWeek(Calendar.MONDAY);// 设置一个星期的第一天，按中国的习惯一个星期的第一天是星期一
        int day = cal.get(Calendar.DAY_OF_WEEK);// 获得当前日期是一个星期的第几天
        cal.add(Calendar.DATE, cal.getFirstDayOfWeek() - day);// 根据日历的规则，给当前日期减去星期几与一个星期第一天的差值

        return sdf.format(cal.getTime());
    }

     /**
       * @author feilong
       * @date 2025/3/19 17:54
      * @param timeString 字符串时间
      * @param format 要转换的格式
      * @return boolean
       * @description 判断字符串时间格式是否正确
       */
    public static boolean isValidTimeFormat(String timeString, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        sdf.setLenient(false); // 设置为严格解析，不允许日期/时间不匹配

        try {
            sdf.parse(timeString);
            return true; // 解析成功，时间格式正确
        } catch (ParseException e) {
            return false; // 解析失败，时间格式不正确
        }
    }


    /***
     * 获取30天前的日期
     * @param dateFormat
     * @return
     */
    public static String getThirftyDay(String dateFormat) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1); // 往前推一天，获取昨天的日期
        Date yesterday = calendar.getTime();

        // 从昨天起往前推30天
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        Date date = calendar.getTime();

        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        String result = sdf.format(date);
        return result;
    }

    /**
     * 获取本周的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getThisWeekRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);

        range.put("startTime", monday.atStartOfDay());
        range.put("endTime", sunday.atTime(LocalTime.MAX));
        return range;
    }


    /**
     * 获取去年本周的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearThisWeekRange() {
        Map<String, LocalDateTime> range = new HashMap<>();

        // 获取当前日期
        LocalDate today = LocalDate.now();
        // 计算去年同周的周一（开始）
        LocalDate lastYearThisWeekMonday = today.minusYears(1)
                .with(DayOfWeek.MONDAY);
        // 计算去年同周的周日（结束）
        LocalDate lastYearThisWeekSunday = lastYearThisWeekMonday.plusDays(6);
        // 开始时间（周一的00:00:00）
        LocalDateTime startTime = lastYearThisWeekMonday.atStartOfDay();
        // 结束时间（周日的23:59:59.999999999）
        LocalDateTime endTime = lastYearThisWeekSunday.atTime(LocalTime.MAX);
        range.put("startTime", startTime);
        range.put("endTime", endTime);
        return range;
    }
    /**
     * 获取上周的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastWeekRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate lastMonday = today.minusWeeks(1).with(DayOfWeek.MONDAY);
        LocalDate lastSunday = today.minusWeeks(1).with(DayOfWeek.SUNDAY);

        range.put("startTime", lastMonday.atStartOfDay());
        range.put("endTime", lastSunday.atTime(LocalTime.MAX));
        return range;
    }


    /**
     * 获取去年上周的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearLastWeekRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        // 获取去年同日
        LocalDate lastYearToday = LocalDate.now().minusYears(1);
        // 获取去年上周的周一
        LocalDate lastYearLastWeekStart = lastYearToday
                .minusWeeks(1)  // 回到上周
                .with(DayOfWeek.MONDAY);  // 调整到周一
        // 获取去年上周的周日
        LocalDate lastYearLastWeekEnd = lastYearLastWeekStart.plusDays(6);
        // 开始时间和结束时间
        LocalDateTime startTime = lastYearLastWeekStart.atStartOfDay();
        LocalDateTime endTime = lastYearLastWeekEnd.atTime(LocalTime.MAX);
        range.put("startTime", startTime);
        range.put("endTime", endTime);
        return range;
    }


    /**
     * 获取本月的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getThisMonthRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        range.put("startTime", firstDay.atStartOfDay());
        range.put("endTime", lastDay.atTime(LocalTime.MAX));
        return range;
    }



    /**
     * 获取去年本月的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearThisMonthRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now().minusYears(1);
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        range.put("startTime", firstDay.atStartOfDay());
        range.put("endTime", lastDay.atTime(LocalTime.MAX));
        return range;
    }


    /**
     * 获取上月的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastMonthRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfLastMonth = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = today.minusMonths(1).withDayOfMonth(
                today.minusMonths(1).lengthOfMonth()
        );

        range.put("startTime", firstDayOfLastMonth.atStartOfDay());
        range.put("endTime", lastDayOfLastMonth.atTime(LocalTime.MAX));
        return range;
    }


    /**
     * 获取上上月的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getBeforeLastMonthRange() {
        Map<String, LocalDateTime> range = new HashMap<>();

        LocalDate today = LocalDate.now();
        LocalDate firstDayOfBeforeLastMonth = today.minusMonths(2).withDayOfMonth(1);
        LocalDate lastDayOfBeforeLastMonth = today.minusMonths(2).withDayOfMonth(
                today.minusMonths(2).lengthOfMonth()
                 );
        range.put("startTime", firstDayOfBeforeLastMonth.atStartOfDay());
        range.put("endTime", lastDayOfBeforeLastMonth.atTime(LocalTime.MAX));
        return range;
    }

    /**
     * 获取上月的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearLastMonthRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now().minusYears(1);
        LocalDate firstDayOfLastMonth = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = today.minusMonths(1).withDayOfMonth(
                today.minusMonths(1).lengthOfMonth()
        );

        range.put("startTime", firstDayOfLastMonth.atStartOfDay());
        range.put("endTime", lastDayOfLastMonth.atTime(LocalTime.MAX));
        return range;
    }

    /**
     * 获取昨天的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getYesterdayRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate yesterday = LocalDate.now().minusDays(1);

        range.put("startTime", yesterday.atStartOfDay());
        range.put("endTime", yesterday.atTime(LocalTime.MAX));
        return range;
    }



    /**
     * 获取昨天的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getTodayRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        range.put("startTime", today.atStartOfDay());
        range.put("endTime", today.atTime(LocalTime.MAX));
        return range;
    }

    /**
     * 获取去年金天的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearTodayRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now().minusYears(1);
        range.put("startTime", today.atStartOfDay());
        range.put("endTime", today.atTime(LocalTime.MAX));
        return range;
    }
    /**
     * 获取前天的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getDayBeforeYesterdayRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate dayBeforeYesterday = LocalDate.now().minusDays(2);

        range.put("startTime", dayBeforeYesterday.atStartOfDay());
        range.put("endTime", dayBeforeYesterday.atTime(LocalTime.MAX));
        return range;
    }



    /**
     * 获取去年昨日的起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getLastYearYesterdayRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate dayBeforeYesterday = LocalDate.now().minusDays(1).minusYears(1);

        range.put("startTime", dayBeforeYesterday.atStartOfDay());
        range.put("endTime", dayBeforeYesterday.atTime(LocalTime.MAX));
        return range;
    }


    /**
     * 获取上上周起止时间
     * @return Map<String, LocalDateTime> 包含startTime和endTime
     */
    public static Map<String, LocalDateTime> getBeforeLastWeekRange() {
        Map<String, LocalDateTime> range = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusWeeks(2).with(DayOfWeek.MONDAY);
        LocalDate lastDay = today.minusWeeks(2).with(DayOfWeek.SUNDAY);
        range.put("startTime", firstDay.atStartOfDay());
        range.put("endTime", lastDay.atTime(LocalTime.MAX));
        return range;
    }

    // 获取当前业务日期（系统当前日期）
    private static LocalDate now() {
        return LocalDate.now(); // 如 2026-01-06
    }

    // 构建返回 Map
    private static Map<String, LocalDateTime> buildRange(LocalDate businessStart, LocalDate businessEndExclusive) {
        LocalDateTime dbStart = businessStart.plusDays(1).atStartOfDay();
        LocalDateTime dbEnd = businessEndExclusive.plusDays(1).atStartOfDay();

        Map<String, LocalDateTime> result = new HashMap<>();
        result.put("startTime", dbStart);
        result.put("endTime", dbEnd);
        return result;
    }

    // 1. 昨日
    public static Map<String, LocalDateTime> yesterday() {
        return buildRange(now().minusDays(1), now());
    }

    // 2. 前天
    public static Map<String, LocalDateTime> dayBeforeYesterday() {
        return buildRange(now().minusDays(2), now().minusDays(1));
    }

    // 3. 本周（周一到周日）
    public static Map<String, LocalDateTime> thisWeek() {
        LocalDate monday = now().with(DayOfWeek.MONDAY);
        return buildRange(monday, monday.plusWeeks(1));
    }

    // 4. 上周
    public static Map<String, LocalDateTime> lastWeek() {
        LocalDate monday = now().with(DayOfWeek.MONDAY).minusWeeks(1);
        return buildRange(monday, monday.plusWeeks(1));
    }

    // 5. 上上周
    public static Map<String, LocalDateTime> twoWeeksAgo() {
        LocalDate monday = now().with(DayOfWeek.MONDAY).minusWeeks(2);
        return buildRange(monday, monday.plusWeeks(1));
    }

    // 6. 本月
    public static Map<String, LocalDateTime> thisMonth() {
        LocalDate first = now().withDayOfMonth(1);
        return buildRange(first, first.plusMonths(1));
    }

    // 7. 上月
    public static Map<String, LocalDateTime> lastMonth() {
        LocalDate first = now().withDayOfMonth(1).minusMonths(1);
        return buildRange(first, first.plusMonths(1));
    }

    // 8. 上上月
    public static Map<String, LocalDateTime> twoMonthsAgo() {
        LocalDate first = now().withDayOfMonth(1).minusMonths(2);
        return buildRange(first, first.plusMonths(1));
    }

    // 9. 去年本周
    public static Map<String, LocalDateTime> lastYearThisWeek() {
        LocalDate monday = now().with(DayOfWeek.MONDAY).minusYears(1);
        return buildRange(monday, monday.plusWeeks(1));
    }

    // 10. 去年上周
    public static Map<String, LocalDateTime> lastYearLastWeek() {
        LocalDate monday = now().with(DayOfWeek.MONDAY).minusWeeks(1).minusYears(1);
        return buildRange(monday, monday.plusWeeks(1));
    }

    // 11. 去年本月
    public static Map<String, LocalDateTime> lastYearThisMonth() {
        LocalDate first = now().withDayOfMonth(1).minusYears(1);
        return buildRange(first, first.plusMonths(1));
    }

    // 12. 去年上月
    public static Map<String, LocalDateTime> lastYearLastMonth() {
        LocalDate first = now().withDayOfMonth(1).minusMonths(1).minusYears(1);
        return buildRange(first, first.plusMonths(1));
    }

    // 13. 去年昨天
    public static Map<String, LocalDateTime> lastYearYesterday() {
        return buildRange(
                now().minusDays(1).minusYears(1),
                now().minusYears(1)
        );
    }

    // 14. 最近 N 天（业务逻辑上的最近 N 天）
    public static Map<String, LocalDateTime> lastNDays(int n) {
        return buildRange(now().minusDays(n), now());
    }



}
