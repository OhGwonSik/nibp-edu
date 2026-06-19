package egovframework.admin.admin400.domain;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin402EmailDTO {
    @Encrypted
    @Masked(type= MaskingType.EMAIL_LOCAL)
    private String email;
    private String userId;
}
