package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.NormalOrderDeliveryDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxOrderShippingDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrdersDelivery;
import cn.shopex.ecshopx.orders.domain.OrdersDeliveryItems;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.integration.notify.OrderDeliverySuccessNotifyPort;
import cn.shopex.ecshopx.orders.mapper.CompanyRelLogisticsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrdersDeliveryItemsMapper;
import cn.shopex.ecshopx.orders.mapper.OrdersDeliveryMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminNormalOrderDeliveryCoreServiceResourceTest {

	private static final long COMPANY_ID = 1L;
	private static final long ORDER_ID = 100L;
	private static final long ITEM_ROW_ID = 11L;

	@Mock
	private OrderStockResourcePort stockPort;

	@Mock
	private NormalOrdersMapper normalOrdersMapper;

	@Mock
	private NormalOrdersItemsMapper normalOrdersItemsMapper;

	@Mock
	private OrdersDeliveryMapper ordersDeliveryMapper;

	@Mock
	private OrdersDeliveryItemsMapper ordersDeliveryItemsMapper;

	@Mock
	private OrderAssociationsMapper orderAssociationsMapper;

	@Mock
	private CompanyRelLogisticsMapper companyRelLogisticsMapper;

	@Mock
	private SupplierOrderMapper supplierOrderMapper;

	@Mock
	private StringRedisTemplate stringRedisTemplate;

	@Mock
	private OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;

	@Mock
	private ApplicationEventPublisher applicationEventPublisher;

	@Mock
	private OrderProcessLogPublishPort orderProcessLogPublishPort;

	@Mock
	private OrderDeliverySuccessNotifyPort orderDeliverySuccessNotifyPort;

	@Mock
	private TradeMapper tradeMapper;

	@Mock
	private WxOrderShippingDispatchPublisher wxOrderShippingDispatchPublisher;

	@Mock
	private ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher;

	@Mock
	private NormalOrderDeliveryDispatchPublisher normalOrderDeliveryDispatchPublisher;

	@Mock
	private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private AdminNormalOrderDeliveryCoreService deliveryService;

	private final AtomicInteger deliveredQty = new AtomicInteger();

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		TableInfoHelper.initTableInfo(assistant, OrdersDelivery.class);
		TableInfoHelper.initTableInfo(assistant, OrdersDeliveryItems.class);
		TableInfoHelper.initTableInfo(assistant, Trade.class);
	}

	@BeforeEach
	void setUp() {
		deliveredQty.set(0);
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}

		ValueOperations<String, String> vo = mock(ValueOperations.class);
		when(stringRedisTemplate.opsForValue()).thenReturn(vo);
		when(vo.get(any())).thenReturn("");
		when(orderValiditySettingRedisReadService.readPlatformSetting(any(Long.class)))
				.thenReturn(Map.of("order_finish_time", 7));
		when(companyRelLogisticsMapper.selectOne(any())).thenReturn(null);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		when(ordersDeliveryItemsMapper.insert(any(OrdersDeliveryItems.class))).thenReturn(1);
		doAnswer(
						inv -> {
							OrdersDelivery d = inv.getArgument(0);
							d.setOrdersDeliveryId(1L);
							return 1;
						})
				.when(ordersDeliveryMapper)
				.insert(any(OrdersDelivery.class));
		doAnswer(
						inv -> {
							deliveredQty.addAndGet(2);
							return 1;
						})
				.when(normalOrdersItemsMapper)
				.update(any(), any());

		Trade trade = new Trade();
		trade.setTradeId("tr-fulfill-1");
		when(tradeMapper.selectList(any())).thenReturn(List.of(trade));

		when(normalOrdersMapper.selectOne(any())).thenAnswer(inv -> orderRow());
		when(orderAssociationsMapper.selectOne(any())).thenReturn(assocRow());
		when(normalOrdersItemsMapper.selectOne(any())).thenAnswer(inv -> lineSnapshot());
		when(normalOrdersItemsMapper.selectList(any())).thenAnswer(inv -> List.of(lineSnapshot()));
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY_ID))
				.thenReturn(false);

		deliveryService = newDeliveryService();
		OrderResourceLineFactory lineFactory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		OrderFulfillResourceService fulfillResourceService =
				new OrderFulfillResourceService(
						normalOrdersMapper, normalOrdersItemsMapper, lineFactory, stockPort);
		deliveryService.setOrderFulfillResourceService(fulfillResourceService);
	}

	@AfterEach
	void tearDown() {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void partialDeliveryFulfillsOnlyThisIncrement() {
		runDelivery();
		verify(stockPort).fulfillStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 2));
	}

	@Test
	void repeatedDeliveryDoesNotFulfillTwice() {
		runDelivery();
		assertThrows(ResourceException.class, this::runDelivery);
		verify(stockPort, times(1)).fulfillStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void casZeroRowsFailsFulfillWithoutDeductingStock() {
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(0);
		assertThrows(ResourceException.class, this::runDelivery);
		verify(stockPort, never()).fulfillStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void splitShipOfSkuDoesNotFulfillRemainingGiftLine() {
		when(normalOrdersItemsMapper.selectOne(any())).thenAnswer(inv -> lineSnapshot());
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(inv -> List.of(lineSnapshot(), giftSnapshot()));

		runDelivery();

		verify(stockPort)
				.fulfillStock(
						eq(1L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getOrderItemId() == ITEM_ROW_ID
												&& lines.get(0).getQty() == 2
												&& !lines.get(0).isGift()));
	}

	private void runDelivery() {
		TransactionTemplate tt = new TransactionTemplate(syncFiringTxManager());
		tt.executeWithoutResult(status -> deliveryService.deliveryNormalPhysical(shipTwoOfThree(), null, "normal"));
	}

	private AdminNormalOrderDeliveryCoreService newDeliveryService() {
		return new AdminNormalOrderDeliveryCoreService(
				normalOrdersMapper,
				normalOrdersItemsMapper,
				ordersDeliveryMapper,
				ordersDeliveryItemsMapper,
				orderAssociationsMapper,
				companyRelLogisticsMapper,
				supplierOrderMapper,
				stringRedisTemplate,
				orderValiditySettingRedisReadService,
				applicationEventPublisher,
				orderProcessLogPublishPort,
				orderDeliverySuccessNotifyPort,
				tradeMapper,
				new ObjectMapper(),
				wxOrderShippingDispatchPublisher,
				thirdPartyTradeUpdateDispatchPublisher,
				normalOrderDeliveryDispatchPublisher);
	}

	private static Map<String, Object> shipTwoOfThree() {
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("company_id", COMPANY_ID);
		params.put("order_id", ORDER_ID);
		params.put("supplier_id", 0);
		params.put("delivery_type", "sep");
		params.put("delivery_corp", "SF");
		params.put("delivery_code", "SF001");
		params.put("sepInfo", "[{\"id\":11,\"delivery_num\":\"2\"}]");
		params.put("delivery_num", 2);
		return params;
	}

	private NormalOrders orderRow() {
		NormalOrders orderRow = new NormalOrders();
		orderRow.setOrderId(ORDER_ID);
		orderRow.setCompanyId(COMPANY_ID);
		orderRow.setReceiptType("logistics");
		orderRow.setOrderClass("normal");
		orderRow.setOrderStatus("PAYED");
		orderRow.setAuditStatus("approved");
		orderRow.setCancelStatus("NO_APPLY_CANCEL");
		orderRow.setDeliveryStatus(deliveredQty.get() > 0 ? "PARTAIL" : "PENDING");
		orderRow.setUserId(55L);
		orderRow.setLeftAftersalesNum(0);
		return orderRow;
	}

	private OrderAssociations assocRow() {
		OrderAssociations assoc = new OrderAssociations();
		assoc.setCompanyId(COMPANY_ID);
		assoc.setOrderId(ORDER_ID);
		assoc.setUserId(55L);
		assoc.setOrderClass("normal");
		return assoc;
	}

	private NormalOrdersItems lineSnapshot() {
		NormalOrdersItems line = new NormalOrdersItems();
		line.setId(ITEM_ROW_ID);
		line.setCompanyId(COMPANY_ID);
		line.setOrderId(ORDER_ID);
		line.setNum(3);
		line.setDeliveryItemNum(deliveredQty.get());
		line.setCancelItemNum(0);
		line.setDeliveryStatus(deliveredQty.get() >= 3 ? "DONE" : "PENDING");
		line.setSupplierId(0);
		line.setGoodsId(1L);
		line.setItemId(16L);
		line.setItemName("sku");
		line.setDistributorId(0L);
		line.setIsTotalStore(true);
		return line;
	}

	private NormalOrdersItems giftSnapshot() {
		NormalOrdersItems gift = new NormalOrdersItems();
		gift.setId(12L);
		gift.setCompanyId(COMPANY_ID);
		gift.setOrderId(ORDER_ID);
		gift.setNum(1);
		gift.setDeliveryItemNum(0);
		gift.setCancelItemNum(0);
		gift.setDeliveryStatus("PENDING");
		gift.setSupplierId(0);
		gift.setGoodsId(2L);
		gift.setItemId(17L);
		gift.setItemName("gift");
		gift.setDistributorId(0L);
		gift.setIsTotalStore(true);
		gift.setOrderItemType("gift");
		return gift;
	}

	private static PlatformTransactionManager syncFiringTxManager() {
		return new PlatformTransactionManager() {
			@Override
			public TransactionStatus getTransaction(TransactionDefinition definition)
					throws TransactionException {
				if (TransactionSynchronizationManager.isSynchronizationActive()) {
					throw new IllegalStateException("nested tx not expected in unit test");
				}
				TransactionSynchronizationManager.initSynchronization();
				return new SimpleTransactionStatus(true);
			}

			@Override
			public void commit(TransactionStatus status) throws TransactionException {
				try {
					if (TransactionSynchronizationManager.isSynchronizationActive()) {
						for (TransactionSynchronization s :
								TransactionSynchronizationManager.getSynchronizations()) {
							s.afterCommit();
						}
					}
				} finally {
					if (TransactionSynchronizationManager.isSynchronizationActive()) {
						TransactionSynchronizationManager.clearSynchronization();
					}
				}
			}

			@Override
			public void rollback(TransactionStatus status) throws TransactionException {
				if (TransactionSynchronizationManager.isSynchronizationActive()) {
					TransactionSynchronizationManager.clearSynchronization();
				}
			}
		};
	}
}
