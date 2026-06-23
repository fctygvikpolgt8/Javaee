package com.competition.module.notification.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {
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
     * 目标角色(为空表示全员)
     */
    private String targetRole;

    /**
     * 指定用户ID(为空表示群发)
     */
    private Long targetUserId;

    /**
     * 是否已读: 0未读 1已读
     */
    private Integer isRead;
}
