package com.semple.manager.common.util;

import com.semple.manager.utils.util.DateUtils;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * @ClassName UUidUtil
 * @Description uuid帮助类
 * @Author aofaming
 * @Date 2024/3/25 9:48
 * @Version 1.0
 */
public class UUidUtil {


    /***
     * 获取uuid
     * @author aofaming
     * @date 2024/3/25 9:49

       * @return String
     */
    public static String getUUid(){
        return UUID.randomUUID().toString().replaceAll("-","");
    }


    public static void main(String[] args) {


        Calendar calendar = Calendar.getInstance();
        Date recieveDate = DateUtils.strToDate("2024-11-18 19:15:00",DateUtils.DATETIME_FORMAT);
        calendar.add(Calendar.DAY_OF_MONTH, -2);
        Date twoDateLater = new Date(calendar.getTimeInMillis());
        System.out.println(twoDateLater);
        System.out.println(recieveDate);
        if(recieveDate.after(twoDateLater) || recieveDate.equals(twoDateLater)){
            System.out.println("在时间范围内");
        }else{
            System.out.println("不在时间范围内");
        }
    }
}
