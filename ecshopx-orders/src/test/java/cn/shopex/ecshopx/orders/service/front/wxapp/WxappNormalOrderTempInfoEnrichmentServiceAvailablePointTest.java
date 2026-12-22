package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.distribution.DistributorGetInfoSimpleByDistributorIdPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateFormatDataPort;
import cn.shopex.ecshopx.common.port.pointsmall.PointsmallFreightMoneyConvertPort;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import cn.shopex.ecshopx.orders.service.freight.NormalOrderShippingFreightCountService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCheckoutPointDeductService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.offline.OfflinePayAutoCancelSettingReadService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.point.service.PointMemberBalanceReadService;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WxappNormalOrderTempInfoEnrichmentServiceAvailablePointTest {

	@Mock private NormalOrderNumericIdService normalOrderNumericIdService;
	@Mock private OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	@Mock private NormalOrderShippingFreightCountService normalOrderShippingFreightCountService;
	@Mock private PointMemberRuleReadService pointMemberRuleReadService;
	@Mock private PointMemberBalanceReadService pointMemberBalanceReadService;
	@Mock private CompanyDefaultCurrencyService companyDefaultCurrencyService;
	@Mock private DistributorGetInfoSimpleByDistributorIdPort distributorGetInfoSimpleByDistributorIdPort;
	@Mock private NormalOrderCheckoutPointDeductService normalOrderCheckoutPointDeductService;
	@Mock private OrderCreateFormatDataPort orderCreateFormatDataPort;
	@Mock private PointsmallFreightMoneyConvertPort pointsmallFreightMoneyConvertPort;
	@Mock private MerchantSelfDeliveryTimeListService merchantSelfDeliveryTimeListService;
	@Mock private OfflinePayAutoCancelSettingReadService offlinePayAutoCancelSettingReadService;

	private WxappNormalOrderTempInfoEnrichmentService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappNormalOrderTempInfoEnrichmentService(
						normalOrderNumericIdService,
						orderValiditySettingRedisReadService,
						normalOrderShippingFreightCountService,
						pointMemberRuleReadService,
						pointMemberBalanceReadService,
						companyDefaultCurrencyService,
						distributorGetInfoSimpleByDistributorIdPort,
						normalOrderCheckoutPointDeductService,
						orderCreateFormatDataPort,
						pointsmallFreightMoneyConvertPort,
						merchantSelfDeliveryTimeListService,
						offlinePayAutoCancelSettingReadService);
		when(normalOrderNumericIdService.generate(278L)).thenReturn(5469000000010278L);
		when(orderValiditySettingRedisReadService.readPlatformSetting(38L)).thenReturn(Map.of());
		when(offlinePayAutoCancelSettingReadService.readSetting(38L)).thenReturn(Map.of());
		when(distributorGetInfoSimpleByDistributorIdPort.getInfoSimpleByDistributorId(38L, 129L))
				.thenReturn(Map.of("merchant_id", 1L));
		when(normalOrderShippingFreightCountService.countFreightFee(
						any(), anyLong(), any(), any(), any(), anyBoolean(), any()))
				.thenReturn(0L);
		when(pointMemberRuleReadService.getPointRule(38L, "zh-CN"))
				.thenReturn(
						Map.of(
								"isOpenMemberPoint", true,
								"isOpenDeductPoint", true,
								"name", "积分"));
		when(pointMemberBalanceReadService.getPointBalance(38L, 278L)).thenReturn(26988L);
		when(pointMemberBalanceReadService.getFrozenPoint(38L, 278L)).thenReturn(100L);
		when(pointMemberBalanceReadService.getAvailablePoint(38L, 278L)).thenReturn(26888L);
		doAnswer(
						inv -> {
							Map<String, Object> od = inv.getArgument(0);
							od.put("user_point", String.valueOf((Long) inv.getArgument(5)));
							return null;
						})
				.when(normalOrderCheckoutPointDeductService)
				.applyCheckoutPointDeduct(any(), any(), anyLong(), anyLong(), any(), anyLong());
	}

	@Test
	void checkoutPreviewPassesAvailablePointMinusFrozen() {
		NormalOrderCreateState state = new NormalOrderCreateState();
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("is_online_order", true);
		params.put("order_type", "normal");
		params.put("receipt_type", "logistics");
		params.put("country_code", "zh-CN");
		params.put("pay_type", "wxpayh5");
		params.put("point_use", 0);
		state.getParams().putAll(params);
		Map<String, Object> od = new LinkedHashMap<>();
		od.put("company_id", 38L);
		od.put("user_id", 278L);
		od.put("distributor_id", 129L);
		od.put("fee_type", "CNY");
		od.put("total_fee", 349000L);
		od.put("items", List.of(new LinkedHashMap<>(Map.of("num", 1, "price", 349000L))));
		state.setOrderData(od);

		service.applyForOnlineWxappNormalPhysical(state);

		verify(normalOrderCheckoutPointDeductService)
				.applyCheckoutPointDeduct(
						eq(od), eq(state.getParams()), eq(38L), eq(278L), any(), eq(26888L));
	}
}
