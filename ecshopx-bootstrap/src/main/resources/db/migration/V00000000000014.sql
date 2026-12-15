-- Flyway migration: V00000000000014
-- Created at: 2026-12-15T10:40:09.338Z
-- Release: 5.10.2

-- Flyway migration: release
-- Created at: 2026-12-15 18:40:09 +0800

ALTER TABLE `trade`
  ADD COLUMN `presale_node_type` varchar(15) DEFAULT NULL COMMENT '预售支付节点类型 deposit=定金 tail=尾款 full=全款';
