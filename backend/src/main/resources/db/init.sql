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
INSERT IGNORE INTO sys_user (username, password, real_name, role) VALUES
('admin', '123456', '系统管理员', 'ADMIN');

-- 插入竞赛负责人账号
INSERT IGNORE INTO sys_user (username, password, real_name, role, phone, email, dept) VALUES
('manager', '123456', '张竞赛', 'COMPETITION_MANAGER', '13800138000', 'manager@school.edu.cn', '教务处');

-- 插入学生账号
INSERT IGNORE INTO sys_user (username, password, real_name, role, student_no, dept) VALUES
('student1', '123456', '李同学', 'STUDENT', '2024001', '计算机学院'),
('student2', '123456', '王同学', 'STUDENT', '2024002', '数学学院'),
('student3', '123456', '赵同学', 'STUDENT', '2024003', '物理学院');

-- 插入教师账号
INSERT IGNORE INTO sys_user (username, password, real_name, role, phone, dept) VALUES
('teacher1', '123456', '刘老师', 'TEACHER', '13900139001', '计算机学院'),
('teacher2', '123456', '陈老师', 'TEACHER', '13900139002', '数学学院');

-- 插入竞赛测试数据
INSERT IGNORE INTO competition (title, description, category, level, location, max_participants, reg_start_time, reg_end_time, start_time, end_time, status, manager_id) VALUES
('2026年全国大学生数学建模竞赛', '全国大学生数学建模竞赛是全国高校规模最大的基础性学科竞赛，旨在培养学生的创新意识和团队合作精神。', '学科竞赛', '国家级', '线上', 100, '2026-07-01 00:00:00', '2026-08-15 23:59:59', '2026-09-15 08:00:00', '2026-09-18 20:00:00', 2, 2),
('校级程序设计大赛', '面向全校学生的程序设计竞赛，考察算法设计与编程能力。', '学科竞赛', '校级', '计算机学院实验室A301', 50, '2026-06-20 00:00:00', '2026-07-10 23:59:59', '2026-07-20 09:00:00', '2026-07-20 17:00:00', 2, 2),
('互联网+创新创业大赛校赛', '中国"互联网+"大学生创新创业大赛校级选拔赛。', '科创竞赛', '校级', '创新创业中心', 200, '2026-08-01 00:00:00', '2026-09-01 23:59:59', '2026-09-15 14:00:00', '2026-09-15 18:00:00', 1, 2),
('省级电子设计竞赛', '全国大学生电子设计竞赛省级选拔赛。', '科创竞赛', '省级', '电子信息学院实验室', 30, '2026-07-15 00:00:00', '2026-08-15 23:59:59', '2026-09-01 08:00:00', '2026-09-03 18:00:00', 0, 2),
('校运动会田径比赛', '2026年秋季校运动会田径项目比赛。', '文体竞赛', '校级', '校体育场', 500, '2026-09-01 00:00:00', '2026-09-20 23:59:59', '2026-10-10 08:00:00', '2026-10-12 18:00:00', 0, 2);

-- 插入报名测试数据
INSERT IGNORE INTO registration (competition_id, user_id, status, remark) VALUES
(1, 3, 1, '已通过审核'),
(1, 4, 1, '已通过审核'),
(1, 5, 0, '待审核'),
(2, 3, 1, '已通过审核'),
(2, 4, 1, '已通过审核'),
(2, 5, 1, '已通过审核');

-- 插入成绩测试数据
INSERT IGNORE INTO score (competition_id, user_id, score_value, ranking, award, remark) VALUES
(1, 3, 92.50, 1, '省级一等奖', '表现优秀'),
(1, 4, 88.00, 2, '省级二等奖', ''),
(2, 3, 95.00, 1, '一等奖', '满分通过'),
(2, 4, 85.00, 2, '二等奖', ''),
(2, 5, 78.00, 3, '三等奖', '');

-- 插入通知测试数据
INSERT IGNORE INTO notification (title, content, type, target_role, target_user_id, is_read) VALUES
('系统上线通知', '竞赛管理系统已正式上线，请各位师生积极使用。', 'SYSTEM', NULL, NULL, 0),
('数学建模竞赛报名开始', '2026年全国大学生数学建模竞赛报名已开始，请有意参赛的同学尽快报名。', 'COMPETITION', 'STUDENT', NULL, 0),
('程序设计大赛报名提醒', '校级程序设计大赛报名即将截止，请还未报名的同学抓紧时间。', 'COMPETITION', 'STUDENT', NULL, 0);

-- ========== 以下为扩展测试数据 ==========

