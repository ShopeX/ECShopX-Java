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

package cn.shopex.ecshopx.hfpay.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.dispatch.HfpayOrderRecordExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.hfpay.service.export.HfpayOrderRecordExportContext;
import cn.shopex.ecshopx.hfpay.service.export.HfpayOrderRecordQuerySupport;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderDetailService;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderListService;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderMetricsService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderExportSuccessDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderExportTypeMismatchDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.OrdersHfpayStatisticsOrderListTypeMismatchDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分账统计订单列表/详情/导出；位于 ecshopx-orders 模块以避免 ecshopx-hfpay 与 ecshopx-orders 的 Maven 循环依赖。
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-汇付分账统计", description = "分账统计订单列表/详情/导出（hfpay statistics，位于 orders 模块）；admin JWT（@AdminAuth，Operator JWT company_id）")
@RestController("hfpayStatisticsOrderRecordAdminV1")
@RequestMapping("/api/v1")
public class HfpayStatisticsOrderRecordController {

	private final HfpayOrderRecordExportFileJobDispatchPublisher hfpayOrderRecordExportFileJobDispatchPublisher;
	private final HfpayStatisticsOrderDetailService orderDetailService;
	private final HfpayStatisticsOrderListService orderListService;
	private final HfpayStatisticsOrderMetricsService orderMetricsService;

