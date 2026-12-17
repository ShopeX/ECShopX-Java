package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10824 节点金额/抵扣落库。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderPresaleNodePaymentServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	OrderPresaleNodePaymentService service;

	@BeforeEach
	void setUp() {
		service = new OrderPresaleNodePaymentService(nodeMapper);
	}

	private OrderPresalePaymentNode node(String type, int amount) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setCompanyId(COMPANY_ID);
		n.setOrderId(ORDER_ID);
		n.setNodeType(type);
		n.setAmount(amount);
		n.setPayStatus("NOTPAY");
		return n;
	}

	private void mockNode(OrderPresalePaymentNode n) {
		when(nodeMapper.selectOne(any())).thenAnswer(inv -> n);
	}

	/** F-206 AC-002：定金预售 A/D/T 分别写入 deposit/tail 双节点。 */
	@Test
	void applyPayableWritesDepositAndTailNodes() {
		OrderPresalePaymentNode deposit = node("deposit", 0);
		OrderPresalePaymentNode tail = node("tail", 0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit, tail);

		service.applyPayable(COMPANY_ID, ORDER_ID, "deposit", 17000, 5100, 11900);

		ArgumentCaptor<OrderPresalePaymentNode> captor = ArgumentCaptor.forClass(OrderPresalePaymentNode.class);
		verify(nodeMapper, times(2)).updateById(captor.capture());
		assertThat(captor.getAllValues().get(0).getAmount()).isEqualTo(5100);
		assertThat(captor.getAllValues().get(1).getAmount()).isEqualTo(11900);
	}

	/** AC-005/007：积分分摊与储值钳制写入节点快照；尾款积分预写。 */
	@Test
	void applyDeductionsWritesSplitSnapshotWithClampedBalance() {
		OrderPresalePaymentNode deposit = node("deposit", 6000);
		OrderPresalePaymentNode tail = node("tail", 14000);
		when(nodeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(deposit, tail);

		service.applyDeductions(
				COMPANY_ID, ORDER_ID, "deposit", 6000, 14000, 300, 30000, 70, 7000, 99999, 100);

		ArgumentCaptor<OrderPresalePaymentNode> captor = ArgumentCaptor.forClass(OrderPresalePaymentNode.class);
		verify(nodeMapper, times(2)).updateById(captor.capture());
		OrderPresalePaymentNode depositUpdated = captor.getAllValues().get(0);
		OrderPresalePaymentNode tailUpdated = captor.getAllValues().get(1);
		assertThat(depositUpdated.getPointUse()).isEqualTo(300);
		assertThat(depositUpdated.getPointFee()).isEqualTo(30000);
		// 储值钳制：定金现金应付 = 6000 − 30000 < 0 → 0
		assertThat(depositUpdated.getDepositUse()).isZero();

		// 尾款积分预写快照；储值 = min(100, 14000 − 7000) = 100
		assertThat(tailUpdated.getPointUse()).isEqualTo(70);
		assertThat(tailUpdated.getPointFee()).isEqualTo(7000);
		assertThat(tailUpdated.getDepositUse()).isEqualTo(100);
	}

	/** 全款预售：积分在 splitPoints 的 pTail 槽，须写入 full 节点。 */
	@Test
	void applyDeductionsFullPresaleWritesPointOnFullNode() {
		OrderPresalePaymentNode full = node("full", 500);
		mockNode(full);

		service.applyDeductions(COMPANY_ID, ORDER_ID, "full", 0, 0, 0, 0, 3, 300, 0, 0);

		ArgumentCaptor<OrderPresalePaymentNode> captor = ArgumentCaptor.forClass(OrderPresalePaymentNode.class);
		verify(nodeMapper).updateById(captor.capture());
		assertThat(captor.getValue().getPointUse()).isEqualTo(3);
		assertThat(captor.getValue().getPointFee()).isEqualTo(300);
		assertThat(captor.getValue().getDepositUse()).isZero();
	}

	/** 节点缺失时拒绝（防脏数据静默）。 */
	@Test
	void applyPayableFailsWhenNodeMissing() {
		when(nodeMapper.selectOne(any())).thenReturn(null);

		assertThatThrownBy(() -> service.applyPayable(COMPANY_ID, ORDER_ID, "deposit", 1, 1, 0))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("节点不存在");
	}
}
