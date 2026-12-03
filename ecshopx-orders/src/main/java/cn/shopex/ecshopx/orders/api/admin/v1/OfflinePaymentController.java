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
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentDoCheckActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentDoCheckBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentDoCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentExportBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentGetInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentGetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentGetListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOfflinePaymentGetListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.common.dispatch.NormalOrderPaySuccessDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.OrdersDispatchEventNames;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentDoCheckService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentGetInfoService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentGetListService;
import cn.shopex.ecshopx.orders.service.offline.export.OfflinePaymentExportService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-线下转账", description = "线下转账支付列表/详情/审核/导出（orders offline payment）")
@RestController("ordersAdminV1OfflinePayment")
@RequestMapping("/api/v1/order/offline_payment")
public class OfflinePaymentController {

	private final OfflinePaymentDoCheckService offlinePaymentDoCheckService;
	private final OfflinePaymentExportService offlinePaymentExportService;
	private final OfflinePaymentGetInfoService offlinePaymentGetInfoService;
	private final OfflinePaymentGetListService offlinePaymentGetListService;
	private final ObjectMapper objectMapper;

	public OfflinePaymentController(
			OfflinePaymentDoCheckService offlinePaymentDoCheckService,
			OfflinePaymentExportService offlinePaymentExportService,
			OfflinePaymentGetInfoService offlinePaymentGetInfoService,
			OfflinePaymentGetListService offlinePaymentGetListService,
			ObjectMapper objectMapper) {
		this.offlinePaymentDoCheckService = offlinePaymentDoCheckService;
		this.offlinePaymentExportService = offlinePaymentExportService;
		this.offlinePaymentGetInfoService = offlinePaymentGetInfoService;
		this.offlinePaymentGetListService = offlinePaymentGetListService;
		this.objectMapper = objectMapper;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "线下转账列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "入参仅 query/form（GET 不读 body），11 个可选键：9 过滤键与导出端点一致"
							+ "（check_status 非空白即解析〔非数字 → 0〕；其余 null/空白/\"0\"/0/false 跳过；begin_date/end_date 走 DateExpressionParser"
							+ "〔Asia/Shanghai，日期/日期时间/@epoch/now/today/yesterday/相对偏移，非法忽略〕；user_mobile 查 user_id〔查无 → 0 通常空结果〕；"
							+ "order_id 非数字忽略条件；pay_sn/pay_account_no/pay_account_bank/bank_account_name trim 精确匹配）"
							+ "+ page（缺省 1）/pageSize（缺省 20；LeadingNumberParser 前导数字宽松解析，无 <1 归一，≤0 时 OFFSET 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int，超界截断）/list"
							+ "（id 降序；行 24 键，**voucher_pic 解码数组**〔null/空/失败 → []〕；COUNT=0 → []）。"
							+ "副作用：**无**（只读 SELECT offline_payment + 会员手机号 lookup）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(order.offline_payment.get_list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.offline_payment.get_list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 24 键）。"
								+ "本方法无 BadRequest/Resource 路径（过滤全部宽松解析）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOfflinePaymentGetListSuccessEnvelopeDoc.class,
													OrdersOfflinePaymentGetListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键，行 24 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":25,\"list\":[{\"id\":1,"
															+ "\"order_id\":202311010001,\"company_id\":1,\"user_id\":1,\"shop_id\":0,\"distributor_id\":0,"
															+ "\"total_fee\":9900,\"pay_fee\":9900,\"check_status\":0,\"bank_account_id\":1,"
															+ "\"bank_account_name\":\"示例公司\",\"bank_account_no\":\"6222020200112233445\","
															+ "\"bank_name\":\"招商银行上海分行\",\"china_ums_no\":\"102290000000\",\"pay_account_name\":\"张三\","
															+ "\"pay_account_bank\":\"招商银行\",\"pay_account_no\":\"6222020200112233445\","
															+ "\"pay_sn\":\"20231101123456\",\"voucher_pic\":[\"https://cdn.example.com/voucher.jpg\"],"
															+ "\"transfer_remark\":\"货款\",\"operator_name\":null,\"remark\":null,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.offline_payment.get_list】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "check_status", required = false,
			description = "审核状态过滤（0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消；非数字解析为 0；空白/null 忽略）",
			schema = @Schema(type = "integer"), example = "0")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号过滤（trim 后 parseLong 精确匹配；非数字忽略该条件；\"0\"/0 跳过）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "begin_date", required = false,
			description = "创建时间起（日期/日期时间/@epoch/now/today/yesterday/相对偏移〔如 -7days〕，Asia/Shanghai；非法忽略）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "end_date", required = false,
			description = "创建时间止（同 begin_date 解析；create_time ≤ 解析秒）",
			schema = @Schema(type = "string"), example = "2023-11-30 23:59:59")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_mobile", required = false,
			description = "会员手机号过滤（公司内明文手机号查 user_id 精确匹配；查无 → user_id=0 → 通常空结果）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_sn", required = false,
			description = "付款流水单号（trim 精确匹配）",
			schema = @Schema(type = "string"), example = "20231101123456")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_account_no", required = false,
			description = "付款账号（trim 精确匹配）",
			schema = @Schema(type = "string"), example = "6222020200112233445")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_account_bank", required = false,
			description = "付款银行（trim 精确匹配）",
			schema = @Schema(type = "string"), example = "招商银行")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "bank_account_name", required = false,
			description = "收款账户名称（trim 精确匹配）",
			schema = @Schema(type = "string"), example = "示例公司")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；LeadingNumberParser 前导数字宽松解析；无 <1 归一，≤0 时 OFFSET 0）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页数量（缺省 20；前导数字宽松解析）",
			schema = @Schema(type = "integer"), example = "20")
	@Activated(routeAlias = "order.offline_payment.get_list")
	@GetMapping(value = "/get_list", name = "线下转账列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getList(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> query = FlexibleHttpServletParameterMap.toObjectMap(request);
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(offlinePaymentGetListService.getList(companyId, query));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "线下转账详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "**注意：数据公司取转账单行 company_id（service 忽略 JWT company，跨公司 id 可查）**。"
							+ "入参仅 query/form（GET 不读 body）：id **必填**（缺失/空白 → 嵌入 422「ID缺少！」，数组取首值；"
							+ "非数字 → 422「凭证不存在」）。"
							+ "校验链：转账单查无 → 422「凭证不存在」；订单关联查无 → 422「此订单不存在！」；"
							+ "类型不支持（membercard/supplier_order/非 normal 实体族；normal/normal_*/service/service_*/bargain/normal_bargain 放行）→ 422「无此类型订单！」；"
							+ "订单 bundle ResourceException → 归一 422「此订单不存在！」（BadRequest「订单号为{id}的订单不存在」嵌入 500 原样上抛）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 26 键：24 行键（**voucher_pic 解码数组**，失败 → []）"
							+ "+ order_info（156 键上限，153 同源订单树 + distributor_name/distributor_info/offline_pay_name enrichment，"
							+ "app_pay_type_desc 覆写「微信小程序」缺省）+ tradeInfo（**camelCase 51 键**最新交易行；无交易 → **[]**）。"
							+ "副作用：**无**（只读 SELECT + Redis offlinePay 设置读 + 店铺信息读）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(order.offline_payment.get_info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.offline_payment.get_info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 26 键（见 OrdersOfflinePaymentGetInfoData）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（ID缺少！ / 凭证不存在 / 此订单不存在！ / 无此类型订单！）；"
								+ "500（订单号为{id}的订单不存在，BadRequest 嵌入码）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOfflinePaymentGetInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersOfflinePaymentGetInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 展示代表键，全量见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":202311010001,\"company_id\":1,"
															+ "\"user_id\":1,\"total_fee\":9900,\"pay_fee\":9900,\"check_status\":0,\"bank_account_id\":1,"
															+ "\"bank_account_name\":\"示例公司\",\"voucher_pic\":[\"https://cdn.example.com/voucher.jpg\"],"
															+ "\"create_time\":1700000000,\"order_info\":{\"order_id\":\"202311010001\",\"order_status\":\"NOTPAY\","
															+ "\"pay_type\":\"offline_pay\",\"offline_pay_name\":\"线下转账\",\"app_pay_type_desc\":\"微信小程序\","
															+ "\"distributor_name\":\"平台自营\",\"distributor_info\":{\"distributor_id\":0,\"name\":\"平台自营\"},"
															+ "\"items\":[],\"can_apply_aftersales\":0},\"tradeInfo\":{\"tradeId\":\"tx1\",\"orderId\":\"202311010001\","
															+ "\"tradeState\":\"NOTPAY\",\"totalFee\":9900,\"payDate\":\"\"}}}"),
									@ExampleObject(
											name = "success-no-trade",
											summary = "无交易行（tradeInfo []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":202311010001,\"tradeInfo\":[]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"ID缺少！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "凭证查无/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"凭证不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.offline_payment.get_info】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = true,
			description = "线下转账单 ID（**必填**；缺失/空白 → 422「ID缺少！」，数组取首值；非数字 → 422「凭证不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "order.offline_payment.get_info")
	@GetMapping(value = "/get_info", name = "线下转账详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> query = FlexibleHttpServletParameterMap.toObjectMap(request);
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(offlinePaymentGetInfoService.getInfo(companyId, query));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	/**
	 * Offline transfer review for {@code POST /api/v1/order/offline_payment/do_check}. Delegates to
	 * {@link OfflinePaymentDoCheckService#doCheck(long, long, String, String, Map)}.
	 *
	 * <p>On approval, the service completes persistence, moves the trade to {@code SUCCESS}, and publishes a
	 * trade-finish payload. Synchronous trade-finish listeners may bridge eligible mall orders to
	 * {@link NormalOrderPaySuccessDispatchPublisher}, which in the assembled application maps to Bus event name
	 * {@link OrdersDispatchEventNames#EVENT_NORMAL_ORDER_PAY_SUCCESS}. A refusal does not run that pay-success path.
	 */
	@Operation(
			summary = "线下转账审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 或 operator_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）；operator_type/mobile 宽松读 JWT（审核人=mobile，仅日志/存储）。"
							+ "**入参仅 @FlexibleBody body（query/form 参数不参与**，与同控制器其他端点不同）。"
							+ "id/order_id 宽松解析失败或 ≤0/空白/\"0\" → 嵌入 422「审核参数错误」；check_status 须 1 通过/2 拒绝（否则 422「审核状态错误」）；"
							+ "拒绝时 remark 必填（422「请输入审核说明」，码点截断 500）；bank_account_id ≤0/非法 → 422「请输入收款账户id」；"
							+ "pay_fee 键缺失或非数字 → 422「转账金额必须是数字」（通过时 HALF_UP 取整存分）。"
							+ "校验链：Redis 锁 offline_pay_check:{id} 占用 → 422「系统繁忙，请稍后再试」；转账单查无/公司不符/order_id 不符 → 422「审核数据不存在」；"
							+ "check_status≠0 → 422「订单已审核，请勿重复操作」；收款账户查无 → 422「收款账户不存在」；"
							+ "通过时交易单查无 → 422「交易单不存在」、非 NOTPAY → 422「更新已处理，不需要更新」、UPDATE 0 行 → 422「更新订单不存在」；"
							+ "其他运行时异常 → 422 原 message 或「操作失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 result=审核后重查 offline_payment 行（24 键，见 OrdersOfflinePaymentRow）。"
							+ "副作用（TransactionTemplate）：通过——UPDATE offline_payment（check_status=1/pay_fee/账户字段〔bank_account_name/no/bank_name/china_ums_no"
							+ " 取收款账户行覆写入参〕/付款 6 字段按 containsKey）+ orders_normal_orders.offline_payment_status=1 + trade NOTPAY→SUCCESS"
							+ "（trade_no=MMdd-当日序号，共享 Redis 计数 86400s）+ 流程日志「线下转账审核通过」「交易支付成功」+ **trade-finish 发布**"
							+ "（CSV-292 offline 发布器；同步监听可桥接商城订单 pay-success 异步扇出）；拒绝——UPDATE check_status=2/remark + offline_payment_status=2 + "
							+ "流程日志「线下转账审核拒绝」（**不发 trade-finish**）。流程日志事务提交后异步 Redis 队列；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.offline_payment.do_check) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.offline_payment.do_check",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "线下转账审核请求体（仅 body 通道；id/order_id/check_status/bank_account_id/pay_fee 必填，拒绝时 remark 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersOfflinePaymentDoCheckBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve",
														summary = "审核通过",
														value =
																"{\"id\":1,\"order_id\":\"202311010001\",\"check_status\":1,\"bank_account_id\":1,"
																		+ "\"pay_fee\":9900,\"pay_account_name\":\"张三\",\"pay_sn\":\"20231101123456\"}"),
												@ExampleObject(
														name = "refuse",
														summary = "审核拒绝（remark 必填）",
														value =
																"{\"id\":1,\"order_id\":\"202311010001\",\"check_status\":2,\"bank_account_id\":1,"
																		+ "\"pay_fee\":9900,\"remark\":\"凭证不清晰\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 result（24 键行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（审核参数错误 / 审核状态错误 / 请输入审核说明 /"
								+ " 请输入收款账户id / 转账金额必须是数字 / 系统繁忙，请稍后再试 / 审核数据不存在 / 订单已审核，请勿重复操作 /"
								+ " 收款账户不存在 / 交易单不存在 / 更新已处理，不需要更新 / 更新订单不存在 / 操作失败〔或原运行时异常 message〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOfflinePaymentDoCheckSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersOfflinePaymentDoCheckActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审核通过（data.result 24 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":{\"id\":1,\"order_id\":202311010001,"
															+ "\"company_id\":1,\"user_id\":1,\"shop_id\":0,\"distributor_id\":0,\"total_fee\":9900,"
															+ "\"pay_fee\":9900,\"check_status\":1,\"bank_account_id\":1,\"bank_account_name\":\"示例公司\","
															+ "\"bank_account_no\":\"6222020200112233445\",\"bank_name\":\"招商银行上海分行\","
															+ "\"china_ums_no\":\"102290000000\",\"pay_account_name\":\"张三\",\"pay_account_bank\":\"招商银行\","
															+ "\"pay_account_no\":\"6222020200112233445\",\"pay_sn\":\"20231101123456\","
															+ "\"voucher_pic\":\"[\\\"https://cdn.example.com/voucher.jpg\\\"]\",\"transfer_remark\":\"货款\","
															+ "\"operator_name\":\"13800000000\",\"remark\":null,\"create_time\":1700000000,\"update_time\":1700000000}}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "id/order_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"审核参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "重复审核（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已审核，请勿重复操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-busy",
											summary = "Redis 锁占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"系统繁忙，请稍后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.offline_payment.do_check】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id/operator_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常等锁阶段未包装异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.offline_payment.do_check")
	@PostMapping(value = "/do_check", name = "线下转账审核", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> doCheck(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = (body == null) ? new LinkedHashMap<>() : new LinkedHashMap<>(body);
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		String operatorName = "";
		if (attr instanceof Map<?, ?> jwt) {
			String ot = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
			operatorType = ot == null ? "" : ot;
			Object m = jwt.get("mobile");
			operatorName = m == null ? "" : String.valueOf(m);
		}
		Map<String, Object> resultRow =
				offlinePaymentDoCheckService.doCheck(companyId, operatorId, operatorType, operatorName, merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("result", resultRow);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出线下转账",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 或 operator_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "入参双通道：merged=query/form 参数先入 + @FlexibleBody body 后入（**同名键 body 覆盖 query/form**）；"
							+ "9 个可选过滤键（check_status/order_id/begin_date/end_date/user_mobile/pay_sn/pay_account_no/pay_account_bank/bank_account_name）："
							+ "check_status 非空白即解析（非数字 → 0）；其余 null/空白/\"0\"/0/false 跳过；日期走 DateExpressionParser（Asia/Shanghai，"
							+ "日期/日期时间/@epoch/now/today/yesterday/相对偏移，非法忽略）；user_mobile 查 user_id（查无 → 0 精确匹配通常空结果）；"
							+ "order_id 非数字忽略条件；其余 trim 精确匹配。"
							+ "**成功为裸 JSON {\"status\":true}（无 ApiResult code/msg/data 信封）**，语义=导出任务已入队。"
							+ "前置：COUNT=0 → 嵌入 422「导出有误,暂无数据导出」；COUNT>15000 → 嵌入 422「导出有误，最高导出15000条数据」。"
							+ "副作用：SELECT COUNT offline_payment + 会员手机号 lookup + **异步导出任务入队**"
							+ "（EXPORT_FILE_JOB_OFFLINE_PAYMENT，ASYNC Redis slow 队列，payload {type,company_id,operator_id,filter}）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.offline_payment.export_data) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.offline_payment.export_data",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出线下转账请求体（9 个可选过滤键；同名 query/form 参数等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersOfflinePaymentExportBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"check_status\":1,\"begin_date\":\"2023-11-01\",\"end_date\":\"2023-11-30 23:59:59\","
																			+ "\"user_mobile\":\"13800000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"status\":true}**（导出任务入队，无 code/msg 信封）。"
								+ "失败走 HTTP 200 Dingo 信封 {data:{message,status_code}}：422（导出有误,暂无数据导出 / 导出有误，最高导出15000条数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOfflinePaymentExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersOfflinePaymentExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（裸 JSON）",
											value = "{\"status\":true}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超 15000 条（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误，最高导出15000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.offline_payment.export_data】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id/operator_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化 IllegalStateException/Redis 入队异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.offline_payment.export_data")
	@PostMapping(value = "/export_data", name = "导出线下转账", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		offlinePaymentExportService.exportData(companyId, operatorId, merged);
		try {
			String json = objectMapper.writeValueAsString(Map.of("status", true));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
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

	private static long readOperatorIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object operatorIdObj = jwt.get("operator_id");
		if (operatorIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
