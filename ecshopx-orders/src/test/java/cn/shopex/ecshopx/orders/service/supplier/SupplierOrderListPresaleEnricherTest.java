package cn.shopex.ecshopx.orders.service.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleAdminListEnricher;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleListPayableEnricher;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierOrderListPresaleEnricherTest {

	private static final long COMPANY_ID = 1L;
	private static final long ORDER_ID = 5457908000130261L;

	@Mock
	NormalOrdersMapper normalOrdersMapper;

	@Mock
	OrderPresaleAdminListEnricher orderPresaleAdminListEnricher;

	@Mock
	OrderPresaleListPayableEnricher orderPresaleListPayableEnricher;

	private SupplierOrderListPresaleEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher =
				new SupplierOrderListPresaleEnricher(
						normalOrdersMapper, orderPresaleAdminListEnricher, orderPresaleListPayableEnricher);
	}

	@Test
	void enrichRowsMountsListFieldsAndDelegatesToAdminEnricher() {
		NormalOrders parent = new NormalOrders();
		parent.setOrderId(ORDER_ID);
		parent.setIsPresale(true);
		parent.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"tail_start\":1790000000,\"tail_end\":1790008640}");
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(parent));

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("order_id", ORDER_ID);
		row.put("order_status", "NOTPAY");
		row.put("pay_status", "NOTPAY");

		enricher.enrichRows(COMPANY_ID, List.of(row));

		assertThat(row)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_tail_start", 1790000000)
				.containsEntry("presale_tail_end", 1790008640)
				.containsKey("presale_snapshot");
		verify(normalOrdersMapper).selectList(any());
		verify(orderPresaleAdminListEnricher).enrichRows(COMPANY_ID, List.of(row));
		verify(orderPresaleListPayableEnricher).enrichRows(COMPANY_ID, List.of(row));
	}

	@Test
	void enrichRowsNonPresaleSetsFalseFlag() {
		NormalOrders parent = new NormalOrders();
		parent.setOrderId(ORDER_ID);
		parent.setIsPresale(false);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(parent));

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("order_id", ORDER_ID);

		enricher.enrichRows(COMPANY_ID, List.of(row));

		assertThat(row).containsEntry("is_presale", false).doesNotContainKey("presale_snapshot");
		verify(orderPresaleAdminListEnricher).enrichRows(COMPANY_ID, List.of(row));
	}
}