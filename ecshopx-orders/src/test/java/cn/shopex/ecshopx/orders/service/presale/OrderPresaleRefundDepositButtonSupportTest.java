package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPresaleRefundDepositButtonSupportTest {
	@Mock OrderPresalePaymentNodeMapper nodeMapper;
	private OrderPresaleRefundDepositButtonSupport support;

	@BeforeEach
	void setUp() {
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(new MybatisConfiguration(), ""), OrderPresalePaymentNode.class);
		support = new OrderPresaleRefundDepositButtonSupport(nodeMapper);
	}

	@Test
	void supplierOrderDoesNotExposeRefundDepositEvenWithZeroMainSupplierId() {
		Map<String, Object> order = order("supplier");
		order.put("supplier_id", 0);
		Map<String, Object> app = new LinkedHashMap<>();
		app.put("buttons", List.of(Map.of("type", "contact", "name", "联系客户")));

		support.maybeAddButton(order, app);

		assertThat(app.get("buttons")).isEqualTo(List.of(Map.of("type", "contact", "name", "联系客户")));
		verifyNoInteractions(nodeMapper);
	}

	@Test
	void platformOrderKeepsRefundDepositButton() {
		OrderPresalePaymentNode node = new OrderPresalePaymentNode();
		node.setPayStatus("PAYED");
		node.setRefundStatus("NONE");
		node.setAmount(100);
		when(nodeMapper.selectOne(any())).thenReturn(node);
		Map<String, Object> app = new LinkedHashMap<>();

		support.maybeAddButton(order("self"), app);

		assertThat(app.get("buttons")).isEqualTo(List.of(Map.of("type", "refund_deposit", "name", "退定金")));
	}

	private Map<String, Object> order(String holder) {
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("company_id", 1L);
		order.put("order_id", 2L);
		order.put("is_presale", true);
		order.put("order_status", "CANCEL");
		order.put("order_holder", holder);
		return order;
	}
}
