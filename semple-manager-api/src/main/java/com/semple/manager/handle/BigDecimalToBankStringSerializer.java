package com.semple.manager.handle;


import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * @author zengzhewen
 * @date 2025/3/13 10:34
 * @description: 金额格式化
 */
public class BigDecimalToBankStringSerializer extends JsonSerializer<BigDecimal> {
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");
    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeString("0.00");
        } else {
            gen.writeString(DECIMAL_FORMAT.format(value.setScale(2,RoundingMode.HALF_UP)));
        }
    }
}
