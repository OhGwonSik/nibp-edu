package egovframework.admin.admin100.domain;

import javax.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin101_1InitPwdDto {
    @NotBlank
    private String userOid;
}
