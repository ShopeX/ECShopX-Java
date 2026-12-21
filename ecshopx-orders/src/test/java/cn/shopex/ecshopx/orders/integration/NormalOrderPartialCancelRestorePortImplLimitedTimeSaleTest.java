package cn.shopex.ecshopx.orders.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrderPartialCancelRestorePortImplLimitedTimeSaleTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderCancelResourceReleaseService orderCancelResourceReleaseService;

	private NormalOrderPartialCancelRestorePortImpl port;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
	}

	@BeforeEach
	void setUp() {
		port =
				new NormalOrderPartialCancelRestorePortImpl(
						normalOrdersMapper, normalOrdersItemsMapper, orderCancelResourceReleaseService);
	}

	@Test
	void partialCancelRestore_onApprove_releasesAlreadyCanceledQty() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		port.partialCancelRestore(1L, 100L, true);

		verify(orderCancelResourceReleaseService).releaseAlreadyCanceledQty(1L, 100L);
	}

	@Test
	void partialCancelRestore_onReject_doesNotRelease() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		port.partialCancelRestore(1L, 100L, false);

		verify(orderCancelResourceReleaseService, never()).releaseAlreadyCanceledQty(1L, 100L);
	}
}
