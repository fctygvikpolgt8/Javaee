package com.competition.module.score.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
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

import java.util.List;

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
        return toVO(score);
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

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getCompetitionId, competitionIds)
                .eq(req.getCompetitionId() != null, Score::getCompetitionId, req.getCompetitionId())
                .eq(StringUtils.hasText(req.getAward()), Score::getAward, req.getAward())
                .orderByAsc(Score::getRanking)
                .orderByDesc(Score::getCreateTime);

        IPage<Score> pageResult = page(page, wrapper);

        // 转换为 VO 分页
        Page<ScoreVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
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
            // 检查是否已存在
            Long count = lambdaQuery()
                    .eq(Score::getCompetitionId, req.getCompetitionId())
                    .eq(Score::getUserId, item.getUserId())
                    .count();

            if (count > 0) {
                // 更新已有成绩
                Score existing = lambdaQuery()
                        .eq(Score::getCompetitionId, req.getCompetitionId())
                        .eq(Score::getUserId, item.getUserId())
                        .one();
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
    public void publish(Long competitionId) {
        // 验证竞赛存在
        Competition competition = competitionMapper.selectById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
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
     * Entity 转 VO（包含用户和竞赛信息）
     */
    private ScoreVO toVO(Score score) {
        ScoreVO vo = new ScoreVO();
        BeanUtils.copyProperties(score, vo);

        // 查询竞赛信息
        Competition competition = competitionMapper.selectById(score.getCompetitionId());
        if (competition != null) {
            vo.setCompetitionTitle(competition.getTitle());
        }

        // 查询用户信息
        User user = userMapper.selectById(score.getUserId());
        if (user != null) {
            vo.setRealName(user.getRealName());
            vo.setStudentNo(user.getStudentNo());
            vo.setDept(user.getDept());
        }

        return vo;
    }
}
