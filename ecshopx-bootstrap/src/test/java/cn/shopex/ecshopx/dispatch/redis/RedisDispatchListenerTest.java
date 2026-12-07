package cn.shopex.ecshopx.dispatch.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.dispatch.DispatchConsumeOutcome;
import cn.shopex.ecshopx.dispatch.DispatchConsumerRuntime;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchMessage;
import cn.shopex.ecshopx.dispatch.DispatchMessageType;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.DispatchRetryDecider;
import cn.shopex.ecshopx.dispatch.DispatchStructuredLogger;
import cn.shopex.ecshopx.dispatch.FailedJobRecorder;
import cn.shopex.ecshopx.dispatch.InMemoryDispatchConsumerStateRecorder;
import cn.shopex.ecshopx.dispatch.InMemoryDispatchRegistry;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

class RedisDispatchListenerTest {

    @Test
    void pollDecodesAndDeliversMessage() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        RedisDispatchMessageCodec codec = new RedisDispatchMessageCodec(objectMapper);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ListOperations<String, String> listOperations = mock(ListOperations.class);
        when(redis.opsForList()).thenReturn(listOperations);
        DispatchConsumerRuntime runtime = mock(DispatchConsumerRuntime.class);
        when(runtime.consume(any(), eq(1))).thenReturn(DispatchConsumeOutcome.ACK);
        RedisDispatchDriver driver = mock(RedisDispatchDriver.class);
        RedisDispatchListener listener = new RedisDispatchListener(redis, codec, runtime, driver, "dispatch:");

        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.EVENT,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "event:member_created",
                Map.of("memberId", 9L),
                "sms",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-1",
                "listener:sms");
        when(listOperations.leftPop("dispatch:default")).thenReturn(codec.encode(message));

        listener.poll();

        verify(runtime).consume(ArgumentMatchers.argThat(actual ->
                actual.messageName().equals("event:member_created")
                        && actual.queue().equals("sms")
                        && actual.traceId().equals("trace-1")
                        && actual.listenerName().equals("listener:sms")
                        && actual.driverType() == DispatchDriverType.REDIS),
                ArgumentMatchers.eq(1));
        verify(driver, never()).retry(any());
        verify(driver, never()).fail(any());
        assertNotNull(listener);
    }

    @Test
    void pollAlsoConsumesSmsQueue() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        RedisDispatchMessageCodec codec = new RedisDispatchMessageCodec(objectMapper);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ListOperations<String, String> listOperations = mock(ListOperations.class);
        when(redis.opsForList()).thenReturn(listOperations);
        DispatchConsumerRuntime runtime = mock(DispatchConsumerRuntime.class);
        when(runtime.consume(any(), eq(1))).thenReturn(DispatchConsumeOutcome.ACK);
        RedisDispatchDriver driver = mock(RedisDispatchDriver.class);
        RedisDispatchListener listener = new RedisDispatchListener(redis, codec, runtime, driver, "dispatch:");

        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:51:AliyunsmsBundle\\Jobs\\QuerySmsSign",
                Map.of("company_id", 7L, "sign_name", "StoreSign"),
                "sms",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-08-12T00:00:00Z"),
                "trace-sms",
                null);
        when(listOperations.leftPop("dispatch:default")).thenReturn(null);
        when(listOperations.leftPop("dispatch:slow")).thenReturn(null);
        when(listOperations.leftPop("dispatch:sms")).thenReturn(codec.encode(message)).thenReturn(null);

        listener.poll();

        verify(runtime).consume(ArgumentMatchers.argThat(actual ->
                actual.messageName().equals("job:51:AliyunsmsBundle\\Jobs\\QuerySmsSign")
                        && actual.queue().equals("sms")
                        && actual.traceId().equals("trace-sms")
                        && actual.driverType() == DispatchDriverType.REDIS),
                ArgumentMatchers.eq(1));
    }

    @Test
    void pollRetriesFailedMessageWithIncrementedAttemptAndDelay() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        RedisDispatchMessageCodec codec = new RedisDispatchMessageCodec(objectMapper);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ListOperations<String, String> listOps = mock(ListOperations.class);
        @SuppressWarnings("unchecked")
        ZSetOperations<String, String> zsetOps = mock(ZSetOperations.class);
        when(redis.opsForList()).thenReturn(listOps);
        when(redis.opsForZSet()).thenReturn(zsetOps);

        InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
        registry.registerJob("job:flaky", payload -> {
            throw new RuntimeException("boom");
        });
        InMemoryDispatchConsumerStateRecorder stateRecorder = new InMemoryDispatchConsumerStateRecorder();
        DispatchConsumerRuntime runtime = new DispatchConsumerRuntime(
                registry,
                new DispatchRetryDecider(),
                mock(FailedJobRecorder.class),
                mock(DispatchStructuredLogger.class),
                stateRecorder);
        RedisDispatchDriver driver = new RedisDispatchDriver(redis, codec, "dispatch:", null, "dispatch:delayed");
        RedisDispatchListener listener = new RedisDispatchListener(redis, codec, runtime, driver, "dispatch:");

        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:flaky",
                Map.of("id", 1),
                "default",
                null,
                new RetryPolicy(3, Duration.ofSeconds(3)),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-retry",
                null,
                1);
        when(listOps.leftPop("dispatch:default")).thenReturn(codec.encode(message));

        listener.poll();

        ArgumentCaptor<String> encoded = ArgumentCaptor.forClass(String.class);
        verify(zsetOps).add(eq("dispatch:delayed"), encoded.capture(), ArgumentMatchers.anyDouble());
        verify(listOps, never()).rightPush(anyString(), anyString());
        DispatchMessage requeued = codec.decode(encoded.getValue());
        assertThat(requeued.attempt()).isEqualTo(2);
        assertThat(requeued.delay()).isEqualTo(Duration.ofSeconds(3));
        assertThat(stateRecorder.events()).containsExactly("retry:trace-retry:null:1");
    }

    @Test
    void pollFailsToDeadQueueWhenAttemptsExhausted() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        RedisDispatchMessageCodec codec = new RedisDispatchMessageCodec(objectMapper);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ListOperations<String, String> listOps = mock(ListOperations.class);
        when(redis.opsForList()).thenReturn(listOps);

        InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
        registry.registerJob("job:dead", payload -> {
            throw new RuntimeException("boom");
        });
        FailedJobRecorder failedJobRecorder = mock(FailedJobRecorder.class);
        InMemoryDispatchConsumerStateRecorder stateRecorder = new InMemoryDispatchConsumerStateRecorder();
        DispatchConsumerRuntime runtime = new DispatchConsumerRuntime(
                registry,
                new DispatchRetryDecider(),
                failedJobRecorder,
                mock(DispatchStructuredLogger.class),
                stateRecorder);
        RedisDispatchDriver driver = new RedisDispatchDriver(redis, codec, "dispatch:");
        RedisDispatchListener listener = new RedisDispatchListener(redis, codec, runtime, driver, "dispatch:");

        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:dead",
                Map.of("id", 1),
                "default",
                null,
                new RetryPolicy(3, Duration.ofSeconds(3)),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-fail",
                null,
                3);
        when(listOps.leftPop("dispatch:default")).thenReturn(codec.encode(message));

        listener.poll();

        ArgumentCaptor<String> encoded = ArgumentCaptor.forClass(String.class);
        verify(listOps).rightPush(eq("dispatch:dead:default"), encoded.capture());
        DispatchMessage dead = codec.decode(encoded.getValue());
        assertThat(dead.attempt()).isEqualTo(3);
        assertThat(stateRecorder.events()).containsExactly("fail:trace-fail:null:3");
        verify(failedJobRecorder).recordFailure(any(), eq(3), eq("trace-fail"), any());
    }
}
