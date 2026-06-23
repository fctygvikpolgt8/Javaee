package com.competition.module.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.entity.Notification;
import com.competition.module.notification.mapper.NotificationMapper;
import com.competition.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 通知公告 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
        implements NotificationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(NotificationCreateReq req) {
        Notification notification = new Notification();
        BeanUtils.copyProperties(req, notification);
        notification.setIsRead(0);
        save(notification);
        return notification.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, NotificationUpdateReq req) {
        Notification notification = getByIdOrThrow(id);
        BeanUtils.copyProperties(req, notification);
        updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public NotificationVO getVOById(Long id) {
        Notification notification = getByIdOrThrow(id);
        return toVO(notification);
    }

    @Override
    public IPage<NotificationVO> page(NotificationQueryReq req) {
        Page<Notification> page = new Page<>(req.getPage(), req.getSize());

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(req.getTitle()), Notification::getTitle, req.getTitle())
                .eq(StringUtils.hasText(req.getType()), Notification::getType, req.getType())
                .eq(StringUtils.hasText(req.getTargetRole()), Notification::getTargetRole, req.getTargetRole())
                .orderByDesc(Notification::getCreateTime);

        IPage<Notification> pageResult = page(page, wrapper);

        // 转换为 VO 分页
        Page<NotificationVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    /**
     * 根据ID获取公告，不存在则抛出异常
     */
    private Notification getByIdOrThrow(Long id) {
        Notification notification = getById(id);
        if (notification == null) {
            throw new BusinessException("公告不存在");
        }
        return notification;
    }

    /**
     * Entity 转 VO
     */
    private NotificationVO toVO(Notification notification) {
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(notification, vo);
        return vo;
    }
}
