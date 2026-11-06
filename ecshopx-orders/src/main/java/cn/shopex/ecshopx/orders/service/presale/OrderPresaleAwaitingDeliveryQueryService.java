package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import org.springframework.stereotype.Service;

/**
 * 预售订单「待发货」聚合查询（ECX-10969 / F-108，Q9 已拍板映射）。
 *
 * <p>聚合=待发货 ⇔ is_presale 且 pay_status=PAYED 且 order_status=PAYED
 * 且 delivery_status∈{PENDING,PARTAIL} 且 cancel_status=NO_APPLY_CANCEL
 * 且自提单 ziti_status=NOTZITI（未核销）；排除已取消/退款处理中/交易关闭/已发货/已自提。
 * 排序沿用现有订单列表排序（默认 create_time 倒序）；实现仅新增聚合筛选与 is_presale 标识，
 * 不改既有状态机；订单详情仍返回原始履约状态。
 */
@Service
public class OrderPresaleAwaitingDeliveryQueryService {

	private final NormalOrdersMapper orderMapper;

	public OrderPresaleAwaitingDeliveryQueryService(NormalOrdersMapper orderMapper) {
		this.orderMapper = orderMapper;
	}

	/** 分页查询「待发货」聚合 Tab 订单（含部分发货）。 */
	public Page<NormalOrders> queryAwaitingDelivery(long companyId, long userId, int page, int pageSize) {
		return orderMapper.selectPage(new Page<>(page, pageSize), wrapper(companyId, userId));
	}

	/** 计数（Tab 角标）。 */
	public long countAwaitingDelivery(long companyId, long userId) {
		return orderMapper.selectCount(wrapper(companyId, userId));
	}

	/**
	 * 纯判定（供列表装配复用）：订单是否归属「待发货」聚合。
	 *
	 * <p>取消/交易关闭/退款处理中/已发货/已自提均不归入。
	 */
	public static boolean isAwaitingDelivery(NormalOrders order) {
		return order != null
				&& Boolean.TRUE.equals(order.getIsPresale())
				&& "PAYED".equals(order.getPayStatus())
				&& "PAYED".equals(order.getOrderStatus())
				&& ("PENDING".equals(order.getDeliveryStatus()) || "PARTAIL".equals(order.getDeliveryStatus()))
				&& "NO_APPLY_CANCEL".equals(order.getCancelStatus())
				&& "NOTZITI".equals(order.getZitiStatus());
	}

	private LambdaQueryWrapper<NormalOrders> wrapper(long companyId, long userId) {
		LambdaQueryWrapper<NormalOrders> w = new LambdaQueryWrapper<>();
		w.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getIsPresale, true)
				.eq(NormalOrders::getPayStatus, "PAYED")
				.eq(NormalOrders::getOrderStatus, "PAYED")
				.in(NormalOrders::getDeliveryStatus, "PENDING", "PARTAIL")
				.eq(NormalOrders::getCancelStatus, "NO_APPLY_CANCEL")
				.eq(NormalOrders::getZitiStatus, "NOTZITI");
		if (userId > 0) {
			w.eq(NormalOrders::getUserId, userId);
		}
		w.orderByDesc(NormalOrders::getCreateTime);
		return w;
	}
}
