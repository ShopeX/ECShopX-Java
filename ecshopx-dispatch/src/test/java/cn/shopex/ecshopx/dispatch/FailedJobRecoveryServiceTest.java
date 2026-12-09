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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.dispatch.redis.RedisDispatchDriver;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FailedJobRecoveryServiceTest {

	@Mock private FailedJobMapper mapper;
	@Mock private RedisDispatchDriver redisDispatchDriver;

	private FailedJobRecoveryService service;

	@BeforeEach
	void setUp() {
		service = new FailedJobRecoveryService(mapper, redisDispatchDriver, new ObjectMapper());
	}

	@Test
	@DisplayName("OPEN 失败单可重入 Redis ready 并标记 RESOLVED")
	void requeueToRedis_enqueuesClearedMessageAndMarksResolved() {
		FailedJobEntity row = openRow();
		when(mapper.findById(11L)).thenReturn(row);
		when(mapper.markResolved(eq(11L), anyString())).thenReturn(1);

		assertThat(service.requeueToRedis(11L)).isTrue();

		verify(redisDispatchDriver)
				.enqueue(
						argThat(
								m ->
										m.messageName().equals("job:dead")
												&& m.delay() == null
												&& m.attempt() == 1
												&& m.queue().equals("slow")
												&& m.payload().get("id").equals(1)));
		verify(mapper).markResolved(eq(11L), anyString());
	}

	@Test
	@DisplayName("已 RESOLVED 或缺失时不重放")
	void requeueToRedis_skipsWhenNotOpen() {
		FailedJobEntity row = openRow();
		row.setStatus("RESOLVED");
		when(mapper.findById(11L)).thenReturn(row);

		assertThat(service.requeueToRedis(11L)).isFalse();
		verify(redisDispatchDriver, never()).enqueue(any());
		verify(mapper, never()).markResolved(anyLong(), anyString());
	}

	private static FailedJobEntity openRow() {
		FailedJobEntity row = new FailedJobEntity();
		row.setId(11L);
		row.setMessageName("job:dead");
		row.setMessageType("JOB");
		row.setDriverType("REDIS");
		row.setQueueName("slow");
		row.setPayloadJson("{\"id\":1}");
		row.setConsumerId("trace-1");
		row.setOccurredAt("2026-05-02T00:00:00Z");
		row.setStatus("OPEN");
		row.setRetryCount(3);
		return row;
	}
}
