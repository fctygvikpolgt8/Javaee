package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 热门竞赛排行 VO
 */
@Data
public class PopularCompetitionVO {

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称 */
    private String title;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 报名人数 */
    private Long registrationCount;

    /** 获奖人数 */
    private Long awardCount;
}
