package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 竞赛统计数据 VO
 */
@Data
public class CompetitionStatsVO {

    /** 竞赛总数 */
    private Long competitionCount;

    /** 报名总人数 */
    private Long registrationCount;

    /** 审核通过人数 */
    private Long approvedCount;

    /** 审核通过率(百分比) */
    private Double approvalRate;

    /** 获奖总人数 */
    private Long awardCount;

    /** 获奖率(百分比) */
    private Double awardRate;
}
