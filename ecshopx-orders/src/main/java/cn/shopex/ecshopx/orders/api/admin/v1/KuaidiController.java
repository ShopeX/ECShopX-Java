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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingSaveBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersKuaidiSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.setting.KuaidiSettingRedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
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
import org.springframework.http.MediaType;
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
@AdminAuth
@ShopLog
@Tag(name = "管理端-快递配置", description = "快递鸟/快递100 配置（orders trade kuaidi）")
@RestController("ordersAdminV1Kuaidi")
@RequestMapping("/api/v1/trade/kuaidi")
public class KuaidiController {

	private final KuaidiSettingRedisService kuaidiSettingRedisService;
	private final ObjectMapper objectMapper;

	public KuaidiController(
			KuaidiSettingRedisService kuaidiSettingRedisService, ObjectMapper objectMapper) {
		this.kuaidiSettingRedisService = kuaidiSettingRedisService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "快递配置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 2 键："
							+ "kuaidi_type（**必填**：String.valueOf+trim 后须 kdniao/kuaidi100，否则 BadRequest「快递类型无效」→ HTTP 200 + data.status_code=422）、"
							+ "config（可选：null → nullNode；Map → 对象树；String → JSON 对象则用之，否则〔含解析失败〕**原文本存储**；其他 valueToTree；整体透传无键级校验）。"
							+ "config.is_open（Boolean true 或字符串 \"true\"）→ 写启用标记 kuaidiTypeOpenConfig=本渠道；否则**删除启用标记**。"
							+ "消费键：kdniao → EBusinessID/ApiKey（回退 appkey）/request_type（缺省 8001）；kuaidi100 → app_key/app_secret。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：Redis 写 {kdniao|kuaidi100}KuaidiSetting:{sha1(companyId)}（整体覆盖）+ 启用标记写/删；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(trade.kuaidi.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.kuaidi.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "快递配置保存请求体（kuaidi_type 必填 + config 可选；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersKuaidiSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-kdniao",
														value =
																"{\"kuaidi_type\":\"kdniao\",\"config\":{\"EBusinessID\":\"1234567\","
																		+ "\"ApiKey\":\"xxxx-xxxx-xxxx\",\"request_type\":\"8001\",\"is_open\":true}}"),
												@ExampleObject(
														name = "body-kuaidi100",
														value =
																"{\"kuaidi_type\":\"kuaidi100\",\"config\":{\"app_key\":\"XXXXXXXX\","
																		+ "\"app_secret\":\"ABCDEF1234567890\",\"is_open\":\"true\"}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422「快递类型无效」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersKuaidiSettingSaveSuccessEnvelopeDoc.class,
													OrdersKuaidiSettingBizFailEnvelopeDoc.class,
													OrdersKuaidiSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-bad-type",
											summary = "kuaidi_type 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"快递类型无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.kuaidi.setting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 写/序列化异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.kuaidi.setting.set")
	@PostMapping(value = "/setting", name = "快递配置保存", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setKuaidiSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Object kuaidiTypeObj = merged.get("kuaidi_type");
		String rawType = kuaidiTypeObj == null ? null : String.valueOf(kuaidiTypeObj).trim();
		if (rawType == null || rawType.isEmpty()) {
			throw new BadRequestException("快递类型无效");
		}
		if (!("kdniao".equals(rawType) || "kuaidi100".equals(rawType))) {
			throw new BadRequestException("快递类型无效");
		}
		Object configRaw = merged.get("config");
		JsonNode payload = normalizeConfigToJsonNode(objectMapper, configRaw);
		kuaidiSettingRedisService.setKuaidiSetting(companyId, rawType, payload);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>(1);
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	private static JsonNode normalizeConfigToJsonNode(ObjectMapper objectMapper, Object configRaw) {
		if (configRaw == null) {
			return objectMapper.getNodeFactory().nullNode();
		}
		if (configRaw instanceof Map<?, ?> m) {
			return objectMapper.valueToTree(m);
		}
		if (configRaw instanceof String s) {
			try {
				JsonNode t = objectMapper.readTree(s);
				if (t != null && t.isObject()) {
					return t;
				}
			} catch (JsonProcessingException ignored) {
			}
			return TextNode.valueOf(s);
		}
		return objectMapper.valueToTree(configRaw);
	}

	@Operation(
			summary = "快递配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query kuaidi_type（GET 不读 body）："
							+ "**必填语义**——trim 后须为 kdniao/kuaidi100，否则 BadRequest「快递类型无效」→ HTTP 200 + data.status_code=422。"
							+ "读取 Redis {kdniao|kuaidi100}KuaidiSetting:{sha1(companyId)}：缺失/空白/解析失败/非对象 → **data=[]（空数组）**；"
							+ "对象 → 存储键透传 + **is_open 覆盖为 Boolean**（kuaidiTypeOpenConfig 值精确等于请求 kuaidi_type）。"
							+ "固定消费键：kdniao → EBusinessID/ApiKey（空回退 appkey）/request_type（缺省 8001）；kuaidi100 → app_key/app_secret"
							+ "（保存端 config 整体透传可含其他键，无固定证据不列契约）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态（配置对象 / []）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。"
							+ "@Activated(trade.kuaidi.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.kuaidi.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 配置对象（含 is_open 布尔）或 []（未配置/解析失败）。"
								+ "业务失败：data.status_code=422「快递类型无效」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersKuaidiSettingSuccessEnvelopeDoc.class,
													OrdersKuaidiSettingBizFailEnvelopeDoc.class,
													OrdersKuaidiSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-kdniao",
											summary = "快递鸟配置（is_open=true 当前启用）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"EBusinessID\":\"1234567\","
															+ "\"ApiKey\":\"xxxx-xxxx-xxxx\",\"request_type\":\"8001\",\"is_open\":true}}"),
									@ExampleObject(
											name = "success-kuaidi100",
											summary = "快递100配置（is_open=false 未启用该渠道）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"app_key\":\"XXXXXXXX\","
															+ "\"app_secret\":\"ABCDEF1234567890\",\"is_open\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/解析失败（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-bad-type",
											summary = "kuaidi_type 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"快递类型无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.kuaidi.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "kuaidi_type", required = true,
			description = "快递渠道类型（**必填语义**：trim 后须为 kdniao/kuaidi100；缺失/非法 → 嵌入 422「快递类型无效」；"
					+ "声明 required=false 仅为让校验走业务 422 而非框架 400）",
			schema = @Schema(type = "string", allowableValues = {"kdniao", "kuaidi100"}), example = "kdniao")
	@Activated(routeAlias = "trade.kuaidi.setting.get")
	@GetMapping(value = "/setting", name = "快递配置")
	public ApiResult<Object> getKuaidiSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "kuaidi_type", required = false) String kuaidiTypeRaw) {
		long companyId = readCompanyIdFromJwt(request);
		String rawType = kuaidiTypeRaw == null ? "" : kuaidiTypeRaw.trim();
		if (rawType.isEmpty() || !("kdniao".equals(rawType) || "kuaidi100".equals(rawType))) {
			throw new BadRequestException("快递类型无效");
		}
		return ApiResult.ok(kuaidiSettingRedisService.getKuaidiSetting(companyId, rawType));
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
