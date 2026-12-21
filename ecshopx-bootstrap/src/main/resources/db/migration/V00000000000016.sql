-- Flyway migration: V00000000000016
ALTER TABLE `orders_normal_orders`
  ADD COLUMN `cancel_resource_pending` tinyint NOT NULL DEFAULT 1 COMMENT '取消后资源是否仍待 leftover 释放。1 待处理，0 已释放完成';

ALTER TABLE `employee_purchase_orders_rel_activity`
  ADD COLUMN `cancel_restore_done` tinyint(1) NOT NULL DEFAULT 0 COMMENT '取消还原是否已完成，跨请求重试时跳过';
