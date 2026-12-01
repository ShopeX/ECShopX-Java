-- Flyway migration: V00000000000010
-- Release: 5.8.2
-- 库存规则：覆盖规则 SPU 关联 + 全局/覆盖/迁移表 + 订单行 store_pool_num

DROP TABLE IF EXISTS `inventory_rule_override_item`;

CREATE TABLE IF NOT EXISTS `inventory_rule_override_goods` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `rule_id` bigint NOT NULL COMMENT '规则头ID',
  `goods_id` bigint NOT NULL COMMENT '产品SPU ID',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_override_goods` (`rule_id`, `goods_id`),
  KEY `ix_inventory_rule_override_goods_company` (`company_id`, `goods_id`),
  KEY `ix_inventory_rule_override_goods_rule` (`rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店+商品库存规则产品关联(SPU)';

CREATE TABLE `inventory_rule_global` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `online_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线上门店库存启用(云店)',
  `online_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线上仓库库存启用(总部/云仓)',
  `online_priority` varchar(15) DEFAULT NULL COMMENT '线上扣减优先级 store_first/warehouse_first(单来源时为NULL)',
  `offline_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线下门店库存启用(恒为1不可关闭)',
  `offline_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线下仓库库存启用',
  `config_version` bigint NOT NULL DEFAULT 1 COMMENT '乐观锁版本',
  `created` int NOT NULL,
  `updated` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_global_company` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺全局库存来源规则';

CREATE TABLE `inventory_rule_migrate_log` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `status` varchar(20) NOT NULL DEFAULT 'running' COMMENT '迁移状态',
  `global_rule_id` bigint DEFAULT NULL COMMENT '生成的全局规则ID',
  `override_rule_count` int NOT NULL DEFAULT 0 COMMENT '生成的覆盖规则数',
  `pair_count` int NOT NULL DEFAULT 0 COMMENT '迁移的(门店,商品)对数',
  `skipped_count` int NOT NULL DEFAULT 0 COMMENT '冲突/撤店等跳过数',
  `error_detail` varchar(255) DEFAULT NULL COMMENT '异常明细JSON',
  `created` int NOT NULL,
  `updated` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_migrate_company` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存规则历史数据迁移留痕';

CREATE TABLE `inventory_rule_override` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `name` varchar(64) NOT NULL COMMENT '规则名称',
  `is_all_items` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否全部商品规则',
  `online_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线上门店库存启用(云店)',
  `online_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线上仓库库存启用(总部/云仓)',
  `online_priority` varchar(15) DEFAULT NULL COMMENT '线上扣减优先级 store_first/warehouse_first(单来源时为NULL)',
  `offline_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线下门店库存启用(恒为1不可关闭)',
  `offline_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线下仓库库存启用',
  `config_version` bigint NOT NULL DEFAULT 1 COMMENT '乐观锁版本',
  `created` int NOT NULL,
  `updated` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_inventory_rule_override_company` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店+商品库存覆盖规则头';

CREATE TABLE `inventory_rule_override_distributor` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `rule_id` bigint NOT NULL COMMENT '规则头ID',
  `distributor_id` bigint NOT NULL COMMENT '门店ID',
  `created` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_inventory_rule_override_dist` (`company_id`, `distributor_id`),
  UNIQUE KEY `uk_inventory_rule_override_distributor` (`rule_id`, `distributor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店+商品库存规则门店关联';

ALTER TABLE `orders_normal_orders_items`
  ADD COLUMN `store_pool_num` int NOT NULL DEFAULT 0 COMMENT '规则双来源扣减时门店池扣减数量';