-- 红黄牌扣罚记录表
CREATE TABLE IF NOT EXISTS `red_yellow_penalty` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `account_penalty_id` bigint NOT NULL COMMENT '关联账户扣罚记录ID',
  `cust_id` varchar(64) NOT NULL COMMENT '所属客户ID',
  `advertiser_id` bigint DEFAULT NULL COMMENT '巨量广告账户ID',
  `advertiser_name` varchar(255) DEFAULT NULL COMMENT '账户名称',
  `card_type` int NOT NULL COMMENT '红黄牌类型 1-红牌 2-黄牌 3-0.75张黄牌',
  `penalty_amount` decimal(18,2) NOT NULL COMMENT '扣罚金额',
  `cust_reserve_acct_id` varchar(64) NOT NULL COMMENT '资金账户ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `approval_status` int NOT NULL DEFAULT '1' COMMENT '审批状态 1-审批中 2-已拒绝 3-已同意',
  `deleted` int NOT NULL DEFAULT '1' COMMENT '记录状态 0-不可用 1-可用',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_account_penalty_id` (`account_penalty_id`),
  KEY `idx_cust_id` (`cust_id`),
  KEY `idx_approval_status` (`approval_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='红黄牌扣罚记录表';
