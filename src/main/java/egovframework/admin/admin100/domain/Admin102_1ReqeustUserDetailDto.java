package egovframework.admin.admin100.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@ToString
public class Admin102_1ReqeustUserDetailDto {
    @NotBlank
    private String userOid;
    @NotBlank
    private String userId;
}
