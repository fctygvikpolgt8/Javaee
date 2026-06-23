package com.competition.module.notification.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.entity.Notification;

/**
 * 通知公告 Service 接口
 */
public interface NotificationService extends IService<Notification> {

    /**
     * 创建公告
     * @param req 创建请求
     * @return 公告ID
     */
    Long create(NotificationCreateReq req);

    /**
     * 更新公告
     */
    void update(Long id, NotificationUpdateReq req);

    /**
     * 删除公告(逻辑删除)
     */
    void delete(Long id);

    /**
     * 查看公告详情
     */
    NotificationVO getVOById(Long id);

    /**
     * 分页查询公告列表
     */
    IPage<NotificationVO> page(NotificationQueryReq req);
}
