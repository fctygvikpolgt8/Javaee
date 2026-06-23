package com.competition.module.competition.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 竞赛实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("competition")
public class Competition extends BaseEntity {

    /** 竞赛名称 */
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别(学科竞赛/科创竞赛/文体竞赛等) */
    private String category;

    /** 竞赛级别(校级/省级/国家级) */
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

    /** 负责人ID(关联sys_user.id) */
    private Long managerId;
}
