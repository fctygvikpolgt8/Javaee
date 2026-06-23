package com.competition.module.competition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建竞赛请求
 */
@Data
public class CompetitionCreateReq {

    @NotBlank(message = "竞赛名称不能为空")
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
}
