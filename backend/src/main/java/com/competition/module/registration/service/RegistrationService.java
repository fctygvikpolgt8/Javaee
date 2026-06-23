package com.competition.module.registration.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.entity.Registration;

import java.util.List;

/**
 * 报名 Service
 */
public interface RegistrationService extends IService<Registration> {

    /**
     * 分页查询报名列表(关联用户和竞赛信息)
     * @param req 查询参数
     * @param managerId 当前负责人ID
     * @return 分页结果
     */
    IPage<RegistrationVO> page(RegistrationQueryReq req, Long managerId);

    /**
     * 导出报名名单(返回列表数据)
     * @param competitionId 竞赛ID
     * @param managerId 当前负责人ID
     * @return 报名列表
     */
    List<RegistrationVO> exportList(Long competitionId, Long managerId);
}
