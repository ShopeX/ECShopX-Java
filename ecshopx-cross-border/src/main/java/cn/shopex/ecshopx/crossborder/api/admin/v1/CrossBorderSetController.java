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

package cn.shopex.ecshopx.crossborder.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.crossborder.api.admin.v1.dto.CrossBorderSetInfoDto;
import cn.shopex.ecshopx.crossborder.service.CrossBorderSetInfoQueryService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderSetSaveService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderShopRoutePermissionService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderSetGetInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderSetGetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderSetSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderSetSaveBodyDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderSetSaveSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-跨境设置", description = "跨境全局设置（crossborder_set）读写")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("crossborderSetAdminV1")
@RequestMapping("/api/v1")
public class CrossBorderSetController {

	private final CrossBorderSetSaveService crossBorderSetSaveService;
	private final CrossBorderSetInfoQueryService crossBorderSetInfoQueryService;
	private final CompanysActivationService companysActivationService;
	private final CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public CrossBorderSetController(
			CrossBorderSetSaveService crossBorderSetSaveService,
			CrossBorderSetInfoQueryService crossBorderSetInfoQueryService,
			CompanysActivationService companysActivationService,
			CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.crossBorderSetSaveService = crossBorderSetSaveService;
		this.crossBorderSetInfoQueryService = crossBorderSetInfoQueryService;
		this.companysActivationService = companysActivationService;
		this.crossBorderShopRoutePermissionService = crossBorderShopRoutePermissionService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取设置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.set.info）失败 → 403 嵌入。只读，无副作用。"
							+ "按 company_id LIMIT 1 查 crossborder_set：**无行 → data=[]（空数组）**；"
							+ "命中 → data 恒 4 键（tax_rate/quota_tip String、crossborder_show Integer、"
							+ "logistics String，可 null）。无 422 业务分支。"
							+ "@Activated(crossborder.set.info) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.set.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为 4 键设置对象或 []（未设置）。"
								+ "失败也走 HTTP 200：data.status_code=403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderSetGetInfoSuccessEnvelopeDoc.class,
													CrossborderSetGetInfoActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置（恒 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tax_rate\":\"0.1\","
															+ "\"quota_tip\":\"跨境电商年度额度提示\",\"crossborder_show\":1,"
															+ "\"logistics\":\"跨境物流说明\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.set.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.set.info")
	@GetMapping(value = "/crossborder/set", name = "获取设置信息")
	public ResponseEntity<?> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_CROSSBORDER_SET_GETINFO);
		Optional<CrossBorderSetInfoDto> opt = crossBorderSetInfoQueryService.findByCompanyId(companyId);
		if (opt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(opt.get()));
	}

	@Operation(
			summary = "保存设置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.set.save）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 Content-Type → 仅 body。仅读 tax_rate/quota_tip/crossborder_show/logistics 四键："
							+ "tax_rate 必填（null/trim 空白 → 422 税率不能为空；无数值格式校验，原样存字符串）；"
							+ "quota_tip/logistics 可选（String 原样不 trim，其他 String.valueOf，null → null）；"
							+ "crossborder_show 宽松解析（Boolean→1/0、Number→intValue、String 空/非整数→null、其他→null）。"
							+ "副作用：按 company_id LIMIT 1 upsert crossborder_set——新建（show/logistics 仅非 null set，"
							+ "其余走库默认；回填 id 无效 → 422 操作失败）；**更新四键全量覆盖（null 也写入）**，"
							+ "0 行 → 422 操作失败；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "成功 data 恒 1 键 status=true。"
							+ "@Activated(crossborder.set.save) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.set.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CrossborderSetSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "完整保存（tax_rate 必填）",
														value =
																"{\"tax_rate\":\"0.1\",\"quota_tip\":\"跨境电商年度额度提示\","
																		+ "\"crossborder_show\":1,\"logistics\":\"跨境物流说明\"}"),
												@ExampleObject(
														name = "minimal",
														summary = "仅税率（更新时其余键覆盖为 null）",
														value = "{\"tax_rate\":\"0.1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（税率不能为空 / 操作失败）/"
								+ " 403（公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderSetSaveSuccessEnvelopeDoc.class,
													CrossborderSetSaveActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-tax-rate",
											summary = "税率缺失/空白（422）",
											value = "{\"data\":{\"message\":\"税率不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-operation",
											summary = "新建回填 id 无效/更新 0 行（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.set.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.set.save")
	@PostMapping(value = "/crossborder/set", name = "保存设置信息")
	public ResponseEntity<?> Save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_CROSSBORDER_SET_SAVE);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		crossBorderSetSaveService.save(companyId, merged);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/set");
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("tax_rate", merged.get("tax_rate"));
		logParams.put("quota_tip", merged.get("quota_tip"));
		logParams.put("crossborder_show", merged.get("crossborder_show"));
		logParams.put("logistics", merged.get("logistics"));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "保存设置信息");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
