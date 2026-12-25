package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.RefundFreightAutoZyEventDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisWriteService;
import cn.shopex.ecshopx.orders.service.setting.OrdersErpSettingRedisReadService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminOrderValiditySettingSetServiceAuditTest {

	@Mock private OrderValiditySettingRedisWriteService writeService;
	@Mock private OrderValiditySettingRedisReadService readService;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrdersErpSettingRedisReadService erpReadService;
	@Mock private RefundFreightAutoZyEventDispatchPublisher refundPublisher;
	@InjectMocks private AdminOrderValiditySettingSetService service;

	@Test
	void missingAuditKeysDefaultOffAndKeepCancelTime() {
		when(readService.readPlatformSetting(9L)).thenReturn(Map.of("order_cancel_time", 15));
		service.setOrderSetting(9L, Map.of("order_cancel_time", 15));
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(writeService).writeCompanySettingJson(org.mockito.ArgumentMatchers.eq(9L), captor.capture());
		assertEquals(15, ((Number) captor.getValue().get("order_cancel_time")).intValue());
		assertEquals(0, ((Number) captor.getValue().get("order_audit_enabled")).intValue());
		assertEquals(0, ((Number) captor.getValue().get("order_auto_audit_enabled")).intValue());
		assertEquals(List.of(), captor.getValue().get("order_auto_audit_times"));
	}

	@Test
	void autoAuditWithoutTimesRejected() {
		Map<String, Object> input = new LinkedHashMap<>();
		input.put("order_cancel_time", 15);
		input.put("order_audit_enabled", 1);
		input.put("order_auto_audit_enabled", 1);
		input.put("order_auto_audit_times", List.of());
		ResourceException ex = assertThrows(ResourceException.class, () -> service.setOrderSetting(9L, input));
		assertEquals("请至少设置一个自动审单时间点", ex.getMessage());
	}

	@Test
	void invalidTimeRejected() {
		Map<String, Object> input = new LinkedHashMap<>();
		input.put("order_cancel_time", 15);
		input.put("order_audit_enabled", 1);
		input.put("order_auto_audit_enabled", 1);
		input.put("order_auto_audit_times", List.of("25:00:00"));
		ResourceException ex = assertThrows(ResourceException.class, () -> service.setOrderSetting(9L, input));
		assertEquals("自动审单时间点格式错误", ex.getMessage());
	}
}