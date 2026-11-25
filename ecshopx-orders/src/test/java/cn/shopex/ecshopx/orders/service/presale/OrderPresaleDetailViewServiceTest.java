package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10805 / F-106 + ECX-10811 / F-109 详情数据与开票资格。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderPresaleDetailViewServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock NormalOrdersMapper orderMapper;

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	OrderPresaleDetailViewService service;

	@BeforeEach
	void setUp() {
		service =
				new OrderPresaleDetailViewService(
						orderMapper,
						nodeMapper,
						new OrderPresaleInvoiceEligibilityService(),
						new OrderPresaleEstimatedShipService());
	}

	private NormalOrders order(String payStatus, String orderStatus, String cancelStatus) {
		NormalOrders o = new NormalOrders();
		o.setOrderId(ORDER_ID);
		o.setCompanyId(COMPANY_ID);
		o.setIsPresale(true);
		o.setPayStatus(payStatus);
		o.setOrderStatus(orderStatus);
		o.setCancelStatus(cancelStatus);
		return o;
	}

	private OrderPresalePaymentNode node(String type, String payStatus) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setAmount(6000);
		n.setPointFee(0);
		n.setDepositFee(0);
		return n;
	}

	/** 非预售订单拒绝。 */
	@Test
	void detailRejectsNonPresaleOrder() {
		NormalOrders o = order("PAYED", "PAYED", "NO_APPLY_CANCEL");
		o.setIsPresale(false);
		when(orderMapper.selectOne(any())).thenReturn(o);

		assertThatThrownBy(() -> service.detail(COMPANY_ID, ORDER_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售订单不存在");
	}

	/** F-106 AC-001：定金已付尾款未付 → 高亮 tail；F-109 AC-001：开票 disabled。 */
	@Test
	void detailIncludesTailWindowFromSnapshot() {
		NormalOrders o = order("ADVANCE_PAY", "NOTPAY", "NO_APPLY_CANCEL");
		o.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":true,\"tail_start\":1790000000,\"tail_end\":1790008640}");
		when(orderMapper.selectOne(any())).thenReturn(o);
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("deposit", "PAYED"), node("tail", "NOTPAY")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat(view.get("deposit_refundable")).isEqualTo(true);
		assertThat((Map<String, Object>) view.get("tail_window"))
				.containsEntry("tail_start", 1790000000)
				.containsEntry("tail_end", 1790008640);
	}

	@Test
	void depositPaidTailUnpaidHighlightsTailAndDisablesInvoice() {
		when(orderMapper.selectOne(any())).thenReturn(order("ADVANCE_PAY", "NOTPAY", "NO_APPLY_CANCEL"));
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("deposit", "PAYED"), node("tail", "NOTPAY")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat(view.get("presale_type")).isEqualTo("deposit");
		assertThat(view.get("progress")).isEqualTo(Map.of("stages", List.of("deposit", "tail"), "current", "tail"));
		assertThat((Map<String, Object>) view.get("invoice")).containsEntry("invoice_request_status", "DISABLED_TAIL_UNPAID");
	}

	/** F-109 AC-002：尾款付清 → 开票 enabled。 */
	@Test
	void allNodesPayedEnablesInvoice() {
		when(orderMapper.selectOne(any())).thenReturn(order("PAYED", "PAYED", "NO_APPLY_CANCEL"));
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("deposit", "PAYED"), node("tail", "PAYED")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat((Map<String, Object>) view.get("invoice")).containsEntry("invoice_request_status", "ENABLED");
		assertThat(view.get("progress")).isEqualTo(Map.of("stages", List.of("deposit", "tail"), "current", "delivery_or_ziti"));
	}

	/** F-109 边界：退款处理中 → blocked。 */
	@Test
	void refundProcessingBlocksInvoice() {
		when(orderMapper.selectOne(any())).thenReturn(order("PAYED", "PAYED", "REFUND_PROCESS"));
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("full", "PAYED")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat((Map<String, Object>) view.get("invoice")).containsEntry("invoice_request_status", "BLOCKED_REFUND_PROCESSING");
	}

	/** F-106 边界：节点关闭 → 进度高亮 closed。 */
	@Test
	void closedNodeHighlightsClosed() {
		when(orderMapper.selectOne(any())).thenReturn(order("ADVANCE_PAY", "NOTPAY", "NO_APPLY_CANCEL"));
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("deposit", "PAYED"), node("tail", "CLOSED")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat((Map<String, Object>) view.get("progress")).containsEntry("current", "closed");
	}

	/** 全款预售付清 → enabled。 */
	@Test
	void fullPresalePayedEnablesInvoice() {
		when(orderMapper.selectOne(any())).thenReturn(order("PAYED", "PAYED", "NO_APPLY_CANCEL"));
		when(nodeMapper.selectList(any())).thenReturn(List.of(node("full", "PAYED")));

		Map<String, Object> view = service.detail(COMPANY_ID, ORDER_ID);

		assertThat(view.get("presale_type")).isEqualTo("full");
		assertThat((Map<String, Object>) view.get("invoice")).containsEntry("invoice_request_status", "ENABLED");
	}

	@Test
	void adminListPresaleDetailUsesRowFieldsWithoutInvoice() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", "deposit");
		row.put("pay_status", "ADVANCE_PAY");
		row.put("order_status", "NOTPAY");
		row.put("presale_tail_start", 1790000000);
		row.put("presale_tail_end", 1790008640);

		Map<String, Object> block = service.adminListPresaleDetail(
				row, List.of(node("deposit", "PAYED"), node("tail", "NOTPAY")));

		assertThat(block).isNotNull();
		assertThat(block).doesNotContainKey("invoice");
		assertThat(block.get("nodes")).asList().hasSize(2);
		assertThat(block.get("deposit_refundable")).isEqualTo(false);
		assertThat((Map<String, Object>) block.get("tail_window"))
				.containsEntry("tail_start", 1790000000);
	}
}
