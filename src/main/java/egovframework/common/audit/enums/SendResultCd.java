package egovframework.common.audit.enums;

import lombok.Getter;

@Getter
public enum SendResultCd {
    SUCCESS("SUCCESS"),
    FAIL("FAIL");

    private final String value;

    SendResultCd(String value) {
        this.value = value;
    }
}