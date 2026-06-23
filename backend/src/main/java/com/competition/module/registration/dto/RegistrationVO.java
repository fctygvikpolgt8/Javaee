package com.competition.module.registration.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报名详情响应
 */
@Data
public class RegistrationVO {

    private Long id;

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称(关联查询) */
    private String competitionTitle;

    /** 报名用户ID */
    private Long userId;

    /** 学生姓名(关联查询) */
    private String realName;

    /** 学号(关联查询) */
    private String studentNo;

    /** 院系(关联查询) */
    private String dept;

    /** 状态: 0待审核 1已通过 2已拒绝 3已取消 */
    private Integer status;

    /** 状态文本 */
    private String statusText;

    /** 备注 */
    private String remark;

    /** 报名时间 */
    private LocalDateTime createTime;
}
