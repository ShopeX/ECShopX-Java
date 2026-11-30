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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayRegionsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayRegionsThirdSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserAuditStateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.BsPayRegionsListService;
import cn.shopex.ecshopx.bspay.service.BsPayUserAuditStateService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱用户与地区（管理端）", description = "斗拱用户审核状态与省市区编码查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspayUserAdminV1")
@RequestMapping("/api/v1/bspay")
public class UserController {

	private final BsPayUserAuditStateService bsPayUserAuditStateService;
	private final BsPayRegionsListService bsPayRegionsListService;

	public UserController(
			BsPayUserAuditStateService bsPayUserAuditStateService,
			BsPayRegionsListService bsPayRegionsListService) {
		this.bsPayUserAuditStateService = bsPayUserAuditStateService;
		this.bsPayRegionsListService = bsPayRegionsListService;
	}

	@Operation(
			summary = "用户对象审核状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空按「未登录」401 包装）。"
							+ "无显式入参；JWT company_id 解析为 long（Number 或数字字符串），≤0/非法报"
							+ "「缺少有效的 company_id」（HTTP 200+422，非 401）。"
							+ " 查询：company_id + 解析后 operator_id/operator_type（distributor→distributor_id，"
							+ "merchant 主账号→merchant_id，查无账号报「没有账号信息」）取最新 entry_apply"
							+ "（created 倒序 LIMIT 1，**含 operator_type 匹配**，与 user_ent/get 不同）。"
							+ " 无申请：data 3 键 {audit_state:\"D\",audit_desc:\"待提交\",ent_type_options}；"
							+ "有申请：6 键——audit_state 映射（库值 0/A→A 审核中，B/C/D→B，E→C 成功，其余→A，忽略大小写）、"
							+ "audit_desc（进件表描述）、update_time（entry_apply.updated 秒字符串）、"
							+ "updated（进件表 updated 秒字符串，查无进件 null）、user_type、ent_type_options"
							+ "（固定 8 键公司类型字典）；user_type 非 ent/indv 或 user_id 非法报「获取用户进件信息失败」。"
							+ "只读无副作用。",
			operationId = "bspay.user.audit_state")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=审核状态（无申请 3 键 / 有申请 6 键）；"
								+ "业务失败也走 HTTP 200：data.status_code=422，message 如 缺少有效的 company_id /"
								+ " 获取用户进件信息失败 / 没有账号信息。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserAuditStateSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-audited",
											summary = "有申请且开户成功（库值 E → 映射 C；6 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_state\":\"C\","
															+ "\"audit_desc\":\"\",\"update_time\":\"1700000000\","
															+ "\"updated\":\"1700000000\",\"user_type\":\"ent\","
															+ "\"ent_type_options\":{\"1\":\"政府机构\",\"2\":\"国营企业\","
															+ "\"3\":\"私营企业\",\"4\":\"外资企业\",\"5\":\"个体工商户\","
															+ "\"6\":\"其它组织\",\"7\":\"事业单位\",\"8\":\"集体经济\"}}}"),
									@ExampleObject(
											name = "success-no-apply",
											summary = "无申请（3 键：D/待提交/字典）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_state\":\"D\","
															+ "\"audit_desc\":\"待提交\","
															+ "\"ent_type_options\":{\"1\":\"政府机构\",\"2\":\"国营企业\","
															+ "\"3\":\"私营企业\",\"4\":\"外资企业\",\"5\":\"个体工商户\","
															+ "\"6\":\"其它组织\",\"7\":\"事业单位\",\"8\":\"集体经济\"}}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 缺失/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缺少有效的 company_id\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user.audit_state】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user.audit_state")
	@GetMapping(value = "/user/audit_state", name = "用户对象审核状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAuditState(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Map<String, Object> data = bsPayUserAuditStateService.getAuditState(jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取二级所有地区",
			description =
					"鉴权面 admin：AdminAuth 拦截器（方法无 JWT 读取，POS 白名单直通）。无业务入参。"
							+ "只读 bspay_regions_third 表（pid=0 省 + 其下市两层），Redis bspay_regions 缓存命中"
							+ "原样返回、未命中查库回写（含空结果）。无异步/第三方副作用。"
							+ " data 为省级节点数组：4 键（id/area_name/pid/area_code 六位或九位码）+ children 市列表"
							+ "（同构 4 键，无 children）；表空为 []。",
			operationId = "bspay.regions")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：ApiResult code=200、msg=success、data=省级节点数组（含 children）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayRegionsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "省市两层（示例：上海→上海市）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"area_name\":\"上海\",\"pid\":0,"
															+ "\"area_code\":\"310000\",\"children\":[{\"id\":2,\"area_name\":\"上海市\",\"pid\":1,"
															+ "\"area_code\":\"310100\"}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "表空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "本类其他方法 JWT 缺失经 unauthorized=true 包装（本方法无 JWT 读取，仅拦截器形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-expired",
											summary = "token 过期/校验失败（拦截器）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【bspay.regions】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.regions】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.regions")
	@GetMapping(value = "/regions", name = "获取二级所有地区")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getRegions() {
		List<Map<String, Object>> data = bsPayRegionsListService.getRegions();
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取三级所有地区",
			description =
					"鉴权面 admin：AdminAuth 拦截器（方法无 JWT 读取，POS 白名单直通）。无业务入参。"
							+ "只读 bspay_regions_third 表（省→市→区三层），Redis bspay_regions_third 缓存命中"
							+ "原样返回、未命中查库回写（含空结果）。无异步/第三方副作用。"
							+ " data 为省级节点数组：省/市行含 children（同构 4 键节点），区为叶子无 children；表空为 []。",
			operationId = "bspay.regions.third")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：ApiResult code=200、msg=success、data=省级节点数组（三层 children）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayRegionsThirdSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "省市区三层（示例：上海→上海市→嘉定区）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"area_name\":\"上海\",\"pid\":0,"
															+ "\"area_code\":\"310000\",\"children\":[{\"id\":2,\"area_name\":\"上海市\",\"pid\":1,"
															+ "\"area_code\":\"310100\",\"children\":[{\"id\":3,\"area_name\":\"嘉定区\",\"pid\":2,"
															+ "\"area_code\":\"310114\"}]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "表空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-expired",
											summary = "token 过期/校验失败（拦截器）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【bspay.regions.third】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.regions.third】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.regions.third")
	@GetMapping(value = "/regions/third", name = "获取三级所有地区")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getRegionsThird() {
		List<Map<String, Object>> data = bsPayRegionsListService.getRegionsThird();
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
