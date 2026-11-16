package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10797 预售订单富化与节点落库。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NormalOrderPresaleEnrichmentServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	NormalOrderPresaleEnrichmentService service;

	@BeforeEach
	void setUp() {
		service = new NormalOrderPresaleEnrichmentService(nodeMapper);
	}

	private PresaleOrderContext ctx(String presaleType, int depositAmount, int tailAmount, int totalFee, Integer tailDeadline) {
		return new PresaleOrderContext(
				COMPANY_ID, 9L, 2002L, presaleType, totalFee, depositAmount, tailAmount, totalFee,
				tailDeadline, 1_800_000_000L, 1_800_086_400L, "{\"presale_type\":\"" + presaleType + "\"}",
				"idem-1", Map.of(3001L, 2), null, true, List.of());
	}

	/** 回填订单数据键（AC-002）。 */
	@Test
	void enrichOrderDataSetsPresaleKeys() {
		Map<String, Object> orderData = new HashMap<>();

		service.enrichOrderData(orderData, ctx("deposit", 2000, 8000, 10000, 1_800_086_400));

		assertThat(orderData).containsEntry("is_presale", true)
				.containsEntry("tail_pay_deadline", 1_800_086_400);
		assertThat((String) orderData.get("presale_snapshot")).contains("deposit");
	}

	/** 定金预售落 deposit + tail 双待付节点。 */
	@Test
	void createNodeInsertsDepositNodeWhenAbsent() {
		when(nodeMapper.selectOne(any())).thenReturn(null);

		OrderPresalePaymentNode node = service.createNodeIfAbsent(COMPANY_ID, ORDER_ID, ctx("deposit", 2000, 8000, 10000, 1_800_086_400));

		ArgumentCaptor<OrderPresalePaymentNode> captor = ArgumentCaptor.forClass(OrderPresalePaymentNode.class);
		verify(nodeMapper, times(2)).insert(captor.capture());
		assertThat(node.getNodeType()).isEqualTo("deposit");
		assertThat(captor.getAllValues())
				.extracting(OrderPresalePaymentNode::getNodeType)
				.containsExactlyInAnyOrder("deposit", "tail");
		assertThat(captor.getAllValues()).allMatch(n -> "NOTPAY".equals(n.getPayStatus()));
	}

	/** 全款预售落 full 节点，金额=全额。 */
	@Test
	void createNodeInsertsFullNodeForFullPresale() {
		when(nodeMapper.selectOne(any())).thenReturn(null);

		OrderPresalePaymentNode node = service.createNodeIfAbsent(COMPANY_ID, ORDER_ID, ctx("full", 0, 0, 10000, null));

		assertThat(node.getNodeType()).isEqualTo("full");
		ArgumentCaptor<OrderPresalePaymentNode> captor = ArgumentCaptor.forClass(OrderPresalePaymentNode.class);
		verify(nodeMapper).insert(captor.capture());
		assertThat(captor.getValue().getAmount()).isZero();
	}

	/** AC-003：同订单同节点已存在时幂等返回原节点，不重复插入。 */
	@Test
	void createNodeIsIdempotent() {
		OrderPresalePaymentNode existing = new OrderPresalePaymentNode();
		existing.setOrderId(ORDER_ID);
		existing.setNodeType("deposit");
		when(nodeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

		OrderPresalePaymentNode node = service.createNodeIfAbsent(COMPANY_ID, ORDER_ID, ctx("deposit", 2000, 8000, 10000, 1_800_086_400));

		assertThat(node).isSameAs(existing);
		verify(nodeMapper, never()).insert(any(OrderPresalePaymentNode.class));
	}
}
