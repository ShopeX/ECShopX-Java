package cn.shopex.ecshopx.orders.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderAuditPaySuccessWriterTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderValiditySettingRedisReadService settingReadService;
	@InjectMocks private OrderAuditPaySuccessWriter writer;

	@Test
	void normalPayedWritesProcessingWhenAuditEnabled() {
		NormalOrders order = payed(0, "wxpay", "PAYED", "PAYED");
		order.setAuditStatus("approved");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(settingReadService.getOrderSetting(1L)).thenReturn(Map.of("order_audit_enabled", 1));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		assertEquals("processing", writer.applyWhenFulfillable(1L, 1001L));
		verify(normalOrdersMapper).update(org.mockito.ArgumentMatchers.isNull(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void auditDisabledWritesApproved() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(payed(0, "wxpay", "PAYED", "PAYED"));
		when(settingReadService.getOrderSetting(1L)).thenReturn(Map.of("order_audit_enabled", 0));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		assertEquals("approved", writer.applyWhenFulfillable(1L, 1001L));
	}

	@Test
	void groupsWaitingDoesNotWrite() {
		when(normalOrdersMapper.selectOne(any()))
				.thenReturn(payed(0, "wxpay", "WAIT_GROUPS_SUCCESS", "PAYED"));
		assertEquals("processing", writer.applyWhenFulfillable(1L, 1001L));
		verify(normalOrdersMapper, never()).update(any(), any());
	}

	@Test
	void presaleDepositDoesNotWrite() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(payed(0, "wxpay", "NOTPAY", "ADVANCE_PAY"));
		assertEquals("processing", writer.applyWhenFulfillable(1L, 1001L));
		verify(normalOrdersMapper, never()).update(any(), any());
	}

	@Test
	void shopadminDoneWritesApproved() {
		NormalOrders order = payed(0, "wxpay", "DONE", "PAYED");
		order.setOrderClass("shopadmin");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		assertEquals("approved", writer.applyWhenFulfillable(1L, 1001L));
		verify(settingReadService, never()).getOrderSetting(1L);
	}

	@Test
	void crossBorderAlwaysProcessing() {
		NormalOrders order = payed(1, "wxpay", "PAYED", "PAYED");
		order.setAuditStatus("approved");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		assertEquals("processing", writer.applyWhenFulfillable(1L, 1001L));
		verify(settingReadService, never()).getOrderSetting(1L);
	}

	@Test
	void offlinePayDoesNotUpdate() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(payed(0, "offline_pay", "PAYED", "PAYED"));
		assertEquals("processing", writer.applyWhenFulfillable(1L, 1001L));
		verify(normalOrdersMapper, never()).update(any(), any());
	}

	private static NormalOrders payed(int type, String payType, String orderStatus, String payStatus) {
		NormalOrders order = new NormalOrders();
		order.setOrderId(1001L);
		order.setCompanyId(1L);
		order.setType(type);
		order.setPayType(payType);
		order.setOrderStatus(orderStatus);
		order.setPayStatus(payStatus);
		order.setAuditStatus("processing");
		return order;
	}
}