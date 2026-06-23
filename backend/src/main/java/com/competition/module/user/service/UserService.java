package com.competition.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.user.dto.LoginReq;
import com.competition.module.user.dto.LoginVO;
import com.competition.module.user.dto.RegisterReq;
import com.competition.module.user.entity.User;

/**
 * 用户 Service
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     */
    LoginVO login(LoginReq req);

    /**
     * 用户注册
     */
    void register(RegisterReq req);

    /**
     * 根据ID获取用户信息
     */
    LoginVO getUserInfo(Long userId);
}
