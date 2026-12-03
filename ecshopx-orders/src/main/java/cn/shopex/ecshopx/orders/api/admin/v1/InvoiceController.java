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

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersBaiwangInvoiceSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersBaiwangInvoiceSettingSetBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersBaiwangInvoiceSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceProtocolGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceProtocolSetBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceProtocolSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceResendBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceResendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceRetryFailedBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceRetryFailedSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSettingSetBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateRemarkActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateRemarkBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateRemarkSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.invoice.BaiwangInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceRetryFailedService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceProtocolService;
import cn.shopex.ecshopx.companys.service.setting.InvoiceSettingRedisService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceLogListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-订单发票", description = "订单发票列表/详情/更新/日志/重发/重试/开票配置/百旺配置/发票协议（orders admin invoice）")
@RestController("ordersAdminV1Invoice")
@RequestMapping("/api/v1/order/invoice")
public class InvoiceController {

	private final BaiwangInvoiceSettingService baiwangInvoiceSettingService;
	private final OrderInvoiceProtocolService orderInvoiceProtocolService;
	private final InvoiceResendEmailService invoiceResendEmailService;
	private final InvoiceRetryFailedService invoiceRetryFailedService;
	private final OrderInvoiceSettingService orderInvoiceSettingService;
	private final InvoiceSettingRedisService invoiceSettingRedisService;
	private final OrderInvoiceUpdateService orderInvoiceUpdateService;
	private final OrderInvoiceDetailService orderInvoiceDetailService;
	private final OrderInvoiceListService orderInvoiceListService;
	private final OrderInvoiceLogListService orderInvoiceLogListService;

