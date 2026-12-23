package cn.shopex.ecshopx.orders.service.payment;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.crypto.SensitiveFieldEncryptor;
import cn.shopex.ecshopx.common.dispatch.OrdersTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.port.VipGradeMembercardTradePaidPort;
import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.deposit.service.DepositTradeConsumeService;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.DistributionDistributorPeekMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.port.OrdersMiniProgramHfpayPayPort;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutTimeoutService;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.payment.service.AlipayPaymentConfigValidationService;
import cn.shopex.ecshopx.payment.service.WxpayPaymentConfigValidationService;
import cn.shopex.ecshopx.payment.service.membercard.MembercardAdapayPaymentSdkService;
import cn.shopex.ecshopx.payment.service.membercard.MembercardBsPayPaymentSdkService;
import cn.shopex.ecshopx.point.service.PointMemberAddPointService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class OrdersPaymentDoPaymentServiceCheckoutSnapshotFailTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Trade.class);
	}

	@Mock private TradeMapper tradeMapper;
	@Mock private NormalOrderNumericIdService normalOrderNumericIdService;
	@Mock private DistributionDistributorPeekMapper distributionDistributorPeekMapper;
	@Mock private SensitiveFieldEncryptor sensitiveFieldEncryptor;
	@Mock private CompanyDefaultCurrencyService companyDefaultCurrencyService;
	@Mock private TransactionTemplate transactionTemplate;
	@Mock private OrdersTradeFinishDispatchPublisher ordersTradeFinishDispatchPublisher;
	@Mock private PointMemberAddPointService pointMemberAddPointService;
	@Mock private DepositTradeConsumeService depositTradeConsumeService;
	@Mock private WxpayPaymentConfigValidationService wxpayPaymentConfigValidationService;
	@Mock private AlipayPaymentConfigValidationService alipayPaymentConfigValidationService;
	@Mock private SupplierSubOrdersForPaymentLoadService supplierSubOrdersForPaymentLoadService;
	@Mock private OrdersExternalPayParamBuildService ordersExternalPayParamBuildService;
	@Mock private MembercardBsPayPaymentSdkService membercardBsPayPaymentSdkService;
	@Mock private MembercardAdapayPaymentSdkService membercardAdapayPaymentSdkService;
	@Mock(name = "sharedStringRedisTemplate") private StringRedisTemplate sharedStringRedisTemplate;
	@Mock(name = "companysRedisTemplate") private StringRedisTemplate companysRedisTemplate;
	@Mock private ValueOperations<String, String> sharedValueOps;
	@Mock private HashOperations<String, Object, Object> sharedHashOps;
	@Mock private PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;

	@SuppressWarnings("unchecked")
	private final ObjectProvider<OrdersMiniProgramHfpayPayPort> hfpayPayPort = mock(ObjectProvider.class);

	@SuppressWarnings("unchecked")
	private final ObjectProvider<VipGradeMembercardTradePaidPort> vipGradeMembercardTradePaidPort =
			mock(ObjectProvider.class);

	private OrdersPaymentDoPaymentService service;

	@BeforeEach
	void setUp() {
		ObjectProvider<OrderCheckoutTimeoutService> timeoutProvider = mock(ObjectProvider.class);
		when(timeoutProvider.getIfAvailable()).thenReturn(checkoutTimeoutService);
		when(hfpayPayPort.getIfAvailable()).thenReturn(null);
		when(vipGradeMembercardTradePaidPort.getIfAvailable()).thenReturn(null);
		org.mockito.Mockito.lenient()
				.doAnswer(
						invocation -> {
							TransactionCallback<?> callback = invocation.getArgument(0);
							return callback.doInTransaction(mock(TransactionStatus.class));
						})
				.when(transactionTemplate)
				.execute(any());
		org.mockito.Mockito.lenient().when(normalOrderNumericIdService.generate(anyLong())).thenReturn(90001L);
		org.mockito.Mockito.lenient().when(sensitiveFieldEncryptor.encrypt(any())).thenReturn("enc-phone");
		CurrencyExchangeRate noFx = new CurrencyExchangeRate();
		noFx.setRate(null);
		org.mockito.Mockito.lenient().when(companyDefaultCurrencyService.getCur(anyLong())).thenReturn(noFx);
		org.mockito.Mockito.lenient().when(tradeMapper.selectOne(any())).thenReturn(null);
		org.mockito.Mockito.lenient().when(tradeMapper.insert(any(Trade.class))).thenReturn(1);

		@SuppressWarnings("unchecked")
		ObjectProvider<cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutPayService> checkoutPayProvider =
				mock(ObjectProvider.class);
		when(checkoutPayProvider.getIfAvailable()).thenReturn(null);

		service =
				new OrdersPaymentDoPaymentService(
						tradeMapper,
						normalOrderNumericIdService,
						distributionDistributorPeekMapper,
						sensitiveFieldEncryptor,
						companyDefaultCurrencyService,
						transactionTemplate,
						ordersTradeFinishDispatchPublisher,
						new ObjectMapper(),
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
						mock(OrderPresalePaymentStateService.class),
						checkoutPayProvider,
						null,
						null,
						timeoutProvider);
	}

	@Test
	void pointInsufficientReleasesCheckoutOccupy() {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("company_id", 1L);
		data.put("user_id", 9L);
		data.put("order_id", "100");
		data.put("order_id_numeric", 100L);
		data.put("pay_type", "point");
		data.put("pay_fee", 50);
		data.put("point_amount", 0);
		data.put("checkout_snapshot_id", 11L);

		assertThatThrownBy(() -> service.doPayment(Map.of(), data, false)).isInstanceOf(ResourceException.class);
		verify(checkoutTimeoutService).markPayFailedRetryableBySnapshotId(11L);
	}
}