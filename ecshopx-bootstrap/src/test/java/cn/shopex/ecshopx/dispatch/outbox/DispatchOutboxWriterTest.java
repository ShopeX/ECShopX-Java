package cn.shopex.ecshopx.dispatch.outbox;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchMessage;
import cn.shopex.ecshopx.dispatch.DispatchMessageType;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DispatchOutboxWriterTest {

    @Test
    void enqueuePersistsPendingRecordWithIdempotencyKey() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        DispatchMessage message = message("trace-1", Map.of("id", 1));

        writer.enqueue(message);

        assertThat(store.snapshot()).hasSize(1);
        DispatchOutboxRecord record = store.snapshot().get(0);
        assertThat(record.getStatus()).isEqualTo(DispatchOutboxStatus.PENDING);
        assertThat(record.getAttempt()).isZero();
        assertThat(record.getIdempotencyKey()).isNotBlank();
        assertThat(record.getMessageName()).isEqualTo("job:test");
        assertThat(record.getPayloadJson()).contains("\"id\":1");
    }

    @Test
    void enqueueIgnoresDuplicateIdempotencyKey() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        DispatchMessage message = message("trace-dup", Map.of("id", 9));

        writer.enqueue(message);
        writer.enqueue(message);

        assertThat(store.snapshot()).hasSize(1);
        assertThat(store.findByIdempotencyKey(store.snapshot().get(0).getIdempotencyKey())).isPresent();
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
