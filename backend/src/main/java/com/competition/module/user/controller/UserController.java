package com.competition.module.user.controller;

import com.competition.common.annotation.RequireLogin;
import com.competition.common.result.R;
import com.competition.module.user.dto.LoginReq;
import com.competition.module.user.dto.LoginVO;
import com.competition.module.user.dto.RegisterReq;
import com.competition.module.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 登录
     */
    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody @Valid LoginReq req) {
        return R.ok(userService.login(req));
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public R<Void> register(@RequestBody @Valid RegisterReq req) {
        userService.register(req);
        return R.ok();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @RequireLogin
    public R<LoginVO> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(userService.getUserInfo(userId));
    }
}
