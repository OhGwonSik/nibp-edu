package egovframework.common.auth.domain;

import javax.validation.constraints.NotBlank;

import org.springmodules.validation.bean.conf.loader.annotation.handler.RegExp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CheckUserEmailRequestDto {
    @NotBlank
    private String emlLcal;
    @NotBlank
    @RegExp(value = "/^([a-zA-Z0-9]([a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$/") // 도메인 정규식
    private String emlDmn;
    @NotBlank
    private String userId;
    @NotBlank
    private String userOid;
}
