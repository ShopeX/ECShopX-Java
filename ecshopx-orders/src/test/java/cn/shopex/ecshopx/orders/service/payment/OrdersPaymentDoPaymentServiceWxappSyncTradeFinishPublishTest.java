package cn.shopex.ecshopx.orders.service.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.common.crypto.SensitiveFieldEncryptor;
import cn.shopex.ecshopx.common.dispatch.OrdersTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.order.port.VipGradeMembercardTradePaidPort;
import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.deposit.service.DepositTradeConsumeService;
import cn.shopex.ecshopx.orders.domain.DistributionDistributorPeek;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.DistributionDistributorPeekMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.port.OrdersMiniProgramHfpayPayPort;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishNormalOrderPaySuccessApplyService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishReconcileService;
import cn.shopex.ecshopx.payment.service.AlipayPaymentConfigValidationService;
import cn.shopex.ecshopx.payment.service.WxpayPaymentConfigValidationService;
import cn.shopex.ecshopx.payment.service.membercard.MembercardAdapayPaymentSdkService;
import cn.shopex.ecshopx.payment.service.membercard.MembercardBsPayPaymentSdkService;
import cn.shopex.ecshopx.point.service.PointMemberAddPointService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceServiceTestSupport;

/**
 * Covers the wxapp (WeChat mini-program) synchronous payment SUCCESS path: when {@link OrdersPaymentDoPaymentService}
 * finishes a successful payment in-process, it publishes the {@code trade_finish} payload through
 * {@link OrdersTradeFinishDispatchPublisher} exactly once on the calling thread.
 *
 * <p>Each captured row must carry {@code company_id}, {@code order_id}, and {@code pay_type} (brokerage producer gate
 * keys for {@code listener:orders.listeners.TradeFinishCountBrokerage} via {@link
 * cn.shopex.ecshopx.orders.service.brokerage.TradeFinishCountBrokerageBusService}), plus the same {@code company_id} /
 * {@code order_id} pair used by {@code listener:orders.listeners.UpdateItemSalesListener} ({@link
 * cn.shopex.ecshopx.orders.service.sales.UpdateItemSalesBusService}) and SMS notify. When {@code
 * trade_source_type=normal_groups}, the published row must carry that value for {@code
 * listener:orders.listeners.UpdateGroupsActivityOrder} gating ({@code isNormalGroupsTrade}).
 *
 * <p>The same publish capture must expose {@code user_id}, {@code company_id}, {@code shop_id}, and {@code
 * distributor_id} for {@code listener:orders.listeners.TradeFinishLinkMember} ({@link
 * cn.shopex.ecshopx.orders.service.memberlink.TradeFinishLinkMemberBusService}), matching the snake_case row shape
 * asserted in bootstrap {@code TradeFinishLinkMemberEventSyncDispatchFlowTest} (numeric fields as String or Number).
 *
 * <p>{@code company_id}, {@code order_id}, {@code distributor_id}, {@code pay_fee}, and {@code discount_fee} gate
 * {@code listener:orders.listeners.PrinterOrder} ({@link cn.shopex.ecshopx.orders.dispatch.printer.PrinterOrderBusService})
 * on the same row.
 *
 * <p>{@code company_id}, {@code order_id}, {@code user_id}, {@code trade_source_type}, and {@code trade_state=SUCCESS}
 * align with {@code listener:orders.listeners.TradeFinishFapiao} ({@link
 * cn.shopex.ecshopx.orders.service.invoice.TradeFinishFapiaoBusService}) entry gating on the same row.
 *
 * <p>For {@code pay_type=wxpay}, the same publish row is also gated by {@code
 * listener:orders.listeners.TradeFinishCustomDeclareOrder} ({@link
 * cn.shopex.ecshopx.orders.service.customs.TradeFinishCustomDeclareOrderBusService}), which additionally requires
 * {@code pay_type} and a non-empty {@code trade_id}.
 *
 * <p>{@code listener:orders.listeners.TradeFinishWorkWechatNotify} is registered in bootstrap with {@code @Order(96)}
 * and delegates to {@link cn.shopex.ecshopx.orders.service.workwechat.TradeFinishWorkWechatNotifyService}, which
 * treats {@code company_id} and non-blank {@code order_id} as the hard gate before downstream work (same payload
 * contract as {@code TradeFinishWorkWechatNotifyEventSyncDispatchFlowTest}).
 */
