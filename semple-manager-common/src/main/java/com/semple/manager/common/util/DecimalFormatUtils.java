package com.semple.manager.common.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;

/**
 * @ClassName DecimalFormatUtils
 * @Description bigdecimal工具类
 * @Author aofaming
 * @Date 2023/12/12 15:51
 * @Version 1.0
 */
public class DecimalFormatUtils {



    /***
     * bigdecimal 格式化
     * @author aofaming
     * @date 2023/12/13 16:38
       * @param bigDecimal 
       * @return String 
     */
    public static String formatData(BigDecimal bigDecimal){
        DecimalFormat fmt= new DecimalFormat("##,###.##");
        return fmt.format(bigDecimal);
    }


    //将BigDecimal取为Double然后转为String方式
    public static String bigDecimalToString(BigDecimal bigDecimalValue) {
        NumberFormat cf = NumberFormat.getInstance();
        double taxD = bigDecimalValue.doubleValue();
        String strValue = cf.format(taxD).replace(",", "");
        return strValue;
    }
}
