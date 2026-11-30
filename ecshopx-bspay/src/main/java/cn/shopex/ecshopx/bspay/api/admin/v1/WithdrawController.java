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
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBadRequestPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawApplyBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawAuditBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawAuditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawBalanceSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayWithdrawListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.request.WithdrawApplyBody;
import cn.shopex.ecshopx.bspay.api.admin.v1.request.WithdrawAuditBody;
import cn.shopex.ecshopx.bspay.domain.WithdrawApply;
import cn.shopex.ecshopx.bspay.service.WithdrawApplyContext;
import cn.shopex.ecshopx.bspay.service.WithdrawApplyService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.dispatch.WithdrawJobDispatchPublisher;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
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
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱提现（管理端）", description = "斗拱提现余额、申请、记录与审核")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspayWithdrawAdminV1")
@RequestMapping("/api/v1/bspay")
@Slf4j
public class WithdrawController {

	private final WithdrawApplyService withdrawApplyService;
	private final WithdrawJobDispatchPublisher withdrawJobDispatchPublisher;

	public WithdrawController(
			WithdrawApplyService withdrawApplyService,
			WithdrawJobDispatchPublisher withdrawJobDispatchPublisher) {
		this.withdrawApplyService = withdrawApplyService;
		this.withdrawJobDispatchPublisher = withdrawJobDispatchPublisher;
	}

