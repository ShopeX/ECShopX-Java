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

package cn.shopex.ecshopx.popularize.api.admin.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.crypto.SensitiveFieldEncryptor;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.port.MerchantPaymentTradeQueryPort;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.members.domain.Members;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageCountActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageCountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageLogsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageLogsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeBrokerageLogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalPayInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalPayInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalPayInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalProcessActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalProcessBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalProcessBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalProcessForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeCashWithdrawalProcessSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageLogsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageLogsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageLogsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountExportEmptyApiResultDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountExportEmptyBareDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeTaskBrokerageCountExportFileDoc;
import cn.shopex.ecshopx.popularize.service.PopularizeBrokerageCountReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeBrokerageListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalProcessParamSupport;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalProcessRequestGate;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalProcessService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageCountExportService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageCountListQueryService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageLogsListReadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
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

@AdminAuth
@ShopLog
@Tag(name = "管理端-推广佣金", description = "佣金统计/记录/提现列表/提现处理（popularize brokerage）")
@RestController("popularizeBrokerageAdminV1")
@RequestMapping("/api/v1")
public class BrokerageController {

	private final PopularizeCashWithdrawalProcessRequestGate popularizeCashWithdrawalProcessRequestGate;
	private final PopularizeCashWithdrawalProcessService popularizeCashWithdrawalProcessService;
	private final PopularizeBrokerageCountReadService popularizeBrokerageCountReadService;
	private final PopularizeBrokerageListReadService popularizeBrokerageListReadService;
	private final PopularizeCashWithdrawalListReadService popularizeCashWithdrawalListReadService;
	private final MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService;
	private final PopularizeTaskBrokerageCountExportService popularizeTaskBrokerageCountExportService;
	private final PopularizeTaskBrokerageCountListQueryService popularizeTaskBrokerageCountListQueryService;
	private final PopularizeTaskBrokerageLogsListReadService popularizeTaskBrokerageLogsListReadService;
	private final SensitiveFieldEncryptor sensitiveFieldEncryptor;
	private final MembersMapper membersMapper;

