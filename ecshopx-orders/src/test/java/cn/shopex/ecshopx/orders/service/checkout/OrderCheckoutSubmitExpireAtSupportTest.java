package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutSubmitExpireAtSupportTest {

	@Mock private OrderValiditySettingRedisReadService validitySettingReadService;

	@Test
	void defaultFifteenMinutesWhenSettingMissing() {
		when(validitySettingReadService.getOrderSetting(1L)).thenReturn(Map.of());
		long now = Instant.now().getEpochSecond();
		long expireAt =
				OrderCheckoutSubmitExpireAtSupport.resolveSubmitExpireAtEpochSeconds(
						1L, validitySettingReadService);
		assertTrue(expireAt >= now + 15 * 60L - 2);
		assertTrue(expireAt <= now + 15 * 60L + 2);
	}

	@Test
	void usesConfiguredCancelMinutes() {
		when(validitySettingReadService.getOrderSetting(1L))
				.thenReturn(Map.of("order_cancel_time", 30));
		long now = Instant.now().getEpochSecond();
		long expireAt =
				OrderCheckoutSubmitExpireAtSupport.resolveSubmitExpireAtEpochSeconds(
						1L, validitySettingReadService);
		assertTrue(expireAt >= now + 30 * 60L - 2);
		assertTrue(expireAt <= now + 30 * 60L + 2);
	}

	@Test
	void clampsBelowFiveMinutesToFive() {
		when(validitySettingReadService.getOrderSetting(1L))
				.thenReturn(Map.of("order_cancel_time", 3));
		assertEquals(5, OrderCheckoutSubmitExpireAtSupport.resolveSubmitCancelMinutes(1L, validitySettingReadService));
		long now = Instant.now().getEpochSecond();
		long expireAt =
				OrderCheckoutSubmitExpireAtSupport.resolveSubmitExpireAtEpochSeconds(
						1L, validitySettingReadService);
		assertTrue(expireAt >= now + 5 * 60L - 2);
		assertTrue(expireAt <= now + 5 * 60L + 2);
	}
}