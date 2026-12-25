package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.orders.service.audit.OrderAuditApproveService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@RestController
@RequestMapping("/api/v1")
public class AdminOrderAuditController {

	private final OrderAuditApproveService orderAuditApproveService;

	public AdminOrderAuditController(OrderAuditApproveService orderAuditApproveService) {
		this.orderAuditApproveService = orderAuditApproveService;
	}

	@Activated(routeAlias = "order.list.get")
	@PostMapping(
			value = "/order/{order_id}/audit",
			name = "订单审核通过",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> audit(
			@PathVariable("order_id") String orderId, HttpServletRequest request) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		Object mobile = jwt == null ? null : jwt.get("mobile");
		String operator = mobile == null ? "" : String.valueOf(mobile);
		orderAuditApproveService.approve(
				companyId, Long.parseLong(orderId), "admin", operatorId, operator);
		return ApiResult.ok(Map.of("status", true));
	}
}