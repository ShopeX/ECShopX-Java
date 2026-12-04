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

package cn.shopex.ecshopx.community.api.front.v1.chief;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.api.admin.v1.CommunityAdminRequestMerge;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.service.chief.CommunityBuyerWriteoffService;
import cn.shopex.ecshopx.community.service.chief.CommunityChiefBatchWriteoffService;
import cn.shopex.ecshopx.community.service.chief.CommunityChiefQrWriteoffService;
import cn.shopex.ecshopx.community.service.front.CommunityFrontOrderListService;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWriteoffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购订单", description = "团长订单与核销（community chief front）")
@RestController("communityFrontChiefV1Order")
@RequestMapping("/api/v1/h5app")
public class CommunityOrderController {

	private final CommunityChiefService communityChiefService;
	private final CommunityChiefBatchWriteoffService communityChiefBatchWriteoffService;
	private final CommunityChiefQrWriteoffService communityChiefQrWriteoffService;
	private final CommunityBuyerWriteoffService communityBuyerWriteoffService;
	private final CommunityFrontOrderListService communityFrontOrderListService;

	public CommunityOrderController(
			CommunityChiefService communityChiefService,
			CommunityChiefBatchWriteoffService communityChiefBatchWriteoffService,
			CommunityChiefQrWriteoffService communityChiefQrWriteoffService,
			CommunityBuyerWriteoffService communityBuyerWriteoffService,
			CommunityFrontOrderListService communityFrontOrderListService) {
		this.communityChiefService = communityChiefService;
		this.communityChiefBatchWriteoffService = communityChiefBatchWriteoffService;
		this.communityChiefQrWriteoffService = communityChiefQrWriteoffService;
		this.communityBuyerWriteoffService = communityBuyerWriteoffService;
		this.communityFrontOrderListService = communityFrontOrderListService;
	}

	@GetMapping(value = "/wxapp/community/orders", name = "团长订单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderList(HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId == 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId == 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long chiefIdFromJwt = CommunityChiefService.parseUserIdLoose(claims.get("chief_id"));
		Map<String, Object> data =
				communityFrontOrderListService.loadOrderList(companyId, userId, chiefIdFromJwt, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@GetMapping(value = "/wxapp/community/orders/export", name = "导出团购订单")
	public ResponseEntity<Void> exportActivityOrderData() {
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/wxapp/community/orders/batch_writeoff", name = "一键核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchWriteoff(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId;
		try {
			chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		} catch (ForbiddenException ex) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long activityId = parseLongLoose(merged.get("activity_id"));
		if (chiefId <= 0L) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		communityChiefBatchWriteoffService.executeBatchWriteoff(companyId, chiefId, activityId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@PostMapping(value = "/wxapp/community/orders/qr_writeoff", name = "扫码核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> writeoffQR(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId;
		try {
			chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		} catch (ForbiddenException ex) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object codeRaw = merged.get("code");
		String codeString = codeRaw == null ? "" : codeRaw.toString().trim();
		if (!StringUtils.hasText(codeString)) {
			throw new ResourceException("code参数必填");
		}
		Map<String, Object> data =
				communityChiefQrWriteoffService.executeQrWriteoff(companyId, chiefId, codeString);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自助核销",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 H5"
					+ "_COMPANY_ID 缺失/非数字/≤0、claims 非 Map、user_id 与 sub 均解析 0 → 真实 401 Dingo 401001（unauthorize"
					+ "d=true 原文不透传）。path order_id：**前导数字解析**（^[+-]?\\\\d+；无前导数字 → 0；超 long → ±MAX）≤0 → 嵌入 422「"
					+ "订单不存在」。无 body。守卫（422）：本租户无行 → 订单不存在；order.user_id ≠ JWT 会员 → 只能核销自己跟团的订单；ziti+order 均 DO"
					+ "NE → 该订单已完成自提，请重新确认；cancel_status=WAIT_PROCESS → 订单有未处理的取消申请，不能核销；核销服务重查无行 → 此订单不存在！；CAS"
					+ " ziti_status=PENDING 更新 0 行 → 订单状态已变更，无法核销。副作用（事务）：订单 ziti/order/delivery_status=DONE + "
					+ "delivery_time/end_time/update_time=now + left_aftersales_num=行数量和 + 售后关闭时间=now+latest_af"
					+ "tersale_time 天 + 订单行 DONE + 过程日志「会员自提核销成功」；提交后 ERP/trade 同步 dispatch。成功 data=核销后重查订单行 **"
					+ "125 键原样（toServiceOrderData，无 PHP parity）**。",
			operationId = "h5app.writeoff.buyer",
			parameters = {
				@Parameter(name = "order_id", in = ParameterIn.PATH, required = true,
						description = "订单号（前导数字解析；≤0 → 422 订单不存在）", example = "202601010001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=核销后订单行 125 键（ziti/order/delivery_status=DONE；完整键集见 CommunityWriteoffOrderData）。业务失败：data.status_code=422（六种文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWriteoffSuccessEnvelopeDoc.class,
													CommunityWriteoffBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（125 键订单行；本例关键字段截选示意，完整键集见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202601010001,\"order_status\":\"DONE\",\"ziti_status\":\"DONE\",\"delivery_status\":\"DONE\"}}"),
									@ExampleObject(
											name = "fail-not-owner",
											summary = "非本人订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能核销自己跟团的订单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-done",
											summary = "已完成自提（嵌入 422）",
											value = "{\"data\":{\"message\":\"该订单已完成自提，请重新确认\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cancel",
											summary = "有未处理取消申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单有未处理的取消申请，不能核销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cas",
											summary = "并发状态变更（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单状态已变更，无法核销\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id/claims/user_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/writeoff/{order_id}", name = "自助核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> writeoff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long memberUserId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (memberUserId == 0L) {
			memberUserId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (memberUserId == 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long orderId = LeadingNumberParser.parseAsLong(orderIdRaw);
		if (orderId <= 0L) {
			throw new ResourceException("订单不存在");
		}
		Map<String, Object> data =
				communityBuyerWriteoffService.executeBuyerWriteoff(companyId, memberUserId, orderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long cid;
		if (companyAttr instanceof Number n) {
			cid = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				cid = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (cid <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return cid;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> requireClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return (Map<String, Object>) m;
	}

	private static long parseLongLoose(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
