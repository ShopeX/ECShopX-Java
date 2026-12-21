package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.normal.NormalOrderConfirmReceiptAfterCommitService;
import cn.shopex.ecshopx.orders.service.normal.NormalOrderConfirmReceiptTransactionService;
import cn.shopex.ecshopx.orders.service.normal.NormalOrdersServiceOrderDataAssembler;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminNormalOrderConfirmReceiptResourceTest {

	private static final long COMPANY_ID = 100L;
	private static final long ORDER_ID = 200L;

	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private SupplierOrderMapper supplierOrderMapper;
	@Mock private NormalOrdersServiceOrderDataAssembler assembler;
	@Mock private OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	@Mock private NormalOrderConfirmReceiptAfterCommitService afterCommitService;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private AdminNormalOrderConfirmReceiptService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), SupplierOrder.class);
	}

	@BeforeEach
	void setUp() {
		OrderAssociations assoc = new OrderAssociations();
		assoc.setCompanyId(COMPANY_ID);
		assoc.setOrderId(ORDER_ID);
		assoc.setOrderType("normal");
		when(orderAssociationsMapper.selectList(any())).thenReturn(List.of(assoc));

		NormalOrders order = merchantWaitConfirmOrder();
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(normalOrdersItemsMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(1);
		when(supplierOrderMapper.selectCount(any())).thenReturn(0L);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		when(orderValiditySettingRedisReadService.readPlatformSetting(COMPANY_ID))
				.thenReturn(Map.of("latest_aftersale_time", 7));
		when(assembler.toServiceOrderData(any()))
				.thenReturn(
						Map.of(
								"order_status",
								"WAIT_BUYER_CONFIRM",
								"delivery_status",
								"DONE",
								"cancel_status",
								"NO_APPLY_CANCEL"));
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY_ID))
				.thenReturn(false);

		NormalOrderConfirmReceiptTransactionService transactionService =
				new NormalOrderConfirmReceiptTransactionService(
						normalOrdersItemsMapper,
						supplierOrderMapper,
						orderAssociationsMapper,
						normalOrdersMapper);
		service =
				new AdminNormalOrderConfirmReceiptService(
						orderAssociationsMapper,
						normalOrdersMapper,
						normalOrdersItemsMapper,
						assembler,
						orderValiditySettingRedisReadService,
						transactionService,
						afterCommitService);
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		OrderFulfillResourceService fulfill =
				new OrderFulfillResourceService(
						normalOrdersMapper, normalOrdersItemsMapper, factory, stockPort);
		transactionService.setOrderFulfillResourceService(fulfill);
	}

	@Test
	void confirmReceiptFulfillsRemainingWhenShipDidNotDeduct() {
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(unfulfilledLine()));
		when(normalOrdersMapper.selectOne(any())).thenReturn(merchantWaitConfirmOrder());

		service.confirmReceipt(COMPANY_ID, 9L, String.valueOf(ORDER_ID));

		verify(stockPort)
				.fulfillStock(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						argThat(lines -> lines.size() == 1 && lines.get(0).getQty() == 2));
	}

	@Test
	void confirmReceiptDoesNotDeductTwiceWhenShipAlreadyFulfilled() {
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(alreadyFulfilledLine()));
		when(normalOrdersMapper.selectOne(any())).thenReturn(merchantWaitConfirmOrder());

		service.confirmReceipt(COMPANY_ID, 9L, String.valueOf(ORDER_ID));

		verify(stockPort, never()).fulfillStock(eq(COMPANY_ID), eq(ORDER_ID), any());
	}

	private static NormalOrders merchantWaitConfirmOrder() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setReceiptType("merchant");
		order.setOrderClass("normal");
		order.setOrderStatus("WAIT_BUYER_CONFIRM");
		order.setDeliveryStatus("DONE");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setUserId(55L);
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
		line.setUserId(55L);
		return line;
	}
}
