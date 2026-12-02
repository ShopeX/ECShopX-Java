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
		long create = 1_700_000_000L;
		long now = create + 120L;
		long staleCancel = create + OrderAutoCancelTimeSupport.OFFLINE_CANCEL_MINUTES * 60L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setPayType("wxpay");
		order.setCreateTime(create);
		order.setAutoCancelTime(String.valueOf(staleCancel));

		Map<String, Object> out = new LinkedHashMap<>();
		OrderAutoCancelTimeSupport.putAutoCancelApiFields(
				out, order, Map.of("order_cancel_time", 15), now);

		long expectedCancel = create + 15L * 60L;
		assertEquals(String.valueOf(expectedCancel), out.get("auto_cancel_time"));
		long seconds = ((Number) out.get("auto_cancel_seconds")).longValue();
		assertTrue(seconds > 0L && seconds <= 15L * 60L);
	}

	@Test
	void parseEpochSeconds_acceptsLegacyDateTime() {
		long epoch = OrderAutoCancelTimeSupport.parseEpochSeconds("2026-05-09 12:00:00");
		assertTrue(epoch > 1_700_000_000L);
	}
}