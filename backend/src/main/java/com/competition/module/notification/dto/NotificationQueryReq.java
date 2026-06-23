package com.competition.module.notification.dto;

import lombok.Data;

/**
 * 公告查询请求
 */
@Data
public class NotificationQueryReq {
    /**
     * 通知标题（模糊查询）
     */
    private String title;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    private String type;

    /**
     * 目标角色
     */
    private String targetRole;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页条数
     */
    private Integer size = 10;
}
