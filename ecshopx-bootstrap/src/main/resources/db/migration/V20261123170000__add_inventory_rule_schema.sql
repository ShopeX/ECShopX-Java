-- Flyway migration: ECX-11182 库存来源规则全套（F-232~F-237，合并迁移）
-- 覆盖原 4 个未提交迁移：全局规则表、覆盖规则三表（路线A三键）、订单行分摊列、迁移留痕表
-- Created at: 2026-11-23

CREATE TABLE `inventory_rule_global` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `online_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线上门店库存启用(云店,distributor_items)',
  `online_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线上仓库库存启用(总部/云仓,items)',
  `online_priority` varchar(15) DEFAULT NULL COMMENT '线上扣减优先级 store_first=门店优先 warehouse_first=仓库优先(单来源时为NULL)',
  `offline_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线下门店库存启用(店务端/POS,恒为1不可关闭)',
  `offline_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线下仓库库存启用(默认关,可由店铺管理员开启)',
  `config_version` bigint NOT NULL DEFAULT 1 COMMENT '乐观锁版本',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(epoch秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_global_company` (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '店铺全局库存来源规则(ECX-11182/F-232)';

CREATE TABLE `inventory_rule_override` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `is_all_items` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否全部商品规则',
  `online_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线上门店库存启用(云店)',
  `online_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线上仓库库存启用(总部/云仓)',
  `online_priority` varchar(15) DEFAULT NULL COMMENT '线上扣减优先级 store_first=门店优先 warehouse_first=仓库优先(单来源时为NULL)',
  `offline_store_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '线下门店库存启用(店务端/POS,恒为1不可关闭)',
  `offline_warehouse_enabled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '线下仓库库存启用',
  `config_version` bigint NOT NULL DEFAULT 1 COMMENT '乐观锁版本',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(epoch秒)',
  PRIMARY KEY (`id`),
  KEY `ix_inventory_rule_override_company` (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '门店+商品库存覆盖规则头(ECX-11182/F-233)';

CREATE TABLE `inventory_rule_override_item` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `rule_id` bigint NOT NULL COMMENT '规则头ID',
  `distributor_id` bigint NOT NULL COMMENT '门店ID',
  `item_id` bigint NOT NULL COMMENT '商品SKU ID(items.item_id)',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_override_pair` (`company_id`, `distributor_id`, `item_id`),
  KEY `ix_inventory_rule_override_item_rule` (`rule_id`),
  KEY `ix_inventory_rule_override_item_dist` (`company_id`, `distributor_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '门店+商品库存规则(门店,商品)对关联(ECX-11182/F-233,路线A三键)';

CREATE TABLE `inventory_rule_override_distributor` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `rule_id` bigint NOT NULL COMMENT '规则头ID',
  `distributor_id` bigint NOT NULL COMMENT '门店ID(distribution_distributor.distributor_id)',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_override_distributor` (`rule_id`, `distributor_id`),
  KEY `ix_inventory_rule_override_dist` (`company_id`, `distributor_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '门店+商品库存规则门店关联(全商品规则门店范围/详情展示,F-233)';

CREATE TABLE `inventory_rule_migrate_log` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `status` varchar(20) NOT NULL DEFAULT 'running' COMMENT '迁移状态 running/success/partial/failed',
  `global_rule_id` bigint DEFAULT NULL COMMENT '生成的全局规则ID',
  `override_rule_count` int NOT NULL DEFAULT 0 COMMENT '生成的覆盖规则数',
  `pair_count` int NOT NULL DEFAULT 0 COMMENT '迁移的(门店,商品)对数',
  `skipped_count` int NOT NULL DEFAULT 0 COMMENT '冲突/撤店等跳过数',
  `error_detail` text DEFAULT NULL COMMENT '异常明细(JSON,AC-003留痕)',
  `created` int NOT NULL COMMENT '创建时间(epoch秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(epoch秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inventory_rule_migrate_company` (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '库存规则历史数据迁移留痕(ECX-11182/F-237)';

ALTER TABLE `orders_normal_orders_items`
  ADD COLUMN `store_pool_num` int NOT NULL DEFAULT 0 COMMENT '规则双来源扣减时门店池扣减数量(0=单来源/历史单,按 is_total_store 回补)' AFTER `is_total_store`;
