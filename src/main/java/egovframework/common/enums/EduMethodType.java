package egovframework.common.enums;

import lombok.Getter;

public enum EduMethodType {
    ONLINE("ONLINE", "대면"),
    OFFLINE("OFFLINE", "비대면"),
    ELN("ELN", "이러닝");

    @Getter
    private final String eduMethod;

    @Getter
    private final String eduMethodStr;

    EduMethodType(String eduMethod, String eduMethodStr) {
        this.eduMethod = eduMethod;
        this.eduMethodStr = eduMethodStr;
    }
}