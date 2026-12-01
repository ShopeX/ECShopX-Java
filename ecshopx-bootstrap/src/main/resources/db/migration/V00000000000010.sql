-- Flyway migration: V00000000000010
-- 库存覆盖规则：商品关联改为 SPU(goods_id)，一份店 + 一份货（不物化店×SPU）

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