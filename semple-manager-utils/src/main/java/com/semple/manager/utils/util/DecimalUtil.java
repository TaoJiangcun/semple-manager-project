package com.semple.manager.utils.util;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Locale;

@Slf4j
public class DecimalUtil {




    /**
     * 字符串千分位转bigdecamil 数据
     * @param str
     * @return
     */
    public static BigDecimal format(String str) {
        try {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance(Locale.US);
            Number number = decimalFormat.parse(str);
            BigDecimal bigDecimal = new BigDecimal(number.toString());
            return bigDecimal;
        }catch (Exception e){
            log.error("格式化数据异常,{}");
        }
        return null;
    }
}
