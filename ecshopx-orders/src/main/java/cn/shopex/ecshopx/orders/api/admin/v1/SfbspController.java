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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSfbspSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSfbspSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSfbspSettingSaveBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSfbspSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSfbspSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.setting.SfbspSettingRedisService;
import com.fasterxml.jackson.databind.JsonNode;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-顺丰BSP", description = "顺丰 BSP 配置（orders trade sfbsp）")
@RestController("ordersAdminV1Sfbsp")
@RequestMapping("/api/v1/trade/sfbsp")
public class SfbspController {

	private final SfbspSettingRedisService sfbspSettingRedisService;

	public SfbspController(SfbspSettingRedisService sfbspSettingRedisService) {
		this.sfbspSettingRedisService = sfbspSettingRedisService;
	}

	@Operation(
			summary = "顺丰BSP设置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 1 键 config："
							+ "null → nullNode，其余 valueToTree **整体 JSON 序列化透传存储，无键级校验**。"
							+ "config 内消费键：is_open（asText 严格 \"true\" 才启用，**键缺失视为启用**）、"
							+ "accesscode/checkword（必填，空则跳过 BSP 查询）、url（可选，空用官方缺省地址）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "本方法无 BadRequest/Resource 路径。"
							+ "副作用：Redis 写 SFBSPConfigSetting:{sha1(companyId)}（整体覆盖旧值）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(trade.sfbsp.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.sfbsp.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "顺丰BSP设置保存请求体（config 可选整体透传；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersSfbspSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"config\":{\"is_open\":\"true\",\"accesscode\":\"EXAMPLE_ACCESSCODE\","
																			+ "\"checkword\":\"EXAMPLE_CHECKWORD\",\"url\":\"\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "本方法无 BadRequest/Resource 路径（config 全透传）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersSfbspSettingSaveSuccessEnvelopeDoc.class,
													OrdersSfbspSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.sfbsp.setting.set】\","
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
	@Activated(routeAlias = "trade.sfbsp.setting.set")
	@PostMapping(value = "/setting", name = "顺丰BSP设置保存", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setSfbspSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Object configRaw = merged.get("config");
		sfbspSettingRedisService.setSfbspSetting(companyId, configRaw);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>(1);
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "顺丰BSP设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。**无 query/body 入参**（GET 不读 body）。"
							+ "读取 Redis SFBSPConfigSetting:{sha1(companyId)}：缺失/空串/**字面 \"0\"**/JSON 解析失败 → **data=[]（空数组）**；"
							+ "否则 **readTree 原样透传（任意 JSON 根，无归一化/无键改写）**。"
							+ "固定消费键（仅对象根生效）：is_open（asText 严格 \"true\" 才启用；**键缺失视为启用**）、"
							+ "accesscode/checkword（必填，空则跳过 BSP 查询）、url（可选，空用官方缺省地址）；"
							+ "保存端 config 整体透传可含其他键（无固定证据不列契约）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态（配置对象 / []）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(trade.sfbsp.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.sfbsp.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 配置对象（存储原样）或 []（未配置/\"0\"/解析失败）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersSfbspSettingSuccessEnvelopeDoc.class,
													OrdersSfbspSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "顺丰BSP配置（消费键 4 个）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":\"true\","
															+ "\"accesscode\":\"EXAMPLE_ACCESSCODE\",\"checkword\":\"EXAMPLE_CHECKWORD\",\"url\":\"\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/字面 \"0\"/解析失败（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.sfbsp.setting.get】\","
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
	@Activated(routeAlias = "trade.sfbsp.setting.get")
	@GetMapping(value = "/setting", name = "顺丰BSP设置")
	public ApiResult<JsonNode> getSfbspSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		JsonNode data = sfbspSettingRedisService.getSfbspSetting(companyId);
		return ApiResult.ok(data);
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
