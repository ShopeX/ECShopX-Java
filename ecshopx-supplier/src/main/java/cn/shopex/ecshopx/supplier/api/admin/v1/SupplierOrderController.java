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

package cn.shopex.ecshopx.supplier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.supplier.dto.admin.v1.SupplierOrderPaidConfirmRequest;
import cn.shopex.ecshopx.supplier.service.admin.SupplierOrderListService;
import cn.shopex.ecshopx.supplier.service.admin.SupplierOrderPaidConfirmService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderPaidConfirmBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderPaidConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderPaidConfirmBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierOrderPaidConfirmActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@Tag(name = "管理端-供应商订单", description = "供应商订单列表/确认付款（supplier order）")
@RestController("supplierAdminV1SupplierOrder")
@RequestMapping("/api/v1/supplier")
public class SupplierOrderController {

	private final SupplierOrderPaidConfirmService supplierOrderPaidConfirmService;
	private final SupplierOrderListService supplierOrderListService;

	public SupplierOrderController(
			SupplierOrderPaidConfirmService supplierOrderPaidConfirmService,
			SupplierOrderListService supplierOrderListService) {
		this.supplierOrderPaidConfirmService = supplierOrderPaidConfirmService;
		this.supplierOrderListService = supplierOrderListService;
	}

