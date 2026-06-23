package com.competition.module.notification.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告响应 VO
 */
@Data
public class NotificationVO {
    /**
     * 通知ID
     */
    private Long id;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    private String type;

    /**
     * 目标角色
     */
    private String targetRole;

    /**
     * 指定用户ID
     */
    private Long targetUserId;

    /**
     * 是否已读: 0未读 1已读
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
