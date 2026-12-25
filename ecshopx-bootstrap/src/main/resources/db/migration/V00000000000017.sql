UPDATE `orders_normal_orders`
SET `audit_status` = 'approved'
WHERE `pay_status` = 'PAYED'
  AND (`type` IS NULL OR `type` <> 1);

CREATE TABLE IF NOT EXISTS `orders_remark_presets` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `company_id` bigint NOT NULL COMMENT '公司id',
  `content` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '默认语言预设内容',
  `sort` int NOT NULL DEFAULT '0' COMMENT '显示顺序，数值越小越靠前',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `ix_company_sort` (`company_id`, `sort`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单备注预设表';

CREATE TABLE IF NOT EXISTS `outside_item_multi_lang_mod_lang_koKR` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `company_id` bigint NOT NULL COMMENT '公司id',
  `data_id` bigint NOT NULL DEFAULT '0' COMMENT '业务id字段',
  `table_name` varchar(255) NOT NULL DEFAULT '' COMMENT '表名',
  `field` varchar(255) NOT NULL DEFAULT '' COMMENT 'field,多语言对应字段',
  `module_name` varchar(255) NOT NULL DEFAULT '' COMMENT 'module_name,模块名',
  `lang` varchar(255) NOT NULL DEFAULT '' COMMENT '语言',
  `attribute_value` text NOT NULL COMMENT '多语言值',
  `created` int NOT NULL,
  `updated` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_company_id` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='多语言字典库';
