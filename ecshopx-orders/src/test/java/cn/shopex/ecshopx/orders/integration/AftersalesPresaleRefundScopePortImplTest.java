package cn.shopex.ecshopx.orders.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.AftersalesPresaleRefundScopePort.PresaleRefundScope;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10653 / F-207：已发货售后按节点快照封顶；定金无视 deposit_refundable 必可申请。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AftersalesPresaleRefundScopePortImplTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock NormalOrdersMapper normalOrdersMapper;

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	AftersalesPresaleRefundScopePortImpl port;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
	}

	@BeforeEach
	void setUp() {
		port = new AftersalesPresaleRefundScopePortImpl(normalOrdersMapper, nodeMapper, new ObjectMapper());
	}

	@Test
	void nonPresaleOrderHasNoScope() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order(false, snapshot(false)));
		assertThat(port.resolveScope(COMPANY_ID, ORDER_ID)).isEmpty();
	}

	@Test
	void nonRefundableConfigStillIncludesDeposit() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order(true, snapshot(false)));
		when(nodeMapper.selectOne(any()))
				.thenReturn(node("deposit", "PAYED", 6000, 300), node("tail", "PAYED", 14000, 700));

		Optional<PresaleRefundScope> scope = port.resolveScope(COMPANY_ID, ORDER_ID);

		assertThat(scope).isPresent();
		assertThat(scope.get().refundableCash()).isEqualTo(19000);
		assertThat(scope.get().refundablePoint()).isEqualTo(1000);
		assertThat(scope.get().depositWithheld()).isFalse();
		assertThat(scope.get().nodeTypes()).isEqualTo("deposit,tail");
		assertThat(scope.get().nodes()).hasSize(2);
	}

	@Test
	void refundableDepositIsIncluded() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order(true, snapshot(true)));
		when(nodeMapper.selectOne(any()))
				.thenReturn(node("deposit", "PAYED", 6000, 300), node("tail", "PAYED", 14000, 700));

		Optional<PresaleRefundScope> scope = port.resolveScope(COMPANY_ID, ORDER_ID);

		assertThat(scope).isPresent();
		assertThat(scope.get().refundableCash()).isEqualTo(19000);
		assertThat(scope.get().refundablePoint()).isEqualTo(1000);
		assertThat(scope.get().depositWithheld()).isFalse();
	}

	@Test
	void missingNodesFallBackToStandardRules() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order(true, snapshot(false)));
		when(nodeMapper.selectOne(any())).thenReturn(null);
		assertThat(port.resolveScope(COMPANY_ID, ORDER_ID)).isEmpty();
	}

	private static NormalOrders order(boolean presale, String snapshotJson) {
		NormalOrders o = new NormalOrders();
		o.setCompanyId(COMPANY_ID);
		o.setOrderId(ORDER_ID);
		o.setIsPresale(presale);
		o.setPresaleSnapshot(snapshotJson);
		return o;
	}

	private static String snapshot(boolean depositRefundable) {
		return "{\"presale_type\":\"deposit\",\"deposit_refundable\":" + depositRefundable + "}";
	}

	private static OrderPresalePaymentNode node(String type, String payStatus, int amount, int pointFee) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setId(1L);
		n.setCompanyId(COMPANY_ID);
		n.setOrderId(ORDER_ID);
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setAmount(amount);
		n.setPointUse(pointFee);
		n.setPointFee(pointFee);
		n.setDepositFee(0);
		return n;
	}
}
