package com.competition.module.registration.dto;

import lombok.Data;

/**
 * 报名列表查询参数
 */
@Data
public class RegistrationQueryReq {

    /** 竞赛ID(必填，负责人只能看自己管理的竞赛) */
    private Long competitionId;

    /** 审核状态 */
    private Integer status;

    /** 学生姓名(模糊查询) */
    private String studentName;

    /** 页码(默认1) */
    private Integer page = 1;

    /** 每页条数(默认10) */
    private Integer size = 10;
}