	@Operation(
			summary = "供应商订单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id/operator_id 缺失/空白/非数字/≤0/超 int → 各自"
					+ " 422）。**supplier_id=JWT operator_id**；查询限当前公司+本供应商，id 倒序分页。只读，无写副作用。query 全部容错：page/page"
					+ "Size 缺省 1/10（<1 钳位 1）；order_id 非整数忽略；mobile 精确匹配 receiver_mobile；shop_name 读取但忽略；order_d"
					+ "ate 双值（order_date 重复参数/order_date[]/order_date[0]+[1]）经日期表达式解析（@秒/关键词/日期格式/纯秒数，服务器时区）过滤 "
					+ "create_time；order_status 别名映射（ordercancel/refundprocess/refundsuccess/notship/cancelappl"
					+ "y/ziti/shipping/payed_partial/finish/reviewpass/done_noinvoice/done_invoice，未知值大写精确匹配）。成"
					+ "功为标准 ApiResult {code:200,msg:success,data:{total_count,list,datapass_block,filter}}；行恒 7"
					+ "7 键（含 items 明细 65+5 跨境条件键、order_status_msg 中文文案、can_apply_cancel、distributor_name）；filte"
					+ "r 回显恒 3 键+命中条件动态键；datapass_block 原样回显（header 优先，**不脱敏**）。@Activated(order.supplier.get_o"
					+ "rder_list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.supplier.get_order_list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省/非法/<1 → 1）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省/非法/<1 → 10）", example = "10",
						schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(name = "order_id", in = ParameterIn.QUERY,
						description = "平台订单ID（严格整数才生效；非法忽略）", example = "7001",
						schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "收货手机号（trim 后精确匹配 receiver_mobile）", example = "13800138000",
						schema = @Schema(type = "string")),
				@Parameter(name = "shop_name", in = ParameterIn.QUERY,
						description = "**声明读取但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "order_date", in = ParameterIn.QUERY,
						description = "下单时间区间（**双值**：order_date=a&order_date=b 或 order_date[]=a&order_date[]=b；两端均须可解析（日期表达式：@Unix秒/今天等关键词/yyyy-MM-dd[ HH:mm:ss]/纯秒数，服务器时区）才按 create_time 过滤）",
						example = "2026-12-01", schema = @Schema(type = "string")),
				@Parameter(name = "order_date[]", in = ParameterIn.QUERY,
						description = "同 order_date（数组后缀形态，双值）", example = "2026-12-04",
						schema = @Schema(type = "string")),
				@Parameter(name = "order_date[0]", in = ParameterIn.QUERY,
						description = "区间起（下标形态，与 order_date[1] 成对）", example = "2026-12-01",
						schema = @Schema(type = "string")),
				@Parameter(name = "order_date[1]", in = ParameterIn.QUERY,
						description = "区间止（下标形态）", example = "2026-12-04",
						schema = @Schema(type = "string")),
				@Parameter(name = "order_status", in = ParameterIn.QUERY,
						description = "状态过滤（0/空忽略；别名：ordercancel=取消待处理/refundprocess=已取消未申请/refundsuccess=退款成功/notship=待发货(logistics)/cancelapply=已付款取消待处理/ziti=待自提/shipping=已发货待收货/payed_partial=部分发货/finish=已完成/reviewpass=审核完成/done_noinvoice=完成未开票/done_invoice=完成已开票；其他值大写后精确匹配 order_status）",
						example = "notship", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY,
						description = "datapass 标记（仅原样回显 data.datapass_block，不做脱敏；header 优先）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.HEADER,
						description = "同上（优先于 query）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list,datapass_block,filter}"
								+ "（行恒 77 键；items 元素 65 键+5 跨境条件键）。"
								+ "业务失败：data.status_code=422（company_id 无效 / operator_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierOrderListSuccessEnvelopeDoc.class,
													SupplierOrderListBizFailEnvelopeDoc.class,
													SupplierOrderListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一单一明细（行 77 键全量）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":501,\"co"
													+ "mpany_id\":1,\"order_id\":7001,\"title\":\"示例商品 等2件\",\"shop_id\":1,\"cost_fee\":8000,\""
													+ "commission_fee\":0,\"user_id\":2001,\"act_id\":null,\"mobile\":\"13800138000\",\"order_c"
													+ "lass\":\"normal\",\"freight_fee\":0,\"freight_type\":\"cash\",\"item_fee\":\"10000\",\"t"
													+ "otal_fee\":\"9500\",\"market_fee\":\"12000\",\"step_paid_fee\":0,\"total_rebate\":0,\"di"
													+ "stributor_id\":12,\"receipt_type\":\"logistics\",\"ziti_code\":0,\"ziti_status\":\"NOTZI"
													+ "TI\",\"order_status\":\"PAYED\",\"pay_status\":\"PAYED\",\"order_source\":\"member\",\"o"
													+ "rder_type\":\"normal\",\"is_distribution\":false,\"source_id\":null,\"delivery_corp\":nu"
													+ "ll,\"delivery_corp_source\":null,\"delivery_code\":null,\"delivery_img\":null,\"delivery"
													+ "_time\":null,\"end_time\":null,\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_AP"
													+ "PLY_CANCEL\",\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800138000\",\"receiver_zip"
													+ "\":null,\"receiver_state\":\"广东省\",\"receiver_city\":\"深圳市\",\"receiver_district\":\"南山区"
													+ "\",\"receiver_address\":\"科苑路 15 号\",\"member_discount\":0,\"coupon_discount\":500,\"dis"
													+ "count_fee\":500,\"discount_info\":null,\"coupon_discount_desc\":\"\",\"member_discount_d"
													+ "esc\":\"\",\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\",\"item_point\":0,"
													+ "\"point\":0,\"pay_type\":\"wechat\",\"pay_channel\":\"wxapp\",\"remark\":null,\"invoice"
													+ "\":null,\"invoice_number\":\"\",\"is_invoiced\":false,\"send_point\":0,\"type\":0,\"poin"
													+ "t_fee\":0,\"point_use\":0,\"pack\":null,\"operator_id\":0,\"source_from\":null,\"supplie"
													+ "r_id\":5,\"is_settled\":false,\"create_time\":1764892800,\"update_time\":1764892800,\"pr"
													+ "escription_status\":0,\"diagnosis_data\":null,\"order_status_msg\":\"待发货\",\"items\":[{"
													+ "\"id\":9001,\"order_id\":7001,\"company_id\":1,\"user_id\":2001,\"goods_id\":3001,\"item"
													+ "_id\":4001,\"item_bn\":\"SKU-001\",\"goods_bn\":\"G-001\",\"cost_fee\":8000,\"commission"
													+ "_fee\":0,\"shop_id\":1,\"act_id\":null,\"is_total_store\":true,\"distributor_id\":0,\"it"
													+ "em_name\":\"示例商品 红色 L\",\"item_unit\":\"件\",\"pic\":\"https://cdn.example.com/item/4001."
													+ "jpg\",\"num\":2,\"price\":5000,\"cost_price\":4000,\"market_price\":6000,\"total_fee\":1"
													+ "0000,\"rebate\":0,\"total_rebate\":0,\"templates_id\":0,\"item_fee\":10000,\"member_disc"
													+ "ount\":0,\"coupon_discount\":500,\"discount_fee\":500,\"discount_info\":[{\"type\":\"cou"
													+ "pon_discount\",\"coupon_discount\":500,\"name\":\"满减券\"}],\"add_service_info\":null,\"or"
													+ "der_item_type\":\"normal\",\"coupon_discount_desc\":\"{\\\"coupon_discount\\\":500,\\\"n"
													+ "ame\\\":\\\"满减券\\\"}\",\"member_discount_desc\":\"\",\"is_rate\":false,\"auto_close_afte"
													+ "rsales_time\":null,\"create_time\":1764892800,\"update_time\":1764892800,\"delivery_corp"
													+ "\":null,\"delivery_code\":null,\"delivery_img\":null,\"delivery_time\":null,\"delivery_s"
													+ "tatus\":\"PENDING\",\"aftersales_status\":null,\"refunded_fee\":0,\"fee_type\":\"CNY\","
													+ "\"fee_rate\":1.0,\"fee_symbol\":\"￥\",\"cny_fee\":10000,\"item_point\":0,\"point\":0,\"i"
													+ "tem_spec_desc\":\"颜色:红色,尺码:L\",\"volume\":0,\"weight\":0.5,\"type\":0,\"point_fee\":0,\""
													+ "is_logistics\":false,\"share_points\":0,\"up_share_points\":0,\"delivery_item_num\":null"
													+ ",\"cancel_item_num\":null,\"get_points\":0,\"supplier_id\":5,\"is_prescription\":0,\"is_"
													+ "invoice\":0}],\"can_apply_cancel\":1,\"distributor_name\":\"城东门店\"}],\"datapass_block\":"
													+ "0,\"filter\":{\"company_id\":1,\"supplier_id\":5,\"is_check\":0}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无订单",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"datapass_blo"
											+ "ck\":0,\"filter\":{\"company_id\":1,\"supplier_id\":5,\"is_check\":0}}}"),
									@ExampleObject(
											name = "fail-operator",
											summary = "JWT operator_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"operator_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.supplier.get_order_list】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言/规格重建读失败静默）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.supplier.get_order_list")
	@GetMapping(value = "/get_order_list", name = "供应商订单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderList(
			@Parameter(hidden = true) HttpServletRequest httpRequest) {
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long supplierId = parsePositiveLongClaim(jwt, "operator_id", "operator_id 无效");
		if (supplierId > Integer.MAX_VALUE) {
			throw new BadRequestException("operator_id 无效");
		}
		Map<String, Object> data = supplierOrderListService.getOrderList(companyId, supplierId, httpRequest);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "确认付款",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id/operator_id 缺失/空白/非数字/≤0/超 int → 各自"
					+ " 422）。**类型化 @FlexibleBody DTO（仅 order_id）**；body/order_id null → 按 0 → 422「订单不存在」。订单须属当前"
					+ "公司+本供应商且 **WAIT_PAID_CONFIRM** 状态（否则 422「订单不是待确认状态」；条件更新防并发）。成功为标准 ApiResult {code:200,m"
					+ "sg:success,data:{}}（**恒空对象**）。副作用（@Transactional）：本供应商行 → PAYED；同订单全部供应商行聚合（全 PAYED→PAYE"
					+ "D / 混合→PART_PAYMENT / 其他状态优先）UPDATE 主订单；创建线下交易单并标记成功（wxpay/alipay 汇率折算；店铺单需 dealer 信息；各失"
					+ "败 422 文案见 BizFailData）；AFTER_COMMIT 发布订单进程日志（确认收款）+ PaySuccessSpringEvent 支付成功链路。类级无 @Sh"
					+ "opLog。@Activated(order.supplier.order_paid_confirm) 失败 → HTTP 200 + data.status_code=500"
					+ " + data.code（400500/400002/42014）。",
			operationId = "order.supplier.order_paid_confirm",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierOrderPaidConfirmBodyDoc.class),
											examples =
													@ExampleObject(
															name = "confirm-body",
															summary = "确认线下付款",
													value =
													"{\"order_id\":7001}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，**data={} 空对象**。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SupplierOrderPaidConfirmBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierOrderPaidConfirmSuccessEnvelopeDoc.class,
													SupplierOrderPaidConfirmBizFailEnvelopeDoc.class,
													SupplierOrderPaidConfirmActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认成功（data 空对象）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "非待确认状态（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不是待确认状态\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "订单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.supplier.order_paid_confirm】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.supplier.order_paid_confirm")
	@PostMapping(value = "/order_paid_confirm", name = "确认付款")
	public ResponseEntity<ApiResult<Map<String, Object>>> orderPaidConfirm(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody SupplierOrderPaidConfirmRequest body) {
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long supplierId = parsePositiveLongClaim(jwt, "operator_id", "operator_id 无效");
		if (supplierId > Integer.MAX_VALUE) {
			throw new BadRequestException("operator_id 无效");
		}
		long orderId = body == null || body.getOrderId() == null ? 0L : body.getOrderId();
		supplierOrderPaidConfirmService.orderPaidConfirm(companyId, supplierId, orderId);
		return ResponseEntity.ok(ApiResult.ok(new LinkedHashMap<>()));
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}
}
