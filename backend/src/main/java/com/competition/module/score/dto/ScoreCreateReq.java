package com.competition.module.score.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 录入成绩请求
 */
@Data
public class ScoreCreateReq {

    /** 竞赛ID */
    @NotNull(message = "竞赛ID不能为空")
    private Long competitionId;

    /** 参赛用户ID */
    @NotNull(message = "参赛用户ID不能为空")
    private Long userId;

    /** 成绩分数 */
    @NotNull(message = "成绩分数不能为空")
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;
}
