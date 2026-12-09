-- Flyway migration: V00000000000011
-- ECX-11659: transactional outbox for Redis dispatch

CREATE TABLE IF NOT EXISTS `dispatch_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `idempotency_key` varchar(128) NOT NULL COMMENT '幂等键',
  `message_type` varchar(32) NOT NULL COMMENT 'JOB/EVENT',
  `message_name` varchar(255) NOT NULL COMMENT '消息名',
  `listener_name` varchar(255) DEFAULT NULL COMMENT '事件监听名',
  `queue_name` varchar(64) DEFAULT NULL COMMENT '队列名',
  `driver_type` varchar(32) NOT NULL COMMENT '驱动类型',
  `payload_json` mediumtext NOT NULL COMMENT '消息体JSON',
  `delay_ms` bigint DEFAULT NULL COMMENT '延迟毫秒',
  `max_attempts` int NOT NULL DEFAULT 3 COMMENT '最大投递尝试',
  `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENDING/SENT/FAILED',
  `attempt` int NOT NULL DEFAULT 0 COMMENT '已尝试次数',
  `next_attempt_at` datetime(3) NOT NULL COMMENT '下次可投递时间',
  `last_error` varchar(1024) DEFAULT NULL COMMENT '最后错误',
  `trace_id` varchar(64) DEFAULT NULL COMMENT '追踪ID',
  `created_at` datetime(3) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL COMMENT '更新时间',
  `sent_at` datetime(3) DEFAULT NULL COMMENT '成功投递时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dispatch_outbox_idempotency` (`idempotency_key`),
  KEY `ix_dispatch_outbox_poll` (`status`, `next_attempt_at`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Dispatch Redis 事务发件箱';
