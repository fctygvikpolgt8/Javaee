package com.competition.module.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.competition.service.CompetitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 竞赛 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition>
        implements CompetitionService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long managerId, CompetitionCreateReq req) {
        Competition competition = new Competition();
        BeanUtils.copyProperties(req, competition);
        competition.setManagerId(managerId);
        competition.setStatus(0); // 默认草稿状态
        save(competition);
        return competition.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CompetitionUpdateReq req) {
        Competition competition = getByIdOrThrow(id);
        BeanUtils.copyProperties(req, competition);
        updateById(competition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public CompetitionVO getVOById(Long id) {
        Competition competition = getByIdOrThrow(id);
        return toVO(competition);
    }

    @Override
    public IPage<CompetitionVO> page(CompetitionQueryReq req) {
        Page<Competition> page = new Page<>(req.getPage(), req.getSize());

        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(req.getTitle()), Competition::getTitle, req.getTitle())
                .eq(StringUtils.hasText(req.getCategory()), Competition::getCategory, req.getCategory())
                .eq(StringUtils.hasText(req.getLevel()), Competition::getLevel, req.getLevel())
                .eq(req.getStatus() != null, Competition::getStatus, req.getStatus())
                .orderByDesc(Competition::getCreateTime);

        IPage<Competition> pageResult = page(page, wrapper);

        // 转换为 VO 分页
        Page<CompetitionVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        Competition competition = getByIdOrThrow(id);
        if (competition.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的竞赛才能发布");
        }
        competition.setStatus(1);
        updateById(competition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unpublish(Long id) {
        Competition competition = getByIdOrThrow(id);
        if (competition.getStatus() != 1) {
            throw new BusinessException("只有发布中的竞赛才能下架");
        }
        competition.setStatus(0);
        updateById(competition);
    }

    /**
     * 根据ID获取竞赛，不存在则抛出异常
     */
    private Competition getByIdOrThrow(Long id) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        return competition;
    }

    /**
     * Entity 转 VO
     */
    private CompetitionVO toVO(Competition competition) {
        CompetitionVO vo = new CompetitionVO();
        BeanUtils.copyProperties(competition, vo);
        return vo;
    }
}
