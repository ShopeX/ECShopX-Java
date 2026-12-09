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

package cn.shopex.ecshopx.dispatch;

import cn.shopex.ecshopx.dispatch.redis.RedisDispatchDriver;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Query and manually requeue persisted failed dispatch messages onto the Redis ready path.
 */
public class FailedJobRecoveryService {

	private final FailedJobMapper mapper;
	private final RedisDispatchDriver redisDispatchDriver;
	private final ObjectMapper objectMapper;

	public FailedJobRecoveryService(
			FailedJobMapper mapper, RedisDispatchDriver redisDispatchDriver, ObjectMapper objectMapper) {
		this.mapper = mapper;
		this.redisDispatchDriver = redisDispatchDriver;
		this.objectMapper = objectMapper;
	}

	public Optional<FailedJobEntity> findById(long id) {
		return Optional.ofNullable(mapper.findById(id));
	}

	/**
	 * Re-enqueue an OPEN failed job to the Redis ready queue and mark it RESOLVED.
	 *
	 * @return true when claimed and enqueued
	 */
	public boolean requeueToRedis(long id) {
		FailedJobEntity row = mapper.findById(id);
		if (row == null || !"OPEN".equals(row.getStatus())) {
			return false;
		}
		DispatchMessage message = toMessage(row);
		redisDispatchDriver.enqueue(message);
		int updated = mapper.markResolved(id, String.valueOf(Instant.now()));
		return updated > 0;
	}

	private DispatchMessage toMessage(FailedJobEntity row) {
		DispatchMessageType messageType = parseMessageType(row.getMessageType());
		DispatchDriverType driverType = parseDriverType(row.getDriverType());
		Map<String, Object> payload = parsePayload(row.getPayloadJson());
		Instant occurredAt = parseInstant(row.getOccurredAt());
		return new DispatchMessage(
				messageType,
				DispatchMode.ASYNC,
				driverType,
				row.getMessageName(),
				payload,
				row.getQueueName(),
				null,
				RetryPolicy.platformDefault(),
				occurredAt,
				row.getConsumerId(),
				row.getListenerName(),
				1);
	}

	private Map<String, Object> parsePayload(String json) {
		if (json == null || json.isBlank()) {
			return Map.of();
		}
		try {
			return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
		} catch (Exception e) {
			return Map.of("raw", json);
		}
	}

	private static DispatchMessageType parseMessageType(String raw) {
		if (raw == null || raw.isBlank()) {
			return DispatchMessageType.JOB;
		}
		return DispatchMessageType.valueOf(raw.trim());
	}

	private static DispatchDriverType parseDriverType(String raw) {
		if (raw == null || raw.isBlank()) {
			return DispatchDriverType.REDIS;
		}
		return DispatchDriverType.valueOf(raw.trim());
	}

	private static Instant parseInstant(String raw) {
		if (raw == null || raw.isBlank() || "null".equals(raw)) {
			return Instant.now();
		}
		try {
			return Instant.parse(raw);
		} catch (Exception e) {
			return Instant.now();
		}
	}
}
