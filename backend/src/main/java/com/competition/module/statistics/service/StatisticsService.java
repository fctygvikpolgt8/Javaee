package com.competition.module.statistics.service;

import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.DistributionVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;

import java.util.List;

/**
 * 数据统计 Service 接口
 */
public interface StatisticsService {

    /**
     * 获取竞赛概览统计（负责人维度）
     * @param managerId 负责人ID
     * @return 统计概览
     */
    CompetitionStatsVO getOverview(Long managerId);

    /**
     * 获取获奖统计（按奖项分组）
     * @param managerId 负责人ID
     * @return 获奖统计列表
     */
    List<AwardStatsVO> getAwardStats(Long managerId);

    /**
     * 获取热门竞赛排行（按报名人数排序）
     * @param managerId 负责人ID
     * @param limit 返回条数
     * @return 热门竞赛列表
     */
    List<PopularCompetitionVO> getPopularCompetitions(Long managerId, Integer limit);

    /**
     * 获取竞赛类别分布
     * @param managerId 负责人ID
     * @return 类别分布列表
     */
    List<DistributionVO> getCategoryDistribution(Long managerId);

    /**
     * 获取竞赛级别分布
     * @param managerId 负责人ID
     * @return 级别分布列表
     */
    List<DistributionVO> getLevelDistribution(Long managerId);
}
