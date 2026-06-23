package com.competition.module.registration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.registration.entity.Registration;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报名 Mapper
 */
@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
}
