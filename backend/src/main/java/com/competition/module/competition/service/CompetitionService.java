package com.competition.module.competition.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.entity.Competition;

/**
 * 竞赛 Service
 */
public interface CompetitionService extends IService<Competition> {

    /**
     * 创建竞赛
     * @param managerId 当前登录用户ID(负责人)
     * @param req 创建请求
     * @return 竞赛ID
     */
    Long create(Long managerId, CompetitionCreateReq req);

    /**
     * 编辑竞赛
     */
    void update(Long id, CompetitionUpdateReq req);

    /**
     * 删除竞赛(逻辑删除)
     */
    void delete(Long id);

    /**
     * 查看竞赛详情
     */
    CompetitionVO getVOById(Long id);

    /**
     * 分页查询竞赛列表
     */
    IPage<CompetitionVO> page(CompetitionQueryReq req);

    /**
     * 发布竞赛(状态 0→1)
     */
    void publish(Long id);

    /**
     * 下架竞赛(状态 1→0)
     */
    void unpublish(Long id);

    /**
     * 开放报名(状态 1→2)
     */
    void openRegistration(Long id);

    /**
     * 开始竞赛(状态 2→3)
     */
    void start(Long id);

    /**
     * 结束竞赛(状态 3→4)
     */
    void end(Long id);
}