-- 更多学生账号
INSERT IGNORE INTO sys_user (username, password, real_name, role, student_no, dept) VALUES
('student4', '123456', '孙同学', 'STUDENT', '2024004', '计算机学院'),
('student5', '123456', '周同学', 'STUDENT', '2024005', '电子信息学院'),
('student6', '123456', '吴同学', 'STUDENT', '2024006', '数学学院'),
('student7', '123456', '郑同学', 'STUDENT', '2024007', '物理学院'),
('student8', '123456', '冯同学', 'STUDENT', '2024008', '计算机学院'),
('student9', '123456', '陈同学', 'STUDENT', '2024009', '经济管理学院'),
('student10', '123456', '褚同学', 'STUDENT', '2024010', '外国语学院'),
('student11', '123456', '卫同学', 'STUDENT', '2024011', '计算机学院'),
('student12', '123456', '蒋同学', 'STUDENT', '2024012', '电子信息学院'),
('student13', '123456', '沈同学', 'STUDENT', '2024013', '数学学院'),
('student14', '123456', '韩同学', 'STUDENT', '2024014', '化学学院'),
('student15', '123456', '杨同学', 'STUDENT', '2024015', '计算机学院');

-- 更多教师账号
INSERT IGNORE INTO sys_user (username, password, real_name, role, phone, dept) VALUES
('teacher3', '123456', '王老师', 'TEACHER', '13900139003', '电子信息学院'),
('teacher4', '123456', '李老师', 'TEACHER', '13900139004', '物理学院'),
('teacher5', '123456', '张老师', 'TEACHER', '13900139005', '经济管理学院');

-- 更多竞赛数据
INSERT IGNORE INTO competition (title, description, category, level, location, max_participants, reg_start_time, reg_end_time, start_time, end_time, status, manager_id) VALUES
('全国大学生英语竞赛', '全国大学生英语竞赛（NECCS）是高等学校大学外语教学指导委员会和高等学校大学外语教学研究会组织的全国性竞赛。', '学科竞赛', '国家级', '外语学院教学楼', 80, '2026-03-01 00:00:00', '2026-04-15 23:59:59', '2026-05-10 09:00:00', '2026-05-10 11:30:00', 4, 2),
('大学生节能减排竞赛', '全国大学生节能减排社会实践与科技竞赛，倡导绿色发展理念。', '科创竞赛', '国家级', '能源与动力工程学院', 60, '2026-04-01 00:00:00', '2026-05-30 23:59:59', '2026-06-20 08:00:00', '2026-06-22 18:00:00', 4, 2),
('校级辩论赛', '2026年春季校级辩论赛，锻炼学生思辨能力和表达能力。', '文体竞赛', '校级', '大学生活动中心', 32, '2026-03-15 00:00:00', '2026-04-01 23:59:59', '2026-04-15 14:00:00', '2026-04-20 18:00:00', 4, 2),
('ACM程序设计竞赛省赛', 'ACM国际大学生程序设计竞赛亚洲区域赛省级选拔。', '学科竞赛', '省级', '计算机学院机房', 45, '2026-05-01 00:00:00', '2026-06-15 23:59:59', '2026-07-01 09:00:00', '2026-07-01 14:00:00', 3, 2),
('大学生机械创新设计大赛', '全国大学生机械创新设计大赛校级选拔赛。', '科创竞赛', '校级', '机械工程学院实验室', 40, '2026-06-01 00:00:00', '2026-07-01 23:59:59', '2026-07-20 08:00:00', '2026-07-22 18:00:00', 2, 2);

-- 更多报名数据
INSERT IGNORE INTO registration (competition_id, user_id, status, remark) VALUES
-- 数学建模竞赛(1)更多报名
(1, 6, 1, '已通过审核'),
(1, 7, 1, '已通过审核'),
(1, 8, 0, '待审核'),
-- 程序设计大赛(2)更多报名
(2, 6, 1, '已通过审核'),
(2, 8, 1, '已通过审核'),
(2, 11, 1, '已通过审核'),
(2, 12, 0, '待审核'),
-- 互联网+大赛(3)报名
(3, 3, 1, '已通过审核'),
(3, 4, 1, '已通过审核'),
(3, 5, 1, '已通过审核'),
(3, 6, 1, '已通过审核'),
(3, 9, 1, '已通过审核'),
(3, 10, 0, '待审核'),
-- 电子设计竞赛(4)报名
(4, 5, 1, '已通过审核'),
(4, 7, 1, '已通过审核'),
(4, 12, 1, '已通过审核'),
-- 英语竞赛(6)报名
(6, 3, 1, '已通过审核'),
(6, 4, 1, '已通过审核'),
(6, 5, 1, '已通过审核'),
(6, 6, 1, '已通过审核'),
(6, 7, 1, '已通过审核'),
(6, 9, 1, '已通过审核'),
(6, 10, 1, '已通过审核'),
(6, 14, 1, '已通过审核'),
-- 节能减排竞赛(7)报名
(7, 3, 1, '已通过审核'),
(7, 5, 1, '已通过审核'),
(7, 7, 1, '已通过审核'),
(7, 8, 1, '已通过审核'),
(7, 12, 1, '已通过审核'),
-- 辩论赛(8)报名
(8, 4, 1, '已通过审核'),
(8, 6, 1, '已通过审核'),
(8, 9, 1, '已通过审核'),
(8, 10, 1, '已通过审核'),
(8, 14, 1, '已通过审核'),
(8, 15, 1, '已通过审核'),
-- ACM省赛(9)报名
(9, 3, 1, '已通过审核'),
(9, 4, 1, '已通过审核'),
(9, 8, 1, '已通过审核'),
(9, 11, 1, '已通过审核'),
(9, 15, 1, '已通过审核'),
-- 机械创新大赛(10)报名
(10, 5, 1, '已通过审核'),
(10, 7, 1, '已通过审核'),
(10, 12, 1, '已通过审核');

