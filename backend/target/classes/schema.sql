-- ============================================
-- HR招聘管理平台 - 数据库初始化脚本
-- 数据库: db3
-- 字符集: utf8mb4
-- ============================================

-- 创建数据库
-- CREATE DATABASE IF NOT EXISTS db3 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE db3;

-- ============================================
-- 1. 部门表
-- ============================================
CREATE TABLE IF NOT EXISTS `department` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_name` varchar(100) NOT NULL COMMENT '部门名称',
  `dept_code` varchar(50) DEFAULT NULL COMMENT '部门编码',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父部门ID',
  `manager` varchar(50) DEFAULT NULL COMMENT '部门负责人',
  `manager_phone` varchar(20) DEFAULT NULL COMMENT '负责人电话',
  `description` varchar(500) DEFAULT NULL COMMENT '部门描述',
  `status` int(11) DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_dept_code` (`dept_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ============================================
-- 2. 职位表
-- ============================================
CREATE TABLE IF NOT EXISTS `position` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `position_name` varchar(100) NOT NULL COMMENT '职位名称',
  `position_code` varchar(50) DEFAULT NULL COMMENT '职位编码',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '所属部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `job_location` varchar(200) DEFAULT NULL COMMENT '工作地点',
  `job_type` varchar(50) DEFAULT 'FULL_TIME' COMMENT '工作类型 FULL_TIME全职 PART_TIME兼职 INTERN实习',
  `experience` varchar(50) DEFAULT 'UNLIMITED' COMMENT '工作经验要求',
  `education` varchar(50) DEFAULT 'UNLIMITED' COMMENT '学历要求',
  `salary_min` decimal(10,2) DEFAULT 0.00 COMMENT '薪资最低(K)',
  `salary_max` decimal(10,2) DEFAULT 0.00 COMMENT '薪资最高(K)',
  `headcount` int(11) DEFAULT 1 COMMENT '招聘人数',
  `filled_count` int(11) DEFAULT 0 COMMENT '已入职人数',
  `job_description` text COMMENT '职位描述',
  `job_requirements` text COMMENT '任职要求',
  `benefits` text COMMENT '福利待遇',
  `channel` varchar(50) DEFAULT NULL COMMENT '招聘渠道',
  `recruiter` varchar(50) DEFAULT NULL COMMENT '招聘负责人',
  `recruiter_phone` varchar(20) DEFAULT NULL COMMENT '招聘负责人电话',
  `deadline` date DEFAULT NULL COMMENT '截止日期',
  `status` varchar(20) DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE招聘中 CLOSED已关闭',
  `is_urgent` tinyint(1) DEFAULT 0 COMMENT '是否紧急招聘',
  `priority` int(11) DEFAULT 2 COMMENT '优先级 1低 2中 3高 4紧急',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_position_code` (`position_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位表';

-- ============================================
-- 3. 简历表
-- ============================================
CREATE TABLE IF NOT EXISTS `resume` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '应聘职位ID',
  `position_name` varchar(100) DEFAULT NULL COMMENT '应聘职位名称',
  `channel` varchar(50) DEFAULT 'WEBSITE' COMMENT '投递渠道',
  `name` varchar(50) NOT NULL COMMENT '候选人姓名',
  `gender` varchar(10) DEFAULT NULL COMMENT '性别 MALE男 FEMALE女',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `birthday` date DEFAULT NULL COMMENT '出生日期',
  `age` int(11) DEFAULT NULL COMMENT '年龄',
  `education` varchar(50) DEFAULT NULL COMMENT '最高学历',
  `school` varchar(100) DEFAULT NULL COMMENT '毕业院校',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `graduation_date` date DEFAULT NULL COMMENT '毕业日期',
  `work_experience` text COMMENT '工作经历',
  `current_company` varchar(100) DEFAULT NULL COMMENT '当前公司',
  `current_position` varchar(100) DEFAULT NULL COMMENT '当前职位',
  `current_salary` decimal(10,2) DEFAULT NULL COMMENT '当前薪资(K)',
  `expected_salary` varchar(100) DEFAULT NULL COMMENT '期望薪资',
  `job_intention` varchar(200) DEFAULT NULL COMMENT '求职意向',
  `resume_content` text COMMENT '简历内容',
  `resume_file_path` varchar(500) DEFAULT NULL COMMENT '简历文件路径',
  `tags` varchar(500) DEFAULT NULL COMMENT '标签JSON',
  `source` varchar(50) DEFAULT NULL COMMENT '来源',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态',
  `is_duplicate` tinyint(1) DEFAULT 0 COMMENT '是否重复简历',
  `duplicate_resume_id` bigint(20) DEFAULT NULL COMMENT '重复简历ID',
  `first_interview_date` date DEFAULT NULL COMMENT '首次面试日期',
  `last_interview_date` date DEFAULT NULL COMMENT '最后面试日期',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_position_id` (`position_id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_email` (`email`),
  KEY `idx_id_card` (`id_card`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- ============================================
-- 4. 简历标签表
-- ============================================
CREATE TABLE IF NOT EXISTS `resume_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` bigint(20) NOT NULL COMMENT '简历ID',
  `tag_name` varchar(50) NOT NULL COMMENT '标签名称',
  `tag_color` varchar(20) DEFAULT '#409EFF' COMMENT '标签颜色',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历标签表';

-- ============================================
-- 5. 筛选评估表
-- ============================================
CREATE TABLE IF NOT EXISTS `screening` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` bigint(20) NOT NULL COMMENT '简历ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '职位ID',
  `candidate_name` varchar(50) DEFAULT NULL COMMENT '候选人姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `position_name` varchar(100) DEFAULT NULL COMMENT '职位名称',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `screening_type` varchar(50) DEFAULT 'HR_SCREENING' COMMENT '筛选类型 HR初筛/技术评估/经理评估',
  `screener_name` varchar(50) DEFAULT NULL COMMENT '筛选人',
  `total_score` int(11) DEFAULT 0 COMMENT '总分',
  `grade` varchar(10) DEFAULT NULL COMMENT '级别 S/A/B/C',
  `hr_screening_passed` tinyint(1) DEFAULT NULL COMMENT 'HR筛选是否通过',
  `hr_screening_score` int(11) DEFAULT 0 COMMENT 'HR筛选评分',
  `hr_screening_comments` text COMMENT 'HR筛选评价',
  `hr_screening_time` datetime DEFAULT NULL COMMENT 'HR筛选时间',
  `technical_eval_passed` tinyint(1) DEFAULT NULL COMMENT '技术评估是否通过',
  `tech_match_score` int(11) DEFAULT 0 COMMENT '技术栈匹配评分',
  `project_score` int(11) DEFAULT 0 COMMENT '项目经验评分',
  `technical_comments` text COMMENT '技术评估评价',
  `technical_eval_time` datetime DEFAULT NULL COMMENT '技术评估时间',
  `manager_eval_passed` tinyint(1) DEFAULT NULL COMMENT '经理评估是否通过',
  `competency_score` int(11) DEFAULT 0 COMMENT '综合能力评分',
  `culture_fit_score` int(11) DEFAULT 0 COMMENT '文化匹配评分',
  `salary_negotiation_space` varchar(20) DEFAULT NULL COMMENT '薪资谈判空间',
  `salary_expectation` varchar(100) DEFAULT NULL COMMENT '薪资预期',
  `manager_comments` text COMMENT '经理评价',
  `manager_eval_time` datetime DEFAULT NULL COMMENT '经理评估时间',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态 PENDING待评估 IN_PROGRESS评估中 PASSED通过 REJECTED不通过',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_position_id` (`position_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='筛选评估表';

-- ============================================
-- 6. 面试官表
-- ============================================
CREATE TABLE IF NOT EXISTS `interviewer` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '面试官姓名',
  `gender` varchar(10) DEFAULT NULL COMMENT '性别',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `position` varchar(100) DEFAULT NULL COMMENT '职位',
  `level` varchar(50) DEFAULT NULL COMMENT '级别',
  `expertise` varchar(500) DEFAULT NULL COMMENT '专长领域',
  `interview_types` varchar(200) DEFAULT NULL COMMENT '可面试类型',
  `interview_count` int(11) DEFAULT 0 COMMENT '面试次数',
  `available` tinyint(1) DEFAULT 1 COMMENT '是否可用',
  `work_days` varchar(100) DEFAULT NULL COMMENT '工作日',
  `available_time` varchar(100) DEFAULT NULL COMMENT '可用时间段',
  `status` varchar(20) DEFAULT 'ACTIVE' COMMENT '状态',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_available` (`available`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试官表';

-- ============================================
-- 7. 面试表
-- ============================================
CREATE TABLE IF NOT EXISTS `interview` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `screening_id` bigint(20) DEFAULT NULL COMMENT '筛选评估ID',
  `resume_id` bigint(20) NOT NULL COMMENT '简历ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '职位ID',
  `candidate_name` varchar(50) DEFAULT NULL COMMENT '候选人姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `position_name` varchar(100) DEFAULT NULL COMMENT '职位名称',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `interview_round` int(11) DEFAULT 1 COMMENT '面试轮次',
  `interview_type` varchar(50) DEFAULT 'TECHNICAL' COMMENT '面试类型',
  `interviewer_id` bigint(20) DEFAULT NULL COMMENT '面试官ID',
  `interviewer_name` varchar(50) DEFAULT NULL COMMENT '面试官姓名',
  `interview_time` datetime DEFAULT NULL COMMENT '面试时间',
  `interview_location` varchar(200) DEFAULT NULL COMMENT '面试地点',
  `technical_score` int(11) DEFAULT 0 COMMENT '技术能力评分',
  `communication_score` int(11) DEFAULT 0 COMMENT '沟通能力评分',
  `logic_score` int(11) DEFAULT 0 COMMENT '逻辑思维评分',
  `comprehensive_score` int(11) DEFAULT 0 COMMENT '综合素质评分',
  `score` int(11) DEFAULT 0 COMMENT '综合评分',
  `evaluation` text COMMENT '面试评价',
  `strengths_weaknesses` text COMMENT '优缺点',
  `recommendation` varchar(100) DEFAULT NULL COMMENT '推荐建议',
  `evaluation_time` datetime DEFAULT NULL COMMENT '评价时间',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_screening_id` (`screening_id`),
  KEY `idx_interviewer_id` (`interviewer_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试表';

-- ============================================
-- 8. Offer表
-- ============================================
CREATE TABLE IF NOT EXISTS `offer` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `interview_id` bigint(20) DEFAULT NULL COMMENT '面试ID',
  `resume_id` bigint(20) NOT NULL COMMENT '简历ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '职位ID',
  `candidate_name` varchar(50) NOT NULL COMMENT '候选人姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `position_name` varchar(100) DEFAULT NULL COMMENT '职位名称',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `offer_type` varchar(50) DEFAULT 'FORMAL' COMMENT 'Offer类型',
  `salary_min` decimal(10,2) DEFAULT 0.00 COMMENT '薪资最低(K)',
  `salary_max` decimal(10,2) DEFAULT 0.00 COMMENT '薪资最高(K)',
  `probation_months` int(11) DEFAULT 3 COMMENT '试用期月数',
  `probation_salary` decimal(10,2) DEFAULT NULL COMMENT '试用期薪资(K)',
  `work_location` varchar(200) DEFAULT NULL COMMENT '工作地点',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `validity_days` int(11) DEFAULT 7 COMMENT '有效期天数',
  `benefits` text COMMENT '福利待遇',
  `offer_content` text COMMENT 'Offer内容',
  `sent_time` datetime DEFAULT NULL COMMENT '发送时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `reject_reason` varchar(500) DEFAULT NULL COMMENT '拒绝原因',
  `status` varchar(20) DEFAULT 'DRAFT' COMMENT '状态',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_interview_id` (`interview_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer表';

-- ============================================
-- 9. 入职办理表
-- ============================================
CREATE TABLE IF NOT EXISTS `onboarding` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `offer_id` bigint(20) DEFAULT NULL COMMENT 'Offer ID',
  `resume_id` bigint(20) DEFAULT NULL COMMENT '简历ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '职位ID',
  `candidate_name` varchar(50) NOT NULL COMMENT '候选人姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `position_name` varchar(100) DEFAULT NULL COMMENT '职位名称',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `onboarding_location` varchar(200) DEFAULT NULL COMMENT '入职地点',
  `total_materials` int(11) DEFAULT 0 COMMENT '材料总数',
  `collected_materials` int(11) DEFAULT 0 COMMENT '已收集材料数',
  `background_check_status` varchar(20) DEFAULT 'PENDING' COMMENT '背调状态',
  `background_check_report` text COMMENT '背调报告',
  `system_account_status` varchar(20) DEFAULT 'PENDING' COMMENT '系统账号状态',
  `system_username` varchar(50) DEFAULT NULL COMMENT '系统用户名',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态',
  `completed_time` datetime DEFAULT NULL COMMENT '完成时间',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_offer_id` (`offer_id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入职办理表';

-- ============================================
-- 10. 入职材料表
-- ============================================
CREATE TABLE IF NOT EXISTS `onboarding_material` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `onboarding_id` bigint(20) NOT NULL COMMENT '入职办理ID',
  `material_name` varchar(100) NOT NULL COMMENT '材料名称',
  `material_type` varchar(50) DEFAULT 'OTHER' COMMENT '材料类型',
  `is_required` tinyint(1) DEFAULT 1 COMMENT '是否必需',
  `collected` tinyint(1) DEFAULT 0 COMMENT '是否已收集',
  `collected_time` datetime DEFAULT NULL COMMENT '收集时间',
  `file_path` varchar(500) DEFAULT NULL COMMENT '文件路径',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_onboarding_id` (`onboarding_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入职材料表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入部门数据
INSERT IGNORE INTO `department` (`id`, `dept_name`, `dept_code`, `parent_id`, `manager`, `manager_phone`, `description`, `status`, `sort_order`) VALUES
(1, '技术部', 'TECH', 0, '张技术', '13800138001', '负责公司技术研发工作', 1, 1),
(2, '产品部', 'PROD', 0, '李产品', '13800138002', '负责产品设计和规划', 1, 2),
(3, '人力资源部', 'HR', 0, '王HR', '13800138003', '负责人力资源管理', 1, 3),
(4, '市场部', 'MARKET', 0, '赵市场', '13800138004', '负责市场推广和销售', 1, 4),
(5, '财务部', 'FINANCE', 0, '钱财务', '13800138005', '负责财务管理', 1, 5);

-- 插入面试官数据
INSERT IGNORE INTO `interviewer` (`id`, `name`, `gender`, `phone`, `email`, `dept_id`, `dept_name`, `position`, `level`, `expertise`, `interview_types`, `interview_count`, `available`, `work_days`, `available_time`, `status`) VALUES
(1, '张技术', 'MALE', '13800138001', 'zhang@example.com', 1, '技术部', '技术总监', 'P8', 'Java,Spring,微服务', 'TECHNICAL,FINAL', 10, 1, '周一至周五', '9:00-18:00', 'ACTIVE'),
(2, '李开发', 'MALE', '13800138006', 'li@example.com', 1, '技术部', '高级开发工程师', 'P6', '前端,Vue,React', 'TECHNICAL', 5, 1, '周一至周五', '9:00-18:00', 'ACTIVE'),
(3, '王HR', 'FEMALE', '13800138003', 'wang@example.com', 3, '人力资源部', 'HR经理', 'M3', '招聘,培训,薪酬', 'HR', 8, 1, '周一至周五', '9:00-18:00', 'ACTIVE'),
(4, '赵经理', 'MALE', '13800138007', 'zhao@example.com', 1, '技术部', '研发经理', 'M2', '团队管理,项目管理', 'MANAGER,FINAL', 6, 1, '周一至周五', '9:00-18:00', 'ACTIVE');

-- 插入职位数据
INSERT IGNORE INTO `position` (`id`, `position_name`, `position_code`, `dept_id`, `dept_name`, `job_location`, `job_type`, `experience`, `education`, `salary_min`, `salary_max`, `headcount`, `filled_count`, `job_description`, `job_requirements`, `benefits`, `deadline`, `status`, `is_urgent`, `priority`) VALUES
(1, '高级Java开发工程师', 'JAVA_DEV_001', 1, '技术部', '北京市朝阳区', 'FULL_TIME', '3_TO_5_YEARS', 'BACHELOR', 25.00, 40.00, 3, 0, '负责公司核心业务系统的开发和维护工作', '1. 3年以上Java开发经验\n2. 熟悉Spring Boot、MyBatis等框架\n3. 有高并发系统经验优先', '五险一金、年终奖15薪、弹性工作、年度体检', '2025-12-31', 'ACTIVE', 0, 2),
(2, '前端开发工程师', 'FE_DEV_001', 1, '技术部', '北京市朝阳区', 'FULL_TIME', '1_TO_3_YEARS', 'BACHELOR', 15.00, 25.00, 2, 0, '负责公司Web前端开发工作', '1. 1-3年前端开发经验\n2. 熟悉Vue/React框架\n3. 了解TypeScript', '五险一金、年终奖15薪、弹性工作', '2025-12-31', 'ACTIVE', 1, 4),
(3, '产品经理', 'PM_001', 2, '产品部', '北京市朝阳区', 'FULL_TIME', '3_TO_5_YEARS', 'BACHELOR', 20.00, 35.00, 2, 0, '负责产品规划和需求分析', '1. 3年以上产品经理经验\n2. 有B端产品经验优先\n3. 熟练使用Axure、XMind', '五险一金、年终奖15薪', '2025-12-31', 'ACTIVE', 0, 2),
(4, 'HR专员', 'HR_001', 3, '人力资源部', '北京市朝阳区', 'FULL_TIME', '1_TO_3_YEARS', 'BACHELOR', 8.00, 12.00, 1, 0, '负责招聘和员工关系管理', '1. 1-3年HR相关经验\n2. 熟悉招聘流程\n3. 良好的沟通能力', '五险一金、年终奖15薪', '2025-12-31', 'ACTIVE', 0, 2);

-- 插入简历数据
INSERT IGNORE INTO `resume` (`id`, `position_id`, `position_name`, `channel`, `name`, `gender`, `phone`, `email`, `age`, `education`, `school`, `major`, `work_experience`, `expected_salary`, `status`, `is_duplicate`) VALUES
(1, 1, '高级Java开发工程师', 'REFERRAL', '张三', 'MALE', '13900139001', 'zhangsan@example.com', 28, 'BACHELOR', '北京大学', '计算机科学与技术', '5年Java开发经验，曾在互联网公司担任高级开发工程师，参与过多个大型项目的架构设计和开发工作。', '30K-40K', 'PENDING', 0),
(2, 1, '高级Java开发工程师', 'WEBSITE', '李四', 'MALE', '13900139002', 'lisi@example.com', 26, 'MASTER', '清华大学', '软件工程', '3年Java开发经验，熟悉Spring Boot、微服务架构，有电商项目经验。', '25K-35K', 'PENDING', 0),
(3, 2, '前端开发工程师', 'CAMPUS', '王五', 'FEMALE', '13900139003', 'wangwu@example.com', 24, 'BACHELOR', '北京邮电大学', '软件工程', '2年前端开发经验，熟练使用Vue框架，了解TypeScript和Node.js。', '15K-20K', 'PENDING', 0),
(4, 3, '产品经理', 'HEADHUNTER', '赵六', 'MALE', '13900139004', 'zhaoliu@example.com', 30, 'BACHELOR', '中国人民大学', '市场营销', '4年产品经理经验，曾负责多个B端产品的设计和上线。', '25K-35K', 'PENDING', 0);

-- 插入筛选评估数据
INSERT IGNORE INTO `screening` (`id`, `resume_id`, `position_id`, `candidate_name`, `phone`, `position_name`, `dept_name`, `screening_type`, `screener_name`, `status`) VALUES
(1, 1, 1, '张三', '13900139001', '高级Java开发工程师', '技术部', 'HR_SCREENING', '王HR', 'PENDING'),
(2, 2, 1, '李四', '13900139002', '高级Java开发工程师', '技术部', 'HR_SCREENING', '王HR', 'PENDING');
