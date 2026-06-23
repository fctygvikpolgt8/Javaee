package com.competition.module.notification.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知公告 Controller
 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 创建公告
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid NotificationCreateReq req) {
        return R.ok(notificationService.create(req));
    }

    /**
     * 更新公告
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid NotificationUpdateReq req) {
        notificationService.update(id, req);
        return R.ok();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return R.ok();
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<NotificationVO> getById(@PathVariable Long id) {
        return R.ok(notificationService.getVOById(id));
    }

    /**
     * 分页查询公告
     */
    @GetMapping
    @RequireLogin
    public R<IPage<NotificationVO>> page(NotificationQueryReq req) {
        return R.ok(notificationService.page(req));
    }
}
