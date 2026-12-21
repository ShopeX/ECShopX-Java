package cn.shopex.ecshopx.orders.service.resource;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;

/** 单测构造真实履约服务，避免入口在缺少 bean 时跳过扣账。 */
public final class OrderFulfillResourceServiceTestSupport {

	private OrderFulfillResourceServiceTestSupport() {}

	public static OrderFulfillResourceService mockNoop() {
		return mock(OrderFulfillResourceService.class);
	}

	public static OrderFulfillResourceService real(
			NormalOrdersMapper normalOrdersMapper, NormalOrdersItemsMapper normalOrdersItemsMapper) {
		return real(normalOrdersMapper, normalOrdersItemsMapper, mock(OrderStockResourcePort.class));
	}

	public static OrderFulfillResourceService real(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderStockResourcePort stockPort) {
		OnlineInventoryRuleConsumerPort rule = mock(OnlineInventoryRuleConsumerPort.class);
		lenient().when(rule.isOnlineInventoryRuleConsumerEnabled(anyLong())).thenReturn(false);
		OrderResourceLineFactory factory = new OrderResourceLineFactory(normalOrdersItemsMapper, rule);
		return new OrderFulfillResourceService(
				normalOrdersMapper, normalOrdersItemsMapper, factory, stockPort);
	}
}