	public HfpayStatisticsOrderRecordController(
			HfpayOrderRecordExportFileJobDispatchPublisher hfpayOrderRecordExportFileJobDispatchPublisher,
			HfpayStatisticsOrderDetailService orderDetailService,
			HfpayStatisticsOrderListService orderListService,
			HfpayStatisticsOrderMetricsService orderMetricsService) {
		this.hfpayOrderRecordExportFileJobDispatchPublisher = hfpayOrderRecordExportFileJobDispatchPublisher;
		this.orderDetailService = orderDetailService;
		this.orderListService = orderListService;
		this.orderMetricsService = orderMetricsService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "分账统计列表",
			operationId = "hfpay.statistics.orderList",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性非 Map/空 → UnauthorizedException「未登录」；"
							+ "**company_id 必须为 Number 且 >0**（字符串/≤0 → 同 401）；类级 unauthorized=true → 真实 401 包装信封（code=401001）；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封。"
							+ "入参 9 个 query：start_date/end_date（**必填**，ISO yyyy-MM-dd；缺失/空白 → 422「请选择对应的日期范围」；格式错 → 「日期格式有误」；"
							+ "Asia/Shanghai 日起止）、distributor_id/page/page_size（**int 绑定，非数字 → 真实 HTTP 400「参数类型错误: {name}」**；"
							+ "distributor_id 缺省 0=不过滤；page 缺省 1，offset=max(0,(page-1)×page_size)；page_size 缺省 20，无上限，负值 LIMIT 异常 → 500）、"
							+ "order_id（缺省 \"0\"；空白/\"0\" 不过滤）、app_pay_type（缺省空=不过滤）、profitsharing_status（缺省 \"0\"；空白/\"0\"/非数字不过滤）、"
							+ "order_status（缺省空=不过滤；识别 pay/refunding/refundsuccess/refundfail 退款分区交集判定，其余值不过滤）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键：total（汇总指标 12 键：6 计数 + 6 元字符串 2 位；"
							+ "订单笔数/总金额按 order_status 收窄）+ list{total_count, data}（行恒 13 键：SQL 15 列 − 移除 4 键 + refund_fee/app_pay_type_desc；"
							+ "order_status 重算 pay/refunding/refundsuccess/refundfail；**order_id 保持数值**；create_time 降序）。"
							+ "**只读**：SELECT orders/trade/distributor/aftersales_refund 聚合 + 逐行退款查询；无 DB 写/异步/第三方；GET 不触发 @ShopLog。"
							+ "业务失败经 GlobalExceptionHandler（方法级 DINGO_422）→ HTTP 200 嵌入 422；"
							+ "@Activated(hfpay.statistics.orderList) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；"
							+ "真实 400（int 绑定）/401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total（12 键指标）/list{total_count,data〔行 13 键〕}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：请选择对应的日期范围 / 日期格式有误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersHfpayStatisticsOrderListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersHfpayStatisticsOrderListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分账统计列表（total 12 键 + 行 13 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":{\"order_count\":1,\"order_total_fee\":\"1.00\","
															+ "\"order_refund_count\":0,\"order_refund_total_fee\":\"0.00\",\"order_refunding_count\":0,"
															+ "\"order_refunding_total_fee\":\"0.00\",\"order_profit_sharing_charge\":\"0.01\","
															+ "\"order_total_charge\":\"0.01\",\"order_refund_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_refund_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_charge\":\"0.00\"},\"list\":{\"total_count\":1,"
															+ "\"data\":[{\"create_time\":\"2023-11-14 22:13:20\",\"order_id\":202311010001,"
															+ "\"trade_id\":\"T202311010001\",\"distributor_id\":0,\"profitsharing_status\":1,"
															+ "\"total_fee\":\"100\",\"charge\":1.00,\"profitsharing_rate\":1.00,"
															+ "\"distributor_name\":null,\"order_status\":\"pay\",\"app_pay_type\":\"07\","
															+ "\"refund_fee\":0,\"app_pay_type_desc\":\"微信小程序\"}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（计数 0、行空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":{\"order_count\":0,\"order_total_fee\":\"0.00\","
															+ "\"order_refund_count\":0,\"order_refund_total_fee\":\"0.00\",\"order_refunding_count\":0,"
															+ "\"order_refunding_total_fee\":\"0.00\",\"order_profit_sharing_charge\":\"0.00\","
															+ "\"order_total_charge\":\"0.00\",\"order_refund_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_refund_total_charge\":\"0.00\","
															+ "\"order_un_profit_sharing_charge\":\"0.00\"},\"list\":{\"total_count\":0,\"data\":[]}}}"),
									@ExampleObject(
											name = "fail-date-range",
											summary = "日期范围缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.orderList】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：distributor_id/page/page_size int 绑定失败（非数字）→ MethodArgumentTypeMismatchException → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: {name}\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersHfpayStatisticsOrderListTypeMismatchDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性非 Map/空、company_id 非 Number 或 ≤0 → UnauthorizedException「未登录」，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；page_size 负值 LIMIT SQL 异常/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.statistics.orderList")
	@GetMapping(value = "/hfpay/statistics/orderList", name = "分账统计列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> orderList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "start_date", required = true,
					description = "开始日期（**必填**；ISO yyyy-MM-dd；缺失/空白 → 嵌入 422「请选择对应的日期范围」；格式错 → 「日期格式有误」；Asia/Shanghai 日起）",
					schema = @Schema(type = "string"), example = "2023-11-01")
			@RequestParam(value = "start_date", required = false) String startDate,
			@Parameter(in = ParameterIn.QUERY, name = "end_date", required = true,
					description = "结束日期（**必填**；ISO yyyy-MM-dd；校验同 start_date；Asia/Shanghai 日止 23:59:59）",
					schema = @Schema(type = "string"), example = "2023-11-30")
			@RequestParam(value = "end_date", required = false) String endDate,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商 ID（int 绑定，缺省 0=不过滤；**非数字 → 真实 HTTP 400「参数类型错误: distributor_id」**）",
					schema = @Schema(type = "integer"), example = "0")
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") int distributorId,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（缺省 \"0\"；空白/\"0\" 不过滤，否则 trim 过滤）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(value = "order_id", required = false, defaultValue = "0") String orderId,
			@Parameter(in = ParameterIn.QUERY, name = "app_pay_type", required = false,
					description = "支付类型过滤（缺省空=不过滤；否则 trim 过滤）",
					schema = @Schema(type = "string"), example = "07")
			@RequestParam(value = "app_pay_type", required = false, defaultValue = "") String appPayType,
			@Parameter(in = ParameterIn.QUERY, name = "profitsharing_status", required = false,
					description = "分账状态过滤（缺省 \"0\"；空白/\"0\"/非数字不过滤；非 0 整数过滤）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(value = "profitsharing_status", required = false, defaultValue = "0") String profitsharingStatusRaw,
			@Parameter(in = ParameterIn.QUERY, name = "order_status", required = false,
					description = "订单状态过滤（缺省空=不过滤；识别 pay/refunding/refundsuccess/refundfail 退款分区交集判定，其余值不过滤）",
					schema = @Schema(type = "string"), example = "pay")
			@RequestParam(value = "order_status", required = false, defaultValue = "") String orderStatus,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（int 绑定，缺省 1；offset=max(0,(page-1)×page_size)；**非数字 → 真实 HTTP 400「参数类型错误: page」**）",
					schema = @Schema(type = "integer"), example = "1")
			@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
					description = "每页条数（int 绑定，缺省 20，无上限；负值 LIMIT SQL 异常 → 500；**非数字 → 真实 HTTP 400「参数类型错误: page_size」**）",
					schema = @Schema(type = "integer"), example = "20")
			@RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		ZoneId cn = ZoneId.of("Asia/Shanghai");
		long[] range = HfpayOrderRecordQuerySupport.validateAndParseEpoch(startDate, endDate, cn);
		long startEpoch = range[0];
		long endEpoch = range[1];

