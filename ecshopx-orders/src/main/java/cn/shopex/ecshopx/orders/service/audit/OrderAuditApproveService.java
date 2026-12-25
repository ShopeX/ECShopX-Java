package cn.shopex.ecshopx.orders.service.audit;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderAuditApproveService {

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderProcessLogPublishPort orderProcessLogPublishPort;

	public void approve(
			long companyId, long orderId, String operatorType, long operatorId, String operatorName) {
		NormalOrders order = load(companyId, orderId);
		if (order == null) {
			throw new ResourceException("订单当前不可审核");
		}
		if ("approved".equalsIgnoreCase(trim(order.getAuditStatus()))) {
			return;
		}
		if (!"PAYED".equals(trim(order.getOrderStatus()))
				|| !"PENDING".equals(trim(order.getDeliveryStatus()))
				|| !"processing".equalsIgnoreCase(trim(order.getAuditStatus()))
				|| isRefunding(order.getCancelStatus())) {
			throw new ResourceException("订单当前不可审核");
		}
		int updated =
				normalOrdersMapper.update(
						null,
						new LambdaUpdateWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.eq(NormalOrders::getAuditStatus, "processing")
								.set(NormalOrders::getAuditStatus, "approved"));
		if (updated <= 0) {
			NormalOrders again = load(companyId, orderId);
			if (again != null && "approved".equalsIgnoreCase(trim(again.getAuditStatus()))) {
				return;
			}
			throw new ResourceException("订单当前不可审核");
		}
		boolean system = "system".equals(operatorType);
		Map<String, Object> log = new LinkedHashMap<>();
		log.put("order_id", orderId);
		log.put("company_id", companyId);
		log.put("operator_type", system ? "system" : "admin");
		log.put("operator_id", operatorId);
		log.put("is_show", true);
		log.put("remarks", "订单审核");
		log.put("detail", system ? "系统自动审单通过" : "人工审核通过");
		log.put("params", Map.of("operator_name", operatorName == null ? "" : operatorName));
		orderProcessLogPublishPort.publish(log);
	}

	private NormalOrders load(long companyId, long orderId) {
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private static boolean isRefunding(String cancelStatus) {
		String cs = trim(cancelStatus);
		return "WAIT_PROCESS".equals(cs) || "REFUND_PROCESS".equals(cs);
	}

	private static String trim(String v) {
		return v == null ? "" : v.trim();
	}
}