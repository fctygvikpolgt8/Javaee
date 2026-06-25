package com.competition.module.statistics.controller;

import com.competition.common.annotation.RequireLogin;
import com.competition.common.result.R;
import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.DistributionVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;
import com.competition.module.statistics.service.StatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据统计 Controller
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取竞赛概览统计
     */
    @GetMapping("/overview")
    @RequireLogin
    public R<CompetitionStatsVO> getOverview(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getOverview(managerId));
    }

    /**
     * 获取获奖统计
     */
    @GetMapping("/awards")
    @RequireLogin
    public R<List<AwardStatsVO>> getAwardStats(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getAwardStats(managerId));
    }

    /**
     * 获取热门竞赛排行
     */
    @GetMapping("/popular")
    @RequireLogin
    public R<List<PopularCompetitionVO>> getPopularCompetitions(
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getPopularCompetitions(managerId, limit));
    }

    /**
     * 获取竞赛类别分布
     */
    @GetMapping("/category-distribution")
    @RequireLogin
    public R<List<DistributionVO>> getCategoryDistribution(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getCategoryDistribution(managerId));
    }

    /**
     * 获取竞赛级别分布
     */
    @GetMapping("/level-distribution")
    @RequireLogin
    public R<List<DistributionVO>> getLevelDistribution(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getLevelDistribution(managerId));
    }
}
