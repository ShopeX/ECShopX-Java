package cn.shopex.ecshopx.orders.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderAutoAuditServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@Mock private OrderValiditySettingRedisReadService settingReadService;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderAuditApproveService approveService;
	@InjectMocks private OrderAutoAuditService service;

	@Test
	void approvesAllMatchingOrdersAtDueMinute() {
		when(settingReadService.listCompanyIdsWithSetting()).thenReturn(List.of(1L));
		when(settingReadService.getOrderSetting(1L))
				.thenReturn(
						Map.of(
								"order_audit_enabled", 1,
								"order_auto_audit_enabled", 1,
								"order_auto_audit_times", List.of("09:00:00")));
		when(normalOrdersMapper.selectList(any()))
				.thenReturn(List.of(pending(1001L, 0, "wxpay"), pending(1002L, 0, "wxpay")));
		int n = service.runOnce(LocalDateTime.of(2026, 12, 25, 9, 0, 10));
		assertEquals(2, n);
		verify(approveService).approve(1L, 1001L, "system", 0L, "system");
		verify(approveService).approve(1L, 1002L, "system", 0L, "system");
	}

	@Test
	void skipsWhenMinuteDoesNotMatch() {
		when(settingReadService.listCompanyIdsWithSetting()).thenReturn(List.of(1L));
		when(settingReadService.getOrderSetting(1L))
				.thenReturn(
						Map.of(
								"order_audit_enabled", 1,
								"order_auto_audit_enabled", 1,
								"order_auto_audit_times", List.of("09:00:00")));
		int n = service.runOnce(LocalDateTime.of(2026, 12, 25, 9, 1, 0));
		assertEquals(0, n);
		verify(approveService, never()).approve(eq(1L), anyLong(), eq("system"), eq(0L), eq("system"));
	}

	@Test
	void skipsCrossBorderAndOffline() {
		when(settingReadService.listCompanyIdsWithSetting()).thenReturn(List.of(1L));
		when(settingReadService.getOrderSetting(1L))
				.thenReturn(
						Map.of(
								"order_audit_enabled", 1,
								"order_auto_audit_enabled", 1,
								"order_auto_audit_times", List.of("09:00:00")));
		when(normalOrdersMapper.selectList(any()))
				.thenReturn(List.of(pending(2002L, 1, "wxpay"), pending(2003L, 0, "offline_pay")));
		int n = service.runOnce(LocalDateTime.of(2026, 12, 25, 9, 0, 0));
		assertEquals(0, n);
		verify(approveService, never()).approve(eq(1L), anyLong(), eq("system"), eq(0L), eq("system"));
	}

	private static NormalOrders pending(long orderId, int type, String payType) {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(orderId);
		order.setType(type);
		order.setPayType(payType);
		order.setOrderStatus("PAYED");
		order.setDeliveryStatus("PENDING");
		order.setAuditStatus("processing");
		return order;
	}
}