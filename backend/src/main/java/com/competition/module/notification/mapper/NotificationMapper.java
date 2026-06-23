package com.competition.module.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知公告 Mapper
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
