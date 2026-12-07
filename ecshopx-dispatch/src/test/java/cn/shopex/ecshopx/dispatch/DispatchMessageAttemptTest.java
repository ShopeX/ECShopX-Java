package cn.shopex.ecshopx.dispatch;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.dispatch.redis.RedisDispatchMessageCodec;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DispatchMessageAttemptTest {

    @Test
    void compatibilityConstructorDefaultsAttemptToOne() {
        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:test",
                Map.of("id", 1),
                "default",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-1",
                null);

        assertThat(message.attempt()).isEqualTo(1);
    }

    @Test
    void codecRoundTripsExplicitAttempt() {
        RedisDispatchMessageCodec codec =
                new RedisDispatchMessageCodec(new ObjectMapper().registerModule(new JavaTimeModule()));
        DispatchMessage original = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:test",
                Map.of("id", 1),
                "default",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-1",
                null,
                2);

        DispatchMessage decoded = codec.decode(codec.encode(original));

        assertThat(decoded.attempt()).isEqualTo(2);
    }

    @Test
    void codecMissingAttemptFieldDefaultsToOne() throws Exception {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        RedisDispatchMessageCodec codec = new RedisDispatchMessageCodec(mapper);
        DispatchMessage original = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:test",
                Map.of("id", 1),
                "default",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-1",
                null,
                3);
        var node = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(codec.encode(original));
        node.remove("attempt");

        DispatchMessage decoded = mapper.treeToValue(node, DispatchMessage.class);

        assertThat(decoded.attempt()).isEqualTo(1);
    }
}
