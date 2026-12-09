-- Flyway migration: V00000000000012
-- ECX-11662: alter failed_jobs for dispatch failure persistence + recovery

CREATE TABLE IF NOT EXISTS `failed_jobs` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `connection` longtext NULL,
  `queue` longtext NULL,
  `payload` longtext NULL,
  `exception` longtext NULL,
  `failed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='失败队列记录表';

ALTER TABLE `failed_jobs`
  MODIFY COLUMN `connection` longtext NULL,
  MODIFY COLUMN `queue` longtext NULL,
  MODIFY COLUMN `payload` longtext NULL,
  MODIFY COLUMN `exception` longtext NULL,
  ADD COLUMN `message_name` varchar(255) NULL COMMENT '消息名' AFTER `id`,
  ADD COLUMN `message_type` varchar(32) NULL COMMENT 'JOB/EVENT' AFTER `message_name`,
  ADD COLUMN `listener_name` varchar(255) NULL COMMENT '事件监听名' AFTER `message_type`,
  ADD COLUMN `queue_name` varchar(64) NULL COMMENT '队列名' AFTER `listener_name`,
  ADD COLUMN `payload_json` mediumtext NULL COMMENT '消息体JSON' AFTER `queue_name`,
  ADD COLUMN `retry_count` int NOT NULL DEFAULT 0 COMMENT '失败时的尝试次数' AFTER `payload_json`,
  ADD COLUMN `exception_class` varchar(255) NULL COMMENT '异常类名' AFTER `retry_count`,
  ADD COLUMN `exception_message` varchar(1024) NULL COMMENT '异常消息' AFTER `exception_class`,
  ADD COLUMN `driver_type` varchar(32) NULL COMMENT '驱动类型' AFTER `exception_message`,
  ADD COLUMN `delay` varchar(64) NULL COMMENT '延迟描述' AFTER `driver_type`,
  ADD COLUMN `consumer_id` varchar(64) NULL COMMENT '消费者/追踪标识' AFTER `delay`,
  ADD COLUMN `occurred_at` varchar(64) NULL COMMENT '消息发生时间' AFTER `consumer_id`,
  ADD COLUMN `failed_at_text` varchar(64) NULL COMMENT '失败时间文本' AFTER `occurred_at`,
  ADD COLUMN `status` varchar(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/RESOLVED' AFTER `failed_at_text`,
  ADD COLUMN `resolved_at` varchar(64) NULL COMMENT '人工恢复时间' AFTER `status`,
  ADD KEY `ix_failed_jobs_status_id` (`status`, `id`);