		Long dist = distributorId != 0 ? (long) distributorId : null;
		String orderIdFilter = HfpayOrderRecordQuerySupport.normalizeOrderId(orderId);
		String appPayFilter = HfpayOrderRecordQuerySupport.normalizeAppPayType(appPayType);
		Integer profitsharingFilter = HfpayOrderRecordQuerySupport.parseProfitsharingStatus(profitsharingStatusRaw);
		String orderStatusFilter =
				(orderStatus == null || orderStatus.isBlank()) ? null : orderStatus.trim();

		HfpayOrderRecordExportContext ctx =
				new HfpayOrderRecordExportContext(
						companyId,
						0L,
						0L,
						startEpoch,
						endEpoch,
						dist,
						orderIdFilter,
						appPayFilter,
						profitsharingFilter,
						orderStatusFilter);

		Map<String, Object> total = orderMetricsService.countForOrderListStatistics(ctx);
		long totalCount = orderListService.countOrders(ctx);
		List<Map<String, Object>> data = orderListService.pageOrders(ctx, page, pageSize);
		for (Map<String, Object> row : data) {
			orderListService.enrichListRow(companyId, row);
		}

		Map<String, Object> listWrapper = new LinkedHashMap<>();
		listWrapper.put("total_count", totalCount);
		listWrapper.put("data", data);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("total", total);
		body.put("list", listWrapper);

		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "分账统计详情",
			operationId = "hfpay.statistics.orderDetail",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（OperatorJwtAuthenticationFilter 属性）：属性非 Map/空 → "
							+ "UnauthorizedException「未登录」；**company_id 必须为 Number 且 >0**（字符串/≤0 → 同 401）；类级 unauthorized=true → "
							+ "真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封。"
							+ "入参仅 path orderId（trim；空白 → 422「orderId 不能为空」）。"
							+ "SQL 过滤：order_status NOT IN (NOTPAY/PART_PAYMENT/WAIT_GROUPS_SUCCESS) 且 pay_status≠NOTPAY → "
							+ "未支付订单查无 → 422「订单不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 19 键：SQL 15 列 − 移除 5 键"
							+ "（delivery_status/receipt_type/ziti_status/cancel_status/is_invoiced）+ 追加 9 键；"
							+ "order_id 字符串化；order_status 重算（pay/refunding/refundsuccess/refundfail，退款状态优先）；"
							+ "charge/profitsharing_rate 为 SQL 计算数值（费率百分比 2 位）；refund_fee/balance 为分 Long；"
							+ "trade_id/pay_time/hf_order_id/hf_order_date 查无 → 空串；"
							+ "refund_list 每笔退款拆 2 行（总部手续费 + 店铺退款，按费率 DOWN 取整，元素 5 键）；"
							+ "profit_share_list 按时间升序（元素 3 键，distributor_id null/0 → 总部）。"
							+ "**只读**：SELECT orders_normal_orders/distributor/aftersales_refund/trade/order_profit_sharing/order_profit_sharing_details；"
							+ "无 DB 写/异步/第三方；GET 不触发 @ShopLog 操作员日志。"
							+ "业务失败经 GlobalExceptionHandler（类级 DINGO_422）→ HTTP 200 嵌入 422；"
							+ "@Activated(hfpay.statistics.orderDetail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 19 键分账统计详情。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：orderId 不能为空 / 订单不存在。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersHfpayStatisticsOrderDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersHfpayStatisticsOrderDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分账统计详情（data 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"create_time\":\"2023-11-14 22:13:20\","
															+ "\"order_id\":\"202311010001\",\"profitsharing_status\":1,\"total_fee\":\"100\","
															+ "\"charge\":1.00,\"profitsharing_rate\":1.00,\"distributor_name\":\"示例店铺\","
															+ "\"distributor_id\":1,\"order_status\":\"pay\",\"app_pay_type\":\"07\","
															+ "\"app_pay_type_desc\":\"微信小程序\",\"refund_fee\":0,\"balance\":100,"
															+ "\"trade_id\":\"T202311010001\",\"pay_time\":\"2023-11-14 22:13:20\","
															+ "\"hf_order_id\":\"HF202311010001\",\"hf_order_date\":\"2023-11-14\","
															+ "\"refund_list\":[],\"profit_share_list\":[{\"created_at\":\"2023-11-14 22:13:20\","
															+ "\"distributor_name\":\"总部\",\"total_fee\":1}]}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "订单不存在/未支付被过滤（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.orderDetail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性非 Map/空、company_id 非 Number 或 ≤0 → UnauthorizedException「未登录」，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.PATH, name = "orderId", required = true,
			description = "订单号（trim；空白 → 嵌入 422「orderId 不能为空」；未支付订单被 SQL 过滤 → 422「订单不存在」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Activated(routeAlias = "hfpay.statistics.orderDetail")
	@GetMapping(value = "/hfpay/statistics/orderDetail/{orderId}", name = "分账统计详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> orderDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId) {
		if (orderId == null || orderId.isBlank()) {
			throw new BadRequestException("orderId 不能为空");
		}
		String orderIdTrimmed = orderId.trim();

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> data = orderDetailService.getOrderDetail(companyId, orderIdTrimmed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "分账统计导出报表",
			operationId = "hfpay.statistics.orderExportData",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT：属性非 Map/空 → UnauthorizedException「未登录」；"
							+ "**company_id 必须为 Number 且 >0**（字符串/≤0 → 同 401）；类级 unauthorized=true → 真实 401 包装信封（code=401001）；"
							+ "operator_id 宽松解析（缺失/非法 → 0，仅导出任务上下文）；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封。"
							+ "入参 7 个 query：start_date/end_date（**必填**，ISO 日期 yyyy-MM-dd；缺失/空白 → 422「请选择对应的日期范围」；"
							+ "格式错 → 422「日期格式有误」；Asia/Shanghai 日起 00:00:00 止 23:59:59）、"
							+ "distributor_id（int 绑定，缺省 0=不过滤；**非数字 → 真实 HTTP 400「参数类型错误: distributor_id」**）、"
							+ "order_id（缺省 \"0\"；空白/\"0\" 不过滤，否则 trim 过滤）、app_pay_type（缺省空=不过滤）、"
							+ "profitsharing_status（缺省 \"0\"；空白/\"0\"/非数字不过滤，非 0 整数过滤）、order_status（缺省空=不过滤）。"
							+ "**成功为裸 JSON {\"data\":{\"status\":true}}（非 ApiResult 信封，无 code/msg）**——导出任务已派发。"
							+ "副作用：HfpayOrderRecordExportFileJobDispatchPublisher.publish 异步导出任务（过滤快照 company_id/日期/条件过滤键）；"
							+ "无同步 DB 写；GET 不触发 @ShopLog 操作员日志。"
							+ "业务失败经 GlobalExceptionHandler（方法级 DINGO_422）→ HTTP 200 嵌入 422；"
							+ "@Activated(hfpay.statistics.orderExportData) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；"
							+ "真实 400（distributor_id 类型）/401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{\"status\":true}}**（导出任务派发，非 ApiResult 信封）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：请选择对应的日期范围 / 日期格式有误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersHfpayStatisticsOrderExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersHfpayStatisticsOrderExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务派发（裸 JSON）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-date-range",
											summary = "日期范围缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-date-format",
											summary = "日期格式有误（嵌入 422）",
											value = "{\"data\":{\"message\":\"日期格式有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.orderExportData】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：distributor_id int 绑定失败（非数字）→ MethodArgumentTypeMismatchException → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: distributor_id\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersHfpayStatisticsOrderExportTypeMismatchDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性非 Map/空、company_id 非 Number 或 ≤0 → UnauthorizedException「未登录」，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；dispatch/运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.statistics.orderExportData")
	@GetMapping(value = "/hfpay/statistics/orderExportData", name = "分账统计导出报表")
	public ResponseEntity<Map<String, Object>> orderExportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "start_date", required = true,
					description = "开始日期（**必填**；ISO yyyy-MM-dd；缺失/空白 → 嵌入 422「请选择对应的日期范围」；格式错 → 「日期格式有误」；Asia/Shanghai 日起）",
					schema = @Schema(type = "string"), example = "2023-11-01")
			@RequestParam(value = "start_date", required = false) String startDate,
			@Parameter(in = ParameterIn.QUERY, name = "end_date", required = true,
					description = "结束日期（**必填**；ISO yyyy-MM-dd；校验同 start_date；Asia/Shanghai 日止 23:59:59）",
					schema = @Schema(type = "string"), example = "2023-11-30")
			@RequestParam(value = "end_date", required = false) String endDate,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商 ID（int 绑定，缺省 0=不过滤；**非数字 → 真实 HTTP 400「参数类型错误: distributor_id」**）",
					schema = @Schema(type = "integer"), example = "0")
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") int distributorId,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（缺省 \"0\"；空白/\"0\" 不过滤，否则 trim 过滤）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(value = "order_id", required = false, defaultValue = "0") String orderId,
			@Parameter(in = ParameterIn.QUERY, name = "app_pay_type", required = false,
					description = "支付类型过滤（缺省空=不过滤；否则 trim 过滤）",
					schema = @Schema(type = "string"), example = "07")
			@RequestParam(value = "app_pay_type", required = false, defaultValue = "") String appPayType,
			@Parameter(in = ParameterIn.QUERY, name = "profitsharing_status", required = false,
					description = "分账状态过滤（缺省 \"0\"；空白/\"0\"/非数字不过滤；非 0 整数过滤）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(value = "profitsharing_status", required = false, defaultValue = "0") String profitsharingStatusRaw,
			@Parameter(in = ParameterIn.QUERY, name = "order_status", required = false,
					description = "订单状态过滤（缺省空=不过滤；否则 trim 过滤）",
					schema = @Schema(type = "string"), example = "")
			@RequestParam(value = "order_status", required = false, defaultValue = "") String orderStatus) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		long operatorId = parseOperatorId(operatorJwt.get("operator_id"));

		ZoneId cn = ZoneId.of("Asia/Shanghai");
		long[] range = HfpayOrderRecordQuerySupport.validateAndParseEpoch(startDate, endDate, cn);
		long startEpoch = range[0];
		long endEpoch = range[1];

		Long dist = distributorId != 0 ? (long) distributorId : null;
		String orderIdFilter = HfpayOrderRecordQuerySupport.normalizeOrderId(orderId);
		String appPayFilter = HfpayOrderRecordQuerySupport.normalizeAppPayType(appPayType);
		Integer profitsharingFilter = HfpayOrderRecordQuerySupport.parseProfitsharingStatus(profitsharingStatusRaw);
		String orderStatusFilter =
				(orderStatus == null || orderStatus.isBlank()) ? null : orderStatus.trim();

		LinkedHashMap<String, Object> jobFilter = new LinkedHashMap<>();
		jobFilter.put("company_id", companyId);
		jobFilter.put("start_date", startEpoch);
		jobFilter.put("end_date", endEpoch);
		if (dist != null) {
			jobFilter.put("distributor_id", dist);
		}
		if (orderIdFilter != null) {
			jobFilter.put("order_id", orderIdFilter);
		}
		if (appPayFilter != null) {
			jobFilter.put("app_pay_type", appPayFilter);
		}
		if (profitsharingFilter != null) {
			jobFilter.put("profitsharing_status", profitsharingFilter);
		}
		if (orderStatusFilter != null) {
			jobFilter.put("order_status", orderStatusFilter);
		}
		hfpayOrderRecordExportFileJobDispatchPublisher.publish(companyId, operatorId, jobFilter);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}

	private static long parseOperatorId(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
