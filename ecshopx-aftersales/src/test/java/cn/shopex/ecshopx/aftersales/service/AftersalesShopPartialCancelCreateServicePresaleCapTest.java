package cn.shopex.ecshopx.aftersales.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.Aftersales;
import cn.shopex.ecshopx.aftersales.domain.AftersalesDetail;
import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesDetailMapper;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesMapper;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper;
import cn.shopex.ecshopx.aftersales.port.AftersalesRefundAsyncPort;
import cn.shopex.ecshopx.aftersales.support.AftersalesRefundEntityTradeRefundPayloadMapper;
import cn.shopex.ecshopx.aftersales.wdterp.WdtErpTradeAfterSaleBusPayloadBuilder;
import cn.shopex.ecshopx.common.dispatch.JushuitanTradeAftersalesDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeAfterSaleDispatchPublisher;
import cn.shopex.ecshopx.common.port.aftersales.AftersalesAgreedCouponRestorePort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderHeaderReadPort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderItemsReadPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.port.order.OrderSuccessTradeReadPort;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

/** ECX-10653 / F-207：预售已发货售后按节点快照封顶，行金额不得把不可退定金退出去。 */
class AftersalesShopPartialCancelCreateServicePresaleCapTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	private AftersalesShopPartialCancelCreateService service;
	private AftersalesDetailMapper aftersalesDetailMapper;
	private TransactionTemplate requiresNew;

	@BeforeEach
	@SuppressWarnings({"unchecked", "rawtypes"})
	void setUp() {
		AftersalesMapper aftersalesMapper = mock(AftersalesMapper.class);
		aftersalesDetailMapper = mock(AftersalesDetailMapper.class);
		AftersalesRefundMapper aftersalesRefundMapper = mock(AftersalesRefundMapper.class);
		OrderSuccessTradeReadPort tradePort = mock(OrderSuccessTradeReadPort.class);
		OrderNormalOrderItemsReadPort itemsPort = mock(OrderNormalOrderItemsReadPort.class);
		OrderNormalOrderHeaderReadPort headerPort = mock(OrderNormalOrderHeaderReadPort.class);

		when(aftersalesMapper.insert(any(Aftersales.class))).thenReturn(1);
		when(aftersalesMapper.selectOne(any())).thenAnswer(inv -> {
			Aftersales a = new Aftersales();
			a.setCompanyId(COMPANY_ID);
			a.setOrderId(ORDER_ID);
			a.setAftersalesType("ONLY_REFUND");
			return a;
		});
		when(aftersalesDetailMapper.insert(any(AftersalesDetail.class))).thenReturn(1);
		when(aftersalesRefundMapper.insert(any(AftersalesRefund.class))).thenReturn(1);
		when(aftersalesRefundMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> trade = new LinkedHashMap<>();
		trade.put("trade_id", "TR-CAP");
		trade.put("pay_type", "wxpay");
		trade.put("cur_fee_rate", 1.0);
		when(tradePort.primarySuccessTrade(eq(COMPANY_ID), eq(ORDER_ID))).thenReturn(Optional.of(trade));

		Map<String, Object> head = new LinkedHashMap<>();
		head.put("shop_id", 11L);
		head.put("distributor_id", 0L);
		head.put("merchant_id", 0L);
		head.put("pay_type", "wxpay");
		head.put("freight_type", "cash");
		when(headerPort.getHeader(eq(COMPANY_ID), eq(ORDER_ID))).thenReturn(Optional.of(head));

		Map<String, Object> line = new LinkedHashMap<>();
		line.put("id", 601L);
		line.put("num", 2);
		line.put("total_fee", 20000);
		line.put("point", 1000);
		line.put("supplier_id", 0L);
		line.put("distributor_id", 0L);
		line.put("goods_id", 1L);
		line.put("item_id", 10L);
		line.put("item_bn", "SKU-CAP");
		line.put("item_name", "item");
		line.put("order_item_type", "normal");
		line.put("pic", "");
		when(itemsPort.listItems(eq(COMPANY_ID), eq(ORDER_ID))).thenReturn(List.of(line));

		StringRedisTemplate redis = mock(StringRedisTemplate.class);
		org.springframework.data.redis.core.HashOperations<String, Object, Object> hashOps =
				mock(org.springframework.data.redis.core.HashOperations.class);
		when(redis.opsForHash()).thenReturn(hashOps);

		service = new AftersalesShopPartialCancelCreateService(
				aftersalesMapper,
				aftersalesDetailMapper,
				aftersalesRefundMapper,
				tradePort,
				itemsPort,
				headerPort,
				mock(OrderProcessLogPublishPort.class),
				mock(AftersalesRefundAsyncPort.class),
				redis,
				mock(JushuitanTradeAftersalesDispatchPublisher.class),
				new cn.shopex.ecshopx.aftersales.jushuitan.JushuitanTradeAftersalesBusPayloadBuilder(),
				mock(WdtErpTradeAfterSaleDispatchPublisher.class),
				new WdtErpTradeAfterSaleBusPayloadBuilder(),
				mock(TradeRefundDispatchPublisher.class),
				new AftersalesRefundEntityTradeRefundPayloadMapper(),
				mock(AftersalesAgreedCouponRestorePort.class),
						mock(cn.shopex.ecshopx.common.port.order.NormalOrderPartialCancelRestorePort.class));

		PlatformTransactionManager txMgr = mock(PlatformTransactionManager.class);
		when(txMgr.getTransaction(any())).thenReturn(new SimpleTransactionStatus(true));
		requiresNew = new TransactionTemplate(txMgr);
		requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
	}

	@Test
	void capsRefundToPresaleScopeWhenGiven() {
		Map<String, Object> detailRow = new LinkedHashMap<>();
		detailRow.put("id", 601L);
		detailRow.put("num", 2);

		requiresNew.executeWithoutResult(st -> service.createForShopPartialCancel(
				COMPANY_ID, ORDER_ID, 3300L, 0L, "system", 0L, "presale tail timeout",
				List.of(detailRow), 14000, 700));

		ArgumentCaptor<AftersalesDetail> cap = ArgumentCaptor.forClass(AftersalesDetail.class);
		org.mockito.Mockito.verify(aftersalesDetailMapper).insert(cap.capture());
		assertThat(cap.getValue().getRefundFee()).isEqualTo(14000);
		assertThat(cap.getValue().getRefundPoint()).isEqualTo(700);
	}

	@Test
	void keepsLineAmountWhenNoCapGiven() {
		Map<String, Object> detailRow = new LinkedHashMap<>();
		detailRow.put("id", 601L);
		detailRow.put("num", 2);

		requiresNew.executeWithoutResult(st -> service.createForShopPartialCancel(
				COMPANY_ID, ORDER_ID, 3300L, 0L, "admin", 99L, "plain", List.of(detailRow)));

		ArgumentCaptor<AftersalesDetail> cap = ArgumentCaptor.forClass(AftersalesDetail.class);
		org.mockito.Mockito.verify(aftersalesDetailMapper).insert(cap.capture());
		assertThat(cap.getValue().getRefundFee()).isEqualTo(20000);
		assertThat(cap.getValue().getRefundPoint()).isEqualTo(1000);
	}
}
