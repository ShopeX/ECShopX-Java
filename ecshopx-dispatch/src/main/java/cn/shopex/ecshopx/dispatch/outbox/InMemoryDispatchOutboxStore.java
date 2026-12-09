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

package cn.shopex.ecshopx.dispatch.outbox;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryDispatchOutboxStore implements DispatchOutboxStore {

    private final AtomicLong seq = new AtomicLong(1);
    private final ConcurrentHashMap<Long, DispatchOutboxRecord> byId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> byKey = new ConcurrentHashMap<>();

    @Override
    public synchronized void insertIgnoreDuplicate(DispatchOutboxRecord record) {
        if (byKey.containsKey(record.getIdempotencyKey())) {
            return;
        }
        long id = seq.getAndIncrement();
        record.setId(id);
        byId.put(id, copy(record));
        byKey.put(record.getIdempotencyKey(), id);
    }

    @Override
    public Optional<DispatchOutboxRecord> findByIdempotencyKey(String idempotencyKey) {
        Long id = byKey.get(idempotencyKey);
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byId.get(id)).map(this::copy);
    }

    @Override
    public synchronized List<DispatchOutboxRecord> listDuePending(Instant now, int limit) {
        return byId.values().stream()
                .filter(r -> r.getStatus() == DispatchOutboxStatus.PENDING)
                .filter(r -> !r.getNextAttemptAt().isAfter(now))
                .sorted(Comparator.comparing(DispatchOutboxRecord::getNextAttemptAt)
                        .thenComparing(DispatchOutboxRecord::getId))
                .limit(limit)
                .map(this::copy)
                .toList();
    }

    @Override
    public synchronized boolean claimForSending(long id, Instant now) {
        DispatchOutboxRecord record = byId.get(id);
        if (record == null || record.getStatus() != DispatchOutboxStatus.PENDING) {
            return false;
        }
        if (record.getNextAttemptAt().isAfter(now)) {
            return false;
        }
        record.setStatus(DispatchOutboxStatus.SENDING);
        record.setUpdatedAt(now);
        return true;
    }

    @Override
    public synchronized void markSent(long id, Instant sentAt) {
        DispatchOutboxRecord record = byId.get(id);
        if (record == null) {
            return;
        }
        record.setStatus(DispatchOutboxStatus.SENT);
        record.setSentAt(sentAt);
        record.setUpdatedAt(sentAt);
        record.setLastError(null);
    }

    @Override
    public synchronized void markRetry(
            long id, int attempt, Instant nextAttemptAt, String lastError, Instant updatedAt) {
        DispatchOutboxRecord record = byId.get(id);
        if (record == null) {
            return;
        }
        record.setStatus(DispatchOutboxStatus.PENDING);
        record.setAttempt(attempt);
        record.setNextAttemptAt(nextAttemptAt);
        record.setLastError(lastError);
        record.setUpdatedAt(updatedAt);
    }

    @Override
    public synchronized void markFailed(long id, int attempt, String lastError, Instant updatedAt) {
        DispatchOutboxRecord record = byId.get(id);
        if (record == null) {
            return;
        }
        record.setStatus(DispatchOutboxStatus.FAILED);
        record.setAttempt(attempt);
        record.setLastError(lastError);
        record.setUpdatedAt(updatedAt);
    }

    public List<DispatchOutboxRecord> snapshot() {
        return byId.values().stream()
                .sorted(Comparator.comparing(DispatchOutboxRecord::getId))
                .map(this::copy)
                .toList();
    }

    private DispatchOutboxRecord copy(DispatchOutboxRecord source) {
        DispatchOutboxRecord copy = new DispatchOutboxRecord();
        copy.setId(source.getId());
        copy.setIdempotencyKey(source.getIdempotencyKey());
        copy.setMessageType(source.getMessageType());
        copy.setMessageName(source.getMessageName());
        copy.setListenerName(source.getListenerName());
        copy.setQueueName(source.getQueueName());
        copy.setDriverType(source.getDriverType());
        copy.setPayloadJson(source.getPayloadJson());
        copy.setDelayMs(source.getDelayMs());
        copy.setMaxAttempts(source.getMaxAttempts());
        copy.setStatus(source.getStatus());
        copy.setAttempt(source.getAttempt());
        copy.setNextAttemptAt(source.getNextAttemptAt());
        copy.setLastError(source.getLastError());
        copy.setTraceId(source.getTraceId());
        copy.setCreatedAt(source.getCreatedAt());
        copy.setUpdatedAt(source.getUpdatedAt());
        copy.setSentAt(source.getSentAt());
        return copy;
    }
}
