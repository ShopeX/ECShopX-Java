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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWithdrawSetGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWithdrawSetSaveBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWithdrawSetSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayWithdrawSetSaveService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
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

@Tag(name = "Adapay 提现设置", description = "店铺自动提现设置的查询与保存")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = false,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("adapayWithdrawSetAdminV1")
@RequestMapping("/api/v1/adapay")
public class AdapayWithdrawSetController {

	private final AdapayWithdrawSetSaveService adapayWithdrawSetSaveService;

	public AdapayWithdrawSetController(AdapayWithdrawSetSaveService adapayWithdrawSetSaveService) {
		this.adapayWithdrawSetSaveService = adapayWithdrawSetSaveService;
	}

	@Operation(
			summary = "获取提现设置",
			description =
					"按 JWT 租户 company_id + JWT distributor_id 查询 adapay_withdraw_set"
							+ "（无 query/body 入参）：JWT distributor_id 缺失/空白/\"0\"/非正数报「请选择店铺」。"
							+ " 查无记录 data 仅 {cash_types:[T0,T1,D1]}；有记录 8 键：id/isAuto/company_id/"
							+ "distributor_id/cash_type（null→空串）/cash_amt（库分值 /100 元两位小数）/"
							+ "rule（PHP serialize 反序列化对象，固定键 type/filter，空为 {}）/cash_types。"
							+ " 注意 cash_types 枚举 T0/T1/D1 与提现申请接口 D0/D1/T1 不同（代码现状）。"
							+ " 鉴权面 admin：Operator JWT；类注解 unauthorized=false——方法抛「未登录」走标准"
							+ " ApiResult 401（HTTP 401，非 Dingo 信封）；过滤器/拦截器 401 仍为 Dingo 信封。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.withdraw.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 见 AdapayWithdrawSetGetData；"
								+ "「请选择店铺」也走 HTTP 200：Dingo 信封 data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayWithdrawSetGetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（每月 1 日自动提现 1 元；rule 取自序列化测试向量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"isAuto\":true,"
															+ "\"company_id\":1,\"distributor_id\":1,\"cash_type\":\"T1\","
															+ "\"cash_amt\":\"1.00\","
															+ "\"rule\":{\"type\":\"month\",\"filter\":{\"day\":\"1\"}},"
															+ "\"cash_types\":[\"T0\",\"T1\",\"D1\"]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无设置（仅 cash_types）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"cash_types\":[\"T0\",\"T1\",\"D1\"]}}"),
									@ExampleObject(
											name = "fail-no-store",
											summary = "JWT 无有效店铺（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败两种形态：过滤器/拦截器直接写 Dingo 信封（data.message/data.status_code=401）；"
								+ "本方法抛「未登录」时因类注解 unauthorized=false 走标准 ApiResult{code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头（过滤器 Dingo 信封）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "method-unauthorized",
											summary = "方法级未登录（标准 ApiResult，unauthorized=false）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.withdraw.get")
	@GetMapping(value = "/withdrawset", name = "获取提现设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> index(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long distributorId = parseDistributorIdForIndex(jwtMap);
		Map<String, Object> data = adapayWithdrawSetSaveService.index(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseDistributorIdForIndex(Map<String, Object> jwtMap) {
		Object distRaw = jwtMap.get("distributor_id");
		if (distRaw == null) {
			throw new ResourceException("请选择店铺");
		}
		if (distRaw instanceof String s) {
			if (s.isEmpty() || "0".equals(s)) {
				throw new ResourceException("请选择店铺");
			}
			try {
				long v = Long.parseLong(s.trim());
				if (v <= 0L) {
					throw new ResourceException("请选择店铺");
				}
				return v;
			} catch (NumberFormatException e) {
				throw new ResourceException("请选择店铺");
			}
		}
		if (distRaw instanceof Number n) {
			if (n.longValue() <= 0L) {
				throw new ResourceException("请选择店铺");
			}
			return n.longValue();
		}
		String t = String.valueOf(distRaw);
		if (t.isEmpty() || "0".equals(t)) {
			throw new ResourceException("请选择店铺");
		}
		try {
			long v = Long.parseLong(t);
			if (v <= 0L) {
				throw new ResourceException("请选择店铺");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("请选择店铺");
		}
	}

	@Operation(
			summary = "提现设置",
			description =
					"保存店铺自动提现设置（upsert adapay_withdraw_set）：body 5 键 + 同名 query"
							+ "（isAuto/cash_amt/cash_type/distributor_id，trim 非空白覆盖 body）。"
							+ " isAuto 必填 true/false；true 时 rule.type、cash_amt（≥0 且整数分）、cash_type 必填；"
							+ "false 时金额/类型缺省沿用旧值。distributor_id 缺省回退 JWT；非 admin 越权或店铺查无报"
							+ " 403「店铺权限不足」（Dingo 信封，HTTP 200）。rule 整体 PHP serialize 落库。"
							+ " 副作用：插入/更新 adapay_withdraw_set（无出站/短信）。"
							+ " 鉴权面 admin：Operator JWT；类注解 unauthorized=false——方法「未登录」走标准"
							+ " ApiResult 401（HTTP 401）；过滤器 401 仍为 Dingo 信封。"
							+ " 其余失败 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.withdraw.save",
			requestBody =
					@RequestBody(
							description = "提现设置字段（body 通道）；5 键语义与校验见 schema；同名 query 优先",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayWithdrawSetSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-auto",
															summary = "每月 1 日自动提现 1 元（rule 取自序列化测试向量）",
															value =
																	"{\"isAuto\":true,\"cash_amt\":\"1.00\",\"cash_type\":\"T1\","
																			+ "\"distributor_id\":1,"
																			+ "\"rule\":{\"type\":\"month\",\"filter\":{\"day\":\"1\"}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（是否开启自动提现 / 规则类型必填 / 店铺账号提现金额 / 提现类型 / 请选择店铺 /"
								+ " 店铺账号提现金额必须是大于等于0的整数 / 未查询到更新数据）；"
								+ "越权/店铺查无 data.message=店铺权限不足、data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayWithdrawSetSaveSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-is-auto",
											summary = "isAuto 缺失/非法（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"是否开启自动提现\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "越权/店铺查无（Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败两种形态：过滤器/拦截器 Dingo 信封（data.message/data.status_code=401）；"
								+ "方法「未登录」走标准 ApiResult{code:401,msg:未登录}（unauthorized=false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头（过滤器 Dingo 信封）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "method-unauthorized",
											summary = "方法级未登录（标准 ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.withdraw.save")
	@PostMapping(value = "/withdrawset", name = "提现设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "是否自动提现（query 覆盖通道）：true/false；trim 非空白覆盖 body", example = "true")
					@RequestParam(value = "isAuto", required = false) String isAutoParam,
			@Parameter(description = "提现金额元（query 覆盖通道）；trim 非空白覆盖 body", example = "1.00")
					@RequestParam(value = "cash_amt", required = false) String cashAmtParam,
			@Parameter(description = "提现类型（query 覆盖通道）：T0/T1/D1；trim 非空白覆盖 body", example = "T1")
					@RequestParam(value = "cash_type", required = false) String cashTypeParam,
			@Parameter(description = "目标店铺 id（query 覆盖通道）；trim 非空白覆盖 body", example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> merged = body != null ? new LinkedHashMap<>(body) : new LinkedHashMap<>();
		mergeParam(merged, "isAuto", isAutoParam);
		mergeParam(merged, "cash_amt", cashAmtParam);
		mergeParam(merged, "cash_type", cashTypeParam);
		mergeParam(merged, "distributor_id", distributorIdParam);

		adapayWithdrawSetSaveService.save(companyId, jwtMap, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static void mergeParam(Map<String, Object> merged, String key, String requestParam) {
		if (StringUtils.hasText(requestParam != null ? requestParam.trim() : null)) {
			merged.put(key, requestParam.trim());
		}
	}
}
