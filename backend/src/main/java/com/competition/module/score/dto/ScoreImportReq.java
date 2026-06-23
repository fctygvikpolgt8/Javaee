package com.competition.module.score.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 批量导入成绩请求
 */
@Data
public class ScoreImportReq {

    /** 竞赛ID */
    private Long competitionId;

    /** 成绩列表 */
    private List<ScoreImportItem> scores;

    /**
     * 导入成绩单项
     */
    @Data
    public static class ScoreImportItem {

        /** 用户ID */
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
}
