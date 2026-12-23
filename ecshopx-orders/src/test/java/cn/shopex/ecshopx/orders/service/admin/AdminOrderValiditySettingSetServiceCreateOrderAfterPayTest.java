package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.RefundFreightAutoZyEventDispatchPublisher;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisWriteService;
import cn.shopex.ecshopx.orders.service.setting.OrdersErpSettingRedisReadService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminOrderValiditySettingSetServiceCreateOrderAfterPayTest {

	@Mock private OrderValiditySettingRedisWriteService writeService;
	@Mock private OrderValiditySettingRedisReadService readService;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrdersErpSettingRedisReadService erpReadService;
	@Mock private RefundFreightAutoZyEventDispatchPublisher refundPublisher;
	@InjectMocks private AdminOrderValiditySettingSetService service;

	@Test
	void missingSwitchDefaultsToCreateOrderFirst() {
		when(readService.readPlatformSetting(9L)).thenReturn(Map.of("create_order_after_pay", 0));
		service.setOrderSetting(9L, Map.of("order_cancel_time", 15));
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(writeService).writeCompanySettingJson(org.mockito.ArgumentMatchers.eq(9L), captor.capture());
		assertEquals(0, ((Number) captor.getValue().get("create_order_after_pay")).intValue());
	}

	@Test
	void enabledSwitchPersistsOne() {
		when(readService.readPlatformSetting(9L)).thenReturn(Map.of("create_order_after_pay", 1));
		Map<String, Object> input = new LinkedHashMap<>();
		input.put("order_cancel_time", 15);
		input.put("create_order_after_pay", 1);
		service.setOrderSetting(9L, input);
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(writeService).writeCompanySettingJson(org.mockito.ArgumentMatchers.eq(9L), captor.capture());
		assertEquals(1, ((Number) captor.getValue().get("create_order_after_pay")).intValue());
	}
}