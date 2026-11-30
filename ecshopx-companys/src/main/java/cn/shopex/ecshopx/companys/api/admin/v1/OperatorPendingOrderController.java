/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.service.operatorpending.OperatorPendingOrderService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartPendingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-操作员挂单", description = "管理员购物车/订单挂单、取单与挂单管理")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@RestController("companysAdminV1OperatorPendingOrder")
@RequestMapping("/api/v1/operator")
public class OperatorPendingOrderController {

	/**
	 * Used when {@code pending_id} is present but not parseable as a positive long: delete conditions must match no
	 * row while still returning success {@code status: true}.
	 */
	private static final long PENDING_ID_NO_MATCH_PLACEHOLDER = -1L;

	private final OperatorPendingOrderService operatorPendingOrderService;

	public OperatorPendingOrderController(OperatorPendingOrderService operatorPendingOrderService) {
		this.operatorPendingOrderService = operatorPendingOrderService;
	}

	@Activated(routeAlias = "companys.operator.pending.list")
	@GetMapping(value = "/pending/list", name = "管理员挂单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listPendingData(
			HttpServletRequest request,
			@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@RequestParam(name = "pageSize", required = false, defaultValue = "20") int pageSize) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		int normalizedPage = Math.max(1, page);
		int normalizedPageSize = pageSize < 1 ? 20 : pageSize;
		Map<String, Object> body = operatorPendingOrderService.listPendingData(
				companyId, operatorId, distributorId, normalizedPage, normalizedPageSize);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "管理员购物车挂单",
			description =
					"按 JWT 租户 company_id + 当前 acting operator_id 将操作员购物车快照为挂单（事务内）："
							+ " 按 operator_id+company_id+distributor_id 查 operator_cart，空车报「购物车为空」；"
							+ " 同维度挂单数 ≥10 报「挂单已达到上限，请清理挂单」；"
							+ " 通过后 INSERT operator_pending_order（pending_type=cart、pending_data=购物车行 JSON 数组字符串、"
							+ "created/updated=当前 Unix 秒）并 DELETE 同维度全部购物车行。"
							+ " 快照每行 10 键：cart_id/company_id/distributor_id/operator_id/item_id/num/"
							+ "is_checked（0/1）/special_type/shop_id（=distributor_id）/shop_type（恒 shop_offline）。"
							+ " 成功 data 恒 9 键，pending_data 为 JSON 数组字符串（未解析）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth + DualJwtSupport）；"
							+ " JWT 缺 company_id/operator_id 报 401。"
							+ " 失败信封：ResourceException 均 HTTP 200 + data.message/data.status_code=422"
							+ "（DINGO/DINGO_422 风格：购物车为空 / 挂单已达到上限，请清理挂单 / 挂单数据序列化失败）。"
							+ " 副作用：事务内 INSERT 挂单行 + DELETE 购物车行；无异步/第三方调用。",
			operationId = "companys.operator.cartdata.pending")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 见 CompanysOperatorCartPendingData；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（购物车为空 / 挂单已达到上限，请清理挂单 / 挂单数据序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartPendingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "挂单成功（字段值为演示形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pending_id\":1,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"user_id\":5,\"pending_type\":\"cart\","
															+ "\"pending_data\":\"[{\\\"cart_id\\\":10,\\\"company_id\\\":100,"
															+ "\\\"distributor_id\\\":0,\\\"operator_id\\\":1,\\\"item_id\\\":1001,"
															+ "\\\"num\\\":2,\\\"is_checked\\\":1,\\\"special_type\\\":\\\"normal\\\","
															+ "\\\"shop_id\\\":0,\\\"shop_type\\\":\\\"shop_offline\\\"}]\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "购物车为空（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pending-limit",
											summary = "挂单达上限（同维度 ≥10 条）",
											value =
													"{\"data\":{\"message\":\"挂单已达到上限，请清理挂单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "快照序列化失败",
											value =
													"{\"data\":{\"message\":\"挂单数据序列化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id/operator_id 时经 unauthorized=true 包装为固定英文句 + code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "激活/权限校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"您没有操作权限\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "companys.operator.cartdata.pending")
	@PostMapping(value = "/cartdata/pending", name = "管理员购物车挂单")
	public ResponseEntity<ApiResult<Map<String, Object>>> pendingCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "店铺 ID（购物车定位维度之一）；缺省 0=总部；非数值 Spring 绑定失败走 DINGO_422",
					example = "0")
			@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(
					description = "会员 ID（仅写入挂单行归属，不参与购物车定位）；缺省 0",
					example = "5")
			@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> result =
				operatorPendingOrderService.pendingCartData(companyId, operatorId, distributorId, userId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Activated(routeAlias = "companys.operator.order.pending")
	@PostMapping(value = "/order/pending", name = "管理员待支付订单挂单")
	public ResponseEntity<ApiResult<Map<String, Object>>> pendingOrderData(
			HttpServletRequest request,
			@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId,
			@RequestParam(name = "order_id", required = false) String orderId) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		if (orderId == null) {
			throw new BadRequestException("缺少订单号");
		}
		String trimmedOrderId = orderId.trim();
		if (trimmedOrderId.isEmpty() || trimmedOrderId.equals("0")) {
			throw new BadRequestException("缺少订单号");
		}
		Map<String, Object> result = operatorPendingOrderService.pendingOrderData(
				companyId, operatorId, distributorId, userId, trimmedOrderId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Activated(routeAlias = "companys.operator.pending.fetch")
	@PostMapping(value = "/pending/fetch", name = "管理员取单")
	public ResponseEntity<ApiResult<Map<String, Object>>> fetchPendingData(
			HttpServletRequest request,
			@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId,
			@RequestParam(name = "pending_id", required = false) String pendingIdRaw) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		if (pendingIdRaw == null) {
			throw new BadRequestException("缺少挂单ID");
		}
		String trimmed = pendingIdRaw.trim();
		if (trimmed.isEmpty() || trimmed.equals("0")) {
			throw new BadRequestException("缺少挂单ID");
		}
		long pendingId;
		try {
			pendingId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("挂单数据为空");
		}
		Map<String, Object> result = operatorPendingOrderService.fetchPendingData(
				companyId, operatorId, distributorId, userId, pendingId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Activated(routeAlias = "companys.operator.pending.delete")
	@DeleteMapping(value = "/pending/delete", name = "管理员挂单数据删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> delPendingData(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		Object pendingRaw = input.get("pending_id");
		if (pendingRaw == null) {
			throw new BadRequestException("缺少挂单ID");
		}
		if (pendingRaw instanceof Boolean b && !b) {
			throw new BadRequestException("缺少挂单ID");
		}
		if (pendingRaw instanceof Collection<?> c && c.isEmpty()) {
			throw new BadRequestException("缺少挂单ID");
		}
		long pendingId;
		if (pendingRaw instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("缺少挂单ID");
			}
			pendingId = v;
		} else {
			String trimmed = pendingRaw.toString().trim();
			if (trimmed.isEmpty() || trimmed.equals("0")) {
				throw new BadRequestException("缺少挂单ID");
			}
			try {
				pendingId = Long.parseLong(trimmed);
			} catch (NumberFormatException e) {
				pendingId = PENDING_ID_NO_MATCH_PLACEHOLDER;
			}
		}
		Map<String, Object> result =
				operatorPendingOrderService.deletePendingByFilter(companyId, operatorId, pendingId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}
}
