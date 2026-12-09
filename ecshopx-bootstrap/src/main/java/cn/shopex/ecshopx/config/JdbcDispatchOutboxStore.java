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

import cn.shopex.ecshopx.dispatch.outbox.DispatchOutboxRecord;
import cn.shopex.ecshopx.dispatch.outbox.DispatchOutboxStatus;
import cn.shopex.ecshopx.dispatch.outbox.DispatchOutboxStore;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcDispatchOutboxStore implements DispatchOutboxStore {

    private static final RowMapper<DispatchOutboxRecord> ROW_MAPPER = JdbcDispatchOutboxStore::mapRow;

    private final JdbcTemplate jdbcTemplate;

    public JdbcDispatchOutboxStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void insertIgnoreDuplicate(DispatchOutboxRecord record) {
        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO dispatch_outbox (
                      idempotency_key, message_type, message_name, listener_name, queue_name, driver_type,
                      payload_json, delay_ms, max_attempts, status, attempt, next_attempt_at, last_error,
                      trace_id, created_at, updated_at, sent_at
                    ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """,
                    record.getIdempotencyKey(),
                    record.getMessageType(),
                    record.getMessageName(),
                    record.getListenerName(),
                    record.getQueueName(),
                    record.getDriverType(),
                    record.getPayloadJson(),
                    record.getDelayMs(),
                    record.getMaxAttempts(),
                    record.getStatus().name(),
                    record.getAttempt(),
                    Timestamp.from(record.getNextAttemptAt()),
                    record.getLastError(),
                    record.getTraceId(),
                    Timestamp.from(record.getCreatedAt()),
                    Timestamp.from(record.getUpdatedAt()),
                    record.getSentAt() == null ? null : Timestamp.from(record.getSentAt()));
        } catch (DuplicateKeyException ignored) {
            // idempotent insert
        }
    }

    @Override
    public Optional<DispatchOutboxRecord> findByIdempotencyKey(String idempotencyKey) {
        List<DispatchOutboxRecord> rows = jdbcTemplate.query(
                "SELECT * FROM dispatch_outbox WHERE idempotency_key = ? LIMIT 1",
                ROW_MAPPER,
                idempotencyKey);
        return rows.stream().findFirst();
    }

    @Override
    public List<DispatchOutboxRecord> listDuePending(Instant now, int limit) {
        return jdbcTemplate.query(
                """
                SELECT * FROM dispatch_outbox
                WHERE status = 'PENDING' AND next_attempt_at <= ?
                ORDER BY next_attempt_at ASC, id ASC
                LIMIT ?
                """,
                ROW_MAPPER,
                Timestamp.from(now),
                limit);
    }

    @Override
    public boolean claimForSending(long id, Instant now) {
        int updated = jdbcTemplate.update(
                """
                UPDATE dispatch_outbox
                SET status = 'SENDING', updated_at = ?
                WHERE id = ? AND status = 'PENDING' AND next_attempt_at <= ?
                """,
                Timestamp.from(now),
                id,
                Timestamp.from(now));
        return updated == 1;
    }

    @Override
    public void markSent(long id, Instant sentAt) {
        jdbcTemplate.update(
                """
                UPDATE dispatch_outbox
                SET status = 'SENT', sent_at = ?, updated_at = ?, last_error = NULL
                WHERE id = ?
                """,
                Timestamp.from(sentAt),
                Timestamp.from(sentAt),
                id);
    }

    @Override
    public void markRetry(
            long id, int attempt, Instant nextAttemptAt, String lastError, Instant updatedAt) {
        jdbcTemplate.update(
                """
                UPDATE dispatch_outbox
                SET status = 'PENDING', attempt = ?, next_attempt_at = ?, last_error = ?, updated_at = ?
                WHERE id = ?
                """,
                attempt,
                Timestamp.from(nextAttemptAt),
                lastError,
                Timestamp.from(updatedAt),
                id);
    }

    @Override
    public void markFailed(long id, int attempt, String lastError, Instant updatedAt) {
        jdbcTemplate.update(
                """
                UPDATE dispatch_outbox
                SET status = 'FAILED', attempt = ?, last_error = ?, updated_at = ?
                WHERE id = ?
                """,
                attempt,
                lastError,
                Timestamp.from(updatedAt),
                id);
    }

    private static DispatchOutboxRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
        DispatchOutboxRecord record = new DispatchOutboxRecord();
        record.setId(rs.getLong("id"));
        record.setIdempotencyKey(rs.getString("idempotency_key"));
        record.setMessageType(rs.getString("message_type"));
        record.setMessageName(rs.getString("message_name"));
        record.setListenerName(rs.getString("listener_name"));
        record.setQueueName(rs.getString("queue_name"));
        record.setDriverType(rs.getString("driver_type"));
        record.setPayloadJson(rs.getString("payload_json"));
        long delayMs = rs.getLong("delay_ms");
        record.setDelayMs(rs.wasNull() ? null : delayMs);
        record.setMaxAttempts(rs.getInt("max_attempts"));
        record.setStatus(DispatchOutboxStatus.valueOf(rs.getString("status")));
        record.setAttempt(rs.getInt("attempt"));
        record.setNextAttemptAt(rs.getTimestamp("next_attempt_at").toInstant());
        record.setLastError(rs.getString("last_error"));
        record.setTraceId(rs.getString("trace_id"));
        record.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        record.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());
        Timestamp sentAt = rs.getTimestamp("sent_at");
        record.setSentAt(sentAt == null ? null : sentAt.toInstant());
        return record;
    }
}
