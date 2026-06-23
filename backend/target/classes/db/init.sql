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

-- 插入竞赛负责人账号
INSERT INTO sys_user (username, password, real_name, role, phone, email, dept) VALUES
('manager', '123456', '张竞赛', 'COMPETITION_MANAGER', '13800138000', 'manager@school.edu.cn', '教务处');

-- 插入学生账号
INSERT INTO sys_user (username, password, real_name, role, student_no, dept) VALUES
('student1', '123456', '李同学', 'STUDENT', '2024001', '计算机学院'),
('student2', '123456', '王同学', 'STUDENT', '2024002', '数学学院'),
('student3', '123456', '赵同学', 'STUDENT', '2024003', '物理学院');

-- 插入教师账号
INSERT INTO sys_user (username, password, real_name, role, phone, dept) VALUES
('teacher1', '123456', '刘老师', 'TEACHER', '13900139001', '计算机学院'),
('teacher2', '123456', '陈老师', 'TEACHER', '13900139002', '数学学院');

-- 插入竞赛测试数据
INSERT INTO competition (title, description, category, level, location, max_participants, reg_start_time, reg_end_time, start_time, end_time, status, manager_id) VALUES
('2026年全国大学生数学建模竞赛', '全国大学生数学建模竞赛是全国高校规模最大的基础性学科竞赛，旨在培养学生的创新意识和团队合作精神。', '学科竞赛', '国家级', '线上', 100, '2026-07-01 00:00:00', '2026-08-15 23:59:59', '2026-09-15 08:00:00', '2026-09-18 20:00:00', 2, 2),
('校级程序设计大赛', '面向全校学生的程序设计竞赛，考察算法设计与编程能力。', '学科竞赛', '校级', '计算机学院实验室A301', 50, '2026-06-20 00:00:00', '2026-07-10 23:59:59', '2026-07-20 09:00:00', '2026-07-20 17:00:00', 2, 2),
('互联网+创新创业大赛校赛', '中国"互联网+"大学生创新创业大赛校级选拔赛。', '科创竞赛', '校级', '创新创业中心', 200, '2026-08-01 00:00:00', '2026-09-01 23:59:59', '2026-09-15 14:00:00', '2026-09-15 18:00:00', 1, 2),
('省级电子设计竞赛', '全国大学生电子设计竞赛省级选拔赛。', '科创竞赛', '省级', '电子信息学院实验室', 30, '2026-07-15 00:00:00', '2026-08-15 23:59:59', '2026-09-01 08:00:00', '2026-09-03 18:00:00', 0, 2),
('校运动会田径比赛', '2026年秋季校运动会田径项目比赛。', '文体竞赛', '校级', '校体育场', 500, '2026-09-01 00:00:00', '2026-09-20 23:59:59', '2026-10-10 08:00:00', '2026-10-12 18:00:00', 0, 2);

-- 插入报名测试数据
INSERT INTO registration (competition_id, user_id, status, remark) VALUES
(1, 3, 1, '已通过审核'),
(1, 4, 1, '已通过审核'),
(1, 5, 0, '待审核'),
(2, 3, 1, '已通过审核'),
(2, 4, 1, '已通过审核'),
(2, 5, 1, '已通过审核');

-- 插入成绩测试数据
INSERT INTO score (competition_id, user_id, score_value, ranking, award, remark) VALUES
(1, 3, 92.50, 1, '省级一等奖', '表现优秀'),
(1, 4, 88.00, 2, '省级二等奖', ''),
(2, 3, 95.00, 1, '一等奖', '满分通过'),
(2, 4, 85.00, 2, '二等奖', ''),
(2, 5, 78.00, 3, '三等奖', '');

-- 插入通知测试数据
INSERT INTO notification (title, content, type, target_role, target_user_id, is_read) VALUES
('系统上线通知', '竞赛管理系统已正式上线，请各位师生积极使用。', 'SYSTEM', NULL, NULL, 0),
('数学建模竞赛报名开始', '2026年全国大学生数学建模竞赛报名已开始，请有意参赛的同学尽快报名。', 'COMPETITION', 'STUDENT', NULL, 0),
('程序设计大赛报名提醒', '校级程序设计大赛报名即将截止，请还未报名的同学抓紧时间。', 'COMPETITION', 'STUDENT', NULL, 0);