	public BrokerageController(
			PopularizeCashWithdrawalProcessRequestGate popularizeCashWithdrawalProcessRequestGate,
			PopularizeCashWithdrawalProcessService popularizeCashWithdrawalProcessService,
			PopularizeBrokerageCountReadService popularizeBrokerageCountReadService,
			PopularizeBrokerageListReadService popularizeBrokerageListReadService,
			PopularizeCashWithdrawalListReadService popularizeCashWithdrawalListReadService,
				MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService,
			PopularizeTaskBrokerageCountExportService popularizeTaskBrokerageCountExportService,
			PopularizeTaskBrokerageCountListQueryService popularizeTaskBrokerageCountListQueryService,
			PopularizeTaskBrokerageLogsListReadService popularizeTaskBrokerageLogsListReadService,
			SensitiveFieldEncryptor sensitiveFieldEncryptor,
			MembersMapper membersMapper) {
		this.popularizeCashWithdrawalProcessRequestGate = popularizeCashWithdrawalProcessRequestGate;
		this.popularizeCashWithdrawalProcessService = popularizeCashWithdrawalProcessService;
		this.popularizeBrokerageCountReadService = popularizeBrokerageCountReadService;
		this.popularizeBrokerageListReadService = popularizeBrokerageListReadService;
		this.popularizeCashWithdrawalListReadService = popularizeCashWithdrawalListReadService;
		this.merchantPaymentTradeQueryService = merchantPaymentTradeQueryService;
		this.popularizeTaskBrokerageCountExportService = popularizeTaskBrokerageCountExportService;
		this.popularizeTaskBrokerageCountListQueryService = popularizeTaskBrokerageCountListQueryService;
		this.popularizeTaskBrokerageLogsListReadService = popularizeTaskBrokerageLogsListReadService;
		this.sensitiveFieldEncryptor = sensitiveFieldEncryptor;
		this.membersMapper = membersMapper;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "处理推广员佣金提现申请",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 前置门禁（JWT 属性缺失 → Unauthorized 401；company_id 缺失/空白/非数字 → Forbidden「未激活」、"
							+ "公司激活校验失败 → Forbidden「未激活或者被禁止登入」→ **HTTP 200 嵌入 403**）。"
							+ "入参：path cash_withdrawal_id（parseLong 失败 → 422「处理的佣金提现申请不存在」）"
							+ "+ process_type/remarks 双通道（**query 非空白优先于 body**）："
							+ "process_type **必填**（缺失/空白/非 argee〔原文拼写〕・reject → Resource「参数错误」）；remarks 可选（仅 reject 非空白 trim 写库）。"
							+ "申请须 status=apply（查无 →「处理的佣金提现申请不存在」；否则「当前佣金提现正在处理或已完成」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：argee——置 process → 渠道打款（wechat 商家转账/hfpay 汇付/bankcard 银行卡/其他直接 SUCCESS）→ "
							+ "SUCCESS 事务置 success + 统计（异常「付款成功，服务器异常，请通过异常处理重试」）；PROCESS 保持；"
							+ "失败回退 apply + 渠道错误文案；reject——事务置 reject + remarks + 统计（异常「系统错误，请稍后再试」）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "**Resource 失败经 DINGO_FIXED 固定 HTTP 200 + data.status_code=422（无 code）**；"
							+ "@Activated(popularize.cash_withdrawals.process) 失败同形态。",
			operationId = "popularize.cash_withdrawals.process",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "处理提现请求体（process_type 必填；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeCashWithdrawalProcessBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-agree", value = "{\"process_type\":\"argee\"}"),
												@ExampleObject(name = "body-reject", value = "{\"process_type\":\"reject\",\"remarks\":\"资料不全\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（参数错误 / 申请不存在 / 正在处理或已完成 /"
								+ " 未查询到更新数据 / 付款成功服务器异常 / 系统错误 / 渠道错误文案）；**403（未激活/未激活或者被禁止登入，门禁）**。"
								+ "@Activated 失败：DINGO_FIXED 422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeCashWithdrawalProcessSuccessEnvelopeDoc.class,
													PopularizeCashWithdrawalProcessBizFailEnvelopeDoc.class,
													PopularizeCashWithdrawalProcessForbiddenEnvelopeDoc.class,
													PopularizeCashWithdrawalProcessActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "处理成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "申请非 apply（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前佣金提现正在处理或已完成\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-gate",
											summary = "门禁 company_id 缺失（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-channel",
											summary = "渠道打款失败（嵌入 422，回退 apply）",
											value = "{\"data\":{\"message\":\"请检查微信支付相关配置是否完成\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.cash_withdrawals.process】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；门禁 JWT 属性缺失抛 UnauthorizedException，"
								+ "方法级 unauthorized=false → GlobalExceptionHandler 默认 Dingo 401 信封（无包装 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "**门禁「未激活」不走本形态（HTTP 200 嵌入 403）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "cash_withdrawal_id", required = true,
			description = "提现申请 ID（parseLong；失败 → 嵌入 422「处理的佣金提现申请不存在」；查无同文案）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "process_type", required = false,
			description = "处理类型（**必填语义**：query 非空白优先于 body；argee/reject；缺失/非法 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string", allowableValues = {"argee", "reject"}), example = "argee")
	@Parameter(in = ParameterIn.QUERY, name = "remarks", required = false,
			description = "备注（可选；query 非空白 trim 优先于 body；仅 reject 分支写库）",
			schema = @Schema(type = "string"), example = "资料不全")
	@Activated(routeAlias = "popularize.cash_withdrawals.process")
	@PutMapping(value = "/popularize/cash_withdrawals/{cash_withdrawal_id}", name = "处理推广员佣金提现申请")
	public ResponseEntity<?> processCashWithdrawal(
			@Parameter(hidden = true) @PathVariable("cash_withdrawal_id") String cashWithdrawalId,
			@Parameter(hidden = true) @RequestParam(value = "process_type", required = false) String processTypeQuery,
			@Parameter(hidden = true) @RequestParam(value = "remarks", required = false) String remarksQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		String processType =
				PopularizeCashWithdrawalProcessParamSupport.resolveProcessType(processTypeQuery, body);
		String remarks = PopularizeCashWithdrawalProcessParamSupport.resolveRemarks(remarksQuery, body);
		popularizeCashWithdrawalProcessRequestGate.validateBeforeProcess(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		popularizeCashWithdrawalProcessService.process(companyId, cashWithdrawalId, processType, remarks);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "获取佣金提现列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "入参仅 query：page/pageSize **必填**（缺失/空白/非整数 → 422「分页参数错误」；page<1 同文案；"
							+ "pageSize 须 **1-100** 否则 422「每页最多查询100条数据」）；"
							+ "mobile（可选非空白 trim → **加密后精确匹配**）；status（可选非空白 trim 精确：apply/process/success/reject）。"
							+ "排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 total_count（Long）/list（行恒 14 键，"
							+ "mobile 解密明文、created_date Asia/Shanghai 格式化，见 PopularizeCashWithdrawalRow）"
							+ "/count（恒 4 键全局统计：apply/success 金额合计、userCount 去重推广员数、all 已结算佣金总额；**不受列表过滤影响**）。"
							+ "@DataPass：请求属性 x-datapass-block 真值 → mobile 掩码（前3+******+第10位起）。"
							+ "副作用：**无**（只读 + 4 聚合查询）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.cash_withdrawals.list.get) 失败 → **DINGO_FIXED 固定 HTTP 200 + data.status_code=422（无 code）**。",
			operationId = "popularize.cash_withdrawals.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/count。"
								+ "参数失败：data.status_code=422（分页参数错误 / 每页最多查询100条数据）。"
								+ "@Activated 失败：DINGO_FIXED data.status_code=422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeCashWithdrawalListSuccessEnvelopeDoc.class,
													PopularizeCashWithdrawalListBizFailEnvelopeDoc.class,
													PopularizeCashWithdrawalListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提现列表（行 14 键 + count 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"company_id\":1,\"user_id\":\"1\",\"pay_account\":\"oX123\",\"account_name\":\"张三\","
															+ "\"mobile\":\"13800138000\",\"money\":1000,\"status\":\"apply\",\"remarks\":\"\","
															+ "\"pay_type\":\"wechat\",\"wxa_appid\":\"wx1234567890\",\"created\":1700000000,"
															+ "\"updated\":1700000000,\"created_date\":\"2023-11-15 06:13:20\"}],"
															+ "\"count\":{\"apply\":1000,\"success\":5000,\"userCount\":3,\"all\":9000}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无申请（list []，count 仍全局统计）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],"
															+ "\"count\":{\"apply\":0,\"success\":0,\"userCount\":0,\"all\":0}}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "pageSize 越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询100条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.cash_withdrawals.list.get】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。方法级 unauthorized=false，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**正整数；缺失/非整数/<1 → 嵌入 422「分页参数错误」）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填 1-100**；违规 → 嵌入 422「每页最多查询100条数据」）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号（可选非空白 trim → 加密后精确匹配）", schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "状态（可选非空白 trim 精确：apply/process/success/reject）",
			schema = @Schema(type = "string"), example = "apply")
	@DataPass
	@Activated(routeAlias = "popularize.cash_withdrawals.list.get")
	@GetMapping(value = "/popularize/cashWithdrawals", name = "获取佣金提现列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCashWithdrawalList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		String mobileArg =
				(mobile != null && StringUtils.hasText(mobile.trim())) ? mobile.trim() : null;
		String statusArg =
				(status != null && StringUtils.hasText(status.trim())) ? status.trim() : null;
		Map<String, Object> data =
				popularizeCashWithdrawalListReadService.getCashWithdrawalList(companyId, page, pageSize, mobileArg, statusArg);
		Object blockAttr = request.getAttribute("x-datapass-block");
		if (truthyDatapassBlock(blockAttr)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("list");
			if (rows != null) {
				for (Map<String, Object> row : rows) {
					Object mob = row.get("mobile");
					if (mob != null) {
						String plain = String.valueOf(mob).trim();
						if (!plain.isEmpty()) {
							row.put("mobile", DataMasking.maskMobile(String.valueOf(mob)));
						}
					}
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean truthyDatapassBlock(Object o) {
		if (Boolean.TRUE.equals(o)) {
			return true;
		}
		if (o instanceof Number n && n.intValue() != 0) {
			return true;
		}
		if (o != null) {
			String t = o.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return true;
			}
		}
		return false;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "获取佣金提现支付信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "入参仅 path cash_withdrawal_id（trim；空白 → BadRequest「参数错误」→ **方法级 DINGO_400 → HTTP 200 嵌入 400**；"
							+ "**不校验数字**，字符串原样作 rel_scene_id）。"
							+ "过滤：company_id + rel_scene_id + rel_scene_name=popularize_rebate_cash_withdrawal；"
							+ "create_time DESC，**固定第 1 页 100 条**。查无 total_count=0/list=[]（不报错）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（**int 截断**）/list"
							+ "（商家转账行恒 32 键 snake_case，见 PopularizeCashWithdrawalPayInfoRow；**无 DataPass 遮罩**）。"
							+ "副作用：**无**（只读 merchant_payment_trade）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.cash_withdrawals.pay.list.get) 失败 → **DINGO_FIXED 固定 HTTP 200 + data.status_code=422（无 code）**。",
			operationId = "popularize.cash_withdrawals.pay.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 32 键）。"
								+ "参数失败：data.status_code=400「参数错误」。"
								+ "@Activated 失败：DINGO_FIXED data.status_code=422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeCashWithdrawalPayInfoSuccessEnvelopeDoc.class,
													PopularizeCashWithdrawalPayInfoBizFailEnvelopeDoc.class,
													PopularizeCashWithdrawalPayInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "支付信息（行 32 键，节选示意完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"merchant_trade_id\":\"MT20231101001\",\"company_id\":1,\"rel_scene_id\":\"1\","
															+ "\"rel_scene_name\":\"popularize_rebate_cash_withdrawal\",\"amount\":1000,"
															+ "\"status\":\"SUCCESS\",\"user_id\":1,\"create_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无转账记录（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 空白（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.cash_withdrawals.pay.list.get】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。方法级 unauthorized=false，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "cash_withdrawal_id", required = true,
			description = "提现申请 ID（trim；空白 → 嵌入 400「参数错误」；**不校验数字**，原样作 rel_scene_id 过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "popularize.cash_withdrawals.pay.list.get")
	@GetMapping(value = "/popularize/cashWithdrawal/payinfo/{cash_withdrawal_id}", name = "获取佣金提现支付信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMerchantTradeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("cash_withdrawal_id") String cashWithdrawalId) {
		if (cashWithdrawalId == null || !StringUtils.hasText(cashWithdrawalId.trim())) {
			throw new BadRequestException("参数错误");
		}
		String relSceneId = cashWithdrawalId.trim();
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		int totalCount = merchantPaymentTradeQueryService.countByPopularizeRebateCashWithdrawal(companyId, relSceneId);
		List<Map<String, Object>> list =
				merchantPaymentTradeQueryService.listByPopularizeRebateCashWithdrawal(companyId, relSceneId, 1, 100);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("total_count", totalCount);
		data.put("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "获取佣金统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "方法内直接 Long.parseLong(jwt.company_id)（拦截器已保证存在；异常兜底 500）。入参仅 query："
							+ "user_id（可选；非空白须 ^\\\\d+$ 否则 BadRequest「user_id 格式错误」；>0 → 单推广员统计，否则公司 SUM）、"
							+ "distributor_id（可选缺省 \"0\"；非空白须 ^\\\\d+$ 否则「distributor_id 格式错误」；**仅格式校验，不参与过滤**）。"
							+ "**方法级 DINGO_400 → 参数失败 HTTP 200 + data.status_code=400**（非 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键：7 个 Long 统计"
							+ "（payedRebate/itemTotalPrice/cashWithdrawalRebate/noCloseRebate/rebateTotal/freezeCashWithdrawalRebate/pointTotal，查无全 0）"
							+ "+ countDataShop（恒 3 键 rebate_sum_noclose/price_sum/rebate_sum，复制自同级统计）。"
							+ "副作用：**无**（只读 promoter_brokerage_statistics）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.brokerage.count) 失败 → **DINGO_FIXED 固定 HTTP 200 + data.status_code=422（无 code 键）**。",
			operationId = "popularize.brokerage.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键统计。"
								+ "参数失败：data.status_code=400（user_id/distributor_id 格式错误）。"
								+ "@Activated 失败：DINGO_FIXED data.status_code=422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeBrokerageCountSuccessEnvelopeDoc.class,
													PopularizeBrokerageCountBizFailEnvelopeDoc.class,
													PopularizeBrokerageCountActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "佣金统计（8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"payedRebate\":1000,\"itemTotalPrice\":99000,"
															+ "\"cashWithdrawalRebate\":500,\"noCloseRebate\":300,\"rebateTotal\":1800,"
															+ "\"freezeCashWithdrawalRebate\":200,\"pointTotal\":0,"
															+ "\"countDataShop\":{\"rebate_sum_noclose\":300,\"price_sum\":99000,\"rebate_sum\":1800}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（全 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"payedRebate\":0,\"itemTotalPrice\":0,"
															+ "\"cashWithdrawalRebate\":0,\"noCloseRebate\":0,\"rebateTotal\":0,"
															+ "\"freezeCashWithdrawalRebate\":0,\"pointTotal\":0,"
															+ "\"countDataShop\":{\"rebate_sum_noclose\":0,\"price_sum\":0,\"rebate_sum\":0}}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "user_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"user_id 格式错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.brokerage.count】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。方法级 unauthorized=false 且方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "推广员用户 ID（可选；非空白须纯数字否则嵌入 400「user_id 格式错误」；>0 单推广员统计，否则公司 SUM）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（可选缺省 0；非空白须纯数字否则嵌入 400「distributor_id 格式错误」；**仅格式校验不参与过滤**）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Activated(routeAlias = "popularize.brokerage.count")
	@GetMapping(value = "/popularize/brokerage/count", name = "获取佣金统计")
	public ResponseEntity<?> brokerageCount(
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userId,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorId,
			@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		Map<String, Object> data = popularizeBrokerageCountReadService.brokerageCount(companyId, userId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "获取佣金记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "入参仅 query：page/pageSize **必填**（缺失/空白/非整数 → 422「分页参数错误」；page<1 同文案；"
							+ "pageSize 须 1-50 否则 422「每页最多查询50条数据」）；"
							+ "user_id（可选；非空白须 ^\\\\d+$ 且 >0，否则 422「user_id 格式错误」→ 精确过滤）；"
							+ "is_close（可选；非空白 → **Boolean.valueOf(\"true\".equals)，非 \"true\" 一律按 false 过滤**）；"
							+ "distributor_id（可选；非空白须 ^\\\\d+$ 否则 422「distributor_id 格式错误」；**仅格式校验，dIds 未应用于查询**）。"
							+ "排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list"
							+ "（行恒 19 键：commission_type=point → rebate 恒 0；rebate_point 归一 int；plan_close_date 格式化；detail_map JSON 解码失败 {}，"
							+ "见 PopularizeBrokerageLogRow）。"
							+ "副作用：**无**（只读 brokerage）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.brokerage.logs) 失败 → **DINGO_FIXED 固定 HTTP 200 + data.status_code=422（无 code 键）**。",
			operationId = "popularize.brokerage.logs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 19 键）。"
								+ "参数失败：data.status_code=422（分页参数错误 / 每页最多查询50条数据 / user_id・distributor_id 格式错误）。"
								+ "@Activated 失败：DINGO_FIXED data.status_code=422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeBrokerageLogsSuccessEnvelopeDoc.class,
													PopularizeBrokerageLogsBizFailEnvelopeDoc.class,
													PopularizeBrokerageLogsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "佣金记录（行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"brokerage_type\":\"order\",\"order_id\":\"202311010001\",\"user_id\":1,\"buy_user_id\":2,"
															+ "\"source\":\"\",\"order_type\":\"normal\",\"company_id\":1,\"price\":9900,"
															+ "\"is_close\":false,\"plan_close_time\":1700000000,"
															+ "\"plan_close_date\":\"2023-11-15 06:13:20\",\"commission_type\":\"money\","
															+ "\"rebate\":100,\"rebate_point\":0,\"detail\":\"\",\"detail_map\":{},"
															+ "\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "pageSize 越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.brokerage.logs】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。方法级 unauthorized=false，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**正整数；缺失/非整数/<1 → 嵌入 422「分页参数错误」）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填 1-50**；违规 → 嵌入 422「每页最多查询50条数据」）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "推广员用户 ID（可选；非空白须纯数字 >0，否则嵌入 422「user_id 格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "is_close", required = false,
			description = "结算状态（可选；非空白 → 严格 \"true\" 为 true，**其他值一律按 false 过滤**）",
			schema = @Schema(type = "string"), example = "false")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（可选；非空白须纯数字否则嵌入 422「distributor_id 格式错误」；**仅格式校验不参与过滤**）",
			schema = @Schema(type = "string"), example = "0")
	@Activated(routeAlias = "popularize.brokerage.logs")
	@GetMapping(value = "/popularize/brokerage/logs", name = "获取佣金记录")
	public ResponseEntity<?> getBrokerageList(
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userId,
			@Parameter(hidden = true) @RequestParam(value = "is_close", required = false) String isClose,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		Map<String, Object> data =
				popularizeBrokerageListReadService.getBrokerageList(companyId, page, pageSize, userId, isClose, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取任务佣金记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**company_id 直接 Long.parseLong(JWT.company_id)，无守卫**：JWT 属性缺失 → NPE、company_id 非数字 → NumberFormatException → 真实 500"
							+ "（unauthorized=false 且本方法不抛 UnauthorizedException，无包装 401001 形态）。"
							+ "入参 9 query：page/pageSize **必填**（缺失/非整数/<1 → 422「分页参数错误」；pageSize>50 →「每页最多查询50条数据」）；"
							+ "promoter_mobile（非空白且非\"0\" → 加密查会员，**查无 → 成功空列表 total_count=0、list=[]**）；"
							+ "order_id（精确匹配）；item_name（contains 模糊）；status（精确匹配 DB 原值 wait/finish/close）；"
							+ "time_start/time_end（**须成对非空白**，Unix 秒或 yyyy-MM-dd → Shanghai 当日 00:00:00–23:59:59 → updated ≥/≤；"
							+ "**成对但格式非法 → 422「时间筛选格式错误」**，与统计端点的真实 500 不同）；"
							+ "plan_date（yyyy-MM-dd/yyyy-MM → 归一当月最后一天精确匹配；非法忽略）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 16 键：TaskBrokerage 14 + promoter_mobile/buy_mobile）。"
							+ "created DESC，DB 分页。@DataPass 属性真值 → promoter_mobile/buy_mobile maskMobile。"
							+ "副作用：无（只读 + 会员手机号批量解密）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.task.brokerage.logs) 失败 → HTTP 200 + **DINGO_FIXED 固定 422 无 code**。",
			operationId = "popularize.task.brokerage.logs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 16 键）；"
								+ "手机号查无返回成功空列表。业务失败：data.status_code=422（分页参数错误 / 每页最多查询50条数据 / 时间筛选格式错误）。"
								+ "@Activated 失败：DINGO_FIXED 固定 422 无 code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeTaskBrokerageLogsListSuccessEnvelopeDoc.class,
													PopularizeTaskBrokerageLogsListBizFailEnvelopeDoc.class,
													PopularizeTaskBrokerageLogsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "任务佣金记录（行恒 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"item_id\":101,\"user_id\":2,\"order_id\":\"O20231115001\","
															+ "\"buy_user_id\":3,\"company_id\":1,\"item_name\":\"示例商品\",\"item_spec_desc\":\"\","
															+ "\"price\":1234,\"num\":1,\"status\":\"finish\",\"plan_date\":\"2023-11-30\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"promoter_mobile\":\"13800138000\",\"buy_mobile\":\"13900139000\"}]}}"),
									@ExampleObject(
											name = "success-mobile-not-found",
											summary = "手机号查无（成功空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-time-format",
											summary = "时间格式非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间筛选格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.task.brokerage.logs】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。unauthorized=false 且本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**JWT company_id 缺失（NPE）/非数字（NumberFormatException）也走此形态**；DB 查询异常同。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**；缺失/非整数/<1 → 嵌入 422「分页参数错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**；缺失/非整数/<1 → 422「分页参数错误」；>50 → 422「每页最多查询50条数据」）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "推广员手机号（非空白且非\"0\"才生效；加密精确查会员，查无 → 成功空列表）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（非空白且非\"0\"才生效；精确匹配）",
			schema = @Schema(type = "string"), example = "O20231115001")
	@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
			description = "商品名称（contains 模糊匹配）",
			schema = @Schema(type = "string"), example = "示例商品")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "状态（精确匹配 DB 原值：wait 待统计 / finish 已完成 / close 关闭）",
			schema = @Schema(type = "string", allowableValues = {"wait", "finish", "close"}), example = "finish")
	@Parameter(in = ParameterIn.QUERY, name = "time_start", required = false,
			description = "更新时间下界（**须与 time_end 成对非空白**才生效；Unix 秒或 yyyy-MM-dd → Shanghai 当日 00:00:00；成对但格式非法 → 422「时间筛选格式错误」）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_end", required = false,
			description = "更新时间上界（须与 time_start 成对；当日 23:59:59）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "plan_date", required = false,
			description = "计划结算月（yyyy-MM-dd 或 yyyy-MM → **归一当月最后一天**精确匹配 plan_date；非法忽略）",
			schema = @Schema(type = "string"), example = "2026-12")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = false,
			notFound = false)
	@DataPass
	@Activated(routeAlias = "popularize.task.brokerage.logs")
	@GetMapping(value = "/popularize/taskBrokerage/logs", name = "获取任务佣金记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTaskBrokerageList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "promoter_mobile", required = false) String promoterMobile,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "time_start", required = false) String timeStart,
			@Parameter(hidden = true) @RequestParam(value = "time_end", required = false) String timeEnd,
			@Parameter(hidden = true) @RequestParam(value = "plan_date", required = false) String planDate) {
		int pageInt = parseExportPage(page);
		int pageSizeInt = parseExportPageSize(pageSize);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());

		Long resolvedUserId = null;
		if (PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterString(promoterMobile)) {
			String enc = sensitiveFieldEncryptor.encrypt(promoterMobile.trim());
			Members found =
					membersMapper.selectOne(
							new LambdaQueryWrapper<Members>()
									.eq(Members::getCompanyId, companyId)
									.eq(Members::getMobile, enc));
			if (found == null || found.getUserId() == null) {
				return ResponseEntity.ok(
						ApiResult.ok(Map.of("total_count", 0L, "list", Collections.emptyList())));
			}
			resolvedUserId = found.getUserId();
		}

		Map<String, Object> filter =
				popularizeTaskBrokerageLogsListReadService.buildLogsListFilter(
						companyId, resolvedUserId, orderId, itemName, status, timeStart, timeEnd, planDate);
		Map<String, Object> data =
				popularizeTaskBrokerageLogsListReadService.getTaskBrokerageList(filter, pageInt, pageSizeInt);

		Object blockAttr = request.getAttribute("x-datapass-block");
		if (truthyDatapassBlock(blockAttr)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("list");
			if (rows != null) {
				for (Map<String, Object> row : rows) {
					Object pm = row.get("promoter_mobile");
					if (pm != null) {
						String plain = String.valueOf(pm).trim();
						if (!plain.isEmpty()) {
							row.put("promoter_mobile", DataMasking.maskMobile(String.valueOf(pm)));
						}
					}
					Object bm = row.get("buy_mobile");
					if (bm != null) {
						String plain = String.valueOf(bm).trim();
						if (!plain.isEmpty()) {
							row.put("buy_mobile", DataMasking.maskMobile(String.valueOf(bm)));
						}
					}
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取任务佣金统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**company_id 直接 Long.parseLong(JWT.company_id)，无守卫**：JWT 属性缺失 → NPE、company_id 非数字 → NumberFormatException → 真实 500"
							+ "（本方法不抛 UnauthorizedException，故无包装 401001 形态；正常过滤器保证属性存在）。"
							+ "入参 7 query：page/pageSize **必填**（缺失/非整数/<1 → 422「分页参数错误」；pageSize>50 →「每页最多查询50条数据」）；"
							+ "promoter_mobile（非空白且非\"0\" → 加密查会员，**查无 → 成功空列表 total_count=0、list=[]**）；"
							+ "item_name（contains 模糊）；time_start/time_end（**须成对非空白**，Unix 秒或 yyyy-MM-dd → Asia/Shanghai 当日 00:00:00–23:59:59 → updated ≥/≤；"
							+ "成对但格式非法 → 解析异常真实 500）；plan_date（yyyy-MM-dd/yyyy-MM → 归一当月最后一天精确匹配；非法忽略）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行 20 键基础，上限 21，"
							+ "含 orders 订单明细数组 7 键、rebate_conf 解析对象、聚合重算 total_fee/finish_num/wait_num/close_num/rebate_money、达标 status/条件 limit_desc）。"
							+ "created DESC，DB 分页。@DataPass 属性真值 → promoter_mobile maskMobile（orders.mobile 不掩码）。"
							+ "副作用：无（只读 + 会员/订单/售后批量 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.task.brokerage.count) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014，方法级 DINGO 非 FIXED）。",
			operationId = "popularize.task.brokerage.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 20 键基础，上限 21）；"
								+ "手机号查无返回成功空列表。业务失败：data.status_code=422（分页参数错误 / 每页最多查询50条数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeTaskBrokerageCountListSuccessEnvelopeDoc.class,
													PopularizeTaskBrokerageCountListBizFailEnvelopeDoc.class,
													PopularizeTaskBrokerageCountListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "任务佣金统计（行含 orders 明细与达标状态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"rebate_type\":\"total_money\",\"item_id\":101,\"item_bn\":\"BN101\","
															+ "\"user_id\":2,\"company_id\":1,\"total_fee\":1234,\"item_name\":\"示例商品\","
															+ "\"item_spec_desc\":\"\",\"rebate_conf\":{\"rebate_task_type\":\"money\","
															+ "\"rebate_task\":[{\"filter\":\"10\",\"money\":\"1\"}]},"
															+ "\"finish_num\":1,\"wait_num\":0,\"close_num\":0,\"plan_date\":\"2023-11-30\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"rebate_money\":100,"
															+ "\"orders\":[{\"order_id\":\"O20231115001\",\"mobile\":null,\"total_fee\":12.34,"
															+ "\"order_status\":\"DONE\",\"order_status_msg\":\"已完成\",\"status\":\"finish\","
															+ "\"status_msg\":\"已完成\"}],\"status\":1,\"promoter_mobile\":\"13800138000\"}]}}"),
									@ExampleObject(
											name = "success-below-threshold",
											summary = "未达标（status=0 + 条件键 limit_desc）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"rebate_type\":\"total_money\",\"item_id\":101,\"item_bn\":\"BN101\","
															+ "\"user_id\":2,\"company_id\":1,\"total_fee\":500,\"item_name\":\"示例商品\","
															+ "\"item_spec_desc\":\"\",\"rebate_conf\":{\"rebate_task_type\":\"money\","
															+ "\"rebate_task\":[{\"filter\":\"10\",\"money\":\"1\"}]},"
															+ "\"finish_num\":1,\"wait_num\":0,\"close_num\":0,\"plan_date\":\"2023-11-30\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"rebate_money\":0,"
															+ "\"orders\":[],\"status\":0,\"promoter_mobile\":\"13800138000\","
															+ "\"limit_desc\":\"还差 5 元达标\"}]}}"),
									@ExampleObject(
											name = "success-mobile-not-found",
											summary = "手机号查无（成功空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "pageSize>50（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO 500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.task.brokerage.count】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**JWT company_id 缺失（NPE）/非数字（NumberFormatException）"
								+ "或成对 time_start/time_end 格式非法（DateTimeParseException）也走此形态**；DB 查询异常同。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**；缺失/非整数/<1 → 嵌入 422「分页参数错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**；缺失/非整数/<1 → 422「分页参数错误」；>50 → 422「每页最多查询50条数据」）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "推广员手机号（非空白且非\"0\"才生效；加密精确查会员，查无 → 成功空列表）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
			description = "商品名称（contains 模糊匹配）",
			schema = @Schema(type = "string"), example = "示例商品")
	@Parameter(in = ParameterIn.QUERY, name = "time_start", required = false,
			description = "更新时间下界（**须与 time_end 成对非空白**才生效；Unix 秒或 yyyy-MM-dd → Shanghai 当日 00:00:00；成对但格式非法 → 真实 500）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_end", required = false,
			description = "更新时间上界（须与 time_start 成对；当日 23:59:59）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "plan_date", required = false,
			description = "计划结算月（yyyy-MM-dd 或 yyyy-MM → **归一当月最后一天**精确匹配 plan_date；非法忽略）",
			schema = @Schema(type = "string"), example = "2026-12")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DataPass
	@Activated(routeAlias = "popularize.task.brokerage.count")
	@GetMapping(value = "/popularize/taskBrokerage/count", name = "获取任务佣金统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTaskBrokerageCountList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "promoter_mobile", required = false) String promoterMobile,
			@Parameter(hidden = true) @RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(hidden = true) @RequestParam(value = "time_start", required = false) String timeStart,
			@Parameter(hidden = true) @RequestParam(value = "time_end", required = false) String timeEnd,
			@Parameter(hidden = true) @RequestParam(value = "plan_date", required = false) String planDate) {
		int pageInt = parseExportPage(page);
		int pageSizeInt = parseExportPageSize(pageSize);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());

		Long resolvedUserId = null;
		if (PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterString(promoterMobile)) {
			String enc = sensitiveFieldEncryptor.encrypt(promoterMobile.trim());
			Members found =
					membersMapper.selectOne(
							new LambdaQueryWrapper<Members>()
									.eq(Members::getCompanyId, companyId)
									.eq(Members::getMobile, enc));
			if (found == null || found.getUserId() == null) {
				return ResponseEntity.ok(
						ApiResult.ok(Map.of("total_count", 0L, "list", Collections.emptyList())));
			}
			resolvedUserId = found.getUserId();
		}

		Map<String, Object> filter =
				popularizeTaskBrokerageCountListQueryService.buildCountListFilter(
						companyId, resolvedUserId, itemName, timeStart, timeEnd, planDate);
		Map<String, Object> data =
				popularizeTaskBrokerageCountListQueryService.getTaskBrokerageCountList(
						filter, "*", pageInt, pageSizeInt);

		Object blockAttr = request.getAttribute("x-datapass-block");
		if (truthyDatapassBlock(blockAttr)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("list");
			if (rows != null) {
				for (Map<String, Object> row : rows) {
					Object mob = row.get("promoter_mobile");
					if (mob != null) {
						String plain = String.valueOf(mob).trim();
						if (!plain.isEmpty()) {
							row.put("promoter_mobile", DataMasking.maskMobile(String.valueOf(mob)));
						}
					}
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO_FIXED,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = false,
			notFound = false)
	@Operation(
			summary = "获取任务佣金统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "入参仅 query：page/pageSize **必填**（缺失/非整数/<1 → 422「分页参数错误」；pageSize>50 →「每页最多查询50条数据」；"
							+ "**仅前置校验，导出全量分批 500/批不受分页影响**）；"
							+ "promoter_mobile（非空白 → 加密查会员，**查无 → 标准 ApiResult 空预览 {total_count:0,list:[]}**）；"
							+ "item_name（contains 模糊）；time_start/time_end（**须成对非空白**，Unix 秒或 yyyy-MM-dd → "
							+ "Asia/Shanghai 当日 00:00:00–23:59:59 → updated ≥/≤）；"
							+ "plan_date（yyyy-MM-dd/yyyy-MM → **归一当月最后一天**；非法忽略）。"
							+ "**成功三形态**：total>0 → **裸 JSON {filedir,filename,url}**（同步 CSV 生成上传，文件名 yyyyMMddHHmmss任务佣金统计）；"
							+ "手机号查无 → 标准 ApiResult 空预览；过滤 total=0 → **裸 JSON {\"data\":[]}**。"
							+ "@DataPass 属性真值 → CSV 手机号脱敏。导出结果缺失 → Resource「导出失败」→ DINGO_FIXED 422。"
							+ "副作用：会员 lookup + 分批 SELECT + **同步 CSV 写盘/上传**；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.task.brokerage.count.export) 失败 → DINGO_FIXED 固定 422（无 code）。",
			operationId = "popularize.task.brokerage.count.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：裸 JSON {filedir,filename,url}（导出成功）；标准 ApiResult 空预览（手机号查无）；"
								+ "裸 JSON {\"data\":[]}（total=0）。失败也走 200：422（分页参数错误 / 每页最多查询50条数据 / 导出失败）；"
								+ "@Activated DINGO_FIXED 422（无 code）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeTaskBrokerageCountExportFileDoc.class,
													PopularizeTaskBrokerageCountExportEmptyApiResultDoc.class,
													PopularizeTaskBrokerageCountExportEmptyBareDoc.class,
													PopularizeTaskBrokerageCountExportBizFailEnvelopeDoc.class,
													PopularizeTaskBrokerageCountExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-file",
											summary = "导出成功（裸 JSON 文件三元组）",
											value =
													"{\"filedir\":\"export/csv\",\"filename\":\"20231115061320任务佣金统计.csv\","
															+ "\"url\":\"https://example.com/export/20231115061320任务佣金统计.csv\"}"),
									@ExampleObject(
											name = "success-mobile-not-found",
											summary = "手机号查无会员（标准 ApiResult 空预览）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "过滤 total=0（裸 JSON data []）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-export",
											summary = "导出失败（DINGO_FIXED 422）",
											value = "{\"data\":{\"message\":\"导出失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 失败（DINGO_FIXED 422 无 code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.task.brokerage.count.export】\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。方法级 unauthorized=false，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；时间参数非法 DateTimeParseException/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**正整数，仅前置校验；导出全量分批不受影响）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填 1-50**，仅前置校验；>50 → 嵌入 422「每页最多查询50条数据」）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "推广员手机号（非空白 → 加密查会员；查无 → ApiResult 空预览）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
			description = "商品名（contains 模糊）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "time_start", required = false,
			description = "更新时间起（**须与 time_end 成对**；Unix 秒或 yyyy-MM-dd → 当日 00:00:00 Asia/Shanghai → updated ≥）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_end", required = false,
			description = "更新时间止（成对；当日 23:59:59 → updated ≤）",
			schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "plan_date", required = false,
			description = "账期（yyyy-MM-dd/yyyy-MM → 归一当月最后一天 yyyy-MM-dd；非法忽略）",
			schema = @Schema(type = "string"), example = "2023-11")
	@DataPass
	@Activated(routeAlias = "popularize.task.brokerage.count.export")
	@GetMapping(value = "/popularize/export/taskBrokerage/count", name = "获取任务佣金统计")
	public ResponseEntity<?> exportTaskBrokerageCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "promoter_mobile", required = false) String promoterMobile,
			@Parameter(hidden = true) @RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(hidden = true) @RequestParam(value = "time_start", required = false) String timeStart,
			@Parameter(hidden = true) @RequestParam(value = "time_end", required = false) String timeEnd,
			@Parameter(hidden = true) @RequestParam(value = "plan_date", required = false) String planDate) {
		validateTaskBrokerageExportPagination(page, pageSize);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = Long.parseLong(String.valueOf(jwt.get("company_id")).trim());
		String timeStartArg = normalizeOptionalQuery(timeStart);
		String timeEndArg = normalizeOptionalQuery(timeEnd);
		if (timeStartArg == null || timeEndArg == null) {
			timeStartArg = null;
			timeEndArg = null;
		}
		String planDateArg = normalizePlanDate(planDate);

		boolean datapassBlock = truthyDatapassBlock(request.getAttribute("x-datapass-block"));
		Object body =
				popularizeTaskBrokerageCountExportService.exportTaskBrokerageCount(
						companyId,
						page,
						pageSize,
						promoterMobile,
						itemName,
						timeStartArg,
						timeEndArg,
						planDateArg,
						datapassBlock);
		if (body instanceof ApiResult<?>) {
			return ResponseEntity.ok(body);
		}
		if (body instanceof List<?> list) {
			return ResponseEntity.ok(Collections.singletonMap("data", list));
		}
		@SuppressWarnings("unchecked")
		LinkedHashMap<String, String> s3 = (LinkedHashMap<String, String>) body;
		return ResponseEntity.ok(s3);
	}

	private static void validateTaskBrokerageExportPagination(String page, String pageSize) {
		parseExportPage(page);
		parseExportPageSize(pageSize);
	}

	private static int parseExportPage(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new BadRequestException("分页参数错误");
		}
		int v;
		try {
			v = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		if (v < 1) {
			throw new BadRequestException("分页参数错误");
		}
		return v;
	}

	private static int parseExportPageSize(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new BadRequestException("分页参数错误");
		}
		int v;
		try {
			v = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		if (v < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (v > 50) {
			throw new BadRequestException("每页最多查询50条数据");
		}
		return v;
	}

	private static String normalizeOptionalQuery(String s) {
		if (s == null || !StringUtils.hasText(s.trim())) {
			return null;
		}
		return s.trim();
	}

	/**
	 * 将计划日期参数归一化为当月最后一天的 {@code yyyy-MM-dd}，作为 {@code plan_date} 查询条件。
	 * 支持 {@code yyyy-MM-dd}（按该日所在月取月末）或 {@code yyyy-MM}；空或仅空白返回 {@code null}（不应用计划日过滤）。
	 * 无法解析的字符串返回 {@code null}，效果与不传计划日相同。
	 */
	private static String normalizePlanDate(String planDate) {
		if (planDate == null || !StringUtils.hasText(planDate.trim())) {
			return null;
		}
		try {
			return PopularizeTaskBrokerageCountListQueryService.endOfMonthYmd(planDate.trim());
		} catch (Exception e) {
			return null;
		}
	}
}
