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

import cn.shopex.ecshopx.dispatch.AsyncDispatchDriver;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchMessage;
import cn.shopex.ecshopx.dispatch.DispatchMessageType;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class DispatchOutboxRelay {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final DispatchOutboxStore store;
    private final AsyncDispatchDriver redisDriver;
    private final ObjectMapper objectMapper;
    private final int batchSize;
    private final Duration retryBackoff;

    public DispatchOutboxRelay(
            DispatchOutboxStore store, AsyncDispatchDriver redisDriver, ObjectMapper objectMapper) {
        this(store, redisDriver, objectMapper, 50, Duration.ofSeconds(3));
    }

    public DispatchOutboxRelay(
            DispatchOutboxStore store,
            AsyncDispatchDriver redisDriver,
            ObjectMapper objectMapper,
            int batchSize,
            Duration retryBackoff) {
        this.store = store;
        this.redisDriver = redisDriver;
        this.objectMapper = objectMapper;
        this.batchSize = batchSize;
        this.retryBackoff = retryBackoff == null ? Duration.ofSeconds(3) : retryBackoff;
    }

    public int poll() {
        Instant now = Instant.now();
        List<DispatchOutboxRecord> due = store.listDuePending(now, batchSize);
        int delivered = 0;
        for (DispatchOutboxRecord record : due) {
            if (!store.claimForSending(record.getId(), now)) {
                continue;
            }
            try {
                redisDriver.enqueue(toMessage(record));
                store.markSent(record.getId(), Instant.now());
                delivered++;
            } catch (RuntimeException ex) {
                int nextAttempt = record.getAttempt() + 1;
                Instant updatedAt = Instant.now();
                String error = truncate(ex.getMessage());
                if (nextAttempt >= record.getMaxAttempts()) {
                    store.markFailed(record.getId(), nextAttempt, error, updatedAt);
                } else {
                    store.markRetry(
                            record.getId(),
                            nextAttempt,
                            updatedAt.plus(retryBackoff),
                            error,
                            updatedAt);
                }
            }
        }
        return delivered;
    }

    private DispatchMessage toMessage(DispatchOutboxRecord record) {
        Map<String, Object> payload;
        try {
            payload = objectMapper.readValue(record.getPayloadJson(), MAP_TYPE);
        } catch (Exception e) {
            throw new IllegalStateException("decode outbox payload failed id=" + record.getId(), e);
        }
        Duration delay =
                record.getDelayMs() == null ? null : Duration.ofMillis(record.getDelayMs());
        return new DispatchMessage(
                DispatchMessageType.valueOf(record.getMessageType()),
                DispatchMode.ASYNC,
                DispatchDriverType.valueOf(record.getDriverType()),
                record.getMessageName(),
                payload,
                record.getQueueName(),
                delay,
                new RetryPolicy(record.getMaxAttempts(), retryBackoff),
                record.getCreatedAt() == null ? Instant.now() : record.getCreatedAt(),
                record.getTraceId(),
                record.getListenerName(),
                Math.max(1, record.getAttempt() + 1));
    }

    private static String truncate(String message) {
        if (message == null) {
            return "unknown";
        }
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }
}
