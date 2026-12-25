-- Flyway migration: V00000000000018
-- Created at: 2026-12-25T11:29:00.633Z
-- Release: 5.12.0

-- Flyway migration: release
-- Created at: 2026-12-25 19:29:00 +0800

CREATE TABLE `goods_category_item_sort` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `category_id` bigint NOT NULL COMMENT '三级销售分类ID',
  `goods_id` bigint NOT NULL COMMENT '商品SPU ID',
  `custom_sort` int NOT NULL COMMENT '自定义排序值(正整数，越小越靠前)',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(秒)',
  PRIMARY KEY (`id`),
  KEY `ix_cat_item_sort_order` (`company_id`, `category_id`, `custom_sort`),
  KEY `ix_cat_item_sort_goods` (`company_id`, `goods_id`),
  UNIQUE KEY `uk_cat_item_sort_cat_goods` (`company_id`, `category_id`, `goods_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '三级销售分类自定义商品排序表';

CREATE TABLE `goods_detail_ad` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '广告ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `name` varchar(100) NOT NULL COMMENT '广告名称',
  `position` varchar(30) NOT NULL COMMENT '展示广告位：naverpay_top=Naverpay上方，buy_button_top=购买按钮上方',
  `image_url` varchar(500) NOT NULL COMMENT '广告图片地址',
  `link` longtext DEFAULT NULL COMMENT '广告链接(字符串或链接配置JSON)',
  `start_time` bigint DEFAULT NULL COMMENT '有效期开始时间(秒，空=不限)',
  `end_time` bigint DEFAULT NULL COMMENT '有效期结束时间(秒，空=不限)',
  `goods_scope` smallint NOT NULL DEFAULT 0 COMMENT '商品范围：0全部商品，1指定商品',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序(越大越靠前)',
  `status` smallint NOT NULL DEFAULT 0 COMMENT '状态：0待发布，1已发布，2已下架',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(秒)',
  PRIMARY KEY (`id`),
  KEY `ix_goods_detail_ad_company_status_sort` (`company_id`, `status`, `sort`, `id`),
  KEY `ix_goods_detail_ad_company_position` (`company_id`, `position`, `status`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品详情广告';

CREATE TABLE `goods_detail_ad_rel_goods` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `ad_id` bigint NOT NULL COMMENT '广告ID',
  `goods_id` bigint NOT NULL COMMENT '商品SPU ID',
  `item_id` bigint NOT NULL DEFAULT 0 COMMENT '商品SKU ID(0=全规格)',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_goods_detail_ad_rel_ad_goods_item` (`ad_id`, `goods_id`, `item_id`),
  KEY `ix_goods_detail_ad_rel_company_goods` (`company_id`, `goods_id`, `item_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品详情广告关联商品';

CREATE TABLE `goods_ext_config` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `goods_id` bigint NOT NULL COMMENT '商品SPU ID',
  `url_key` varchar(255) DEFAULT NULL COMMENT '商品URL别名，仅[a-z0-9-]且非纯数字，NULL=未设置',
  `item_descriptions` longtext DEFAULT NULL COMMENT '商品描述列表JSON数组[{pic,desc}]',
  `selling_points` longtext DEFAULT NULL COMMENT '商品卖点JSON数组[string]，默认语文案',
  `share_pic` varchar(500) DEFAULT NULL COMMENT '分享图片URL',
  `share_title` varchar(255) DEFAULT NULL COMMENT '分享标题',
  `share_desc` varchar(500) DEFAULT NULL COMMENT '分享描述',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_goods_ext_company_goods` (`company_id`, `goods_id`),
  UNIQUE KEY `uk_goods_ext_company_urlkey` (`company_id`, `url_key`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品SPU扩展配置表';

CREATE TABLE `goods_faq` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT 'FAQ ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `question` varchar(255) NOT NULL COMMENT '问题',
  `answer` longtext NOT NULL COMMENT '回答',
  `status` smallint NOT NULL DEFAULT 0 COMMENT '状态：0未发布，1已发布，2已下架',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(秒)',
  PRIMARY KEY (`id`),
  KEY `ix_goods_faq_company_status_id` (`company_id`, `status`, `id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品FAQ';

CREATE TABLE `goods_faq_rel_goods` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `faq_id` bigint NOT NULL COMMENT 'FAQ ID',
  `goods_id` bigint NOT NULL COMMENT '商品SPU ID',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_goods_faq_rel_faq_goods` (`faq_id`, `goods_id`),
  KEY `ix_goods_faq_rel_company_goods` (`company_id`, `goods_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品FAQ关联商品';

CREATE TABLE `goods_pc_decoration` (
  `id` bigint AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `goods_id` bigint NOT NULL COMMENT '商品SPU ID',
  `distributor_id` bigint NOT NULL DEFAULT 0 COMMENT '店铺ID，平台默认0',
  `is_enabled` int NOT NULL DEFAULT 1 COMMENT '是否启用：1启用（组件式），0停用（切回富文本时保留草稿）',
  `widgets_json` mediumtext DEFAULT NULL COMMENT 'PC端装修挂件数组JSON',
  `widget_count` int NOT NULL DEFAULT 0 COMMENT '挂件数量冗余统计（供详情页轻量判断configured）',
  `version` int NOT NULL DEFAULT 1 COMMENT '乐观锁版本号',
  `created` int NOT NULL COMMENT '创建时间(秒)',
  `updated` int DEFAULT NULL COMMENT '更新时间(秒)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_goods_pc_dec_company_goods_dist` (`company_id`, `goods_id`, `distributor_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品PC端装修区块配置表';

CREATE TABLE `items_attribute_categories` (
  `attribute_category_id` bigint AUTO_INCREMENT NOT NULL COMMENT '参数分类id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `category_name` varchar(255) NOT NULL COMMENT '参数分类名称',
  `created` int NOT NULL,
  `updated` int DEFAULT NULL,
  PRIMARY KEY (`attribute_category_id`),
  KEY `ix_company_id` (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '商品参数分类表';

CREATE TABLE `trade_rate_lexicon` (
  `lexicon_id` bigint AUTO_INCREMENT NOT NULL COMMENT '词条id',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `word_type` varchar(20) NOT NULL COMMENT '词条类型。TAG:标签词；FORBIDDEN:禁用词；SENSITIVE:敏感词',
  `word_name` varchar(50) NOT NULL COMMENT '词条名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created` int NOT NULL COMMENT '创建时间',
  `updated` int NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`lexicon_id`),
  KEY `idx_company_type` (`company_id`, `word_type`),
  UNIQUE KEY `uk_company_type_name` (`company_id`, `word_type`, `word_name`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '评价词库词条表';

CREATE TABLE `trade_rate_lexicon_goods` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `lexicon_id` bigint NOT NULL COMMENT '词条id',
  `goods_id` bigint NOT NULL COMMENT '产品SPU ID',
  PRIMARY KEY (`id`),
  KEY `idx_company_goods` (`company_id`, `goods_id`),
  UNIQUE KEY `uk_lexicon_goods` (`lexicon_id`, `goods_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '评价标签词关联产品表';

CREATE TABLE `trade_rate_lexicon_keyword` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `lexicon_id` bigint NOT NULL COMMENT '词条id',
  `keyword` varchar(50) NOT NULL COMMENT '归整关键词',
  PRIMARY KEY (`id`),
  KEY `idx_lexicon_id` (`lexicon_id`),
  UNIQUE KEY `uk_lexicon_keyword` (`lexicon_id`, `keyword`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '评价标签词归整关键词表';

CREATE TABLE `trade_rate_review_setting` (
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `global_review_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '全局审核。1:开启；0:关闭',
  `reject_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '拒绝提交。1:启用；0:停用',
  `sensitive_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '敏感词命中审核。1:启用；0:停用',
  `low_star_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '低星评论审核。1:启用；0:停用',
  `low_star_threshold` int NOT NULL DEFAULT 2 COMMENT '低星阈值，1-5；评分低于或等于该星级则待审核',
  `image_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '含图评论审核。1:启用；0:停用',
  `created` int NOT NULL COMMENT '创建时间',
  `updated` int NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`company_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '评价审核设置表';

CREATE TABLE `trade_rate_tag_rel` (
  `id` bigint AUTO_INCREMENT NOT NULL,
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `rate_id` bigint NOT NULL COMMENT '评价id',
  `lexicon_id` bigint NOT NULL COMMENT '标签词条id',
  PRIMARY KEY (`id`),
  KEY `idx_company_lexicon` (`company_id`, `lexicon_id`),
  UNIQUE KEY `uk_rate_lexicon` (`rate_id`, `lexicon_id`)
) ENGINE = InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_unicode_ci` COMMENT = '评价与标签词关联表';

ALTER TABLE `items_attributes`
  ADD COLUMN `attribute_category_id` bigint DEFAULT NULL COMMENT '参数分类id，仅商品参数item_params使用',
  ADD KEY `ix_attribute_category_id` (`attribute_category_id`);

ALTER TABLE `items_category`
  ADD COLUMN `seo_title` varchar(255) DEFAULT NULL COMMENT 'SEO标题',
  ADD COLUMN `seo_description` varchar(500) DEFAULT NULL COMMENT 'SEO描述',
  ADD COLUMN `seo_keywords` varchar(255) DEFAULT NULL COMMENT 'SEO关键词(逗号分隔)',
  ADD COLUMN `url_key` varchar(255) DEFAULT NULL COMMENT '分类URL别名(Handle)，仅[a-z0-9-]且非纯数字，NULL=未设置',
  ADD UNIQUE KEY `uk_cat_company_dist_urlkey` (`company_id`, `distributor_id`, `url_key`);

ALTER TABLE `items_tags`
  ADD COLUMN `sort` int DEFAULT 0 COMMENT '排序（越大越靠前）';

ALTER TABLE `trade_rate`
  ADD COLUMN `review_status` varchar(20) NOT NULL DEFAULT 'PUBLISHED' COMMENT '审核状态。PENDING:待审核；PUBLISHED:已发布；REJECTED:已驳回；OFFLINE:已下架',
  ADD COLUMN `reject_reason` varchar(500) DEFAULT NULL COMMENT '驳回理由',
  ADD COLUMN `resubmit_count` int NOT NULL DEFAULT 0 COMMENT '已重新提交次数',
  ADD COLUMN `is_top` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否置顶。0:否；1:是',
  ADD COLUMN `top_time` int DEFAULT NULL COMMENT '置顶时间';
