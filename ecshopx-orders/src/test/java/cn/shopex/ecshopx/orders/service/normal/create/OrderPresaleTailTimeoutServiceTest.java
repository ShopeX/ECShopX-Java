package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.presale.OrdersPresaleRefundExecutor;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy.Decision;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10807 / F-107 尾款超时处理。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderPresaleTailTimeoutServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;
	private static final String SNAPSHOT_REFUNDABLE =
			"{\"presale_type\":\"deposit\",\"deposit_refundable\":true,\"tail_start\":1790000000,\"tail_end\":1790008640}";
	private static final String SNAPSHOT_NON_REFUNDABLE =
			"{\"presale_type\":\"deposit\",\"deposit_refundable\":false,\"tail_start\":1790000000,\"tail_end\":1790008640}";

	@Mock OrderPresalePaymentNodeMapper nodeMapper;

	@Mock NormalOrdersMapper orderMapper;

	@Mock OrdersPresaleRefundExecutor refundExecutor;

	@Mock OrderAssociationsMapper orderAssociationsMapper;

	@Mock OrderPresaleStockReleasePort presaleStockReleasePort;

	@Mock cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper cancelOrdersMapper;

	@Mock cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort orderProcessLogPublishPort;

	@Mock cn.shopex.ecshopx.orders.service.NormalOrderCronService normalOrderCronService;

	@Mock org.springframework.beans.factory.ObjectProvider<cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort>
			presaleLimitReservationPort;

	OrderPresaleTailTimeoutService service;

	@BeforeEach
	void setUp() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		service = new OrderPresaleTailTimeoutService(
				nodeMapper, orderMapper, new ObjectMapper(), refundExecutor,
				orderAssociationsMapper, presaleStockReleasePort, cancelOrdersMapper, orderProcessLogPublishPort,
				normalOrderCronService, presaleLimitReservationPort);
		when(refundExecutor.execute(anyLong(), anyLong(), any(), any())).thenReturn(777777L);
		when(nodeMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
		when(orderMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
	}

	private OrderPresalePaymentNode node(String type, String payStatus, int amount, int pointFee) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setId(1L);
		n.setCompanyId(COMPANY_ID);
		n.setOrderId(ORDER_ID);
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setAmount(amount);
		n.setPointFee(pointFee);
		n.setDepositFee(0);
		return n;
	}

	private NormalOrders order(String snapshot) {
		NormalOrders o = new NormalOrders();
		o.setOrderId(ORDER_ID);
		o.setCompanyId(COMPANY_ID);
		o.setIsPresale(true);
		o.setOrderClass("normal");
		o.setPayStatus("ADVANCE_PAY");
		o.setTailPayDeadline(1790000000);
		o.setPresaleSnapshot(snapshot);
		return o;
	}

	/** AC-001：尾款超时 + 可退 → 尾款节点关闭 + 裁决退定金 + 关单。 */
	@Test
	void timeoutRefundableClosesTailAndRefundsDeposit() {
		when(nodeMapper.selectOne(any())).thenReturn(
				node("deposit", "PAYED", 6000, 300), node("tail", "NOTPAY", 14000, 700));

		Decision d = service.handleTimeout(order(SNAPSHOT_REFUNDABLE), 1790000001);

		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.closeOrder()).isTrue();
		verify(nodeMapper, times(1)).update(any(), any(LambdaUpdateWrapper.class));
		verify(orderMapper, times(1)).update(any(), any(LambdaUpdateWrapper.class));
	}

	/** AC-002：尾款超时 + 不可退 → 关单不退定金。 */
	@Test
	void timeoutNonRefundableClosesWithoutDepositRefund() {
		when(nodeMapper.selectOne(any())).thenReturn(
				node("deposit", "PAYED", 6000, 300), node("tail", "NOTPAY", 14000, 700));

		Decision d = service.handleTimeout(order(SNAPSHOT_NON_REFUNDABLE), 1790000001);

		assertThat(d.refundDeposit()).isFalse();
		assertThat(d.closeOrder()).isTrue();
	}

	/** F-107 边界：尾款已付的订单不做超时关闭。 */
	@Test
	void timeoutSkipsWhenTailAlreadyPayed() {
		when(nodeMapper.selectOne(any())).thenReturn(
				node("deposit", "PAYED", 6000, 300), node("tail", "PAYED", 14000, 700));

		assertThatThrownBy(() -> service.handleTimeout(order(SNAPSHOT_REFUNDABLE), 1790000001))
				.isInstanceOf(ResourceException.class);
	}

	/** 关单走取消释放：预售冻结与限购由 releaseStock / releaseQuota 处理。 */
	@Test
	void timeoutReleasesPresaleStockFromSnapshotItems() {
		when(nodeMapper.selectOne(any())).thenReturn(
				node("deposit", "PAYED", 6000, 300), node("tail", "NOTPAY", 14000, 700));
		String snapshotWithItems =
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":true,"
						+ "\"tail_start\":1790000000,\"tail_end\":1790008640,"
						+ "\"items\":[{\"item_id\":8240,\"qty\":2},{\"item_id\":8241,\"qty\":1}]}";

		service.handleTimeout(order(snapshotWithItems), 1790000001);

		verify(normalOrderCronService).applyPresaleTimeoutCancelSideEffects(org.mockito.ArgumentMatchers.any());
		verify(presaleStockReleasePort, org.mockito.Mockito.never()).release(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyInt());
	}

	@Test
	void timeoutCancelReleasesPresaleLimitThroughCancelSideEffects() {
		when(nodeMapper.selectOne(any())).thenReturn(
				node("deposit", "PAYED", 6000, 300), node("tail", "NOTPAY", 14000, 700));

		service.handleTimeout(order(SNAPSHOT_REFUNDABLE), 1790000001);

		verify(normalOrderCronService).applyPresaleTimeoutCancelSideEffects(org.mockito.ArgumentMatchers.any());
	}

	/** 周期判断（可复用）：窗口内 true；快照缺失 false。 */
	@Test
	void inTailWindowBoundaryCheck() {
		assertThat(service.inTailWindow(SNAPSHOT_REFUNDABLE, 1790000100)).isTrue();
		assertThat(service.inTailWindow(SNAPSHOT_REFUNDABLE, 1799999999)).isFalse();
		assertThat(service.inTailWindow(null, 1790000100)).isFalse();
	}
}
