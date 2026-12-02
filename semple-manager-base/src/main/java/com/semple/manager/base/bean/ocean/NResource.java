package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.util.Map;

@Data
public class NResource {
    private String locale;
    private Boolean isDefault;
    private Map<String,String> texts;
}
