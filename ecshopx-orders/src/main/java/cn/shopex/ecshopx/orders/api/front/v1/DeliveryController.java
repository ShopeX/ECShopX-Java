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

package cn.shopex.ecshopx.orders.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryListsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryTrackerParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryTrackerSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeliveryInfoService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeliveryListsService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-发货单", description = "H5/小程序发货单（列表、物流轨迹）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("ordersFrontV1Delivery")
@RequestMapping("/api/v1/h5app/wxapp")
public class DeliveryController {

	private final WxappDeliveryListsService wxappDeliveryListsService;
	private final WxappDeliveryInfoService wxappDeliveryInfoService;

	public DeliveryController(
			WxappDeliveryListsService wxappDeliveryListsService,
			WxappDeliveryInfoService wxappDeliveryInfoService) {
		this.wxappDeliveryListsService = wxappDeliveryListsService;
		this.wxappDeliveryInfoService = wxappDeliveryInfoService;
	}

	@Operation(
			summary = "发货单列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案（「未登录」不透出）。company_id 取自 claims。**无 body**。"
							+ "query order_id 可选（非数字静默归 null → 查 order_id IS NULL 的发货单；**不校验订单归属**，仅 company 过滤）。"
							+ "已发货单升序 8 键行 + 未发货余量合成行（status_msg=未发货，delivery_id 等空串）追加末尾；"
							+ "delivery_info=物流首条 AcceptStation（**第三方调用** kuaidi100/快递鸟；异常 → 「暂无物流信息」）。"
							+ "只读（第三方物流查询），无写库；无业务失败分支。data 恒 {delivery_num,list}。",
			operationId = "h5app.wxapp.delivery.lists",
			parameters = {
				@Parameter(name = "order_id", in = ParameterIn.QUERY, required = false,
						description = "订单 ID（可选；非数字静默忽略 → 查 order_id IS NULL 的发货单）",
						example = "8001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data={delivery_num（已发货单数）,list（8 键行数组，末尾可能追加未发货合成行）}；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontDeliveryListsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已发货 + 未发货合成行",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"delivery_num\":1,\"list\":["
															+ "{\"delivery_id\":501,\"delivery_corp\":\"shunfeng\",\"delivery_corp_name\":\"顺丰速运\","
															+ "\"delivery_code\":\"SF1234567890\",\"items\":[{\"pic\":\"https://cdn.example.com/a.jpg\"}],"
															+ "\"items_num\":2,\"status_msg\":\"已发货\",\"delivery_info\":\"快件已揽收\"},"
															+ "{\"delivery_id\":\"\",\"delivery_corp\":\"\",\"delivery_corp_name\":\"\",\"delivery_code\":\"\","
															+ "\"items\":[{\"pic\":\"https://cdn.example.com/b.jpg\"}],"
															+ "\"items_num\":1,\"status_msg\":\"未发货\",\"delivery_info\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无发货单且无未发货余量",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"delivery_num\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；物流查询异常已内部捕获为「暂无物流信息」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/delivery/lists",
			name = "发货单列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderIdParam) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		Long orderId = null;
		if (StringUtils.hasText(orderIdParam)) {
			String trimmed = orderIdParam.trim();
			if (!trimmed.isEmpty()) {
				try {
					orderId = Long.parseLong(trimmed);
				} catch (NumberFormatException ignored) {
					orderId = null;
				}
			}
		}

		Map<String, Object> body = wxappDeliveryListsService.lists(companyId, orderId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "发货单物流",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。**无 body**。"
							+ "query delivery_id **必填**（缺失/空白 → 嵌入 400 缺少发货单id；非数字 → 占位轨迹不报错）。"
							+ "轨迹来源三分支：顺丰 BSP（corp=SF 且配置开启）→ kuaidi100（corp_source=kuaidi100）→ 快递鸟（**第三方调用**）；AcceptTime 降序。"
							+ "**归属校验**：claims.user_id 非空且与单据 user_id 不符 → 占位轨迹（不报错）。"
							+ "占位形态：id 非数字/单据不存在/归属不符/第三方异常 → 单行 {AcceptTime:当前时间,AcceptStation:暂无物流信息}。只读无写库。",
			operationId = "h5app.wxapp.delivery.trackerpull",
			parameters = {
				@Parameter(name = "delivery_id", in = ParameterIn.QUERY, required = true,
						description = "发货单 ID（**必填**；缺失/空白 → 嵌入 400；非数字 → 占位轨迹）",
						example = "501", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data=轨迹行数组（恒 2 键 AcceptTime/AcceptStation，降序；未命中/异常 → 单行占位）。参数缺失同 200：嵌入 400。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontDeliveryTrackerSuccessEnvelopeDoc.class,
									OrdersFrontDeliveryTrackerParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"AcceptTime\":\"2026-12-06 12:00:00\",\"AcceptStation\":\"快件已签收\"},"
															+ "{\"AcceptTime\":\"2026-12-06 10:00:00\",\"AcceptStation\":\"快件已揽收\"}]}"),
									@ExampleObject(
											name = "success-placeholder",
											summary = "未命中/异常占位",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"AcceptTime\":\"2026-12-07 02:30:00\",\"AcceptStation\":\"暂无物流信息\"}]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "delivery_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少发货单id\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；物流查询异常已内部捕获为占位轨迹。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/delivery/trackerpull",
			name = "发货单物流",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<LinkedHashMap<String, String>>>> deliveryInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "delivery_id", required = false) String deliveryIdParam) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		if (deliveryIdParam == null || !StringUtils.hasText(deliveryIdParam.trim())) {
			throw new BadRequestException("缺少发货单id");
		}
		String deliveryIdTrimmed = deliveryIdParam.trim();
		Object authUserIdRaw = auth.get("user_id");

		List<LinkedHashMap<String, String>> list =
				wxappDeliveryInfoService.deliveryInfo(companyId, deliveryIdTrimmed, authUserIdRaw);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	private static long longVal(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
