package cn.shopex.ecshopx.orders.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesDetail;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesDetailMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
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

@ExtendWith(MockitoExtension.class)
class NormalOrderPartialCancelRestorePortImplStorePoolTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	@Mock AftersalesDetailMapper aftersalesDetailMapper;

	private NormalOrderPartialCancelRestorePortImpl port;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), AftersalesDetail.class);
	}

	@BeforeEach
	void setUp() {
		port =
				new NormalOrderPartialCancelRestorePortImpl(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderCancelResourceReleaseService,
						aftersalesDetailMapper);
	}

	@Test
	void partialCancelRestore_onApprove_releasesByCancelQty() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setOrderId(200L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		AftersalesDetail detail = new AftersalesDetail();
		detail.setSubOrderId(21L);
		detail.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(detail));

		port.partialCancelRestore(38L, 200L, true, 8001L);

		verify(orderCancelResourceReleaseService)
				.releaseAlreadyCanceledQty(eq(38L), eq(200L), eq(Map.of(21L, 2)));
	}
}
