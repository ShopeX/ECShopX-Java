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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunitySettingSaveBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunitySettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.service.CommunitySettingService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 社区团设置（管理端）", description = "社区团成团条件/协议/佣金设置的查询与保存")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("communityAdminV1Setting")
@RequestMapping("/api/v1/community")
public class CommunitySettingController {

	private final CommunitySettingService communitySettingService;

	public CommunitySettingController(CommunitySettingService communitySettingService) {
		this.communitySettingService = communitySettingService;
	}

	@Operation(
			summary = "社区团设置查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字均按「未登录」"
							+ "经 unauthorized=true 包装为 401001）。"
							+ " 唯一入参 distributor_id（query，**仅 distributor JWT 读取**）：原样字符串拼 Redis key"
							+ " community_setting:{company_id}_{distributor_id}（缺失按空串后缀；**不校验整数**）；"
							+ "非 distributor JWT 忽略入参，固定读 {company_id}_0 平台设置。"
							+ " data：固定 5 默认键（condition_type=num/condition_money=0/aggrement=\"\"/explanation=\"\"/"
							+ "rebate_ratio=0）+ Redis 已保存 JSON 覆盖；保存接口整包透传写入的其余键原样返回"
							+ "（键名运行时决定，无固定清单）；JSON 损坏按默认。只读 Redis 无副作用。",
			operationId = "community.setting.get",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 生效；原样拼 Redis key，不校验整数；其他类型忽略、读平台设置）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=设置对象（5 固定键 + 已保存透传键）；"
								+ "本方法无业务失败分支（未设置返回默认值）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunitySettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未保存过设置（5 默认键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"condition_type\":\"num\","
															+ "\"condition_money\":0,\"aggrement\":\"\",\"explanation\":\"\","
															+ "\"rebate_ratio\":0}}"),
									@ExampleObject(
											name = "success-saved",
											summary = "已保存设置（按金额成团 + 佣金比例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"condition_type\":\"money\","
															+ "\"condition_money\":\"100.00\",\"aggrement\":\"团长协议内容\","
															+ "\"explanation\":\"社区团玩法说明\",\"rebate_ratio\":\"5\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.setting.get")
	@GetMapping(value = "/activity/setting", name = "社区团设置查询")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		boolean distributorBranch = "distributor".equals(stringVal(ud.get("operator_type")));
		Object distributorIdRaw = null;
		if (distributorBranch) {
			distributorIdRaw = request.getParameter("distributor_id");
		}

