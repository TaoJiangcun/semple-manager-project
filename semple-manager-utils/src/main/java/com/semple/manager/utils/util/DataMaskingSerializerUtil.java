package com.semple.manager.utils.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.semple.manager.utils.annotation.DataMasking;
import com.semple.manager.utils.enums.DataMaskingType;

import java.io.IOException;
import java.util.Objects;

/**
 * packageName com.semple.manager.base.utils
 *
 * @author feilong
 * @version JDK 8
 * @className DataMaskingSerializerUtil
 * @date 2024/8/31
 * @description 响应值返回脱敏
 */

public class DataMaskingSerializerUtil extends JsonSerializer<String> implements ContextualSerializer {
    private DataMaskingType type;

    @Override
    public void serialize(String value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        switch (this.type) {
            case PHONE:
                jsonGenerator.writeString(DataMaskingUtil.hidePhoneNumber(value));
                break;
            case EMAIL:
                jsonGenerator.writeString(DataMaskingUtil.hideEmail(value));
                break;
            case BANK_CARD:
                jsonGenerator.writeString(DataMaskingUtil.hideBankCard(value));
                break;
            case ID_CARD:
                jsonGenerator.writeString(DataMaskingUtil.hideIdCard(value));
                break;
            case NAME:
                jsonGenerator.writeString(DataMaskingUtil.hideName(value));
                break;
            case PASSWORD:
                jsonGenerator.writeString(DataMaskingUtil.hidePassword(value));
                break;
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider serializerProvider, BeanProperty beanProperty) throws
            JsonMappingException {
        if (beanProperty != null) {
            if (Objects.equals(beanProperty.getType().getRawClass(), String.class)) {
                DataMasking dataMasking = beanProperty.getAnnotation(DataMasking.class);
                if (dataMasking == null) {
                    dataMasking = beanProperty.getContextAnnotation(DataMasking.class);
                } else {
                    return new DataMaskingSerializerUtil(dataMasking.value());
                }
            }
            return serializerProvider.findValueSerializer(beanProperty.getType(), beanProperty);
        }
        return serializerProvider.findNullValueSerializer(null);
    }

    public DataMaskingSerializerUtil() {

    }

    public DataMaskingSerializerUtil(DataMaskingType type) {
        this.type = type;
    }
}

