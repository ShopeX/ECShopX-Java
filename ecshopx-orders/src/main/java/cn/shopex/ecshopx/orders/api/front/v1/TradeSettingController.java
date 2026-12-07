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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTradeSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeSettingGetSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-交易配置", description = "H5/wxapp 交易与充值开关配置")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@RestController("ordersFrontV1TradeSetting")
@RequestMapping("/api/v1/h5app/wxapp/trade")
public class TradeSettingController {

	private final WxappTradeSettingGetSettingService wxappTradeSettingGetSettingService;

	public TradeSettingController(WxappTradeSettingGetSettingService wxappTradeSettingGetSettingService) {
		this.wxappTradeSettingGetSettingService = wxappTradeSettingGetSettingService;
	}

	@Operation(
			summary = "交易配置",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "无 query/body 业务入参。"
							+ "**data 双形态**：tradeBasicSetting Redis 对象 → 存储键透传 + is_open 布尔归一化 + is_recharge_status 恒追加；"
							+ "Redis 缺失/空白 → **仅 {is_recharge_status}**（is_open 省略）；解析失败 → {is_open:false,is_recharge_status}；"
							+ "非法根（非空数组/标量）→ 真实 500。副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.trade.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data：配置对象（is_open/is_recharge_status + 透传键）或仅 {is_recharge_status}（Redis 缺失）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontTradeSettingSuccessEnvelopeDoc.class,
									OrdersFrontTradeSettingSuccessEnvelopeDoc.OrdersFrontTradeSettingRechargeOnlyEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置对象",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true,\"is_recharge_status\":false}}"),
									@ExampleObject(
											name = "success-recharge-only",
											summary = "Redis 缺失（仅充值开关）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_recharge_status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；tradeBasicSetting 非法根（非空数组/标量）亦落此。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/setting", name = "交易配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		Map<String, Object> payload = wxappTradeSettingGetSettingService.getSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private Map<String, Object> resolveFrontNoAuthClaims(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth instanceof Map<?, ?> authRaw) {
			return toStringKeyMap(authRaw);
		}
		rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawAuth instanceof Map<?, ?> authRaw2) {
			return toStringKeyMap(authRaw2);
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		auth.put("user_id", 0L);
		return auth;
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> raw) {
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : raw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return auth;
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