		Map<String, Object> result =
				communitySettingService.getSetting(companyId, distributorBranch, distributorIdRaw);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "社区团设置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字均按「未登录」"
							+ "经 unauthorized=true 包装为 401001）。双通道：@FlexibleBody(required=false)，"
							+ "JSON 时 query 参数与 body 合并（body 同名键优先），distributor_id 缺失再兜底读 query。"
							+ " 校验（控制器内 @ExceptionHandler(BadRequestException) 写出，HTTP 200+422）："
							+ "condition_type 必填且必须为字符串 num/money（否则「成团条件必选」）；"
							+ "money 时 condition_money 非 null/非空白须 ≥0 数值（否则「最低成团金额必填」）；"
							+ "rebate_ratio 键出现且非 null/非空白须 0–100（否则「佣金比例在0～100之间」）。"
							+ " 副作用：**整包 merged Map JSON 序列化写 Redis** community_setting:{company_id}_{suffix}"
							+ "（distributor JWT suffix=入参 distributor_id 原样字符串、缺失空串、不校验整数；"
							+ "非 distributor 固定 _0 平台设置）；未知键透传保存。写后重读返回。"
							+ " 成功 data=设置对象（5 固定默认键 + 本次保存全部键覆盖回显，含透传未知键）。",
			operationId = "community.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"设置字段（condition_type 必填 num/money；整包透传写 Redis，未知键原样保存并回显；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunitySettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "save-money",
														summary = "按金额成团（含协议/说明/佣金）",
														value =
																"{\"condition_type\":\"money\",\"condition_money\":\"100.00\",\"aggrement\":\"团长协议内容\",\"explanation\":\"社区团玩法说明\",\"rebate_ratio\":\"5\"}"),
												@ExampleObject(
														name = "save-num",
														summary = "按数量成团（仅必填键）",
														value = "{\"condition_type\":\"num\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=设置对象（固定键 + 保存值回显）；"
								+ "校验失败也走 HTTP 200：data.status_code=422（成团条件必选 / 最低成团金额必填 /"
								+ " 佣金比例在0～100之间）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunitySettingSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（按金额成团 + 协议/说明/佣金回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"condition_type\":\"money\","
															+ "\"condition_money\":\"100.00\",\"aggrement\":\"团长协议内容\","
															+ "\"explanation\":\"社区团玩法说明\",\"rebate_ratio\":\"5\"}}"),
									@ExampleObject(
											name = "fail-condition",
											summary = "成团条件缺失/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"成团条件必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ratio",
											summary = "佣金比例越界",
											value = "{\"data\":{\"message\":\"佣金比例在0～100之间\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.setting.save】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败与设置序列化失败（JsonProcessingException 声明抛出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.setting.save")
	@PostMapping(value = "/activity/setting", name = "社区团设置保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body)
			throws JsonProcessingException {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		boolean distributorBranch = "distributor".equals(operatorType);
		Object distributorIdRaw = null;
		if (distributorBranch) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorIdRaw = d;
		}

		validateSaveInput(merged);
		Map<String, Object> result =
				communitySettingService.saveSetting(companyId, distributorBranch, distributorIdRaw, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private static long parseCompanyId(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static void validateSaveInput(Map<String, Object> merged) {
		if (!merged.containsKey("condition_type")) {
			throw new BadRequestException("成团条件必选");
		}
		Object ctRaw = merged.get("condition_type");
		if (!(ctRaw instanceof String)) {
			throw new BadRequestException("成团条件必选");
		}
		String ct = ((String) ctRaw).trim();
		if (!StringUtils.hasText(ct)) {
			throw new BadRequestException("成团条件必选");
		}
		if (!"num".equals(ct) && !"money".equals(ct)) {
			throw new BadRequestException("成团条件必选");
		}
		if ("money".equals(ct)) {
			validateConditionMoney(merged);
		}
		validateRebateRatioIfPresent(merged);
	}

	private static void validateConditionMoney(Map<String, Object> merged) {
		Object cm = merged.get("condition_money");
		if (cm == null) {
			return;
		}
		if (cm instanceof String s && !StringUtils.hasText(s.trim())) {
			return;
		}
		BigDecimal bd = toNonNegativeBigDecimal(cm);
		if (bd == null) {
			throw new BadRequestException("最低成团金额必填");
		}
	}

	private static BigDecimal toNonNegativeBigDecimal(Object o) {
		if (o == null) {
			return null;
		}
		try {
			BigDecimal bd;
			if (o instanceof BigDecimal b) {
				bd = b;
			} else if (o instanceof Number n) {
				bd = BigDecimal.valueOf(n.doubleValue());
			} else {
				String t = o.toString().trim();
				if (!StringUtils.hasText(t)) {
					return null;
				}
				bd = new BigDecimal(t);
			}
			return bd.compareTo(BigDecimal.ZERO) >= 0 ? bd : null;
		} catch (NumberFormatException | ArithmeticException e) {
			return null;
		}
	}

	private static void validateRebateRatioIfPresent(Map<String, Object> merged) {
		if (!merged.containsKey("rebate_ratio")) {
			return;
		}
		Object r = merged.get("rebate_ratio");
		if (r == null) {
			return;
		}
		if (r instanceof String str && !StringUtils.hasText(str.trim())) {
			return;
		}
		BigDecimal val = toBigDecimalForRatio(r);
		if (val == null
				|| val.compareTo(BigDecimal.ZERO) < 0
				|| val.compareTo(new BigDecimal("100")) > 0) {
			throw new BadRequestException("佣金比例在0～100之间");
		}
	}

	private static BigDecimal toBigDecimalForRatio(Object o) {
		if (o == null) {
			return null;
		}
		try {
			if (o instanceof BigDecimal b) {
				return b;
			}
			if (o instanceof Number n) {
				return BigDecimal.valueOf(n.doubleValue());
			}
			String t = o.toString().trim();
			if (!StringUtils.hasText(t)) {
				return null;
			}
			return new BigDecimal(t);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
