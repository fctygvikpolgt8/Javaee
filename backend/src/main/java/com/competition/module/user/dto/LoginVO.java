package com.competition.module.user.dto;

import lombok.Data;

/**
 * 登录响应 / 用户信息
 */
@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
}
