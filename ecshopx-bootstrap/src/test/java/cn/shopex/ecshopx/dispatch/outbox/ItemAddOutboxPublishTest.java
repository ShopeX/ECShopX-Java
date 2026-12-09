package cn.shopex.ecshopx.dispatch.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.dispatch.GoodsDispatchEventNames;
import cn.shopex.ecshopx.config.ItemAddEventDispatchPublisherImpl;
import cn.shopex.ecshopx.dispatch.AsyncDispatchDriver;
import cn.shopex.ecshopx.dispatch.DispatchCore;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchFanOutPlanner;
import cn.shopex.ecshopx.dispatch.InMemoryDispatchMessageRecorder;
import cn.shopex.ecshopx.dispatch.InMemoryDispatchRegistry;
import cn.shopex.ecshopx.dispatch.ListenerDispatchOptions;
import cn.shopex.ecshopx.dispatch.SyncDispatchDriver;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class ItemAddOutboxPublishTest {

    @AfterEach
    void clearTx() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void schedulePublishDuringTransactionWritesOutbox() {
        InMemoryDispatchOutboxStore store = new InMemoryDispatchOutboxStore();
        DispatchOutboxWriter writer = new DispatchOutboxWriter(store, new ObjectMapper());
        AsyncDispatchDriver redis = mock(AsyncDispatchDriver.class);
        InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
        registry.registerEventListener(
                GoodsDispatchEventNames.EVENT_ITEM_ADD,
                "listener:item-add",
                ListenerDispatchOptions.asyncDefaults(),
                payload -> {});
        DispatchCore core = DispatchCore.asyncReady(
                registry, new SyncDispatchDriver(registry), Map.of(DispatchDriverType.REDIS, redis), writer);
        DispatchFacade facade =
                new DispatchFacade(core, new DispatchFanOutPlanner(registry), new InMemoryDispatchMessageRecorder(16));
        ItemAddEventDispatchPublisherImpl publisher = new ItemAddEventDispatchPublisherImpl(facade);

        TransactionSynchronizationManager.initSynchronization();
        publisher.schedulePublishAfterCommit(11L, 22L);

        assertThat(store.snapshot()).hasSize(1);
        assertThat(store.snapshot().get(0).getPayloadJson()).contains("\"item_id\":11");
        verify(redis, never()).enqueue(any());
    }
}
