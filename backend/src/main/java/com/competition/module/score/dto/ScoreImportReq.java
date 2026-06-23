package com.competition.module.score.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 批量导入成绩请求
 */
@Data
public class ScoreImportReq {

    /** 竞赛ID */
    @NotNull(message = "竞赛ID不能为空")
    private Long competitionId;

    /** 成绩列表 */
    @NotEmpty(message = "导入数据不能为空")
    @Valid
    private List<ScoreImportItem> scores;

    /**
     * 导入成绩单项
     */
    @Data
    public static class ScoreImportItem {

        /** 用户ID */
        @NotNull(message = "用户ID不能为空")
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
}
