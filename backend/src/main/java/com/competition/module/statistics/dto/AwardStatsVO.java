package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 获奖统计 VO（按奖项分组）
 */
@Data
public class AwardStatsVO {

    /** 获奖等级 */
    private String award;

    /** 获奖人数 */
    private Long count;
}
