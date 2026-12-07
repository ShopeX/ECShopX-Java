package cn.shopex.ecshopx.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class DispatchMessageRecorderTest {

    @Test
    void disabledRecorderDoesNotRetainPublishedMessages() {
        DispatchFacade facade = new DispatchFacade(syncCore(), null, DispatchMessageRecorder.disabled());

        facade.publishEvent("event:member_created", Map.of("memberId", 9L), DispatchOptions.eventDefaults());

        assertNull(facade.lastPublishedMessage());
        assertEquals(0, facade.publishedMessages().size());
    }

    @Test
    void inMemoryRecorderKeepsAThreadSafeSnapshot() throws Exception {
        int publishCount = 200;
        DispatchMessageRecorder recorder = new InMemoryDispatchMessageRecorder(publishCount);
        DispatchFacade facade = new DispatchFacade(syncCore(), null, recorder);
        var executor = Executors.newFixedThreadPool(8);
        CountDownLatch finished = new CountDownLatch(publishCount);

        for (int i = 0; i < publishCount; i++) {
            executor.submit(() -> {
                try {
                    facade.publishEvent("event:member_created", Map.of(), DispatchOptions.eventDefaults());
                } finally {
                    finished.countDown();
                }
            });
        }

        try {
            assertEquals(true, finished.await(10, TimeUnit.SECONDS));
            assertEquals(publishCount, facade.publishedMessages().size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void inMemoryRecorderDropsOldestMessageAtCapacity() {
        InMemoryDispatchMessageRecorder recorder = new InMemoryDispatchMessageRecorder(2);
        DispatchFacade facade = new DispatchFacade(syncCore(), null, recorder);

        facade.publishEvent("event:first", Map.of(), DispatchOptions.eventDefaults());
        facade.publishEvent("event:second", Map.of(), DispatchOptions.eventDefaults());
        facade.publishEvent("event:third", Map.of(), DispatchOptions.eventDefaults());

        assertEquals(2, facade.publishedMessages().size());
        assertEquals("event:second", facade.publishedMessages().get(0).messageName());
        assertEquals("event:third", facade.lastPublishedMessage().messageName());
    }

    private static DispatchCore syncCore() {
        InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
        return new DispatchCore(registry, new SyncDispatchDriver(registry));
    }
}
