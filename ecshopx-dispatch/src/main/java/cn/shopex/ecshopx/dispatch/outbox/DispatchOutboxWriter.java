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

import cn.shopex.ecshopx.dispatch.DispatchMessage;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

public class DispatchOutboxWriter {

    private final DispatchOutboxStore store;
    private final ObjectMapper objectMapper;

    public DispatchOutboxWriter(DispatchOutboxStore store, ObjectMapper objectMapper) {
        this.store = store;
        this.objectMapper = objectMapper;
    }

    public void enqueue(DispatchMessage message) {
        Instant now = Instant.now();
        String payloadJson = writeJson(message.payload());
        String idempotencyKey = buildIdempotencyKey(message, payloadJson);

        DispatchOutboxRecord record = new DispatchOutboxRecord();
        record.setIdempotencyKey(idempotencyKey);
        record.setMessageType(String.valueOf(message.messageType()));
        record.setMessageName(message.messageName());
        record.setListenerName(message.listenerName());
        record.setQueueName(message.queue());
        record.setDriverType(String.valueOf(message.driverType()));
        record.setPayloadJson(payloadJson);
        Duration delay = message.delay();
        record.setDelayMs(delay == null ? null : delay.toMillis());
        RetryPolicy retryPolicy =
                message.retryPolicy() == null ? RetryPolicy.platformDefault() : message.retryPolicy();
        record.setMaxAttempts(Math.max(1, retryPolicy.maxAttempts()));
        record.setStatus(DispatchOutboxStatus.PENDING);
        record.setAttempt(0);
        record.setNextAttemptAt(now);
        record.setTraceId(message.traceId());
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        store.insertIgnoreDuplicate(record);
    }

    static String buildIdempotencyKey(DispatchMessage message, String payloadJson) {
        String raw = String.join(
                "|",
                String.valueOf(message.messageType()),
                nullToEmpty(message.messageName()),
                nullToEmpty(message.listenerName()),
                nullToEmpty(message.traceId()),
                payloadJson);
        return sha256Hex(raw);
    }

    private String writeJson(Map<String, Object> payload) {
        try {
            Map<String, Object> safe = payload == null ? Map.of() : new LinkedHashMap<>(payload);
            return objectMapper.writeValueAsString(safe);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("encode outbox payload failed", e);
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String sha256Hex(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
