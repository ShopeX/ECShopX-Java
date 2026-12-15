package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.OrdersDispatchEventNames;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchOptions;
import cn.shopex.ecshopx.dispatch.integration.OrderProcessLogPublishPortImpl;
import cn.shopex.ecshopx.espier.domain.OfflineBankAccount;
import cn.shopex.ecshopx.espier.mapper.OfflineBankAccountMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OfflinePayment;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OfflinePaymentMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("EVENT_ORDER_PROCESS_LOG: wxapp offline upload voucher publishEvent probe")
class WxappOfflinePaymentUploadVoucherOrderProcessLogDispatchPublishProbeTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, OfflinePayment.class);
		TableInfoHelper.initTableInfo(assistant, OfflineBankAccount.class);
	}

	@Mock
	private OfflinePaymentMapper offlinePaymentMapper;

	@Mock
	private NormalOrdersMapper normalOrdersMapper;

	@Mock
	private OfflineBankAccountMapper offlineBankAccountMapper;

	@Mock
	private HttpServletRequest httpServletRequest;

	@Captor
	private ArgumentCaptor<Map<String, Object>> payloadCaptor;

	private DispatchFacade dispatchFacade;
	private OrderProcessLogPublishPort orderProcessLogPublishPort;
	private ObjectMapper objectMapper;
	private OrderPresalePaymentStateService presalePaymentStateService;
	private WxappOfflinePaymentUploadVoucherService service;

	@BeforeEach
	void setUp() {
		dispatchFacade = mock(DispatchFacade.class);
		orderProcessLogPublishPort = new OrderProcessLogPublishPortImpl(dispatchFacade);
		presalePaymentStateService = mock(OrderPresalePaymentStateService.class);
		objectMapper = new ObjectMapper();
		service = new WxappOfflinePaymentUploadVoucherService(
				offlinePaymentMapper,
				normalOrdersMapper,
				offlineBankAccountMapper,
				orderProcessLogPublishPort,
				presalePaymentStateService,
				objectMapper);
	}

	@Test
	void uploadVoucher_success_invokesPublishEventOnce_withOfflineTransferPayload() {
		long companyId = 11L;
		long userId = 22L;
		long orderId = 33_001L;
		long bankAccountId = 5L;

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("order_id", orderId);
		merged.put("bank_account_id", bankAccountId);
		merged.put("voucher_pic", List.of("https://img.example/v.jpg"));
		merged.put("transfer_remark", "probe transfer note");

		Map<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", companyId);
		auth.put("user_id", userId);

		NormalOrders order = new NormalOrders();
		order.setOrderId(orderId);
		order.setCompanyId(companyId);
		order.setSupplierId(null);
		order.setUserId(userId);
		order.setOrderStatus("NOTPAY");
		order.setPayType("offline_pay");
		order.setSalesmanId(0L);
		order.setTotalFee("9900");
		order.setIsPresale(true);
		order.setPayStatus("NOTPAY");
		when(presalePaymentStateService.cashPayableOf(companyId, orderId, "deposit")).thenReturn(1500);
		order.setShopId(3L);
		order.setDistributorId(0L);

		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(offlinePaymentMapper.selectOne(any())).thenReturn(null);

		OfflineBankAccount acc = new OfflineBankAccount();
		acc.setId(bankAccountId);
		acc.setCompanyId(companyId);
		acc.setBankAccountName("acct");
		acc.setBankAccountNo("622200");
		acc.setBankName("ICBC");
		acc.setChinaUmsNo("");
		when(offlineBankAccountMapper.selectOne(any())).thenReturn(acc);

		when(offlinePaymentMapper.insert(any(OfflinePayment.class))).thenReturn(1);
		when(normalOrdersMapper.update(isNull(), any())).thenReturn(1);

		service.uploadOfflineVoucher(httpServletRequest, merged, auth);

		ArgumentCaptor<OfflinePayment> payment = ArgumentCaptor.forClass(OfflinePayment.class);
		verify(offlinePaymentMapper).insert(payment.capture());
		assertEquals("deposit", payment.getValue().getNodeType());
		assertEquals(1500L, payment.getValue().getTotalFee());
		assertEquals(1500L, payment.getValue().getPayFee());

		verify(dispatchFacade, times(1))
				.publishEvent(
						eq(OrdersDispatchEventNames.EVENT_ORDER_PROCESS_LOG),
						payloadCaptor.capture(),
						eq(DispatchOptions.oplQueuedAfterCommit()));

		Map<String, Object> payload = payloadCaptor.getValue();
		assertEquals(orderId, payload.get("order_id"));
		assertEquals(companyId, payload.get("company_id"));
		assertEquals(0L, payload.get("supplier_id"));
		assertEquals("user", payload.get("operator_type"));
		assertEquals(userId, payload.get("operator_id"));
		assertEquals("线下转账提交", payload.get("remarks"));
		assertEquals("订单号：" + orderId + "，线下转账信息提交", payload.get("detail"));

		@SuppressWarnings("unchecked")
		Map<String, Object> params = (Map<String, Object>) payload.get("params");
		assertEquals(companyId, ((Number) params.get("company_id")).longValue());
		assertEquals(userId, ((Number) params.get("user_id")).longValue());
		assertEquals(orderId, ((Number) params.get("order_id")).longValue());
		assertEquals(bankAccountId, ((Number) params.get("bank_account_id")).longValue());
	}
}
