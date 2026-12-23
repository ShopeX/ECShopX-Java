CREATE TABLE `orders_checkout_snapshots` (
  `snapshot_id` bigint NOT NULL COMMENT '结算快照号',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `user_id` bigint NOT NULL COMMENT '会员ID',
  `scope` varchar(16) NOT NULL COMMENT 'FRONT|SHOPADMIN',
  `status` varchar(32) NOT NULL COMMENT '快照状态',
  `reserved_order_id` bigint NOT NULL COMMENT '预留正式订单号',
  `trade_id` varchar(64) DEFAULT NULL COMMENT '当前支付单号',
  `pay_type` varchar(32) DEFAULT NULL COMMENT '支付方式',
  `total_fee` int NOT NULL DEFAULT 0 COMMENT '应付金额分',
  `expire_at` bigint NOT NULL DEFAULT 0 COMMENT '支付等待截止Unix秒',
  `params_json` mediumtext COMMENT '提交参数JSON',
  `order_data_json` mediumtext COMMENT '计价结果JSON',
  `created_at` bigint NOT NULL COMMENT '创建Unix秒',
  `updated_at` bigint NOT NULL COMMENT '更新Unix秒',
  PRIMARY KEY (`snapshot_id`),
  KEY `idx_checkout_user_scope` (`company_id`,`user_id`,`scope`,`status`),
  KEY `idx_checkout_trade` (`trade_id`),
  KEY `idx_checkout_expire` (`status`,`expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算快照';

ALTER TABLE `trade`
  ADD COLUMN `snapshot_id` bigint NOT NULL DEFAULT 0 COMMENT '绑定的结算快照号';