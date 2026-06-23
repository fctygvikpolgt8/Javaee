package com.competition.module.score.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.score.dto.*;
import com.competition.module.score.entity.Score;

import java.util.List;

/**
 * 成绩 Service 接口
 */
public interface ScoreService extends IService<Score> {

    /**
     * 录入成绩
     * @param req 录入请求
     * @return 成绩ID
     */
    Long create(ScoreCreateReq req);

    /**
     * 修改成绩
     */
    void update(Long id, ScoreUpdateReq req);

    /**
     * 删除成绩(逻辑删除)
     */
    void delete(Long id);

    /**
     * 查看成绩详情
     */
    ScoreVO getVOById(Long id);

    /**
     * 分页查询成绩列表(负责人查看自己管理的竞赛成绩)
     */
    IPage<ScoreVO> page(ScoreQueryReq req, Long managerId);

    /**
     * 批量导入成绩
     */
    void batchImport(ScoreImportReq req);

    /**
     * 发布成绩(设置排名和奖项后标记为已发布)
     * @param competitionId 竞赛ID
     * @param managerId 当前负责人ID（用于权限校验）
     */
    void publish(Long competitionId, Long managerId);

    /**
     * 发布获奖名单（向获奖学生发送通知）
     * @param competitionId 竞赛ID
     * @param managerId 当前负责人ID（用于权限校验）
     */
    void publishAwards(Long competitionId, Long managerId);
}
