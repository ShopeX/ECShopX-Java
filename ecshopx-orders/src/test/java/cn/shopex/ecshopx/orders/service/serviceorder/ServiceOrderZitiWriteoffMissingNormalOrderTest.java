package cn.shopex.ecshopx.orders.service.serviceorder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.WxOrderShippingDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.ServiceOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.ServiceOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.SubOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.normal.MemberConsumptionOnNormalOrderFinishService;
import cn.shopex.ecshopx.orders.service.normal.NormalOrderBrokerageOnFinishService;
import cn.shopex.ecshopx.orders.service.normal.OrdersRelChinaumspayDivisionWriteService;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceServiceTestSupport;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ServiceOrderZitiWriteoffMissingNormalOrderTest {

	@Mock private ServiceOrdersMapper serviceOrdersMapper;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private SubOrdersMapper subOrdersMapper;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private TradeMapper tradeMapper;
	@Mock private NormalOrderBrokerageOnFinishService normalOrderBrokerageOnFinishService;
	@Mock private MemberConsumptionOnNormalOrderFinishService memberConsumptionOnNormalOrderFinishService;
	@Mock private OrdersRelChinaumspayDivisionWriteService ordersRelChinaumspayDivisionWriteService;
	@Mock private ApplicationEventPublisher applicationEventPublisher;
	@Mock private WxOrderShippingDispatchPublisher wxOrderShippingDispatchPublisher;

	private ServiceOrderZitiWriteoffService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, ServiceOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
	}

	@BeforeEach
	void setUp() {
		service =
				new ServiceOrderZitiWriteoffService(
						serviceOrdersMapper,
						orderAssociationsMapper,
						subOrdersMapper,
						normalOrdersMapper,
						tradeMapper,
						normalOrderBrokerageOnFinishService,
						memberConsumptionOnNormalOrderFinishService,
						ordersRelChinaumspayDivisionWriteService,
						applicationEventPublisher,
						wxOrderShippingDispatchPublisher);
		service.setOrderFulfillResourceService(
				OrderFulfillResourceServiceTestSupport.real(normalOrdersMapper, normalOrdersItemsMapper));
	}

	@Test
	void writeoffFailsWhenNormalOrderMissing() {
		ServiceOrders svc = new ServiceOrders();
		svc.setCompanyId(1L);
		svc.setOrderId(500L);
		svc.setUserId(77L);
		when(serviceOrdersMapper.selectOne(any())).thenReturn(svc);
		when(serviceOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		when(subOrdersMapper.selectList(any())).thenReturn(java.util.List.of());
		when(normalOrdersMapper.selectOne(any())).thenReturn(null);
		OrderAssociations reloaded = new OrderAssociations();
		reloaded.setCompanyId(1L);
		reloaded.setOrderId(500L);
		when(orderAssociationsMapper.selectOne(any())).thenReturn(reloaded);
		when(tradeMapper.selectList(any())).thenReturn(java.util.List.of());

		assertThrows(
				ResourceException.class,
				() -> service.orderZitiWriteoffForAdmin(1L, 500L, 42L, false, ""));
	}
}
