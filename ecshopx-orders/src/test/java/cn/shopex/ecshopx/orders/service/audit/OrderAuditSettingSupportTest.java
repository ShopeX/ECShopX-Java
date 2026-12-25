package cn.shopex.ecshopx.orders.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderAuditSettingSupportTest {

	@Test
	void defaultsAreDisabled() {
		assertFalse(OrderAuditSettingSupport.isAuditEnabled(Map.of()));
		assertFalse(OrderAuditSettingSupport.isAutoAuditEnabled(Map.of()));
		assertEquals(List.of(), OrderAuditSettingSupport.autoAuditTimes(Map.of()));
	}

	@Test
	void autoAuditRequiresAuditSwitchIndependently() {
		Map<String, Object> setting =
				Map.of(
						"order_audit_enabled", 1,
						"order_auto_audit_enabled", 1,
						"order_auto_audit_times", List.of("09:00:00"));
		assertTrue(OrderAuditSettingSupport.isAuditEnabled(setting));
		assertTrue(OrderAuditSettingSupport.isAutoAuditEnabled(setting));
		assertEquals(List.of("09:00:00"), OrderAuditSettingSupport.autoAuditTimes(setting));
	}

	@Test
	void duplicateTimesRejected() {
		ResourceException ex =
				assertThrows(
						ResourceException.class,
						() -> OrderAuditSettingSupport.normalizeTimes(List.of("09:00:00", "09:00:00")));
		assertEquals("自动审单时间点不能重复", ex.getMessage());
	}

	@Test
	void invalidTimeRejected() {
		ResourceException ex =
				assertThrows(
						ResourceException.class,
						() -> OrderAuditSettingSupport.normalizeTimes(List.of("25:00:00")));
		assertEquals("自动审单时间点格式错误", ex.getMessage());
	}
}