	@Operation(
			summary = "获取提现余额",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。无显式入参。"
							+ " 统计范围：company_id + JWT operator_type（trim）；merchant JWT 的 merchant_id、"
							+ "distributor JWT 的 distributor_id 为**宽松解析**（Boolean true→1、非 0 数字/非\"0\"字符串才生效，"
							+ "非法/缺失按 0 → 不按该 id 过滤，统计该类型全部），与申请提现的强校验不同。"
							+ " data 2 键（分）：available_balance=max(0, bspay_div_fee.div_fee 合计 − 已成功提现(status=4)"
							+ " amount 合计)，**不扣处理中**；pending_balance=处理中提现（status 0/1/3）amount 合计。"
							+ "只读聚合查询（IFNULL(SUM,0)），无副作用。",
			operationId = "bspay.withdraw.balance")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={available_balance,pending_balance}（分）；"
								+ "本方法无业务失败分支（聚合空表按 0）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayWithdrawBalanceSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有分账与处理中申请（可提 900.00 元、处理中 100.00 元）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"available_balance\":90000,"
															+ "\"pending_balance\":10000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无分账/无申请（均为 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"available_balance\":0,"
															+ "\"pending_balance\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.balance】\"}"))),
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
	@Activated(routeAlias = "bspay.withdraw.balance")
	@GetMapping(value = "/withdraw/balance", name = "获取提现余额")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBalance(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) raw;
		Object companyIdRaw = jwt.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		String opType = jwt.get("operator_type") == null ? "" : jwt.get("operator_type").toString().trim();

		long merchantId = 0L;
		if ("merchant".equals(opType) && jwtNumericClaimPresent(jwt.get("merchant_id"))) {
			merchantId = parseOptionalLongLenient(jwt.get("merchant_id"));
		}
		long distributorId = 0L;
		if ("distributor".equals(opType) && jwtNumericClaimPresent(jwt.get("distributor_id"))) {
			distributorId = parseOptionalLongLenient(jwt.get("distributor_id"));
		}

		Map<String, Long> balances =
				withdrawApplyService.getUserBalance(companyId, opType, distributorId, merchantId);
		return ResponseEntity.ok(
				ApiResult.ok(
						Map.of(
								"available_balance",
								balances.get("available_balance"),
								"pending_balance",
								balances.get("pending_balance"))));
	}

	@Operation(
			summary = "申请提现",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）；distributor JWT 须有效 distributor_id、merchant JWT 须有效 merchant_id"
							+ "（缺失/非法分别报「分销商身份信息异常，请重新登录」/「商户身份信息异常，请重新登录」，同样 401 包装）。"
							+ " 双通道：@FlexibleBody DTO 必填（WithdrawApplyBody，3 键；JSON 与表单/同名 query 等价；"
							+ "未知键/类型不匹配导致绑定失败 → HTTP 500；body 缺失报「请求体不能为空」HTTP 200+422）。"
							+ " 校验：amount ≥0.01 元、withdraw_type 仅 T1、invoice_url 须带 host 的 http/https URL。"
							+ " 汇付 id 解析：admin/staff 取支付配置 sys_id；其他类型取最新 APPROVED 进件"
							+ "（operator_type+operator_id 匹配，distributor/merchant 用各自 id）对应用户的 huifu_id，"
							+ "查无报「未找到对应的汇付用户ID」；金额×100 向下取整存分，须 ≤ 有效可提余额"
							+ "（max(0, 分账手续费合计−已成功提现−处理中提现 0/1/3)），否则「可提现余额不足」。"
							+ " 副作用：插入 bspay_withdraw_apply（status=0 待审核，记录 operator=JWT mobile、huifu_id、"
							+ "invoice_file）；无第三方同步调用（打款在审核通过后异步）。"
							+ " 成功 data={apply_id,status:0,amount(分)}。",
			operationId = "bspay.withdraw.apply",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "提现申请字段（3 键均必填；JSON 与表单/同名 query 等价）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayWithdrawApplyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "apply-t1",
															summary = "T1 提现 100.00 元（附发票 URL）",
															value =
																	"{\"amount\":100.00,\"withdraw_type\":\"T1\","
																			+ "\"invoice_url\":\"https://cdn.example.com/invoice/20261128-0001.pdf\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={apply_id,status,amount}；"
								+ "业务失败（BadRequest/ResourceException，DINGO_422）也走 HTTP 200：data.status_code=422，"
								+ "message 如 提现金额必填且必须大于0.01元 / 提现类型必填且只能为T1 /"
								+ " 发票文件URL必填且必须是有效的URL地址 / 未找到对应的汇付用户ID / 可提现余额不足 /"
								+ " 进件用户编号格式无效 / 获取用户进件信息失败 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayWithdrawApplySuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "申请创建成功（100.00 元 → 10000 分，待审核）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"apply_id\":1,\"status\":0,"
															+ "\"amount\":10000}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "超出有效可提余额（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"可提现余额不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-amount",
											summary = "金额校验失败",
											value = "{\"data\":{\"message\":\"提现金额必填且必须大于0.01元\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"HttpMessageNotReadableException → ApiResult.fail(400, \"请求体格式错误\")"
								+ "（NON_NULL，data 省略）；FlexibleBody DTO 绑定异常不走本形态（见 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-body",
												summary = "请求体不可读",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法/分销商/商户身份 id 异常"
								+ "经 unauthorized=true 统一包装为「Unable to authenticate user.」+ code=401001"
								+ "（原文案「未登录」「分销商身份信息异常，请重新登录」等不透出）。",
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
											summary = "控制器未登录/身份 id 异常（GlobalExceptionHandler 包装）",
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.apply】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 DTO 绑定失败（未知键/类型不匹配，JsonProcessingException/IllegalArgumentException 无专用处理器）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.withdraw.apply")
	@PostMapping(value = "/withdraw/apply", name = "申请提现")
	public ResponseEntity<ApiResult<Map<String, Object>>> apply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody WithdrawApplyBody body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) raw;
		Object companyIdRaw = jwt.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		String opType = jwt.get("operator_type") == null ? "" : jwt.get("operator_type").toString().trim();

		long opId = 0L;
		Object opIdRaw = jwt.get("operator_id");
		if (opIdRaw instanceof Number n) {
			opId = n.longValue();
		} else if (opIdRaw instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					opId = Long.parseLong(t);
				} catch (NumberFormatException e) {
					opId = 0L;
				}
			}
		}

		String mobile = jwt.get("mobile") == null ? "" : jwt.get("mobile").toString();

		long merchantId = 0L;
		long distributorId = 0L;
		if ("distributor".equals(opType)) {
			distributorId = parseRequiredPositiveLong(jwt.get("distributor_id"), "分销商身份信息异常，请重新登录");
		} else if ("merchant".equals(opType)) {
			merchantId = parseRequiredPositiveLong(jwt.get("merchant_id"), "商户身份信息异常，请重新登录");
		}

		var ctx = new WithdrawApplyContext(
				companyId, opType, opId, mobile, merchantId, distributorId,
				body.getAmount(), body.getWithdrawType(), body.getInvoiceUrl());
		WithdrawApply saved = withdrawApplyService.applyWithdraw(ctx);
		return ResponseEntity.ok(
				ApiResult.ok(Map.of("apply_id", saved.getId(), "status", saved.getStatus(), "amount", saved.getAmount())));
	}

	private static boolean jwtNumericClaimPresent(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Boolean b) {
			return b.booleanValue();
		}
		if (raw instanceof Number n) {
			return n.longValue() != 0L;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			return !t.isEmpty() && !"0".equals(t);
		}
		return false;
	}

	private static long parseOptionalLongLenient(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					return Long.parseLong(t);
				} catch (NumberFormatException e) {
					return 0L;
				}
			}
		}
		return 0L;
	}

	private static long parseRequiredPositiveLong(Object raw, String unauthorizedMessage) {
		long v = 0L;
		if (raw instanceof Number n) {
			v = n.longValue();
		} else if (raw instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					v = Long.parseLong(t);
				} catch (NumberFormatException e) {
					v = 0L;
				}
			}
		}
		if (v <= 0L) {
			throw new UnauthorizedException(unauthorizedMessage);
		}
		return v;
	}

	@Operation(
			summary = "获取提现记录列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。过滤/分页参数从 request 读取（方法签名无 @RequestParam）："
							+ "page 缺省 1（出现则须 ≥1 整数，否则「页码必须为大于等于1的整数」）；"
							+ "pageSize **必填** 1–50 整数（缺失/非法报「每页数量为1-50的整数」）；"
							+ "status 整数精确（空/非数字报「状态必须为整数」）；type 缺省 list，仅 list/audit"
							+ "（否则「列表类型只能是list或audit」）；time_start/time_end created 区间"
							+ "（**列表模式严格解析**：@Unix秒 或日期表达式 yyyy-MM-dd[ HH:mm[:ss]]/yyyy/MM/dd、"
							+ "关键字 now/today/yesterday、相对偏移 -7 days；纯数字（无 @）/空/非法报「时间参数格式错误」）。"
							+ "以上 BadRequest 均 HTTP 200+422（类注解 DINGO_422，与导出接口的 400 不同）。"
							+ " JWT 收束（operator_type 忽略大小写）：type=list 时 admin/staff→operator_id、"
							+ "distributor→distributor_id（≤0 报「分销商身份信息异常，请重新登录」）、"
							+ "merchant→merchant_id（≤0 报「商户身份信息异常，请重新登录」）、其他报「无效的操作者类型」；"
							+ "type=audit 时仅 admin/staff（否则「只有超级管理员和员工可以审核提现申请」HTTP 200+403），"
							+ "公司维度全量。"
							+ " data={list:[行 24 键（22 实体键 + distributor_name/merchant_name 派生；自营名仅"
							+ " admin/staff 可见，查无「平台自营」）],total_count}；created 倒序；无匹配 {list:[],total_count:0}。"
							+ "只读无副作用。",
			operationId = "bspay.withdraw.lists",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省 1；出现则须 ≥1 整数，空/非法/＜1 报「页码必须为大于等于1的整数」）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = true,
						description = "每页条数（必填，1–50 整数；缺失/空/非法报「每页数量为1-50的整数」）", example = "20"),
				@Parameter(name = "status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "提现状态（整数精确：0 审核中 1 审核通过 2 已拒绝 3 处理中 4 处理成功 5 处理失败）", example = "0"),
				@Parameter(name = "type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "列表类型（缺省 list：按 JWT 身份收束；audit：公司维度全量，仅 admin/staff）", example = "list"),
				@Parameter(name = "time_start", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间下界（@Unix秒 或日期表达式/关键字/相对偏移；纯数字/空/非法报「时间参数格式错误」）",
						example = "@1700000000"),
				@Parameter(name = "time_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（解析规则同 time_start，严格报错）", example = "2026-11-28")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,total_count}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（分页/状态/type/时间参数校验、身份 id 异常、"
								+ "无效的操作者类型）或 403（audit 模式非 admin/staff）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayWithdrawListSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条待审核申请（行 24 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,"
															+ "\"company_id\":1,\"merchant_id\":0,\"distributor_id\":0,"
															+ "\"operator_type\":\"admin\",\"operator_id\":1,"
															+ "\"operator\":\"13800138000\",\"huifu_id\":\"6666000123456789\","
															+ "\"amount\":10000,\"withdraw_type\":\"T1\","
															+ "\"invoice_file\":\"https://cdn.example.com/invoice/20261128-0001.pdf\","
															+ "\"status\":0,\"audit_time\":null,\"auditor\":\"\","
															+ "\"auditor_operator_id\":null,\"audit_remark\":null,"
															+ "\"hf_seq_id\":\"\",\"req_seq_id\":\"\",\"request_time\":null,"
															+ "\"failure_reason\":null,\"created\":1700000000,"
															+ "\"updated\":1700000000,\"distributor_name\":\"平台自营\","
															+ "\"merchant_name\":\"\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"每页数量为1-50的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间传纯数字（列表模式严格拒绝）",
											value = "{\"data\":{\"message\":\"时间参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-audit-scope",
											summary = "audit 模式非 admin/staff（HTTP 仍 200，data.status_code=403）",
											value =
													"{\"data\":{\"message\":\"只有超级管理员和员工可以审核提现申请\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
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
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.lists】\"}"))),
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
	@Activated(routeAlias = "bspay.withdraw.lists")
	@GetMapping(value = "/withdraw/lists", name = "获取提现记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) raw;
		Object companyIdRaw = jwt.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		long jwtOperatorId = 0L;
		Object opIdRaw = jwt.get("operator_id");
		if (opIdRaw instanceof Number n) {
			jwtOperatorId = n.longValue();
		} else if (opIdRaw instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					jwtOperatorId = Long.parseLong(t);
				} catch (NumberFormatException e) {
					jwtOperatorId = 0L;
				}
			}
		}

		int page = parseWithdrawListPage(request.getParameter("page"));
		int pageSize = parseWithdrawListPageSize(request.getParameter("pageSize"));

		Map<String, Object> data =
				withdrawApplyService.lists(companyId, jwtOperatorId, jwt, request, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseWithdrawListPage(String pageRaw) {
		if (pageRaw == null) {
			return 1;
		}
		String t = pageRaw.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("页码必须为大于等于1的整数");
		}
		int page;
		try {
			page = Integer.parseInt(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("页码必须为大于等于1的整数");
		}
		if (page < 1) {
			throw new BadRequestException("页码必须为大于等于1的整数");
		}
		return page;
	}

	private static void validateWithdrawAuditBody(WithdrawAuditBody body) {
		Long applyId = body.getApplyId();
		if (applyId == null || applyId <= 0L) {
			throw new BadRequestException("申请ID必填且必须为整数");
		}
		String action = body.getAction();
		if (action == null) {
			throw new BadRequestException("审核操作必填且只能为approve或reject");
		}
		String trimmed = action.trim();
		if (trimmed.isEmpty() || (!"approve".equals(trimmed) && !"reject".equals(trimmed))) {
			throw new BadRequestException("审核操作必填且只能为approve或reject");
		}
		String remark = body.getRemark();
		if (remark != null && remark.length() > 500) {
			throw new BadRequestException("审核备注不能超过500个字符");
		}
	}

	private static int parseWithdrawListPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null) {
			throw new BadRequestException("每页数量为1-50的整数");
		}
		String t = pageSizeRaw.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("每页数量为1-50的整数");
		}
		int ps;
		try {
			ps = Integer.parseInt(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("每页数量为1-50的整数");
		}
		if (ps < 1 || ps > 50) {
			throw new BadRequestException("每页数量为1-50的整数");
		}
		return ps;
	}

	@Operation(
			summary = "审核提现申请",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）；**仅 operator_type=admin 可审核**（其他类型报"
							+ "「只有管理员可以审核提现申请」HTTP 200 + data.status_code=403）；跨公司申请报"
							+ "「无权操作该提现申请」（同 200+403）。"
							+ " 双通道：@FlexibleBody DTO 必填（WithdrawAuditBody，3 键；JSON 与表单/同名 query 等价；"
							+ "未知键/类型不匹配 → HTTP 500；body 缺失报「请求体不能为空」HTTP 200+422）。"
							+ " 校验：apply_id >0；action trim 后仅 approve/reject；remark ≤500 字符。"
							+ "仅 status=0 待审核可审（否则「该申请已审核，不能重复审核」）。"
							+ " 副作用（@Transactional）：更新 bspay_withdraw_apply（approve→status=1 / reject→2，"
							+ "audit_time/auditor=JWT mobile/auditor_operator_id/audit_remark/updated）；"
							+ "approve 成功后经 DispatchFacade 入队异步任务 WITHDRAW_JOB"
							+ "（job:93:BsPayBundle\\Jobs\\WithdrawJob，ASYNC，Redis default 队列，平台默认重试）执行汇付打款。"
							+ " 成功 data={status:true,data:{id,amount(分),status,audit_time(秒),auditor,audit_remark}}。",
			operationId = "bspay.withdraw.audit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "审核字段（apply_id/action 必填，remark 可选 ≤500 字符；JSON 与表单/同名 query 等价）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayWithdrawAuditBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve",
														summary = "通过并触发异步打款",
														value =
																"{\"apply_id\":1,\"action\":\"approve\",\"remark\":\"资料齐全，通过\"}"),
												@ExampleObject(
														name = "reject",
														summary = "驳回（remark 可缺省）",
														value = "{\"apply_id\":1,\"action\":\"reject\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true,data:{6 键摘要}}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（申请ID必填且必须为整数 /"
								+ " 审核操作必填且只能为approve或reject / 审核备注不能超过500个字符 / 提现申请记录不存在 /"
								+ " 该申请已审核，不能重复审核 / 未查询到更新数据 / 请求体不能为空）"
								+ "或 403（只有管理员可以审核提现申请 / 无权操作该提现申请）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayWithdrawAuditSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-approve",
											summary = "审核通过（status=1，已入队异步打款）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,"
															+ "\"data\":{\"id\":1,\"amount\":10000,\"status\":1,"
															+ "\"audit_time\":1700000000,\"auditor\":\"13800138000\","
															+ "\"audit_remark\":\"资料齐全，通过\"}}}"),
									@ExampleObject(
											name = "success-reject",
											summary = "审核驳回（status=2，不入队）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,"
															+ "\"data\":{\"id\":1,\"amount\":10000,\"status\":2,"
															+ "\"audit_time\":1700000000,\"auditor\":\"13800138000\","
															+ "\"audit_remark\":\"发票不清晰\"}}}"),
									@ExampleObject(
											name = "fail-not-admin",
											summary = "非管理员审核（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"只有管理员可以审核提现申请\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "重复审核（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"该申请已审核，不能重复审核\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"HttpMessageNotReadableException → ApiResult.fail(400, \"请求体格式错误\")"
								+ "（NON_NULL，data 省略）；FlexibleBody DTO 绑定异常不走本形态（见 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-body",
												summary = "请求体不可读",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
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
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.audit】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 DTO 绑定失败（未知键/类型不匹配）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.withdraw.audit")
	@PostMapping(value = "/withdraw/audit", name = "审核提现申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> audit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody WithdrawAuditBody body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) raw;

		Object companyIdRaw = jwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String auditor = jwt.get("mobile") == null ? "" : jwt.get("mobile").toString();

		long auditorOperatorId = 0L;
		Object opIdRaw = jwt.get("operator_id");
		if (opIdRaw instanceof Number n) {
			auditorOperatorId = n.longValue();
		} else if (opIdRaw instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				try {
					auditorOperatorId = Long.parseLong(t);
				} catch (NumberFormatException e) {
					auditorOperatorId = 0L;
				}
			}
		}

		String operatorTypeRaw =
				jwt.get("operator_type") == null ? "" : jwt.get("operator_type").toString().trim();

		validateWithdrawAuditBody(body);
		String actionTrimmed = body.getAction().trim();
		String remark = body.getRemark() == null ? "" : body.getRemark();

		Map<String, Object> row =
				withdrawApplyService.auditWithdraw(
						body.getApplyId(),
						companyId,
						actionTrimmed,
						auditor,
						auditorOperatorId,
						remark,
						operatorTypeRaw);

		if ("approve".equals(actionTrimmed) && row != null && !row.isEmpty()) {
			withdrawJobDispatchPublisher.enqueueWithdrawJob(body.getApplyId(), companyId);
			log.info(
					"提现申请审核::approve，已通过异步任务总线入队 apply_id:{} company_id:{}",
					body.getApplyId(),
					companyId);
		}

		LinkedHashMap<String, Object> inner = new LinkedHashMap<>();
		inner.put("id", row.get("id"));
		inner.put("amount", row.get("amount"));
		inner.put("status", row.get("status"));
		inner.put("audit_time", row.get("audit_time"));
		inner.put("auditor", row.get("auditor"));
		inner.put("audit_remark", row.get("audit_remark"));

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE, "data", inner)));
	}

	@Operation(
			summary = "汇付取现接口",
			description =
					"鉴权面 admin：AdminAuth 拦截器（方法体不读取 JWT、无任何入参）。"
							+ "**空实现占位接口**：直接返回 HTTP 200 空响应体（ResponseEntity<Void>，无 ApiResult 包装、"
							+ "无 Content-Type JSON 内容）。实际汇付打款由审核通过后的异步任务 WithdrawJob 执行，"
							+ "本路由不触发任何业务逻辑。无副作用。",
			operationId = "bspay.withdraw.huifu")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，响应体为空（无 JSON 内容）。",
				content = @Content),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（拦截器阶段）：401 Dingo 信封（方法体无 JWT 校验，unauthorized=true 包装形态不会出现）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.huifu】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（理论形态）：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.withdraw.huifu")
	@PostMapping(value = "/withdraw/huifu", name = "汇付取现接口")
	public ResponseEntity<Void> huifuWithdraw() {
		return ResponseEntity.ok().build();
	}
}
