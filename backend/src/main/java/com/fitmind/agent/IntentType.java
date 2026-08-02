package com.fitmind.agent;

/**
 * Chat intent categories used to shape the AI coach response.
 */
public enum IntentType {
    FOOD("food", "饮食问题"),
    TRAINING("training", "训练问题"),
    EMOTION("emotion", "动力与情绪"),
    DATA("data", "数据查询"),
    GENERAL("general", "普通聊天");

    private final String code;
    private final String label;

    IntentType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }
}
