package com.competition.module.score.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.score.dto.*;
import com.competition.module.score.service.ScoreService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 成绩 Controller
 */
@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    /**
     * 录入成绩
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid ScoreCreateReq req) {
        return R.ok(scoreService.create(req));
    }

    /**
     * 修改成绩
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid ScoreUpdateReq req) {
        scoreService.update(id, req);
        return R.ok();
    }

    /**
     * 删除成绩
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        scoreService.delete(id);
        return R.ok();
    }

    /**
     * 获取成绩详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<ScoreVO> getById(@PathVariable Long id) {
        return R.ok(scoreService.getVOById(id));
    }

    /**
     * 分页查询成绩列表
     */
    @GetMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<IPage<ScoreVO>> page(ScoreQueryReq req, HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(scoreService.page(req, managerId));
    }

    /**
     * 批量导入成绩
     */
    @PostMapping("/import")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> batchImport(@RequestBody @Valid ScoreImportReq req) {
        scoreService.batchImport(req);
        return R.ok();
    }

    /**
     * 发布成绩
     */
    @PutMapping("/publish/{competitionId}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> publish(@PathVariable Long competitionId,
                           HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        scoreService.publish(competitionId, managerId);
        return R.ok();
    }

    /**
     * 发布获奖名单
     */
    @PutMapping("/publish-awards/{competitionId}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> publishAwards(@PathVariable Long competitionId,
                                 HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        scoreService.publishAwards(competitionId, managerId);
        return R.ok();
    }
}
