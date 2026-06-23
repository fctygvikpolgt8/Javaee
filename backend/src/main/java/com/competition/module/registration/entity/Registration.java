package com.competition.module.registration.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报名实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration")
public class Registration extends BaseEntity {

    /** 竞赛ID(关联competition.id) */
    private Long competitionId;

    /** 报名用户ID(关联sys_user.id) */
    private Long userId;

    /** 状态: 0待审核 1已通过 2已拒绝 3已取消 */
    private Integer status;

    /** 备注 */
    private String remark;
}
