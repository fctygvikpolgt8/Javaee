package com.competition.module.score.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 成绩实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("score")
public class Score extends BaseEntity {

    /** 竞赛ID */
    private Long competitionId;

    /** 参赛用户ID */
    private Long userId;

    /** 成绩分数 */
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;
}
