package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlatformSelfSubCancelSupportPresaleMatrixCancelTest {

	private static final long COMPANY_ID = 38L;
	private static final long ORDER_ID = 5464817000133890L;

	@Mock private SupplierOrderMapper supplierOrderMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private CancelOrdersMapper cancelOrdersMapper;
	@Mock private AftersalesRefundService aftersalesRefundService;

	private PlatformSelfSubCancelSupport support;

	@BeforeEach
	void setUp() {
		support =
				new PlatformSelfSubCancelSupport(
						supplierOrderMapper,
						normalOrdersItemsMapper,
						normalOrdersMapper,
						cancelOrdersMapper,
						aftersalesRefundService);
	}

	@Test
	@DisplayName("预售定金关单：取消单矩阵金额小于主单时仍判整单取消")
	void isFullOrderCancelRefund_presaleDepositSlice_matchesCancelRow() {
		NormalOrders main = presaleMain(300);
		CancelOrders cancel = cancelRow(75L, 1, 2);
		AftersalesRefund refund = cancelRefund(75, 1);

		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(main);
		when(cancelOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(cancel);
		when(aftersalesRefundService.listApprovedCancelRefundsForSupplier(COMPANY_ID, ORDER_ID, 0L))
				.thenReturn(List.of(refund));

		assertThat(support.isFullOrderCancelRefund(COMPANY_ID, ORDER_ID, refund)).isTrue();
		assertThat(support.hasApprovedFullOrderCancelRefund(COMPANY_ID, ORDER_ID)).isTrue();
	}

	@Test
	@DisplayName("预售：已审取消单但退款未覆盖矩阵金额时不算整单取消")
	void isFullOrderCancelRefund_presaleUnderRefunded_false() {
		NormalOrders main = presaleMain(300);
		CancelOrders cancel = cancelRow(75L, 1, 2);
		AftersalesRefund refund = cancelRefund(50, 1);

		when(normalOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(main);
		when(cancelOrdersMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(cancel);
		when(aftersalesRefundService.listApprovedCancelRefundsForSupplier(COMPANY_ID, ORDER_ID, 0L))
				.thenReturn(List.of(refund));

		assertThat(support.isFullOrderCancelRefund(COMPANY_ID, ORDER_ID, refund)).isFalse();
	}

	private static NormalOrders presaleMain(int totalFee) {
		NormalOrders o = new NormalOrders();
		o.setCompanyId(COMPANY_ID);
		o.setOrderId(ORDER_ID);
		o.setIsPresale(true);
		o.setTotalFee(String.valueOf(totalFee));
		return o;
	}

	private static CancelOrders cancelRow(long totalFee, int point, int progress) {
		CancelOrders c = new CancelOrders();
		c.setCompanyId(COMPANY_ID);
		c.setOrderId(ORDER_ID);
		c.setSupplierId(0L);
		c.setTotalFee(totalFee);
		c.setPoint(point);
		c.setProgress(progress);
		return c;
	}

	private static AftersalesRefund cancelRefund(int refundFee, int refundPoint) {
		AftersalesRefund r = new AftersalesRefund();
		r.setCompanyId(COMPANY_ID);
		r.setOrderId(ORDER_ID);
		r.setSupplierId(0L);
		r.setRefundFee(refundFee);
		r.setRefundPoint(refundPoint);
		r.setRefundStatus("SUCCESS");
		return r;
	}
}