-- 更多成绩数据
INSERT IGNORE INTO score (competition_id, user_id, score_value, ranking, award, remark) VALUES
-- 数学建模竞赛(1)更多成绩
(1, 6, 85.00, 3, '省级二等奖', ''),
(1, 7, 78.50, 4, '省级三等奖', '首次参赛'),
-- 程序设计大赛(2)更多成绩
(2, 6, 91.00, 2, '一等奖', '解题速度最快'),
(2, 8, 82.00, 4, '二等奖', ''),
(2, 11, 76.00, 5, '三等奖', ''),
-- 英语竞赛(6)成绩
(6, 3, 96.00, 1, '特等奖', '口语表达优秀'),
(6, 4, 91.50, 2, '一等奖', ''),
(6, 5, 88.00, 3, '一等奖', ''),
(6, 6, 84.50, 4, '二等奖', ''),
(6, 7, 80.00, 5, '二等奖', ''),
(6, 9, 76.00, 6, '三等奖', ''),
(6, 10, 72.00, 7, '三等奖', ''),
(6, 14, 68.00, 8, '', '未获奖'),
-- 节能减排竞赛(7)成绩
(7, 3, 89.00, 1, '一等奖', '方案创新性强'),
(7, 5, 84.00, 2, '二等奖', ''),
(7, 7, 79.00, 3, '二等奖', ''),
(7, 8, 75.00, 4, '三等奖', ''),
(7, 12, 70.00, 5, '三等奖', ''),
-- 辩论赛(8)成绩
(8, 4, 93.00, 1, '最佳辩手', '逻辑清晰，表达流畅'),
(8, 9, 90.00, 2, '一等奖', ''),
(8, 10, 87.00, 3, '一等奖', ''),
(8, 6, 83.00, 4, '二等奖', ''),
(8, 14, 78.00, 5, '二等奖', ''),
(8, 15, 74.00, 6, '三等奖', '');

-- 更多通知数据
INSERT IGNORE INTO notification (title, content, type, target_role, target_user_id, is_read) VALUES
('英语竞赛成绩已发布', '2026年全国大学生英语竞赛成绩已发布，请参赛同学登录系统查看。', 'COMPETITION', 'STUDENT', NULL, 0),
('辩论赛获奖名单公布', '2026年春季校级辩论赛获奖名单已公布，恭喜所有获奖同学！', 'COMPETITION', 'ALL', NULL, 0),
('暑期竞赛注意事项', '暑期各类竞赛陆续开展，请参赛同学注意比赛时间和地点，提前做好准备。', 'SYSTEM', 'STUDENT', NULL, 0),
('ACM省赛赛前培训通知', 'ACM程序设计竞赛省赛赛前培训将于6月25日-28日在计算机学院机房举行，请报名参赛的同学按时参加。', 'COMPETITION', 'STUDENT', NULL, 0),
('成绩复核申请通知', '如对竞赛成绩有异议，请在成绩发布后7个工作日内向教务处提交复核申请。', 'SYSTEM', 'ALL', NULL, 0),
('机械创新大赛报名提醒', '大学生机械创新设计大赛校级选拔赛报名截止日期为7月1日，请有意参赛的同学尽快报名。', 'COMPETITION', 'STUDENT', NULL, 0),
('竞赛管理系统维护通知', '系统将于6月28日凌晨2:00-5:00进行维护升级，届时将暂停服务，请提前做好安排。', 'SYSTEM', NULL, NULL, 0),
('节能减排竞赛获奖喜报', '我校在全国大学生节能减排竞赛中荣获国家级一等奖2项、二等奖3项，特此祝贺！', 'COMPETITION', NULL, NULL, 0);
