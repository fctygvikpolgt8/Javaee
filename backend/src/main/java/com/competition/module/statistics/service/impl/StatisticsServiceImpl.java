package com.competition.module.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.registration.entity.Registration;
import com.competition.module.registration.mapper.RegistrationMapper;
import com.competition.module.score.entity.Score;
import com.competition.module.score.mapper.ScoreMapper;
import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.DistributionVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;
import com.competition.module.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据统计 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final CompetitionMapper competitionMapper;
    private final RegistrationMapper registrationMapper;
    private final ScoreMapper scoreMapper;

    @Override
    public CompetitionStatsVO getOverview(Long managerId) {
        CompetitionStatsVO vo = new CompetitionStatsVO();

        // 查询负责人管理的竞赛ID列表
        List<Long> competitionIds = getCompetitionIds(managerId);

        // 竞赛总数
        vo.setCompetitionCount((long) competitionIds.size());

        if (competitionIds.isEmpty()) {
            vo.setRegistrationCount(0L);
            vo.setApprovedCount(0L);
            vo.setApprovalRate(0.0);
            vo.setAwardCount(0L);
            vo.setAwardRate(0.0);
            return vo;
        }

        // 报名总人数
        Long registrationCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .in(Registration::getCompetitionId, competitionIds)
        );
        vo.setRegistrationCount(registrationCount);

        // 审核通过人数
        Long approvedCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .in(Registration::getCompetitionId, competitionIds)
                        .eq(Registration::getStatus, 1)
        );
        vo.setApprovedCount(approvedCount);

        // 审核通过率
        vo.setApprovalRate(registrationCount > 0
                ? Math.round(approvedCount * 1000.0 / registrationCount) / 10.0
                : 0.0);

        // 获奖总人数（有 award 字段且非空的记录）
        Long awardCount = scoreMapper.selectCount(
                new LambdaQueryWrapper<Score>()
                        .in(Score::getCompetitionId, competitionIds)
                        .isNotNull(Score::getAward)
                        .ne(Score::getAward, "")
        );
        vo.setAwardCount(awardCount);

        // 获奖率（获奖人数 / 审核通过人数）
        vo.setAwardRate(approvedCount > 0
                ? Math.round(awardCount * 1000.0 / approvedCount) / 10.0
                : 0.0);

        return vo;
    }

    @Override
    public List<AwardStatsVO> getAwardStats(Long managerId) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询有获奖的成绩记录，按 award 分组统计
        List<Score> scores = scoreMapper.selectList(
                new LambdaQueryWrapper<Score>()
                        .in(Score::getCompetitionId, competitionIds)
                        .isNotNull(Score::getAward)
                        .ne(Score::getAward, "")
        );

        // 按 award 分组计数
        return scores.stream()
                .collect(java.util.stream.Collectors.groupingBy(Score::getAward, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    AwardStatsVO vo = new AwardStatsVO();
                    vo.setAward(entry.getKey());
                    vo.setCount(entry.getValue());
                    return vo;
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .toList();
    }

    @Override
    public List<PopularCompetitionVO> getPopularCompetitions(Long managerId, Integer limit) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询负责人管理的竞赛
        List<Competition> competitions = competitionMapper.selectBatchIds(competitionIds);

        // 构建热门竞赛列表
        List<PopularCompetitionVO> result = new ArrayList<>();
        for (Competition comp : competitions) {
            PopularCompetitionVO vo = new PopularCompetitionVO();
            vo.setCompetitionId(comp.getId());
            vo.setTitle(comp.getTitle());
            vo.setCategory(comp.getCategory());
            vo.setLevel(comp.getLevel());

            // 报名人数
            Long regCount = registrationMapper.selectCount(
                    new LambdaQueryWrapper<Registration>()
                            .eq(Registration::getCompetitionId, comp.getId())
            );
            vo.setRegistrationCount(regCount);

            // 获奖人数
            Long awardCount = scoreMapper.selectCount(
                    new LambdaQueryWrapper<Score>()
                            .eq(Score::getCompetitionId, comp.getId())
                            .isNotNull(Score::getAward)
                            .ne(Score::getAward, "")
            );
            vo.setAwardCount(awardCount);

            result.add(vo);
        }

        // 按报名人数降序排序
        result.sort((a, b) -> Long.compare(b.getRegistrationCount(), a.getRegistrationCount()));

        // 限制返回条数
        if (limit != null && limit > 0 && result.size() > limit) {
            return result.subList(0, limit);
        }
        return result;
    }

    /**
     * 查询负责人管理的竞赛ID列表
     */
    private List<Long> getCompetitionIds(Long managerId) {
        return competitionMapper.selectList(
                new LambdaQueryWrapper<Competition>().eq(Competition::getManagerId, managerId)
        ).stream().map(Competition::getId).toList();
    }

    @Override
    public List<DistributionVO> getCategoryDistribution(Long managerId) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Competition> competitions = competitionMapper.selectBatchIds(competitionIds);

        return competitions.stream()
                .collect(java.util.stream.Collectors.groupingBy(Competition::getCategory, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    DistributionVO vo = new DistributionVO();
                    vo.setName(entry.getKey());
                    vo.setCount(entry.getValue());
                    return vo;
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .toList();
    }

    @Override
    public List<DistributionVO> getLevelDistribution(Long managerId) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Competition> competitions = competitionMapper.selectBatchIds(competitionIds);

        return competitions.stream()
                .collect(java.util.stream.Collectors.groupingBy(Competition::getLevel, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    DistributionVO vo = new DistributionVO();
                    vo.setName(entry.getKey());
                    vo.setCount(entry.getValue());
                    return vo;
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .toList();
    }
}