	public InvoiceController(BaiwangInvoiceSettingService baiwangInvoiceSettingService,
			OrderInvoiceProtocolService orderInvoiceProtocolService,
			InvoiceResendEmailService invoiceResendEmailService,
			InvoiceRetryFailedService invoiceRetryFailedService,
			OrderInvoiceSettingService orderInvoiceSettingService,
			InvoiceSettingRedisService invoiceSettingRedisService,
			OrderInvoiceUpdateService orderInvoiceUpdateService,
			OrderInvoiceDetailService orderInvoiceDetailService,
			OrderInvoiceListService orderInvoiceListService,
			OrderInvoiceLogListService orderInvoiceLogListService) {
		this.baiwangInvoiceSettingService = baiwangInvoiceSettingService;
		this.orderInvoiceProtocolService = orderInvoiceProtocolService;
		this.invoiceResendEmailService = invoiceResendEmailService;
		this.invoiceRetryFailedService = invoiceRetryFailedService;
		this.orderInvoiceSettingService = orderInvoiceSettingService;
		this.invoiceSettingRedisService = invoiceSettingRedisService;
		this.orderInvoiceUpdateService = orderInvoiceUpdateService;
		this.orderInvoiceDetailService = orderInvoiceDetailService;
		this.orderInvoiceListService = orderInvoiceListService;
		this.orderInvoiceLogListService = orderInvoiceLogListService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "订单发票列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参 query 15 键（服务从 request.getParameter 读取）：page（缺省 1；非数字/空白 → 1；<1 → 1）、"
							+ "**pageSize**（camelCase；缺省 20；非数字/空白 → 20；<1 → 20；上限 200）；"
							+ "13 过滤键（trim 非空白才生效）：regionauth_id（数字精确，非数字按字符串绑定比较）、order_id（LIKE 模糊，转义 %_\\）、"
							+ "mobile/invoice_type_code/invoice_apply_bn/invoice_source/invoice_status/user_card_code/email（精确）、"
							+ "company_title（LIKE 模糊，转义）、start_time/end_time（create_time >=/<= 字符串绑定）、distributor_id（order_shop_id 精确）。无 body。"
							+ "查询 orders_invoice（company_id + 过滤，ORDER BY id DESC，MyBatis-Plus 分页）+ 联查富化（商品行/区域名/会员/店铺名/订单归属）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 {list,total_count}："
							+ "total_count=selectCount **全局总数**（非当前页行数）；list 元素恒 41 键（36 列 + invoice_items〔行 19 键〕/regionauth_name/"
							+ "user_mobile/user_card_code〔覆写〕/distributor_name〔空白/0 → 自营，查无 → -〕/order_holder）；空页 {list:[],total_count:0}。"
							+ "副作用：无（只读 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。本端点无业务 422 文案（过滤宽松解析）。"
							+ "@Activated(get.invoice.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "get.invoice.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 {list,total_count}（total_count 为全局总数）。"
								+ "本端点无业务 422 文案；@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceListSuccessEnvelopeDoc.class,
													OrdersInvoiceListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中列表（行 41 键，invoice_items 行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"invoice_apply_bn\":\"202311010001\",\"user_id\":1,"
															+ "\"company_id\":1,\"regionauth_id\":0,\"order_id\":\"202311010001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91310000MA1FL0000X\","
															+ "\"company_address\":\"上海市示例路 1 号\",\"company_telephone\":\"021-00000000\","
															+ "\"bank_name\":\"示例银行上海分行\",\"bank_account\":\"6222000000000000\",\"email\":\"user@example.com\","
															+ "\"mobile\":\"13800000000\",\"invoice_status\":\"pending\",\"try_times\":0,\"invoice_amount\":9900,"
															+ "\"invoice_file_url\":null,\"invoice_file_url_red\":null,\"invoice_method\":\"online\",\"invoice_source\":\"user\","
															+ "\"remark\":null,\"is_oms\":0,\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"invoice_type_code\":\"02\",\"end_time\":null,\"close_aftersales_time\":null,"
															+ "\"query_content\":null,\"red_content\":null,\"serial_no\":null,\"red_serial_no\":null,\"red_apply_bn\":null,"
															+ "\"order_shop_id\":\"0\",\"user_card_code\":\"\","
															+ "\"invoice_items\":[{\"id\":1,\"user_id\":1,\"company_id\":1,\"invoice_id\":1,"
															+ "\"invoice_apply_bn\":\"202311010001\",\"order_id\":\"202311010001\",\"oid\":\"1\",\"item_name\":\"示例商品\","
															+ "\"item_bn\":\"BN001\",\"main_img\":\"https://example.com/item.jpg\",\"spec_info\":null,\"item_spec_desc\":null,"
															+ "\"num\":1,\"amount\":9900,\"invoice_tax_rate\":\"13%\",\"original_num\":1,\"original_amount\":9900,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000}],"
															+ "\"regionauth_name\":\"\",\"user_mobile\":\"13800000000\",\"distributor_name\":\"自营\",\"order_holder\":\"self\"}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空页（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【get.invoice.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
				description = "页码（可选，缺省 1；非数字/空白 → 1；<1 → 1）",
				schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
				description = "每页行数（**camelCase**；可选，缺省 20；非数字/空白 → 20；<1 → 20；上限 200）",
				schema = @Schema(type = "string", defaultValue = "20"), example = "20"),
		@Parameter(in = ParameterIn.QUERY, name = "regionauth_id", required = false,
				description = "区域 ID 过滤（可选；trim 非空白生效；数字精确匹配，非数字按字符串绑定比较）",
				schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
				description = "订单号过滤（可选；LIKE %v% 模糊匹配，转义 %_\\）",
				schema = @Schema(type = "string"), example = "202311010001"),
		@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
				description = "手机号过滤（可选；发票行 mobile 精确匹配）",
				schema = @Schema(type = "string"), example = "13800000000"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_type_code", required = false,
				description = "开票类型编码过滤（可选；精确匹配，01 增值税专用 / 02 增值税普通）",
				schema = @Schema(type = "string"), example = "02"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_apply_bn", required = false,
				description = "发票申请单号过滤（可选；精确匹配）",
				schema = @Schema(type = "string"), example = "202311010001"),
		@Parameter(in = ParameterIn.QUERY, name = "company_title", required = false,
				description = "公司抬头过滤（可选；LIKE %v% 模糊匹配，转义 %_\\）",
				schema = @Schema(type = "string"), example = "示例科技"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_source", required = false,
				description = "开票来源过滤（可选；精确匹配，user 客户端 / oms）",
				schema = @Schema(type = "string"), example = "user"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_status", required = false,
				description = "开票状态过滤（可选；精确匹配，pending/inProgress/success/waste/failed）",
				schema = @Schema(type = "string"), example = "pending"),
		@Parameter(in = ParameterIn.QUERY, name = "start_time", required = false,
				description = "创建时间起（可选；create_time >= 值，字符串绑定比较）",
				schema = @Schema(type = "string"), example = "1700000000"),
		@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
				description = "创建时间止（可选；create_time <= 值，字符串绑定比较）",
				schema = @Schema(type = "string"), example = "1700086400"),
		@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
				description = "店铺 ID 过滤（可选；order_shop_id 精确匹配）",
				schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "user_card_code", required = false,
				description = "用户卡号过滤（可选；发票行 user_card_code 精确匹配）",
				schema = @Schema(type = "string"), example = ""),
		@Parameter(in = ParameterIn.QUERY, name = "email", required = false,
				description = "电子邮箱过滤（可选；精确匹配）",
				schema = @Schema(type = "string"), example = "user@example.com")
	})
	@Activated(routeAlias = "get.invoice.list")
	@GetMapping(value = "/list", name = "订单发票列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInvoiceList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(orderInvoiceListService.getInvoiceList(companyId, request));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "订单发票详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参仅 path id：trim 非空白 + Long.parseLong，空白/非数字/发票查无（id+company_id）→ 嵌入 422「OrdersBundle/Order.invoice_not_found」（i18n 键文案）。无 query/body。"
							+ "编排：发票行 36 列视图 → 会员 mobile/card_code 覆写 → 发票商品行（invoice_id+company_id，id 升序）→ "
							+ "order_id 空白/非数字/订单 bundle 构建失败/orderInfo 缺失 → 422「OrdersBundle/Order.order_not_found」→ "
							+ "行富化 item_id/main_img/item_spec_desc（运费行 shippingFeeLine/shippingFeeLine888 主图换运费图）→ "
							+ "refundDetail（order_id 空白/\"0\" → []；否则 itemRefundFee/itemsAftersales 按 item_id 聚合，各自空 → []）→ "
							+ "invoice_status=pending 时重算行 amount/num（original-退款）并覆写顶层 invoice_amount/refund_fee；非 pending 行/顶层退款恒 0 → "
							+ "invoices 蓝票（query_content）/红票（red_content）各至多 1 条 4 键。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 41 键（36 列 + user_mobile/refundDetail/refund_fee/invoices/invoice_items；"
							+ "invoice_items 行恒 22 键）。"
							+ "副作用：无（只读 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。本方法无 @Activated。",
			operationId = "order.invoice.info.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 41 键发票详情。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：OrdersBundle/Order.invoice_not_found"
								+ "（id 空白/非数字/发票查无）/ OrdersBundle/Order.order_not_found（order_id 空白/非数字/bundle 失败/orderInfo 缺失）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情命中（data 41 键；pending 未退款路径，行 22 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"202311010001\",\"user_id\":1,"
															+ "\"company_id\":1,\"regionauth_id\":0,\"order_id\":\"202311010001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91310000MA1FL0000X\","
															+ "\"company_address\":\"上海市示例路 1 号\",\"company_telephone\":\"021-00000000\","
															+ "\"bank_name\":\"示例银行上海分行\",\"bank_account\":\"6222000000000000\",\"email\":\"user@example.com\","
															+ "\"mobile\":\"13800000000\",\"invoice_status\":\"pending\",\"try_times\":0,\"invoice_amount\":9900,"
															+ "\"invoice_file_url\":null,\"invoice_file_url_red\":null,\"invoice_method\":\"online\",\"invoice_source\":\"user\","
															+ "\"remark\":null,\"is_oms\":0,\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"invoice_type_code\":\"02\",\"end_time\":null,\"close_aftersales_time\":null,"
															+ "\"query_content\":null,\"red_content\":null,\"serial_no\":null,\"red_serial_no\":null,\"red_apply_bn\":null,"
															+ "\"order_shop_id\":\"0\",\"user_card_code\":\"\",\"user_mobile\":\"13800000000\","
															+ "\"refundDetail\":{\"itemRefundFee\":[],\"itemsAftersales\":[]},\"refund_fee\":0,\"invoices\":[],"
															+ "\"invoice_items\":[{\"id\":1,\"user_id\":1,\"company_id\":1,\"invoice_id\":1,"
															+ "\"invoice_apply_bn\":\"202311010001\",\"order_id\":\"202311010001\",\"oid\":\"1\",\"item_name\":\"示例商品\","
															+ "\"item_bn\":\"BN001\",\"main_img\":\"https://example.com/item.jpg\",\"spec_info\":null,\"item_spec_desc\":\"\","
															+ "\"num\":1,\"amount\":9900,\"invoice_tax_rate\":\"13%\",\"original_num\":1,\"original_amount\":9900,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"item_id\":1,\"refund_fee\":0,\"refund_num\":0}]}}"),
									@ExampleObject(
											name = "fail-invoice-notfound",
											summary = "id 空白/非数字/发票查无（嵌入 422，i18n 键文案）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.invoice_not_found\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-notfound",
											summary = "订单号空白/非数字/bundle 失败（嵌入 422，i18n 键文案）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.order_not_found\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/info/{id}", name = "订单发票详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInvoiceDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "发票行 ID（path 必填；trim 后 Long.parseLong，空白/非数字/查无 → 嵌入 422「OrdersBundle/Order.invoice_not_found」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(orderInvoiceDetailService.getInvoiceDetail(companyId, id));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "订单发票更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」；**operator_id 严格读取**（缺失/null/非数字同样 → 未登录），"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参：path id 必填（trim 空白/非数字/发票查无〔id+company_id〕→ 嵌入 422「OrdersBundle/Order.invoice_not_found」i18n 键文案）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "**部分更新**：COLS_ORDER 36 列除 id/update_time 外 34 列均可选更新（仅出现且非 null 的键生效）；"
							+ "数字列 user_id/company_id/regionauth_id/try_times/invoice_amount/is_oms/create_time/end_time/close_aftersales_time "
							+ "非数字 → 422「参数类型错误」；其余列原样存储。"
							+ "订单校验：发票 order_id 首段非数字/订单查无 → 422「订单号为{首段}的订单不存在」；"
							+ "订单 CANCEL（含 NOTPAY 超时合成取消）→ 422「订单已取消，无法修改发票信息」。"
							+ "merged 为空 → 不写库原样返回当前行；更新 0 行 → 422「未查询到更新数据」；订单状态同步 0 行 → 422「订单不存在」；"
							+ "日志序列化失败 → 422「记录发票日志失败」；selectById 重读查无（极端竞态）→ data=[] 空数组。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 36 列更新后重读行视图（无富化键）。"
							+ "副作用（无 @Transactional 现实现）：UPDATE orders_invoice 白名单列 + update_time + "
							+ "UPDATE orders_normal_orders.invoice_status（取本次 invoice_status 或原值）/update_time + "
							+ "INSERT orders_invoice_log（operator_type=user，12 键差异日志）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(get.invoice.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "get.invoice.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "订单发票更新请求体（部分更新，34 列均可选；可改经 query/form 传递；JSON body 同名键覆盖 query/form；body 可省〔空 merged 不写库〕）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-title",
														summary = "改抬头与税号",
														value = "{\"company_title\":\"示例科技（上海）有限公司\",\"company_tax_number\":\"91310000MA1FL0000X\"}"),
												@ExampleObject(
														name = "body-status",
														summary = "改开票状态（同步订单 invoice_status）",
														value = "{\"invoice_status\":\"success\",\"invoice_file_url\":\"https://example.com/invoice.pdf\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 36 列更新后行视图（重读查无 → []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：OrdersBundle/Order.invoice_not_found /"
								+ " 订单号为{首段}的订单不存在 / 订单已取消，无法修改发票信息 / 参数类型错误 / 未查询到更新数据 / 订单不存在 / 记录发票日志失败。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoiceUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 36 列，update_time 本次写入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"202311010001\",\"user_id\":1,"
															+ "\"company_id\":1,\"regionauth_id\":0,\"order_id\":\"202311010001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技（上海）有限公司\",\"company_tax_number\":\"91310000MA1FL0000X\","
															+ "\"company_address\":\"上海市示例路 1 号\",\"company_telephone\":\"021-00000000\","
															+ "\"bank_name\":\"示例银行上海分行\",\"bank_account\":\"6222000000000000\",\"email\":\"user@example.com\","
															+ "\"mobile\":\"13800000000\",\"invoice_status\":\"success\",\"try_times\":0,\"invoice_amount\":9900,"
															+ "\"invoice_file_url\":\"https://example.com/invoice.pdf\",\"invoice_file_url_red\":null,"
															+ "\"invoice_method\":\"online\",\"invoice_source\":\"user\",\"remark\":null,\"is_oms\":0,"
															+ "\"create_time\":1700000000,\"update_time\":1700000100,\"invoice_type_code\":\"02\",\"end_time\":null,"
															+ "\"close_aftersales_time\":null,\"query_content\":null,\"red_content\":null,\"serial_no\":null,"
															+ "\"red_serial_no\":null,\"red_apply_bn\":null,\"order_shop_id\":\"0\",\"user_card_code\":null}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 空白/非数字/发票查无（嵌入 422，i18n 键文案）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.invoice_not_found\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-canceled",
											summary = "订单已取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已取消，无法修改发票信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "数字列非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【get.invoice.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 或 operator_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "invoice_apply_bn", required = false, description = "发票申请单号（query/form 通道；可选，原样存储；JSON body 同名键优先覆盖）", schema = @Schema(type = "string"), example = "202311010001"),
		@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false, description = "用户 ID（query/form 通道；可选，数字，非数字 → 422「参数类型错误」）", schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "company_id", required = false, description = "公司 ID（query/form 通道；可选，用户可更新列，数字）", schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "regionauth_id", required = false, description = "区域 ID（query/form 通道；可选，数字）", schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false, description = "订单号（query/form 通道；可选，字符串原样存储）", schema = @Schema(type = "string"), example = "202311010001"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_type", required = false, description = "开票类型（query/form 通道；可选，enterprise/individual，原样存储）", schema = @Schema(type = "string"), example = "enterprise"),
		@Parameter(in = ParameterIn.QUERY, name = "company_title", required = false, description = "公司抬头（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "示例科技有限公司"),
		@Parameter(in = ParameterIn.QUERY, name = "company_tax_number", required = false, description = "公司税号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "91310000MA1FL0000X"),
		@Parameter(in = ParameterIn.QUERY, name = "company_address", required = false, description = "公司地址（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "上海市示例路 1 号"),
		@Parameter(in = ParameterIn.QUERY, name = "company_telephone", required = false, description = "公司电话（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "021-00000000"),
		@Parameter(in = ParameterIn.QUERY, name = "bank_name", required = false, description = "开户银行（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "示例银行上海分行"),
		@Parameter(in = ParameterIn.QUERY, name = "bank_account", required = false, description = "开户账号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "6222000000000000"),
		@Parameter(in = ParameterIn.QUERY, name = "email", required = false, description = "电子邮箱（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "user@example.com"),
		@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false, description = "手机号码（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "13800000000"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_status", required = false, description = "开票状态（query/form 通道；可选，原样存储；同步覆写订单 invoice_status）", schema = @Schema(type = "string"), example = "success"),
		@Parameter(in = ParameterIn.QUERY, name = "try_times", required = false, description = "重试次数（query/form 通道；可选，整数）", schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_amount", required = false, description = "开票金额（分；query/form 通道；可选，整数）", schema = @Schema(type = "string"), example = "9900"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_file_url", required = false, description = "发票文件地址（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "https://example.com/invoice.pdf"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_file_url_red", required = false, description = "红票文件地址（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "https://example.com/invoice-red.pdf"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_method", required = false, description = "开票方式（query/form 通道；可选，online/offline，原样存储）", schema = @Schema(type = "string"), example = "online"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_source", required = false, description = "开票来源（query/form 通道；可选，user/oms，原样存储）", schema = @Schema(type = "string"), example = "user"),
		@Parameter(in = ParameterIn.QUERY, name = "remark", required = false, description = "备注（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = ""),
		@Parameter(in = ParameterIn.QUERY, name = "is_oms", required = false, description = "是否推送 OMS（query/form 通道；可选，整数 0/1）", schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "create_time", required = false, description = "创建时间（query/form 通道；可选，Unix 秒整数）", schema = @Schema(type = "string"), example = "1700000000"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_type_code", required = false, description = "开票类型编码（query/form 通道；可选，01/02，原样存储）", schema = @Schema(type = "string"), example = "02"),
		@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false, description = "订单完成时间（query/form 通道；可选，Unix 秒整数）", schema = @Schema(type = "string"), example = "1700000000"),
		@Parameter(in = ParameterIn.QUERY, name = "close_aftersales_time", required = false, description = "售后截止时间（query/form 通道；可选，Unix 秒整数）", schema = @Schema(type = "string"), example = "1700604800"),
		@Parameter(in = ParameterIn.QUERY, name = "query_content", required = false, description = "蓝票查询内容（query/form 通道；可选，JSON 文本原样存储）", schema = @Schema(type = "string")),
		@Parameter(in = ParameterIn.QUERY, name = "red_content", required = false, description = "冲红内容（query/form 通道；可选，JSON 文本原样存储）", schema = @Schema(type = "string")),
		@Parameter(in = ParameterIn.QUERY, name = "serial_no", required = false, description = "发票流水号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "031002100111"),
		@Parameter(in = ParameterIn.QUERY, name = "red_serial_no", required = false, description = "红冲流水号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string")),
		@Parameter(in = ParameterIn.QUERY, name = "red_apply_bn", required = false, description = "红冲申请单号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string")),
		@Parameter(in = ParameterIn.QUERY, name = "order_shop_id", required = false, description = "订单店铺 ID（query/form 通道；可选，字符串原样存储）", schema = @Schema(type = "string"), example = "0"),
		@Parameter(in = ParameterIn.QUERY, name = "user_card_code", required = false, description = "用户卡号（query/form 通道；可选，原样存储）", schema = @Schema(type = "string"), example = "")
	})
	@Activated(routeAlias = "get.invoice.update")
	@PostMapping(value = "/update/{id}", name = "订单发票更新", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> updateInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "发票行 ID（path 必填；trim 空白/非数字/查无 → 嵌入 422「OrdersBundle/Order.invoice_not_found」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		return ApiResult.ok(orderInvoiceUpdateService.updateInvoice(companyId, operatorId, id, merged));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "发票备注更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」；**operator_id 严格读取**（缺失/null/非数字同样 → 未登录），"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参：path id 必填（trim 空白/非数字/发票查无〔id+company_id〕→ 嵌入 422「OrdersBundle/Order.invoice_not_found」i18n 键文案）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "**仅读取 remark 一个键**：缺失/null → 空串（即清空备注），否则 String.valueOf 原样字符串化，无类型/长度/枚举校验。"
							+ "**不校验订单状态、不校验发票状态**（区别于 /update/{id}）。"
							+ "更新 0 行 → 422「未查询到更新数据」；日志序列化失败 → 422「记录发票日志失败」；"
							+ "第二次同条件 selectOne 查无（极端竞态）→ data=[] 空数组；重读 selectById（**不带 company_id 过滤**）查无 → 36 键全 null 对象。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 36 列更新后重读行视图（无富化键）。"
							+ "副作用（无 @Transactional 现实现）：UPDATE orders_invoice SET remark, update_time WHERE id+company_id + "
							+ "INSERT orders_invoice_log（**operator_type=system**，user_id=行 user_id 或 1，"
							+ "payload 固定 title/remark=更新发票备注、params=[]、result={field:remark,name:备注,oldValue,newValue}）；"
							+ "不同步订单表；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(get.invoice.update.remark) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "get.invoice.update.remark",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "发票备注更新请求体（仅 remark 一个键，可选；缺失/null → 空串即清空备注；可改经 query/form 传递；JSON body 同名键覆盖 query/form；body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceUpdateRemarkBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-set",
														summary = "设置备注",
														value = "{\"remark\":\"已与买家确认抬头信息\"}"),
												@ExampleObject(
														name = "body-clear",
														summary = "清空备注（空串；省略 remark 键效果相同）",
														value = "{\"remark\":\"\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 36 列更新后行视图（重读查无 → 36 键全 null 对象；两次读之间查无 → []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：OrdersBundle/Order.invoice_not_found /"
								+ " 未查询到更新数据 / 记录发票日志失败。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceUpdateRemarkSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoiceUpdateRemarkActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 36 列，remark 本次写入、update_time 本次写入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"202311010001\",\"user_id\":1,"
															+ "\"company_id\":1,\"regionauth_id\":0,\"order_id\":\"202311010001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91310000MA1FL0000X\","
															+ "\"company_address\":\"上海市示例路 1 号\",\"company_telephone\":\"021-00000000\","
															+ "\"bank_name\":\"示例银行上海分行\",\"bank_account\":\"6222000000000000\",\"email\":\"user@example.com\","
															+ "\"mobile\":\"13800000000\",\"invoice_status\":\"success\",\"try_times\":0,\"invoice_amount\":9900,"
															+ "\"invoice_file_url\":\"https://example.com/invoice.pdf\",\"invoice_file_url_red\":null,"
															+ "\"invoice_method\":\"online\",\"invoice_source\":\"user\",\"remark\":\"已与买家确认抬头信息\",\"is_oms\":0,"
															+ "\"create_time\":1700000000,\"update_time\":1700000100,\"invoice_type_code\":\"02\",\"end_time\":null,"
															+ "\"close_aftersales_time\":null,\"query_content\":null,\"red_content\":null,\"serial_no\":null,"
															+ "\"red_serial_no\":null,\"red_apply_bn\":null,\"order_shop_id\":\"0\",\"user_card_code\":null}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 空白/非数字/发票查无（嵌入 422，i18n 键文案）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.invoice_not_found\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-norows",
											summary = "更新 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【get.invoice.update.remark】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 或 operator_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "remark", required = false, description = "备注（query/form 通道；可选；缺失/null → 空串即清空备注；任意值 String.valueOf 原样存储；JSON body 同名键优先覆盖）", schema = @Schema(type = "string"), example = "已与买家确认抬头信息")
	})
	@Activated(routeAlias = "get.invoice.update.remark")
	@PostMapping(value = "/updateremark/{id}", name = "发票备注更新", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> updateInvoiceRemark(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "id", required = true,
					description = "发票行 ID（path 必填；trim 空白/非数字/查无 → 嵌入 422「OrdersBundle/Order.invoice_not_found」）",
					schema = @Schema(type = "string"), example = "1")
			@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object raw = merged.get("remark");
		String remark = (raw == null) ? "" : String.valueOf(raw);
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		return ApiResult.ok(orderInvoiceUpdateService.updateInvoiceRemark(companyId, operatorId, id, remark));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发票日志列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参 query 3 键（服务从 request.getParameter 读取）：invoice_id（trim；缺失/空白/非数字/发票查无〔id+company_id〕→ "
							+ "**空载荷 {list:[],total_count:0}，不报错**）、page（缺省 1；非数字/空白 → 1；<1 → 1）、"
							+ "page_size（缺省 20；非数字/空白 → 20；<1 → 20；上限 200）。无 body。"
							+ "查询 orders_invoice_log（invoice_id 过滤，ORDER BY id DESC，MyBatis-Plus 分页）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 {list,total_count}："
							+ "total_count=该发票日志全局总数（selectCount）；list 元素恒 8 键（id/invoice_id/operator_type/user_id/operator_id/"
							+ "operator_content〔JSON 文本，null/空白 → null〕/create_time/update_time）。"
							+ "副作用：无（只读 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。本端点无业务 422 文案。本方法无 @Activated。",
			operationId = "order.invoice.log.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 {list,total_count}；"
								+ "invoice_id 无效/发票查无 → {list:[],total_count:0}（不报错）。本端点无业务 422 文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersInvoiceLogListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中日志（行 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"invoice_id\":1,\"operator_type\":\"user\","
															+ "\"user_id\":1,\"operator_id\":1,\"operator_content\":null,\"create_time\":1700000000,"
															+ "\"update_time\":1700000000}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "invoice_id 无效/发票查无/空页（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "invoice_id", required = false,
				description = "发票行 ID（query；trim；缺失/空白/非数字/发票查无 → 空载荷 {list:[],total_count:0}，不报错）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
				description = "页码（可选，缺省 1；非数字/空白 → 1；<1 → 1）",
				schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
				description = "每页行数（可选，缺省 20；非数字/空白 → 20；<1 → 20；上限 200）",
				schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	})
	@GetMapping(value = "/log/list", name = "发票日志列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInvoiceLogList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(orderInvoiceLogListService.getInvoiceLogList(companyId, request));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "重发邮件",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 2 用户键均必填：id（发票行 ID；null/\"\"/\"0\" → 嵌入 422 i18n「必要参数缺失」；trim 后非数字/发票查无〔id+company_id〕→ "
							+ "422 i18n「OrdersBundle/Order.invoice_not_found」）、confirm_email（收件邮箱；null/\"\"/\"0\" → 422「必要参数缺失」；trim 后发送，无格式校验）。"
							+ "loose 空判定：null/\"\"/\"0\" 视为空，**纯空白串不算空**。"
							+ "invoice_status≠success 或 invoice_file_url null/空白/\"0\" → 422 i18n「发票未开成功或没有发票文件」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：异步分发发票邮件任务（收件邮箱/发票文件 URL/company_id/固定主题「您的电子发票已生成」；"
							+ "**publish 异常吞掉仅记日志，仍返回成功**）；无 DB 写；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.resend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重发发票邮件请求体（id/confirm_email 均必填；可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 2 键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceResendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":\"1\",\"confirm_email\":\"user@example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（邮件任务分发异常吞掉仍成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：必要参数缺失 /"
								+ " OrdersBundle/Order.invoice_not_found（id 非数字/发票查无）/ 发票未开成功或没有发票文件（均 i18n 键文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceResendSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重发成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "id/confirm_email 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"必要参数缺失\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非数字/发票查无（嵌入 422，i18n 键文案）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.invoice_not_found\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-success",
											summary = "发票未开成功或无文件（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票未开成功或没有发票文件\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
				description = "发票行 ID（query/form 通道；业务必填，null/\"\"/\"0\" → 嵌入 422「必要参数缺失」；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "confirm_email", required = false,
				description = "收件邮箱（query/form 通道；业务必填，null/\"\"/\"0\" → 嵌入 422「必要参数缺失」；trim 后发送，无格式校验）",
				schema = @Schema(type = "string"), example = "user@example.com")
	})
	@PostMapping(value = "/resend", name = "重发邮件", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> resendInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		invoiceResendEmailService.resendInvoice(companyId, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "重新开票",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」；**operator_id 严格读取**（缺失/null/非数字同样 → 未登录），"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 1 用户键：invoice_id（必填；null/trim 空白/\"0\" → 嵌入 422「发票ID缺失（invoice_id）」；"
							+ "非数字/发票查无〔id+company_id〕→ 422「发票不存在」；invoice_status≠failed → 422「发票状态不能重新开票」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：UPDATE orders_invoice SET invoice_status=pending/try_times=原值+1（按 id；0 行 → 422「重新开票失败」）"
							+ "+ INSERT orders_invoice_log（admin/重新开票/发票快照；日志写入异常吞掉仅记日志）；"
							+ "后续开票由 pending 状态的既有开票流程拾取（本方法不直接 dispatch）；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.retryFailed",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重新开票请求体（invoice_id 必填；可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 invoice_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceRetryFailedBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"invoice_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：发票ID缺失（invoice_id）/"
								+ " 发票不存在（非数字/查无）/ 发票状态不能重新开票 / 重新开票失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceRetryFailedSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重新开票成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "invoice_id 缺失/空白/\"0\"（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票ID缺失（invoice_id）\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "非数字/发票查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "invoice_status≠failed（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票状态不能重新开票\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 或 operator_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "invoice_id", required = false,
				description = "发票行 ID（query/form 通道；业务必填，null/trim 空白/\"0\" → 嵌入 422「发票ID缺失（invoice_id）」；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "1")
	})
	@PostMapping(value = "/retryFailedInvoice", name = "重新开票", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> retryFailedInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		invoiceRetryFailedService.retryFailedInvoice(companyId, operatorId, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "开票配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "无 query/body 入参。只读 Redis 键 InvoiceSetting:{company_id}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态："
							+ "① 非空 JSON 对象 → 11 键上限透传（写侧白名单 invoice_status/invoice_limit/invoice_method/freight_invoice/freight_name/"
							+ "apply_type/invoice_open_term/special_invoice/apply_node/invoice_seller_type/freight_tax_rate，仅写入出现且非 null 的键）；"
							+ "② 未设置/空白/非对象/空对象/读取或解析异常 → data=[] 空数组。"
							+ "本端点无业务 422 文案（Redis/解析异常均归一为空数组）。"
							+ "副作用：无（只读 Redis；GET 不触发 @ShopLog 操作员日志；无异步/第三方/DB）。本方法无 @Activated。",
			operationId = "order.invoice.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 两形态：11 键上限配置对象 / [] 空数组"
								+ "（未设置/非对象/空对象/读取或解析异常）。本端点无业务 422 文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersInvoiceSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置命中（11 键上限透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoice_status\":\"1\",\"invoice_limit\":\"order\","
															+ "\"invoice_method\":\"online\",\"freight_invoice\":\"1\",\"freight_name\":\"运费\",\"apply_type\":\"1\","
															+ "\"invoice_open_term\":30,\"special_invoice\":\"1\",\"apply_node\":\"1\",\"invoice_seller_type\":\"1\","
															+ "\"freight_tax_rate\":6}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置/异常（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/setting", name = "开票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Object payload = invoiceSettingRedisService.getInvoiceSetting(companyId);
		return ApiResult.ok(payload);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "设置开票配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 11 白名单键（10 必填 + freight_name 可选），按序校验，失败文案均带前缀「设置开票配置出错:」："
							+ "invoice_status（\"1\"/\"0」）、invoice_limit（item/order 忽略大小写）、invoice_method（offline/online）、freight_invoice（\"1\"/\"2\"）、"
							+ "apply_type/special_invoice/apply_node/invoice_seller_type（均 \"1\"/\"2\"）、invoice_open_term（非负整数归一 long）、"
							+ "freight_tax_rate（BigDecimal 0..100）；freight_name 允许为空（开票行缺省「运费」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：写 Redis 键 InvoiceSetting:{company_id}（仅存储出现且非 null 的白名单键；JSON 序列化失败 → 422「companys 发票选项设置 JSON 序列化失败」；"
							+ "Redis 写入失败 → 422「companys 发票选项设置 Redis 写入失败」）；无 DB/异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置开票配置请求体（10 键必填 + freight_name 可选；可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 10 必填键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"invoice_status\":\"1\",\"invoice_limit\":\"order\",\"invoice_method\":\"online\","
																	+ "\"freight_invoice\":\"1\",\"freight_name\":\"运费\",\"apply_type\":\"1\",\"invoice_open_term\":30,"
																	+ "\"special_invoice\":\"1\",\"apply_node\":\"1\",\"invoice_seller_type\":\"1\",\"freight_tax_rate\":6}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：设置开票配置出错:是否启用开票功能必填 /"
								+ " 设置开票配置出错:开票维度必填 / 设置开票配置出错:开票渠道必填 / 设置开票配置出错:运费是否开票必填 /"
								+ " 设置开票配置出错:开票申请方式必填 / 设置开票配置出错:可开票期限应为正整数 / 设置开票配置出错:专用发票展示必填 /"
								+ " 设置开票配置出错:申请开票节点必填 / 设置开票配置出错:开票方类型必填 / 设置开票配置出错:运费税率最小为0，最大为100的整数 /"
								+ " companys 发票选项设置 JSON 序列化失败 / companys 发票选项设置 Redis 写入失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceSettingSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-invoice-status",
											summary = "invoice_status 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"设置开票配置出错:是否启用开票功能必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-open-term",
											summary = "可开票期限非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"设置开票配置出错:可开票期限应为正整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 写入失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"companys 发票选项设置 Redis 写入失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "invoice_status", required = false,
				description = "是否启用开票功能（query/form 通道；业务必填 \"1\"/\"0\"；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_limit", required = false,
				description = "开票维度（query/form 通道；业务必填 item/order 忽略大小写）",
				schema = @Schema(type = "string"), example = "order"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_method", required = false,
				description = "开票渠道（query/form 通道；业务必填 offline/online）",
				schema = @Schema(type = "string"), example = "online"),
		@Parameter(in = ParameterIn.QUERY, name = "freight_invoice", required = false,
				description = "运费是否开票（query/form 通道；业务必填 \"1\"/\"2\"）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "freight_name", required = false,
				description = "运费开票行名称（query/form 通道；可选，允许为空，缺省展示「运费」）",
				schema = @Schema(type = "string"), example = "运费"),
		@Parameter(in = ParameterIn.QUERY, name = "apply_type", required = false,
				description = "开票申请方式（query/form 通道；业务必填 \"1\"/\"2\"）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_open_term", required = false,
				description = "可开票期限（query/form 通道；业务必填非负整数，天）",
				schema = @Schema(type = "string"), example = "30"),
		@Parameter(in = ParameterIn.QUERY, name = "special_invoice", required = false,
				description = "专用发票展示（query/form 通道；业务必填 \"1\"/\"2\"）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "apply_node", required = false,
				description = "申请开票节点（query/form 通道；业务必填 \"1\"/\"2\"）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "invoice_seller_type", required = false,
				description = "开票方类型（query/form 通道；业务必填 \"1\"/\"2\"）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "freight_tax_rate", required = false,
				description = "运费税率（query/form 通道；业务必填 0..100 数值）",
				schema = @Schema(type = "string"), example = "6")
	})
	@PostMapping(value = "/setting", name = "设置开票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		orderInvoiceSettingService.setInvoiceSetting(companyId, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "百旺发票配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 14 用户键：5 键必填——appKey/appSecret（loose 空〔null/false/0/\"0\"/空串/空集合/空 Map〕→ 嵌入 422「AppKey不能为空」/「AppSecret不能为空」；"
							+ "非字符串 → 422「AppKey 必须是字符串」/「AppSecret 必须是字符串」）、username（「用户名不能为空」）、orgAuthCode（「机构认证码不能为空」）、"
							+ "taxNo（「税号不能为空」；须 15-20 位大写字母/数字 → 否则 422「税号格式不正确」）；"
							+ "9 键可选——password（键缺失 → 空串）、terminal/mobile/drawer/payee/checker（缺省空串）、"
							+ "tax_rate（数字 0..1，非数字/越界 → 422「税率必须在0到1之间」；缺省 0.03，存储去尾零字符串）、"
							+ "api_url/token_url（非空时须 http/https 含 host，否则 422「API地址格式不正确」/「Token地址格式不正确」；缺省环境配置再缺省沙箱地址）。"
							+ "服务 success=false 经控制器转 ResourceException → HTTP 200 嵌入 422（含「保存失败」〔JSON 序列化〕/「保存失败，Redis 连接异常」；message 空回落「请求失败」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 {success:true,message:\"百旺发票配置保存成功\",data:15 键配置}"
							+ "（配置结构同查询端 OrdersBaiwangInvoiceSettingConfig；updated_at 本次写入 Unix 秒）。"
							+ "副作用：写 Redis 键 BaiwangInvoiceSetting:{company_id} + 清除百旺 access/refresh token 缓存（异常吞掉）；"
							+ "无 DB/异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.baiwang.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "百旺发票配置设置请求体（5 键必填 + 9 键可选，可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 5 必填键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersBaiwangInvoiceSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"appKey\":\"example-app-key\",\"appSecret\":\"example-app-secret\","
																	+ "\"username\":\"example-user\",\"orgAuthCode\":\"example-org-auth-code\","
																	+ "\"taxNo\":\"91310000MA1FL0000X\",\"drawer\":\"张三\",\"payee\":\"李四\",\"checker\":\"王五\","
																	+ "\"tax_rate\":0.03}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 {success:true,message:百旺发票配置保存成功,data:15 键配置}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：AppKey不能为空 / AppKey 必须是字符串 /"
								+ " AppSecret不能为空 / AppSecret 必须是字符串 / 用户名不能为空 / 机构认证码不能为空 / 税号不能为空 / 税号格式不正确 /"
								+ " 税率必须在0到1之间 / API地址格式不正确 / Token地址格式不正确 / 保存失败 / 保存失败，Redis 连接异常 / 请求失败（message 空回落）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersBaiwangInvoiceSettingSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 3 键，配置 15 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true,\"message\":\"百旺发票配置保存成功\","
															+ "\"data\":{\"appKey\":\"example-app-key\",\"appSecret\":\"example-app-secret\",\"username\":\"example-user\","
															+ "\"password\":\"\",\"orgAuthCode\":\"example-org-auth-code\",\"taxNo\":\"91310000MA1FL0000X\",\"terminal\":\"\","
															+ "\"mobile\":\"\",\"drawer\":\"张三\",\"payee\":\"李四\",\"checker\":\"王五\",\"tax_rate\":\"0.03\","
															+ "\"api_url\":\"https://sandbox-openapi.baiwang.com/router/rest\","
															+ "\"token_url\":\"https://sandbox-openapi.baiwang.com/auth/token\",\"updated_at\":1700000000}}}"),
									@ExampleObject(
											name = "fail-appkey",
											summary = "appKey 缺失/loose 空（嵌入 422）",
											value = "{\"data\":{\"message\":\"AppKey不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-taxno",
											summary = "税号格式不正确（嵌入 422）",
											value = "{\"data\":{\"message\":\"税号格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 连接异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"保存失败，Redis 连接异常\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "appKey", required = false,
				description = "百旺 appKey（query/form 通道；业务必填字符串，JSON body 同名键优先覆盖；loose 空 → 嵌入 422「AppKey不能为空」）",
				schema = @Schema(type = "string"), example = "example-app-key"),
		@Parameter(in = ParameterIn.QUERY, name = "appSecret", required = false,
				description = "百旺 appSecret（query/form 通道；业务必填字符串；loose 空 → 嵌入 422「AppSecret不能为空」）",
				schema = @Schema(type = "string"), example = "example-app-secret"),
		@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
				description = "百旺账号用户名（query/form 通道；业务必填；loose 空 → 嵌入 422「用户名不能为空」）",
				schema = @Schema(type = "string"), example = "example-user"),
		@Parameter(in = ParameterIn.QUERY, name = "orgAuthCode", required = false,
				description = "组织授权码（query/form 通道；业务必填；loose 空 → 嵌入 422「机构认证码不能为空」）",
				schema = @Schema(type = "string"), example = "example-org-auth-code"),
		@Parameter(in = ParameterIn.QUERY, name = "taxNo", required = false,
				description = "销售方税号（query/form 通道；业务必填，15-20 位大写字母/数字；loose 空 → 嵌入 422「税号不能为空」；格式错 → 422「税号格式不正确」）",
				schema = @Schema(type = "string"), example = "91310000MA1FL0000X"),
		@Parameter(in = ParameterIn.QUERY, name = "password", required = false,
				description = "百旺账号密码（query/form 通道；可选，键缺失 → 空串存储）",
				schema = @Schema(type = "string"), example = ""),
		@Parameter(in = ParameterIn.QUERY, name = "terminal", required = false,
				description = "终端号（query/form 通道；可选，缺省空串）",
				schema = @Schema(type = "string"), example = ""),
		@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
				description = "手机号（query/form 通道；可选，缺省空串）",
				schema = @Schema(type = "string"), example = ""),
		@Parameter(in = ParameterIn.QUERY, name = "drawer", required = false,
				description = "开票人（query/form 通道；可选，缺省空串）",
				schema = @Schema(type = "string"), example = "张三"),
		@Parameter(in = ParameterIn.QUERY, name = "payee", required = false,
				description = "收款人（query/form 通道；可选，缺省空串）",
				schema = @Schema(type = "string"), example = "李四"),
		@Parameter(in = ParameterIn.QUERY, name = "checker", required = false,
				description = "复核人（query/form 通道；可选，缺省空串）",
				schema = @Schema(type = "string"), example = "王五"),
		@Parameter(in = ParameterIn.QUERY, name = "tax_rate", required = false,
				description = "税率（query/form 通道；可选，数字 0..1；缺省 0.03；越界/非数字 → 嵌入 422「税率必须在0到1之间」）",
				schema = @Schema(type = "string"), example = "0.03"),
		@Parameter(in = ParameterIn.QUERY, name = "api_url", required = false,
				description = "百旺 API 地址（query/form 通道；可选，http/https 含 host；缺省环境配置再缺省沙箱地址）",
				schema = @Schema(type = "string"), example = "https://sandbox-openapi.baiwang.com/router/rest"),
		@Parameter(in = ParameterIn.QUERY, name = "token_url", required = false,
				description = "百旺 token 地址（query/form 通道；可选，http/https 含 host；缺省环境配置再缺省沙箱地址）",
				schema = @Schema(type = "string"), example = "https://sandbox-openapi.baiwang.com/auth/token")
	})
	@PostMapping(value = "/baiwangInvoiceSetting", name = "百旺发票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setBaiwangInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> result = baiwangInvoiceSettingService.setBaiwangInvoiceSetting(companyId, merged);
		if (!Boolean.TRUE.equals(result.get("success"))) {
			Object msgObj = result.get("message");
			String msg = (msgObj == null || String.valueOf(msgObj).isEmpty()) ? "请求失败" : String.valueOf(msgObj);
			throw new ResourceException(msg);
		}
		return ApiResult.ok(result);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "百旺发票配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "无 query/body 入参。只读 Redis 键 BaiwangInvoiceSetting:{company_id}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 信封恒 success=true，载荷三形态："
							+ "① 命中 → data=15 键配置对象（设置端写侧白名单原样透传：appKey/appSecret/username/password/orgAuthCode/taxNo/terminal/mobile/"
							+ "drawer/payee/checker/tax_rate/api_url/token_url/updated_at；appSecret/password 原样返回）；"
							+ "② 配置不存在/空白/Redis 读取异常 → message=「配置不存在」+ data=[] 空数组；"
							+ "③ 存储 JSON 解析失败 → data=null（message 键省略）。"
							+ "本端点无业务 422 文案（Redis/解析异常均吞掉转形态）。"
							+ "副作用：无（只读 Redis；GET 不触发 @ShopLog 操作员日志；无异步/第三方/DB）。本方法无 @Activated。",
			operationId = "order.invoice.baiwang.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 信封恒 success=true；"
								+ "载荷三形态：15 键配置对象 / 配置不存在（message=配置不存在 + data=[]）/ JSON 解析失败（data=null）。"
								+ "本端点无业务 422 文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersBaiwangInvoiceSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置命中（data 15 键配置对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true,\"data\":{\"appKey\":\"example-app-key\","
															+ "\"appSecret\":\"example-app-secret\",\"username\":\"example-user\",\"password\":\"\","
															+ "\"orgAuthCode\":\"example-org-auth-code\",\"taxNo\":\"91310000MA1FL0000X\",\"terminal\":\"\","
															+ "\"mobile\":\"\",\"drawer\":\"张三\",\"payee\":\"李四\",\"checker\":\"王五\",\"tax_rate\":\"0.03\","
															+ "\"api_url\":\"https://sandbox-openapi.baiwang.com/router/rest\","
															+ "\"token_url\":\"https://sandbox-openapi.baiwang.com/auth/token\",\"updated_at\":1700000000}}}"),
									@ExampleObject(
											name = "success-not-exists",
											summary = "配置不存在/Redis 读取异常（message + data 空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true,\"message\":\"配置不存在\",\"data\":[]}}"),
									@ExampleObject(
											name = "success-data-null",
											summary = "存储 JSON 解析失败（data=null，message 省略）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true,\"data\":null}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/baiwangInvoiceSetting", name = "百旺发票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getBaiwangInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(baiwangInvoiceSettingService.getBaiwangInvoiceSetting(companyId));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "设置发票协议",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 3 用户键均必填：special_invoice_confirm_open（键缺失/null/非法值 → 嵌入 422「专用发票确认书不能为空」；"
							+ "合法值：布尔/数字 0|1/字符串 trim \"0\"|\"1\"）、title（loose 空〔null/false/0/\"0\"/空串/空集合/空 Map〕→ 422「发票协议标题不能为空」）、"
							+ "content（loose 空 → 422「发票协议信息不能为空」）。**整包 merged 原样 JSON 存储**，其余键透传（键名运行时决定）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：写 Redis 键 invoice_protocol_{company_id}（序列化失败 → 422「保存失败」；Redis 连接异常未捕获 → 真实 500）；"
							+ "无 DB/异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。本方法无 @Activated。",
			operationId = "order.invoice.protocol.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置发票协议请求体（3 键必填，整包原样存储其余键透传；可改经 query/form 传递；JSON body 同名键覆盖 query/form；走 body 时 3 键齐全）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceProtocolSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"special_invoice_confirm_open\":\"1\",\"title\":\"发票协议\","
																	+ "\"content\":\"<p>示例协议内容</p>\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：专用发票确认书不能为空 /"
								+ " 发票协议标题不能为空 / 发票协议信息不能为空 / 保存失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceProtocolSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-confirm-open",
											summary = "专用发票确认书缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"专用发票确认书不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "标题 loose 空（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票协议标题不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "内容 loose 空（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票协议信息不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameters({
		@Parameter(in = ParameterIn.QUERY, name = "special_invoice_confirm_open", required = false,
				description = "专用发票确认书开关（query/form 通道；业务必填，布尔/数字 0|1/字符串 \"0\"|\"1\"；JSON body 同名键优先覆盖；缺失/非法 → 嵌入 422「专用发票确认书不能为空」）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "title", required = false,
				description = "发票协议标题（query/form 通道；业务必填非 loose 空；缺失/空 → 嵌入 422「发票协议标题不能为空」）",
				schema = @Schema(type = "string"), example = "发票协议"),
		@Parameter(in = ParameterIn.QUERY, name = "content", required = false,
				description = "发票协议内容（query/form 通道；业务必填非 loose 空；缺失/空 → 嵌入 422「发票协议信息不能为空」）",
				schema = @Schema(type = "string"), example = "<p>示例协议内容</p>")
	})
	@PostMapping(value = "/protocol", name = "设置发票协议", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setInvoiceProtocol(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		orderInvoiceProtocolService.setInvoiceProtocol(companyId, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "发票协议",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 方法内直接读 Operator JWT 请求属性（**不走 DualJwtSupport POS 回退**）：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "无 query/body 入参。只读 Redis 键 invoice_protocol_{company_id}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态："
							+ "① 命中 → 协议字段对象直接作为 data（设置端整包 JSON 存储，固定键 special_invoice_confirm_open/title/content 由设置端必填校验保证，"
							+ "其余键为设置端入参原样透传〔键名运行时决定〕；单键 {\"data\":{...}} 包装自动解包）；"
							+ "② 未缓存/解析失败/根为数组或标量 → data={data:null}。"
							+ "本端点无业务 422 文案（解析异常归一为空载荷；Redis 连接异常未捕获 → 真实 500）。"
							+ "副作用：无（只读 Redis；GET 不触发 @ShopLog 操作员日志；无异步/第三方/DB）。本方法无 @Activated。",
			operationId = "order.invoice.protocol.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 两形态：协议字段对象（固定键 "
								+ "special_invoice_confirm_open/title/content + 设置端透传键）/ 空载荷 {data:null}。本端点无业务 422 文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersInvoiceProtocolGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "协议命中（固定 3 键示例；可含设置端透传键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"special_invoice_confirm_open\":\"1\","
															+ "\"title\":\"发票协议\",\"content\":\"<p>示例协议内容</p>\"}}"),
									@ExampleObject(
											name = "success-null",
											summary = "未缓存/解析失败/根非对象（data={data:null}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"data\":null}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 异常抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/protocol", name = "发票协议", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInvoiceProtocol(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> protocol = orderInvoiceProtocolService.getInvoiceProtocol(companyId);
		if (protocol == null) {
			LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
			payload.put("data", null);
			return ApiResult.ok(payload);
		}
		return ApiResult.ok(protocol);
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
