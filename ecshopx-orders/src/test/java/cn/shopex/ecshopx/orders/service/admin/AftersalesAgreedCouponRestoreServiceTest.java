package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesDetail;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesDetailMapper;
import cn.shopex.ecshopx.common.port.order.OrderCancelUserDiscountRestorePort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmSettingReadPort;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AftersalesAgreedCouponRestoreServiceTest {

	private static final long COMPANY_ID = 1L;
	private static final long ORDER_ID = 10L;
	private static final long USER_ID = 9L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(assistant, AftersalesDetail.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@Mock
	private NormalOrdersItemsMapper normalOrdersItemsMapper;

	@Mock
	private AftersalesDetailMapper aftersalesDetailMapper;

	@Mock
	private OrderCancelUserDiscountRestorePort orderCancelUserDiscountRestorePort;

	@Mock
	private DmCrmSettingReadPort dmCrmSettingReadPort;

	@Mock
	private NormalOrdersMapper normalOrdersMapper;

	@Mock
	private OrderCouponResourcePort orderCouponResourcePort;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private AftersalesAgreedCouponRestoreService service;

	@BeforeEach
	void setUp() {
		service =
				new AftersalesAgreedCouponRestoreService(
						normalOrdersItemsMapper,
						aftersalesDetailMapper,
						orderCancelUserDiscountRestorePort,
						dmCrmSettingReadPort,
						objectMapper,
						normalOrdersMapper,
						orderCouponResourcePort);
		when(dmCrmSettingReadPort.isPointIntegrationOpen(COMPANY_ID)).thenReturn(false);
		NormalOrders order = new NormalOrders();
		order.setCompanyId(COMPANY_ID);
		order.setOrderId(ORDER_ID);
		order.setUserId(USER_ID);
		lenient().when(normalOrdersMapper.selectOne(any())).thenReturn(order);
	}

	private static NormalOrdersItems line(long id, int num, String itemType, String discountInfo) {
		NormalOrdersItems row = new NormalOrdersItems();
		row.setId(id);
		row.setCompanyId(COMPANY_ID);
		row.setOrderId(ORDER_ID);
		row.setNum(num);
		row.setOrderItemType(itemType);
		row.setDiscountInfo(discountInfo);
		return row;
	}

	private static AftersalesDetail agreed(long subOrderId, String type, int status, int progress, int num) {
		AftersalesDetail row = new AftersalesDetail();
		row.setSubOrderId(subOrderId);
		row.setAftersalesType(type);
		row.setAftersalesStatus(status);
		row.setProgress(progress);
		row.setNum(num);
		return row;
	}

	private void stubOrderLines(List<NormalOrdersItems> lines) {
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(lines);
	}

	private void stubAftersales(List<AftersalesDetail> details) {
		when(aftersalesDetailMapper.selectList(any())).thenReturn(details);
	}

	@Test
	void restoreOnRefundAgreed_singleLineFullyCoveredByOnlyRefund_callsCallbackOnce() {
		stubOrderLines(List.of(line(5, 2, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 2)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("C1")));
		verify(orderCancelUserDiscountRestorePort, never()).callbackUserCard(any(), anyLong());
	}

	@Test
	void restoreOnRefundAgreed_agreedQuantityInsufficient_neverRestores() {
		stubOrderLines(List.of(line(5, 3, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 2)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_sharedCouponSecondLineNotAgreed_neverRestores() {
		stubOrderLines(
				List.of(
						line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]"),
						line(6, 1, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_exchangingGoodsNotCounted_neverRestores() {
		stubOrderLines(List.of(line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of(agreed(5, "EXCHANGING_GOODS", 2, 4, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_giftLineIgnored_neverRestores() {
		stubOrderLines(
				List.of(
						line(5, 1, "gift", "[{\"coupon_code\":\"C1\"}]"),
						line(6, 1, "normal", null)));
		stubAftersales(List.of());

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_twoCouponsOnlyOneFullyCovered_restoresCoveredOnly() {
		stubOrderLines(
				List.of(
						line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]"),
						line(6, 1, "normal", "[{\"coupon_code\":\"C2\"}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("C1")));
	}

	@Test
	void restoreOnRefundAgreed_refundGoodsStatus2Progress4_countsAsAgreed() {
		stubOrderLines(List.of(line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of(agreed(5, "REFUND_GOODS", 2, 4, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("C1")));
	}

	@Test
	void restoreOnRefundAgreed_dmIntegrationOpen_skipsRestore() {
		when(dmCrmSettingReadPort.isPointIntegrationOpen(COMPANY_ID)).thenReturn(true);
		lenient()
				.when(normalOrdersItemsMapper.selectList(any()))
				.thenReturn(List.of(line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]")));
		lenient()
				.when(aftersalesDetailMapper.selectList(any()))
				.thenReturn(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_dmReadThrows_doesNotPropagateOrRestore() {
		when(dmCrmSettingReadPort.isPointIntegrationOpen(COMPANY_ID))
				.thenThrow(new RuntimeException("dm down"));
		lenient()
				.when(normalOrdersItemsMapper.selectList(any()))
				.thenReturn(List.of(line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]")));
		lenient()
				.when(aftersalesDetailMapper.selectList(any()))
				.thenReturn(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		assertDoesNotThrow(() -> service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID));
		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_zeroPurchaseQuantity_neverRestores() {
		stubOrderLines(List.of(line(5, 0, "normal", "[{\"coupon_code\":\"C1\"}]")));
		stubAftersales(List.of());

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort, never())
				.releaseCouponCodes(anyLong(), anyLong(), anyLong(), anyBoolean(), any());
	}

	@Test
	void restoreOnRefundAgreed_callbackFailureOnFirstCoupon_stillRestoresSecond() {
		stubOrderLines(
				List.of(
						line(5, 1, "normal", "[{\"coupon_code\":\"C1\"}]"),
						line(6, 1, "normal", "[{\"coupon_code\":\"C2\"}]")));
		stubAftersales(
				List.of(
						agreed(5, "ONLY_REFUND", 1, 9, 1),
						agreed(6, "ONLY_REFUND", 1, 9, 1)));
		doThrow(new RuntimeException("kaquan"))
				.when(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), any());

		assertDoesNotThrow(() -> service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID));

		verify(orderCouponResourcePort)
				.releaseCouponCodes(
						eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("C1", "C2")));
	}

	@Test
	void restoreOnRefundAgreed_couponCodeAsArray_expandsAndRestores() {
		stubOrderLines(List.of(line(5, 1, "normal", "[{\"coupon_code\":[\"C1\"]}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("C1")));
	}

	@Test
	void restoreOnRefundAgreed_couponCodeAsNumber_expandsAndRestores() {
		stubOrderLines(List.of(line(5, 1, "normal", "[{\"coupon_code\":42}]")));
		stubAftersales(List.of(agreed(5, "ONLY_REFUND", 1, 9, 1)));

		service.restoreOnRefundAgreed(COMPANY_ID, ORDER_ID);

		verify(orderCouponResourcePort)
				.releaseCouponCodes(eq(COMPANY_ID), eq(USER_ID), eq(ORDER_ID), eq(true), eq(List.of("42")));
	}
}
