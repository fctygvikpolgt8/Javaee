package com.competition.module.competition.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.service.CompetitionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 竞赛控制器
 */
@RestController
@RequestMapping("/api/competition")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    /**
     * 创建竞赛
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid CompetitionCreateReq req,
                          HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(competitionService.create(managerId, req));
    }

    /**
     * 编辑竞赛
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id,
                          @RequestBody CompetitionUpdateReq req) {
        competitionService.update(id, req);
        return R.ok();
    }

    /**
     * 删除竞赛
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        competitionService.delete(id);
        return R.ok();
    }

    /**
     * 查看竞赛详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<CompetitionVO> getById(@PathVariable Long id) {
        return R.ok(competitionService.getVOById(id));
    }

    /**
     * 分页查询竞赛列表
     */
    @GetMapping
    @RequireLogin
    public R<IPage<CompetitionVO>> page(CompetitionQueryReq req) {
        return R.ok(competitionService.page(req));
    }

    /**
     * 发布竞赛
     */
    @PutMapping("/{id}/publish")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> publish(@PathVariable Long id) {
        competitionService.publish(id);
        return R.ok();
    }

    /**
     * 下架竞赛
     */
    @PutMapping("/{id}/unpublish")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> unpublish(@PathVariable Long id) {
        competitionService.unpublish(id);
        return R.ok();
    }

    /**
     * 开放报名
     */
    @PutMapping("/{id}/open-registration")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> openRegistration(@PathVariable Long id) {
        competitionService.openRegistration(id);
        return R.ok();
    }

    /**
     * 开始竞赛
     */
    @PutMapping("/{id}/start")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> start(@PathVariable Long id) {
        competitionService.start(id);
        return R.ok();
    }

    /**
     * 结束竞赛
     */
    @PutMapping("/{id}/end")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> end(@PathVariable Long id) {
        competitionService.end(id);
        return R.ok();
    }
}
