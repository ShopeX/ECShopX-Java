package cn.shopex.ecshopx.orders.service.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderRulePoolSplitPersisterTest {

	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;

	@InjectMocks private OrderRulePoolSplitPersister persister;

	@BeforeAll
	static void initMybatisPlusLambdaCache() {
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(new MybatisConfiguration(), ""), NormalOrdersItems.class);
	}

	@Test
	void zitiDistributorFreezeWritesStorePoolNumEqualToQty() {
		OrderResourceLine line =
				new OrderResourceLine(11L, 100L, 2, "DISTRIBUTOR", 10004L, 0L, 0, "ziti", "normal", false, false);
		persister.persist(38L, 100L, List.of(line));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> captor =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper).update(isNull(), captor.capture());
		assertThat(captor.getValue().getParamNameValuePairs().values()).contains(2, false);
		assertThat(line.getStorePoolNum()).isEqualTo(2);
		assertThat(line.isStorePoolSplitPersisted()).isTrue();
	}

	@Test
	void shopadminPlatformFreezeWritesZeroStorePoolAndTotalStore() {
		OrderResourceLine line =
				new OrderResourceLine(12L, 100L, 3, "PLATFORM", 10004L, 0L, 0, "logistics", "shopadmin", false, false);
		persister.persist(38L, 100L, List.of(line));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> captor =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper).update(isNull(), captor.capture());
		assertThat(captor.getValue().getParamNameValuePairs().values()).contains(0, true);
		assertThat(line.getStorePoolNum()).isEqualTo(0);
		assertThat(line.isStorePoolSplitPersisted()).isTrue();
	}

	@Test
	void giftAndNormalSameSkuDoNotCrossUpdateWhenOrderItemIdMissing() {
		OrderResourceLine normal =
				new OrderResourceLine(0L, 100L, 2, "DUAL", 10004L, 0L, 1, "logistics", "normal", false, false);
		OrderResourceLine gift =
				new OrderResourceLine(0L, 100L, 1, "DUAL", 10004L, 0L, 1, "logistics", "normal", false, true);
		persister.persist(38L, 100L, List.of(normal, gift));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> captor =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper, times(2)).update(isNull(), captor.capture());
		List<LambdaUpdateWrapper<NormalOrdersItems>> updates = captor.getAllValues();
		assertThat(updates.get(0).getSqlSegment()).contains("item_id").contains("order_item_type");
		assertThat(updates.get(0).getParamNameValuePairs().values()).contains("normal");
		assertThat(updates.get(1).getSqlSegment()).contains("item_id").contains("order_item_type");
		assertThat(updates.get(1).getParamNameValuePairs().values()).contains("gift");
	}
}
