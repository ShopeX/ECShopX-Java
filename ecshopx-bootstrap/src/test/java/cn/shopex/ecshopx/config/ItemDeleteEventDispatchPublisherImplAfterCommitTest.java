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

class ItemDeleteEventDispatchPublisherImplAfterCommitTest {

	@Test
	void publishAfterCommit_duringActiveTransaction_invokesPublishEventImmediately() {
		DispatchFacade facade = mock(DispatchFacade.class);
		ItemDeleteEventDispatchPublisherImpl publisher = new ItemDeleteEventDispatchPublisherImpl(facade);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("item_id", 99L);
		payload.put("company_id", 7L);

		TransactionSynchronizationManager.initSynchronization();
		try {
			publisher.publishAfterCommit(payload);
		} finally {
			TransactionSynchronizationManager.clear();
		}

		verify(facade, times(1))
				.publishEvent(
						eq(GoodsDispatchEventNames.EVENT_ITEM_DELETE),
						eq(payload),
						eq(
								new DispatchOptions(
										DispatchMode.ASYNC,
										DispatchDriverType.REDIS,
										null,
										null,
										RetryPolicy.platformDefault())));
	}

	@Test
	void publishAfterCommit_whenNoTransaction_invokesPublishEventImmediately() {
		DispatchFacade facade = mock(DispatchFacade.class);
		ItemDeleteEventDispatchPublisherImpl publisher = new ItemDeleteEventDispatchPublisherImpl(facade);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("item_id", 12L);
		payload.put("company_id", 34L);

		publisher.publishAfterCommit(payload);

		verify(facade, times(1))
				.publishEvent(
						eq(GoodsDispatchEventNames.EVENT_ITEM_DELETE),
						eq(payload),
						eq(
								new DispatchOptions(
										DispatchMode.ASYNC,
										DispatchDriverType.REDIS,
										null,
										null,
										RetryPolicy.platformDefault())));
	}
}
