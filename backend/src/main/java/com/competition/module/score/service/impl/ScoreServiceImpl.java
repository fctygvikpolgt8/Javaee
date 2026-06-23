package com.competition.module.score.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.notification.entity.Notification;
import com.competition.module.notification.mapper.NotificationMapper;
import com.competition.module.score.dto.*;
import com.competition.module.score.entity.Score;
import com.competition.module.score.mapper.ScoreMapper;
import com.competition.module.score.service.ScoreService;
import com.competition.module.user.entity.User;
import com.competition.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成绩 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score>
        implements ScoreService {

    private final CompetitionMapper competitionMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ScoreCreateReq req) {
        // 验证竞赛存在
        Competition competition = competitionMapper.selectById(req.getCompetitionId());
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 检查是否已存在该用户的成绩
        Long count = lambdaQuery()
                .eq(Score::getCompetitionId, req.getCompetitionId())
                .eq(Score::getUserId, req.getUserId())
                .count();
        if (count > 0) {
            throw new BusinessException("该学生在此竞赛中已有成绩，请使用修改功能");
        }

        Score score = new Score();
        BeanUtils.copyProperties(req, score);
        save(score);
        return score.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ScoreUpdateReq req) {
        Score score = getByIdOrThrow(id);
        BeanUtils.copyProperties(req, score);
        updateById(score);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public ScoreVO getVOById(Long id) {
        Score score = getByIdOrThrow(id);
        Map<Long, Competition> competitionMap = buildCompetitionMap(List.of(score));
        Map<Long, User> userMap = buildUserMap(List.of(score));
        return toVO(score, competitionMap, userMap);
    }

    @Override
    public IPage<ScoreVO> page(ScoreQueryReq req, Long managerId) {
        Page<Score> page = new Page<>(req.getPage(), req.getSize());

        // 先查出负责人管理的竞赛ID列表
        List<Long> competitionIds = competitionMapper.selectList(
                new LambdaQueryWrapper<Competition>().eq(Competition::getManagerId, managerId)
        ).stream().map(Competition::getId).toList();

        if (competitionIds.isEmpty()) {
            Page<ScoreVO> emptyPage = new Page<>(req.getPage(), req.getSize(), 0);
            return emptyPage;
        }

        // Important #1: 学生姓名模糊查询 — 先查匹配的用户ID
        List<Long> userIdsByname = null;
        if (StringUtils.hasText(req.getStudentName())) {
            userIdsByname = userMapper.selectList(
                    new LambdaQueryWrapper<User>().like(User::getRealName, req.getStudentName())
            ).stream().map(User::getId).toList();
            if (userIdsByname.isEmpty()) {
                Page<ScoreVO> emptyPage = new Page<>(req.getPage(), req.getSize(), 0);
                return emptyPage;
            }
        }

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getCompetitionId, competitionIds)
                .eq(req.getCompetitionId() != null, Score::getCompetitionId, req.getCompetitionId())
                .in(userIdsByname != null, Score::getUserId, userIdsByname)
                .eq(StringUtils.hasText(req.getAward()), Score::getAward, req.getAward())
                .orderByAsc(Score::getRanking)
                .orderByDesc(Score::getCreateTime);

        IPage<Score> pageResult = page(page, wrapper);

        // Important #2: 批量查询关联数据，避免 N+1
        List<Score> scores = pageResult.getRecords();
        Map<Long, Competition> competitionMap = buildCompetitionMap(scores);
        Map<Long, User> userMap = buildUserMap(scores);

        // 转换为 VO 分页
        Page<ScoreVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(scores.stream().map(s -> toVO(s, competitionMap, userMap)).toList());
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchImport(ScoreImportReq req) {
        if (req.getScores() == null || req.getScores().isEmpty()) {
            throw new BusinessException("导入数据不能为空");
        }

        Competition competition = competitionMapper.selectById(req.getCompetitionId());
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        for (ScoreImportReq.ScoreImportItem item : req.getScores()) {
            // Important #3: 合并 count + one 为单次查询
            Score existing = lambdaQuery()
                    .eq(Score::getCompetitionId, req.getCompetitionId())
                    .eq(Score::getUserId, item.getUserId())
                    .one();

            if (existing != null) {
                // 更新已有成绩
                existing.setScoreValue(item.getScoreValue());
                existing.setRanking(item.getRanking());
                existing.setAward(item.getAward());
                existing.setRemark(item.getRemark());
                updateById(existing);
            } else {
                // 新增成绩
                Score score = new Score();
                score.setCompetitionId(req.getCompetitionId());
                score.setUserId(item.getUserId());
                score.setScoreValue(item.getScoreValue());
                score.setRanking(item.getRanking());
                score.setAward(item.getAward());
                score.setRemark(item.getRemark());
                save(score);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long competitionId, Long managerId) {
        // 验证竞赛存在
        Competition competition = competitionMapper.selectById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // Important #4: 验证竞赛归属权
        if (!competition.getManagerId().equals(managerId)) {
            throw new BusinessException("无权发布该竞赛成绩");
        }

        // 检查是否有成绩数据
        Long count = lambdaQuery().eq(Score::getCompetitionId, competitionId).count();
        if (count == 0) {
            throw new BusinessException("该竞赛暂无成绩数据，无法发布");
        }

        // 更新竞赛状态为已结束（如果还未结束）
        if (competition.getStatus() < 4) {
            competition.setStatus(4);
            competitionMapper.updateById(competition);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishAwards(Long competitionId, Long managerId) {
        // 验证竞赛存在
        Competition competition = competitionMapper.selectById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 验证竞赛归属权
        if (!competition.getManagerId().equals(managerId)) {
            throw new BusinessException("无权发布该竞赛获奖名单");
        }

        // 查询该竞赛有获奖的成绩记录
        List<Score> awardedScores = lambdaQuery()
                .eq(Score::getCompetitionId, competitionId)
                .isNotNull(Score::getAward)
                .ne(Score::getAward, "")
                .list();

        if (awardedScores.isEmpty()) {
            throw new BusinessException("该竞赛暂无获奖数据，无法发布");
        }

        // 向每位获奖学生发送通知
        for (Score score : awardedScores) {
            Notification notification = new Notification();
            notification.setTitle("获奖通知 - " + competition.getTitle());
            notification.setContent("恭喜您在「" + competition.getTitle() + "」中获得「" + score.getAward() + "」，排名：" + score.getRanking());
            notification.setType("COMPETITION");
            notification.setTargetUserId(score.getUserId());
            notification.setIsRead(0);
            notificationMapper.insert(notification);
        }
    }

    /**
     * 根据ID获取成绩，不存在则抛出异常
     */
    private Score getByIdOrThrow(Long id) {
        Score score = getById(id);
        if (score == null) {
            throw new BusinessException("成绩记录不存在");
        }
        return score;
    }

    /**
     * Entity 转 VO（包含用户和竞赛信息，从预加载的 Map 中取值避免 N+1）
     */
    private ScoreVO toVO(Score score, Map<Long, Competition> competitionMap, Map<Long, User> userMap) {
        ScoreVO vo = new ScoreVO();
        BeanUtils.copyProperties(score, vo);

        Competition competition = competitionMap.get(score.getCompetitionId());
        if (competition != null) {
            vo.setCompetitionTitle(competition.getTitle());
        }

        User user = userMap.get(score.getUserId());
        if (user != null) {
            vo.setRealName(user.getRealName());
            vo.setStudentNo(user.getStudentNo());
            vo.setDept(user.getDept());
        }

        return vo;
    }

    /**
     * 批量加载竞赛信息
     */
    private Map<Long, Competition> buildCompetitionMap(List<Score> scores) {
        Set<Long> competitionIds = scores.stream()
                .map(Score::getCompetitionId)
                .collect(Collectors.toSet());
        if (competitionIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return competitionMapper.selectBatchIds(competitionIds).stream()
                .collect(Collectors.toMap(Competition::getId, c -> c));
    }

    /**
     * 批量加载用户信息
     */
    private Map<Long, User> buildUserMap(List<Score> scores) {
        Set<Long> userIds = scores.stream()
                .map(Score::getUserId)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
    }
}
