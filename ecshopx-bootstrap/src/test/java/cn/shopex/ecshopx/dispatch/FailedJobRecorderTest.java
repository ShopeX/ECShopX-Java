package cn.shopex.ecshopx.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class FailedJobRecorderTest {

    @Test
    void listenerFailurePersistsIntoFailedJobs() {
        FailedJobMapper mapper = Mockito.mock(FailedJobMapper.class);
        FailedJobRecorder recorder = new FailedJobRecorder(mapper, new ObjectMapper());
        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.EVENT,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "event:member_created",
                Map.of("memberId", 1L),
                "sms",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-1",
                "listener:sms");

        recorder.recordFailure(message, 3, "consumer-1", new IllegalStateException("boom"));

        ArgumentCaptor<FailedJobEntity> captor = ArgumentCaptor.forClass(FailedJobEntity.class);
        Mockito.verify(mapper).insert(captor.capture());
        assertEquals("event:member_created", captor.getValue().getMessageName());
        assertEquals("listener:sms", captor.getValue().getListenerName());
        assertEquals("sms", captor.getValue().getQueueName());
    }

    @Test
    void recordFailure_redactsPasswordInPayloadJson() throws Exception {
        FailedJobMapper mapper = Mockito.mock(FailedJobMapper.class);
        ObjectMapper objectMapper = new ObjectMapper();
        FailedJobRecorder recorder = new FailedJobRecorder(mapper, objectMapper);
        DispatchMessage message = new DispatchMessage(
                DispatchMessageType.JOB,
                DispatchMode.ASYNC,
                DispatchDriverType.REDIS,
                "job:merchant_reset",
                Map.of("company_id", 1L, "password", "SecretPass1!", "token", "t1"),
                "sms",
                null,
                RetryPolicy.platformDefault(),
                Instant.parse("2026-05-02T00:00:00Z"),
                "trace-2",
                null);

        recorder.recordFailure(message, 1, "consumer-1", new IllegalStateException("boom"));

        ArgumentCaptor<FailedJobEntity> captor = ArgumentCaptor.forClass(FailedJobEntity.class);
        Mockito.verify(mapper).insert(captor.capture());
        @SuppressWarnings("unchecked")
        Map<String, Object> payload = objectMapper.readValue(captor.getValue().getPayloadJson(), Map.class);
        assertEquals("***", payload.get("password"));
        assertEquals("t1", payload.get("token"));
    }
}
