package com.yancheng.buddyfinder.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

/**
 * 用户登录数据传输对象
 */
@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}

