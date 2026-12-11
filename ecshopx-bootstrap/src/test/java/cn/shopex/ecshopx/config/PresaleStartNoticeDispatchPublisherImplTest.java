package cn.shopex.ecshopx.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import cn.shopex.ecshopx.common.dispatch.GoodsBundleDispatchJobNames;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeSchedulePort;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchOptions;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PresaleStartNoticeDispatchPublisherImplTest {

	@Mock
	private DispatchFacade dispatchFacade;

	@Test
	void scheduleAtSaleStart_invalidArgs_noDispatch() {
		PresaleStartNoticeDispatchPublisherImpl impl = new PresaleStartNoticeDispatchPublisherImpl(dispatchFacade);

		impl.scheduleAtSaleStart(0L, 1L, 1);
		impl.scheduleAtSaleStart(1L, 0L, 1);
		impl.scheduleAtSaleStart(1L, 1L, 0);

		verifyNoInteractions(dispatchFacade);
	}

	@Test
	void scheduleAtSaleStart_enqueuesRemindAndSaleStartJobs() {
		PresaleStartNoticeDispatchPublisherImpl impl = new PresaleStartNoticeDispatchPublisherImpl(dispatchFacade);
		long now = Instant.now().getEpochSecond();
		int saleStart = (int) (now + 3600L);

		impl.scheduleAtSaleStart(1L, 10L, saleStart);

		ArgumentCaptor<Map<String, Object>> payloadCaptor = ArgumentCaptor.forClass(Map.class);
		ArgumentCaptor<DispatchOptions> optionsCaptor = ArgumentCaptor.forClass(DispatchOptions.class);
		verify(dispatchFacade, times(2))
				.dispatchJob(
						eq(GoodsBundleDispatchJobNames.PRESALE_START_NOTICE_SEND),
						payloadCaptor.capture(),
						optionsCaptor.capture());

		Map<String, Object> payload = payloadCaptor.getAllValues().get(0);
		assertThat(payload.get("company_id")).isEqualTo(1L);
		assertThat(payload.get("goods_id")).isEqualTo(10L);
		assertThat(payload.get("target_epoch")).isEqualTo(saleStart);

		long expectedRemindDelay =
				Math.max(0L, saleStart - PresaleStartNoticeSchedulePort.REMIND_SECONDS_BEFORE_SALE - now);
		long expectedSaleStartDelay = Math.max(0L, saleStart - now);
		assertThat(optionsCaptor.getAllValues().get(0).delay())
				.isEqualTo(Duration.ofSeconds(expectedRemindDelay));
		assertThat(optionsCaptor.getAllValues().get(1).delay())
				.isEqualTo(Duration.ofSeconds(expectedSaleStartDelay));
	}
}