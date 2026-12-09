/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.dispatch.FailedJobEntity;
import cn.shopex.ecshopx.dispatch.FailedJobMapper;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

public class JdbcFailedJobMapper implements FailedJobMapper {

	private static final RowMapper<FailedJobEntity> ROW_MAPPER =
			(rs, rowNum) -> {
				FailedJobEntity e = new FailedJobEntity();
				e.setId(rs.getLong("id"));
				e.setMessageName(rs.getString("message_name"));
				e.setMessageType(rs.getString("message_type"));
				e.setListenerName(rs.getString("listener_name"));
				e.setQueueName(rs.getString("queue_name"));
				e.setPayloadJson(rs.getString("payload_json"));
				e.setRetryCount(rs.getInt("retry_count"));
				e.setExceptionClass(rs.getString("exception_class"));
				e.setExceptionMessage(rs.getString("exception_message"));
				e.setDriverType(rs.getString("driver_type"));
				e.setDelay(rs.getString("delay"));
				e.setConsumerId(rs.getString("consumer_id"));
				e.setOccurredAt(rs.getString("occurred_at"));
				String failedAtText = rs.getString("failed_at_text");
				e.setFailedAt(failedAtText != null ? failedAtText : String.valueOf(rs.getTimestamp("failed_at")));
				e.setStatus(rs.getString("status"));
				e.setResolvedAt(rs.getString("resolved_at"));
				return e;
			};

	private final JdbcTemplate jdbcTemplate;

	public JdbcFailedJobMapper(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public int insert(FailedJobEntity entity) {
		KeyHolder keyHolder = new GeneratedKeyHolder();
		int updated =
				jdbcTemplate.update(
						connection -> {
							PreparedStatement ps =
									connection.prepareStatement(
											"""
											INSERT INTO failed_jobs (
											  message_name, message_type, listener_name, queue_name, payload_json,
											  retry_count, exception_class, exception_message, driver_type, delay,
											  consumer_id, occurred_at, failed_at_text, status, resolved_at,
											  connection, queue, payload, exception, failed_at
											) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
											""",
											Statement.RETURN_GENERATED_KEYS);
							ps.setString(1, entity.getMessageName());
							ps.setString(2, entity.getMessageType());
							ps.setString(3, entity.getListenerName());
							ps.setString(4, entity.getQueueName());
							ps.setString(5, entity.getPayloadJson());
							ps.setInt(6, entity.getRetryCount());
							ps.setString(7, entity.getExceptionClass());
							ps.setString(8, truncate(entity.getExceptionMessage(), 1024));
							ps.setString(9, entity.getDriverType());
							ps.setString(10, entity.getDelay());
							ps.setString(11, entity.getConsumerId());
							ps.setString(12, entity.getOccurredAt());
							ps.setString(13, entity.getFailedAt());
							ps.setString(14, entity.getStatus() == null ? "OPEN" : entity.getStatus());
							ps.setString(15, entity.getResolvedAt());
							ps.setString(16, entity.getDriverType());
							ps.setString(17, entity.getQueueName());
							ps.setString(18, entity.getPayloadJson());
							ps.setString(
									19,
									entity.getExceptionClass()
											+ ": "
											+ nullToEmpty(entity.getExceptionMessage()));
							ps.setTimestamp(20, Timestamp.from(Instant.now()));
							return ps;
						},
						keyHolder);
		Number key = keyHolder.getKey();
		if (key != null) {
			entity.setId(key.longValue());
		}
		return updated;
	}

	@Override
	public FailedJobEntity findById(long id) {
		List<FailedJobEntity> rows =
				jdbcTemplate.query("SELECT * FROM failed_jobs WHERE id = ? LIMIT 1", ROW_MAPPER, id);
		return rows.isEmpty() ? null : rows.get(0);
	}

	@Override
	public int markResolved(long id, String resolvedAt) {
		return jdbcTemplate.update(
				"""
				UPDATE failed_jobs
				SET status = 'RESOLVED', resolved_at = ?
				WHERE id = ? AND status = 'OPEN'
				""",
				resolvedAt,
				id);
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	private static String truncate(String s, int max) {
		if (s == null) {
			return null;
		}
		return s.length() <= max ? s : s.substring(0, max);
	}
}
