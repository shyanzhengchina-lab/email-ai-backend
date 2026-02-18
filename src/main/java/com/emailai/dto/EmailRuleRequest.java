package com.emailai.dto;

import lombok.Data;

@Data
public class EmailRuleRequest {
    private String name;
    private String description;
    private Boolean enabled;
    private Integer priority;
    private String conditionType;
    private String conditionOperator;
    private String conditionValue;
    private String actionType;
    private String actionValue;
}
