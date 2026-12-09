package cn.shopex.ecshopx.config;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.dispatch.GoodsDispatchEventNames;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.DispatchOptions;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class ItemAddEventDispatchPublisherImplAfterCommitTest {

	@Test
	void schedulePublish_duringActiveTransaction_invokesPublishEventImmediately() {
		DispatchFacade facade = mock(DispatchFacade.class);
		ItemAddEventDispatchPublisherImpl publisher = new ItemAddEventDispatchPublisherImpl(facade);

		TransactionSynchronizationManager.initSynchronization();
		try {
			publisher.schedulePublishAfterCommit(99L, 7L);
		} finally {
			TransactionSynchronizationManager.clear();
		}

		Map<String, Object> expectedPayload = new LinkedHashMap<>();
		expectedPayload.put("item_id", 99L);
		expectedPayload.put("company_id", 7L);
		verify(facade, times(1))
				.publishEvent(
						eq(GoodsDispatchEventNames.EVENT_ITEM_ADD),
						eq(expectedPayload),
						eq(
								new DispatchOptions(
										DispatchMode.ASYNC,
										DispatchDriverType.REDIS,
										null,
										null,
										RetryPolicy.platformDefault())));
	}

	@Test
	void schedulePublish_whenNoTransaction_invokesPublishEventImmediately() {
		DispatchFacade facade = mock(DispatchFacade.class);
		ItemAddEventDispatchPublisherImpl publisher = new ItemAddEventDispatchPublisherImpl(facade);

		publisher.schedulePublishAfterCommit(12L, 34L);

		Map<String, Object> expectedPayload = new LinkedHashMap<>();
		expectedPayload.put("item_id", 12L);
		expectedPayload.put("company_id", 34L);
		verify(facade, times(1))
				.publishEvent(
						eq(GoodsDispatchEventNames.EVENT_ITEM_ADD),
						eq(expectedPayload),
						eq(
								new DispatchOptions(
										DispatchMode.ASYNC,
										DispatchDriverType.REDIS,
										null,
										null,
										RetryPolicy.platformDefault())));
	}
}
