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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.orders.service.financial.export.FinancialSalesreportExportService;
import cn.shopex.ecshopx.orders.service.invoice.export.InvoiceExportService;
import cn.shopex.ecshopx.orders.service.orderexport.OrderExportService;
import cn.shopex.ecshopx.orders.service.orderexport.OrderNormalDataExportService;
import cn.shopex.ecshopx.orders.service.rights.export.RightsExportEmptyShop;
import cn.shopex.ecshopx.orders.service.rights.export.RightsExportQueued;
import cn.shopex.ecshopx.orders.service.rights.export.RightsExportResult;
import cn.shopex.ecshopx.orders.service.rights.export.RightsExportService;
import cn.shopex.ecshopx.orders.service.rights.export.consume.RightsConsumeLogExportService;
import cn.shopex.ecshopx.orders.service.tradeexport.TradeExportService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFinancialSalesreportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFinancialSalesreportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersNormalExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersNormalExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsExportEmptyShopDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsLogExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsLogExportSuccessDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeExportSuccessDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据导出", description = "订单/发票/权益/交易/财务销售报表等异步导出（orders admin export）；admin JWT（@AdminAuth，Operator JWT）")
@RestController("ordersAdminV1ExportData")
@RequestMapping("/api/v1")
public class ExportDataController {

	private final FinancialSalesreportExportService financialSalesreportExportService;
	private final InvoiceExportService invoiceExportService;
	private final OrderExportService orderExportService;
	private final OrderNormalDataExportService orderNormalDataExportService;
	private final RightsExportService rightsExportService;
	private final RightsConsumeLogExportService rightsConsumeLogExportService;
	private final TradeExportService tradeExportService;
	private final ObjectMapper objectMapper;

