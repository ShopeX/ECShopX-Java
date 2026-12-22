package cn.shopex.ecshopx.orders.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PointsmallNormalOrderServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
	}

	@Mock
	NormalOrdersMapper normalOrdersMapper;
	@Mock
	OrderAssociationsMapper orderAssociationsMapper;
	@Mock
	OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	@Mock
	OrderProcessLogPublishPort orderProcessLogPublishPort;

	@InjectMocks
	PointsmallNormalOrderService service;

	@Test
	void unpaidCancelReleasesFrozenResourcesWithoutRestoringBookStock() {
		NormalOrders o = makePointsmallOrder(100L, 1L, 10L, 50);
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(o));

		service.scheduleCancelOrders();

		verify(orderCancelResourceReleaseService).cancelRemainingAndRelease(o);
	}

	@Test
	@DisplayName("plan§5 §3 1、2 阈值与 filter")
	@SuppressWarnings("unchecked")
	void scheduleCancelOrders_queryFilter_pointsmallNoOrderType() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		service.scheduleCancelOrders();
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).selectCount(cap.capture());
		String seg = cap.getAllValues().get(0).getSqlSegment();
		assertThat(seg).contains("order_status");
		assertThat(seg).contains("order_class");
		assertThat(seg).contains("auto_cancel_time");
		assertThat(seg).contains("UNSIGNED");
		assertThat(seg).doesNotContain("order_type");
		verify(normalOrdersMapper, never()).selectList(any());
	}

	@Test
	@SuppressWarnings("unchecked")
	void leftoverRetryQueryIsBoundedWithoutAgingOut() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		service.scheduleCancelOrders();
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(orderCancelResourceReleaseService).retryCanceledLeftoverReleases(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getValue().getSqlSegment())
						+ String.valueOf(cap.getValue().getParamNameValuePairs());
		assertThat(leftoverSql).contains("cancel_item_num");
		assertThat(leftoverSql).doesNotContain("cancel_resource_pending");
		assertThat(leftoverSql).contains("pointsmall");
		assertThat(leftoverSql).doesNotContain("update_time");
	}

	@Test
	@DisplayName("plan§5 §3 3 早退出")
	void scheduleCancelOrders_totalZero_returnsZero() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		int result = service.scheduleCancelOrders();
		assertThat(result).isEqualTo(0);
		verify(normalOrdersMapper, never()).selectList(any());
		verify(normalOrdersMapper, never()).update(any(), any());
		verify(orderCancelResourceReleaseService, never()).cancelRemainingAndRelease(any(NormalOrders.class));
	}

	@Test
	@DisplayName("plan§5 §3 4、6、6.1、6.2 分页与循环")
	void scheduleCancelOrders_pagination_usesLimit20() {
		NormalOrders o = makePointsmallOrder(1L, 1L, 10L, 5);
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(o));
		service.scheduleCancelOrders();
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(1)).selectList(cap.capture());
		assertThat(cap.getValue().getSqlSegment()).contains("LIMIT 20");
	}

	@Test
	@DisplayName("plan§5 §3 6、7 累计返回（多页）")
	void scheduleCancelOrders_multiPage_sumsCancelledCount() {
		List<NormalOrders> page1 = IntStream.rangeClosed(1, 20)
				.mapToObj(i -> makePointsmallOrder(100L + i, 1L, 10L, 0))
				.collect(Collectors.toList());
		List<NormalOrders> page2 = List.of(makePointsmallOrder(200L, 1L, 10L, 0));
		when(normalOrdersMapper.selectCount(any())).thenReturn(21L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(page1, page2);
		int result = service.scheduleCancelOrders();
		assertThat(result).isEqualTo(21);
		verify(normalOrdersMapper, times(2)).selectList(any());
		verify(normalOrdersMapper, times(21)).update(any(), any());
		verify(orderCancelResourceReleaseService, times(21)).cancelRemainingAndRelease(any(NormalOrders.class));
	}

	@Test
	@DisplayName("plan§5 §3 6.3 页内无单")
	void scheduleCancelOrders_pageEmpty_skipsUpdates() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());
		int result = service.scheduleCancelOrders();
		assertThat(result).isEqualTo(0);
		verify(normalOrdersMapper, never()).update(any(), any());
		verify(orderAssociationsMapper, never()).update(any(), any());
		verify(orderCancelResourceReleaseService, never()).cancelRemainingAndRelease(any(NormalOrders.class));
		verify(orderProcessLogPublishPort, never()).publish(any());
	}

	@Test
	@DisplayName("plan§5 §3 6.4.1、6.4.2 主链批量取消")
	void scheduleCancelOrders_mainFlow_batchCancels() {
		NormalOrders o1 = makePointsmallOrder(101L, 1L, 10L, 0);
		NormalOrders o2 = makePointsmallOrder(102L, 1L, 11L, 0);
		when(normalOrdersMapper.selectCount(any())).thenReturn(2L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(o1, o2));
		int result = service.scheduleCancelOrders();
		assertThat(result).isEqualTo(2);
		verify(normalOrdersMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderAssociationsMapper, times(2)).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderCancelResourceReleaseService).cancelRemainingAndRelease(o1);
		verify(orderCancelResourceReleaseService).cancelRemainingAndRelease(o2);
	}

	@Test
	@DisplayName("plan§5 §3 6.4.4 流程日志")
	void scheduleCancelOrders_publishesOrderProcessLogPerOrder() {
		long orderId = 100L;
		long companyId = 1L;
		NormalOrders o = makePointsmallOrder(orderId, companyId, 10L, 0);
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(o));
		service.scheduleCancelOrders();
		verify(orderProcessLogPublishPort, times(1))
				.publish(
						argThat(
								map ->
										"订单取消".equals(map.get("remarks"))
												&& ("订单单号：" + orderId + "，取消订单退款").equals(map.get("detail"))
												&& "system".equals(map.get("operator_type"))
												&& Long.valueOf(0L).equals(map.get("operator_id"))
												&& orderId == ((Number) map.get("order_id")).longValue()
												&& companyId == ((Number) map.get("company_id")).longValue()
												&& Boolean.FALSE.equals(map.get("is_show"))
												&& Long.valueOf(0L).equals(map.get("supplier_id"))));
	}

	@Test
	@DisplayName("plan§5 §3 6.3 计数>0 但各页无单")
	void scheduleCancelOrders_countPositiveButAllPagesEmpty_returnsZero() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(3L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());
		int result = service.scheduleCancelOrders();
		assertThat(result).isEqualTo(0);
	}

	@Test
	@DisplayName("plan§5 §3 6、7 累计返回（单页多笔）")
	void scheduleCancelOrders_singlePage_accumulatesSize() {
		List<NormalOrders> batch = new ArrayList<>();
		batch.add(makePointsmallOrder(1L, 1L, 10L, 0));
		batch.add(makePointsmallOrder(2L, 1L, 10L, 0));
		when(normalOrdersMapper.selectCount(any())).thenReturn(2L, 0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(batch);
		assertThat(service.scheduleCancelOrders()).isEqualTo(2);
	}

	private NormalOrders makePointsmallOrder(long orderId, long companyId, long userId, int point) {
		NormalOrders o = new NormalOrders();
		o.setOrderId(orderId);
		o.setCompanyId(companyId);
		o.setUserId(userId);
		o.setOrderClass("pointsmall");
		o.setOrderStatus("NOTPAY");
		o.setPoint(point);
		o.setAutoCancelTime(String.valueOf(System.currentTimeMillis() / 1000L - 120));
		return o;
	}
}
