package egovframework.common.enums;

public enum EmlInpTyp {
    DIRECT_INPUT("직접입력"),
    SELECT("선택");

    private final String value;

    EmlInpTyp(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
}