	public ExportDataController(
			FinancialSalesreportExportService financialSalesreportExportService,
			InvoiceExportService invoiceExportService,
			OrderExportService orderExportService,
			OrderNormalDataExportService orderNormalDataExportService,
			RightsExportService rightsExportService,
			RightsConsumeLogExportService rightsConsumeLogExportService,
			TradeExportService tradeExportService,
			ObjectMapper objectMapper) {
		this.financialSalesreportExportService = financialSalesreportExportService;
		this.invoiceExportService = invoiceExportService;
		this.orderExportService = orderExportService;
		this.orderNormalDataExportService = orderNormalDataExportService;
		this.rightsExportService = rightsExportService;
		this.rightsConsumeLogExportService = rightsConsumeLogExportService;
		this.tradeExportService = tradeExportService;
		this.objectMapper = objectMapper;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出订单",
			operationId = "order.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）；"
							+ "operator_type/merchant_id/distributor_ids/shop_ids 宽松读取。"
							+ "入参 25 个声明 query 键 + order_date（多值/[]/括号键）+ header x-datapass-block（入 filter 透传导出任务）。"
							+ "**order_type 业务必填**（trim 须 normal/service/supplier_order，否则 422「无此类型订单！」；type=supplier_order 可覆写）；"
							+ "type 为导出任务类型（缺省 normal_order；normal_master_order 按主单计数；service/supplier_order 自动改写）。"
							+ "JWT 范围：supplier → supplier_id=operator_id；staff → distributor_id 或 JWT distributor_ids 兜底；"
							+ "distributor → 当前选中店铺（Activated 属性/JWT）→ 可管理店铺集合 → **无可管理店铺 distributor_id=-1（空结果）**；"
							+ "merchant → merchant_id；service → JWT shop_ids 兜底（shop_id 参数覆写）。"
							+ "过滤：order_id **<16 位模糊 LIKE，≥16 位精确**；order_status 别名（ordercancel/refundprocess/refundsuccess/notship〔含 item_delivery_status=PENDING〕/"
							+ "cancelapply/ziti/shipping/payed_partial/finish/reviewpass/done_noinvoice/done_invoice；**dada_ 前缀 → 达达订单 ID 集合解析**，"
							+ "空 → 422「导出有误,暂无数据导出」，supplier_order 不支持 → 422「无此类型订单！」）；"
							+ "时间 4 键 + order_date 日期表达式（Asia/Shanghai，非法忽略）；salesman_mobile lookup（查无 → -1）；"
							+ "activity_name/activity_status → 活动 ID 集合并入 act_id（含 0）；subdistrict 2 键仅 normal 入 filter；"
							+ "promoter_identity/promoter_mobile 计数后追加（仅透传导出任务）。"
							+ "**成功为裸 JSON {\"data\":{\"status\":true}}（非 ApiResult 信封）**——导出任务已入队；count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count（normal 按任务类型主单/商品行计数、service/supplier 各自表）+ 导购/活动/达达 lookup + "
							+ "**异步导出任务入队**（EXPORT_FILE_JOB_ORDER_LIST，ASYNC Redis slow 队列）；GET 不触发 @ShopLog。"
							+ "@Activated(order.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "order_type", required = true,
			description = "订单类型（**业务必填**：normal/service/supplier_order；其他 → 422「无此类型订单！」；type=supplier_order 可覆写）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "type", required = false,
			description = "导出任务类型（缺省 normal_order 商品行导出；normal_master_order 主单导出；supplier_order 覆写 order_type；service/supplier 自动改写）",
			schema = @Schema(type = "string"), example = "normal_order")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID（service 路径覆写 JWT shop_ids 兜底）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "下单手机号精确匹配", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "order_class", required = false,
			description = "订单种类精确匹配", schema = @Schema(type = "string"), example = "groups")
	@Parameter(in = ParameterIn.QUERY, name = "order_class_exclude", required = false,
			description = "排除订单种类（逗号分隔 notin；仅 normal 生效）", schema = @Schema(type = "string"), example = "pointsmall,excard")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "下单时间起（日期补 00:00:00；日期表达式解析，非法忽略）", schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "下单时间止（日期补 23:59:59）", schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "delivery_time_begin", required = false,
			description = "发货时间起", schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "delivery_time_end", required = false,
			description = "发货时间止（日期补 23:59:59）", schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "order_date", required = false,
			description = "下单日期范围（order_date 多值/order_date[]/order_date[0]/order_date[1] 括号键；日期表达式解析，覆盖 create_time 范围）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "order_status", required = false,
			description = "订单状态（别名见 description；dada_ 前缀 → 达达订单集合；空白/\"0\" 忽略；其余大写直配）",
			schema = @Schema(type = "string"), example = "notship")
	@Parameter(in = ParameterIn.QUERY, name = "act_id", required = false,
			description = "营销活动 ID（activity_name/activity_status 有效时被活动 ID 集合覆写）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "pay_type", required = false,
			description = "支付方式精确匹配", schema = @Schema(type = "string"), example = "wxpayjs")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（**<16 位模糊 LIKE，≥16 位精确**；dada_ 状态解析时被集合覆写）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "receipt_type", required = false,
			description = "收货方式：logistics/ziti/dada/merchant（状态别名可覆写）", schema = @Schema(type = "string"), example = "logistics")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID 精确匹配", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "source_id", required = false,
			description = "来源 ID 精确匹配", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（staff/普通会话生效；distributor 会话被选中店铺范围覆写）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "salesman_mobile", required = false,
			description = "导购手机号（lookup salesman_id；查无 → -1 → 空结果）", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "activity_name", required = false,
			description = "活动名称（与 activity_status 任一有效 → 查活动 ID 集合并入 act_id〔含 0〕）", schema = @Schema(type = "string"), example = "双十一")
	@Parameter(in = ParameterIn.QUERY, name = "activity_status", required = false,
			description = "活动状态（同 activity_name 联合 lookup）", schema = @Schema(type = "string"), example = "ongoing")
	@Parameter(in = ParameterIn.QUERY, name = "subdistrict_parent_id", required = false,
			description = "街道 ID（仅 normal 入 filter）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "subdistrict_id", required = false,
			description = "社区 ID（仅 normal 入 filter）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_identity", required = false,
			description = "推广员身份（计数后追加，仅透传导出任务）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "推广员手机号（计数后追加，仅透传导出任务）", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（原样入 filter 透传导出任务，导出文件按此脱敏）", schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{\"status\":true}}**（导出任务入队，非 ApiResult 信封）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：无此类型订单！ / 导出有误,暂无数据导出 / 登录验证错误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOrderExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersOrderExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（裸 JSON）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "订单类型无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auth-422",
											summary = "company_id/operator_id 非法（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id/operator_id 非法不走本形态（嵌入 422「登录验证错误」）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化 IllegalStateException/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "order.list.export")
	@GetMapping(value = "/orders/exportdata", name = "导出订单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportOrderData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false) String orderType,
			@Parameter(hidden = true) @RequestParam(name = "type", required = false) String type,
			@Parameter(hidden = true) @RequestParam(name = "shop_id", required = false) String shopId,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "order_class", required = false) String orderClass,
			@Parameter(hidden = true) @RequestParam(name = "order_class_exclude", required = false) String orderClassExclude,
			@Parameter(hidden = true) @RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(name = "delivery_time_begin", required = false) String deliveryTimeBegin,
			@Parameter(hidden = true) @RequestParam(name = "delivery_time_end", required = false) String deliveryTimeEnd,
			@Parameter(hidden = true) @RequestParam(name = "order_status", required = false) String orderStatus,
			@Parameter(hidden = true) @RequestParam(name = "act_id", required = false) String actId,
			@Parameter(hidden = true) @RequestParam(name = "pay_type", required = false) String payType,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(name = "receipt_type", required = false) String receiptType,
			@Parameter(hidden = true) @RequestParam(name = "user_id", required = false) String userId,
			@Parameter(hidden = true) @RequestParam(name = "source_id", required = false) String sourceId,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(name = "salesman_mobile", required = false) String salesmanMobile,
			@Parameter(hidden = true) @RequestParam(name = "activity_name", required = false) String activityName,
			@Parameter(hidden = true) @RequestParam(name = "activity_status", required = false) String activityStatus,
			@Parameter(hidden = true) @RequestParam(name = "subdistrict_parent_id", required = false) String subdistrictParentId,
			@Parameter(hidden = true) @RequestParam(name = "subdistrict_id", required = false) String subdistrictId,
			@Parameter(hidden = true) @RequestParam(name = "promoter_identity", required = false) String promoterIdentity,
			@Parameter(hidden = true) @RequestParam(name = "promoter_mobile", required = false) String promoterMobile) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		String operatorType = readOperatorTypeFromJwt(request);
		Long merchantIdOrNull = readMerchantIdFromJwtOrNull(request);
		List<Long> distributorIds = extractOperatorDistributorIds(readJwtMap(request).get("distributor_ids"));
		List<Long> shopIds = extractOperatorShopIds(readJwtMap(request).get("shop_ids"));
		orderExportService.exportOrderData(
				companyId, operatorId, operatorType, merchantIdOrNull, distributorIds, shopIds, request);
		try {
			String json = objectMapper.writeValueAsString(Map.of("data", Map.of("status", true)));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出发票",
			operationId = "invoice.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）；无 ≤0 校验；"
							+ "operator_type/merchant_id/distributor_ids 宽松读取（supplier 会话 supplier_id=operator_id，超 int → 422「operator_id 无效」；"
							+ "staff 会话 distributor_id 缺省用 JWT distributor_ids；merchant 会话附加 merchant_id）。"
							+ "入参 14 个 query 键（13 声明 + order_date 数组/括号键从 request 读取）："
							+ "**order_type 业务必填**（trim 小写须 normal/supplier_order，否则 422「无此类型订单！」）、"
							+ "order_class/order_class_exclude（normal 时种类过滤/排除，逗号分隔）、distributor_id、"
							+ "time_start_begin/time_start_end（create_time 范围）、order_date/order_date[0]/order_date[1]（日期表达式解析，非法忽略）、"
							+ "order_status（refundprocess/ordercancel/refundsuccess/notship/finish/done_noinvoice/done_invoice 特殊组合映射，其余转大写精确）、"
							+ "pay_type/order_id/mobile/user_id/source_id（trim 非空过滤）、salesman_mobile（lookup 导购 ID，查无 → -1 → 空结果）。"
							+ "固定过滤 invoice_status ∈ pending/success/inProgress/waste/failed。"
							+ "**成功为裸 JSON {\"data\":{\"status\":true}}（非 ApiResult 信封）**——导出任务已入队；count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count（normal/supplier 订单）+ 导购 lookup + 异步导出任务入队（enqueueInvoiceExport）；GET 不触发 @ShopLog。"
							+ "@Activated(invoice.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "order_date", required = false,
			description = "下单日期范围（可选；order_date 多值或 order_date[0]/order_date[1] 括号键；日期表达式解析 Asia/Shanghai，非法/缺失忽略；覆盖 create_time 范围）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{\"status\":true}}**（导出任务入队，非 ApiResult 信封）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：无此类型订单！ / operator_id 无效 /"
								+ " 导出有误,暂无数据导出 / 登录验证错误。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoiceExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（裸 JSON）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-order-type",
											summary = "order_type 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "暂无数据导出（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-login",
											summary = "company_id/operator_id 异常（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【invoice.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "注意：company_id/operator_id null/非数字走嵌入 422「登录验证错误」（见 200 响应），非本形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；响应序列化失败（IllegalStateException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "invoice.list.export")
	@GetMapping(value = "/invoice/exportdata", name = "导出发票", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportInvoiceData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_type", required = true,
					description = "订单类型（**业务必填**；trim 小写须 normal/supplier_order，否则嵌入 422「无此类型订单！」；supplier_order 用 operator_id 作 supplier_id）",
					schema = @Schema(type = "string"), example = "normal")
			@RequestParam(name = "order_type", required = false) String orderType,
			@Parameter(in = ParameterIn.QUERY, name = "order_class_exclude", required = false,
					description = "排除订单种类（可选；normal 时逗号分隔排除）",
					schema = @Schema(type = "string"), example = "pointsmall")
			@RequestParam(name = "order_class_exclude", required = false) String orderClassExclude,
			@Parameter(in = ParameterIn.QUERY, name = "order_class", required = false,
					description = "订单种类过滤（可选；normal 时精确）",
					schema = @Schema(type = "string"), example = "normal")
			@RequestParam(name = "order_class", required = false) String orderClass,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商 ID（可选；staff 会话缺省用 JWT distributor_ids 范围；非数字按 0）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "distributor_id", required = false) String distributorId,
			@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
					description = "下单开始时间（可选；create_time >=，原值透传）",
					schema = @Schema(type = "string"), example = "1700000000")
			@RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
					description = "下单结束时间（可选；create_time <=，原值透传）",
					schema = @Schema(type = "string"), example = "1702592000")
			@RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(in = ParameterIn.QUERY, name = "order_status", required = false,
					description = "订单状态（可选；非 0/非空生效；refundprocess/ordercancel/refundsuccess/notship/finish/done_noinvoice/done_invoice 特殊组合映射，其余转大写精确）",
					schema = @Schema(type = "string"), example = "finish")
			@RequestParam(name = "order_status", required = false) String orderStatus,
			@Parameter(in = ParameterIn.QUERY, name = "pay_type", required = false,
					description = "支付方式过滤（可选；trim 非空生效）",
					schema = @Schema(type = "string"), example = "wechat")
			@RequestParam(name = "pay_type", required = false) String payType,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（可选；trim 非空生效）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
					description = "手机号过滤（可选；trim 非空生效）",
					schema = @Schema(type = "string"), example = "13800000000")
			@RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
					description = "用户 ID 过滤（可选；trim 非空生效）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "user_id", required = false) String userId,
			@Parameter(in = ParameterIn.QUERY, name = "source_id", required = false,
					description = "来源 ID 过滤（可选；trim 非空生效）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "source_id", required = false) String sourceId,
			@Parameter(in = ParameterIn.QUERY, name = "salesman_mobile", required = false,
					description = "导购手机号（可选；lookup 导购 ID 过滤；查无 → -1 → 空结果 → 422「导出有误,暂无数据导出」）",
					schema = @Schema(type = "string"), example = "13900000000")
			@RequestParam(name = "salesman_mobile", required = false) String salesmanMobile) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		String operatorType = readOperatorTypeFromJwt(request);
		Long merchantIdOrNull = readMerchantIdFromJwtOrNull(request);
		List<Long> distributorIds = extractOperatorDistributorIds(readJwtMap(request).get("distributor_ids"));
		invoiceExportService.exportInvoiceData(
				companyId, operatorId, operatorType, merchantIdOrNull, distributorIds, request);
		try {
			String json = objectMapper.writeValueAsString(Map.of("data", Map.of("status", true)));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出权益",
			operationId = "rights.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）。"
							+ "入参 8 个可选 query + header x-datapass-block（原串入 filter 透传导出任务）："
							+ "mobile（**纯数字非 0** 才生效：查会员 → user_id；查无 → 加密 mobile 列匹配）、"
							+ "user_id（逗号分隔多值 in / 单值 eq；非法串原样入 filter）、valid（**键存在即生效**：1 → status=valid，"
							+ "0/非法 → status≠valid；键缺失不过滤）、date_begin/date_end（**end_time 范围 gt/lt**，日期表达式 Asia/Shanghai，"
							+ "begin 非空且非 \"0\" 才生效）、rights_from（非 \"0\" 精确）、order_id（非 \"0\" parseLong 精确）、"
							+ "shop_id（逗号分隔多店铺；查**同时属于所有店铺**的会员 user_id 交集〔与 user_id 过滤取交〕；"
							+ "**交集为空 → 直接返回 ApiResult 空列表形态，不入队不报错**）。"
							+ "**成功双形态（均 HTTP 200）**：① 入队 → **裸 JSON {\"status\":true}**（enqueueRightsExport，type=rights，"
							+ "ASYNC Redis slow 队列）；② 空店铺 → **标准 ApiResult {code:200,msg:success,data:{list:[],total_count:0}}**。"
							+ "前置：count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count rights + 会员/店铺交集 lookup + 异步导出任务入队；GET 不触发 @ShopLog。"
							+ "@Activated(rights.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（**纯数字非 0** 才生效；查得会员 → user_id 过滤；查无 → 加密 mobile 列匹配）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID（逗号分隔多值 in / 单值 eq；非法元素忽略）", schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "valid", required = false,
			description = "有效性过滤（**键存在即生效**：1 → 有效权益 status=valid；0/非法 → 非 valid；键缺失不过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "date_begin", required = false,
			description = "到期时间起（**end_time > 解析秒**；日期表达式 Asia/Shanghai；非空且非 \"0\" 才生效）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "date_end", required = false,
			description = "到期时间止（end_time < 解析秒；仅 date_begin 生效时参与）", schema = @Schema(type = "string"), example = "2023-12-31")
	@Parameter(in = ParameterIn.QUERY, name = "rights_from", required = false,
			description = "权益来源（非 \"0\" 精确匹配，如 管理员手动添加）", schema = @Schema(type = "string"), example = "管理员手动添加")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单 ID（非 \"0\" parseLong 精确匹配）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "店铺 ID（逗号分隔；查同时属于所有店铺的会员交集；**交集为空 → ApiResult 空列表形态**）",
			schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（原串入 filter 透传导出任务，导出文件按此脱敏；缺失 → 空串）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：① 入队 **裸 JSON {\"status\":true}**；② 空店铺 **ApiResult {code:200,msg:success,data:{list:[],total_count:0}}**。"
								+ "失败走 HTTP 200 Dingo 信封：422（导出有误,暂无数据导出 / 登录验证错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsExportSuccessDoc.class,
													OrdersRightsExportEmptyShopDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-queued",
											summary = "导出任务入队（裸 JSON）",
											value = "{\"status\":true}"),
									@ExampleObject(
											name = "success-empty-shop",
											summary = "店铺会员交集为空（ApiResult 空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auth-422",
											summary = "company_id/operator_id 非法（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【rights.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id/operator_id 非法不走本形态（嵌入 422「登录验证错误」）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化 IllegalStateException/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "rights.list.export")
	@GetMapping(value = "/rights/exportdata", name = "导出权益", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportRightData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "user_id", required = false) String userId,
			@Parameter(hidden = true) @RequestParam(name = "valid", required = false) String valid,
			@Parameter(hidden = true) @RequestParam(name = "date_begin", required = false) String dateBegin,
			@Parameter(hidden = true) @RequestParam(name = "date_end", required = false) String dateEnd,
			@Parameter(hidden = true) @RequestParam(name = "rights_from", required = false) String rightsFrom,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(name = "shop_id", required = false) String shopId,
			@Parameter(hidden = true) @RequestHeader(value = "x-datapass-block", required = false) String datapassBlockHeader) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		RightsExportResult r =
				rightsExportService.exportRightData(
						companyId,
						operatorId,
						request,
						mobile,
						userId,
						valid,
						dateBegin,
						dateEnd,
						rightsFrom,
						orderId,
						shopId,
						datapassBlockHeader);
		try {
			if (r instanceof RightsExportEmptyShop) {
				String body =
						objectMapper.writeValueAsString(
								ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
			}
			if (r instanceof RightsExportQueued) {
				String body = objectMapper.writeValueAsString(Map.of("status", true));
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
			}
			throw new IllegalStateException("unexpected export result");
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出实体订单",
			operationId = "normal.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）。"
							+ "入参 8 个可选 query：mobile（**11 位 → 手机号匹配**〔count 用固定加密列、list 优先查 user_id〕；"
							+ "**非 11 位 → 当作 trade_id 匹配**）、shop_id、time_start_begin/time_start_end（**begin 非空才成对生效**，原串入 filter）、"
							+ "order_id（trim 精确）、status（→ order_status 精确，无别名映射）、"
							+ "exportStart（页码，缺省/非法/<1 → 1）、exportLimit（每页条数，缺省/非法/≤0 → **不分页全量**）；"
							+ "offset=(page-1)×limit。固定 order_type=normal。"
							+ "**成功为裸 JSON {\"data\":{filedir,filename,url}}（非 ApiResult 信封）**——**同步生成 xlsx 并上传**，url 为 1 小时私有下载链接；"
							+ "**COUNT=0 或生成/上传失败 → {\"data\":{\"filename\":\"\",\"url\":\"\"}}（无 filedir，仍 200，不报错）**。"
							+ "xlsx 10 列（订单号/标题/下单时间/手机号〔解密〕/订单价格〔元〕/订单状态〔中文〕/发货状态〔中文〕/商品名称/商品金额〔元〕/商品数量），每商品行一行。"
							+ "副作用：SELECT normal 订单+商品行 + 手机号 lookup + xlsx 生成 + 文件存储上传（**同步，无异步任务**）；GET 不触发 @ShopLog。"
							+ "@Activated(normal.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号/交易单号（**11 位 → 手机号匹配；非 11 位 → trade_id 匹配**）", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID 精确匹配", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "下单时间起（**非空才与 time_start_end 成对生效**；原串入 filter 由查询层解析）", schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "下单时间止（仅 time_start_begin 非空时生效）", schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（trim 精确匹配，无 16 位模糊分界）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "订单状态（→ order_status 精确匹配：DONE/NOTPAY/PAYED/CANCEL/WAIT_BUYER_CONFIRM 等，**无别名映射**）",
			schema = @Schema(type = "string"), example = "PAYED")
	@Parameter(in = ParameterIn.QUERY, name = "exportStart", required = false,
			description = "导出页码（缺省/非法/<1 → 1；offset=(page-1)×exportLimit）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "exportLimit", required = false,
			description = "导出每页条数（缺省/非法/≤0 → **不分页全量导出**）", schema = @Schema(type = "integer"), example = "1000")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{filedir,filename,url}}**（同步 xlsx，url 1 小时有效）；"
								+ "COUNT=0/生成失败 → {\"data\":{\"filename\":\"\",\"url\":\"\"}}（仍 200）。"
								+ "失败走 HTTP 200 Dingo 信封：422（登录验证错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersNormalExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersNormalExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步导出成功（3 键）",
											value =
													"{\"data\":{\"filedir\":\"export/xlsx/202311011200001.xlsx\",\"filename\":\"202311011200001.xlsx\","
															+ "\"url\":\"https://cdn.example.com/export/xlsx/202311011200001.xlsx?sign=…\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据/生成失败（2 键空串，仍 200）",
											value = "{\"data\":{\"filename\":\"\",\"url\":\"\"}}"),
									@ExampleObject(
											name = "fail-auth-422",
											summary = "company_id 非法（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【normal.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id 非法不走本形态（嵌入 422「登录验证错误」）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常也走此形态（xlsx 生成/上传异常已捕获降级空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "normal.list.export")
	@GetMapping(
			value = "/orders/exportnormaldata",
			name = "导出实体订单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportOrderNormalData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "shop_id", required = false) String shopId,
			@Parameter(hidden = true) @RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "exportStart", required = false) String exportStart,
			@Parameter(hidden = true) @RequestParam(name = "exportLimit", required = false) String exportLimit) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, String> body = orderNormalDataExportService.exportOrderNormalData(companyId, request);
		try {
			String json = objectMapper.writeValueAsString(Map.of("data", body));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出交易单",
			operationId = "trades.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）。"
							+ "入参 10 个可选 query + **header x-datapass-block**（原串入 filter 透传导出文件脱敏；本端点不读 query 同名键）："
							+ "status（trim 大写 → trade_state 精确）、orderId（trim → order_id 精确）、"
							+ "mobile（trim 长度 11 → 会员表查 user_id〔查有 eq user_id，查无 eq 固定加密手机号〕；**长度≠11 → 按 trade_id 精确**）、"
							+ "date_begin/date_end 与 time_start_begin/time_start_end（**后组覆盖前组；begin 空则整组忽略**）→ time_start 条件："
							+ "两端均 yyyy-MM-dd → 双分支（纯数字串按 Asia/Shanghai 当日 00:00:00–23:59:59 epoch 比较；非数字串字典序 ≥/≤）；否则字典序 ≥/≤。"
							+ "shop_id（真值 → 精确并跳过 JWT shop_ids；未传且 JWT shop_ids 非空 → IN）、"
							+ "distributor_id（BigDecimal 取整，0/非法忽略；JWT distributor_ids 非空时 query 值须在集合内才精确，"
							+ "**不在集合则忽略 query 且不加任何店铺过滤**〔区别于列表端点的 IN 回退〕；未传 query 且集合非空 → IN 集合）、"
							+ "order_type（service → IN(service,groups,seckill)；normal → IN(normal,normal_groups,normal_seckill,normal_community)；"
							+ "diposit/order_pay → 精确；其他忽略）。JWT operator_type=merchant 且 merchant_id>0 → merchant_id 精确。"
							+ "**成功为裸 JSON {\"data\":{\"status\":true}}（非 ApiResult 信封）**——导出任务已受理；count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count trade + **导出执行**（**local profile 同步**；否则 @Async ordersOrderExportDataExecutor "
							+ "线程池，任务异常吞掉记日志不影响响应；**非 Redis 队列**）+ 会员手机号 lookup；GET 不触发 @ShopLog。"
							+ "@Activated(trades.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "交易状态（trim 转大写 → trade_state 精确：NOTPAY/SUCCESS/PAYERROR/REFUND 等）",
			schema = @Schema(type = "string"), example = "SUCCESS")
	@Parameter(in = ParameterIn.QUERY, name = "orderId", required = false,
			description = "订单号（trim → order_id 精确）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号或交易单号（trim 长度 11 → 会员表查 user_id，查无按固定加密手机号匹配；**长度≠11 → 按 trade_id 精确**）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "date_begin", required = false,
			description = "交易开始日期起（yyyy-MM-dd；与 date_end 成对；被 time_start_begin 覆盖）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "date_end", required = false,
			description = "交易开始日期止（yyyy-MM-dd；仅 date_begin 有值时生效；纯日期两端 → 当日 00:00:00–23:59:59 Asia/Shanghai）",
			schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "交易开始时间起（**覆盖 date_begin 组**；yyyy-MM-dd 或任意字符串字典序比较）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "交易开始时间止（仅 time_start_begin 有值时生效）",
			schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID（真值 → shop_id 精确并跳过 JWT shop_ids 过滤；未传且 JWT shop_ids 非空 → IN）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（BigDecimal 取整；0/非法忽略；JWT distributor_ids 非空时须在集合内才精确，"
					+ "**不在集合则忽略且不加店铺过滤**；未传且集合非空 → IN 集合）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
			description = "交易来源筛选（service → IN(service,groups,seckill)；normal → IN(normal,normal_groups,normal_seckill,normal_community)；"
					+ "diposit/order_pay → 精确；其他值忽略）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（**仅读 header**；原串入 filter 透传导出任务，导出文件按此脱敏）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{\"status\":true}}**（导出任务受理，非 ApiResult 信封）。"
								+ "失败走 HTTP 200 Dingo 信封：422（导出有误,暂无数据导出 / 登录验证错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersTradeExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理（裸 JSON）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auth-422",
											summary = "company_id/operator_id 非法（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trades.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id/operator_id 非法不走本形态（嵌入 422「登录验证错误」）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；count 查询 DB 异常未捕获也走此形态"
								+ "（异步导出任务异常吞掉记日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trades.list.export")
	@DataPass
	@GetMapping(value = "/trades/exportdata", name = "导出交易单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportTradeData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "orderId", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "date_begin", required = false) String dateBegin,
			@Parameter(hidden = true) @RequestParam(name = "date_end", required = false) String dateEnd,
			@Parameter(hidden = true) @RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(name = "shop_id", required = false) String shopId,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false) String orderType) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		String operatorType = readOperatorTypeFromJwt(request);
		Long merchantIdOrNull = readMerchantIdFromJwtOrNull(request);
		List<Long> distributorIds = extractOperatorDistributorIds(readJwtMap(request).get("distributor_ids"));
		List<Long> shopIds = extractOperatorShopIds(readJwtMap(request).get("shop_ids"));
		tradeExportService.exportTradeData(
				companyId, operatorId, operatorType, merchantIdOrNull, distributorIds, shopIds, request);
		try {
			String json = objectMapper.writeValueAsString(Map.of("data", Map.of("status", true)));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "导出权益核销",
			operationId = "rights.log.list.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）。"
							+ "入参 5 个可选 query + x-datapass-block（query 优先，缺失取 header，原串透传导出任务）："
							+ "mobile（核销员手机号 → 加密 salesperson_mobile 列）/name（→ attendant 列）/shop_id "
							+ "**前导数字宽松解析**（0/无前导数字忽略，与权益核销列表一致）；"
							+ "time_start_begin/time_start_end → **end_time ≥/< 原串**（非空非 \"0\" 才生效；"
							+ "**非数字 token → 422「导出有误，日期时间参数有误」**）。**无 user_id 过滤**（区别于列表端点）。"
							+ "**成功为裸 JSON {\"status\":true}（非 ApiResult 信封）**——导出任务已受理；count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count rights_log + **导出执行**（**local profile 同步**；否则 @Async ordersRightsExportExecutor "
							+ "线程池，任务异常吞掉记日志不影响响应；**非 Redis 队列**）；GET 不触发 @ShopLog。"
							+ "@Activated(rights.log.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "核销员手机号（前导数字宽松解析 → 加密 salesperson_mobile 列精确；0/无前导数字忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "核销员标识（前导数字宽松解析 → attendant 列精确；0/无前导数字忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "店铺 ID（前导数字宽松解析 → 字符串列精确；0/无前导数字忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "核销时间起（**end_time ≥ 原串**；非空非 \"0\" 才生效；**须数字 Unix 秒，否则 422「导出有误，日期时间参数有误」**）",
			schema = @Schema(type = "string"), example = "1700000000")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "核销时间止（end_time < 原串；同 begin 数字校验）", schema = @Schema(type = "string"), example = "1735660800")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（query 优先，缺失取同名 header；原串透传导出任务，导出文件按此脱敏）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"status\":true}**（导出任务受理，非 ApiResult 信封）。"
								+ "失败走 HTTP 200 Dingo 信封：422（导出有误,暂无数据导出 / 导出有误，日期时间参数有误 / 登录验证错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsLogExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsLogExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理（裸 JSON）",
											value = "{\"status\":true}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "时间参数非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误，日期时间参数有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auth-422",
											summary = "company_id/operator_id 非法（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【rights.log.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id/operator_id 非法不走本形态（嵌入 422「登录验证错误」）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化 IllegalStateException/local 同步导出异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "rights.log.list.export")
	@GetMapping(
			value = "/rights/logExport",
			name = "导出权益核销",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportRightConsumeData(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		rightsConsumeLogExportService.exportRightConsumeData(companyId, operatorId, request);
		try {
			String json = objectMapper.writeValueAsString(Map.of("status", true));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "财务销售报表",
			operationId = "financial.salesreport.export",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性缺失 → UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；"
							+ "**company_id/operator_id null/非数字 → ResourceException「登录验证错误」→ HTTP 200 嵌入 422**（非 401）；无 ≤0 校验；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封。"
							+ "入参 7 个可选 query（仅非空白进入过滤）：order_id（精确）、brand/main_category（商品 ID 约束解析；无匹配 → 空结果）、"
							+ "time_start_begin/time_start_end（下单时间 Unix 秒；begin 非数字 → 422「参数格式错误」；有 begin 无 end → 「参数不完整」；"
							+ "end 非数字 → 「下单时间格式错误」；跨度 >3 个月〔93 天〕→ 「导出有误，下单日期不能超过3个月」）、"
							+ "delivery_time_start_begin/delivery_time_start_end（发货时间，同校验，文案为「发货时间格式错误」/「导出有误，发货日期不能超过3个月」）；"
							+ "两组时间均缺省 → 默认近 30 天（Asia/Shanghai）。固定过滤 delivery_status=DONE。"
							+ "**成功为裸 JSON {\"status\":true}（非 ApiResult 信封，无 code/msg/data）**——导出任务已受理；"
							+ "count≤0 → 422「导出有误,暂无数据导出」。"
							+ "副作用：SELECT count orders_normal_items + **异步导出文件任务**（local profile 同步执行；否则异步，任务异常吞掉记日志不影响响应）；"
							+ "GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(financial.salesreport.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"status\":true}**（导出任务受理，非 ApiResult 信封）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：登录验证错误 / 参数不完整 / 参数格式错误 /"
								+ " 下单时间格式错误 / 发货时间格式错误 / 导出有误，下单日期不能超过3个月 / 导出有误，发货日期不能超过3个月 /"
								+ " 导出有误,暂无数据导出。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersFinancialSalesreportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersFinancialSalesreportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理（裸 JSON）",
											value = "{\"status\":true}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "暂无数据导出（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-span",
											summary = "下单日期超 3 个月（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误，下单日期不能超过3个月\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-login",
											summary = "company_id/operator_id 异常（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【financial.salesreport.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "注意：company_id/operator_id null/非数字走嵌入 422「登录验证错误」（见 200 响应），非本形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；响应序列化失败（IllegalStateException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "financial.salesreport.export")
	@GetMapping(value = "/financial/salesreport", name = "财务销售报表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> exportSalesreportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（可选；仅非空白进入过滤，精确匹配）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(in = ParameterIn.QUERY, name = "brand", required = false,
					description = "品牌过滤（可选；解析为商品 ID 约束；与 main_category 无匹配 → 空结果 → 422「导出有误,暂无数据导出」）",
					schema = @Schema(type = "string"), example = "示例品牌")
			@RequestParam(name = "brand", required = false) String brand,
			@Parameter(in = ParameterIn.QUERY, name = "main_category", required = false,
					description = "主类目过滤（可选；解析为商品 ID 约束）",
					schema = @Schema(type = "string"), example = "示例类目")
			@RequestParam(name = "main_category", required = false) String mainCategory,
			@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
					description = "下单开始时间（可选；Unix 秒字符串；非数字 → 422「参数格式错误」；提供时 end 必填；跨度 >3 个月 → 422；与发货时间均缺省 → 默认近 30 天）",
					schema = @Schema(type = "string"), example = "1700000000")
			@RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
					description = "下单结束时间（可选；Unix 秒字符串；begin 存在时必填，缺失 → 422「参数不完整」；非数字 → 「下单时间格式错误」）",
					schema = @Schema(type = "string"), example = "1702592000")
			@RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(in = ParameterIn.QUERY, name = "delivery_time_start_begin", required = false,
					description = "发货开始时间（可选；Unix 秒字符串；校验同下单时间，文案「发货时间格式错误」/「导出有误，发货日期不能超过3个月」）",
					schema = @Schema(type = "string"), example = "1700000000")
			@RequestParam(name = "delivery_time_start_begin", required = false) String deliveryTimeStartBegin,
			@Parameter(in = ParameterIn.QUERY, name = "delivery_time_start_end", required = false,
					description = "发货结束时间（可选；Unix 秒字符串；begin 存在时必填）",
					schema = @Schema(type = "string"), example = "1702592000")
			@RequestParam(name = "delivery_time_start_end", required = false) String deliveryTimeStartEnd) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, String> query = new LinkedHashMap<>();
		if (orderId != null && !orderId.isBlank()) {
			query.put("order_id", orderId);
		}
		if (brand != null && !brand.isBlank()) {
			query.put("brand", brand);
		}
		if (mainCategory != null && !mainCategory.isBlank()) {
			query.put("main_category", mainCategory);
		}
		if (timeStartBegin != null && !timeStartBegin.isBlank()) {
			query.put("time_start_begin", timeStartBegin);
		}
		if (timeStartEnd != null && !timeStartEnd.isBlank()) {
			query.put("time_start_end", timeStartEnd);
		}
		if (deliveryTimeStartBegin != null && !deliveryTimeStartBegin.isBlank()) {
			query.put("delivery_time_start_begin", deliveryTimeStartBegin);
		}
		if (deliveryTimeStartEnd != null && !deliveryTimeStartEnd.isBlank()) {
			query.put("delivery_time_start_end", deliveryTimeStartEnd);
		}
		financialSalesreportExportService.exportSalesreportData(companyId, operatorId, query);
		try {
			String json = objectMapper.writeValueAsString(Map.of("status", true));
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}

	private static Map<?, ?> readJwtMap(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (attr instanceof Map<?, ?> jwt) {
			return jwt;
		}
		throw new UnauthorizedException("未登录");
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Map<?, ?> jwt = readJwtMap(request);
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new ResourceException("登录验证错误");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("登录验证错误");
		}
	}

	private static long readOperatorIdFromJwt(HttpServletRequest request) {
		Map<?, ?> jwt = readJwtMap(request);
		Object operatorIdObj = jwt.get("operator_id");
		if (operatorIdObj == null) {
			throw new ResourceException("登录验证错误");
		}
		try {
			return Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("登录验证错误");
		}
	}

	private static String readOperatorTypeFromJwt(HttpServletRequest request) {
		Object v = readJwtMap(request).get("operator_type");
		return v == null ? "" : String.valueOf(v).trim();
	}

	private static Long readMerchantIdFromJwtOrNull(HttpServletRequest request) {
		Object v = readJwtMap(request).get("merchant_id");
		if (v == null) {
			return null;
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static List<Long> extractOperatorShopIds(Object raw) {
		List<Long> out = new ArrayList<>();
		if (!(raw instanceof List<?> list)) {
			return out;
		}
		for (Object row : list) {
			if (row instanceof Map<?, ?> m) {
				Object id = m.get("shop_id");
				if (id == null) {
					continue;
				}
				try {
					out.add(Long.parseLong(String.valueOf(id).trim()));
				} catch (NumberFormatException ignored) {
				}
			} else if (row instanceof Number n) {
				out.add(n.longValue());
			}
		}
		return out;
	}

	private static List<Long> extractOperatorDistributorIds(Object raw) {
		List<Long> out = new ArrayList<>();
		if (!(raw instanceof List<?> list)) {
			return out;
		}
		for (Object row : list) {
			if (row instanceof Map<?, ?> m) {
				Object id = m.get("distributor_id");
				if (id == null) {
					continue;
				}
				try {
					out.add(Long.parseLong(String.valueOf(id).trim()));
				} catch (NumberFormatException ignored) {
				}
			} else if (row instanceof Number n) {
				out.add(n.longValue());
			}
		}
		return out;
	}
}
