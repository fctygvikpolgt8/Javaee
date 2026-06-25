package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 分布统计 VO（用于类别/级别分布）
 */
@Data
public class DistributionVO {

    /** 分类名称 */
    private String name;

    /** 数量 */
    private Long count;
}
