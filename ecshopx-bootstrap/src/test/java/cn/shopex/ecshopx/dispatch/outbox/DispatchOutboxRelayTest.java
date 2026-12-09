package cn.shopex.ecshopx.dispatch.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.dispatch.AsyncDispatchDriver;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchMessage;
import cn.shopex.ecshopx.dispatch.DispatchMessageType;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DispatchOutboxRelayTest {

    @Test
    void pollDeliversPendingMessageAndMarksSent() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        writer.enqueue(message("trace-ok", Map.of("id", 1)));
        AsyncDispatchDriver redis = mock(AsyncDispatchDriver.class);
        DispatchOutboxRelay relay =
                new DispatchOutboxRelay(store, redis, new ObjectMapper(), 10, Duration.ofSeconds(3));

        assertThat(relay.poll()).isEqualTo(1);
        verify(redis, times(1)).enqueue(any(DispatchMessage.class));
        assertThat(store.snapshot().get(0).getStatus()).isEqualTo(DispatchOutboxStatus.SENT);
    }

    @Test
    void pollRetriesThenFailsWhenAttemptsExhausted() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:flaky",
                Map.of("id", 2),
                "default",
                null,
                new RetryPolicy(2, Duration.ofSeconds(3)),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-fail",
                null);
        writer.enqueue(message);
        AsyncDispatchDriver redis = mock(AsyncDispatchDriver.class);
        doThrow(new RuntimeException("redis down")).when(redis).enqueue(any());
        DispatchOutboxRelay relay =
                new DispatchOutboxRelay(store, redis, new ObjectMapper(), 10, Duration.ofMillis(1));

        relay.poll();
        assertThat(store.snapshot().get(0).getStatus()).isEqualTo(DispatchOutboxStatus.PENDING);
        assertThat(store.snapshot().get(0).getAttempt()).isEqualTo(1);

        // make due again
        store.markRetry(
                store.snapshot().get(0).getId(),
                1,
                Instant.now().minusSeconds(1),
                "redis down",
                Instant.now());
        relay.poll();
        assertThat(store.snapshot().get(0).getStatus()).isEqualTo(DispatchOutboxStatus.FAILED);
        assertThat(store.snapshot().get(0).getAttempt()).isEqualTo(2);
        assertThat(store.snapshot().get(0).getLastError()).contains("redis down");
    }

    @Test
    void pollDoesNotRedeliverSentMessages() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        writer.enqueue(message("trace-once", Map.of("id", 3)));
        AsyncDispatchDriver redis = mock(AsyncDispatchDriver.class);
        DispatchOutboxRelay relay = new DispatchOutboxRelay(store, redis, new ObjectMapper());

        assertThat(relay.poll()).isEqualTo(1);
        assertThat(relay.poll()).isZero();
        verify(redis, times(1)).enqueue(any());
    }

    private static DispatchMessage message(String traceId, Map<String, Object> payload) {
        return new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:test",
                payload,
                "default",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                traceId,
                null);
    }
}
