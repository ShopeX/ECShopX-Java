package cn.shopex.ecshopx.orders.service.espier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrdersDelivery;
import cn.shopex.ecshopx.orders.domain.OrdersDeliveryItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrdersDeliveryItemsMapper;
import cn.shopex.ecshopx.orders.mapper.OrdersDeliveryMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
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
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NormalOrderEspierBatchDeliveryServiceResourceTest {

	private static final long COMPANY_ID = 1L;
	private static final long ORDER_ID = 9002L;
	private static final long ITEM_ROW_ID = 11L;

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OrdersDeliveryMapper ordersDeliveryMapper;
	@Mock private OrdersDeliveryItemsMapper ordersDeliveryItemsMapper;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private SupplierOrderMapper supplierOrderMapper;
	@Mock private NormalOrdersEspierDeliveryCorpResolver deliveryCorpResolver;
	@Mock private StringRedisTemplate stringRedisTemplate;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private NormalOrderEspierBatchDeliveryService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrdersDelivery.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrdersDeliveryItems.class);
	}

	@BeforeEach
	void setUp() {
		ValueOperations<String, String> vo = mock(ValueOperations.class);
		when(stringRedisTemplate.opsForValue()).thenReturn(vo);
		when(vo.get(any())).thenReturn("");
		when(normalOrdersMapper.selectOne(any())).thenReturn(orderRow());
		when(normalOrdersItemsMapper.selectList(any())).thenAnswer(inv -> List.of(lineSnapshot()));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(1);
		when(ordersDeliveryItemsMapper.insert(any(OrdersDeliveryItems.class))).thenReturn(1);
		doAnswer(
						inv -> {
							OrdersDelivery d = inv.getArgument(0);
							d.setOrdersDeliveryId(1L);
							return 1;
						})
				.when(ordersDeliveryMapper)
				.insert(any(OrdersDelivery.class));
		when(deliveryCorpResolver.resolveDeliveryCorpName(COMPANY_ID, "OTHER", 0L)).thenReturn("OTHER");
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY_ID))
				.thenReturn(false);

		service =
				new NormalOrderEspierBatchDeliveryService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						ordersDeliveryMapper,
						ordersDeliveryItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						deliveryCorpResolver,
						stringRedisTemplate);
		OrderResourceLineFactory lineFactory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		service.setOrderFulfillResourceService(
				new OrderFulfillResourceService(
						normalOrdersMapper, normalOrdersItemsMapper, lineFactory, stockPort));
	}

	@Test
	void batchUploadFulfillsShippedLines() {
		service.deliverBatchForUpload(COMPANY_ID, ORDER_ID, 0L, "OTHER", "YD002");
		verify(stockPort)
				.fulfillStock(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						argThat(lines -> lines.size() == 1 && lines.get(0).getQty() == 2));
	}

	@Test
	void batchUploadDeductFailurePropagatesForTransactionRollback() {
		doThrow(new ResourceException("扣账失败"))
				.when(stockPort)
				.fulfillStock(eq(COMPANY_ID), eq(ORDER_ID), any());
		assertThrows(
				ResourceException.class,
				() -> service.deliverBatchForUpload(COMPANY_ID, ORDER_ID, 0L, "OTHER", "YD002"));
	}

	private static NormalOrders orderRow() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setOrderStatus("PAYED");
		order.setAuditStatus("approved");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setOrderClass("normal");
		order.setUserId(1L);
		order.setLeftAftersalesNum(0);
		return order;
	}

	private static NormalOrdersItems lineSnapshot() {
		NormalOrdersItems line = new NormalOrdersItems();
		line.setId(ITEM_ROW_ID);
		line.setCompanyId(COMPANY_ID);
		line.setOrderId(ORDER_ID);
		line.setSupplierId(0);
		line.setItemId(16L);
		line.setGoodsId(16L);
		line.setNum(2);
		line.setItemName("self-sku");
		line.setDeliveryStatus("PENDING");
		line.setDeliveryItemNum(0);
		line.setCancelItemNum(0);
		line.setDistributorId(0L);
		line.setIsTotalStore(true);
		return line;
	}
}
