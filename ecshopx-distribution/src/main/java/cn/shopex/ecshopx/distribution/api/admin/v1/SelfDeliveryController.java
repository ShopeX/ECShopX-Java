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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.distribution.service.SelfDeliverySettingReadService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSelfDeliverySettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSelfDeliverySettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSelfDeliverySettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSelfDeliverySettingSaveSuccessEnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@Tag(name = "管理端-商家自配送", description = "商家自配送配置读取/保存（distribution selfdelivery）")
@AdminAuth
@ShopLog
@RestController("distributionAdminV1SelfDelivery")
@RequestMapping("/api/v1/distributor/selfdelivery")
public class SelfDeliveryController {

	private final SelfDeliverySettingReadService selfDeliverySettingReadService;

	public SelfDeliveryController(SelfDeliverySettingReadService selfDeliverySettingReadService) {
		this.selfDeliverySettingReadService = selfDeliverySettingReadService;
	}

	@Operation(
			summary = "获取商家自配送配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException「company_id 无效」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "distributor_id query 可选覆盖：非空且非「0」→ 覆盖 JWT distributor_id 后缀，否则用 JWT 后缀（Redis 键第三段）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=Redis SelfDeliverySetting:{sha1(companyId)}:{suffix} 解码 Map："
							+ "无键/空/字面 null → 默认结构（is_open=false、min_amount=0、freight_fee=0、rule 2 条 {selected=false,full=0,freight_fee=0}）；保存态原样透传；解析失败 → data=null。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）。@Activated(distribution.selfdelivery.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.selfdelivery.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为自配送配置对象（默认 4 键/保存态透传）或 null（解析失败）。"
								+ "company_id 无效也走 HTTP 200：Dingo data.status_code=422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSelfDeliverySettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionSelfDeliverySettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "默认配置（data 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,"
															+ "\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},"
															+ "{\"selected\":false,\"full\":0,\"freight_fee\":0}]}}"),
									@ExampleObject(
											name = "success-null",
											summary = "Redis 解析失败（data=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":null}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.selfdelivery.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.selfdelivery.setting.get")
	@GetMapping(value = "/setting", name = "获取商家自配送配置")
	public ResponseEntity<?> getSelfDeliverySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							description = "店铺 ID 覆盖（可选；非空且非「0」→ 覆盖 JWT distributor_id 后缀）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(value = "distributor_id", required = false) String distributorIdOverride) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String override = distributorIdOverride != null ? distributorIdOverride : "";
		String jwtSuffix = jwtDistributorRedisSuffix(jwt);
		String distributorRedisSuffix =
				distributorQueryShouldOverrideJwtSuffix(override) ? override : jwtSuffix;
		Map<String, Object> payload =
				selfDeliverySettingReadService.getSelfDeliverySetting(companyId, distributorRedisSuffix);
		if (payload == null) {
			Map<String, Object> body = new LinkedHashMap<>(3);
			body.put("code", 200);
			body.put("msg", "success");
			body.put("data", null);
			return ResponseEntity.ok(body);
		}
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "保存商家自配送配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException「company_id 无效」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：自配送配置（is_open/min_amount/freight_fee/rule）；"
							+ "merged（query 参数 + body）整体写 Redis，无逐字段校验。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：写 Redis SelfDeliverySetting:{sha1(companyId)}:{JWT distributor_id 后缀}（params 空 → \"[]\"）；序列化失败 → IllegalStateException → 500。"
							+ "@Activated(distribution.selfdelivery.setting.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.selfdelivery.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "自配送配置（@FlexibleBody；merged 整体写 Redis）",
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionSelfDeliverySettingGetSuccessEnvelopeDoc
																			.DistributionSelfDeliverySettingDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"is_open\":true,\"min_amount\":0,\"freight_fee\":0,"
																			+ "\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},"
																			+ "{\"selected\":false,\"full\":0,\"freight_fee\":0}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "company_id 无效也走 HTTP 200：Dingo data.status_code=422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSelfDeliverySettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionSelfDeliverySettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.selfdelivery.setting.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值/Redis 序列化 IllegalStateException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.selfdelivery.setting.create")
	@PostMapping(value = "/setting", name = "保存商家自配送配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setSelfDeliverySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String distributorRedisSuffix = jwtDistributorRedisSuffix(jwt);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		selfDeliverySettingReadService.setSelfDeliverySetting(companyId, distributorRedisSuffix, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		return toStringKeyMap(m);
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}

	/**
	 * JWT {@code distributor_id} 作为 Redis 键后缀：缺失或 null 为空串；数字为十进制字符串；字符串原样使用（不 trim、不解析）。
	 */
	/**
	 * Query 仅在「有覆盖意义」时替换 JWT 后缀：空串、字面 {@code "0"} 不覆盖。
	 * 不对入参 trim，与 {@link #jwtDistributorRedisSuffix} 对 JWT 值「原样」策略一致。
	 */
	private static boolean distributorQueryShouldOverrideJwtSuffix(String raw) {
		if (raw == null || raw.isEmpty()) {
			return false;
		}
		return !"0".equals(raw);
	}

	private static String jwtDistributorRedisSuffix(Map<String, Object> jwt) {
		Object v = jwt.get("distributor_id");
		if (v == null) {
			return "";
		}
		if (v instanceof Number n) {
			return Long.toString(n.longValue());
		}
		if (v instanceof String s) {
			return s;
		}
		return String.valueOf(v);
	}
}
