package com.competition.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.common.enums.ResultCode;
import com.competition.common.utils.JwtUtils;
import com.competition.module.user.dto.LoginReq;
import com.competition.module.user.dto.LoginVO;
import com.competition.module.user.dto.RegisterReq;
import com.competition.module.user.entity.User;
import com.competition.module.user.mapper.UserMapper;
import com.competition.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户 Service 实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginReq req) {
        User user = lambdaQuery()
                .eq(User::getUsername, req.getUsername())
                .one();

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // TODO: 实际项目中应使用 BCrypt 加密验证，此处简单比较
        if (!req.getPassword().equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public void register(RegisterReq req) {
        // 检查用户名是否已存在
        long count = lambdaQuery()
                .eq(User::getUsername, req.getUsername())
                .count();
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        // TODO: 实际项目中应使用 BCrypt 加密
        user.setPassword(req.getPassword());
        user.setRealName(req.getRealName());
        user.setRole(req.getRole());
        user.setPhone(req.getPhone());
        user.setEmail(req.getEmail());
        user.setStudentNo(req.getStudentNo());
        user.setDept(req.getDept());
        save(user);
    }

    @Override
    public LoginVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        return vo;
    }
}
