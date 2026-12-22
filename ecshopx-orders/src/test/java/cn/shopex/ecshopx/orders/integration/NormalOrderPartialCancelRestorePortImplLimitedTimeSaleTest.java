package cn.shopex.ecshopx.orders.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesDetail;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesDetailMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

@ExtendWith(MockitoExtension.class)
class NormalOrderPartialCancelRestorePortImplLimitedTimeSaleTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	@Mock AftersalesDetailMapper aftersalesDetailMapper;

	private NormalOrderPartialCancelRestorePortImpl port;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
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
	void partialCancelRestore_onApprove_releasesAlreadyCanceledQty() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		AftersalesDetail detail = new AftersalesDetail();
		detail.setSubOrderId(11L);
		detail.setNum(1);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(detail));

		port.partialCancelRestore(1L, 100L, true, 9001L);

		verify(orderCancelResourceReleaseService).releaseAlreadyCanceledQty(eq(1L), eq(100L), eq(Map.of(11L, 1)));
	}

	@Test
	void partialCancelRestore_onReject_doesNotRelease() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		port.partialCancelRestore(1L, 100L, false);

		verify(orderCancelResourceReleaseService, never()).releaseAlreadyCanceledQty(eq(1L), eq(100L), any());
	}

	@Test
	void partialCancelRestore_onReject_keepsPreviouslyApprovedCancelItemNum() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setCancelItemNum(3);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		AftersalesDetail rejected = new AftersalesDetail();
		rejected.setSubOrderId(11L);
		rejected.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(rejected));

		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);

		port.partialCancelRestore(1L, 100L, false, 9002L);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper).update(eq(null), cap.capture());
		assertThat(cap.getValue().getSqlSet()).contains("cancel_item_num");
		assertThat(cap.getValue().getParamNameValuePairs().values()).contains(1);
		assertThat(cap.getValue().getParamNameValuePairs().values()).doesNotContain(0);
	}

	@Test
	void partialCancelRestore_onReject_treatsNullCancelAndDeliveryQtyAsZero() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setCancelItemNum(null);
		item.setDeliveryItemNum(null);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(eq(null), any()))
				.thenAnswer(
						invocation -> {
							LambdaUpdateWrapper<NormalOrdersItems> wrapper = invocation.getArgument(1);
							String sql = String.valueOf(wrapper.getSqlSegment());
							boolean cancelNullSafe =
									sql.contains("IFNULL(cancel_item_num,0) =")
											|| sql.contains("IFNULL(cancel_item_num, 0) =");
							boolean deliveryNullSafe =
									sql.contains("IFNULL(delivery_item_num,0) =")
											|| sql.contains("IFNULL(delivery_item_num, 0) =");
							return cancelNullSafe && deliveryNullSafe ? 1 : 0;
						});
		AftersalesDetail rejected = new AftersalesDetail();
		rejected.setSubOrderId(11L);
		rejected.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(rejected));

		port.partialCancelRestore(1L, 100L, false, 9002L);

		verify(normalOrdersItemsMapper).update(eq(null), any());
		verify(normalOrdersItemsMapper, never()).selectOne(any());
	}

	@Test
	void partialCancelRestore_onReject_serializesWithCurrentCancelAndDeliveryQty() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setCancelItemNum(3);
		item.setDeliveryItemNum(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);
		AftersalesDetail rejected = new AftersalesDetail();
		rejected.setSubOrderId(11L);
		rejected.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(rejected));

		port.partialCancelRestore(1L, 100L, false, 9002L);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper).update(eq(null), cap.capture());
		String where = String.valueOf(cap.getValue().getSqlSegment());
		assertThat(where).contains("cancel_item_num");
		assertThat(where).contains("delivery_item_num");
		assertThat(cap.getValue().getParamNameValuePairs().values()).contains(3, 1);
	}

	@Test
	void partialCancelRestore_onReject_rereadsWhenConditionalUpdateAffectsZeroRows() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		NormalOrdersItems stale = new NormalOrdersItems();
		stale.setId(11L);
		stale.setOrderId(100L);
		stale.setCompanyId(1L);
		stale.setCancelItemNum(3);
		stale.setDeliveryItemNum(0);
		NormalOrdersItems fresh = new NormalOrdersItems();
		fresh.setId(11L);
		fresh.setOrderId(100L);
		fresh.setCompanyId(1L);
		fresh.setCancelItemNum(3);
		fresh.setDeliveryItemNum(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(stale));
		when(normalOrdersItemsMapper.selectOne(any())).thenReturn(fresh);
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(0, 1);
		AftersalesDetail rejected = new AftersalesDetail();
		rejected.setSubOrderId(11L);
		rejected.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(rejected));

		port.partialCancelRestore(1L, 100L, false, 9002L);

		verify(normalOrdersItemsMapper).selectOne(any());
		verify(normalOrdersItemsMapper, times(2)).update(eq(null), any());
	}

	@Test
	void partialCancelRestore_onReject_failsVisibleWhenConditionalUpdateKeepsMissing() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setCancelItemNum(3);
		item.setDeliveryItemNum(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.selectOne(any())).thenReturn(item);
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(0);
		AftersalesDetail rejected = new AftersalesDetail();
		rejected.setSubOrderId(11L);
		rejected.setNum(2);
		when(aftersalesDetailMapper.selectList(any())).thenReturn(List.of(rejected));

		assertThatThrownBy(() -> port.partialCancelRestore(1L, 100L, false, 9002L))
				.isInstanceOf(cn.shopex.ecshopx.common.exception.ResourceException.class);
	}
}
