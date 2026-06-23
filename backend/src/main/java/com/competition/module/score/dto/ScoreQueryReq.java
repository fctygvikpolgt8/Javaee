package com.competition.module.score.dto;

import lombok.Data;

/**
 * 成绩查询请求
 */
@Data
public class ScoreQueryReq {

    /** 竞赛ID */
    private Long competitionId;

    /** 学生姓名（模糊查询） */
    private String studentName;

    /** 获奖等级 */
    private String award;

    /** 页码 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;
}
