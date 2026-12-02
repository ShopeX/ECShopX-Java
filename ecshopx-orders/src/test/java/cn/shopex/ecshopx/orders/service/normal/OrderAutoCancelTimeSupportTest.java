package cn.shopex.ecshopx.orders.service.normal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderAutoCancelTimeSupportTest {

	@Test
	void putAutoCancelApiFields_onlinePayWithOfflineWindow_recomputesFromCreateTime() {
		int create = 1_700_000_000;
		long now = create + 120L;
		long staleCancel = create + OrderAutoCancelTimeSupport.LEGACY_OFFLINE_CANCEL_MINUTES * 60L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setPayType("wxpay");
		order.setCreateTime(create);
		order.setAutoCancelTime(String.valueOf(staleCancel));

		Map<String, Object> out = new LinkedHashMap<>();
		OrderAutoCancelTimeSupport.putAutoCancelApiFields(
				out, order, Map.of("order_cancel_time", 15), Map.of(), now);

		long expectedCancel = create + 15L * 60L;
		assertEquals(String.valueOf(expectedCancel), out.get("auto_cancel_time"));
		long seconds = ((Number) out.get("auto_cancel_seconds")).longValue();
		assertTrue(seconds > 0L && seconds <= 15L * 60L);
	}

	@Test
	void putAutoCancelApiFields_offlinePayLegacyYearWindow_usesOfflineSettingHours() {
		int create = 1_700_000_000;
		long now = create + 60L;
		long staleCancel = create + OrderAutoCancelTimeSupport.LEGACY_OFFLINE_CANCEL_MINUTES * 60L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setPayType("offline_pay");
		order.setCreateTime(create);
		order.setAutoCancelTime(String.valueOf(staleCancel));

		Map<String, Object> out = new LinkedHashMap<>();
		OrderAutoCancelTimeSupport.putAutoCancelApiFields(
				out,
				order,
				Map.of("order_cancel_time", 5),
				Map.of("auto_cancel_time", 72),
				now);

		long expectedCancel = create + 72L * 3600L;
		assertEquals(String.valueOf(expectedCancel), out.get("auto_cancel_time"));
		assertEquals(72L * 3600L - 60L, ((Number) out.get("auto_cancel_seconds")).longValue());
	}

	@Test
	void resolveCancelMinutes_offlinePayReadsHours_notOnlineMinutes() {
		int minutes =
				OrderAutoCancelTimeSupport.resolveCancelMinutes(
						"offline_pay", Map.of("order_cancel_time", 5), Map.of("auto_cancel_time", 48));
		assertEquals(48 * 60, minutes);
		int online =
				OrderAutoCancelTimeSupport.resolveCancelMinutes(
						"wxpay", Map.of("order_cancel_time", 5), Map.of("auto_cancel_time", 72));
		assertEquals(5, online);
	}

	@Test
	void parseEpochSeconds_acceptsLegacyDateTime() {
		long epoch = OrderAutoCancelTimeSupport.parseEpochSeconds("2026-05-09 12:00:00");
		assertTrue(epoch > 1_700_000_000L);
	}
}