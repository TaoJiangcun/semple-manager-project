package com.semple.common.core.constants.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AgentType {

    FIRST_LEVEL_AGENT(1, "一级代理商"),
    SECONDARY_LEVEL_AGENT(2, "二级代理商");

    private Integer type;
    private String name;


    public static AgentType getName(Integer type) {
        for (AgentType value : AgentType.values()) {
            if (type == value.type) {
                return value;
            }
        }
        return null;
    }
}
