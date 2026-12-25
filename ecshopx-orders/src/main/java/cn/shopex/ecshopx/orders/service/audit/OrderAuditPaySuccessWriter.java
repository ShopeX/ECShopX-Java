package cn.shopex.ecshopx.orders.service.audit;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderAuditPaySuccessWriter {

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderValiditySettingRedisReadService settingReadService;

	public String applyWhenFulfillable(long companyId, long orderId) {
		NormalOrders order =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return "";
		}
		String current = trim(order.getAuditStatus());
		if ("offline_pay".equals(trim(order.getPayType()))) {
			return current;
		}
		String orderStatus = trim(order.getOrderStatus());
		String payStatus = trim(order.getPayStatus());
		String target = null;
		if ("DONE".equals(orderStatus) && "PAYED".equals(payStatus)) {
			target = "approved";
		} else if ("PAYED".equals(orderStatus) && "PAYED".equals(payStatus)) {
			if (order.getType() != null && order.getType() == 1) {
				target = "processing";
			} else if (OrderAuditSettingSupport.isAuditEnabled(settingReadService.getOrderSetting(companyId))) {
				target = "processing";
			} else {
				target = "approved";
			}
		}
		if (target == null || target.equalsIgnoreCase(current)) {
			return current;
		}
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.set(NormalOrders::getAuditStatus, target));
		return target;
	}

	private static String trim(String v) {
		return v == null ? "" : v.trim();
	}
}