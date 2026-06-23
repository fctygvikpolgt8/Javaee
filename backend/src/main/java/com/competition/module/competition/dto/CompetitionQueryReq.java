package com.competition.module.competition.dto;

import lombok.Data;

/**
 * 竞赛列表查询参数
 */
@Data
public class CompetitionQueryReq {

    /** 竞赛名称(模糊搜索) */
    private String title;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 状态 */
    private Integer status;

    /** 页码(默认1) */
    private Integer page = 1;

    /** 每页条数(默认10) */
    private Integer size = 10;
}
