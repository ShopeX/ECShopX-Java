-- Flyway migration: V00000000000015
ALTER TABLE `items`
  ADD COLUMN `store_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结库存',
  ADD COLUMN `presale_stock_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结预售库存';

ALTER TABLE `distribution_distributor_items`
  ADD COLUMN `store_frozen` bigint NOT NULL DEFAULT 0 COMMENT '冻结库存';

ALTER TABLE `supplier_items`
  ADD COLUMN `store_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结库存',
  ADD COLUMN `presale_stock_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结预售库存';

ALTER TABLE `pointsmall_items`
  ADD COLUMN `store_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结库存';

ALTER TABLE `promotions_seckill_rel_goods`
  ADD COLUMN `activity_store_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结活动库存';

ALTER TABLE `promotion_groups_rel_goods`
  ADD COLUMN `activity_store_frozen` bigint NOT NULL DEFAULT 0 COMMENT '冻结活动库存';

ALTER TABLE `employee_purchase_activity_items`
  ADD COLUMN `activity_store_frozen` int NOT NULL DEFAULT 0 COMMENT '冻结活动库存';

ALTER TABLE `kaquan_user_discount`
  ADD COLUMN `lock_order_id` bigint NOT NULL DEFAULT 0 COMMENT '占用该券的订单号';

ALTER TABLE `point_member`
  ADD COLUMN `frozen_point` bigint NOT NULL DEFAULT 0 COMMENT '冻结积分';

ALTER TABLE `promotions_limit_person`
  ADD COLUMN `order_id` bigint NOT NULL DEFAULT 0 COMMENT '占坑订单号',
  ADD COLUMN `reserve_status` varchar(16) NOT NULL DEFAULT 'CONFIRMED' COMMENT 'RESERVED|CONFIRMED|RELEASED';