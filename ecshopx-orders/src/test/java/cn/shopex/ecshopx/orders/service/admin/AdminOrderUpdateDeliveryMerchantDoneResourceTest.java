package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrdersDelivery;
import cn.shopex.ecshopx.orders.mapper.CompanyRelLogisticsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrdersDeliveryMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminOrderUpdateDeliveryMerchantDoneResourceTest {

	private static final long COMPANY_ID = 100L;
	private static final long ORDER_ID = 200L;

	@Mock private OrdersDeliveryMapper ordersDeliveryMapper;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private CompanyRelLogisticsMapper companyRelLogisticsMapper;
	@Mock private StringRedisTemplate stringRedisTemplate;
	@Mock private AdminSelfDeliveryStaffFeeService adminSelfDeliveryStaffFeeService;
	@Mock private OrderProcessLogPublishPort orderProcessLogPublishPort;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private AdminOrderUpdateDeliveryService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrdersDelivery.class);
	}

	@BeforeEach
	void setUp() {
		OrdersDelivery delivery = new OrdersDelivery();
		delivery.setOrdersDeliveryId(888L);
		delivery.setCompanyId(COMPANY_ID);
		delivery.setOrderId(ORDER_ID);
		when(ordersDeliveryMapper.selectOne(any())).thenReturn(delivery);

		NormalOrders order = merchantOrder();
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(1);
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY_ID))
				.thenReturn(false);

		service =
				new AdminOrderUpdateDeliveryService(
						ordersDeliveryMapper,
						normalOrdersMapper,
						companyRelLogisticsMapper,
						stringRedisTemplate,
						adminSelfDeliveryStaffFeeService,
						orderProcessLogPublishPort);
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		service.setOrderFulfillResourceService(
				new OrderFulfillResourceService(
						normalOrdersMapper, normalOrdersItemsMapper, factory, stockPort));
	}

	@Test
	void merchantDoneFulfillsRemainingWhenShipDidNotDeduct() {
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(unfulfilledLine()));

		service.updateDelivery(COMPANY_ID, 42L, "888", doneParams());

		verify(stockPort)
				.fulfillStock(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						argThat(lines -> lines.size() == 1 && lines.get(0).getQty() == 2));
	}

	@Test
	void merchantDoneDoesNotDeductTwiceWhenShipAlreadyFulfilled() {
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(alreadyFulfilledLine()));

		service.updateDelivery(COMPANY_ID, 42L, "888", doneParams());

		verify(stockPort, never()).fulfillStock(eq(COMPANY_ID), eq(ORDER_ID), any());
	}

	private static Map<String, Object> doneParams() {
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("self_delivery_status", "DONE");
		return params;
	}

	private static NormalOrders merchantOrder() {
		NormalOrders order = new NormalOrders();
		order.setOrderId(ORDER_ID);
		order.setCompanyId(COMPANY_ID);
		order.setReceiptType("merchant");
		order.setOrderClass("normal");
		order.setSelfDeliveryFee(100);
		return order;
	}

	private static NormalOrdersItems unfulfilledLine() {
		NormalOrdersItems line = baseLine();
		line.setDeliveryItemNum(0);
		return line;
	}

	private static NormalOrdersItems alreadyFulfilledLine() {
		NormalOrdersItems line = baseLine();
		line.setDeliveryItemNum(2);
		return line;
	}

	private static NormalOrdersItems baseLine() {
		NormalOrdersItems line = new NormalOrdersItems();
		line.setId(11L);
		line.setCompanyId(COMPANY_ID);
		line.setOrderId(ORDER_ID);
		line.setNum(2);
		line.setCancelItemNum(0);
		line.setItemId(16L);
		line.setGoodsId(16L);
		line.setItemName("sku");
		line.setDistributorId(0L);
		line.setIsTotalStore(true);
		return line;
	}
}
