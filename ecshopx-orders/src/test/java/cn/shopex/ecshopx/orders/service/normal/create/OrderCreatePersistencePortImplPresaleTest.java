package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderProfitByOrderResultPort;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelSupplierMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-10653：persist 写入 is_presale / presale_snapshot / tail_pay_deadline。 */
@ExtendWith(MockitoExtension.class)
class OrderCreatePersistencePortImplPresaleTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderPromotionsMapper orderPromotionsMapper;
	@Mock OrderAssociationsMapper orderAssociationsMapper;
	@Mock NormalOrdersRelSupplierMapper normalOrdersRelSupplierMapper;
	@Mock NormalOrderNumericIdService normalOrderNumericIdService;
	@Mock OrderProfitByOrderResultPort orderProfitByOrderResultPort;
	@Mock CompanyDefaultCurrencyService companyDefaultCurrencyService;

	OrderCreatePersistencePortImpl port;

	@BeforeEach
	void setUp() {
		port =
				new OrderCreatePersistencePortImpl(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderPromotionsMapper,
						orderAssociationsMapper,
						normalOrdersRelSupplierMapper,
						normalOrderNumericIdService,
						orderProfitByOrderResultPort,
						companyDefaultCurrencyService,
						new ObjectMapper());
	}

	@Test
	void persistOrder_writesPresaleColumnsFromOrderData() {
		CurrencyExchangeRate cny = new CurrencyExchangeRate();
		cny.setCurrency("CNY");
		cny.setRate(1.0);
		cny.setSymbol("￥");
		when(companyDefaultCurrencyService.getCur(1L)).thenReturn(cny);

		NormalOrderCreateParams p = new NormalOrderCreateParams();
		Map<String, Object> od = p.getOrderData();
		od.put("order_id", 900_000_001L);
		od.put("company_id", 1L);
		od.put("user_id", 2L);
		od.put("mobile", "15901872216");
		od.put("order_type", "normal");
		od.put("order_class", "normal");
		od.put("receipt_type", "logistics");
		od.put("order_source", "member");
		od.put("title", "presale");
		od.put("total_fee", 10000);
		od.put("item_fee", 10000);
		od.put("pay_type", "offline");
		od.put("is_online_order", Boolean.TRUE);
		od.put("is_presale", true);
		od.put("presale_snapshot", "{\"presale_type\":\"deposit\",\"deposit_amount\":3000}");
		od.put("tail_pay_deadline", 1_800_864_000);
		od.put("items", List.of(Map.of("item_id", 42L, "num", 1, "price", 10000)));

		port.persistOrder(p);

		ArgumentCaptor<NormalOrders> captor = ArgumentCaptor.forClass(NormalOrders.class);
		org.mockito.Mockito.verify(normalOrdersMapper).insert(captor.capture());
		NormalOrders order = captor.getValue();
		assertThat(order.getIsPresale()).isTrue();
		assertThat(order.getPresaleSnapshot()).contains("deposit");
		assertThat(order.getTailPayDeadline()).isEqualTo(1_800_864_000);
	}
}