@ExtendWith(MockitoExtension.class)
class OrdersPaymentDoPaymentServiceWxappSyncTradeFinishPublishTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		for (Class<?> entity : List.of(Trade.class, DistributionDistributorPeek.class, NormalOrders.class,
				OrderPresalePaymentNode.class, OrderAssociations.class, SupplierOrder.class)) {
			TableInfoHelper.initTableInfo(assistant, entity);
		}
	}

	@Mock
	private TradeMapper tradeMapper;

	@Mock
	private NormalOrderNumericIdService normalOrderNumericIdService;

	@Mock
	private DistributionDistributorPeekMapper distributionDistributorPeekMapper;

	@Mock
	private SensitiveFieldEncryptor sensitiveFieldEncryptor;

	@Mock
	private CompanyDefaultCurrencyService companyDefaultCurrencyService;

	@Mock
	private TransactionTemplate transactionTemplate;

	@Mock
	private OrdersTradeFinishDispatchPublisher ordersTradeFinishDispatchPublisher;

	@Mock
	private PointMemberAddPointService pointMemberAddPointService;

	@Mock
	private DepositTradeConsumeService depositTradeConsumeService;

	@Mock
	private WxpayPaymentConfigValidationService wxpayPaymentConfigValidationService;

	@Mock
	private AlipayPaymentConfigValidationService alipayPaymentConfigValidationService;

	@Mock
	private SupplierSubOrdersForPaymentLoadService supplierSubOrdersForPaymentLoadService;

	@Mock
	private OrdersExternalPayParamBuildService ordersExternalPayParamBuildService;

	@Mock
	private MembercardBsPayPaymentSdkService membercardBsPayPaymentSdkService;

	@Mock
	private MembercardAdapayPaymentSdkService membercardAdapayPaymentSdkService;

	@Mock
	private PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;

	@Mock(name = "sharedStringRedisTemplate")
	private StringRedisTemplate sharedStringRedisTemplate;

	@Mock(name = "companysRedisTemplate")
	private StringRedisTemplate companysRedisTemplate;

	@Mock
	private ValueOperations<String, String> sharedValueOps;

	@Mock
	private HashOperations<String, Object, Object> sharedHashOps;

	@Captor
	private ArgumentCaptor<Map<String, Object>> tradeRowCaptor;

	@SuppressWarnings("unchecked")
	private final ObjectProvider<OrdersMiniProgramHfpayPayPort> hfpayPayPort =
			mock(ObjectProvider.class);

	@SuppressWarnings("unchecked")
	private final ObjectProvider<VipGradeMembercardTradePaidPort> vipGradeMembercardTradePaidPort =
			mock(ObjectProvider.class);

	private final ObjectMapper objectMapper = new ObjectMapper();

	private final AtomicInteger txDepth = new AtomicInteger();

	@Mock
	private NormalOrdersMapper platformOrders;

	@Mock
	private OrderPresalePaymentNodeMapper platformNodes;

	private OrdersPaymentDoPaymentService service;

	@BeforeEach
	void setUp() {
		txDepth.set(0);
		lenient().when(hfpayPayPort.getIfAvailable()).thenReturn(null);
		lenient().when(vipGradeMembercardTradePaidPort.getIfAvailable()).thenReturn(null);

		lenient()
				.doAnswer(
						invocation -> {
							txDepth.incrementAndGet();
							try {
								TransactionCallback<?> callback = invocation.getArgument(0);
								return callback.doInTransaction(mock(TransactionStatus.class));
							} finally {
								txDepth.decrementAndGet();
							}
						})
				.when(transactionTemplate)
				.execute(any());

		lenient().when(normalOrderNumericIdService.generate(anyLong())).thenReturn(90001L);

		lenient().when(sensitiveFieldEncryptor.encrypt(anyString())).thenReturn("enc-phone");

		CurrencyExchangeRate noFx = new CurrencyExchangeRate();
		noFx.setRate(null);
		lenient().when(companyDefaultCurrencyService.getCur(anyLong())).thenReturn(noFx);

		lenient().doNothing().when(wxpayPaymentConfigValidationService).assertConfigComplete(anyLong(), anyLong());
		lenient().doNothing().when(alipayPaymentConfigValidationService).assertConfigComplete(anyLong(), anyLong());
		lenient().doNothing().when(ordersTradeFinishDispatchPublisher).publish(any());
		lenient()
				.when(paymentSubjectDistributorIdPort.resolveActualDistributorId(anyLong(), anyLong()))
				.thenAnswer(invocation -> invocation.getArgument(1, Long.class));

		lenient().when(sharedStringRedisTemplate.opsForValue()).thenReturn(sharedValueOps);
		lenient().when(sharedStringRedisTemplate.opsForHash()).thenReturn(sharedHashOps);
		lenient().when(sharedValueOps.increment(anyString())).thenReturn(1L);
		lenient().when(sharedHashOps.get(anyString(), any())).thenReturn(null);
		lenient().doNothing().when(sharedHashOps).put(anyString(), any(), any());
		lenient().when(sharedStringRedisTemplate.expire(anyString(), any(Duration.class))).thenReturn(true);

		service =
				new OrdersPaymentDoPaymentService(
						tradeMapper,
						normalOrderNumericIdService,
						distributionDistributorPeekMapper,
						sensitiveFieldEncryptor,
						companyDefaultCurrencyService,
						transactionTemplate,
						ordersTradeFinishDispatchPublisher,
						objectMapper,
						pointMemberAddPointService,
						depositTradeConsumeService,
						wxpayPaymentConfigValidationService,
						alipayPaymentConfigValidationService,
						supplierSubOrdersForPaymentLoadService,
						ordersExternalPayParamBuildService,
						membercardBsPayPaymentSdkService,
						membercardAdapayPaymentSdkService,
						sharedStringRedisTemplate,
						companysRedisTemplate,
						hfpayPayPort,
						vipGradeMembercardTradePaidPort,
						paymentSubjectDistributorIdPort,
						new OrderPresalePaymentStateService(platformNodes, platformOrders,
								mock(ObjectProvider.class), mock(ObjectProvider.class),
								mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
								mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
								mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class)),
						checkoutPayServiceProvider(),
						null,
						null);
	}

	@SuppressWarnings("unchecked")
	private static org.springframework.beans.factory.ObjectProvider<cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutPayService>
			checkoutPayServiceProvider() {
		org.springframework.beans.factory.ObjectProvider<cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutPayService>
				provider = mock(org.springframework.beans.factory.ObjectProvider.class);
		lenient().when(provider.getIfAvailable()).thenReturn(null);
		return provider;
	}

	@Test
	@DisplayName(
			"Wxapp wxpay zero-fee SUCCESS: publish once; row carries UpdateItemSales gate keys company_id + order_id")
	void doPayment_whenZeroPayFeeWxpay_successPath_publishesTradeFinishOnce() {
		stubInsertAndLocalPayFinalize();

		long companyId = 101L;
		String orderLiteral = "O1";
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "wxpay", 0);

		service.doPayment(null, data, false);

		verify(transactionTemplate, times(1)).execute(any());
		verifyNoInteractions(ordersExternalPayParamBuildService);
		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertTradeFinishBrokerageProducerKeys(published, companyId, orderLiteral, "localPay");
		assertTradeFinishLinkMemberProducerKeys(published, 1L, companyId, 0L, 0L);
		assertTradeFinishPrinterOrderProducerKeys(published, companyId, orderLiteral, 0L, 0, 0);
		assertTradeFinishFapiaoProducerKeys(published, companyId, orderLiteral, 1L, "normal");
		assertTradeFinishWorkWechatNotifyGateKeys(published, companyId, orderLiteral);
		assertThat(published.get("trade_source_type")).isEqualTo("normal");
		assertThat(published.get("trade_state")).isEqualTo("SUCCESS");
		assertThat(published.get("pay_fee")).isEqualTo(0);
		assertThat(published.get("time_start")).isNotNull();
		assertThat(published.get("mobile")).isEqualTo("enc-phone");
	}

	@Test
	@DisplayName("零元但有积分抵扣：交易 pay_type 落 point，而非 localPay")
	void doPayment_whenZeroPayFeeWithPointAmount_usesPointPayType() {
		when(tradeMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.insert(any(Trade.class)))
				.thenAnswer(
						invocation -> {
							Trade row = invocation.getArgument(0, Trade.class);
							when(tradeMapper.selectById(row.getTradeId()))
									.thenReturn(cloneTradeNotPay(row))
									.thenReturn(cloneTradeSuccess(row));
							return 1;
						});
		when(tradeMapper.update(any(), any())).thenReturn(1);
		lenient()
				.doNothing()
				.when(pointMemberAddPointService)
				.addPointForManualAdjustment(anyLong(), anyLong(), anyInt(), anyBoolean(), anyString());

		long companyId = 101L;
		String orderLiteral = "O-POINT-0";
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "offline_pay", 0);
		data.put("point_amount", 16590);
		data.put("user_id", 7L);

		service.doPayment(Map.of(), data, false);

		verify(pointMemberAddPointService, never())
				.addPointForManualAdjustment(7L, companyId, 16590, false, "订单" + orderLiteral + "支付扣减积分");
		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertThat(published.get("pay_type")).isEqualTo("point");
	}

	@Test
	@DisplayName(
			"Wxpay pay_fee>0 SUCCESS: publish captures company_id + order_id for UpdateItemSales and notify payload shape")
	void doPayment_whenWxpayPositiveFeeAndSyncImmediatePay_success_publishesRowWithPayShapeKeys() {
		when(tradeMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.insert(any(Trade.class)))
				.thenAnswer(
						invocation -> {
							Trade row = invocation.getArgument(0, Trade.class);
							when(tradeMapper.selectById(row.getTradeId()))
									.thenReturn(cloneTradeNotPay(row))
									.thenReturn(cloneTradeSuccess(row));
							return 1;
						});
		when(tradeMapper.update(any(), any())).thenReturn(1);
		AtomicBoolean channelCalledOutsideTx = new AtomicBoolean(false);
		when(
						ordersExternalPayParamBuildService.buildPayParamsOrInvoke(
								anyString(), anyLong(), anyLong(), any(), any(), any(Trade.class)))
				.thenAnswer(
						inv -> {
							channelCalledOutsideTx.set(txDepth.get() == 0);
							Map<String, Object> client = new LinkedHashMap<>();
							client.put("pay_status", Boolean.TRUE);
							return client;
						});

		long companyId = 103L;
		String orderLiteral = "O3";
		long shopId = 55L;
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "wxpay", 199);
		data.put("shop_id", shopId);

		service.doPayment(Map.of(), data, false);

		verify(transactionTemplate, times(2)).execute(any());
		assertThat(channelCalledOutsideTx.get()).isTrue();
		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertTradeFinishBrokerageProducerKeys(published, companyId, orderLiteral, "wxpay");
		assertTradeFinishLinkMemberProducerKeys(published, 1L, companyId, shopId, 0L);
		assertTradeFinishPrinterOrderProducerKeys(published, companyId, orderLiteral, 0L, 199, 0);
		assertTradeFinishFapiaoProducerKeys(published, companyId, orderLiteral, 1L, "normal");
		assertTradeFinishCustomDeclareOrderWxpayProducerKeys(published, companyId, orderLiteral, 1L, "normal");
		assertTradeFinishWorkWechatNotifyGateKeys(published, companyId, orderLiteral);
		assertThat(published.get("trade_source_type")).isEqualTo("normal");
		assertThat(published.get("pay_fee")).isEqualTo(199);
		assertThat(published.get("shop_id")).isEqualTo(String.valueOf(shopId));
		assertThat(published.get("time_start")).isNotNull();
	}

	@Test
	@DisplayName(
			"Wxapp wxpay zero-fee SUCCESS with trade_source_type=normal_groups: publish once; payload carries normal_groups for UpdateGroupsActivityOrder")
	void doPayment_whenZeroPayFeeWxpay_normalGroups_successPath_publishesTradeFinishWithGroupsSourceType() {
		stubInsertAndLocalPayFinalize();

		long companyId = 201L;
		String orderLiteral = "OG1";
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "wxpay", 0);
		data.put("trade_source_type", "normal_groups");

		service.doPayment(null, data, false);

		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertTradeFinishBrokerageProducerKeys(published, companyId, orderLiteral, "localPay");
		assertTradeFinishLinkMemberProducerKeys(published, 1L, companyId, 0L, 0L);
		assertTradeFinishFapiaoProducerKeys(published, companyId, orderLiteral, 1L, "normal_groups");
		assertTradeFinishWorkWechatNotifyGateKeys(published, companyId, orderLiteral);
		assertThat(published.get("trade_source_type")).isEqualTo("normal_groups");
		assertThat(published.get("trade_state")).isEqualTo("SUCCESS");
	}

	@Test
	@DisplayName(
			"Point pay SUCCESS: publish once; company_id + order_id aligned (UpdateItemSales does not skip on pay_type=point)")
	void doPayment_whenPointPay_publishesTradeFinishOnce() {
		when(tradeMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.insert(any(Trade.class)))
				.thenAnswer(
						invocation -> {
							Trade row = invocation.getArgument(0, Trade.class);
							when(tradeMapper.selectById(row.getTradeId()))
									.thenReturn(cloneTradeNotPay(row))
									.thenReturn(cloneTradeSuccess(row));
							return 1;
						});

		when(tradeMapper.update(any(), any())).thenReturn(1);
		lenient().doNothing().when(pointMemberAddPointService).addPointForManualAdjustment(
				anyLong(), anyLong(), anyInt(), anyBoolean(), anyString());

		long companyId = 102L;
		String orderLiteral = "O2";
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "point", 50);
		data.put("user_id", 7L);
		data.put("point_amount", 50);

		service.doPayment(Map.of(), data, false);

		verify(transactionTemplate, times(1)).execute(any());
		verifyNoInteractions(ordersExternalPayParamBuildService);
		verify(pointMemberAddPointService, never())
				.addPointForManualAdjustment(7L, companyId, 50, false, "订单" + orderLiteral + "支付扣减积分");
		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertTradeFinishBrokerageProducerKeys(published, companyId, orderLiteral, "point");
		assertTradeFinishLinkMemberProducerKeys(published, 7L, companyId, 0L, 0L);
		assertTradeFinishFapiaoProducerKeys(published, companyId, orderLiteral, 7L, "normal");
		assertTradeFinishWorkWechatNotifyGateKeys(published, companyId, orderLiteral);
		assertThat(published.get("trade_source_type")).isEqualTo("normal");
	}

	@Test
	@DisplayName(
			"Wxpay pay_fee>0 SUCCESS with distributor_id: publish row includes LinkMember keys mirroring trade→map")
	void doPayment_whenWxpayPositiveFeeWithDistributor_success_publishesRowWithLinkMemberKeys() {
		when(tradeMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.insert(any(Trade.class)))
				.thenAnswer(
						invocation -> {
							Trade row = invocation.getArgument(0, Trade.class);
							when(tradeMapper.selectById(row.getTradeId()))
									.thenReturn(cloneTradeNotPay(row))
									.thenReturn(cloneTradeSuccess(row));
							return 1;
						});
		when(tradeMapper.update(any(), any())).thenReturn(1);
		AtomicBoolean channelCalledOutsideTx = new AtomicBoolean(false);
		when(
						ordersExternalPayParamBuildService.buildPayParamsOrInvoke(
								anyString(), anyLong(), anyLong(), any(), any(), any(Trade.class)))
				.thenAnswer(
						inv -> {
							channelCalledOutsideTx.set(txDepth.get() == 0);
							Map<String, Object> client = new LinkedHashMap<>();
							client.put("pay_status", Boolean.TRUE);
							return client;
						});

		long companyId = 104L;
		String orderLiteral = "O4";
		long distributorId = 12L;
		Map<String, Object> data = minimalPaymentData(companyId, orderLiteral, "wxpay", 50);
		data.put("distributor_id", distributorId);
		data.put("shop_id", 0L);

		service.doPayment(Map.of(), data, false);

		verify(transactionTemplate, times(2)).execute(any());
		assertThat(channelCalledOutsideTx.get()).isTrue();
		verify(ordersTradeFinishDispatchPublisher, times(1)).publish(tradeRowCaptor.capture());
		Map<String, Object> published = tradeRowCaptor.getValue();
		assertTradeFinishBrokerageProducerKeys(published, companyId, orderLiteral, "wxpay");
		assertTradeFinishLinkMemberProducerKeys(published, 1L, companyId, 0L, distributorId);
		assertTradeFinishPrinterOrderProducerKeys(published, companyId, orderLiteral, distributorId, 50, 0);
		assertTradeFinishFapiaoProducerKeys(published, companyId, orderLiteral, 1L, "normal");
		assertTradeFinishCustomDeclareOrderWxpayProducerKeys(published, companyId, orderLiteral, 1L, "normal");
		assertTradeFinishWorkWechatNotifyGateKeys(published, companyId, orderLiteral);
	}

	@Test
	void equalAmountChannelTradesReuseOnlyWithinTheirPhase() {
		BalancePresale fixture = new BalancePresale(false);
		fixture.tail.setAmount(4);
		when(ordersExternalPayParamBuildService.buildPayParamsOrInvoke(
				anyString(), anyLong(), anyLong(), any(), any(), any(Trade.class)))
				.thenAnswer(call -> {
					Trade trade = call.getArgument(5);
					assertThat(txDepth.get()).isZero();
					assertThat(fixture.trades.get(trade.getTradeId())).isSameAs(trade);
					return new LinkedHashMap<>();
				});

		String depositId = fixture.prepareChannelTrade(4, "tail");
		assertThat(fixture.trades.get(depositId).getPresaleNodeType()).isEqualTo("deposit");
		assertThat(fixture.prepareChannelTrade(4, "full")).isEqualTo(depositId);

		// A stale deposit attempt remains NOTPAY while a different trade has completed the deposit.
		fixture.order.setPayStatus("ADVANCE_PAY");
		fixture.deposit.setPayStatus("PAYED");
		String tailId = fixture.prepareChannelTrade(4, "deposit");
		assertThat(tailId).isNotEqualTo(depositId);
		assertThat(fixture.trades.get(tailId).getPresaleNodeType()).isEqualTo("tail");
		assertThat(fixture.prepareChannelTrade(4, "deposit")).isEqualTo(tailId);

		// Replay an event without the new field; the stored trade still settles the equal-amount tail.
		fixture.trades.get(tailId).setTradeState("SUCCESS");
		assertThat(fixture.reconcile.reconcile(Map.of("trade_id", tailId, "trade_state", "SUCCESS",
				"company_id", fixture.order.getCompanyId(), "order_id", fixture.order.getOrderId(),
				"trade_source_type", "normal_normal", "pay_fee", 4))).isPresent();
		assertThat(fixture.tail.getTradeId()).isEqualTo(tailId);
	}

	@Test
	void fullPresaleUsesSnapshotAndDoesNotAcceptRequestedPhase() {
		BalancePresale fixture = new BalancePresale(false);
		fixture.order.setPresaleSnapshot("{\"presale_type\": \"full\"}");
		when(ordersExternalPayParamBuildService.buildPayParamsOrInvoke(
				anyString(), anyLong(), anyLong(), any(), any(), any(Trade.class)))
				.thenReturn(new LinkedHashMap<>());
		String tradeId = fixture.prepareChannelTrade(25, "deposit");
		assertThat(fixture.trades.get(tradeId).getPresaleNodeType()).isEqualTo("full");
	}

	@Test
	void wrongNodeAmountFailsBeforeCreatingTradeOrInvokingChannel() {
		BalancePresale fixture = new BalancePresale(false);
		assertThatThrownBy(() -> fixture.prepareChannelTrade(131, "tail"))
				.hasMessageContaining("预售支付金额与节点应付金额不一致");
		assertThat(fixture.trades).isEmpty();
		verifyNoInteractions(tradeMapper, ordersExternalPayParamBuildService);
	}

	@Test
	void balanceDepositKeepsTailUnpaid() {
		assertBalanceDepositKeepsTailUnpaid(false);
	}

	@Test
	void supplierBalanceDepositKeepsTailUnpaid() {
		assertBalanceDepositKeepsTailUnpaid(true);
	}

	@ParameterizedTest(name = "余额尾款：供应商商品={0}")
	@ValueSource(booleans = {false, true})
	void balanceTailRequiresIndependentTrade(boolean supplierOwned) {
		BalancePresale fixture = new BalancePresale(supplierOwned);
		Map<String, Object> depositEvent = fixture.pay(4, 13);
		String depositTradeId = (String) depositEvent.get("trade_id");
		assertThat(fixture.deposit.getTradeId()).isEqualTo(depositTradeId);
		assertThat(fixture.order.getPayStatus()).isEqualTo("ADVANCE_PAY");

		fixture.state.enterTailWindow(fixture.order.getCompanyId(), fixture.order.getOrderId());
		assertThat(fixture.order.getPayStatus()).isEqualTo("TAIL_PAY");
		// A delayed delivery of the deposit SUCCESS must not settle the tail once its window opens.
		assertThat(fixture.reconcile.reconcile(depositEvent)).isEmpty();
		fixture.assertTailUnpaid("TAIL_PAY");

		Map<String, Object> tailEvent = fixture.pay(131, 131);
		String tailTradeId = (String) tailEvent.get("trade_id");
		assertThat(tailTradeId).isNotEqualTo(depositTradeId);
		assertThat(fixture.trades).containsOnlyKeys(depositTradeId, tailTradeId);
		assertThat(fixture.deposit.getTradeId()).isEqualTo(depositTradeId);
		assertThat(fixture.tail.getTradeId()).isEqualTo(tailTradeId);
		assertThat(fixture.tail.getPayStatus()).isEqualTo("PAYED");
		assertThat(fixture.order.getOrderStatus()).isEqualTo("PAYED");
		assertThat(fixture.order.getPayStatus()).isEqualTo("PAYED");
		if (supplierOwned) {
			assertThat(fixture.supplierOrder.getOrderStatus()).isEqualTo("PAYED");
			assertThat(fixture.supplierOrder.getPayStatus()).isEqualTo("PAYED");
		}
		assertThat(fixture.paySuccessEvents).singleElement()
				.satisfies(event -> assertThat(event).containsEntry("trade_id", tailTradeId));
		fixture.verifyBalanceDebits(4L, 131L);
		verify(ordersTradeFinishDispatchPublisher, times(2)).publish(any());
	}

	private void assertBalanceDepositKeepsTailUnpaid(boolean supplierOwned) {
		BalancePresale fixture = new BalancePresale(supplierOwned);
		Map<String, Object> depositEvent = fixture.pay(4, 13);
		String depositTradeId = (String) depositEvent.get("trade_id");
		assertThat(fixture.deposit.getPayStatus()).isEqualTo("PAYED");
		assertThat(fixture.deposit.getTradeId()).isEqualTo(depositTradeId);
		fixture.assertTailUnpaid("ADVANCE_PAY");
		if (supplierOwned) {
			assertThat(fixture.supplierOrder.getOrderStatus()).isEqualTo("NOTPAY");
			assertThat(fixture.supplierOrder.getPayStatus()).isEqualTo("ADVANCE_PAY");
		}
		assertThat(fixture.reconcile.reconcile(depositEvent)).isEmpty();
		fixture.assertTailUnpaid("ADVANCE_PAY");
		assertThat(fixture.deposit.getTradeId()).isEqualTo(depositTradeId);
		assertThat(fixture.trades).containsOnlyKeys(depositTradeId);
		assertThat(fixture.paySuccessEvents).isEmpty();
		fixture.verifyBalanceDebits(4L);
		verify(ordersTradeFinishDispatchPublisher).publish(any());
	}

	private final class BalancePresale {
		private static final long COMPANY_ID = 101L;
		private static final long ORDER_ID = 2001L;
		private static final long DISTRIBUTOR_ID = 12L;

		private final Map<String, Trade> trades = new LinkedHashMap<>();
		private final NormalOrders order = new NormalOrders();
		private final SupplierOrder supplierOrder = new SupplierOrder();
		private final OrderPresalePaymentNode deposit = node(1L, "deposit", 13, 9);
		private final OrderPresalePaymentNode tail = node(2L, "tail", 131, 0);
		private final List<Map<String, Object>> paySuccessEvents = new ArrayList<>();
		private final List<Map<String, Object>> finishEvents = new ArrayList<>();
		private final AftersalesRefundService refundService = mock(AftersalesRefundService.class);
		private final OrderPresalePaymentStateService state;
		private final OrdersTradeFinishReconcileService reconcile;

		@SuppressWarnings("unchecked")
		private BalancePresale(boolean supplierOwned) {
			order.setCompanyId(COMPANY_ID);
			order.setOrderId(ORDER_ID);
			order.setDistributorId(DISTRIBUTOR_ID);
			order.setOrderStatus("NOTPAY");
			order.setPayStatus("NOTPAY");
			order.setIsPresale(true);
			long now = System.currentTimeMillis() / 1000;
			order.setPresaleSnapshot("{\"presale_type\":\"deposit\",\"tail_start\":" + (now - 60)
					+ ",\"tail_end\":" + (now + 3600) + "}");
			order.setSupplierId(supplierOwned ? 77 : 0);
			supplierOrder.setOrderStatus("NOTPAY");
			supplierOrder.setPayStatus("NOTPAY");
			supplierOrder.setSupplierId(order.getSupplierId());

			NormalOrdersMapper orders = platformOrders;
			OrderPresalePaymentNodeMapper nodes = platformNodes;
			SupplierOrderMapper supplierOrders = mock(SupplierOrderMapper.class);
			when(orders.selectOne(any())).thenAnswer(call -> {
				AbstractWrapper<?, ?, ?> query = call.getArgument(0);
				String where = query.getSqlSegment();
				assertThat(equalityValue(query, where, "company_id")).isEqualTo(COMPANY_ID);
				assertThat(equalityValue(query, where, "order_id")).isEqualTo(ORDER_ID);
				return order;
			});
			lenient().when(orders.update(any(), any())).thenAnswer(call -> {
				LambdaUpdateWrapper<NormalOrders> update = call.getArgument(1);
				String expectedStatus = (String) equalityValue(update, update.getSqlSegment(), "pay_status");
				if (expectedStatus != null && !expectedStatus.equals(order.getPayStatus())) {
					return 0;
				}
				Optional.ofNullable(assignedStatus(update, "pay_status")).ifPresent(order::setPayStatus);
				Optional.ofNullable(assignedStatus(update, "order_status")).ifPresent(order::setOrderStatus);
				return 1;
			});
			when(nodes.selectOne(any())).thenAnswer(call -> {
				AbstractWrapper<?, ?, ?> query = call.getArgument(0);
				String where = query.getSqlSegment();
				assertThat(equalityValue(query, where, "company_id")).isEqualTo(COMPANY_ID);
				assertThat(equalityValue(query, where, "order_id")).isEqualTo(ORDER_ID);
				return switch ((String) equalityValue(query, where, "node_type")) {
					case "deposit" -> deposit;
					case "tail" -> tail;
					case "full" -> node(3L, "full", 25, 0);
					default -> null;
				};
			});
			lenient().when(nodes.update(any(), any())).thenAnswer(call -> {
				LambdaUpdateWrapper<OrderPresalePaymentNode> update = call.getArgument(1);
				String where = update.getSqlSegment();
				Object id = equalityValue(update, where, "id");
				OrderPresalePaymentNode node = deposit.getId().equals(id) ? deposit : tail;
				assertThat(id).isEqualTo(node.getId());
				if (!node.getPayStatus().equals(equalityValue(update, where, "pay_status"))) {
					return 0;
				}
				node.setPayStatus(assignedStatus(update, "pay_status"));
				node.setTradeId(assignedStatus(update, "trade_id"));
				return 1;
			});
			if (supplierOwned) {
				when(supplierOrders.update(any(), any())).thenAnswer(call -> {
					LambdaUpdateWrapper<SupplierOrder> update = call.getArgument(1);
					String where = update.getSqlSegment();
					assertThat(equalityValue(update, where, "company_id")).isEqualTo(COMPANY_ID);
					assertThat(equalityValue(update, where, "order_id")).isEqualTo(ORDER_ID);
					Optional.ofNullable(assignedStatus(update, "pay_status")).ifPresent(supplierOrder::setPayStatus);
					Optional.ofNullable(assignedStatus(update, "order_status")).ifPresent(supplierOrder::setOrderStatus);
					return 1;
				});
			}

			state = new OrderPresalePaymentStateService(nodes, orders, mock(ObjectProvider.class), mock(ObjectProvider.class),
                mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
                mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
                mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
			OrdersTradeFinishNormalOrderPaySuccessApplyService apply = new OrdersTradeFinishNormalOrderPaySuccessApplyService(
					orders, mock(NormalOrdersItemsMapper.class), mock(OrderAssociationsMapper.class), supplierOrders,
					mock(OrderValiditySettingRedisReadService.class), state, mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
			apply.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
			reconcile = new OrdersTradeFinishReconcileService(orders, tradeMapper, apply, refundService);

			lenient().when(tradeMapper.selectOne(any())).thenAnswer(call -> {
				AbstractWrapper<?, ?, ?> query = call.getArgument(0);
				String where = query.getSqlSegment();
				Object tradeId = equalityValue(query, where, "trade_id");
				if (tradeId != null) {
					return trades.get(tradeId);
				}
				return trades.values().stream()
						.filter(trade -> trade.getTradeState().equals(equalityValue(query, where, "trade_state")))
						.filter(trade -> trade.getCurPayFee().equals(equalityValue(query, where, "cur_pay_fee")))
						.filter(trade -> java.util.Objects.equals(trade.getPresaleNodeType(),
								equalityValue(query, where, "presale_node_type")))
						.findFirst().orElse(null);
			});
			lenient().when(tradeMapper.selectById(anyString())).thenAnswer(call -> trades.get(call.getArgument(0)));
			lenient().when(tradeMapper.insert(any(Trade.class))).thenAnswer(call -> {
				Trade trade = call.getArgument(0);
				assertThat(trades.putIfAbsent(trade.getTradeId(), trade)).isNull();
				return 1;
			});
			lenient().when(tradeMapper.update(any(), any())).thenAnswer(call -> {
				LambdaUpdateWrapper<Trade> update = call.getArgument(1);
				String where = update.getSqlSegment();
				Trade trade = trades.get(equalityValue(update, where, "trade_id"));
				if (trade == null || !trade.getTradeState().equals(equalityValue(update, where, "trade_state"))) {
					return 0;
				}
				trade.setTradeState(assignedStatus(update, "trade_state"));
				trade.setTradeNo(assignedStatus(update, "trade_no"));
				return 1;
			});
			DistributionDistributorPeek shop = new DistributionDistributorPeek();
			shop.setShopCode("S12");
			lenient().when(distributionDistributorPeekMapper.selectOne(any())).thenReturn(shop);
			lenient().when(normalOrderNumericIdService.generate(1L)).thenReturn(90001L, 90002L);
			lenient().doAnswer(call -> {
				Map<String, Object> event = call.getArgument(0);
				finishEvents.add(event);
				reconcile.reconcile(event).ifPresent(paySuccessEvents::add);
				return null;
			}).when(ordersTradeFinishDispatchPublisher).publish(any());
		}

		private String prepareChannelTrade(int cash, String forgedPhase) {
			Map<String, Object> data = minimalPaymentData(COMPANY_ID, String.valueOf(ORDER_ID), "wxpay", cash);
			data.put("presale_node_type", forgedPhase);
			Map<?, ?> result = (Map<?, ?>) service.doPayment(Map.of(), data, false).get("trade_info");
			return (String) result.get("trade_id");
		}

		private Map<String, Object> pay(int cash, int nodeAmount) {
			String orderId = String.valueOf(ORDER_ID);
			Map<String, Object> data = minimalPaymentData(COMPANY_ID, orderId, "deposit", cash);
			data.put("order_id_numeric", ORDER_ID);
			data.put("shop_id", DISTRIBUTOR_ID);
			data.put("distributor_id", DISTRIBUTOR_ID);
			data.put("trade_source_type", "normal_normal");
			data.put("total_fee", nodeAmount);
			int before = finishEvents.size();
			Map<String, Object> result = service.doPayment(Map.of(), data, false);
			assertThat(result.get("pay_status")).isEqualTo(true);
			assertThat(finishEvents).hasSize(before + 1);
			Map<String, Object> event = finishEvents.getLast();
			assertTradeFinishBrokerageProducerKeys(event, COMPANY_ID, orderId, "deposit");
			assertTradeFinishLinkMemberProducerKeys(event, 1L, COMPANY_ID, DISTRIBUTOR_ID, DISTRIBUTOR_ID);
			assertThat(event).containsEntry("presale_node_type", before == 0 ? "deposit" : "tail");
			assertThat(event).containsEntry("trade_source_type", "normal_normal")
					.containsEntry("trade_state", "SUCCESS").containsEntry("pay_fee", cash);
			assertThat(event.get("trade_id")).asString().startsWith("S12");
			assertThat(result.get("trade_info")).isEqualTo(Map.of("order_id", orderId,
					"trade_id", event.get("trade_id"), "trade_source_type", "normal_normal"));
			return event;
		}

		private void assertTailUnpaid(String payStatus) {
			assertThat(order.getOrderStatus()).isEqualTo("NOTPAY");
			assertThat(order.getPayStatus()).isEqualTo(payStatus);
			assertThat(tail.getPayStatus()).isEqualTo("NOTPAY");
			assertThat(tail.getTradeId()).isNull();
			assertThat(paySuccessEvents).isEmpty();
		}

		private void verifyBalanceDebits(Long... cash) {
			verify(depositTradeConsumeService, times(cash.length)).consume(tradeRowCaptor.capture());
			assertThat(tradeRowCaptor.getAllValues())
					.extracting(row -> (Long) row.get("money")).containsExactly(cash);
			verifyNoInteractions(ordersExternalPayParamBuildService, pointMemberAddPointService, refundService);
		}

		private static OrderPresalePaymentNode node(long id, String type, int amount, int pointFee) {
			OrderPresalePaymentNode node = new OrderPresalePaymentNode();
			node.setId(id);
			node.setCompanyId(COMPANY_ID);
			node.setOrderId(ORDER_ID);
			node.setNodeType(type);
			node.setAmount(amount);
			node.setPointFee(pointFee);
			return node;
		}
	}

	private static String assignedStatus(LambdaUpdateWrapper<?> update, String column) {
		return (String) equalityValue(update, update.getSqlSet(), column);
	}

	/** Reads a bound parameter for one equality predicate or SET assignment in the in-memory mappers. */
	private static Object equalityValue(AbstractWrapper<?, ?, ?> wrapper, String sql, String column) {
		var parameter = Pattern.compile("\\b" + column + "\\s*=\\s*#\\{ew\\.paramNameValuePairs\\.(\\w+)}").matcher(sql);
		return parameter.find() ? wrapper.getParamNameValuePairs().get(parameter.group(1)) : null;
	}

	/**
	 * Producer keys expected on every Wxapp sync SUCCESS publish capture — same snake_case fields {@link
	 * cn.shopex.ecshopx.orders.service.brokerage.TradeFinishCountBrokerageBusService} gates on after {@code
	 * listener:orders.listeners.TradeFinishCountBrokerage} receives the row.
	 */
	private static void assertTradeFinishBrokerageProducerKeys(
			Map<String, Object> published, long companyId, String orderId, String payType) {
		assertThat(published.get("company_id")).isEqualTo(String.valueOf(companyId));
		assertThat(published.get("order_id")).isEqualTo(orderId);
		assertThat(published.get("pay_type")).isEqualTo(payType);
	}

	/**
	 * Keys consumed from the same {@code EVENT_TRADE_FINISH} row as {@code TradeFinishLinkMember}; values align with
	 * {@link Trade} row-to-map shape; numeric fields may be {@link String} or {@link Number} (use local {@link #longish}).
	 */
	private static void assertTradeFinishLinkMemberProducerKeys(
			Map<String, Object> published,
			long expectedUserId,
			long expectedCompanyId,
			long expectedShopId,
			long expectedDistributorId) {
		assertThat(published).isNotNull();
		assertThat(longish(published.get("user_id"))).isEqualTo(expectedUserId);
		assertThat(longish(published.get("company_id"))).isEqualTo(expectedCompanyId);
		assertThat(longish(published.get("shop_id"))).isEqualTo(expectedShopId);
		assertThat(longish(published.get("distributor_id"))).isEqualTo(expectedDistributorId);
	}

	/**
	 * Keys {@link cn.shopex.ecshopx.orders.dispatch.printer.PrinterOrderBusService} gates on the published trade row
	 * (fen amounts; values may be {@link String} or {@link Number}).
	 */
	private static void assertTradeFinishPrinterOrderProducerKeys(
			Map<String, Object> published,
			long expectedCompanyId,
			String expectedOrderId,
			long expectedDistributorId,
			int expectedPayFeeFen,
			int expectedDiscountFeeFen) {
		assertThat(published).isNotNull();
		assertThat(longish(published.get("company_id"))).isEqualTo(expectedCompanyId);
		assertThat(published.get("order_id")).isEqualTo(expectedOrderId);
		assertThat(longish(published.get("distributor_id"))).isEqualTo(expectedDistributorId);
		assertThat(intish(published.get("pay_fee"))).isEqualTo(expectedPayFeeFen);
		assertThat(intish(published.get("discount_fee"))).isEqualTo(expectedDiscountFeeFen);
	}

	/**
	 * Minimal producer gate keys on the trade row for {@code TradeFinishFapiao} (same field presence and equality style
	 * as {@link cn.shopex.ecshopx.orders.service.payment.OrdersTradePaymentCallbackServiceTradePayFinishStatisticsPublishTest#successStatus_ordersTradeFinishPublish_includesTradeFinishFapiaoGateKeys}).
	 */
	private static void assertTradeFinishFapiaoProducerKeys(
			Map<String, Object> published,
			long expectedCompanyId,
			String expectedOrderId,
			long expectedUserId,
			String expectedTradeSourceType) {
		assertThat(published).isNotNull();
		assertThat(published).containsKeys("company_id", "order_id", "user_id", "trade_source_type", "trade_state");
		assertThat(String.valueOf(published.get("trade_state"))).isEqualTo("SUCCESS");
		assertThat(String.valueOf(published.get("order_id"))).isEqualTo(expectedOrderId);
		assertThat(String.valueOf(published.get("company_id"))).isEqualTo(String.valueOf(expectedCompanyId));
		assertThat(longish(published.get("user_id"))).isEqualTo(expectedUserId);
		assertThat(String.valueOf(published.get("trade_source_type"))).isEqualTo(expectedTradeSourceType);
	}

	/**
	 * Minimal producer gate keys for {@code TradeFinishCustomDeclareOrder} wxpay path ({@link
	 * cn.shopex.ecshopx.orders.dispatch.TradeFinishCustomDeclareOrderDispatchListener} and {@link
	 * cn.shopex.ecshopx.orders.service.customs.TradeFinishCustomDeclareOrderBusService}), including non-empty {@code
	 * trade_id} for row handling.
	 */
	private static void assertTradeFinishCustomDeclareOrderWxpayProducerKeys(
			Map<String, Object> published,
			long expectedCompanyId,
			String expectedOrderId,
			long expectedUserId,
			String expectedTradeSourceType) {
		assertThat(published).isNotNull();
		assertThat(published)
				.containsKeys(
						"company_id",
						"order_id",
						"user_id",
						"trade_source_type",
						"trade_state",
						"pay_type",
						"trade_id");
		assertThat(String.valueOf(published.get("trade_state"))).isEqualTo("SUCCESS");
		assertThat(String.valueOf(published.get("pay_type")).trim().toLowerCase(Locale.ROOT)).isEqualTo("wxpay");
		assertThat(String.valueOf(published.get("trade_id")).trim()).isNotEmpty();
		assertThat(String.valueOf(published.get("order_id"))).isEqualTo(expectedOrderId);
		assertThat(String.valueOf(published.get("company_id"))).isEqualTo(String.valueOf(expectedCompanyId));
		assertThat(longish(published.get("user_id"))).isEqualTo(expectedUserId);
		assertThat(String.valueOf(published.get("trade_source_type"))).isEqualTo(expectedTradeSourceType);
	}

	/**
	 * Gate keys for {@code listener:orders.listeners.TradeFinishWorkWechatNotify} / {@link
	 * cn.shopex.ecshopx.orders.dispatch.OrdersTradeFinishWorkWechatDispatchListener}: non-blank {@code company_id} and
	 * {@code order_id} after string conversion (aligned with {@link
	 * cn.shopex.ecshopx.orders.service.workwechat.TradeFinishWorkWechatNotifyService#dispatchTradeFinishWorkWechatDeliveryWaitJobs}).
	 */
	private static void assertTradeFinishWorkWechatNotifyGateKeys(
			Map<String, Object> published, long companyId, String orderIdLiteral) {
		assertThat(published).isNotNull();
		assertThat(published.get("company_id")).isEqualTo(String.valueOf(companyId));
		assertThat(published.get("order_id")).isEqualTo(orderIdLiteral);
		assertThat(String.valueOf(published.get("order_id")).trim()).isNotEmpty();
	}

	private static Long longish(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(raw).trim());
	}

	private static Integer intish(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		return Integer.parseInt(String.valueOf(raw).trim());
	}

	private void stubInsertAndLocalPayFinalize() {
		when(tradeMapper.selectOne(any())).thenReturn(null);
		when(tradeMapper.insert(any(Trade.class)))
				.thenAnswer(
						invocation -> {
							Trade row = invocation.getArgument(0, Trade.class);
							when(tradeMapper.selectById(row.getTradeId())).thenReturn(row);
							when(tradeMapper.update(any(), any()))
									.thenAnswer(
											u -> {
												row.setTradeState("SUCCESS");
												row.setPayType("localPay");
												row.setTradeNo("stub-no");
												return 1;
											});
							return 1;
						});
	}

	private static Map<String, Object> minimalPaymentData(
			long companyId, String orderId, String payType, int payFee) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("company_id", companyId);
		data.put("order_id", orderId);
		data.put("order_id_numeric", 2001L);
		data.put("distributor_id", 0L);
		data.put("pay_type", payType);
		data.put("pay_fee", payFee);
		data.put("user_id", 1L);
		data.put("shop_id", 0L);
		data.put("body", "test body");
		return data;
	}

	private static Trade cloneTradeNotPay(Trade source) {
		Trade t = shallowCopyTrade(source);
		t.setTradeState("NOTPAY");
		return t;
	}

	private static Trade cloneTradeSuccess(Trade source) {
		Trade t = shallowCopyTrade(source);
		t.setTradeState("SUCCESS");
		t.setTradeNo("stub-no");
		return t;
	}

	private static Trade shallowCopyTrade(Trade source) {
		Trade t = new Trade();
		t.setTradeId(source.getTradeId());
		t.setOrderId(source.getOrderId());
		t.setCompanyId(source.getCompanyId());
		t.setShopId(source.getShopId());
		t.setDistributorId(source.getDistributorId());
		t.setDealerId(source.getDealerId());
		t.setTradeSourceType(source.getTradeSourceType());
		t.setUserId(source.getUserId());
		t.setPayFee(source.getPayFee());
		t.setTotalFee(source.getTotalFee());
		t.setPayType(source.getPayType());
		t.setPayChannel(source.getPayChannel());
		t.setTimeStart(source.getTimeStart());
		return t;
	}
}
