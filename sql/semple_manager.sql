/*
 Navicat MySQL Dump SQL

 Source Server         : 新正式场
 Source Server Type    : MySQL
 Source Server Version : 80043 (8.0.43-34)
 Source Host           : 180.184.180.165:3306
 Source Schema         : semple_manager

 Target Server Type    : MySQL
 Target Server Version : 80043 (8.0.43-34)
 File Encoding         : 65001

 Date: 04/11/2026 09:30:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for account_penalty
-- ----------------------------
DROP TABLE IF EXISTS `account_penalty`;
CREATE TABLE `account_penalty`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '巨量广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '账户名称',
  `consumption_amount` decimal(13, 2) NOT NULL COMMENT '消耗金额',
  `penalty_multi` decimal(6, 2) NOT NULL COMMENT '扣罚倍数',
  `rebate_policy` decimal(6, 3) NOT NULL COMMENT '返点政策',
  `fine` decimal(13, 2) NULL DEFAULT NULL COMMENT '罚金',
  `cust_reserve_acct_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '资金账户id',
  `voucher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '凭证',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '备注',
  `approval_status` int NOT NULL DEFAULT 1 COMMENT '审批状态 1.审批中，2.已拒绝，3.已通过',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '账户扣罚' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for account_violation_details
-- ----------------------------
DROP TABLE IF EXISTS `account_violation_details`;
CREATE TABLE `account_violation_details`  (
  `id` bigint NOT NULL,
  `event_id` bigint NOT NULL COMMENT '违规单Id',
  `ad_id` bigint NOT NULL COMMENT '广告id',
  `material_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材id',
  `material_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '违规素材链接',
  `material_url_update_time` datetime NULL DEFAULT NULL COMMENT '素材url跟更新时间',
  `material_filename` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '素材文件名称',
  `illegal_type` int NOT NULL COMMENT '违规类型',
  `status` int NULL DEFAULT NULL COMMENT '申述状态',
  `reason` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '违规原因',
  `violation_evidence_img` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '违规证据截图',
  `score` int NULL DEFAULT NULL COMMENT '扣除分值',
  `push_time` datetime NULL DEFAULT NULL,
  `remarks` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `advertiser_id` bigint NOT NULL COMMENT '广告主id',
  `corporate_id` bigint NULL DEFAULT NULL,
  `agent_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE INDEX `uniq_corp_adv_event_deleted`(`corporate_id` ASC, `advertiser_id` ASC, `event_id` ASC, `deleted` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '账户违规明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for acct_type_class_info
-- ----------------------------
DROP TABLE IF EXISTS `acct_type_class_info`;
CREATE TABLE `acct_type_class_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `platform_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '平台id',
  `acct_type_class_name` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '账户分类类型名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '账户分类类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for acct_type_info
-- ----------------------------
DROP TABLE IF EXISTS `acct_type_info`;
CREATE TABLE `acct_type_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账户id',
  `acct_class_type_id` bigint NOT NULL COMMENT '账户分类类型',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `fixed_acct_id` bigint NULL DEFAULT NULL COMMENT '锚定账户',
  `fixed_acct_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '锚定账户名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '账户分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for acct_type_rule_info
-- ----------------------------
DROP TABLE IF EXISTS `acct_type_rule_info`;
CREATE TABLE `acct_type_rule_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `acct_type_id` bigint NOT NULL COMMENT '账户分类id',
  `rule_name` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '规则名称',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT 'PENDING_ACTIVATION' COMMENT '生效状态码',
  `immediate_effective_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '生效类型码',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '失效时间',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 52 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '账户分类规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ad_migrate
-- ----------------------------
DROP TABLE IF EXISTS `ad_migrate`;
CREATE TABLE `ad_migrate`  (
  `id` bigint NOT NULL,
  `re_uid` varchar(40) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `type` int NULL DEFAULT NULL,
  `ad_acct` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `message` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advances_approval
-- ----------------------------
DROP TABLE IF EXISTS `advances_approval`;
CREATE TABLE `advances_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '垫款客户',
  `effective_type` int NOT NULL DEFAULT 1 COMMENT '1.立即生效 2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '备款账户',
  `advances_type` int NOT NULL,
  `amount` decimal(11, 2) NULL DEFAULT 0.00 COMMENT '垫款金额',
  `return_time_type` int NULL DEFAULT NULL COMMENT '回款时间类型',
  `return_time` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '回款时间',
  `expected_payment_time` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '应回款时间',
  `no_advance_type` int NULL DEFAULT NULL COMMENT '非垫款时间类型 1.按月（默认）2.按周',
  `no_advance_time` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '非垫款时间',
  `files` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '附件列表',
  `cust_liaison` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '客户联系人',
  `phone_number` varchar(18) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '联系电话',
  `company_name` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '主体名称',
  `collection_type` int NOT NULL DEFAULT 1 COMMENT '1',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批编号',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态',
  `start_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `advances_status` int NULL DEFAULT NULL COMMENT '垫款状态',
  `next_task_time` datetime NULL DEFAULT NULL COMMENT '下一次任务的执行时间',
  `remark` varchar(512) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 695 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '垫款申请记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advances_delay_approval
-- ----------------------------
DROP TABLE IF EXISTS `advances_delay_approval`;
CREATE TABLE `advances_delay_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advances_id` bigint NOT NULL COMMENT '关联垫款申请记录id',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备款账户',
  `used_amount` decimal(11, 2) NOT NULL,
  `add_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '增加垫款金额',
  `delay_return_time` datetime NULL DEFAULT NULL COMMENT '延迟回款时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '应回款时间',
  `des` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '延迟原因',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批状态',
  `status` int NULL DEFAULT NULL COMMENT '1.生效中,2已失效',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '垫款延期申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advances_status_record
-- ----------------------------
DROP TABLE IF EXISTS `advances_status_record`;
CREATE TABLE `advances_status_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advances_id` bigint NOT NULL COMMENT '垫款记录id',
  `history_advances_status` int NOT NULL COMMENT '历史垫款状态',
  `new_advances_status` int NOT NULL COMMENT '新垫款状态',
  `operation_because` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '操作原因',
  `remark` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `return_time` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '应回款时间',
  `used_amount` decimal(11, 2) NOT NULL DEFAULT 0.00 COMMENT '已垫款金额',
  `return_amount` decimal(11, 2) NOT NULL DEFAULT 0.00 COMMENT '已回款金额',
  `not_return_amount` decimal(11, 2) NOT NULL DEFAULT 0.00 COMMENT '未回款金额',
  `delay_return_time` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '延迟垫款回款时间',
  `end_time` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '规则结束时间',
  `add_advances_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '增加垫款金额',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3365 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '垫款状态变更记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advertiser_acct_edit_record
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_edit_record`;
CREATE TABLE `advertiser_acct_edit_record`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `edit_content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '编辑内容',
  `edit_total` int NOT NULL DEFAULT 0 COMMENT '编辑总数',
  `status` int NOT NULL DEFAULT 1 COMMENT '任务状态 1.进行中，2已完成',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '广告账户编辑记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advertiser_acct_edit_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_edit_record_detail`;
CREATE TABLE `advertiser_acct_edit_record_detail`  (
  `id` bigint NOT NULL,
  `advertiser_acct_edit_record_id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '广告账户名称',
  `before_first_industry_id` bigint NULL DEFAULT NULL COMMENT '更新前一级分类',
  `before_second_industry_id` bigint NULL DEFAULT NULL COMMENT '更新前二级分类',
  `before_cust_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '更新前客户ID',
  `before_system_tag_id` bigint NULL DEFAULT NULL COMMENT '更新前系统标签'
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '广告账户编辑记录详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advertiser_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_info`;
CREATE TABLE `advertiser_acct_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户名称',
  `advertiser_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户主体',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `ocean_advertiser_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '巨量广告账户状态',
  `plaftorm_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '运营平台',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `distribution_mode_id` bigint NULL DEFAULT NULL COMMENT '投放形式',
  `first_industry_id` bigint NULL DEFAULT NULL COMMENT '一级分类',
  `second_industry_id` bigint NULL DEFAULT NULL COMMENT '二级分类',
  `acct_status` int NULL DEFAULT 1 COMMENT '账户状态 1，启用 2，禁用 3 已转户',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `advertiser_acct_info__advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `idx_adv_advertiser_deleted_cust`(`advertiser_id` ASC, `deleted` ASC, `cust_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2117572714321088514 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '广告账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for advertiser_acct_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_rebate_info`;
CREATE TABLE `advertiser_acct_rebate_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `adv_acct_id` bigint NOT NULL COMMENT '广告账户记录id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `advertiser_subject` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户主体',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `plaftorm_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '运营平台',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类',
  `acct_type_rule_id` bigint NULL DEFAULT NULL COMMENT '账户分类规则',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `distribution_mode_id` bigint NULL DEFAULT NULL COMMENT '投放形式',
  `industry_class_info_id` bigint NULL DEFAULT NULL COMMENT '行业分类信息id',
  `first_industry_id` bigint NULL DEFAULT NULL COMMENT '一级分类',
  `second_industry_id` bigint NULL DEFAULT NULL COMMENT '二级分类',
  `rebate_id` bigint NULL DEFAULT NULL COMMENT '返点id',
  `rebate_type_id` int NULL DEFAULT NULL COMMENT '返点类型',
  `public_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公政策',
  `public_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公后返',
  `private_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `private_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `end_time` datetime NULL DEFAULT NULL COMMENT '返点结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（返点生效时间）',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 94216 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '广告账户返点信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for advertiser_acct_rebate_info_back
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_rebate_info_back`;
CREATE TABLE `advertiser_acct_rebate_info_back`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `adv_acct_id` bigint NOT NULL COMMENT '广告账户记录id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `advertiser_subject` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户主体',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `plaftorm_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '运营平台',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类',
  `acct_type_rule_id` bigint NULL DEFAULT NULL COMMENT '账户分类规则',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `distribution_mode_id` bigint NULL DEFAULT NULL COMMENT '投放形式',
  `industry_class_info_id` bigint NULL DEFAULT NULL COMMENT '行业分类信息id',
  `first_industry_id` bigint NULL DEFAULT NULL COMMENT '一级分类',
  `second_industry_id` bigint NULL DEFAULT NULL COMMENT '二级分类',
  `rebate_id` bigint NULL DEFAULT NULL COMMENT '返点id',
  `rebate_type_id` int NULL DEFAULT NULL COMMENT '返点类型',
  `public_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公政策',
  `public_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公后返',
  `private_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `private_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `end_time` datetime NULL DEFAULT NULL COMMENT '返点结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（返点生效时间）',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34631 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '广告账户返点信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for advertiser_acct_transfer_record
-- ----------------------------
DROP TABLE IF EXISTS `advertiser_acct_transfer_record`;
CREATE TABLE `advertiser_acct_transfer_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `transfer_type` int NULL DEFAULT NULL COMMENT '转户类型1.转出 2 转入',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2044349452398809091 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '广告账户转户记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for after_point_application
-- ----------------------------
DROP TABLE IF EXISTS `after_point_application`;
CREATE TABLE `after_point_application`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `platform_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `settlement_start_day` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '结算开始日期',
  `settlement_end_day` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '结算结束日期',
  `cust_ids` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户id列表',
  `pay_account_id` bigint NULL DEFAULT NULL COMMENT '打款账户ID',
  `pay_bank_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款银行卡号',
  `pay_bank_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款账户名称',
  `total_consume` decimal(14, 2) NULL DEFAULT NULL COMMENT '合计消耗',
  `after_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '后返政策',
  `after_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '后返金额',
  `voucher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '凭证',
  `remark` varchar(2024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `payment_method` tinyint(1) NULL DEFAULT NULL COMMENT '结算方式（1：直接打款  2：存入备款）',
  `reserve_acct_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资金账户id',
  `point` decimal(14, 2) NULL DEFAULT NULL COMMENT '税点',
  `approval_code` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核编码',
  `approval_status_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核状态编码',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '后返申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for after_point_application_receive_info
-- ----------------------------
DROP TABLE IF EXISTS `after_point_application_receive_info`;
CREATE TABLE `after_point_application_receive_info`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `relation_id` bigint NULL DEFAULT NULL COMMENT '关联后返申请id',
  `receipt_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收款人',
  `bank_card_num` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收款账号',
  `opening_bank` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户银行',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '收款金额',
  `point` decimal(10, 2) NULL DEFAULT NULL COMMENT '税点',
  `invoice_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '发票',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '后返申请_收款信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for agent_approval_dialogue_message
-- ----------------------------
DROP TABLE IF EXISTS `agent_approval_dialogue_message`;
CREATE TABLE `agent_approval_dialogue_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `chat_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `sender_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `session_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `message_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `closed_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_agent_approval_dialogue_message`(`application_id` ASC, `chat_id` ASC, `sender_id` ASC, `message_id` ASC) USING BTREE,
  INDEX `idx_agent_approval_dialogue_active`(`application_id` ASC, `chat_id` ASC, `sender_id` ASC, `closed_at` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for agent_chat_memory
-- ----------------------------
DROP TABLE IF EXISTS `agent_chat_memory`;
CREATE TABLE `agent_chat_memory`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `conversation_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_agent_chat_memory_conversation_id`(`conversation_id` ASC, `id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for agent_config_info
-- ----------------------------
DROP TABLE IF EXISTS `agent_config_info`;
CREATE TABLE `agent_config_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `agent_id` bigint NOT NULL COMMENT '代理商id',
  `config_type_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '配置类型',
  `config` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '配置信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 80 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '代理商配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for agent_group_info
-- ----------------------------
DROP TABLE IF EXISTS `agent_group_info`;
CREATE TABLE `agent_group_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `message_platform_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息平台id',
  `group_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群名称',
  `group_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `client_id` int NULL DEFAULT NULL,
  `wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '绑定群企微用户id',
  `guid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '实例id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 60 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '代理商绑定的客户群信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for agent_info
-- ----------------------------
DROP TABLE IF EXISTS `agent_info`;
CREATE TABLE `agent_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商全称',
  `short_name` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '简称',
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `platform_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台',
  `respon_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台负责人',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `agent_type` int NOT NULL DEFAULT 1 COMMENT '代理商类型 1.一级代理商 2. 二级代理商',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '代理商表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for agent_reserve_acct
-- ----------------------------
DROP TABLE IF EXISTS `agent_reserve_acct`;
CREATE TABLE `agent_reserve_acct`  (
  `id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '备款账户id',
  `agent_id` bigint NOT NULL COMMENT '所属代理商',
  `name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备款账户名称',
  `reserve_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '备款账户金额',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '代理商备款账户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for agent_reserve_acct_tran_detail
-- ----------------------------
DROP TABLE IF EXISTS `agent_reserve_acct_tran_detail`;
CREATE TABLE `agent_reserve_acct_tran_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易明细id',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属备款账户id',
  `tran_type` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '交易类型 TRAN_TYPE_INIT 初始化 TRAN_TYPE_MANUAL 手动',
  `tran_no` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '交易编号',
  `total_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '备款账户即时总金额',
  `tran_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `platform_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '平台',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_tran_no`(`tran_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1235 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '代理商备款账户交易明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for agent_reserve_acct_update_record
-- ----------------------------
DROP TABLE IF EXISTS `agent_reserve_acct_update_record`;
CREATE TABLE `agent_reserve_acct_update_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `agent_id` bigint NOT NULL COMMENT '所属代理商',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属资金账户id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '金额',
  `opt_type` tinyint NULL DEFAULT NULL COMMENT '资金操作类型 1加款 2减款',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作原因',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '代理商资金账户金额更新记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for agent_reserve_update_file
-- ----------------------------
DROP TABLE IF EXISTS `agent_reserve_update_file`;
CREATE TABLE `agent_reserve_update_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `update_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新记录id',
  `file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文件url',
  `deleted` int NULL DEFAULT NULL COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 791 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '代理商资金账户金额更新文件凭证' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for apply_advertiser
-- ----------------------------
DROP TABLE IF EXISTS `apply_advertiser`;
CREATE TABLE `apply_advertiser`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `apply_id` bigint NULL DEFAULT NULL COMMENT '开户申请id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 114 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '开户申请广告账户关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for approval_match_fail_record
-- ----------------------------
DROP TABLE IF EXISTS `approval_match_fail_record`;
CREATE TABLE `approval_match_fail_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `approval_id` bigint NOT NULL COMMENT '打款审核id',
  `pay_acct_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '打款账户名称',
  `pay_acct_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '打款账户账号',
  `collect_acct_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '收款账户名称',
  `collect_acct_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '收款账号',
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '打款金额 ',
  `received_time` datetime NULL DEFAULT NULL COMMENT '到账时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户对公打款审核失败记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for approval_template
-- ----------------------------
DROP TABLE IF EXISTS `approval_template`;
CREATE TABLE `approval_template`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `platform_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `approval_type_id` bigint NOT NULL COMMENT '审批类型code',
  `template_name` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '模版名称',
  `template_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '模版id',
  `form` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '空间信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 138 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '审批模版' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for approval_type
-- ----------------------------
DROP TABLE IF EXISTS `approval_type`;
CREATE TABLE `approval_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approval_type_name` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批类型名',
  `form` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '控件信息',
  `platform_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 43 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '审批类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for contract_approval
-- ----------------------------
DROP TABLE IF EXISTS `contract_approval`;
CREATE TABLE `contract_approval`  (
  `id` bigint NOT NULL,
  `reuse_id` bigint NULL DEFAULT NULL,
  `corporate_id` int NOT NULL,
  `platform_name` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '平台名称',
  `cust_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '客户id',
  `contract_business` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '合同业务',
  `contract_form` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '纸质合同' COMMENT '合同形式',
  `company_principal` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '公司主体',
  `cust_principal` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '客户主体',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批code',
  `approval_status_code` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `contract_status` int NOT NULL DEFAULT 1 COMMENT '合同状态',
  `start_time` date NOT NULL COMMENT '合同开始时间',
  `end_time` date NOT NULL COMMENT '合同结束时间',
  `length_of_time` int NULL DEFAULT NULL COMMENT '合同时长',
  `advance_status` varchar(10) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '垫款状态',
  `file_num` int NULL DEFAULT NULL COMMENT '文件数量',
  `file_name` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `original_files` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '原始文件列表',
  `updated_files` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '修订文件列表',
  `archived_files` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '归档文件列表',
  `applicant_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '申请人',
  `applicant_time` datetime NOT NULL COMMENT '申请时间',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_contract_corp_deleted_status`(`corporate_id` ASC, `deleted` ASC, `approval_status_code` ASC, `contract_status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '合同审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for contract_association_approval
-- ----------------------------
DROP TABLE IF EXISTS `contract_association_approval`;
CREATE TABLE `contract_association_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `contract_type` int NOT NULL COMMENT '合同类型',
  `approval_status_code` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `advertiser_entity_name` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '广告主主体名称',
  `associated_entity` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '关联主体或报备主体',
  `company_principal` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '公司主体名称',
  `related_screenshot` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '相关截图',
  `contract_id` bigint NULL DEFAULT NULL COMMENT '关联合同Id',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `remark` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_contract_assoc_corp_deleted_status_entity`(`corporate_id` ASC, `deleted` ASC, `approval_status_code` ASC, `advertiser_entity_name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '合同报备/关联审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for corporate
-- ----------------------------
DROP TABLE IF EXISTS `corporate`;
CREATE TABLE `corporate`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '公司名称',
  `corporate_abbreviation` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '公司简称',
  `deleted` int NOT NULL DEFAULT 1,
  `version` int NOT NULL DEFAULT 0,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100004 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '公司表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for corporate_config
-- ----------------------------
DROP TABLE IF EXISTS `corporate_config`;
CREATE TABLE `corporate_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_config_type_id` bigint NOT NULL COMMENT '公司配置类型',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '关联公司Id',
  `config` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '配置信息',
  `deleted` int NOT NULL DEFAULT 1,
  `version` int NOT NULL DEFAULT 0,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT (now()),
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '公司配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for corporate_config_type
-- ----------------------------
DROP TABLE IF EXISTS `corporate_config_type`;
CREATE TABLE `corporate_config_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_config_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '配置名称',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '状态 1.正常 0.删除',
  `version` int NOT NULL DEFAULT 0,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT (now()),
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '公司配置类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cust_follow_up_record
-- ----------------------------
DROP TABLE IF EXISTS `cust_follow_up_record`;
CREATE TABLE `cust_follow_up_record`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `subject_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户主体',
  `attribute` tinyint(1) NULL DEFAULT NULL COMMENT '客户属性',
  `respon_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '负责人',
  `product` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户产品',
  `liaison` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `liaison_mobile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `position` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户职位',
  `industry` int NULL DEFAULT NULL COMMENT '客户行业',
  `demand` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户需求',
  `budget` decimal(10, 2) NULL DEFAULT NULL COMMENT '客户预算',
  `follow_status` tinyint(1) NULL DEFAULT NULL COMMENT '跟进阶段',
  `is_public` tinyint(1) NULL DEFAULT 1 COMMENT '是否公海池（0：是  1：否）',
  `remarks` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `corporate_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司id',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '客户跟进记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cust_follow_up_record_circulation
-- ----------------------------
DROP TABLE IF EXISTS `cust_follow_up_record_circulation`;
CREATE TABLE `cust_follow_up_record_circulation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `follow_up_id` bigint NULL DEFAULT NULL COMMENT '跟进记录ID',
  `remark` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文件',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `follow_up_id_index`(`follow_up_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '客户跟进——流转记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cust_follow_up_record_platform
-- ----------------------------
DROP TABLE IF EXISTS `cust_follow_up_record_platform`;
CREATE TABLE `cust_follow_up_record_platform`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `follow_up_id` bigint NULL DEFAULT NULL COMMENT '跟进记录ID',
  `platform_id` int NULL DEFAULT NULL COMMENT '平台ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '客户跟进记录——平台' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cust_follow_up_record_times
-- ----------------------------
DROP TABLE IF EXISTS `cust_follow_up_record_times`;
CREATE TABLE `cust_follow_up_record_times`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `follow_up_id` bigint NULL DEFAULT NULL COMMENT '跟进记录ID',
  `open_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '首次开户日期',
  `pay_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '首次充值日期',
  `cost_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '抽次消耗日期',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `follow_up_id_index`(`follow_up_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '客户跟进——时间记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_bill
-- ----------------------------
DROP TABLE IF EXISTS `customer_bill`;
CREATE TABLE `customer_bill`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'id',
  `tran_content` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易内容',
  `tran_out_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_in_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `truth_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '实付金额',
  `tran_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易编号',
  `tran_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资金账户名称',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易code',
  `platform_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '客户对账单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_group_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_group_info`;
CREATE TABLE `customer_group_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户id',
  `message_platform_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息平台id',
  `group_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群名称',
  `group_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `client_id` int NULL DEFAULT NULL,
  `wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '绑定群企微用户id',
  `guid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '实例id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1948676894958211834 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户群信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_info
-- ----------------------------
DROP TABLE IF EXISTS `customer_info`;
CREATE TABLE `customer_info`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
  `cust_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `tags` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `cust_marker` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户标识',
  `liaison` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户联系电话',
  `payment_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款类型',
  `business_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户商务',
  `respons_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户负责人',
  `medium_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户媒介',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT 'varchar',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `recipient_ids` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户Id',
  `follow_up_id` bigint NULL DEFAULT NULL COMMENT '商机ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `customer_info_id_index`(`id` DESC, `deleted` ASC) USING BTREE,
  INDEX `idx_cust_corp_deleted_id_respons`(`corporate_id` ASC, `deleted` ASC, `id` ASC, `respons_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_invoice_informatio
-- ----------------------------
DROP TABLE IF EXISTS `customer_invoice_informatio`;
CREATE TABLE `customer_invoice_informatio`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属客户',
  `invoice_title_type` int NOT NULL COMMENT '开票抬头类型 1.企业, 2个人',
  `invoice_title` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票抬头',
  `tin` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '银行卡号',
  `opening_bank` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开户行',
  `email` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票邮箱',
  `mobile` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票电话',
  `address` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '开票地址',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `invoice_title_id` bigint NULL DEFAULT NULL COMMENT '开票抬头ID（客户打款账户ID）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2230 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户开票信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_acct
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_acct`;
CREATE TABLE `customer_pay_acct`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '打款账户id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属客户',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属备款账户',
  `business_type` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
  `name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户名称',
  `bank_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '银行卡卡号',
  `bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开户行',
  `bank_code` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开户行行号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1948674963762240326 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户打款账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_acct_history_record
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_acct_history_record`;
CREATE TABLE `customer_pay_acct_history_record`  (
  `id` bigint NOT NULL,
  `customer_pay_acct_id` bigint NOT NULL,
  `history_bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '历史银行卡名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户打款账户名称历史记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_invoice_relation`;
CREATE TABLE `customer_pay_invoice_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `invoice_id` bigint NULL DEFAULT NULL COMMENT '开票记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '打款—开票记录关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_record
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_record`;
CREATE TABLE `customer_pay_record`  (
  `id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属客户id',
  `pay_acct_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '打款账户名称',
  `pay_acct_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户账号',
  `collect_acct_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '收款账户名称',
  `collect_acct_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '收款账号',
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '打款金额',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属备款账户id',
  `received_time` datetime NULL DEFAULT NULL COMMENT '到账时间',
  `serial_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '流水号',
  `approval_status` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审核状态 1 待审核，2已审核 ',
  `claim_status` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '认领状态 1 已认领，2 未认领 ',
  `record_type` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '类型 1 手动补录，2 邮件推送 ',
  `claim_time` datetime NULL DEFAULT NULL COMMENT '认领时间 ',
  `claim_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '认领人',
  `pay_screenshot` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款截图 ',
  `collect_bank_balance` decimal(14, 2) NULL DEFAULT NULL COMMENT '收款账户余额',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_name_no`(`collect_acct_name` ASC, `collect_acct_no` ASC) USING BTREE,
  INDEX `cust_id_index`(`cust_id` ASC) USING BTREE,
  INDEX `index_reserve_fund_id`(`reserve_fund_id` ASC) USING BTREE,
  INDEX `idx_pay_status_time_name`(`deleted` ASC, `claim_status` ASC, `received_time` ASC, `pay_acct_name` ASC) USING BTREE,
  INDEX `idx_cpr_collect_claim_time`(`collect_acct_no` ASC, `collect_acct_name` ASC, `claim_status` ASC, `deleted` ASC, `claim_time` DESC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户对公打款记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_record_secondary
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_record_secondary`;
CREATE TABLE `customer_pay_record_secondary`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `pay_attribute` tinyint(1) NULL DEFAULT NULL COMMENT '打款属性（1：客户打款  2：代理商打款）',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `recipient_id` bigint NULL DEFAULT NULL COMMENT '二代收款账户ID',
  `pay_acct_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pay_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '金额',
  `reserve_fund_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资金账户ID',
  `received_time` datetime NULL DEFAULT NULL COMMENT '打款时间',
  `approval_status` tinyint(1) NULL DEFAULT NULL COMMENT '审批状态 1 审批中 2 已拒绝 3 已同意',
  `pay_screenshot` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '打款截图',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批编号',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批状态',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '二代_对公打款记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_red_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_red_invoice_relation`;
CREATE TABLE `customer_pay_red_invoice_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `red_invoice_id` bigint NULL DEFAULT NULL COMMENT '红票记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '打款—红票记录关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_pay_refund_relation
-- ----------------------------
DROP TABLE IF EXISTS `customer_pay_refund_relation`;
CREATE TABLE `customer_pay_refund_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `refund_record_id` bigint NULL DEFAULT NULL COMMENT '退款记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '打款—退款记录关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_private_pay_record
-- ----------------------------
DROP TABLE IF EXISTS `customer_private_pay_record`;
CREATE TABLE `customer_private_pay_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户id',
  `pay_acct_id` bigint NULL DEFAULT NULL COMMENT '打款账户id',
  `pay_acct_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款账户名称',
  `pay_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '打款账户账号',
  `receipt_id` bigint NULL DEFAULT NULL COMMENT '收款账户id',
  `collect_acct_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户名称',
  `collect_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账号',
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '打款金额',
  `extra_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '补充金额',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '补充原因',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属备款账户id',
  `received_time` datetime NULL DEFAULT NULL COMMENT '到账时间',
  `claim_time` datetime NULL DEFAULT NULL COMMENT '认领时间 ',
  `claim_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '认领人',
  `approval_status` tinyint(1) NULL DEFAULT 1 COMMENT '审核状态 1 待审核，2已审核 ',
  `pay_screenshot` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '打款截图 ',
  `supplement_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '补充金额',
  `supplement_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '补充原因',
  `reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '驳回原因',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_cust_id`(`cust_id` ASC) USING BTREE,
  INDEX `index_reserve_fund_id`(`reserve_fund_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户对私打款记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_refund_cash_approval
-- ----------------------------
DROP TABLE IF EXISTS `customer_refund_cash_approval`;
CREATE TABLE `customer_refund_cash_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '备款账户id',
  `pay_account_id` bigint NULL DEFAULT NULL COMMENT '公司打款账号ID',
  `pay_bank_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '公司打款账号',
  `pay_bank_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '公司打款银行名称',
  `pay_opening_bank` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '公司打款开户行',
  `pay_opening_bank_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '公司打款开户行号',
  `pay_business_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款类型',
  `recipient_account_id` bigint NULL DEFAULT NULL COMMENT '收款账户ID',
  `recipient_bank_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '收款银行卡号',
  `recipient_bank_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款银行名称',
  `recipient_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `recipient_business_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '收款类型',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '退款原因',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批code',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `red_invoice_amount` decimal(10, 2) NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2117543625883127809 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户退现金申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_reserve_acct
-- ----------------------------
DROP TABLE IF EXISTS `customer_reserve_acct`;
CREATE TABLE `customer_reserve_acct`  (
  `id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '备款账户id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属客户',
  `name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备款账户名称',
  `reserve_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '备款账户金额',
  `used_advances_amount` decimal(14, 2) NOT NULL COMMENT '已垫款金额',
  `frozen_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款账户冻结金额',
  `business_type` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户备款账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_reserve_acct_tran_detail
-- ----------------------------
DROP TABLE IF EXISTS `customer_reserve_acct_tran_detail`;
CREATE TABLE `customer_reserve_acct_tran_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易明细id',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属备款账户id',
  `tran_type` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '交易类型 TRAN_TYPE_INIT 初始化 TRAN_TYPE_MANUAL 手动',
  `tran_no` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '交易编号',
  `total_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '备款账户即时总金额',
  `tran_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `reserve_balance` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款余额',
  `advances_used_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '垫款已用金额',
  `reserve_modified_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款变更金额',
  `advances_modified_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '垫款变更金额',
  `description` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '明细描述',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_tran_no`(`tran_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1949658567049126134 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户备款账户交易明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_reserve_acct_update_record
-- ----------------------------
DROP TABLE IF EXISTS `customer_reserve_acct_update_record`;
CREATE TABLE `customer_reserve_acct_update_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属资金账户id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '金额',
  `opt_type` tinyint NULL DEFAULT NULL COMMENT '资金操作类型 1加款 2减款',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作原因',
  `advertiser_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `approval_status` tinyint(1) NULL DEFAULT 1 COMMENT '审批状态 1 审批中 2 已拒绝 3 已同意',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `refuse_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '拒绝原因',
  `approval_person` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批人',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '实际金额',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '资金账户金额更新记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for customer_reserve_update_file
-- ----------------------------
DROP TABLE IF EXISTS `customer_reserve_update_file`;
CREATE TABLE `customer_reserve_update_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `update_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新记录id',
  `file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文件url',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 971 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '资金账户金额更新文件凭证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for distribution_mode
-- ----------------------------
DROP TABLE IF EXISTS `distribution_mode`;
CREATE TABLE `distribution_mode`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `acct_type_id` bigint NOT NULL COMMENT '账户分类id',
  `distribution_mode_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '投放形式名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '投放形式' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for export_task_record
-- ----------------------------
DROP TABLE IF EXISTS `export_task_record`;
CREATE TABLE `export_task_record`  (
  `id` bigint NOT NULL,
  `export_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '导出类型',
  `file_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '导出文件地址',
  `export_status` tinyint(1) NULL DEFAULT NULL COMMENT '导出状态（1：导出中 2：导出成功 3：导出失败）',
  `time_consum` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '耗时',
  `total` int NULL DEFAULT NULL COMMENT '导出记录数',
  `source_type` tinyint(1) NULL DEFAULT NULL COMMENT '来源类型（1：巨量 2：小红书）',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '导出任务记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for feishu_message_card_info
-- ----------------------------
DROP TABLE IF EXISTS `feishu_message_card_info`;
CREATE TABLE `feishu_message_card_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `feishu_message_card_type_id` bigint NOT NULL COMMENT '飞书消息卡片类型id',
  `template_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '飞书消息模版id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '飞速消息卡片信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for feishu_message_card_type
-- ----------------------------
DROP TABLE IF EXISTS `feishu_message_card_type`;
CREATE TABLE `feishu_message_card_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type_name` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '类型名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '飞书消息卡片类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_advertiser
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_advertiser`;
CREATE TABLE `hot_material_advertiser`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `acct_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户类型 ad,qianchuan,benditui',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_adv`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_agent`(`agent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 392669 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '爆款裂变广告账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_advertiser_cost_100000
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_advertiser_cost_100000`;
CREATE TABLE `hot_material_advertiser_cost_100000`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '广告账户id',
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材id',
  `material_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材名称',
  `stat_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '累计消耗',
  `click_cnt` bigint NULL DEFAULT NULL COMMENT '累计点击次数',
  `attribution_convert_cnt` bigint NULL DEFAULT NULL COMMENT '转化数',
  `attribution_conversion_rate` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '转化率',
  `ctr` decimal(14, 2) NULL DEFAULT NULL COMMENT '点击率',
  `roi` decimal(14, 2) NULL DEFAULT NULL COMMENT 'roi',
  `start_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结束时间',
  `video_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频id',
  `video_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '视频url',
  `poster_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '首针截图url',
  `file_name` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件名称',
  `format` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频格式',
  `size` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频大小',
  `duration` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频时长',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_adv`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_video_id`(`video_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 78342936 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '广告账户视频素材消耗数据' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_advertiser_cost_100001
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_advertiser_cost_100001`;
CREATE TABLE `hot_material_advertiser_cost_100001`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '广告账户id',
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材id',
  `material_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材名称',
  `stat_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '累计消耗',
  `click_cnt` bigint NULL DEFAULT NULL COMMENT '累计点击次数',
  `attribution_convert_cnt` bigint NULL DEFAULT NULL COMMENT '转化数',
  `attribution_conversion_rate` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '转化率',
  `ctr` decimal(14, 2) NULL DEFAULT NULL COMMENT '点击率',
  `roi` decimal(14, 2) NULL DEFAULT NULL COMMENT 'roi',
  `start_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结束时间',
  `video_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频id',
  `video_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '视频url',
  `poster_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '首针截图url',
  `file_name` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件名称',
  `format` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频格式',
  `size` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频大小',
  `duration` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频时长',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_adv`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_video_id`(`video_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 54035762 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '广告账户视频素材消耗数据' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_advertiser_cost_100002
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_advertiser_cost_100002`;
CREATE TABLE `hot_material_advertiser_cost_100002`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '广告账户id',
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材id',
  `material_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '素材名称',
  `stat_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '累计消耗',
  `click_cnt` bigint NULL DEFAULT NULL COMMENT '累计点击次数',
  `attribution_convert_cnt` bigint NULL DEFAULT NULL COMMENT '转化数',
  `attribution_conversion_rate` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '转化率',
  `ctr` decimal(14, 2) NULL DEFAULT NULL COMMENT '点击率',
  `roi` decimal(14, 2) NULL DEFAULT NULL COMMENT 'roi',
  `start_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结束时间',
  `video_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频id',
  `video_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '视频url',
  `poster_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '首针截图url',
  `file_name` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件名称',
  `format` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频格式',
  `size` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频大小',
  `duration` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频时长',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_adv`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_video_id`(`video_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41528008 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '广告账户视频素材消耗数据' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_advertiser_material
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_advertiser_material`;
CREATE TABLE `hot_material_advertiser_material`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 45 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '广告账户素材表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_derive_task
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_derive_task`;
CREATE TABLE `hot_material_derive_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材id',
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `material_file_name` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材文件名称',
  `strategies` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '生效策略',
  `exclude_strategies` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '禁止策略',
  `submit_status_code` bigint NULL DEFAULT NULL COMMENT '提交任务返回码',
  `submit_status_message` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '提交任务返回信息',
  `task_id` bigint NULL DEFAULT NULL COMMENT '裂变任务id',
  `task_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '0.00' COMMENT '任务状态  FAILED 任务失败 INIT 任务初始化 PART_SUCCESS 任务部分成功 PPOCESSING 任务处理中 SUCCESS 任务成功',
  `status_code` bigint NULL DEFAULT NULL COMMENT '任务状态错误码',
  `status_message` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '任务状态错误信息',
  `origin_material_id` bigint NULL DEFAULT NULL COMMENT '原爆款素材 ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 320 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '爆款裂变任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_derive_task_video
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_derive_task_video`;
CREATE TABLE `hot_material_derive_task_video`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `hot_material_derive_id` bigint NOT NULL COMMENT '爆款裂变任务id',
  `video_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '视频 ID',
  `video_url` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '预览链接',
  `poster_url` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '视频首帧截图',
  `video_size` bigint NULL DEFAULT NULL COMMENT '视频大小',
  `duration` decimal(10, 5) NULL DEFAULT NULL COMMENT '视频时长',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '视频标题',
  `strategy` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '策略 CLIP_REPLACE ,DERIVE_FROM_CHOSEN_HOT_MID,DERIVE_FROM_INDUSTRY_HOT_PATTERN,HOT_PRE_VIDEO,MIX_CUT,PRE_VIDEO_CLIP_REPLACE,ROBOT_REPLACE ',
  `strategy_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '生效策略名称',
  `strategy_description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '生效策略说明',
  `apply_times` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '策略生效的视频时间戳',
  `upload_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '上传到素材库结果',
  `upload_status_message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '上传到素材',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 912 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '爆款裂变任务视频' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for hot_material_upload_video_cost
-- ----------------------------
DROP TABLE IF EXISTS `hot_material_upload_video_cost`;
CREATE TABLE `hot_material_upload_video_cost`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `advertiser_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `acct_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户类型 ad,qianchuan,benditui',
  `material_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材id',
  `material_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '素材名称',
  `video_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '视频id',
  `video_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '视频url',
  `poster_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '首针截图url',
  `file_name` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文件名称',
  `video_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '视频类型 1，裂变视频 ，2 二创视频',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户类型id',
  `stat_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '累计消耗',
  `roi` decimal(14, 2) NULL DEFAULT 0.00 COMMENT 'roi',
  `cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '成本',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 443 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '上传素材消耗数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for industry_class_info
-- ----------------------------
DROP TABLE IF EXISTS `industry_class_info`;
CREATE TABLE `industry_class_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业分类名称',
  `acct_type_rule_id` int NOT NULL COMMENT '账户分类规则id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 229 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '行业分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for industry_class_rule_info
-- ----------------------------
DROP TABLE IF EXISTS `industry_class_rule_info`;
CREATE TABLE `industry_class_rule_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `first_industry_id` int NULL DEFAULT NULL COMMENT '一级行业id',
  `second_industry_id` bigint NULL DEFAULT NULL,
  `distribution_mode_id` bigint NULL DEFAULT NULL COMMENT '投放形式',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_industry_class_id`(`industry_class_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 91311 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '行业分类规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_approval
-- ----------------------------
DROP TABLE IF EXISTS `invoice_approval`;
CREATE TABLE `invoice_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票客户',
  `invoice_subject` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票主体',
  `invoice_type` int NOT NULL COMMENT '开票类型',
  `invoice_detail` int NULL DEFAULT NULL COMMENT '开票明细',
  `invoice_title_id` bigint NOT NULL COMMENT '客户开票信息id',
  `invoice_title` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票抬头',
  `invoice_title_type` int NOT NULL COMMENT '开票抬头类型',
  `tin` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开户账号或银行卡号',
  `opening_bank` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开户行',
  `blue_invoice_number` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `email` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票邮箱',
  `mobile` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票电话',
  `address` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '开票地址',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '开票总金额',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批编号',
  `apply_type` int NULL DEFAULT NULL COMMENT '申请类型 1先付后开，2先开后付',
  `is_relation` int NOT NULL DEFAULT 0 COMMENT '先开后付时使用，1、未关联，2、已关联 0 先付后开无需关联',
  `blue_invoice_method` int NOT NULL DEFAULT 2 COMMENT '开票方式：1私对公， 2公对公',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态code',
  `reamark` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备注',
  `payer` varchar(40) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `invoice_payment_type` int NULL DEFAULT NULL,
  `contract_id` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '关联合同id',
  `contract_remarks` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '情况说明',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2117522761791836163 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '开票申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_approval_invoice_file
-- ----------------------------
DROP TABLE IF EXISTS `invoice_approval_invoice_file`;
CREATE TABLE `invoice_approval_invoice_file`  (
  `id` bigint NOT NULL,
  `invoice_id` bigint NOT NULL,
  `file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '发票下载链接',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '开票审批管理发票文件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_approval_legal_entity_certificate
-- ----------------------------
DROP TABLE IF EXISTS `invoice_approval_legal_entity_certificate`;
CREATE TABLE `invoice_approval_legal_entity_certificate`  (
  `id` bigint NOT NULL,
  `invoice_approval_id` bigint NOT NULL,
  `certificate_url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '开票法人凭证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_approval_screenshot
-- ----------------------------
DROP TABLE IF EXISTS `invoice_approval_screenshot`;
CREATE TABLE `invoice_approval_screenshot`  (
  `id` bigint NOT NULL COMMENT 'id',
  `invoice_approval_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票申请记录id',
  `screenshot_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '截图地址',
  `feishu_file_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '飞书文件标识码',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '开票申请记录截图' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_cost
-- ----------------------------
DROP TABLE IF EXISTS `invoice_cost`;
CREATE TABLE `invoice_cost`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `remark` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '描述',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '开票费用性质' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_record
-- ----------------------------
DROP TABLE IF EXISTS `invoice_record`;
CREATE TABLE `invoice_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票客户',
  `invoice_subject` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票主体',
  `invoice_type` int NOT NULL COMMENT '开票类型',
  `invoice_detail` int NULL DEFAULT NULL COMMENT '开票明细',
  `invoice_title` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开票抬头',
  `invoice_title_type` int NOT NULL COMMENT '开票抬头类型',
  `tin` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开户账号或银行卡号',
  `opening_bank` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '开户行',
  `email` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票邮箱',
  `mobile` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开票电话',
  `address` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '开票地址',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '开票金额',
  `approval_id` bigint NULL DEFAULT NULL COMMENT '审批编号',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '开票记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for invoice_red
-- ----------------------------
DROP TABLE IF EXISTS `invoice_red`;
CREATE TABLE `invoice_red`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发票类型',
  `invoice_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发票号码',
  `buyer_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '购买方名称',
  `seller_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '销售方名称',
  `items` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '明细列表',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '发票金额（负数）',
  `issue_date` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开票日期',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '发票文件url',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整数据json',
  `relation_id` bigint NULL DEFAULT NULL COMMENT '关联id',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '红字发票表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for kuaishou_acct_apply
-- ----------------------------
DROP TABLE IF EXISTS `kuaishou_acct_apply`;
CREATE TABLE `kuaishou_acct_apply`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `approval_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批id',
  `approval_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批状态 1.',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `respons_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户负责人',
  `respons_dept_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户负责人部门',
  `medium_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户媒介',
  `agent_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商',
  `platform_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台',
  `acct_type_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类',
  `ks_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '快手id',
  `ks_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '快手绑定手机号',
  `shop_url` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '小店链接',
  `good_url` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品链接',
  `business_license` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营业执照',
  `trademark_register` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商标注册证',
  `trademark_auth_book` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商标授权书',
  `public_auth_info` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '对公认证信息',
  `cert_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `cert_positive` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '省份证正面',
  `cert_opposite` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '省份证反面',
  `legal_person_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '法人名称',
  `bank_info` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行及支行信息',
  `bank_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行账号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '快手开户申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for littleredbook_acct_apply
-- ----------------------------
DROP TABLE IF EXISTS `littleredbook_acct_apply`;
CREATE TABLE `littleredbook_acct_apply`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `approval_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批id',
  `approval_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批状态',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `respons_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户负责人',
  `respons_dept_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户负责人部门',
  `platform_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台',
  `agent_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商',
  `medium_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户媒介',
  `acct_info` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户信息',
  `acct_subject` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户主体',
  `acct_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '小红书账户名称',
  `email` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户邮件',
  `son_acct_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账号名称',
  `screenshot` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '截图',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书开户申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for message_group_info
-- ----------------------------
DROP TABLE IF EXISTS `message_group_info`;
CREATE TABLE `message_group_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `message_type_id` int NULL DEFAULT NULL COMMENT '消息类型id',
  `extend_data` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '扩展字段',
  `group_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `group_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '群消息绑定信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for message_platform
-- ----------------------------
DROP TABLE IF EXISTS `message_platform`;
CREATE TABLE `message_platform`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(10) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '类型名称',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '消息平台表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for message_type
-- ----------------------------
DROP TABLE IF EXISTS `message_type`;
CREATE TABLE `message_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `message_type_name` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '消息类型名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '消息类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_acct_apply
-- ----------------------------
DROP TABLE IF EXISTS `ocean_acct_apply`;
CREATE TABLE `ocean_acct_apply`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `approvaler` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批人',
  `approval_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批状态 1，通过 2，拒绝',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `medium_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户媒介',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `acct_subject` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户主体',
  `shop_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '店铺id',
  `shop_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '店铺名称',
  `public_validate_method` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '对公验证方式 1.给客户打款 2. 人脸识别 3.关联验证 4.一键复用 5.客户给平台打款',
  `acct_industry` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户行业',
  `put_content` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放内容',
  `legal_person_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '法人电话',
  `acct_email` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户邮件',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 143 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量开户开户申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_acct_apply_files
-- ----------------------------
DROP TABLE IF EXISTS `ocean_acct_apply_files`;
CREATE TABLE `ocean_acct_apply_files`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `apply_id` bigint NULL DEFAULT NULL COMMENT '开户申请id',
  `type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '类型，1开户资质，2行业资质',
  `file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件地址',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 102 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量开户开户关联文件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_advertiser_info
-- ----------------------------
DROP TABLE IF EXISTS `ocean_advertiser_info`;
CREATE TABLE `ocean_advertiser_info`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NOT NULL COMMENT '广告主id',
  `advertiser_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `advertiser_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `first_industry_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '一级行业名称',
  `second_industry_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '二级行业名称',
  `ad_create_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主账户创建时间',
  `bind_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主账户与代理商账户的绑定时间',
  `self_operation_tag` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户报备类型',
  `first_agent_company_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '一代代理商公司名称',
  `first_agent_company_id` bigint NULL DEFAULT NULL COMMENT '一代代理商公司ID',
  `first_agent_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '一级代理商账户名称',
  `first_agent_id` bigint NULL DEFAULT NULL COMMENT '一级代理商账户ID',
  `adv_company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主公司名称',
  `adv_company_id` bigint NULL DEFAULT NULL COMMENT '广告主公司ID',
  `customer_sale_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '直客销售名称',
  `auth_expire_date` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '对公认证过期时间  ',
  `contact_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `optimizer_id` bigint NULL DEFAULT NULL COMMENT '竞价权限负责人id',
  `optimizer_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '竞价权限负责人姓名',
  `collaborators` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `brand_optimizer_id` bigint NULL DEFAULT NULL COMMENT '品牌权限负责人id',
  `brand_optimizer_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '品牌权限负责人姓名',
  `brand_collaborators` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `sale_id` bigint NULL DEFAULT NULL,
  `sale_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量广告主信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_history
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_history`;
CREATE TABLE `ocean_consume_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NULL DEFAULT NULL,
  `agent_id` bigint NULL DEFAULT NULL,
  `advertiser_id` bigint NOT NULL,
  `advertiser_name` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '广告账户名称',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(225) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '公司名称',
  `date_str` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '日期',
  `grant_cost` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '赠款消耗',
  `not_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_och_corp_deleted_date_company`(`corporate_id` ASC, `deleted` ASC, `date_str` ASC, `company_id` ASC) USING BTREE,
  INDEX `idx_och_company_adv`(`company_id` ASC, `advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1001542 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '历史巨量消耗' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report`;
CREATE TABLE `ocean_consume_report`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-05
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-05`;
CREATE TABLE `ocean_consume_report_2025-05`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-06
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-06`;
CREATE TABLE `ocean_consume_report_2025-06`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-07
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-07`;
CREATE TABLE `ocean_consume_report_2025-07`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-08
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-08`;
CREATE TABLE `ocean_consume_report_2025-08`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-09
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-09`;
CREATE TABLE `ocean_consume_report_2025-09`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-10
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-10`;
CREATE TABLE `ocean_consume_report_2025-10`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-11
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-11`;
CREATE TABLE `ocean_consume_report_2025-11`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2025-12
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2025-12`;
CREATE TABLE `ocean_consume_report_2025-12`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-01
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-01`;
CREATE TABLE `ocean_consume_report_2026-01`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-02
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-02`;
CREATE TABLE `ocean_consume_report_2026-02`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-03
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-03`;
CREATE TABLE `ocean_consume_report_2026-03`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-04
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-04`;
CREATE TABLE `ocean_consume_report_2026-04`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-05
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-05`;
CREATE TABLE `ocean_consume_report_2026-05`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-06
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-06`;
CREATE TABLE `ocean_consume_report_2026-06`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-07
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-07`;
CREATE TABLE `ocean_consume_report_2026-07`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-08
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-08`;
CREATE TABLE `ocean_consume_report_2026-08`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-09
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-09`;
CREATE TABLE `ocean_consume_report_2026-09`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-10
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-10`;
CREATE TABLE `ocean_consume_report_2026-10`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-11
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-11`;
CREATE TABLE `ocean_consume_report_2026-11`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_consume_report_2026-12
-- ----------------------------
DROP TABLE IF EXISTS `ocean_consume_report_2026-12`;
CREATE TABLE `ocean_consume_report_2026-12`  (
  `id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户名称',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `company_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `first_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '总消耗',
  `grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠款消耗',
  `no_grant_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '非赠款消耗',
  `data_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '完整json数据',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `acct_id` bigint NULL DEFAULT NULL COMMENT '账户分类ID',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_advertiser_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_date_str`(`date_str` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for ocean_industry_info
-- ----------------------------
DROP TABLE IF EXISTS `ocean_industry_info`;
CREATE TABLE `ocean_industry_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `open_industry_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方行业id',
  `industry_name` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业名称',
  `pid` bigint NOT NULL DEFAULT 0,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 550 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量行业' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for one_stop_auth_info
-- ----------------------------
DROP TABLE IF EXISTS `one_stop_auth_info`;
CREATE TABLE `one_stop_auth_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `auth_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '授权类型',
  `auth_account` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '授权账户',
  `account_owner` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账号所属人',
  `auth_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '授权状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '一站式授权' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for pay_record_approval
-- ----------------------------
DROP TABLE IF EXISTS `pay_record_approval`;
CREATE TABLE `pay_record_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `uploader` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '上传人用户id',
  `upload_time` datetime NOT NULL COMMENT '上传时间',
  `file_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '上传文件名称',
  `received_starttime` datetime NULL DEFAULT NULL COMMENT '到账开始时间',
  `received_endtime` datetime NULL DEFAULT NULL COMMENT '到账结束时间 ',
  `match_status` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '匹配状态 1 处理中，2 已完成',
  `match_success_count` int NULL DEFAULT 0 COMMENT '匹配成功数量 ',
  `match_fail_count` int NULL DEFAULT 0 COMMENT '匹配失败数量 ',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '客户对公打款审核记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for payment_application_approval
-- ----------------------------
DROP TABLE IF EXISTS `payment_application_approval`;
CREATE TABLE `payment_application_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL,
  `cust_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `pay_account_id` bigint NOT NULL COMMENT '我司打款账户记录id',
  `pay_bank_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '打款账户号',
  `pay_bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `pay_opening_bank` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `pay_opening_bank_num` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `pay_business_type` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `recipient_account_id` bigint NOT NULL COMMENT '客户收款账户记录id',
  `recipient_bank_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `recipient_bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `recipient_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '收款名称',
  `recipient_business_type` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备款账户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `tax_point` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `actual_amount` decimal(10, 2) NULL DEFAULT NULL,
  `invoice_file` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `payment_cause` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `contract_ids` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `invoice_num` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '发票号码',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `approval_time` datetime NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '付款申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_acct_cost
-- ----------------------------
DROP TABLE IF EXISTS `performance_acct_cost`;
CREATE TABLE `performance_acct_cost`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `acct_total_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '账户总消耗',
  `acct_total_cost_yearonyear` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '账户总消耗同比',
  `acct_total_cost_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '账户总消耗环比',
  `platform_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '平台id',
  `acct_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'userid',
  `period_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '统计周期 yesterday,thisWeek,lastWeek,thisMonth,lastMonth',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计账户消耗' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_data_overview
-- ----------------------------
DROP TABLE IF EXISTS `performance_data_overview`;
CREATE TABLE `performance_data_overview`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `new_subject_count` int NULL DEFAULT 0 COMMENT '新开主体数',
  `last_period_new_subject_count` int NULL DEFAULT 0 COMMENT '上一周期新开主体数',
  `new_subject_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新开主体数环比',
  `new_acct_count` int NULL DEFAULT 0 COMMENT '新开账户数',
  `last_period_new_acct_count` int NULL DEFAULT 0 COMMENT '上一周期新开账户数',
  `new_acct_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新开账户数环比',
  `new_business_opp_count` int NULL DEFAULT 0 COMMENT '新增商机数',
  `last_period_new_business_opp_count` int NULL DEFAULT 0 COMMENT '上一周期新增商机数',
  `new_business_opp_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新增商机数环比',
  `firt_recharge_subject_count` int NULL DEFAULT 0 COMMENT '首冲主体数',
  `last_period_firt_recharge_subject_count` int NULL DEFAULT 0 COMMENT '上一周期首充主体数',
  `firt_recharge_subject_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '上一周期首充主体环比',
  `acct_total_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '账户总消耗',
  `last_period_acct_total_cost` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '上一周期账户总消耗',
  `acct_total_cost_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '账户总消耗环比',
  `platform_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '平台id',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `period_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '统计周期 ，today,yesterday,thisWeek,thisMonth',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计数据概览' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_first_recharge_subject
-- ----------------------------
DROP TABLE IF EXISTS `performance_first_recharge_subject`;
CREATE TABLE `performance_first_recharge_subject`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `firt_recharge_subject_count` int NULL DEFAULT 0 COMMENT '首充客户主体数',
  `firt_recharge_subject_count_yearonyear` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '首充客户主体同比',
  `firt_recharge_subject_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '首充客户主体环比',
  `platform_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '平台id',
  `acct_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `period_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '统计周期 ，today,yesterday,thisWeek,lastWeek,thisMonth,lastMonth',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计首充客户主体' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_new_acct
-- ----------------------------
DROP TABLE IF EXISTS `performance_new_acct`;
CREATE TABLE `performance_new_acct`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `new_acct_count` int NULL DEFAULT 0 COMMENT '新开主体数',
  `new_acct_count_yearonyear` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新开主体同比',
  `new_acct_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新开主体环比',
  `platform_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '平台id',
  `acct_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `period_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '统计周期 ，today,yesterday,thisWeek,lastWeek,thisMonth,lastMonth',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计新开账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_new_subject
-- ----------------------------
DROP TABLE IF EXISTS `performance_new_subject`;
CREATE TABLE `performance_new_subject`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `new_subject_count` int NULL DEFAULT 0 COMMENT '新开主体数',
  `new_subject_count_yearonyear` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '新开主体同比',
  `new_subject_count_monthonmonth` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '首充客户主体环比',
  `platform_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '平台id',
  `acct_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `period_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '统计周期 ，today,yesterday,thisWeek,lastWeek,thisMonth,lastMonth',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计首充客户主体' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for performance_user
-- ----------------------------
DROP TABLE IF EXISTS `performance_user`;
CREATE TABLE `performance_user`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `role` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '身份 1 商务 2 媒介',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '所属公司',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务统计人员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for platform_info
-- ----------------------------
DROP TABLE IF EXISTS `platform_info`;
CREATE TABLE `platform_info`  (
  `id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'id',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台名称',
  `order_num` int NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '营销平台表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for platform_transfer
-- ----------------------------
DROP TABLE IF EXISTS `platform_transfer`;
CREATE TABLE `platform_transfer`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `tran_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易id',
  `advertiser_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '广告账户id',
  `platform` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台',
  `platform_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台id',
  `agent` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商id',
  `account_class` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类',
  `account_class_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类id',
  `industry_class` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业分类',
  `industry_class_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业分类id',
  `system_tag` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '系统标签',
  `cust_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `reserve_fund` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备款账户',
  `pre_return_amount` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点前金额',
  `post_return_amount` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点后金额',
  `return_point` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点',
  `return_point_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '返点类型',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` varchar(90) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '1.转出，2.转入，3.充值，4.退款',
  `tran_status` varchar(90) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易状态',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '失败原因',
  `tran_voucher` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `medium_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '媒介名称',
  `medium_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '媒介ID',
  `phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '媒介手机号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '记录状态 0 不可用，1 可用',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '平台转账交易' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for platform_transfer_detail
-- ----------------------------
DROP TABLE IF EXISTS `platform_transfer_detail`;
CREATE TABLE `platform_transfer_detail`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键',
  `platform_tran_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台转账交易id',
  `tran_out_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转出或者退款关联id',
  `reserve_fund_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备款账户',
  `pre_return_amount` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点前金额',
  `post_return_amount` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点后金额',
  `return_point` decimal(24, 4) NULL DEFAULT NULL COMMENT '返点',
  `return_point_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '返点类型',
  `creater` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `updater` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '记录状态 0 不可用，1 可用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '平台转账交易明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `rebate_info`;
CREATE TABLE `rebate_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `acct_type_id` bigint NOT NULL COMMENT '账户分类id',
  `acct_type_rule_id` bigint NOT NULL COMMENT '账户分类规则',
  `industry_type_id` bigint NOT NULL COMMENT '行业分类id',
  `system_tag_id` bigint NOT NULL COMMENT '系统标签id',
  `public_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1900000000004711 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `rebate_insert_approval`;
CREATE TABLE `rebate_insert_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户id',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2915 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '新增' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_insert_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `rebate_insert_approval_detail`;
CREATE TABLE `rebate_insert_approval_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rebate_insert_approval_id` bigint NOT NULL COMMENT '新增审批id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `acct_type_id` bigint NOT NULL COMMENT '账户分类',
  `acct_type_rule_id` bigint NOT NULL COMMENT '返点新增规则',
  `industry_type_id` bigint NOT NULL COMMENT '行业分类',
  `system_tag_id` bigint NOT NULL COMMENT '系统标签',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3287 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点新增审批详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_insert_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `rebate_insert_second_approval`;
CREATE TABLE `rebate_insert_second_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `agent_id` bigint NOT NULL COMMENT '代理商id',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '新增二代返点审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_insert_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `rebate_insert_second_approval_detail`;
CREATE TABLE `rebate_insert_second_approval_detail`  (
  `id` bigint NOT NULL,
  `rebate_insert_approval_id` bigint NOT NULL COMMENT '新增审批id',
  `acct_type_id` bigint NOT NULL COMMENT '账户分类',
  `acct_type_rule_id` bigint NOT NULL COMMENT '账户分类规则',
  `industry_type_id` bigint NOT NULL COMMENT '行业分类',
  `system_tag_id` bigint NOT NULL COMMENT '系统标签',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点新增审批详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_second_info
-- ----------------------------
DROP TABLE IF EXISTS `rebate_second_info`;
CREATE TABLE `rebate_second_info`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `acct_type_id` bigint NOT NULL COMMENT '账户分类id',
  `acct_type_rule_id` bigint NOT NULL COMMENT '账户分类规则id',
  `industry_type_id` bigint NOT NULL COMMENT '行业分类id',
  `system_tag_id` bigint NOT NULL COMMENT '系统标签id',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_type
-- ----------------------------
DROP TABLE IF EXISTS `rebate_type`;
CREATE TABLE `rebate_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '返点类型名',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `rebate_update_approval`;
CREATE TABLE `rebate_update_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `update_num` int NOT NULL DEFAULT 0 COMMENT '更新返点数量',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1312 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `rebate_update_approval_detail`;
CREATE TABLE `rebate_update_approval_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rebate_update_approval_id` bigint NOT NULL COMMENT '更新返点审批id',
  `rebate_info_id` bigint NOT NULL COMMENT '更新的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1604 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_update_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `rebate_update_second_approval`;
CREATE TABLE `rebate_update_second_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NULL DEFAULT NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态',
  `update_num` int NOT NULL DEFAULT 0 COMMENT '更新返点数量',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for rebate_update_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `rebate_update_second_approval_detail`;
CREATE TABLE `rebate_update_second_approval_detail`  (
  `id` bigint NOT NULL,
  `rebate_update_approval_id` bigint NOT NULL COMMENT '更新返点审批id',
  `rebate_info_id` bigint NOT NULL COMMENT '更新的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for recipient_agent
-- ----------------------------
DROP TABLE IF EXISTS `recipient_agent`;
CREATE TABLE `recipient_agent`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `recipient_id` bigint NOT NULL COMMENT '收款账户id',
  `agent_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '代理商id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '收款账户代理商关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for recipient_content_type
-- ----------------------------
DROP TABLE IF EXISTS `recipient_content_type`;
CREATE TABLE `recipient_content_type`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(10) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '到账提醒消息类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for recipient_info
-- ----------------------------
DROP TABLE IF EXISTS `recipient_info`;
CREATE TABLE `recipient_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `receipt_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '收款账户全称',
  `account_type_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '账户类型',
  `bank_card_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '银行卡号',
  `opening_bank` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `opening_bank_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户行号',
  `opening_bank_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户行所属银行编码',
  `corporate_id` bigint NOT NULL DEFAULT 100000,
  `inbox` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收件邮箱',
  `email_password` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '邮箱密码',
  `head_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '负责人',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `com_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户对应token值',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ri_corp_deleted_bank_name`(`corporate_id` ASC, `deleted` ASC, `bank_card_num` ASC, `receipt_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1942407527505264655 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '收款信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for recipient_info_secondary
-- ----------------------------
DROP TABLE IF EXISTS `recipient_info_secondary`;
CREATE TABLE `recipient_info_secondary`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `business_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
  `receipt_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收款名称',
  `bank_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '银行卡账号',
  `bank_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开户行',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '二代_收款账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for recipient_received_notification
-- ----------------------------
DROP TABLE IF EXISTS `recipient_received_notification`;
CREATE TABLE `recipient_received_notification`  (
  `id` bigint NOT NULL,
  `recipient_info_id` bigint NOT NULL,
  `message_recipient` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `message_recipient_content_type` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '到账提醒消息类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for red_invoice_approval
-- ----------------------------
DROP TABLE IF EXISTS `red_invoice_approval`;
CREATE TABLE `red_invoice_approval`  (
  `id` bigint NOT NULL,
  `invoice_method` tinyint UNSIGNED NOT NULL COMMENT '开票方式 1.客户开票 2.我司开票',
  `amount` decimal(13, 2) NOT NULL DEFAULT 0.00 COMMENT '开票金额',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '原因',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票客户',
  `invoice_title_id` bigint NULL DEFAULT NULL COMMENT '开票抬头记录管理id',
  `invoice_title_type` tinyint NOT NULL COMMENT '开票抬头类型 1.企业 2.个人',
  `invoice_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票主体',
  `invoice_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票抬头',
  `tin` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户账号或银行卡号',
  `opening_bank` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `red_invoice_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '红票编号',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `deleted` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for red_invoice_blue_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `red_invoice_blue_invoice_relation`;
CREATE TABLE `red_invoice_blue_invoice_relation`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `red_invoice_id` bigint NOT NULL COMMENT '红票id',
  `blue_invoice_id` bigint NULL DEFAULT NULL COMMENT '蓝票id',
  `deleted` int NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 503 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票蓝票关联信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for red_invoice_voucher
-- ----------------------------
DROP TABLE IF EXISTS `red_invoice_voucher`;
CREATE TABLE `red_invoice_voucher`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `red_invoice_id` bigint NOT NULL,
  `voucher_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '凭证url',
  `deleted` int NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 224 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票凭证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for service_fees_settle
-- ----------------------------
DROP TABLE IF EXISTS `service_fees_settle`;
CREATE TABLE `service_fees_settle`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `settle_start_time` datetime NULL DEFAULT NULL COMMENT '结算开始时间',
  `settle_end_time` datetime NULL DEFAULT NULL COMMENT '结算结束时间',
  `calculate_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '计算方式 1 服务费，2 消耗+服务费',
  `cust_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `total_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '服务费总额',
  `customer_reserve_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '资金账户id',
  `approval_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批状态 PENDING_APPROVAL 审批中 REJECTED_APPROVAL 已拒绝 APPROVED_APPROVAL 已同意',
  `approval_person` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批人',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `submit_person` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '提交人',
  `submit_time` datetime NULL DEFAULT NULL COMMENT '提交时间',
  `is_draft` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '0' COMMENT '是否是草稿 0 不是  1 是',
  `add_adv_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '添加类型 1 手动添加， 2 导入',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '服务费结算' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for settle_adv_info
-- ----------------------------
DROP TABLE IF EXISTS `settle_adv_info`;
CREATE TABLE `settle_adv_info`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `settle_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '服务费结算表id',
  `record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '记录id',
  `advertiser_id` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `settle_standard` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '结算标准 1 赠款，2非赠款，3赠款+非赠款',
  `service_fees_rate` decimal(14, 2) NULL DEFAULT NULL COMMENT '服务费点数',
  `service_fees_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '服务费金额',
  `cost_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '消耗金额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '所属代理商',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT 'varchar',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '服务费结算广告账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for settle_file
-- ----------------------------
DROP TABLE IF EXISTS `settle_file`;
CREATE TABLE `settle_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `settle_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务费结算表id',
  `file_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文件地址json',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 142 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '运营结算关联文件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `open_dept_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方部门id',
  `dept_name` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '部门名称',
  `parent_dept_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '0',
  `leader_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '负责人',
  `corporate_id` bigint NOT NULL COMMENT '关联公司',
  `order_num` int NOT NULL DEFAULT 1 COMMENT '排序',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '部门表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_dict_item
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_item`;
CREATE TABLE `sys_dict_item`  (
  `dict_item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典项ID',
  `dict_type_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典类型代码',
  `dict_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典项名称',
  `dict_item_value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典项值',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `remark` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`dict_item_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 208 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_type_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
  `dict_type_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典类型名称',
  `dict_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典类型代码',
  `remark` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`dict_type_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '数据字典类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '路由地址',
  `path_key` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '地址key',
  `menu_type` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F功能）',
  `remark` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '备注',
  `perms` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '权限标识',
  `data_selection` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据权限筛选标识 respons, createby ,all',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 637 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for sys_menu_bak
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu_bak`;
CREATE TABLE `sys_menu_bak`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '路由地址',
  `path_key` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '地址key',
  `menu_type` char(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F功能）',
  `remark` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '备注',
  `perms` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '权限标识',
  `data_selection` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '数据权限筛选标识 respons, createby ,all',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 609 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for sys_modify_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_modify_log`;
CREATE TABLE `sys_modify_log`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `type` int NULL DEFAULT NULL COMMENT '类型',
  `relation_id` bigint NULL DEFAULT NULL COMMENT '关联id',
  `platform_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '营销平台',
  `before_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '修改前数据',
  `after_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '修改后数据',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '编辑日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '角色权限字符串',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `role_sort` int NULL DEFAULT NULL COMMENT '显示顺序',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 87 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '角色信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `dept_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '部门ID',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '角色和部门关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `data_scope` int NULL DEFAULT 0 COMMENT '数据范围（0 无权限 1：查看本人创建 2：查看本人及下级创建 3：查看全部人员创建）',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role_menu_data_scope
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu_data_scope`;
CREATE TABLE `sys_role_menu_data_scope`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `data_scope` int NULL DEFAULT 0 COMMENT '数据范围（0.无权限  1：查看本人创建 2：查看本人及下级创建 3：查看全部人员创建）',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `open_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方用户id',
  `user_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `gender` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'CONFIDENTIALITY',
  `avatar` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `corporate_id` bigint NOT NULL,
  `dept_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '部门id',
  `status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'EMPLOYED' COMMENT '用户状态',
  `version` int NOT NULL DEFAULT 0,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `deleted` int NULL DEFAULT 1 COMMENT '删除标志（1代表存在 0代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 201 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '用户和角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for system_tag_info
-- ----------------------------
DROP TABLE IF EXISTS `system_tag_info`;
CREATE TABLE `system_tag_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `system_tag_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '系统标签名称',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 93 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record
-- ----------------------------
DROP TABLE IF EXISTS `trans_record`;
CREATE TABLE `trans_record`  (
  `id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `trans_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_voucher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '交易凭证',
  `tran_capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `truth_Amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '实付金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_in_adv_id` bigint NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` bigint NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deduct_fund_remark` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '扣除资金备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_cust_id`(`cust_id` ASC) USING BTREE,
  INDEX `index_customer_reserve_id`(`customer_reserve_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_capital_detail
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_capital_detail`;
CREATE TABLE `trans_record_capital_detail`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `tran_in_adv_id` bigint NULL DEFAULT NULL COMMENT '转入广告账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入广告账户名称',
  `tran_out_adv_id` bigint NULL DEFAULT NULL COMMENT '转出广告账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出广告账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '广告账户转账交易资金类型记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_detail`;
CREATE TABLE `trans_record_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `system_tag_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `trans_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_out_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_tran_time`(`tran_time` ASC) USING BTREE,
  INDEX `index_adv_id`(`advertiser_id` ASC) USING BTREE,
  INDEX `index_tran_id`(`tran_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 252877 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_ocean_detail_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_ocean_detail_new_secondary`;
CREATE TABLE `trans_record_ocean_detail_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `system_tag_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `system_tag_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '行业分类ID',
  `industry_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '后返政策',
  `frozen_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '冻结金额',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `agent_rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商返点',
  `agent_rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '代理商后返',
  `agent_rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商返点类型名称',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_out_id` bigint NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` bigint NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `profit_coefficient` decimal(14, 5) NULL DEFAULT 0.00000 COMMENT '对私利润系数',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代订单详情（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_ocean_detail_secondary
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_ocean_detail_secondary`;
CREATE TABLE `trans_record_ocean_detail_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `system_tag_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `system_tag_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '行业分类ID',
  `industry_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `tran_out_id` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代订单详情' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_ocean_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_ocean_new_secondary`;
CREATE TABLE `trans_record_ocean_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_in_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代订单（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_ocean_secondary
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_ocean_secondary`;
CREATE TABLE `trans_record_ocean_secondary`  (
  `id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for trans_record_secondary
-- ----------------------------
DROP TABLE IF EXISTS `trans_record_secondary`;
CREATE TABLE `trans_record_secondary`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `platform_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '平台ID',
  `tran_type` tinyint(1) NULL DEFAULT NULL COMMENT '交易类型（1：充值  2：退款）',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户ID',
  `customer_reserve_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资金账户ID',
  `account_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户ID',
  `account_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户名称',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_type_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '返点类型',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '返后金额（充值为负，退款为正）',
  `tran_voucher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '交易凭证',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `acct_type_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类名称（巨量、快手）',
  `industry_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业分类名称（巨量、腾讯）',
  `industry_platform_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业平台名称（腾讯）',
  `system_tag_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '系统标签名称（巨量）',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '二代交易记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for transfer_capital
-- ----------------------------
DROP TABLE IF EXISTS `transfer_capital`;
CREATE TABLE `transfer_capital`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `trans_id` int NULL DEFAULT NULL COMMENT '转账交易明细id',
  `amount` decimal(24, 4) NOT NULL COMMENT '金额',
  `capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资金类型',
  `transfer_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账状态',
  `fail_reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '失败原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '记录状态 0 不可用，1 可用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '转账资金类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for transfer_total
-- ----------------------------
DROP TABLE IF EXISTS `transfer_total`;
CREATE TABLE `transfer_total`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `amount` decimal(24, 4) NOT NULL COMMENT '转账总金额',
  `biz_request_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '请求幂等id',
  `agent_id` int NULL DEFAULT NULL COMMENT '代理商id',
  `user_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户id',
  `account_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户类别 qianchaun, ad',
  `agent` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商 semple,youjiaze',
  `transfer_redis_key` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易缓存rediskey',
  `reserve_amount` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备款余额',
  `transfer_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账状态',
  `transfer_serial` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账单号',
  `transfer_create_datetime` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账完成时间',
  `transfer_finish_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账完成时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '记录状态 0 不可用，1 可用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '转账总表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for transfer_transa
-- ----------------------------
DROP TABLE IF EXISTS `transfer_transa`;
CREATE TABLE `transfer_transa`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tran_out_accountId` int NULL DEFAULT NULL COMMENT '转出Id',
  `tran_in_accountId` int NULL DEFAULT NULL COMMENT '转入id',
  `amount` decimal(24, 4) NULL DEFAULT NULL COMMENT '转账金额',
  `transfer_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转账状态',
  `trans_total_id` int NULL DEFAULT NULL COMMENT '转账交易总id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '记录状态 0 不可用，1 可用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '转账交易明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_account_violation_details
-- ----------------------------
DROP TABLE IF EXISTS `tx_account_violation_details`;
CREATE TABLE `tx_account_violation_details`  (
  `id` bigint NOT NULL,
  `corporate_id` int NULL DEFAULT NULL,
  `order_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '违规单id',
  `uid` bigint NOT NULL COMMENT '账户id',
  `company_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '公司名称',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `tid` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '违规 TID',
  `dcid` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '违规 DCID',
  `illegal_time` date NULL DEFAULT NULL COMMENT '违规日期',
  `new_illegal_obj` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '违规节点/对象',
  `action_type` int NULL DEFAULT NULL,
  `punish_ratio` int NULL DEFAULT NULL,
  `punish_money` int NULL DEFAULT NULL,
  `deduct_id` int NULL DEFAULT NULL,
  `deduct_money` int NULL DEFAULT NULL,
  `push_time` datetime NOT NULL COMMENT '处罚时间',
  `level` int NULL DEFAULT NULL,
  `reason` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `illegal_scene` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `certificate_list` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯违规账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_advertiser_acct_edit_record
-- ----------------------------
DROP TABLE IF EXISTS `tx_advertiser_acct_edit_record`;
CREATE TABLE `tx_advertiser_acct_edit_record`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `edit_content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '编辑内容',
  `edit_total` int NOT NULL DEFAULT 0 COMMENT '编辑总数',
  `status` int NOT NULL DEFAULT 1 COMMENT '任务状态 1.进行中，2已完成',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '腾讯广告账户编辑记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_advertiser_acct_edit_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_advertiser_acct_edit_record_detail`;
CREATE TABLE `tx_advertiser_acct_edit_record_detail`  (
  `id` bigint NOT NULL,
  `advertiser_acct_edit_record_id` bigint NOT NULL,
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '广告账户名称',
  `before_industry_class_id` bigint NULL DEFAULT NULL COMMENT '更新前行业分类',
  `before_cust_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '更新前客户ID'
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯广告账户编辑记录详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_advertiser_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_advertiser_acct_info`;
CREATE TABLE `tx_advertiser_acct_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属客户',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '账户名称',
  `advertiser_id` bigint NOT NULL COMMENT '账户id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类id',
  `distribution_mode` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '投放形式',
  `first_industry` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '一级分类',
  `second_industry` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '二级分类',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2116026804407599107 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '广告账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_advertiser_acct_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_advertiser_acct_rebate_info`;
CREATE TABLE `tx_advertiser_acct_rebate_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `adv_acct_id` bigint NOT NULL COMMENT '广告账户记录id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `advertiser_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `distribution_mode` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '投放形式',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '行业分类信息id',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '行业分类名称',
  `first_industry` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '一级分类',
  `second_industry` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '二级分类',
  `rebate_id` bigint NULL DEFAULT NULL COMMENT '返点id',
  `rebate_type_id` bigint NULL DEFAULT NULL COMMENT '返点类型',
  `rebate_type_desc` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '返点类型名称',
  `public_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公政策',
  `public_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公后返',
  `private_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `private_after` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对私后返',
  `end_time` datetime NULL DEFAULT NULL COMMENT '返点结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（返点生效时间）',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2116026804583759875 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯广告账户返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_illegal_complaint
-- ----------------------------
DROP TABLE IF EXISTS `tx_illegal_complaint`;
CREATE TABLE `tx_illegal_complaint`  (
  `id` bigint NOT NULL,
  `corporate_id` int NULL DEFAULT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `illegal_order_id` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '违规单id',
  `advertiser_account_id` bigint NOT NULL,
  `advertiser_name` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `action_type` int NOT NULL COMMENT '处罚动作',
  `illegal_time` datetime NOT NULL,
  `illegal_level` int NOT NULL COMMENT '违规级别',
  `illegal_reason` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '处罚原因',
  `complaint_status` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '申述状态',
  `reject_reason` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `reject_evidence_list` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯违规记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_industry_class_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_industry_class_info`;
CREATE TABLE `tx_industry_class_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '行业分类名称',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2077598293435195395 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '系统标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_info`;
CREATE TABLE `tx_rebate_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类id',
  `public_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公政策',
  `public_after` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对公后返',
  `private_policy` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对私政策',
  `private_after` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2113546126092894210 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_insert_approval`;
CREATE TABLE `tx_rebate_insert_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户id',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2113543567210938370 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '新增返点审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_insert_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_insert_approval_detail`;
CREATE TABLE `tx_rebate_insert_approval_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rebate_insert_approval_id` bigint NOT NULL COMMENT '新增审批id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2113543572076331010 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点新增审批详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_insert_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_insert_second_approval`;
CREATE TABLE `tx_rebate_insert_second_approval`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代新增返点审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_insert_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_insert_second_approval_detail`;
CREATE TABLE `tx_rebate_insert_second_approval_detail`  (
  `id` bigint NOT NULL,
  `rebate_insert_approval_id` bigint NOT NULL COMMENT '新增审批id',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点新增审批详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_second_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_second_info`;
CREATE TABLE `tx_rebate_second_info`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `industry_class_id` bigint NOT NULL COMMENT '行业分类id',
  `public_policy` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '对公政策',
  `public_after` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对公后返',
  `private_policy` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对私政策',
  `private_after` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_update_approval`;
CREATE TABLE `tx_rebate_update_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `corporate_id` bigint NULL DEFAULT NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2112799583878496258 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_update_approval_detail`;
CREATE TABLE `tx_rebate_update_approval_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rebate_update_approval_id` bigint NOT NULL COMMENT '更新返点审批id',
  `rebate_info_id` bigint NOT NULL COMMENT '更新的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2112799587649175555 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_update_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_update_second_approval`;
CREATE TABLE `tx_rebate_update_second_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NULL DEFAULT NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '二代返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_rebate_update_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_rebate_update_second_approval_detail`;
CREATE TABLE `tx_rebate_update_second_approval_detail`  (
  `id` bigint NOT NULL,
  `rebate_update_approval_id` bigint NOT NULL COMMENT '更新返点审批id',
  `rebate_info_id` bigint NOT NULL COMMENT '更新的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_trans_record
-- ----------------------------
DROP TABLE IF EXISTS `tx_trans_record`;
CREATE TABLE `tx_trans_record`  (
  `id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `trans_no` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_in_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deduct_fund_remark` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '扣除资金备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '腾讯交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_trans_record_detail`;
CREATE TABLE `tx_trans_record_detail`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '行业分类ID',
  `industry_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `trans_no` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_out_id` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '腾讯交易记录详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_trans_record_detail_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `tx_trans_record_detail_new_secondary`;
CREATE TABLE `tx_trans_record_detail_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '行业分类ID',
  `industry_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '后返政策',
  `frozen_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '冻结金额',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `agent_rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商返点',
  `agent_rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '代理商后返',
  `agent_rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商返点类型名称',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_out_id` bigint NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` bigint NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `profit_coefficient` decimal(14, 5) NULL DEFAULT 0.00000 COMMENT '对私利润系数',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '腾讯二代交易记录详情表（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_trans_record_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `tx_trans_record_new_secondary`;
CREATE TABLE `tx_trans_record_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_in_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '腾讯二代交易记录表（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_acct_info`;
CREATE TABLE `tx_wallet_acct_info`  (
  `id` bigint NOT NULL COMMENT 'id',
  `account_id` bigint NULL DEFAULT NULL COMMENT '账户id',
  `account_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL,
  `tx_industry_id` bigint NULL DEFAULT NULL COMMENT '广告主行业 id',
  `tx_industry_name` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '广告主行业',
  `associated_wallet_id` bigint NULL DEFAULT NULL COMMENT '关联钱包记录id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯钱包账户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_info`;
CREATE TABLE `tx_wallet_info`  (
  `id` bigint NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属客户',
  `wallet_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '钱包账户名称',
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '平台代理商记录id',
  `tx_agent_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '腾讯代理商名',
  `bind_advertiser_cnt` int NOT NULL DEFAULT 0 COMMENT '绑定账户数量',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '腾讯钱包信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_rebate_info`;
CREATE TABLE `tx_wallet_rebate_info`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `wallet_id` bigint NOT NULL COMMENT '钱包记录id',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_rebate_insert_approval`;
CREATE TABLE `tx_wallet_rebate_insert_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户id',
  `wallet_id` bigint NOT NULL COMMENT '所属钱包',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` int NOT NULL COMMENT '返点类型',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包新增返点审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_rebate_update_approval`;
CREATE TABLE `tx_wallet_rebate_update_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NULL DEFAULT NULL,
  `wallet_names` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_rebate_update_approval_detail`;
CREATE TABLE `tx_wallet_rebate_update_approval_detail`  (
  `id` bigint NOT NULL,
  `tx_wallet_rebate_update_approval_id` bigint NOT NULL COMMENT '更新钱包返点审批id',
  `tx_wallet_rebate_info_id` bigint NOT NULL COMMENT '更新钱包的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点更新申请详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_trans_record
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_trans_record`;
CREATE TABLE `tx_wallet_trans_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'ID',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `trans_no` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_voucher` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `truth_Amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '实付金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_in_wallet_id` bigint NULL DEFAULT NULL COMMENT '转入钱包id',
  `tran_in_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入钱包名称',
  `tran_out_wallet_id` bigint NULL DEFAULT NULL COMMENT '转出钱包id',
  `tran_out_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出钱包名称',
  `biz_request_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '发起转账请求幂等id',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包转账交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tx_wallet_trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `tx_wallet_trans_record_detail`;
CREATE TABLE `tx_wallet_trans_record_detail`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包账户id',
  `wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '钱包账户名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商名称',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `trans_no` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_out_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包转账交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for video_material_audit_file
-- ----------------------------
DROP TABLE IF EXISTS `video_material_audit_file`;
CREATE TABLE `video_material_audit_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `video_name` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '视频文件名称',
  `poster_url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '视频文件首帧地址',
  `video_id` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '视频素材id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_type_Id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `agent_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '代理商名称',
  `material_id` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '素材id',
  `video_url` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '视频预览url',
  `url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '视频文件地址',
  `uploader` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '上传人',
  `upload_time` datetime NULL DEFAULT NULL COMMENT '上传时间',
  `upload_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '上传状态code',
  `upload_status_msg` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '上传状态msg',
  `video_file_url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '视频文件地址',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '视频预审文件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for video_material_audit_task
-- ----------------------------
DROP TABLE IF EXISTS `video_material_audit_task`;
CREATE TABLE `video_material_audit_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL COMMENT '预审任务id',
  `audit_file_id` bigint NULL DEFAULT NULL COMMENT '预审id',
  `video_name` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '视频文件名称',
  `poster_url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '视频文件首帧地址',
  `video_id` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '视频素材id',
  `video_url` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '视频预览url',
  `advertiser_id` bigint NOT NULL COMMENT '账户ID',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `advertiser_subject` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账户主体',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户类型id',
  `object_id` bigint NULL DEFAULT NULL COMMENT '审核对象id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `audit_status` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT 'APPROVE 审核通过,REJECT 审核拒绝,AUDITING 审核中',
  `url` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '视频上传地址url',
  `reason_text` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审核建议文案',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '视频预审任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `wallet_acct_info`;
CREATE TABLE `wallet_acct_info`  (
  `id` bigint NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `wallet_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '钱包账户名称',
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包id',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `business_lines` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '钱包账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_ocean_advertiser_relation
-- ----------------------------
DROP TABLE IF EXISTS `wallet_ocean_advertiser_relation`;
CREATE TABLE `wallet_ocean_advertiser_relation`  (
  `id` bigint NOT NULL,
  `wallet_acct_info_id` bigint NOT NULL COMMENT '钱包账户信息id',
  `ocean_advertiser_info_id` bigint NOT NULL COMMENT '巨量广告主账户信息表id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包—广告账户关联关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `wallet_rebate_info`;
CREATE TABLE `wallet_rebate_info`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `wallet_id` bigint NOT NULL COMMENT '钱包id',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `wallet_rebate_insert_approval`;
CREATE TABLE `wallet_rebate_insert_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户id',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包新增返点审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_rebate_insert_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_rebate_insert_approval_detail`;
CREATE TABLE `wallet_rebate_insert_approval_detail`  (
  `id` bigint NOT NULL,
  `wallet_rebate_insert_approval_id` bigint NOT NULL COMMENT '新增审批id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `wallet_id` bigint NOT NULL COMMENT '所属钱包',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` bigint NOT NULL COMMENT '返点类型',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点新增审批详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `wallet_rebate_update_approval`;
CREATE TABLE `wallet_rebate_update_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NULL DEFAULT NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点更新申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_rebate_update_approval_detail`;
CREATE TABLE `wallet_rebate_update_approval_detail`  (
  `id` bigint NOT NULL,
  `wallet_rebate_update_approval_id` bigint NOT NULL COMMENT '更新钱包返点审批id',
  `wallet_rebate_info_id` bigint NOT NULL COMMENT '更新钱包的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包返点更新申请详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_second_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_acct_info`;
CREATE TABLE `wallet_second_acct_info`  (
  `id` bigint NOT NULL,
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包id',
  `wallet_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '钱包名称',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商记录id',
  `tag` tinyint(1) NULL DEFAULT NULL COMMENT '标签（1:品牌 2:白牌）',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量二代钱包' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_acct_type_relation
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_acct_type_relation`;
CREATE TABLE `wallet_second_acct_type_relation`  (
  `id` bigint NOT NULL,
  `wallet_id` bigint NULL DEFAULT NULL,
  `acct_type_id` int NULL DEFAULT NULL COMMENT '1. 巨量千川     2. 巨量广告    3. 巨量本地推',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '巨量二代钱包—账户类型' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_rebate_info`;
CREATE TABLE `wallet_second_rebate_info`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `wallet_id` bigint NOT NULL COMMENT '钱包id',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '对私后返',
  `rebate_type_id` int NOT NULL COMMENT '返点类型',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'xxxxx' COMMENT '生效状态',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除  1.正常 0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代钱包返点信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_rebate_insert_approval`;
CREATE TABLE `wallet_second_rebate_insert_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL COMMENT '公司id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户id',
  `wallet_id` bigint NOT NULL COMMENT '所属钱包',
  `effective_type` int NULL DEFAULT NULL COMMENT '1.立即生效，2.指定时间',
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `rebate_type_id` int NOT NULL COMMENT '返点类型',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包新增返点审批' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_rebate_update_approval`;
CREATE TABLE `wallet_second_rebate_update_approval`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NULL DEFAULT NULL,
  `effective_time` datetime NULL DEFAULT NULL,
  `public_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公政策',
  `public_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对公后返',
  `private_policy` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私政策',
  `private_after` decimal(5, 2) NULL DEFAULT NULL COMMENT '对私后返',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批Code,来源飞书审批',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代钱包返点更新申请' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_rebate_update_approval_detail`;
CREATE TABLE `wallet_second_rebate_update_approval_detail`  (
  `id` bigint NOT NULL,
  `wallet_rebate_update_approval_id` bigint NOT NULL COMMENT '更新钱包返点审批id',
  `wallet_rebate_info_id` bigint NOT NULL COMMENT '更新钱包的返点信息',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代钱包返点更新申请详细信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_trans_record
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_trans_record`;
CREATE TABLE `wallet_second_trans_record`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `tran_voucher` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `truth_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '实付金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包id',
  `tran_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '钱包名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代钱包转账交易记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_second_trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_second_trans_record_detail`;
CREATE TABLE `wallet_second_trans_record_detail`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包账户id',
  `wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '钱包账户名称',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商名称',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `tran_out_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '巨量二代钱包转账交易记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wallet_trans_record
-- ----------------------------
DROP TABLE IF EXISTS `wallet_trans_record`;
CREATE TABLE `wallet_trans_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'ID',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `trans_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_voucher` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `truth_Amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '实付金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_in_wallet_id` bigint NULL DEFAULT NULL COMMENT '转入钱包id',
  `tran_in_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入钱包名称',
  `tran_out_wallet_id` bigint NULL DEFAULT NULL COMMENT '转出钱包id',
  `tran_out_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出钱包名称',
  `biz_request_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '发起转账请求幂等id',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包转账交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_trans_record_capital_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_trans_record_capital_detail`;
CREATE TABLE `wallet_trans_record_capital_detail`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `tran_in_wallet_id` bigint NULL DEFAULT NULL COMMENT '转入钱包id',
  `tran_in_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入钱包名称',
  `tran_out_wallet_id` bigint NULL DEFAULT NULL COMMENT '转出钱包id',
  `tran_out_wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出钱包名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包转账交易资金类型记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wallet_trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `wallet_trans_record_detail`;
CREATE TABLE `wallet_trans_record_detail`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `wallet_id` bigint NULL DEFAULT NULL COMMENT '钱包账户id',
  `wallet_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '钱包账户名称',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商名称',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `trans_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_out_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 转账',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包转账交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for wechat_xbot
-- ----------------------------
DROP TABLE IF EXISTS `wechat_xbot`;
CREATE TABLE `wechat_xbot`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人企微userid',
  `wechat_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人名称',
  `wechat_avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人企微图像',
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'xbot名称',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'xbot ip',
  `port` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'xbot 端口',
  `callback_url` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '回调地址',
  `guid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '实例id',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `client_id` int NULL DEFAULT NULL COMMENT 'xbot id',
  `deleted` int NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '微信机器人' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wechat_xbot_change_fail_record
-- ----------------------------
DROP TABLE IF EXISTS `wechat_xbot_change_fail_record`;
CREATE TABLE `wechat_xbot_change_fail_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `xbot_id` bigint NULL DEFAULT NULL COMMENT '机器人id',
  `group_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `record_id` bigint NULL DEFAULT NULL COMMENT '记录id',
  `fail_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败类型，invite，exit',
  `deleted` int NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '微信机器人绑定成功记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wechat_xbot_change_record
-- ----------------------------
DROP TABLE IF EXISTS `wechat_xbot_change_record`;
CREATE TABLE `wechat_xbot_change_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `xbot_id` bigint NULL DEFAULT NULL COMMENT '机器人id',
  `wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人企微userid',
  `wechat_user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人企微用户名称',
  `wechat_user_avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '机器人企微用户头像',
  `new_wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '新机器人企微userid',
  `new_wechat_user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '新机器人企微用户名',
  `new_wechat_user_avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '新机器人企微用户头像',
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'xbot name',
  `success_num` int NULL DEFAULT 0 COMMENT '更换成功',
  `fail_num` int NULL DEFAULT 0 COMMENT '更换失败',
  `exec_status` int NULL DEFAULT NULL COMMENT '执行状态 1 执行中 ，2 执行失败，3 执行成功',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '微信机器人更换记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for wechat_xbot_change_success_record
-- ----------------------------
DROP TABLE IF EXISTS `wechat_xbot_change_success_record`;
CREATE TABLE `wechat_xbot_change_success_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `xbot_id` bigint NULL DEFAULT NULL COMMENT '机器人id',
  `group_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `record_id` bigint NULL DEFAULT NULL COMMENT '记录id',
  `deleted` int NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '微信机器人绑定成功记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xbot_info
-- ----------------------------
DROP TABLE IF EXISTS `xbot_info`;
CREATE TABLE `xbot_info`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'ip',
  `client_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'clientId',
  `callback_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '回调地址',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除 0：已删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'xbot机器人配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_acct_type_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_acct_type_info`;
CREATE TABLE `xhs_acct_type_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账户id',
  `virtual_seller_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商vsellerId',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1925135808625762306 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_advances_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_advances_approval`;
CREATE TABLE `xhs_advances_approval`  (
  `id` bigint NOT NULL,
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '垫款客户',
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '备款账户',
  `advances_type` int NOT NULL,
  `amount` decimal(11, 2) NULL DEFAULT 0.00 COMMENT '垫款金额',
  `return_time_type` int NULL DEFAULT NULL COMMENT '回款时间类型',
  `return_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '回款时间',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '附件列表',
  `cust_liaison` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户联系人',
  `phone_number` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '联系电话',
  `company_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '主体名称',
  `collection_type` int NOT NULL DEFAULT 1 COMMENT '回款统计类型',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批编号',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `start_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `advances_status` int NULL DEFAULT NULL COMMENT '垫款状态',
  `next_task_time` datetime NULL DEFAULT NULL COMMENT '下一次任务执行时间',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书垫款申请记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_advances_delay_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_advances_delay_approval`;
CREATE TABLE `xhs_advances_delay_approval`  (
  `id` bigint NOT NULL,
  `advances_id` bigint NOT NULL COMMENT '关联垫款申请记录id',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `used_amount` decimal(11, 2) NOT NULL,
  `add_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '增加垫款金额',
  `delay_return_time` datetime NULL DEFAULT NULL COMMENT '延迟回款时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '应回款时间',
  `des` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '延迟原因',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批状态',
  `status` int NULL DEFAULT NULL COMMENT '1.生效中,2已失效',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书垫款延期申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_advances_status_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_advances_status_record`;
CREATE TABLE `xhs_advances_status_record`  (
  `id` bigint NOT NULL,
  `advances_id` bigint NOT NULL COMMENT '垫款记录id',
  `history_advances_status` int NOT NULL COMMENT '历史垫款状态',
  `new_advances_status` int NOT NULL COMMENT '新垫款状态',
  `operation_because` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作原因',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `return_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '应回款时间',
  `used_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '已垫款金额',
  `return_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '已回款金额',
  `not_return_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '未回款金额',
  `delay_return_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '延迟垫款回款时间',
  `end_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则结束时间',
  `add_advances_amount` decimal(11, 2) NULL DEFAULT NULL COMMENT '增加垫款金额',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书垫款状态变更记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_advertiser_acct_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_advertiser_acct_info`;
CREATE TABLE `xhs_advertiser_acct_info`  (
  `id` bigint NOT NULL,
  `sub_advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '子账户名称',
  `sub_advertiser_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '子账户id',
  `campaign_account_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '投放账号id',
  `brand_advertiser` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '品牌广告主',
  `brand_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `open_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `account_industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户行业',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `open_time` datetime NOT NULL COMMENT '开户时间',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `operation_type` tinyint NULL DEFAULT NULL,
  `account_label` int NULL DEFAULT NULL COMMENT '账户标签（1=现金返，2=到达返）',
  `status` int NOT NULL DEFAULT 1 COMMENT '1.启用,2禁用',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT (now()),
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书广告账户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_advertiser_acct_info_copy1
-- ----------------------------
DROP TABLE IF EXISTS `xhs_advertiser_acct_info_copy1`;
CREATE TABLE `xhs_advertiser_acct_info_copy1`  (
  `id` bigint NOT NULL,
  `sub_advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '子账户名称',
  `sub_advertiser_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '子账户id',
  `campaign_account_id` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '投放账号id',
  `brand_advertiser` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '品牌广告主',
  `brand_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `open_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `account_industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户行业',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `open_time` datetime NOT NULL COMMENT '开户时间',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `operation_type` tinyint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT (now()),
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书广告账户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_app_config_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_app_config_info`;
CREATE TABLE `xhs_app_config_info`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `config_type_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账号类型',
  `callback_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '回调地址',
  `appid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'appid',
  `secret` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'secret',
  `virtual_seller_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商vsellerId',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除 0：已删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书应用配置信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_average_point
-- ----------------------------
DROP TABLE IF EXISTS `xhs_average_point`;
CREATE TABLE `xhs_average_point`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL,
  `data_date` date NOT NULL COMMENT '数据日期',
  `average_point` decimal(12, 2) NULL DEFAULT NULL COMMENT '每日总消耗',
  `create_time` datetime NOT NULL DEFAULT (now())
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书每日平均点位' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account`;
CREATE TABLE `xhs_balance_day_account`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-01
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-01`;
CREATE TABLE `xhs_balance_day_account_2026-01`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-02
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-02`;
CREATE TABLE `xhs_balance_day_account_2026-02`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-03
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-03`;
CREATE TABLE `xhs_balance_day_account_2026-03`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-04
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-04`;
CREATE TABLE `xhs_balance_day_account_2026-04`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-05
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-05`;
CREATE TABLE `xhs_balance_day_account_2026-05`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-06
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-06`;
CREATE TABLE `xhs_balance_day_account_2026-06`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-07
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-07`;
CREATE TABLE `xhs_balance_day_account_2026-07`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-08
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-08`;
CREATE TABLE `xhs_balance_day_account_2026-08`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-09
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-09`;
CREATE TABLE `xhs_balance_day_account_2026-09`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-10
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-10`;
CREATE TABLE `xhs_balance_day_account_2026-10`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_account_2026-11
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_account_2026-11`;
CREATE TABLE `xhs_balance_day_account_2026-11`  (
  `id` bigint NULL DEFAULT NULL COMMENT 'ID',
  `sub_advertiser_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户ID',
  `sub_advertiser_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子账户名称',
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '投放账户ID',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `index_sub_advertiser_id`(`sub_advertiser_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书账户日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_balance_day_agent
-- ----------------------------
DROP TABLE IF EXISTS `xhs_balance_day_agent`;
CREATE TABLE `xhs_balance_day_agent`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商ID',
  `agent_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '代理商名称',
  `date_str` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `balance` decimal(10, 2) NULL DEFAULT NULL COMMENT '账户余额',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书代理商日结余' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report`;
CREATE TABLE `xhs_consume_report`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-05
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-05`;
CREATE TABLE `xhs_consume_report_2025-05`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-06
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-06`;
CREATE TABLE `xhs_consume_report_2025-06`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-07
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-07`;
CREATE TABLE `xhs_consume_report_2025-07`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-08
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-08`;
CREATE TABLE `xhs_consume_report_2025-08`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-09
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-09`;
CREATE TABLE `xhs_consume_report_2025-09`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-10
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-10`;
CREATE TABLE `xhs_consume_report_2025-10`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-11
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-11`;
CREATE TABLE `xhs_consume_report_2025-11`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2025-12
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2025-12`;
CREATE TABLE `xhs_consume_report_2025-12`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-01
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-01`;
CREATE TABLE `xhs_consume_report_2026-01`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-02
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-02`;
CREATE TABLE `xhs_consume_report_2026-02`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-03
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-03`;
CREATE TABLE `xhs_consume_report_2026-03`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-04
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-04`;
CREATE TABLE `xhs_consume_report_2026-04`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-05
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-05`;
CREATE TABLE `xhs_consume_report_2026-05`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-06
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-06`;
CREATE TABLE `xhs_consume_report_2026-06`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-07
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-07`;
CREATE TABLE `xhs_consume_report_2026-07`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-08
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-08`;
CREATE TABLE `xhs_consume_report_2026-08`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-09
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-09`;
CREATE TABLE `xhs_consume_report_2026-09`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-10
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-10`;
CREATE TABLE `xhs_consume_report_2026-10`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-11
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-11`;
CREATE TABLE `xhs_consume_report_2026-11`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_consume_report_2026-12
-- ----------------------------
DROP TABLE IF EXISTS `xhs_consume_report_2026-12`;
CREATE TABLE `xhs_consume_report_2026-12`  (
  `id` bigint NOT NULL,
  `date_str` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `sub_advertiser_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `sub_advertiser_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `campaign_account_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '投放账号id',
  `open_subject` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户主体',
  `brand_user_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告主用户id',
  `fee` decimal(10, 2) NOT NULL DEFAULT 0.00,
  `corporate_id` bigint NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书消耗报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_cust_pay_setting
-- ----------------------------
DROP TABLE IF EXISTS `xhs_cust_pay_setting`;
CREATE TABLE `xhs_cust_pay_setting`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `cust_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户ID',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书用户支付配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_group_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_group_info`;
CREATE TABLE `xhs_customer_group_info`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户id',
  `message_platform_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息平台id',
  `group_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群名称',
  `group_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '群id',
  `client_id` int NULL DEFAULT NULL,
  `wechat_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '绑定群企微用户id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户群信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_info`;
CREATE TABLE `xhs_customer_info`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
  `cust_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户类型 （字典值：CUSTOMER_TYPE）',
  `liaison` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户联系电话',
  `payment_type_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款类型（字典值：CUST_PAYMENT_TYPE）',
  `business_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户商务',
  `respons_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户负责人',
  `medium_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户媒介',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商id',
  `corporate_id` bigint NULL DEFAULT NULL,
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '逻辑删除 1.正常  0.删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_invoice_informatio
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_invoice_informatio`;
CREATE TABLE `xhs_customer_invoice_informatio`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `invoice_title_type` int NOT NULL COMMENT '开票抬头类型 1.企业, 2个人',
  `invoice_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票抬头',
  `invoice_title_id` bigint NULL DEFAULT NULL COMMENT '开票抬头ID（客户打款账户ID）',
  `tin` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '银行卡号',
  `opening_bank` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票邮箱',
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票电话',
  `address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '开票地址',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 672 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户开票信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_customer_pay_acct
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_acct`;
CREATE TABLE `xhs_customer_pay_acct`  (
  `id` bigint NOT NULL COMMENT '打款账户id',
  `cust_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '所属客户',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '所属备款账户',
  `business_type` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
  `name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款账户名称',
  `bank_no` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '银行卡卡号',
  `bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开户行',
  `bank_code` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '开户行行号',
  `deleted` tinyint(1) NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书客户打款账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_pay_acct_history_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_acct_history_record`;
CREATE TABLE `xhs_customer_pay_acct_history_record`  (
  `id` bigint NOT NULL,
  `customer_pay_acct_id` bigint NOT NULL,
  `history_bank_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '历史银行卡名称',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书客户打款账户名称历史记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_pay_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_invoice_relation`;
CREATE TABLE `xhs_customer_pay_invoice_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `invoice_id` bigint NULL DEFAULT NULL COMMENT '开票记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书打款—开票记录关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_customer_pay_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_record`;
CREATE TABLE `xhs_customer_pay_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户id',
  `pay_acct_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款账户名称',
  `pay_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '打款账户账号',
  `collect_acct_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户名称',
  `collect_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账号',
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '打款金额',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属备款账户id',
  `received_time` datetime NULL DEFAULT NULL COMMENT '到账时间',
  `serial_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '流水号',
  `approval_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审核状态 1 待审核，2已审核 ',
  `claim_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '认领状态 1 已认领，2 未认领 ',
  `record_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '类型 1 手动补录，2 邮件推送 ',
  `claim_time` datetime NULL DEFAULT NULL COMMENT '认领时间 ',
  `claim_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '认领人',
  `pay_screenshot` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '打款截图 ',
  `collect_bank_balance` decimal(14, 2) NULL DEFAULT NULL COMMENT '收款账户余额',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户对公打款记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_pay_red_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_red_invoice_relation`;
CREATE TABLE `xhs_customer_pay_red_invoice_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `red_invoice_id` bigint NULL DEFAULT NULL COMMENT '红票记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书打款—红票记录关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_customer_pay_refund_relation
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_pay_refund_relation`;
CREATE TABLE `xhs_customer_pay_refund_relation`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `pay_record_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '打款记录ID',
  `refund_record_id` bigint NULL DEFAULT NULL COMMENT '退款记录ID',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '拆分明细金额',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识（1：未删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书打款—退款记录关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_customer_private_pay_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_private_pay_record`;
CREATE TABLE `xhs_customer_private_pay_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户id',
  `pay_user_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款人名称',
  `collect_acct_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户名称',
  `collect_acct_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账号',
  `pay_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '打款金额',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属备款账户id',
  `received_time` datetime NULL DEFAULT NULL COMMENT '到账时间',
  `claim_time` datetime NULL DEFAULT NULL COMMENT '认领时间 ',
  `claim_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '认领人',
  `pay_screenshot` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '打款截图 ',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户对私打款记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_refund_cash_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_refund_cash_approval`;
CREATE TABLE `xhs_customer_refund_cash_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '申请人',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `reserve_acct_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '备款账户id',
  `pay_account_id` bigint NULL DEFAULT NULL COMMENT '公司打款账号ID',
  `pay_bank_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '公司打款账号',
  `pay_bank_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '公司打款银行名称',
  `pay_opening_bank` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '公司打款开户行',
  `pay_opening_bank_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '公司打款开户行号',
  `pay_business_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '打款类型',
  `recipient_account_id` bigint NULL DEFAULT NULL COMMENT '收款账户ID',
  `recipient_bank_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款银行卡号',
  `recipient_bank_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款银行名称',
  `recipient_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `recipient_business_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '收款类型',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '退款原因',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批code',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `red_invoice_amount` decimal(10, 2) NULL DEFAULT NULL,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1945781246399324161 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户退现金申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_reserve_acct
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_reserve_acct`;
CREATE TABLE `xhs_customer_reserve_acct`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '备款账户id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户名称',
  `reserve_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '备款金额',
  `used_advances_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '已垫款金额',
  `frozen_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款账户冻结金额',
  `business_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户备款账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_reserve_acct_tran_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_reserve_acct_tran_detail`;
CREATE TABLE `xhs_customer_reserve_acct_tran_detail`  (
  `id` bigint NOT NULL COMMENT '交易明细id',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属备款账户id',
  `tran_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易类型 TRAN_TYPE_INIT 初始化 TRAN_TYPE_MANUAL 手动',
  `tran_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `total_amount` decimal(14, 2) NOT NULL COMMENT '备款账户即时总金额',
  `reserve_balance` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款余额',
  `advances_used_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '垫款已用金额',
  `reserve_modified_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '备款变更金额',
  `advances_modified_amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '垫款变更金额',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '明细描述',
  `tran_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书客户备款账户交易明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_reserve_acct_update_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_reserve_acct_update_record`;
CREATE TABLE `xhs_customer_reserve_acct_update_record`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'id',
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属客户',
  `reserve_fund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '所属资金账户id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '金额',
  `opt_type` tinyint NULL DEFAULT NULL COMMENT '资金操作类型 1加款 2减款',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作原因',
  `advertiser_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `approval_status` tinyint(1) NULL DEFAULT 1 COMMENT '审批状态 1 审批中 2 已拒绝 3 已同意',
  `approval_person` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批人',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `refuse_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '拒绝原因',
  `rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '实际金额',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书资金账户金额更新记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_customer_reserve_update_file
-- ----------------------------
DROP TABLE IF EXISTS `xhs_customer_reserve_update_file`;
CREATE TABLE `xhs_customer_reserve_update_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `update_record_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新记录id',
  `file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '文件url',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 43 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书资金账户金额更新文件凭证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_daily_consumption
-- ----------------------------
DROP TABLE IF EXISTS `xhs_daily_consumption`;
CREATE TABLE `xhs_daily_consumption`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL,
  `data_date` date NOT NULL COMMENT '数据日期',
  `fee` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT '每日总消耗',
  `create_time` datetime NOT NULL DEFAULT (now())
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书每日消耗' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_daily_consumption_subject
-- ----------------------------
DROP TABLE IF EXISTS `xhs_daily_consumption_subject`;
CREATE TABLE `xhs_daily_consumption_subject`  (
  `id` bigint NOT NULL,
  `corporate_id` bigint NOT NULL,
  `data_date` date NOT NULL COMMENT '数据时间',
  `active_subject_num` int NOT NULL DEFAULT 0 COMMENT '在投主体数',
  `daily_sales3k_active_subject_num` int NOT NULL DEFAULT 0 COMMENT '日销3k主体数',
  `daily_sales1w_active_subject_num` int NULL DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书每日消耗主体统计表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_fail_reminder_detail_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_fail_reminder_detail_info`;
CREATE TABLE `xhs_fail_reminder_detail_info`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `reminder_id` bigint NOT NULL COMMENT '不达标提醒ID',
  `trigger_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '触发时间',
  `subject_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '主体名称',
  `cust_ids` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属客户列表',
  `total_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '累计消耗',
  `average_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '日均消耗',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书_不达标提醒明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_fail_reminder_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_fail_reminder_info`;
CREATE TABLE `xhs_fail_reminder_info`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `rule_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则名称',
  `subject_names` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '主体名称列表',
  `subject_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '主体ID列表',
  `trigger_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '触发金额（单位w）',
  `reminder_time_type` tinyint(1) NULL DEFAULT NULL COMMENT '提醒时间类型（1：每月  2：第2月）',
  `reminder_days` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '提醒日期列表',
  `reminder_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '提醒时间',
  `reminder_user_types` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '提醒人员类型（1：客户负责人  2：指定指定人员）',
  `reminder_users` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '指定提醒人员列表',
  `over_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '结束时间',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司ID',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书_不达标提醒' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_group_message
-- ----------------------------
DROP TABLE IF EXISTS `xhs_group_message`;
CREATE TABLE `xhs_group_message`  (
  `id` bigint NOT NULL COMMENT 'id',
  `corporate_id` int NOT NULL COMMENT '公司id',
  `group_message_type` int NOT NULL COMMENT '消息类型',
  `passphrase` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_open` int NOT NULL DEFAULT 1 COMMENT '是否开启 1.开启 2 关闭',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '账户分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_industry_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_industry_info`;
CREATE TABLE `xhs_industry_info`  (
  `taxonomy_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '行业id',
  `taxonomy_name` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '行业名称',
  `taxonomy_level` int NOT NULL DEFAULT 0 COMMENT '行业级别',
  `parent_taxonomy_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '0' COMMENT '父级行业id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(31) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书行业信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_invoice_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_invoice_approval`;
CREATE TABLE `xhs_invoice_approval`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票客户',
  `invoice_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票主体',
  `invoice_type` int NOT NULL COMMENT '开票类型',
  `invoice_detail` int NULL DEFAULT NULL COMMENT '开票明细',
  `invoice_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票抬头',
  `invoice_title_id` bigint NOT NULL DEFAULT 0 COMMENT '开票抬头id',
  `invoice_title_type` int NOT NULL COMMENT '开票抬头类型',
  `tin` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户账号或银行卡号',
  `opening_bank` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `blue_invoice_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '蓝票编号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票邮箱',
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票电话',
  `address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '开票地址',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '开票金额',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批编号',
  `apply_type` int NOT NULL DEFAULT 1 COMMENT '申请类型 1先付后开，2先开后付',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态code',
  `reamark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1948685419277111298 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书开票申请' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_invoice_approval_invoice_file
-- ----------------------------
DROP TABLE IF EXISTS `xhs_invoice_approval_invoice_file`;
CREATE TABLE `xhs_invoice_approval_invoice_file`  (
  `id` bigint NOT NULL,
  `invoice_id` bigint NOT NULL,
  `file_url` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '发票下载链接',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书开票审批管理发票文件' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_invoice_approval_screenshot
-- ----------------------------
DROP TABLE IF EXISTS `xhs_invoice_approval_screenshot`;
CREATE TABLE `xhs_invoice_approval_screenshot`  (
  `id` bigint NOT NULL COMMENT 'id',
  `invoice_approval_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开票申请记录id',
  `screenshot_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '截图地址',
  `feishu_file_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '飞书文件标识码',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书开票申请记录截图' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_rebate_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_info`;
CREATE TABLE `xhs_rebate_info`  (
  `id` bigint NOT NULL,
  `effective_time` datetime NOT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT ' 结束时间',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '生效状态',
  `advertiser_acct_info_id` bigint NOT NULL COMMENT '小红书广告账户id',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT ' 客户id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `rebate_type` int NULL DEFAULT NULL COMMENT '返点类型',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_insert_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_insert_approval`;
CREATE TABLE `xhs_rebate_insert_approval`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `advertiser_acct_num` int NOT NULL DEFAULT 0 COMMENT '广告账户数量',
  `effective_type` int NOT NULL COMMENT '生效类型 1.立即生效 2.指定时间生效',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批code,来源飞书',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人id',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态code',
  `rebate_type` int NOT NULL,
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私后返',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书返点新增审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_insert_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_insert_approval_detail`;
CREATE TABLE `xhs_rebate_insert_approval_detail`  (
  `id` bigint NOT NULL,
  `xhs_rebate_insert_approval_id` bigint NOT NULL,
  `advertiser_acct_info_id` bigint NOT NULL COMMENT '小红书广告账户id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书返点新增审批详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_insert_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_insert_second_approval`;
CREATE TABLE `xhs_rebate_insert_second_approval`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `advertiser_acct_num` int NOT NULL DEFAULT 0 COMMENT '广告账户数量',
  `effective_type` int NOT NULL COMMENT '生效类型 1.立即生效 2.指定时间生效',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批code,来源飞书',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人id',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态code',
  `rebate_type` int NOT NULL,
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私后返',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书二代返点新增审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_insert_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_insert_second_approval_detail`;
CREATE TABLE `xhs_rebate_insert_second_approval_detail`  (
  `id` bigint NOT NULL,
  `xhs_rebate_insert_approval_id` bigint NOT NULL,
  `advertiser_acct_info_id` bigint NOT NULL COMMENT '小红书广告账户id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书二代返点新增审批详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_second_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_second_info`;
CREATE TABLE `xhs_rebate_second_info`  (
  `id` bigint NOT NULL,
  `effective_time` datetime NOT NULL COMMENT '生效时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT ' 结束时间',
  `effective_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '生效状态',
  `advertiser_acct_info_id` bigint NOT NULL COMMENT '小红书广告账户id',
  `agent_id` bigint NOT NULL COMMENT '代理商',
  `rebate_type` int NULL DEFAULT NULL COMMENT '返点类型',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公后返',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书二代返点信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_update_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_update_approval`;
CREATE TABLE `xhs_rebate_update_approval`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `advertiser_acct_num` int NOT NULL DEFAULT 0 COMMENT '广告账户数量',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `rebate_type` int NULL DEFAULT NULL,
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批code,来源飞书',
  `applicant_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '申请人id',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态code',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私后返',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书返点更新审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_update_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_update_approval_detail`;
CREATE TABLE `xhs_rebate_update_approval_detail`  (
  `id` bigint NOT NULL,
  `xhs_rebate_update_approval_id` bigint NOT NULL,
  `rebate_info_id` bigint NOT NULL COMMENT '小红书返点信息id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书返点更新审批详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_update_second_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_update_second_approval`;
CREATE TABLE `xhs_rebate_update_second_approval`  (
  `id` bigint NOT NULL,
  `agent_id` bigint NOT NULL,
  `advertiser_acct_num` int NOT NULL DEFAULT 0 COMMENT '广告账户数量',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `rebate_type` int NULL DEFAULT NULL COMMENT '返点类型',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '返点类型名称',
  `approval_code` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '审批code,来源飞书',
  `applicant_id` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '申请人id',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '审批状态code',
  `public_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对公政策',
  `private_policy` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私政策',
  `public_after` decimal(5, 2) NOT NULL DEFAULT 0.00,
  `private_after` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '对私后返',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '小红书二代返点更新审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_rebate_update_second_approval_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_rebate_update_second_approval_detail`;
CREATE TABLE `xhs_rebate_update_second_approval_detail`  (
  `id` bigint NOT NULL,
  `xhs_rebate_update_approval_id` bigint NOT NULL,
  `rebate_info_id` bigint NOT NULL COMMENT '小红书返点信息id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书二代返点更新审批详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_recipient_agent
-- ----------------------------
DROP TABLE IF EXISTS `xhs_recipient_agent`;
CREATE TABLE `xhs_recipient_agent`  (
  `id` bigint NOT NULL COMMENT 'id',
  `recipient_id` bigint NOT NULL COMMENT '收款账户id',
  `agent_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '代理商id',
  `deleted` int NOT NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1' COMMENT '更新人',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书收款账户代理商关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_recipient_info
-- ----------------------------
DROP TABLE IF EXISTS `xhs_recipient_info`;
CREATE TABLE `xhs_recipient_info`  (
  `id` bigint NOT NULL,
  `receipt_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '收款账户全称',
  `account_type_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '账户类型',
  `bank_card_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '银行卡号',
  `opening_bank` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `opening_bank_num` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户行号',
  `opening_bank_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '开户行所属银行编码',
  `inbox` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收件邮箱',
  `corporate_id` bigint NOT NULL,
  `email_password` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '邮箱密码',
  `head_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '负责人',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `com_token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收款账户对应token值',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书收款信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_red_invoice_approval
-- ----------------------------
DROP TABLE IF EXISTS `xhs_red_invoice_approval`;
CREATE TABLE `xhs_red_invoice_approval`  (
  `id` bigint NOT NULL,
  `invoice_method` tinyint UNSIGNED NOT NULL COMMENT '开票方式 1.客户开票 2.我司开票',
  `amount` decimal(13, 2) NOT NULL DEFAULT 0.00 COMMENT '开票金额',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '原因',
  `cust_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票客户',
  `invoice_title_id` bigint NULL DEFAULT NULL COMMENT '开票抬头记录管理id',
  `invoice_title_type` tinyint NOT NULL COMMENT '开票抬头类型 1.企业 2.个人',
  `invoice_subject` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票主体',
  `invoice_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开票抬头',
  `tin` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '纳税人识别号',
  `bank_num` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户账号或银行卡号',
  `opening_bank` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '开户行',
  `red_invoice_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '红票编号',
  `approval_status_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '审批状态',
  `approval_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `deleted` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票审批' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_red_invoice_blue_invoice_relation
-- ----------------------------
DROP TABLE IF EXISTS `xhs_red_invoice_blue_invoice_relation`;
CREATE TABLE `xhs_red_invoice_blue_invoice_relation`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `red_invoice_id` bigint NOT NULL COMMENT '红票id',
  `blue_invoice_id` bigint NULL DEFAULT NULL COMMENT '蓝票id',
  `deleted` int NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票蓝票关联信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_red_invoice_voucher
-- ----------------------------
DROP TABLE IF EXISTS `xhs_red_invoice_voucher`;
CREATE TABLE `xhs_red_invoice_voucher`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `red_invoice_id` bigint NOT NULL,
  `voucher_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '凭证url',
  `deleted` int NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '红票凭证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_report_dark_spot_assessment
-- ----------------------------
DROP TABLE IF EXISTS `xhs_report_dark_spot_assessment`;
CREATE TABLE `xhs_report_dark_spot_assessment`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `industry_type_id` bigint NULL DEFAULT NULL COMMENT '行业分类ID',
  `industry_type_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业分类名称',
  `industry_attribute_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行业属性名称',
  `data1` decimal(10, 2) NULL DEFAULT NULL COMMENT '双月绑定spu赛道行业竞价消耗',
  `data2` decimal(10, 2) NULL DEFAULT NULL COMMENT '双月赛道行业竞价消耗',
  `data3` decimal(10, 2) NULL DEFAULT NULL COMMENT '重点行业业绩（双月≥50万）',
  `data4` decimal(10, 2) NULL DEFAULT NULL COMMENT '其他行业业绩（双月≥30万）',
  `data5` int NULL DEFAULT NULL COMMENT '上双月且本双月总消耗均≥18万客户数',
  `data6` int NULL DEFAULT NULL COMMENT '上双月总消耗均≥18万客户数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书报表-暗点考核' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_report_import_spu_cust
-- ----------------------------
DROP TABLE IF EXISTS `xhs_report_import_spu_cust`;
CREATE TABLE `xhs_report_import_spu_cust`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `cust_subject_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户主体名称',
  `cust_subject_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户主体ID',
  `spu_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SPU ID',
  `spu_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SPU 名称',
  `primary_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '专业号一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '专业号二级行业',
  `spu_ad_revenue` decimal(10, 2) NULL DEFAULT 0.00 COMMENT 'SPU广告流水',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书报表-单spu单客户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_report_import_total_consumption
-- ----------------------------
DROP TABLE IF EXISTS `xhs_report_import_total_consumption`;
CREATE TABLE `xhs_report_import_total_consumption`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `date_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日期',
  `cust_subject_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户主体名称',
  `cust_subject_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '客户主体ID',
  `primary_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '一级行业',
  `second_industry` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '二级行业',
  `bid_opinions_cost` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '竞价&口碑通业绩消耗',
  `corporate_id` bigint NULL DEFAULT NULL COMMENT '公司id',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书报表-总消耗表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_report_industry
-- ----------------------------
DROP TABLE IF EXISTS `xhs_report_industry`;
CREATE TABLE `xhs_report_industry`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `type` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '类型名称',
  `industry_attribute` tinyint(1) NULL DEFAULT NULL COMMENT '行业属性（1:重点行业 2:其他行业）',
  `industry_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '小红书行业分类表id（只存二级行业）',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书报表-行业分类' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_report_stock_roster
-- ----------------------------
DROP TABLE IF EXISTS `xhs_report_stock_roster`;
CREATE TABLE `xhs_report_stock_roster`  (
  `id` bigint NOT NULL DEFAULT 1 COMMENT 'ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '名称',
  `month_str` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '月份',
  `subject_name` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '主体名称',
  `deleted` tinyint(1) NULL DEFAULT 1 COMMENT '记录状态 0 不可用，1 可用',
  `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '小红书报表-存量名单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for xhs_trans_record
-- ----------------------------
DROP TABLE IF EXISTS `xhs_trans_record`;
CREATE TABLE `xhs_trans_record`  (
  `id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `trans_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `tran_capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `tran_in_adv_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `deduct_fund_remark` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '扣除资金备注',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_trans_record_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_trans_record_detail`;
CREATE TABLE `xhs_trans_record_detail`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `system_tag_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `trans_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `tran_out_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `wallet_type` tinyint(1) NULL DEFAULT NULL COMMENT '钱包类型（0：现金 1：授信）',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_trans_record_detail_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `xhs_trans_record_detail_new_secondary`;
CREATE TABLE `xhs_trans_record_detail_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `advertiser_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户id',
  `advertiser_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '广告账户名称',
  `system_tag_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '系统标签',
  `system_tag_id` bigint NULL DEFAULT NULL COMMENT '系统标签',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `customer_reserve_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `industry_class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '行业分类',
  `industry_class_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `platform_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '营销平台',
  `amount` decimal(14, 2) NOT NULL DEFAULT 0.00 COMMENT '交易金额',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '后返政策',
  `frozen_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '冻结金额',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `agent_rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商返点',
  `agent_rebate_after_policy` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '代理商后返',
  `agent_rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '代理商返点类型名称',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_out_id` bigint NULL DEFAULT NULL COMMENT '关联充值id',
  `tran_id` bigint NULL DEFAULT NULL COMMENT '交易id',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `profit_coefficient` decimal(14, 5) NULL DEFAULT 0.00000 COMMENT '对私利润系数',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书二代交易记录详情表（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_trans_record_new_secondary
-- ----------------------------
DROP TABLE IF EXISTS `xhs_trans_record_new_secondary`;
CREATE TABLE `xhs_trans_record_new_secondary`  (
  `id` bigint NOT NULL,
  `cust_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '所属客户',
  `agent_id` bigint NULL DEFAULT NULL COMMENT '代理商',
  `acct_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户id',
  `tran_voucher` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易凭证',
  `tran_capital_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账资金类型,CREDIT_BIDDING 授信竞价 CREDIT_BRAND 授信品牌 CREDIT_GENERAL 授信通用 PREPAY_BIDDING 预付竞价 PREPAY_BRAND 预付品牌 PREPAY_GENERAL 预付通用',
  `acct_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户分类名称',
  `acct_type_id` bigint NULL DEFAULT NULL COMMENT '账户分类id',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `rebate_policy` decimal(14, 2) NULL DEFAULT NULL COMMENT '返点政策',
  `rebate_type_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '返点类型名称',
  `rebate_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '返点后金额',
  `remain_amount` decimal(14, 2) NULL DEFAULT 0.00 COMMENT '剩余金额',
  `customer_reserve_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备款账户id',
  `agent_rebate_amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '代理商实付金额',
  `agent_profit` decimal(14, 2) NULL DEFAULT NULL COMMENT '利润',
  `tran_in_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户id',
  `tran_in_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转入账户名称',
  `tran_out_adv_id` varchar(225) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户id',
  `tran_out_adv_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转出账户名称',
  `tran_type` int NOT NULL DEFAULT 0 COMMENT '交易类型 1 充值，2 退款 3 退款',
  `tran_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `tran_status` int NOT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `source_type` int NULL DEFAULT 1 COMMENT '交易来源 1 自动交易，2 手动补录',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '失败原因',
  `order_type` tinyint(1) NULL DEFAULT 1 COMMENT '订单类型 1:自动交易 2:手动补录',
  `change_reserve` tinyint(1) NULL DEFAULT NULL COMMENT '是否改变资金（1：改变  0：不改变）',
  `batch_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '批次id',
  `deleted` int NOT NULL DEFAULT 1,
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '1',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书二代交易记录表（新）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for xhs_trans_record_wallet_detail
-- ----------------------------
DROP TABLE IF EXISTS `xhs_trans_record_wallet_detail`;
CREATE TABLE `xhs_trans_record_wallet_detail`  (
  `id` bigint NOT NULL COMMENT 'ID',
  `record_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '记录id',
  `trans_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易编号',
  `amount` decimal(14, 2) NULL DEFAULT NULL COMMENT '交易金额',
  `wallet_type` tinyint(1) NULL DEFAULT NULL COMMENT '钱包类型（0：现金 1：授信）',
  `tran_status` int NULL DEFAULT NULL COMMENT '交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '小红书资金类型交易明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Function structure for generate_snowflake_id
-- ----------------------------
DROP FUNCTION IF EXISTS `generate_snowflake_id`;
delimiter ;;
CREATE FUNCTION `generate_snowflake_id`()
 RETURNS bigint
  READS SQL DATA 
  SQL SECURITY INVOKER
BEGIN
    DECLARE timestamp BIGINT;
    DECLARE machine_id BIGINT DEFAULT 1; -- 假设机器 ID 为 1
    DECLARE data_center_id BIGINT DEFAULT 0; -- 假设数据中心 ID 为 0
    DECLARE epoch BIGINT DEFAULT 1288834974657;
    -- 2010-01-01 00:00:00 UTC 的毫秒数

    -- 获取当前时间戳（毫秒）
    SET timestamp = FLOOR(UNIX_TIMESTAMP(NOW(3)) * 1000) - epoch;

    -- 检查当前时间戳
    IF timestamp = @last_timestamp THEN
        SET @sequence = (@sequence + 1) % 4096; -- 在同一毫秒内递增序列号
    ELSE
        SET @sequence = 0; -- 不同毫秒重置序列号
    END IF;

    SET @last_timestamp = timestamp;
    -- 存储当前时间戳

    -- 生成雪花 ID
    RETURN (timestamp << 22) | (data_center_id << 17) | (machine_id << 12) | @sequence;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
