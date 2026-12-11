-- Flyway migration: V00000000000013
-- Created at: 2026-12-11T10:53:12.801Z
-- Release: 5.10.0

-- Flyway migration: release
-- Created at: 2026-12-11 18:53:12 +0800

CREATE TABLE `goods_presale_config` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `goods_id` bigint NOT NULL COMMENT '产品ID(SPU)',
  `enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '预售开关',
  `presale_type` varchar(15) NOT NULL DEFAULT 'full' COMMENT '预售方式 full=全款预售 deposit=定金预售',
  `deposit_mode` varchar(15) DEFAULT NULL COMMENT '定金收取方式 ratio=按比例 amount=按金额',
  `deposit_ratio` int DEFAULT NULL COMMENT '定金比例枚举 10/20/30/40/50',
  `deposit_amount` int DEFAULT NULL COMMENT '定金金额,单位分',
  `deposit_refundable` tinyint(1) NOT NULL DEFAULT 0 COMMENT '定金可退,默认不可退',
  `deposit_start` int DEFAULT NULL COMMENT '定金支付开始时间',
  `deposit_end` int DEFAULT NULL COMMENT '定金支付截止时间',
  `tail_start` int DEFAULT NULL COMMENT '尾款支付开始时间',
  `tail_end` int DEFAULT NULL COMMENT '尾款支付截止时间',
  `full_start` int DEFAULT NULL COMMENT '全款支付开始时间',
  `full_end` int DEFAULT NULL COMMENT '全款支付截止时间',
  `ship_rule` varchar(15) DEFAULT NULL COMMENT '发货规则 specified_date=指定日期 tail_days=尾款后N天',
  `ship_date` int DEFAULT NULL COMMENT '指定发货日期',
  `ship_days` int DEFAULT NULL COMMENT '尾款后发货天数1~90',
  `limit_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '限购开关',
  `limit_num` int DEFAULT NULL COMMENT '限购数量1~9999',
  `special_user_only` tinyint(1) NOT NULL DEFAULT 0 COMMENT '特定用户购买开关',
  `grade_ids` longtext DEFAULT NULL COMMENT '可购买会员等级ID列表JSON',
  `end_action` varchar(15) NOT NULL DEFAULT 'normal_sale' COMMENT '预售结束处理 normal_sale=正常售卖 offline=商品下架',
  `end_status` varchar(15) NOT NULL DEFAULT 'running' COMMENT '预售结束状态 running=进行中 ended=已结束 failed=重试耗尽',
  `ended_at` int DEFAULT NULL COMMENT '预售结束时间',
  `fail_count` int NOT NULL DEFAULT 0 COMMENT '结束处理连续失败次数',
  `last_error` varchar(500) DEFAULT NULL COMMENT '结束处理最后一次失败原因',
  `created` int NOT NULL COMMENT '创建时间',
  `updated` int DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_goods_presale_company_id` (`company_id`),
  UNIQUE KEY `uk_goods_presale_company_goods` (`company_id`, `goods_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品级预售配置(ECX-10653)';

CREATE TABLE `goods_presale_limit_reservation` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `user_id` bigint NOT NULL COMMENT '会员ID',
  `goods_id` bigint NOT NULL COMMENT '产品SPU ID',
  `order_id` bigint NOT NULL COMMENT '订单号',
  `qty` int NOT NULL COMMENT '占用件数',
  `status` varchar(16) NOT NULL COMMENT 'RESERVED|CONSUMED|RELEASED',
  `created` int NOT NULL COMMENT '创建时间',
  `updated` int NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `ix_presale_limit_reservation_user_goods` (`company_id`, `user_id`, `goods_id`, `status`),
  UNIQUE KEY `uk_presale_limit_reservation_order` (`company_id`, `order_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '预售会员限购占坑(ECX-11608)';

CREATE TABLE `goods_relation_change_log` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `goods_id` bigint NOT NULL COMMENT '商品ID(SPU)',
  `relation_type` varchar(30) NOT NULL COMMENT '关系类型 recommend=推荐 gift=赠品 limit=限购活动 end_process=预售结束处理',
  `action` varchar(30) NOT NULL COMMENT '动作 removed=移除 blocked=拦截 restored=恢复 cleared=清零 init=初始化',
  `target_ref` varchar(200) DEFAULT NULL COMMENT '引用对象(规则ID/名称、活动ID/名称等)',
  `direction` varchar(30) DEFAULT NULL COMMENT '方向 main=主商品 candidate=候选商品',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID(系统动作为NULL)',
  `reason` varchar(200) DEFAULT NULL COMMENT '原因',
  `result` varchar(30) NOT NULL COMMENT '结果 success/failed/skipped',
  `created` int NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_company_goods` (`company_id`, `goods_id`),
  KEY `idx_relation_type` (`relation_type`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品关系变更日志(ECX-10653)';

CREATE TABLE `orders_presale_payment_node` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `order_id` bigint NOT NULL COMMENT '订单号',
  `node_type` varchar(15) NOT NULL COMMENT '节点类型 deposit=定金 tail=尾款 full=全款',
  `amount` int NOT NULL DEFAULT 0 COMMENT '节点应付金额,单位分',
  `point_use` int NOT NULL DEFAULT 0 COMMENT '积分抵扣使用积分',
  `point_fee` int NOT NULL DEFAULT 0 COMMENT '积分抵扣金额,单位分',
  `deposit_use` int NOT NULL DEFAULT 0 COMMENT '储值抵扣使用金额,单位分',
  `deposit_fee` int NOT NULL DEFAULT 0 COMMENT '储值抵扣金额(冗余记节点),单位分',
  `pay_status` varchar(15) NOT NULL DEFAULT 'NOTPAY' COMMENT '支付状态 NOTPAY=待付 PAYED=已付',
  `pay_time` int DEFAULT NULL COMMENT '支付完成时间,epoch秒',
  `trade_id` varchar(64) DEFAULT NULL COMMENT '对应渠道支付单trade_id',
  `refund_status` varchar(20) DEFAULT NULL COMMENT '节点退款态 NONE/PROCESSING/SUCCESS',
  `created` int NOT NULL COMMENT '创建时间',
  `updated` int DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_node` (`order_id`, `node_type`),
  KEY `idx_company_id` (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '预售订单支付节点(ECX-10653)';

ALTER TABLE `aftersales_refund`
  ADD COLUMN `presale_node_types` varchar(30) DEFAULT NULL COMMENT '预售退款节点范围';

ALTER TABLE `items`
  ADD COLUMN `presale_stock` int NOT NULL DEFAULT 0 COMMENT '预售库存,单位件,范围0~999999';

ALTER TABLE `offline_payment`
  ADD COLUMN `node_type` varchar(15) NOT NULL COMMENT '预售支付节点，非预售为空';

ALTER TABLE `orders_normal_orders`
  ADD COLUMN `is_presale` tinyint(1) NOT NULL DEFAULT 0 COMMENT '预售订单(ECX-10653)',
  ADD COLUMN `presale_snapshot` longtext DEFAULT NULL COMMENT '预售规则与金额快照(JSON)',
  ADD COLUMN `tail_pay_deadline` int DEFAULT NULL COMMENT '尾款支付截止,epoch秒(仅定金预售,供超时扫描)',
  ADD KEY `idx_is_presale` (`is_presale`);

ALTER TABLE `supplier_items`
  ADD COLUMN `presale_stock` int NOT NULL DEFAULT 0 COMMENT '预售库存,单位件,范围0~999999';
