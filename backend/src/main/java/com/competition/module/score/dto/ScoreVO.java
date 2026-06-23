package com.competition.module.score.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩响应 VO
 */
@Data
public class ScoreVO {

    private Long id;

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称 */
    private String competitionTitle;

    /** 参赛用户ID */
    private Long userId;

    /** 学生姓名 */
    private String realName;

    /** 学号 */
    private String studentNo;

    /** 院系 */
    private String dept;

    /** 成绩分数 */
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
