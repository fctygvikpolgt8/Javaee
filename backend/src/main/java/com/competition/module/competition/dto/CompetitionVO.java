package com.competition.module.competition.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 竞赛详情响应
 */
@Data
public class CompetitionVO {

    private Long id;

    /** 竞赛名称 */
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 竞赛地点 */
    private String location;

    /** 最大参赛人数 */
    private Integer maxParticipants;

    /** 报名开始时间 */
    private LocalDateTime regStartTime;

    /** 报名结束时间 */
    private LocalDateTime regEndTime;

    /** 竞赛开始时间 */
    private LocalDateTime startTime;

    /** 竞赛结束时间 */
    private LocalDateTime endTime;

    /** 状态: 0草稿 1发布中 2报名中 3进行中 4已结束 */
    private Integer status;

    /** 负责人ID */
    private Long managerId;

    /** 负责人姓名(关联查询) */
    private String managerName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
