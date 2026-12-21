package cn.shopex.ecshopx.orders.service.resource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderFulfillResourceServiceMissingOrderTest {

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
	}

	@Test
	void fulfillRemainingFailsWhenOrderMissing() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		OrderFulfillResourceService service = newService(stockPort);

		assertThrows(ResourceException.class, () -> service.fulfillRemaining(1L, 100L));
	}

	@Test
	void fulfillRemainingFailsWhenItemsMissing() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of());
		OrderFulfillResourceService service = newService(stockPort);

		assertThrows(ResourceException.class, () -> service.fulfillRemaining(1L, 100L));
	}

	@Test
	void fulfillClaimedFailsWhenStockPortMissing() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		order.setOrderClass("normal");
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setCompanyId(1L);
		item.setOrderId(100L);
		item.setNum(2);
		item.setDeliveryItemNum(0);
		item.setCancelItemNum(0);
		item.setItemId(16L);
		item.setDistributorId(0L);
		item.setIsTotalStore(true);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(1);
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(false);

		OrderFulfillResourceService service = newService(null);

		assertThrows(
				ResourceException.class, () -> service.casAndFulfillIncrements(1L, 100L, Map.of(11L, 2)));
	}

	private OrderFulfillResourceService newService(OrderStockResourcePort port) {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(false);
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		return new OrderFulfillResourceService(
				normalOrdersMapper, normalOrdersItemsMapper, factory, port);
	}
}
