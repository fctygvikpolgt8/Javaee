package com.competition.module.registration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.service.CompetitionService;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.entity.Registration;
import com.competition.module.registration.mapper.RegistrationMapper;
import com.competition.module.registration.service.RegistrationService;
import com.competition.module.user.entity.User;
import com.competition.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报名 Service 实现
 */
@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration>
        implements RegistrationService {

    private final CompetitionService competitionService;
    private final UserService userService;

    @Override
    public IPage<RegistrationVO> page(RegistrationQueryReq req, Long managerId) {
        // 构建查询条件
        Page<Registration> page = new Page<>(req.getPage(), req.getSize());
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();

        if (req.getCompetitionId() != null) {
            // 选择了具体竞赛，校验是否属于当前负责人
            validateCompetitionManager(req.getCompetitionId(), managerId);
            wrapper.eq(Registration::getCompetitionId, req.getCompetitionId());
        } else {
            // 未选择竞赛，查询当前负责人管理的所有竞赛的报名
            List<Long> competitionIds = getManagerCompetitionIds(managerId);
            if (competitionIds.isEmpty()) {
                // 没有管理的竞赛，返回空
                Page<RegistrationVO> emptyPage = new Page<>(req.getPage(), req.getSize(), 0);
                emptyPage.setRecords(List.of());
                return emptyPage;
            }
            wrapper.in(Registration::getCompetitionId, competitionIds);
        }

        wrapper.eq(req.getStatus() != null, Registration::getStatus, req.getStatus())
                .orderByDesc(Registration::getCreateTime);

        // 分页查询
        IPage<Registration> pageResult = page(page, wrapper);

        // 批量查询关联数据
        List<Long> userIds = pageResult.getRecords().stream()
                .map(Registration::getUserId)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, User> userMap;
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        } else {
            userMap = new HashMap<>();
        }

        // 批量查询竞赛信息
        List<Long> compIds = pageResult.getRecords().stream()
                .map(Registration::getCompetitionId)
                .distinct()
                .collect(Collectors.toList());
        final Map<Long, Competition> competitionMap;
        if (!compIds.isEmpty()) {
            List<Competition> competitions = competitionService.listByIds(compIds);
            competitionMap = competitions.stream().collect(Collectors.toMap(Competition::getId, c -> c));
        } else {
            competitionMap = new HashMap<>();
        }

        // 按学生姓名筛选（内存过滤）
        List<RegistrationVO> voList = pageResult.getRecords().stream()
                .map(reg -> {
                    User user = userMap.get(reg.getUserId());
                    Competition competition = competitionMap.get(reg.getCompetitionId());
                    if (user == null || competition == null) return null;
                    // 学生姓名筛选
                    if (StringUtils.hasText(req.getStudentName())
                            && !user.getRealName().contains(req.getStudentName())) {
                        return null;
                    }
                    return toVO(reg, user, competition);
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());

        // 构建返回分页
        Page<RegistrationVO> voPage = new Page<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                StringUtils.hasText(req.getStudentName()) ? voList.size() : pageResult.getTotal()
        );
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<RegistrationVO> exportList(Long competitionId, Long managerId) {
        // 校验竞赛是否存在且属于当前负责人
        validateCompetitionManager(competitionId, managerId);

        // 查询所有报名记录
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getCompetitionId, competitionId)
                .orderByAsc(Registration::getCreateTime);

        List<Registration> registrations = list(wrapper);

        // 批量查询用户信息
        List<Long> userIds = registrations.stream()
                .map(Registration::getUserId)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, User> userMap;
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        } else {
            userMap = new HashMap<>();
        }

        final Competition competition = competitionService.getById(competitionId);

        // 转换为 VO
        return registrations.stream()
                .map(reg -> {
                    User user = userMap.get(reg.getUserId());
                    return user != null ? toVO(reg, user, competition) : null;
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());
    }

    /**
     * 校验竞赛是否属于当前负责人
     */
    private void validateCompetitionManager(Long competitionId, Long managerId) {
        if (competitionId == null) {
            throw new BusinessException("竞赛ID不能为空");
        }
        Competition competition = competitionService.getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        if (!competition.getManagerId().equals(managerId)) {
            throw new BusinessException("无权查看该竞赛的报名信息");
        }
    }

    /**
     * 获取当前负责人管理的所有竞赛ID
     */
    private List<Long> getManagerCompetitionIds(Long managerId) {
        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Competition::getManagerId, managerId)
                .select(Competition::getId);
        return competitionService.list(wrapper).stream()
                .map(Competition::getId)
                .collect(Collectors.toList());
    }

    /**
     * Entity 转 VO
     */
    private RegistrationVO toVO(Registration registration, User user, Competition competition) {
        RegistrationVO vo = new RegistrationVO();
        vo.setId(registration.getId());
        vo.setCompetitionId(registration.getCompetitionId());
        vo.setCompetitionTitle(competition.getTitle());
        vo.setUserId(registration.getUserId());
        vo.setRealName(user.getRealName());
        vo.setStudentNo(user.getStudentNo());
        vo.setDept(user.getDept());
        vo.setStatus(registration.getStatus());
        vo.setStatusText(getStatusText(registration.getStatus()));
        vo.setRemark(registration.getRemark());
        vo.setCreateTime(registration.getCreateTime());
        return vo;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            case 3: return "已取消";
            default: return "未知";
        }
    }
}
