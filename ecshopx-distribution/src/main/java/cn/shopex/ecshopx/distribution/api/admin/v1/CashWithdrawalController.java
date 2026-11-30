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

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalListCoreService;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalListRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalPayinfoRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalProcessRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalProcessService;
import cn.shopex.ecshopx.common.port.MerchantPaymentTradeQueryPort;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalPayinfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalPayinfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalProcessActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalProcessBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalProcessSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCashWithdrawalUnauthorizedPlainEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-分销佣金提现", description = "佣金提现列表、处理与支付信息（distribution cash_withdrawal）")
@RestController("distributionAdminV1CashWithdrawal")
@RequestMapping("/api/v1")
public class CashWithdrawalController {

	private static final String CASH_WITHDRAWAL_PAGE_ERROR = "分页参数错误";
	private static final String CASH_WITHDRAWAL_PAGESIZE_ERROR = "每页最多查询50条数据";

	private final CashWithdrawalListRequestGate cashWithdrawalListRequestGate;
	private final CashWithdrawalListCoreService cashWithdrawalListCoreService;
	private final CashWithdrawalPayinfoRequestGate cashWithdrawalPayinfoRequestGate;
	private final MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService;
	private final CashWithdrawalProcessRequestGate cashWithdrawalProcessRequestGate;
	private final CashWithdrawalProcessService cashWithdrawalProcessService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public CashWithdrawalController(
			CashWithdrawalListRequestGate cashWithdrawalListRequestGate,
			CashWithdrawalListCoreService cashWithdrawalListCoreService,
			CashWithdrawalPayinfoRequestGate cashWithdrawalPayinfoRequestGate,
			MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService,
			CashWithdrawalProcessRequestGate cashWithdrawalProcessRequestGate,
			CashWithdrawalProcessService cashWithdrawalProcessService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.cashWithdrawalListRequestGate = cashWithdrawalListRequestGate;
		this.cashWithdrawalListCoreService = cashWithdrawalListCoreService;
		this.cashWithdrawalPayinfoRequestGate = cashWithdrawalPayinfoRequestGate;
		this.merchantPaymentTradeQueryService = merchantPaymentTradeQueryService;
		this.cashWithdrawalProcessRequestGate = cashWithdrawalProcessRequestGate;
		this.cashWithdrawalProcessService = cashWithdrawalProcessService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取佣金提现列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "source=salesperson_workwechat 免路由校验；source=salesperson 免公司激活校验。"
							+ "company_id 缺失/≤0 → 200 嵌入 403「未激活」；路由权限失败 → 403/422 嵌入；公司未激活/禁用 → 403 嵌入。"
							+ "page/pageSize **业务必填**（Integer；page ≥1，pageSize 1..50；缺失/越界 → 控制器捕获返回 200 {data:{message:分页参数错误/每页最多查询50条数据,status_code:422}}）；"
							+ "非数值 → 真实 400 参数类型错误。mobile eq 过滤；status 存在且非空白时 eq 过滤；distributor_id 缺省 \"0\"（>0 eq 过滤，merchant 按名下门店集合）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list（行恒 16 键，含 alipay_name/alipay_account 回填）+ total_count（Integer，created 倒序）。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(distribution.cash_withdrawal.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.cash_withdrawal.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（行 16 键）+ total_count（Integer）。"
								+ "失败也走 HTTP 200：data.status_code=422（分页参数错误 / 每页最多查询50条数据 /"
								+ " 帐号没有绑定角色，请联系管理员添加）/ 403（未激活・未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCashWithdrawalListSuccessEnvelopeDoc.class,
													DistributionCashWithdrawalListActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 16 键 + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":\"1\",\"distributor_name\":\"张三\",\"open_id\":null,"
															+ "\"user_id\":\"1\",\"distributor_mobile\":\"13800000000\",\"money\":10000,"
															+ "\"status\":\"apply\",\"remarks\":null,\"wxa_appid\":null,\"shop_id\":0,"
															+ "\"created\":1700000000,\"updated\":1700086400,"
															+ "\"alipay_name\":\"\",\"alipay_account\":\"\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-pagination",
											summary = "分页参数错误（嵌入 422，控制器捕获）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.cash_withdrawal.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（平铺 ApiResult，NON_NULL data 省略）：page/pageSize 非数值（Integer 类型不匹配）→"
								+ " {code:400,msg:参数类型错误: 参数名}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distribution.cash_withdrawal.list")
	@GetMapping(value = "/distribution/cash_withdrawals", name = "获取佣金提现列表")
	public ResponseEntity<?> getCashWithdrawalList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（Integer，**业务必填**；≥1；缺失/越界 → 嵌入 422 分页参数错误；非数值 → 真实 400）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer"))
			@RequestParam(value = "page", required = false) Integer page,
			@Parameter(
					description = "每页条数（Integer，**业务必填**；1..50；缺失/越界 → 嵌入 422 每页最多查询50条数据；非数值 → 真实 400）",
					required = true,
					example = "20",
					schema = @Schema(type = "integer"))
			@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "分销员手机号（可选；eq 过滤）", schema = @Schema(type = "string"))
			@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(
					description = "状态（可选；存在且非空白时 eq 过滤：apply/process/success/reject/cancel）",
					schema = @Schema(type = "string"))
			@RequestParam(value = "status", required = false) String status,
			@Parameter(
					description = "分销员 id（可选；缺省 \"0\"；>0 eq 过滤；merchant 按名下门店集合）",
					example = "0",
					schema = @Schema(type = "string"))
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorId) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (page != null) {
			merged.put("page", page);
		}
		if (pageSize != null) {
			merged.put("pageSize", pageSize);
		}
		if (StringUtils.hasText(mobile)) {
			merged.put("mobile", mobile);
		}
		if (request.getParameterMap().containsKey("status")) {
			merged.put("status", status);
			merged.put("statusQueryPresent", Boolean.TRUE);
		} else {
			merged.put("statusQueryPresent", Boolean.FALSE);
		}
		merged.put("distributor_id", distributorId);
		try {
			Map<String, Object> user = cashWithdrawalListRequestGate.validateBeforeList(request, merged);
			Map<String, Object> data = cashWithdrawalListCoreService.buildList(user, merged);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			String msg = ex.getMessage();
			if (CASH_WITHDRAWAL_PAGE_ERROR.equals(msg) || CASH_WITHDRAWAL_PAGESIZE_ERROR.equals(msg)) {
				LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
				payload.put("message", msg);
				payload.put("status_code", 422);
				LinkedHashMap<String, Object> root = new LinkedHashMap<>();
				root.put("data", payload);
				return ResponseEntity.ok(root);
			}
			throw ex;
		}
	}

	@Operation(
			summary = "处理佣金提现申请",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**方法级 @DingoResponse unauthorized 缺省 false（覆盖类级 true）** → 控制器 JWT 属性非 Map → 真实 401 **平铺** {code:401,msg:未登录}。"
							+ "source=salesperson_workwechat 免路由校验；source=salesperson 免公司激活校验。"
							+ "company_id 缺失/≤0 → 200 嵌入 403「未激活」；路由权限失败 → 403 嵌入「您没有此操作的权限」/ 422 嵌入「帐号没有绑定角色」；"
							+ "公司未激活/禁用 → 403 嵌入。"
							+ "路径 id 须整数（否则嵌入 422 处理的佣金提现申请不存在）；process_type/remarks **query 优先、body 回退**；"
							+ "process_type 必填（argee/reject/success；空/非法 → 嵌入 422 参数错误）；remarks 可选。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：argee → 微信商家付款并置 success；reject/success → 置状态+备注；申请不存在/状态非 apply → 嵌入 422；"
							+ "操作日志写库（失败 → 500）。badRequest=DINGO_400（本流程无 BadRequest，失败均嵌入 422/403）。"
							+ "@Activated(distribution.cash_withdrawal.process) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.cash_withdrawal.process",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionCashWithdrawalProcessBodyDoc.class),
											examples =
													@ExampleObject(
															name = "process",
															summary = "处理提现（process_type 必填，query 优先）",
															value = "{\"process_type\":\"argee\",\"remarks\":\"审核通过\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（处理的佣金提现申请不存在 / 参数错误 /"
								+ " 当前佣金提现正在处理或已完成 / 付款成功，服务器异常，请通过异常处理重试 / 系统错误，请稍后再试 / 微信错误文案 /"
								+ " 帐号没有绑定角色，请联系管理员添加）/ 403（未激活・未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCashWithdrawalProcessSuccessEnvelopeDoc.class,
													DistributionCashWithdrawalProcessActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "处理成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "申请不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"处理的佣金提现申请不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-process-type",
											summary = "process_type 空/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.cash_withdrawal.process】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（方法级 unauthorized=false）→ 平铺 {code:401,msg:未登录}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DistributionCashWithdrawalUnauthorizedPlainEnvelopeDoc.class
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
											summary = "控制器 JWT 属性非 Map（平铺 401）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id/merchant_id 非数值（NumberFormatException）/操作日志写库失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400)
	@Activated(routeAlias = "distribution.cash_withdrawal.process")
	@PutMapping(value = "/distribution/cash_withdrawal/{id}", name = "处理佣金提现申请")
	public ResponseEntity<?> processCashWithdrawal(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "佣金提现申请 id（String；Long.parseLong，非整数 → 嵌入 422 处理的佣金提现申请不存在）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("id") String id,
			@Parameter(
					description = "处理类型（query 优先、body 回退；**必填**；argee/reject/success；空/非法 → 嵌入 422 参数错误）",
					required = true,
					example = "argee",
					schema = @Schema(type = "string", allowableValues = {"argee", "reject", "success"}))
			@RequestParam(value = "process_type", required = false) String processTypeQuery,
			@Parameter(
					description = "备注（query 优先、body 回退；可选；reject/success 时 trim 存储）",
					example = "审核通过",
					schema = @Schema(type = "string"))
			@RequestParam(value = "remarks", required = false) String remarksQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		final long cashWithdrawalId;
		try {
			cashWithdrawalId = Long.parseLong(id.trim());
		} catch (Exception e) {
			throw new ResourceException("处理的佣金提现申请不存在");
		}

		String resolvedProcessType = null;
		if (StringUtils.hasText(processTypeQuery)) {
			resolvedProcessType = processTypeQuery.trim();
		} else if (body != null && body.get("process_type") != null) {
			resolvedProcessType = body.get("process_type").toString().trim();
		}
		if (!StringUtils.hasText(resolvedProcessType)) {
			throw new ResourceException("参数错误");
		}

		String resolvedRemarks = remarksQuery;
		if (!StringUtils.hasText(resolvedRemarks) && body != null && body.containsKey("remarks")) {
			Object r = body.get("remarks");
			resolvedRemarks = r == null ? null : r.toString();
		}

		Map<String, Object> user = cashWithdrawalProcessRequestGate.validateBeforeProcess(request);
		Object companyIdObj = user.get("company_id");
		long companyId = toLongCompany(companyIdObj);

		String clientIp = clientIpForWithdrawal(request);
		boolean status = cashWithdrawalProcessService.process(user, cashWithdrawalId, resolvedProcessType, resolvedRemarks, clientIp);

		long operatorId = toLongCompany(user.get("operator_id"));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("id", cashWithdrawalId);
		logParams.put("process_type", resolvedProcessType);
		logParams.put("remarks", resolvedRemarks);

		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distribution/cash_withdrawal/" + cashWithdrawalId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "处理佣金提现申请");
		logCtx.put("log_type", "operator");
		Object merchantId = user.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "获取佣金提现支付信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "source=salesperson_workwechat 免路由校验；source=salesperson 免公司激活校验。"
							+ "company_id 缺失/≤0 → 200 嵌入 403「未激活」；路由权限失败 → 403/422 嵌入；公司未激活/禁用 → 403 嵌入；"
							+ "operator_type=distributor 无授权店铺 → 422「权限信息有误」/ 越权 → 403「您没有权限管理此店铺」。"
							+ "路径 cash_withdrawal_id：trim 后非空即可（**不校验整数**，空/空白 → BadRequestException「参数错误」经类级 badRequest=DINGO_422 → HTTP 200+422），"
							+ "作为 rel_scene_id 字符串匹配 orders_merchant_trade（company_id + rel_scene_name=rebate_cash_withdrawal）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list（行恒 32 键）+ total_count（Integer）；"
							+ "create_time 倒序，**固定取第 1 页 100 条**（无分页入参；total_count 为全量计数）；查无返回 {list:[],total_count:0}。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET；跨 bundle 端口 MerchantPaymentTradeQueryPort → orders 实现）。"
							+ "@Activated(front.wxapp.cashWithdrawal.payinfo) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.cash_withdrawal.payinfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（行 32 键见"
								+ " DistributionCashWithdrawalPayinfoRow）+ total_count（Integer）。"
								+ "失败也走 HTTP 200：data.status_code=422（参数错误 / 帐号没有绑定角色，请联系管理员添加 / 权限信息有误 /"
								+ " 公司未激活 ResourceException 文案）/ 403（未激活・未激活或者被禁止登入・您没有此操作的权限・您没有权限管理此店铺）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCashWithdrawalPayinfoSuccessEnvelopeDoc.class,
													DistributionCashWithdrawalPayinfoActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条付款成功交易（行 32 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"merchant_trade_id\":\"mt1\",\"company_id\":1,"
															+ "\"rel_scene_id\":\"1\",\"rel_scene_name\":\"rebate_cash_withdrawal\","
															+ "\"mch_appid\":null,\"mchid\":null,\"payment_action\":\"WECHAT\","
															+ "\"check_name\":\"NO_CHECK\",\"mobile\":null,\"re_user_name\":\"张三\","
															+ "\"user_id\":5,\"open_id\":\"oX1234567890\",\"amount\":100,"
															+ "\"payment_desc\":\"佣金提现\",\"spbill_create_ip\":\"127.0.0.1\","
															+ "\"status\":\"SUCCESS\",\"payment_no\":null,\"payment_time\":null,"
															+ "\"error_code\":null,\"error_desc\":null,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"cur_pay_fee\":\"100\",\"cur_fee_symbol\":\"￥\","
															+ "\"cur_fee_rate\":1.0,\"cur_fee_type\":\"CNY\",\"fee_type\":\"CNY\","
															+ "\"hf_order_id\":null,\"hf_order_date\":null,\"hf_cash_type\":null,"
															+ "\"user_cust_id\":null,\"bind_card_id\":null}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配交易（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "cash_withdrawal_id 空/空白（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【front.wxapp.cashWithdrawal.payinfo】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "front.wxapp.cashWithdrawal.payinfo")
	@GetMapping(value = "/distributor/cash_withdrawal/payinfo/{cash_withdrawal_id}", name = "获取佣金提现支付信息")
	public ResponseEntity<?> getMerchantTradeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "cash_withdrawal_id",
							required = true,
							description = "提现申请 id（字符串，trim 后非空即可，不校验整数；作为 rel_scene_id 匹配商户支付交易）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("cash_withdrawal_id") String cashWithdrawalId) {
		if (cashWithdrawalId == null || !StringUtils.hasText(cashWithdrawalId.trim())) {
			throw new BadRequestException("参数错误");
		}
		String relSceneId = cashWithdrawalId.trim();
		Map<String, Object> merged = new LinkedHashMap<>();
		Map<String, Object> user = cashWithdrawalPayinfoRequestGate.validateBeforePayinfo(request, merged);
		long companyId = toLongCompany(user.get("company_id"));
		int totalCount = merchantPaymentTradeQueryService.countByRebateCashWithdrawal(companyId, relSceneId);
		List<Map<String, Object>> list =
				merchantPaymentTradeQueryService.listByRebateCashWithdrawal(companyId, relSceneId, 1, 100);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		data.put("total_count", totalCount);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long toLongCompany(Object o) {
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

	private static String clientIpForWithdrawal(HttpServletRequest request) {
		String ip = clientIp(request);
		return StringUtils.hasText(ip) ? ip : "127.0.0.1";
	}
}
