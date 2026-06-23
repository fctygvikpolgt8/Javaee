package com.competition.module.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新公告请求
 */
@Data
public class NotificationUpdateReq {
    /**
     * 通知标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "公告标题不能超过200个字符")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "公告内容不能为空")
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    @NotBlank(message = "公告类型不能为空")
    private String type;

    /**
     * 目标角色: STUDENT/TEACHER/ALL
     */
    private String targetRole;
}
