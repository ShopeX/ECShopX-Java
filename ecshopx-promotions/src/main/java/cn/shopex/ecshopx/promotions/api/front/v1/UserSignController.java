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

package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserSignBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserSignNoRuleSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserSignParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserSignRewardedSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.usersign.UserSignFrontSignInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-用户签到", description = "H5/wxapp 每日签到与连续签到奖励")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1UserSign")
@RequestMapping("/api/v1/h5app/wxapp")
public class UserSignController {

	private final UserSignFrontSignInService userSignFrontSignInService;

	public UserSignController(UserSignFrontSignInService userSignFrontSignInService) {
		this.userSignFrontSignInService = userSignFrontSignInService;
	}

	@Operation(
			summary = "用户签到",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401"
							+ "（固定英文文案）。"
							+ "**无入参**：不读 query/body；方法签名的 Locale 由 Spring 按请求语言解析（只影响错误文案）。"
							+ "**判重按 (user_id, Asia/Shanghai 今日)**，**不带 company_id** → 同账号跨公司当日也只能签到一次；"
							+ "已签到 → 嵌入 422「今日已签到」。"
							+ "**两种成功形态**：连续签到天数命中 user_sign_in_rules → 发奖并写 user_sign_in_logs，"
							+ "返回 **{code,msg}（data 键被 NON_NULL 省略）**；未命中规则 → 返回 **data 为空对象 {}**。"
							+ "**奖励内容不在响应中**。"
							+ "其余失败：嵌入 400「签到规则 reward_text 配置无效」；"
							+ "嵌入 422「未查询到相关会员信息」/「签到积分奖励配置无效」/「签到优惠券奖励配置无效」/「签到券包奖励配置无效」"
							+ "及下游发奖服务原样透传的文案。"
							+ "**副作用（@Transactional，rollbackFor=Exception）**：INSERT user_sign_in（无 company 判重）；"
							+ "触发会员任务签到完成回调；命中规则时发放积分 / 优惠券 / 券包并 INSERT user_sign_in_logs。"
							+ "**任何失败都回滚签到记录**。"
							+ "**与 GET /sign/weekly/list 是同一实现**（该 GET 同样执行签到写库，非只读）。",
			operationId = "h5app.wxapp.sign.post")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功两种形态：命中奖励规则 → **只有 {code,msg}，无 data 键**；"
								+ "未命中规则 → **data 为空对象 {}**。"
								+ "失败同 200：{data:{message,status_code}} —— 400（签到规则 reward_text 配置无效）、"
								+ "422（今日已签到 / 未查询到相关会员信息 / 签到积分·优惠券·券包奖励配置无效 / 下游发奖文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontUserSignRewardedSuccessEnvelopeDoc.class,
									PromotionsFrontUserSignNoRuleSuccessEnvelopeDoc.class,
									PromotionsFrontUserSignParamFailEnvelopeDoc.class,
									PromotionsFrontUserSignBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-rewarded",
											summary = "命中连续签到规则并已发奖（**无 data 键**）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "success-no-rule",
											summary = "签到成功但无对应奖励规则（data 为空对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-already-signed",
											summary = "当日已签到（嵌入 422）",
											value = "{\"data\":{\"message\":\"今日已签到\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reward-config",
											summary = "规则 reward_text 配置无效（嵌入 400，事务回滚）",
											value = "{\"data\":{\"message\":\"签到规则 reward_text 配置无效\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-member-missing",
											summary = "优惠券奖励但会员手机号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到相关会员信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/sign", name = "用户签到", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> signIn(
			@Parameter(hidden = true) HttpServletRequest request, @Parameter(hidden = true) Locale locale) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		boolean matchedRule = userSignFrontSignInService.signIn(companyId, userId, locale);
		return toSignInApiResult(matchedRule);
	}

	@Operation(
			summary = "签到周列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401。"
							+ "**无入参**：不读 query/body；方法签名的 Locale 由 Spring 按请求语言解析（只影响错误文案）。"
							+ "**名不副实：本 GET 不返回任何周列表，而是与 POST /sign 完全同一实现**——"
							+ "同样调用 UserSignFrontSignInService.signIn **执行签到写库与发奖**，"
							+ "**不是只读接口，重复调用会触发「今日已签到」**。"
							+ "**判重按 (user_id, Asia/Shanghai 今日)**，**不带 company_id**；已签到 → 嵌入 422「今日已签到」。"
							+ "**两种成功形态**：连续签到天数命中 user_sign_in_rules → 发奖并写 user_sign_in_logs，"
							+ "返回 **{code,msg}（data 键被 NON_NULL 省略）**；未命中规则 → 返回 **data 为空对象 {}**。"
							+ "其余失败：嵌入 400「签到规则 reward_text 配置无效」；"
							+ "嵌入 422「未查询到相关会员信息」/「签到积分奖励配置无效」/「签到优惠券奖励配置无效」/「签到券包奖励配置无效」"
							+ "及下游发奖服务原样透传的文案。"
							+ "**副作用（GET 但有写，@Transactional rollbackFor=Exception）**：INSERT user_sign_in；"
							+ "触发会员任务签到完成回调；命中规则时发放积分 / 优惠券 / 券包并 INSERT user_sign_in_logs。"
							+ "**任何失败都回滚签到记录**。",
			operationId = "h5app.wxapp.sign.weekly.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功两种形态（与 POST /sign 相同）：命中奖励规则 → **只有 {code,msg}，无 data 键**；"
								+ "未命中规则 → **data 为空对象 {}**。**响应中不含周列表数据**。"
								+ "失败同 200：{data:{message,status_code}} —— 400（签到规则 reward_text 配置无效）、"
								+ "422（今日已签到 / 未查询到相关会员信息 / 签到积分·优惠券·券包奖励配置无效 / 下游发奖文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontUserSignRewardedSuccessEnvelopeDoc.class,
									PromotionsFrontUserSignNoRuleSuccessEnvelopeDoc.class,
									PromotionsFrontUserSignParamFailEnvelopeDoc.class,
									PromotionsFrontUserSignBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-rewarded",
											summary = "命中连续签到规则并已发奖（**无 data 键**）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "success-no-rule",
											summary = "签到成功但无对应奖励规则（data 为空对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-already-signed",
											summary = "当日已签到（嵌入 422；本 GET 会写库，重复调用即命中）",
											value = "{\"data\":{\"message\":\"今日已签到\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reward-config",
											summary = "规则 reward_text 配置无效（嵌入 400，事务回滚）",
											value = "{\"data\":{\"message\":\"签到规则 reward_text 配置无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/sign/weekly/list", name = "签到周列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getUserSignWeeklyList(
			@Parameter(hidden = true) HttpServletRequest request, @Parameter(hidden = true) Locale locale) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		boolean matchedRule = userSignFrontSignInService.signIn(companyId, userId, locale);
		return toSignInApiResult(matchedRule);
	}

	private ResponseEntity<ApiResult<Object>> toSignInApiResult(boolean matchedRule) {
		if (!matchedRule) {
			return ResponseEntity.ok(ApiResult.ok(new LinkedHashMap<>()));
		}
		return ResponseEntity.ok(ApiResult.ok(null));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long parseAuthUserIdFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("user_id");
		if (v == null) {
			return 0L;
		}
		try {
			long id = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return id > 0L ? id : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
