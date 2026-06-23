-- 竞赛管理系统 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS competition_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE competition_db;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    role        VARCHAR(30)  NOT NULL COMMENT '角色: STUDENT/TEACHER/ADMIN/COMPETITION_MANAGER',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    student_no  VARCHAR(30)  COMMENT '学号(学生专用)',
    dept        VARCHAR(100) COMMENT '院系/部门',
    deleted     TINYINT DEFAULT 0 COMMENT '逻辑删除: 0正常 1删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 竞赛表
CREATE TABLE IF NOT EXISTS competition (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '竞赛ID',
    title           VARCHAR(200) NOT NULL COMMENT '竞赛名称',
    description     TEXT COMMENT '竞赛描述',
    category        VARCHAR(50)  COMMENT '竞赛类别',
    level           VARCHAR(30)  COMMENT '竞赛级别(校级/省级/国家级)',
    location        VARCHAR(200) COMMENT '竞赛地点',
    max_participants INT COMMENT '最大参赛人数',
    reg_start_time  DATETIME COMMENT '报名开始时间',
    reg_end_time    DATETIME COMMENT '报名结束时间',
    start_time      DATETIME COMMENT '竞赛开始时间',
    end_time        DATETIME COMMENT '竞赛结束时间',
    status          TINYINT DEFAULT 0 COMMENT '状态: 0草稿 1发布中 2报名中 3进行中 4已结束',
    manager_id      BIGINT NOT NULL COMMENT '负责人ID',
    deleted         TINYINT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '竞赛表';

-- 报名表
CREATE TABLE IF NOT EXISTS registration (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    competition_id  BIGINT NOT NULL COMMENT '竞赛ID',
    user_id         BIGINT NOT NULL COMMENT '报名用户ID',
    status          TINYINT DEFAULT 0 COMMENT '状态: 0待审核 1已通过 2已拒绝 3已取消',
    remark          VARCHAR(500) COMMENT '备注',
    deleted         TINYINT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comp_user (competition_id, user_id)
) COMMENT '报名表';

-- 成绩表
CREATE TABLE IF NOT EXISTS score (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '成绩ID',
    competition_id  BIGINT NOT NULL COMMENT '竞赛ID',
    user_id         BIGINT NOT NULL COMMENT '参赛用户ID',
    score_value     DECIMAL(10,2) COMMENT '成绩分数',
    ranking         INT COMMENT '排名',
    award           VARCHAR(100) COMMENT '获奖等级',
    remark          VARCHAR(500) COMMENT '备注',
    deleted         TINYINT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comp_user (competition_id, user_id)
) COMMENT '成绩表';

-- 通知表
CREATE TABLE IF NOT EXISTS notification (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    title           VARCHAR(200) NOT NULL COMMENT '通知标题',
    content         TEXT COMMENT '通知内容',
    type            VARCHAR(30) COMMENT '类型: SYSTEM/COMPETITION/REGISTRATION',
    target_role     VARCHAR(30) COMMENT '目标角色(为空表示全员)',
    target_user_id  BIGINT COMMENT '指定用户ID(为空表示群发)',
    is_read         TINYINT DEFAULT 0 COMMENT '是否已读: 0未读 1已读',
    deleted         TINYINT DEFAULT 0,
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '通知表';

-- 插入测试数据(管理员账号)
INSERT INTO sys_user (username, password, real_name, role) VALUES
('admin', '123456', '系统管理员', 'ADMIN');
