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
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawcashGetListParamsDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawcashGetListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWithdrawBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWithdrawSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayDrawCashWithdrawService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.web.DatapassBlockResolver;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 提现", description = "汇付 Adapay 提现记录查询与提现申请")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("adapayDrawCashAdminV1")
@RequestMapping("/api/v1/adapay")
public class AdapayDrawCashController {

	private final AdapayDrawCashWithdrawService adapayDrawCashWithdrawService;

	public AdapayDrawCashController(AdapayDrawCashWithdrawService adapayDrawCashWithdrawService) {
		this.adapayDrawCashWithdrawService = adapayDrawCashWithdrawService;
	}

	@Operation(
			summary = "提现记录",
			description =
					"按 JWT 身份分页查询 adapay_draw_cash 并附提现页配置："
							+ " 数据范围——admin/staff 看 operator_type IN (admin,staff)；distributor 按开户会员"
							+ " adapay_member_id（查无会员报「开户信息不存在」）；其余按 operator_type+operator_id；"
							+ "create_time 降序。"
							+ " 过滤/分页走 query params（JSON 对象字符串，6 键见 AdapayDrawcashGetListParams；"
							+ "非法 JSON 按空对象=全默认）。"
							+ " 余额出站：每次调用经网关请求 AdaPay SettleAccount.balance（settle-outbound-base-url"
							+ " 未配置报「汇付 outbound 地址未配置」；支付配置缺失报「adapay 支付信息未配置」；"
							+ "返回 failed 透传 error_msg 或「汇付接口错误」）；cash_balance=可用余额-限额（分），"
							+ "cash_limit=min(下限配置,可用余额)，非主商户可被按会员覆盖。"
							+ " data 8 键：cash_balance/cash_limit/commission_fee(恒0)/cash_types(恒[D0,D1,T1])/"
							+ "search_options(固定三态下拉)/auto_draw_cash(缺省N)/count/list（行 12 键；"
							+ "succeeded/pending 行 remark 强制空串）。"
							+ " @DataPass：屏蔽态对行 bank_card 脱敏。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。除余额出站查询外无写副作用。",
			operationId = "adapay.drawcash.getList")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 8 键；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（没有账号信息 / 开户信息不存在 / 汇付 outbound 地址未配置 / adapay 支付信息未配置 /"
								+ " 汇付接口错误 / 未入网,开户信息不全 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDrawcashGetListSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条即时提现成功记录）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cash_balance\":900,"
															+ "\"cash_limit\":100,\"commission_fee\":0,"
															+ "\"cash_types\":[\"D0\",\"D1\",\"T1\"],"
															+ "\"search_options\":{\"status\":[{\"label\":\"提现成功\","
															+ "\"value\":\"succeeded\"},{\"label\":\"提现失败\",\"value\":\"failed\"},"
															+ "{\"label\":\"提现中\",\"value\":\"pending\"}]},"
															+ "\"auto_draw_cash\":\"N\",\"count\":1,\"list\":[{\"id\":1,"
															+ "\"create_time\":1700000000,"
															+ "\"order_no\":\"CS_20231127120000123456\",\"cash_type\":\"D0\","
															+ "\"cash_amt\":\"100\",\"status\":\"succeeded\",\"remark\":\"\","
															+ "\"bank_card\":\"622200\",\"user_name\":\"示例科技有限公司\","
															+ "\"adapay_member_id\":\"0\",\"operator_id\":1,"
															+ "\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无提现记录",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cash_balance\":0,"
															+ "\"cash_limit\":0,\"commission_fee\":0,"
															+ "\"cash_types\":[\"D0\",\"D1\",\"T1\"],"
															+ "\"search_options\":{\"status\":[{\"label\":\"提现成功\","
															+ "\"value\":\"succeeded\"},{\"label\":\"提现失败\",\"value\":\"failed\"},"
															+ "{\"label\":\"提现中\",\"value\":\"pending\"}]},"
															+ "\"auto_draw_cash\":\"N\",\"count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-outbound",
											summary = "出站地址未配置（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"汇付 outbound 地址未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "distributor 查无开户会员",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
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
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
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
	@DataPass
	@Activated(routeAlias = "adapay.drawcash.getList")
	@GetMapping(value = "/drawcash/getList", name = "提现记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"过滤/分页 JSON 对象字符串（6 键：page/page_size/order_no/begin_time/end_time/status，"
											+ "语义见 AdapayDrawcashGetListParams）；可选；非法 JSON 按空对象处理",
							example = "{\"page\":1,\"page_size\":20,\"status\":\"succeeded\"}",
							schema = @Schema(implementation = AdapayDrawcashGetListParamsDoc.class))
					@RequestParam(value = "params", required = false) String params) {
		OperatorJwtClaims jwt = readOperatorJwtClaims(request);
		boolean blocked = DatapassBlockResolver.isBlocked(request);
		Map<String, Object> data =
				adapayDrawCashWithdrawService.getList(
						jwt.companyId(),
						jwt.operatorId(),
						jwt.distributorId(),
						jwt.operatorType(),
						params,
						blocked);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "汇付提现申请",
			description =
					"按 JWT 身份发起 AdaPay 提现（DrawCash.create 出站）：双通道——query cash_amt/cash_type"
							+ "（trim 非空白优先）回退 @FlexibleBody 同名键。"
							+ " 校验：金额必填数字 ≥0.01（「请输入提现金额」/「提现金额不低于0.01元的数字」）；"
							+ "类型 D0/D1/T1（「请选择提现类型」）；非主商户须有开户会员（「开户信息不存在」）；"
							+ "冻结额（配置/按会员覆盖；dealer 被禁用或 distributor 无效或主商户身份时归 0）+金额>可用余额"
							+ "报「余额不足」（余额经出站 SettleAccount.balance 查询）。"
							+ " 出站失败透传 error_msg 或「汇付接口错误」。"
							+ " 副作用：写 adapay_draw_cash（order_no=CS_yyyyMMddHHmmss+6位随机，status 取出站态缺省"
							+ " pending，银行卡取进件/结算账户）+ 提现操作日志。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.withdraw",
			requestBody =
					@RequestBody(
							description = "可选 body 通道；仅 cash_amt/cash_type 两键被读取（query 非空白时忽略）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AdapayWithdrawBodyDoc.class),
											examples =
													@ExampleObject(
															name = "withdraw-body",
															value = "{\"cash_amt\":\"1.00\",\"cash_type\":\"D0\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（请输入提现金额 / 请选择提现类型 / 提现金额不低于0.01元的数字 / 余额不足 /"
								+ " 开户信息不存在 / 汇付接口错误 / adapay 支付信息未配置 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayWithdrawSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提现受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "余额不足（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"余额不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-amt",
											summary = "金额低于 0.01",
											value =
													"{\"data\":{\"message\":\"提现金额不低于0.01元的数字\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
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
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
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
	@Activated(routeAlias = "adapay.withdraw")
	@PostMapping(value = "/withdraw", name = "汇付提现申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> withdraw(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "提现金额（元，query 通道）；trim 非空白优先于 body；≥0.01",
							required = true,
							example = "1.00")
					@RequestParam(value = "cash_amt", required = false) String cashAmtParam,
			@Parameter(
							description = "提现类型（query 通道）：D0/D1/T1；trim 非空白优先于 body",
							required = true,
							example = "D0")
					@RequestParam(value = "cash_type", required = false) String cashTypeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		OperatorJwtClaims jwt = readOperatorJwtClaims(request);
		String cashAmt = resolveWithdrawInput(cashAmtParam, body, "cash_amt");
		String cashType = resolveWithdrawInput(cashTypeParam, body, "cash_type");
		adapayDrawCashWithdrawService.withdraw(
				jwt.companyId(),
				jwt.operatorId(),
				jwt.distributorId(),
				jwt.operatorType(),
				cashAmt,
				cashType);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private record OperatorJwtClaims(
			long companyId, long operatorId, Long distributorId, String operatorType) {}

	private static OperatorJwtClaims readOperatorJwtClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long jwtOperatorId = 0L;
		Object operatorIdRaw = jwtMap.get("operator_id");
		if (operatorIdRaw instanceof Number) {
			jwtOperatorId = ((Number) operatorIdRaw).longValue();
		}
		String jwtOperatorType = "";
		Object jwtOpTypeRaw = jwtMap.get("operator_type");
		if (jwtOpTypeRaw != null) {
			jwtOperatorType = String.valueOf(jwtOpTypeRaw);
		}
		Long jwtDistributorId = null;
		Object distRaw = jwtMap.get("distributor_id");
		if (distRaw instanceof Number) {
			jwtDistributorId = ((Number) distRaw).longValue();
		}
		return new OperatorJwtClaims(companyId, jwtOperatorId, jwtDistributorId, jwtOperatorType);
	}

	private static String resolveWithdrawInput(
			String param, Map<String, Object> body, String bodyKey) {
		if (StringUtils.hasText(param != null ? param.trim() : null)) {
			return param.trim();
		}
		if (body == null) {
			return null;
		}
		Object raw = body.get(bodyKey);
		if (raw == null) {
			return null;
		}
		if (raw instanceof String s) {
			return StringUtils.hasText(s) ? s.trim() : null;
		}
		return String.valueOf(raw);
	}
}
