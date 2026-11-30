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

package cn.shopex.ecshopx.aftersales.api.admin.v1;

import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesApplyBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesFinancialExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesLogExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRefundCheckBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRefundCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRemarkUpdateBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRemarkUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRemindGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRemindSetBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesRemindSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesReviewBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesReviewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesSendbackBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesSendbackSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.dto.AftersalesAdminListQuery;
import cn.shopex.ecshopx.aftersales.dto.AftersalesLogExportQuery;
import cn.shopex.ecshopx.aftersales.dto.AftersalesApplyParams;
import cn.shopex.ecshopx.aftersales.service.AftersalesAdminDetailService;
import cn.shopex.ecshopx.aftersales.service.AftersalesAdminListService;
import cn.shopex.ecshopx.aftersales.service.AftersalesAdminLogExportService;
import cn.shopex.ecshopx.aftersales.service.AftersalesApplyService;
import cn.shopex.ecshopx.aftersales.service.AftersalesApplyShopApplyByNumService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundConfirmService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRemindService;
import cn.shopex.ecshopx.aftersales.service.AftersalesReviewService;
import cn.shopex.ecshopx.aftersales.service.AftersalesSendbackService;
import cn.shopex.ecshopx.aftersales.service.AftersalesService;
import cn.shopex.ecshopx.aftersales.service.export.AftersalesFinancialExportService;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Tag(name = "Aftersales 售后（管理端）", description = "售后列表/详情、审核、退款审核、申请、寄回、备注、提醒与导出")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("aftersalesAdminV1")
@RequestMapping("/api/v1")
public class AftersalesController {

	private final AftersalesApplyService aftersalesApplyService;
	private final AftersalesRefundConfirmService aftersalesRefundConfirmService;
	private final AftersalesReviewService aftersalesReviewService;
	private final AftersalesRemindService aftersalesRemindService;
	private final AftersalesSendbackService aftersalesSendbackService;
	private final AftersalesService aftersalesService;
	private final AftersalesAdminListService aftersalesAdminListService;
	private final AftersalesAdminDetailService aftersalesAdminDetailService;
	private final AftersalesFinancialExportService aftersalesFinancialExportService;
	private final AftersalesAdminLogExportService aftersalesAdminLogExportService;

	public AftersalesController(
			AftersalesApplyService aftersalesApplyService,
			AftersalesRefundConfirmService aftersalesRefundConfirmService,
			AftersalesReviewService aftersalesReviewService,
			AftersalesRemindService aftersalesRemindService,
			AftersalesSendbackService aftersalesSendbackService,
			AftersalesService aftersalesService,
			AftersalesAdminListService aftersalesAdminListService,
			AftersalesAdminDetailService aftersalesAdminDetailService,
			AftersalesFinancialExportService aftersalesFinancialExportService,
			AftersalesAdminLogExportService aftersalesAdminLogExportService) {
		this.aftersalesApplyService = aftersalesApplyService;
		this.aftersalesRefundConfirmService = aftersalesRefundConfirmService;
		this.aftersalesReviewService = aftersalesReviewService;
		this.aftersalesRemindService = aftersalesRemindService;
		this.aftersalesSendbackService = aftersalesSendbackService;
		this.aftersalesService = aftersalesService;
		this.aftersalesAdminListService = aftersalesAdminListService;
		this.aftersalesAdminDetailService = aftersalesAdminDetailService;
		this.aftersalesFinancialExportService = aftersalesFinancialExportService;
		this.aftersalesAdminLogExportService = aftersalesAdminLogExportService;
	}

	@Operation(
			summary = "获取售后列表",
			description =
					"鉴权面 admin：Operator JWT（AdminAuth 拦截器；POS JWT 白名单直通）。只读查询，无写库/异步/第三方副作用。"
							+ " 按 JWT company_id 过滤；merchant JWT 限本商户 merchant_id，supplier JWT 限 supplier_id=operator_id；"
							+ "JWT 门店范围（distributor_ids / POS distributor_id）与请求店铺取交集（ECX-10883），交集为空恒"
							+ " {total_count:0,list:[]}。"
							+ " 店铺入参优先级：Activated 请求属性 > query distributor_id > query distributorIds；distributor_id=0 表示平台自营。"
							+ " 分页：page/pageSize 必填整数，page≥1，1≤pageSize≤100；校验失败 BadRequestException 文案以「，」连接，"
							+ "经类注解 DINGO_422 包装为 HTTP 200 + data.status_code=422。"
							+ " 过滤：aftersales_bn 长度<15 模糊否则精确；order_id 长度<16 模糊否则精确；item_bn/item_name 模糊"
							+ "（item_name 先查商品再收敛售后单，查无返回空）；time_start_begin 非空时按 create_time 闭区间"
							+ "（数字前缀解析为 Unix 秒，time_start_end 缺省按 0）；receiver_mobile 按明文+密文查订单收敛（查无返回空）；"
							+ "mobile 加密后比对密文列；order_class 先查订单 id 集合（查无返回空）；"
							+ "is_prescription_order 以「键出现」生效：JOIN 订单表，值 1=处方单、0=非处方单、其他值仅 JOIN 不过滤。"
							+ " order_by=asc（忽略大小写）按 create_time 升序，否则倒序。"
							+ " 行结构：35 基础键 + 13 派生键（见 AftersalesListRow）；refund_fee 输出元（两位小数）；"
							+ "update_time>0 格式化 yyyy-MM-dd HH:mm:ss；aftersales_address 空/「0」且店铺有默认退货地址时替换为 5 键对象；"
							+ "detail 为售后明细数组（23 键 + orderItem/supplier_name + 条件 is_prescription）；"
							+ "app_info 含 buttons/progress_msg/status_msg/order_info（126 键订单头）/create_date；"
							+ "distributor_info 自营为 {name:平台自营}、否则原始 73 键、查无 {}。"
							+ " @DataPass：请求头/query 参数/请求属性 x-datapass-block 任一非空时对行 mobile 脱敏（138******00）。"
							+ " 失败：JWT 缺失 401（服务层「未登录」不透传文案，固定英文句 + code 401001）；company_id 缺失 HTTP 200 +"
							+ " data.status_code=422「企业id必填」；激活/权限校验失败 403 ApiResult。",
			operationId = "aftersales.list",
			parameters =
					@Parameter(
							name = "x-datapass-block",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description =
									"DataPass 屏蔽开关（同名请求头/请求属性等价，任一非空即生效）：非空时行 mobile 脱敏为"
											+ " 前3位+******+第10位起（如 138******00）。非签名参数，由服务从 request 读取。",
							example = "1"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "分页/参数失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesListSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条平台自营仅退款售后）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":0,\"progress\":0,\"refund_fee\":1.00,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":null,\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":\"2023-11-15 06:13:20\",\"contact\":\"张三\","
															+ "\"mobile\":\"13800138000\",\"merchant_id\":0,\"is_partial_cancel\":false,"
															+ "\"return_type\":\"logistics\",\"return_distributor_id\":0,"
															+ "\"self_delivery_operator_id\":0,\"freight\":0,\"freight_type\":\"cash\","
															+ "\"self_delivery_operator_mobile\":\"\",\"self_delivery_operator_name\":\"\","
															+ "\"user_delete\":false,\"detail\":[{\"detail_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"user_id\":5,\"aftersales_bn\":202311270000001,"
															+ "\"order_id\":\"1001\",\"sub_order_id\":1,\"goods_id\":1,\"item_id\":1,"
															+ "\"item_bn\":\"BN001\",\"item_name\":\"示例商品\",\"order_item_type\":\"normal\","
															+ "\"item_pic\":null,\"num\":1,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"aftersales_type\":\"ONLY_REFUND\",\"progress\":0,\"aftersales_status\":0,"
															+ "\"create_time\":1700000000,\"update_time\":null,\"auto_refuse_time\":\"0\","
															+ "\"refunded_num\":0,\"orderItem\":{\"id\":1,\"order_id\":1001,\"item_id\":1,"
															+ "\"item_bn\":\"BN001\",\"item_name\":\"示例商品\",\"supplier_id\":0,\"num\":1,"
															+ "\"supplier_name\":\"\"},\"supplier_name\":\"\"}],"
															+ "\"app_info\":{\"buttons\":[{\"type\":\"mark\",\"name\":\"备注\"},"
															+ "{\"type\":\"check\",\"name\":\"处理售后\"},{\"type\":\"contact\",\"name\":\"联系客户\"}],"
															+ "\"progress_msg\":\"等待商家处理-仅退款\",\"status_msg\":\"待处理\","
															+ "\"order_info\":{\"order_id\":1001,\"title\":null,\"company_id\":1,\"user_id\":5,"
															+ "\"act_id\":null,\"mobile\":null,\"commission_fee\":0,\"freight_fee\":0,"
															+ "\"freight_point\":0,\"freight_point_fee\":0,\"freight_type\":\"cash\","
															+ "\"item_fee\":\"100\",\"item_point\":0,\"cost_fee\":0,\"total_fee\":\"100\","
															+ "\"market_fee\":null,\"step_paid_fee\":0,\"total_rebate\":0,\"distributor_id\":0,"
															+ "\"order_holder\":\"self\",\"receipt_type\":\"logistics\",\"ziti_code\":0,"
															+ "\"shop_id\":0,\"ziti_status\":\"NOTZITI\",\"order_status\":null,"
															+ "\"order_source\":\"member\",\"order_type\":\"normal\",\"order_class\":\"normal\","
															+ "\"auto_cancel_time\":null,\"auto_cancel_seconds\":0,\"auto_finish_time\":null,"
															+ "\"is_distribution\":false,\"source_id\":null,\"monitor_id\":null,"
															+ "\"salesman_id\":0,\"pos_store_account_id\":0,\"delivery_corp\":null,"
															+ "\"delivery_corp_source\":null,\"delivery_code\":null,\"delivery_img\":null,"
															+ "\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"delivery_time\":null,\"end_time\":null,\"end_date\":\"\",\"receiver_name\":null,"
															+ "\"receiver_mobile\":null,\"receiver_zip\":null,\"receiver_state\":null,"
															+ "\"receiver_city\":null,\"receiver_district\":null,\"receiver_address\":null,"
															+ "\"member_discount\":0,\"coupon_discount\":0,\"discount_fee\":0,"
															+ "\"create_time\":1700000000,\"update_time\":null,\"fee_type\":\"CNY\","
															+ "\"fee_rate\":1.0,\"fee_symbol\":\"￥\",\"cny_fee\":100,\"point\":0,"
															+ "\"pay_type\":\"\",\"pay_channel\":null,\"remark\":null,\"distributor_remark\":\"\","
															+ "\"third_params\":null,\"invoice\":null,\"send_point\":0,\"is_rate\":false,"
															+ "\"is_invoiced\":false,\"invoice_number\":null,\"audit_status\":\"processing\","
															+ "\"audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\":0,\"uppoint_use\":0,"
															+ "\"point_up_use\":0,\"pay_status\":\"NOTPAY\",\"get_points\":0,\"bonus_points\":0,"
															+ "\"get_point_type\":0,\"pack\":null,\"is_shopscreen\":false,\"is_logistics\":false,"
															+ "\"is_profitsharing\":1,\"profitsharing_status\":1,"
															+ "\"order_auto_close_aftersales_time\":0,\"profitsharing_rate\":null,"
															+ "\"bind_auth_code\":null,\"extra_points\":0,\"sale_salesman_distributor_id\":0,"
															+ "\"bind_salesman_id\":0,\"bind_salesman_distributor_id\":0,\"chat_id\":null,"
															+ "\"is_consumption\":0,\"app_pay_type\":\"07\",\"app_pay_type_desc\":\"{}\","
															+ "\"merchant_id\":0,\"subdistrict_parent_id\":0,\"subdistrict_id\":0,"
															+ "\"building_number\":\"\",\"house_number\":\"\",\"operator_id\":0,"
															+ "\"left_aftersales_num\":0,\"source_from\":null,\"self_delivery_status\":\"NOTMERCHANT\","
															+ "\"self_delivery_operator_id\":0,\"self_delivery_fee\":0,\"self_delivery_time\":0,"
															+ "\"supplier_id\":0,\"self_delivery_end_time\":null,\"offline_payment_status\":-1,"
															+ "\"prescription_status\":0,\"invoice_status\":\"PENDING\",\"dm_point_preid\":null,"
															+ "\"type\":0,\"taxable_fee\":0,\"identity_id\":null,\"identity_name\":null,"
															+ "\"total_tax\":0,\"coupon_discount_desc\":\"\",\"member_discount_desc\":\"\","
															+ "\"is_online_order\":\"1\",\"original_order_id\":null,\"discount_info\":[]},"
															+ "\"create_date\":\"2023-11-15 06:13:20\"},"
															+ "\"distributor_info\":{\"name\":\"平台自营\"},"
															+ "\"receiver_mobile\":\"13800138000\",\"order_holder\":\"self\","
															+ "\"salesman_name\":\"\",\"supplier_name\":\"\",\"refunded_fee\":0,"
															+ "\"refunded_point\":0,\"item_name\":\"示例商品\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配 / JWT 门店范围交集为空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-pagination",
											summary = "分页校验失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"page 字段必填，pageSize 不能超过 100\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器直接写出 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」，"
								+ "data.status_code=401，无 code 键）；服务层 JWT 缺失时经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-expired",
											summary = "token 过期/校验失败（拦截器）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「未激活」「您没有操作权限【aftersales.list】」「您没有权限管理此店铺」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "aftersales.list")
	@GetMapping(value = "/aftersales", name = "获取售后列表")
	public ApiResult<Map<String, Object>> getAftersalesList(
			@Parameter(
							description = "页码（必填整数，≥1；缺失/非法经 DINGO_422 报「page 字段必填/必须至少为 1/必须是整数」）",
							required = true,
							example = "1")
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(
							description = "每页条数（必填整数，1~100；缺失/非法报「pageSize 字段必填/必须至少为 1/不能超过 100/必须是整数」）",
							required = true,
							example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(
							description = "创建时间下界（Unix 秒；数字前缀解析，非法按 0。非空时启用时间过滤，与 time_start_end 构成闭区间）",
							example = "1700000000")
					@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(
							description = "创建时间上界（Unix 秒；仅 time_start_begin 非空时生效，缺省/非法按 0）",
							example = "1700086400")
					@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(description = "售后状态精确过滤：0 待处理 / 1 处理中 / 2 已处理 / 3 已驳回 / 4 已关闭", example = "0")
					@RequestParam(value = "aftersales_status", required = false) String aftersalesStatus,
			@Parameter(description = "售后类型精确过滤：ONLY_REFUND 仅退款 / REFUND_GOODS 退货退款 等", example = "ONLY_REFUND")
					@RequestParam(value = "aftersales_type", required = false) String aftersalesType,
			@Parameter(description = "售后单号（长度<15 模糊匹配，≥15 精确匹配）", example = "202311270000001")
					@RequestParam(value = "aftersales_bn", required = false) String aftersalesBn,
			@Parameter(description = "商品 item id 精确过滤", example = "1")
					@RequestParam(value = "item_id", required = false) String itemId,
			@Parameter(description = "商品货号模糊过滤（contains）", example = "BN001")
					@RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(description = "订单 id（长度<16 模糊匹配，≥16 精确匹配）", example = "1001")
					@RequestParam(value = "order_id", required = false) String orderId,
			@Parameter(
							description = "收货手机号（明文；服务端按明文+固定密文查订单 id 收敛，查无返回空列表；与 order_id 过滤取交集）",
							example = "13800138000")
					@RequestParam(value = "receiver_mobile", required = false) String receiverMobile,
			@Parameter(description = "门店 id 精确过滤", example = "0")
					@RequestParam(value = "shop_id", required = false) String shopId,
			@Parameter(description = "会员 id 精确过滤", example = "5")
					@RequestParam(value = "user_id", required = false) String userId,
			@Parameter(description = "联系手机号（服务端固定加密后比对密文列）", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(
							description =
									"店铺 id（0=平台自营）。优先级：Activated 请求属性 > 本参数 > distributorIds；"
											+ "与 JWT 门店范围取交集，越权标量收束到 JWT 集合",
							example = "0")
					@RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(
							description =
									"店铺 id 列表（重复参数或逗号分隔；仅 distributor_id 未提供时生效，非法元素忽略；"
											+ "与 JWT 门店范围交集为空时恒返回空列表）",
							array = @ArraySchema(schema = @Schema(type = "string")),
							example = "1")
					@RequestParam(value = "distributorIds", required = false) List<String> distributorIds,
			@Parameter(
							description =
									"处方单过滤（以「键出现」生效：请求含本键即 JOIN 订单表；值 1=仅处方单、0=仅非处方单、"
											+ "其他值（含空串）仅 JOIN 不过滤）",
							example = "1")
					@RequestParam(value = "is_prescription_order", required = false) String isPrescriptionOrder,
			@Parameter(description = "订单分类（先按分类查本公司订单 id 集合再过滤，查无返回空列表）", example = "normal")
					@RequestParam(value = "order_class", required = false) String orderClass,
			@Parameter(description = "排序：asc（忽略大小写）按 create_time 升序；其余值/缺省按 create_time 倒序", example = "asc")
					@RequestParam(value = "order_by", required = false) String orderBy,
			@Parameter(description = "商品名称模糊过滤（先查商品/明细收敛售后单号，查无返回空列表）", example = "示例商品")
					@RequestParam(value = "item_name", required = false) String itemName) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		String validatorMsg = validateAdminListPagination(pageRaw, pageSizeRaw);
		if (validatorMsg != null) {
			throw new BadRequestException(validatorMsg);
		}
		int page = Integer.parseInt(pageRaw.trim());
		int pageSize = Integer.parseInt(pageSizeRaw.trim());
		AftersalesAdminListQuery q = new AftersalesAdminListQuery();
		q.setPage(page);
		q.setPageSize(pageSize);
		q.setOrderByCreateTimeAsc("asc".equalsIgnoreCase(orderBy == null ? "" : orderBy.trim()));
		q.setPrescriptionOrderFilterActive(request.getParameterMap().containsKey("is_prescription_order"));
		q.setIsPrescriptionOrderValue(isPrescriptionOrder);
		q.setTimeStartBegin(timeStartBegin);
		q.setTimeStartEnd(timeStartEnd);
		q.setAftersalesStatus(aftersalesStatus);
		q.setAftersalesType(aftersalesType);
		q.setAftersalesBn(aftersalesBn);
		q.setItemId(itemId);
		q.setItemBn(itemBn);
		q.setOrderId(orderId);
		q.setReceiverMobile(receiverMobile);
		q.setShopId(shopId);
		q.setUserId(userId);
		q.setMobile(mobile);
		q.setDistributorId(distributorId);
		q.setDistributorIds(distributorIds);
		q.setOrderClass(orderClass);
		q.setItemName(itemName);
		return ApiResult.ok(aftersalesAdminListService.getAftersalesList(q, request));
	}

	/** 管理端售后列表 pageSize 上限（与前端分页选项 100 对齐）。 */
	static final int ADMIN_LIST_MAX_PAGE_SIZE = 100;

	/** @return 错误文案；null 表示通过 */
	static String validateAdminListPagination(String pageRaw, String pageSizeRaw) {
		List<String> errs = new ArrayList<>();
		if (pageRaw == null || pageRaw.isBlank()) {
			errs.add("page 字段必填");
		} else {
			try {
				int p = Integer.parseInt(pageRaw.trim());
				if (p < 1) {
					errs.add("page 必须至少为 1");
				}
			} catch (NumberFormatException e) {
				errs.add("page 必须是整数");
			}
		}
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			errs.add("pageSize 字段必填");
		} else {
			try {
				int ps = Integer.parseInt(pageSizeRaw.trim());
				if (ps < 1) {
					errs.add("pageSize 必须至少为 1");
				} else if (ps > ADMIN_LIST_MAX_PAGE_SIZE) {
					errs.add("pageSize 不能超过 " + ADMIN_LIST_MAX_PAGE_SIZE);
				}
			} catch (NumberFormatException e) {
				errs.add("pageSize 必须是整数");
			}
		}
		if (errs.isEmpty()) {
			return null;
		}
		return String.join("，", errs).replaceAll("，$", "");
	}

	@Operation(
			summary = "导出售后列表",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。JWT 缺失 401（「未登录」不透传，固定英文句 +"
							+ " code 401001）；company_id 缺失 HTTP 200 + data.status_code=422「企业id必填」。"
							+ " 过滤与售后列表同套拼装：merchant JWT 限本商户、supplier JWT 限 supplier_id=operator_id；"
							+ "time_start_begin/time_start_end 须同时非空且非\"0\"（create_time 闭区间，数字前缀解析 Unix 秒）；"
							+ "order_id 长度<16 模糊否则精确；aftersales_bn 长度<15 模糊否则精确；aftersales_type \"0\" 视为未填；"
							+ "receiver_mobile 明文+密文查订单收敛（查无空集）；mobile 加密比对密文列；order_class 查订单 id 集合。"
							+ " 店铺：Activated 请求属性 > distributor_id（\"0\"/空忽略，即不支持显式导出平台自营标量）；"
							+ "与 JWT 门店范围取交集，越权标量回退 JWT 范围（与列表的收束行为一致）、交集空集报「导出有误,暂无数据导出」。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」、超 15000 报「导出有误，最高导出15000条数据」（均 HTTP 200 + 422）。"
							+ " 副作用：投递异步导出文件任务（dispatch EXPORT_FILE_JOB，类型 aftersale_record_count；"
							+ "非 local 环境 Redis slow 队列异步，local profile 同步执行）；文件不在本响应返回。"
							+ " 成功 data 固定 {status:true}。无分页参数（导出全量匹配，上限 15000）。",
			operationId = "aftersales.logexport")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesLogExportSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据 / 店铺范围交集为空（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过导出上限",
											value = "{\"data\":{\"message\":\"导出有误，最高导出15000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.logexport】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.logexport】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.logexport")
	@GetMapping(value = "/aftersales/logExport", name = "导出售后列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> logExport(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "店铺 id（\"0\"/空白视为未填；优先级低于 Activated 请求属性；与 JWT 门店范围取交集，越权回退 JWT 范围）",
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(
							description = "创建时间下界（Unix 秒；数字前缀解析。须与 time_start_end 同时非空且非\"0\"才启用时间过滤）",
							example = "1700000000")
					@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(
							description = "创建时间上界（Unix 秒；与 time_start_begin 构成闭区间，须同时提供）",
							example = "1700086400")
					@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(description = "订单 id（长度<16 模糊匹配，≥16 精确匹配）", example = "1001")
					@RequestParam(value = "order_id", required = false) String orderId,
			@Parameter(
							description = "收货手机号（明文；服务端按明文+固定密文查订单 id 收敛，查无导出报无数据）",
							example = "13800138000")
					@RequestParam(value = "receiver_mobile", required = false) String receiverMobile,
			@Parameter(description = "联系手机号（服务端固定加密后比对密文列）", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "售后单号（长度<15 模糊匹配，≥15 精确匹配）", example = "202311270000001")
					@RequestParam(value = "aftersales_bn", required = false) String aftersalesBn,
			@Parameter(description = "售后状态精确过滤：0 待处理 / 1 处理中 / 2 已处理 / 3 已驳回 / 4 已关闭", example = "2")
					@RequestParam(value = "aftersales_status", required = false) String aftersalesStatus,
			@Parameter(
							description = "售后类型精确过滤：ONLY_REFUND / REFUND_GOODS / EXCHANGING_GOODS（\"0\" 视为未填）",
							example = "ONLY_REFUND")
					@RequestParam(value = "aftersales_type", required = false) String aftersalesType,
			@Parameter(description = "订单分类（先按分类查本公司订单 id 集合再过滤，查无导出报无数据）", example = "normal")
					@RequestParam(value = "order_class", required = false) String orderClass) {
		AftersalesLogExportQuery q = new AftersalesLogExportQuery();
		q.setDistributorId(distributorId);
		q.setTimeStartBegin(timeStartBegin);
		q.setTimeStartEnd(timeStartEnd);
		q.setOrderId(orderId);
		q.setReceiverMobile(receiverMobile);
		q.setMobile(mobile);
		q.setAftersalesBn(aftersalesBn);
		q.setAftersalesStatus(aftersalesStatus);
		q.setAftersalesType(aftersalesType);
		q.setOrderClass(orderClass);
		aftersalesAdminLogExportService.logExport(request, q);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "获取售后详情",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器；company_id 缺失/非法经「登录验证错误」包装为"
							+ " HTTP 200 + data.status_code=422）。只读查询，无写库/异步/第三方副作用。"
							+ " 按 JWT company_id + 售后单号查主行；查无/一号多行报「没有售后信息」（HTTP 200 + 422）。"
							+ " 店铺范围守卫：admin JWT 放行；其余按 JWT distributor_id/distributor_ids 正整数集合校验，"
							+ "集合非空且不含本单店铺（自营=0）时 ForbiddenException「店铺权限不足」→ HTTP 200 +"
							+ " data.status_code=403；JWT 缺失同文案。"
							+ " data 为 42 固定键 + 条件 supplier_info（supplier_id>0 才输出），经 PhpParityApplier 对齐 PHP："
							+ "主行/明细/退款单/订单头/店铺 的 id 键转字符串（null→\"0\"）；订单头移除"
							+ " coupon_discount_desc/member_discount_desc/original_order_id（123 键）、店铺移除"
							+ " merchant_name/source_from（71 键）、orderItem 移除 add_service_info 等 5 键（60+5 跨境条件+supplier_name）。"
							+ " 与列表差异：refund_fee 保持分、update_time 保持 Unix 秒、mobile 不脱敏、evidence_pic 为字符串数组、"
							+ "sendback_data/sendconfirm_data 解析为对象（空/非法 []）、aftersales_address 空/「0」时取店铺默认地址"
							+ " 5 键对象（无默认空串）否则解析库内 JSON（失败 {}）；app_info 无 mark 按钮、progress=0 文案「等待商家处理」。"
							+ " salesman：salesman_id≤0 为 []，否则 5 键导购对象（查无 {}）；refund_info 33 键（无退款 {}）；"
							+ "detail 25 键 + 条件 refund_info（明细数=1 且有退款单）；is_jushuitan 取 Redis ERP 开关。",
			operationId = "aftersales.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=售后详情对象；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（没有填写售后单号/没有售后信息/登录验证错误）或 403（店铺权限不足）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesDetailSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（平台自营仅退款售后，无退款单/无导购）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"aftersales_bn\":\"202311270000001\",\"order_id\":\"1001\","
															+ "\"company_id\":\"1\",\"user_id\":\"5\",\"salesman_id\":\"0\","
															+ "\"item_bn\":\"BN001\",\"shop_id\":\"0\",\"distributor_id\":\"0\","
															+ "\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,"
															+ "\"refund_point\":0,\"reason\":\"不想要了\",\"description\":\"拍错了\","
															+ "\"evidence_pic\":[],\"refuse_reason\":null,\"memo\":null,"
															+ "\"sendback_data\":[],\"sendconfirm_data\":[],\"third_data\":null,"
															+ "\"aftersales_address\":\"\",\"distributor_remark\":\"\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"contact\":\"张三\",\"mobile\":\"13800138000\",\"merchant_id\":\"0\","
															+ "\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":\"0\",\"self_delivery_operator_id\":\"0\","
															+ "\"freight\":0,\"freight_type\":\"cash\",\"salesman\":[],"
															+ "\"refund_info\":{},\"detail\":[{\"detail_id\":\"1\",\"company_id\":\"1\","
															+ "\"distributor_id\":\"0\",\"user_id\":\"5\","
															+ "\"aftersales_bn\":\"202311270000001\",\"order_id\":\"1001\","
															+ "\"sub_order_id\":\"1\",\"goods_id\":\"1\",\"item_id\":\"1\","
															+ "\"item_bn\":\"BN001\",\"item_name\":\"示例商品\","
															+ "\"order_item_type\":\"normal\",\"item_pic\":null,\"num\":1,"
															+ "\"refund_fee\":100,\"refund_point\":0,"
															+ "\"aftersales_type\":\"ONLY_REFUND\",\"progress\":0,"
															+ "\"aftersales_status\":0,\"create_time\":1700000000,"
															+ "\"update_time\":null,\"auto_refuse_time\":\"0\",\"refunded_num\":0,"
															+ "\"orderItem\":{\"id\":\"1\",\"order_id\":\"1001\",\"company_id\":\"1\","
															+ "\"user_id\":\"5\",\"goods_id\":\"1\",\"item_id\":\"1\","
															+ "\"item_bn\":\"BN001\",\"goods_bn\":\"GBN001\",\"cost_fee\":0,"
															+ "\"commission_fee\":0,\"shop_id\":\"0\",\"act_id\":\"0\","
															+ "\"is_total_store\":false,\"distributor_id\":\"0\","
															+ "\"item_name\":\"示例商品\",\"item_unit\":\"件\",\"pic\":null,\"num\":1,"
															+ "\"price\":100,\"cost_price\":0,\"market_price\":100,"
															+ "\"total_fee\":100,\"rebate\":0,\"total_rebate\":0,"
															+ "\"templates_id\":0,\"item_fee\":100,\"member_discount\":0,"
															+ "\"coupon_discount\":0,\"discount_fee\":0,\"discount_info\":[],"
															+ "\"order_item_type\":\"normal\",\"is_rate\":false,"
															+ "\"auto_close_aftersales_time\":0,\"create_time\":1700000000,"
															+ "\"update_time\":null,\"delivery_corp\":null,\"delivery_code\":null,"
															+ "\"delivery_img\":null,\"delivery_time\":null,"
															+ "\"delivery_status\":\"PENDING\",\"aftersales_status\":\"NO_APPLY\","
															+ "\"refunded_fee\":0,\"fee_type\":\"CNY\",\"fee_rate\":1,"
															+ "\"fee_symbol\":\"￥\",\"cny_fee\":100,\"item_point\":0,\"point\":0,"
															+ "\"item_spec_desc\":null,\"volume\":0,\"weight\":0,\"point_fee\":0,"
															+ "\"is_logistics\":false,\"share_points\":0,\"delivery_item_num\":0,"
															+ "\"cancel_item_num\":0,\"get_points\":0,\"supplier_id\":0,"
															+ "\"is_prescription\":0,\"is_invoice\":0,\"supplier_name\":\"\"},"
															+ "\"supplier_name\":\"\"}],\"order_info\":{\"order_id\":\"1001\","
															+ "\"title\":null,\"company_id\":\"1\",\"user_id\":\"5\",\"act_id\":null,"
															+ "\"mobile\":null,\"commission_fee\":0,\"freight_fee\":0,"
															+ "\"freight_point\":0,\"freight_point_fee\":0,\"freight_type\":\"cash\","
															+ "\"item_fee\":\"100\",\"item_point\":0,\"cost_fee\":0,"
															+ "\"total_fee\":\"100\",\"market_fee\":null,\"step_paid_fee\":0,"
															+ "\"total_rebate\":0,\"distributor_id\":\"0\",\"order_holder\":\"self\","
															+ "\"receipt_type\":\"logistics\",\"ziti_code\":\"0\",\"shop_id\":\"0\","
															+ "\"ziti_status\":\"NOTZITI\",\"order_status\":null,"
															+ "\"order_source\":\"member\",\"order_type\":\"normal\","
															+ "\"order_class\":\"normal\",\"auto_cancel_time\":null,"
															+ "\"auto_cancel_seconds\":0,\"auto_finish_time\":null,"
															+ "\"is_distribution\":false,\"source_id\":null,\"monitor_id\":null,"
															+ "\"salesman_id\":\"0\",\"pos_store_account_id\":0,"
															+ "\"delivery_corp\":null,\"delivery_corp_source\":null,"
															+ "\"delivery_code\":null,\"delivery_img\":null,"
															+ "\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"delivery_time\":null,\"end_time\":null,\"end_date\":\"\","
															+ "\"receiver_name\":null,\"receiver_mobile\":null,\"receiver_zip\":null,"
															+ "\"receiver_state\":null,\"receiver_city\":null,"
															+ "\"receiver_district\":null,\"receiver_address\":null,"
															+ "\"member_discount\":0,\"coupon_discount\":0,\"discount_fee\":0,"
															+ "\"create_time\":1700000000,\"update_time\":null,\"fee_type\":\"CNY\","
															+ "\"fee_rate\":1,\"fee_symbol\":\"￥\",\"cny_fee\":100,\"point\":0,"
															+ "\"pay_type\":\"\",\"pay_channel\":null,\"remark\":null,"
															+ "\"distributor_remark\":\"\",\"third_params\":[],\"invoice\":null,"
															+ "\"send_point\":0,\"is_rate\":false,\"is_invoiced\":false,"
															+ "\"invoice_number\":null,\"audit_status\":\"processing\","
															+ "\"audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\":0,"
															+ "\"uppoint_use\":0,\"point_up_use\":0,\"pay_status\":\"NOTPAY\","
															+ "\"get_points\":0,\"bonus_points\":0,\"get_point_type\":0,\"pack\":null,"
															+ "\"is_shopscreen\":false,\"is_logistics\":false,\"is_profitsharing\":1,"
															+ "\"profitsharing_status\":1,\"order_auto_close_aftersales_time\":0,"
															+ "\"profitsharing_rate\":null,\"bind_auth_code\":null,\"extra_points\":0,"
															+ "\"sale_salesman_distributor_id\":\"0\",\"bind_salesman_id\":\"0\","
															+ "\"bind_salesman_distributor_id\":\"0\",\"chat_id\":null,"
															+ "\"is_consumption\":0,\"app_pay_type\":\"07\","
															+ "\"app_pay_type_desc\":\"微信小程序\",\"merchant_id\":\"0\","
															+ "\"subdistrict_parent_id\":\"0\",\"subdistrict_id\":\"0\","
															+ "\"building_number\":\"\",\"house_number\":\"\",\"operator_id\":0,"
															+ "\"left_aftersales_num\":0,\"source_from\":null,"
															+ "\"self_delivery_status\":\"NOTMERCHANT\","
															+ "\"self_delivery_operator_id\":\"0\",\"self_delivery_fee\":0,"
															+ "\"self_delivery_time\":0,\"supplier_id\":0,"
															+ "\"self_delivery_end_time\":null,\"offline_payment_status\":-1,"
															+ "\"prescription_status\":0,\"invoice_status\":\"PENDING\","
															+ "\"dm_point_preid\":null,\"type\":0,\"taxable_fee\":0,"
															+ "\"identity_id\":null,\"identity_name\":null,\"total_tax\":0,"
															+ "\"is_online_order\":\"1\",\"discount_info\":[]},"
															+ "\"app_info\":{\"buttons\":[{\"type\":\"check\",\"name\":\"处理售后\"},"
															+ "{\"type\":\"contact\",\"name\":\"联系客户\"}],"
															+ "\"progress_msg\":\"等待商家处理\",\"status_msg\":\"待处理\","
															+ "\"order_info\":{\"order_id\":\"1001\",\"title\":null,"
															+ "\"company_id\":\"1\",\"user_id\":\"5\",\"act_id\":null,\"mobile\":null,"
															+ "\"commission_fee\":0,\"freight_fee\":0,\"freight_point\":0,"
															+ "\"freight_point_fee\":0,\"freight_type\":\"cash\",\"item_fee\":\"100\","
															+ "\"item_point\":0,\"cost_fee\":0,\"total_fee\":\"100\","
															+ "\"market_fee\":null,\"step_paid_fee\":0,\"total_rebate\":0,"
															+ "\"distributor_id\":\"0\",\"order_holder\":\"self\","
															+ "\"receipt_type\":\"logistics\",\"ziti_code\":\"0\",\"shop_id\":\"0\","
															+ "\"ziti_status\":\"NOTZITI\",\"order_status\":null,"
															+ "\"order_source\":\"member\",\"order_type\":\"normal\","
															+ "\"order_class\":\"normal\",\"auto_cancel_time\":null,"
															+ "\"auto_cancel_seconds\":0,\"auto_finish_time\":null,"
															+ "\"is_distribution\":false,\"source_id\":null,\"monitor_id\":null,"
															+ "\"salesman_id\":\"0\",\"pos_store_account_id\":0,"
															+ "\"delivery_corp\":null,\"delivery_corp_source\":null,"
															+ "\"delivery_code\":null,\"delivery_img\":null,"
															+ "\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"delivery_time\":null,\"end_time\":null,\"end_date\":\"\","
															+ "\"receiver_name\":null,\"receiver_mobile\":null,\"receiver_zip\":null,"
															+ "\"receiver_state\":null,\"receiver_city\":null,"
															+ "\"receiver_district\":null,\"receiver_address\":null,"
															+ "\"member_discount\":0,\"coupon_discount\":0,\"discount_fee\":0,"
															+ "\"create_time\":1700000000,\"update_time\":null,\"fee_type\":\"CNY\","
															+ "\"fee_rate\":1,\"fee_symbol\":\"￥\",\"cny_fee\":100,\"point\":0,"
															+ "\"pay_type\":\"\",\"pay_channel\":null,\"remark\":null,"
															+ "\"distributor_remark\":\"\",\"third_params\":[],\"invoice\":null,"
															+ "\"send_point\":0,\"is_rate\":false,\"is_invoiced\":false,"
															+ "\"invoice_number\":null,\"audit_status\":\"processing\","
															+ "\"audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\":0,"
															+ "\"uppoint_use\":0,\"point_up_use\":0,\"pay_status\":\"NOTPAY\","
															+ "\"get_points\":0,\"bonus_points\":0,\"get_point_type\":0,\"pack\":null,"
															+ "\"is_shopscreen\":false,\"is_logistics\":false,\"is_profitsharing\":1,"
															+ "\"profitsharing_status\":1,\"order_auto_close_aftersales_time\":0,"
															+ "\"profitsharing_rate\":null,\"bind_auth_code\":null,\"extra_points\":0,"
															+ "\"sale_salesman_distributor_id\":\"0\",\"bind_salesman_id\":\"0\","
															+ "\"bind_salesman_distributor_id\":\"0\",\"chat_id\":null,"
															+ "\"is_consumption\":0,\"app_pay_type\":\"07\","
															+ "\"app_pay_type_desc\":\"微信小程序\",\"merchant_id\":\"0\","
															+ "\"subdistrict_parent_id\":\"0\",\"subdistrict_id\":\"0\","
															+ "\"building_number\":\"\",\"house_number\":\"\",\"operator_id\":0,"
															+ "\"left_aftersales_num\":0,\"source_from\":null,"
															+ "\"self_delivery_status\":\"NOTMERCHANT\","
															+ "\"self_delivery_operator_id\":\"0\",\"self_delivery_fee\":0,"
															+ "\"self_delivery_time\":0,\"supplier_id\":0,"
															+ "\"self_delivery_end_time\":null,\"offline_payment_status\":-1,"
															+ "\"prescription_status\":0,\"invoice_status\":\"PENDING\","
															+ "\"dm_point_preid\":null,\"type\":0,\"taxable_fee\":0,"
															+ "\"identity_id\":null,\"identity_name\":null,\"total_tax\":0,"
															+ "\"is_online_order\":\"1\",\"discount_info\":[]},"
															+ "\"create_date\":\"2023-11-15 06:13:20\"},"
															+ "\"distributor_info\":{},\"is_jushuitan\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无售后单（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"没有售后信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bn-blank",
											summary = "售后单号空/0（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"没有填写售后单号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "店铺范围守卫拒绝（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 缺失/非法（「登录验证错误」包装，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器直接写出 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」，"
								+ "data.status_code=401，无 code 键）。本方法 JWT 缺失走「登录验证错误」422 包装（见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-expired",
											summary = "token 过期/校验失败（拦截器）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「未激活」「您没有操作权限【aftersales.info】」；NON_NULL，data 省略）。"
								+ "业务层店铺范围拒绝不走本形态（HTTP 200 + data.status_code=403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.info")
	@GetMapping(value = "/aftersales/{aftersales_bn}", name = "获取售后详情")
	public ApiResult<Map<String, Object>> getAftersalesDetail(
			@Parameter(
							description = "售后单号（路径参数；空/空白/\"0\" 报「没有填写售后单号」，HTTP 200 + data.status_code=422）",
							required = true,
							example = "202311270000001")
					@PathVariable("aftersales_bn") String aftersalesBn, HttpServletRequest request) {
		if (aftersalesBn == null || aftersalesBn.isBlank() || "0".equals(aftersalesBn.trim())) {
			throw new BadRequestException("没有填写售后单号");
		}
		String bn = aftersalesBn.trim();
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(aftersalesAdminDetailService.getAftersalesDetail(companyId, bn, request));
	}

	/**
	 * Aftersales approval for operator consoles: admin-console and seller-console API route groups both resolve to this
	 * {@code POST /api/v1/aftersales/review} handler. The type is declared under the {@code admin.v1} package following
	 * module layout; execution delegates to {@link AftersalesReviewService#aftersalesReview(java.util.LinkedHashMap,
	 * jakarta.servlet.http.HttpServletRequest)}.
	 *
	 * <p>Admin-console traffic carries operator identity via {@link OperatorJwtRequestAttributes#OPERATOR_JWT_USER_DATA}
	 * ({@code operator_type} is typically {@code "admin"}); that value is merged into review parameters and thus into
	 * {@code OrderProcessLog} payloads produced inside the service layer.
	 *
	 * @apiNote Async dispatch / queue publishing for this flow stays inside {@link AftersalesReviewService}; this REST
	 *     endpoint does not call the unified dispatch bus, {@code DispatchFacade}, {@code JushuitanTradeAftersalesDispatchPublisher},
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesSaasErpDispatchPublisher}, or
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesCancelSaasErpDispatchPublisher} directly.
	 *     <p>On approve ({@code is_approved} true), SaaS ERP trade-aftersales update messages are published inside
	 *     {@link AftersalesReviewService} via {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesSaasErpDispatchPublisher}
	 *     as {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyDispatchEventNames#EVENT_TRADE_AFTERSALES_SAAS_ERP}, consumed
	 *     asynchronously by {@link cn.shopex.ecshopx.thirdparty.dispatch.TradeAftersalesSendSaasErpDispatchListener}.
	 *     <p>On reject ({@code is_approved} false), SaaS ERP aftersales cancel is published inside {@link AftersalesReviewService}
	 *     before the surrounding transaction commits, via {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesCancelSaasErpDispatchPublisher}
	 *     onto the shared dispatch bus as {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyDispatchEventNames#EVENT_TRADE_AFTERSALES_CANCEL_SAAS_ERP},
	 *     consumed asynchronously by {@link cn.shopex.ecshopx.thirdparty.dispatch.TradeAftersaleCancelSendSaasErpDispatchListener}.
	 */
	@Operation(
			summary = "售后审核",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器；admin-console 与 seller-console 路由组共用本处理器，"
							+ "订单日志 operator_type 固定覆写 admin）。入参 7 键（见 AftersalesReviewBody）："
							+ "query/form 与 JSON body 双通道合并（body 优先）。"
							+ " 校验：aftersales_bn/is_approved 必填（文案以「、」连接）；非布尔拒绝值须 refuse_reason"
							+ "（布尔 false 不强制）；主行须存在且 aftersales_status=0（否则「售后{bn}已处理，无需审核」/「售后单数据异常」）。"
							+ " 店铺守卫：非 admin JWT 按 distributor 集合校验「店铺权限不足」（HTTP 200 + data.status_code=403）。"
							+ " 批量：aftersales_bn 数组或 \"[\" 开头 JSON 字符串逐单执行，任一单失败整体报错、已处理单不回滚。"
							+ " 分支：拒绝→退款单 REFUSE、主行/明细 3/3、refuse_reason、回补可售后数量（部分取消单走部分取消回补）、"
							+ "订单日志、旺店通/SaaS ERP cancel/系统链路事件、提交后聚水潭同步；"
							+ "ONLY_REFUND 同意→金额/积分/运费校验（负数/超应退报错，≤0 回填应退）、退款单 AUDIT_SUCCESS"
							+ "（offline_pay 渠道 offline 否则 original）、主行/明细 1/9、佣金冲销、券回补、部分取消回补、"
							+ "提交后退款完成/发票红冲/聚水潭/旺店通；"
							+ "退货/换货同意→主行/明细 1/1（offline 到店 1/2）、按平台 auto_refuse_time 天数写明细自动驳回时间、"
							+ "aftersales_address_id 生成回寄地址 JSON、调度同意提醒消息。事务后发送微信模板消息。"
							+ " 成功 data={status:true,result}：result 为**审核前**主行快照（35 键原样，状态仍 0/0），批量为快照数组。"
							+ " 失败：参数/业务 HTTP 200 + data.status_code=422；JWT 缺失 401（code 401001）；"
							+ "company_id 缺失「企业id必填」422。",
			operationId = "aftersales.review",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "售后审核字段（JSON body 或 query/form 双通道，body 优先）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesReviewBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve-only-refund",
														summary = "仅退款同意（金额省略回填应退）",
														value =
																"{\"aftersales_bn\":\"202311270000001\",\"is_approved\":true}"),
												@ExampleObject(
														name = "approve-return-goods",
														summary = "退货同意并指定回寄地址",
														value =
																"{\"aftersales_bn\":\"202311270000001\",\"is_approved\":\"1\","
																		+ "\"aftersales_address_id\":1}"),
												@ExampleObject(
														name = "reject",
														summary = "拒绝并填写原因",
														value =
																"{\"aftersales_bn\":\"202311270000001\",\"is_approved\":\"0\","
																		+ "\"refuse_reason\":\"商品已损坏，拒绝售后\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true,result=审核前快照或快照数组}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422；"
								+ "店铺守卫拒绝 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesReviewSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-approve",
											summary = "同意（result 为审核前快照，状态仍 0/0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":null,\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\","
															+ "\"merchant_id\":0,\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freight\":0,"
															+ "\"freight_type\":\"cash\"}}}"),
									@ExampleObject(
											name = "success-reject-batch",
											summary = "批量拒绝（result 为逐单审核前快照数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":[{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":null,\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\","
															+ "\"merchant_id\":0,\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freight\":0,"
															+ "\"freight_type\":\"cash\"}]}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失（「、」连接，HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"售后单号必填、处理结果必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-refuse-reason",
											summary = "非布尔拒绝值缺原因",
											value = "{\"data\":{\"message\":\"拒绝原因必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "已处理无需审核",
											value =
													"{\"data\":{\"message\":\"售后202311270000001已处理，无需审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fee-cap",
											summary = "退款金额超应退",
											value = "{\"data\":{\"message\":\"退款金额不能大于应退金额！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fee-negative",
											summary = "金额/运费为负",
											value = "{\"data\":{\"message\":\"请填写退款金额并且大于等于0！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "店铺范围守卫拒绝（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.review】」；NON_NULL，data 省略）。"
								+ "店铺守卫拒绝不走本形态（HTTP 200 + data.status_code=403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.review】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.review")
	@PostMapping(value = "/aftersales/review", name = "售后审核", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> aftersalesReview(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(aftersalesReviewService.aftersalesReview(merged, request));
	}

	/**
	 * Refund audit for seller-facing wxapp admin flows historically exposed {@code POST .../aftersales/refundCheck} under a
	 * wxapp-specific URL prefix and authentication provider. Operator consoles use the same refund-confirm pipeline; this
	 * endpoint consolidates that behavior at {@code POST /api/v1/aftersales/refundCheck}.
	 * Admin-console refund audit shares this endpoint with merchant-facing paths; InvoiceRed post-commit scheduling uses the same delegation as those routes.
	 * Execution delegates to
	 * {@link AftersalesRefundConfirmService#refundCheck(java.util.LinkedHashMap, jakarta.servlet.http.HttpServletRequest)}.
	 *
	 * @apiNote Async dispatch / queue publishing for this flow stays inside {@link AftersalesRefundConfirmService}; this REST
	 *     endpoint does not call the unified dispatch bus, {@code DispatchFacade},
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesSaasErpDispatchPublisher}, or
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesCancelSaasErpDispatchPublisher} directly.
	 *     <p>On approve ({@code check_refund} truthy), SaaS ERP trade-aftersales update messages are published inside
	 *     {@link AftersalesRefundConfirmService} (within its refund transaction) via
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesSaasErpDispatchPublisher} as
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyDispatchEventNames#EVENT_TRADE_AFTERSALES_SAAS_ERP}, consumed
	 *     asynchronously by {@link cn.shopex.ecshopx.thirdparty.dispatch.TradeAftersalesSendSaasErpDispatchListener}.
	 *     <p>On reject ({@code check_refund} falsey), SaaS ERP aftersales cancel is published inside
	 *     {@link AftersalesRefundConfirmService} before the surrounding transaction commits, via
	 *     {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesCancelSaasErpDispatchPublisher} onto the shared
	 *     dispatch bus as {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyDispatchEventNames#EVENT_TRADE_AFTERSALES_CANCEL_SAAS_ERP},
	 *     consumed asynchronously by {@link cn.shopex.ecshopx.thirdparty.dispatch.TradeAftersaleCancelSendSaasErpDispatchListener}.
	 */
	@Operation(
			summary = "售后退款审核",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器；与商户端 refundCheck 路由共用同一管线）。"
							+ "入参 8 键（见 AftersalesRefundCheckBody）：query/form 与 JSON body 双通道合并（body 优先）。"
							+ " 校验：aftersales_bn/check_refund 必填（文案以「、」连接）；check_refund false/0/\"0\"/空串为拒绝，"
							+ "拒绝须 refunds_memo 或 refund_memo；refund_fee/refund_point 缺省/空/\"0\" 回填库内应退值，"
							+ "超应退报「实退金额/积分必须小于等于应退金额/积分」。"
							+ " 状态门槛：主行须存在且 aftersales_status=1（2/3「售后单已处理」，其他「售后{bn}不是审核中，无需审核」）；"
							+ "progress=9「售后单已同意退款」；须有退款单且非 SUCCESS；聚水潭开启且 REFUND_GOODS 同意时 progress 须=8"
							+ "（「卖家暂未收货，请先到聚水潭进行处理」）。"
							+ " 店铺守卫：非 admin JWT 按 distributor 集合校验「店铺权限不足」；POS 另有单据守卫"
							+ "「无权操作其他门店单据/该单据」（均 HTTP 200 + data.status_code=403）。"
							+ " 批量：aftersales_bn 数组或 \"[\" 开头 JSON 字符串逐单执行，任一单失败整体报错、已处理单不回滚。"
							+ " 副作用（每单一个事务）：同意→退款单 AUDIT_SUCCESS（offline_pay 渠道 offline 否则 original）、"
							+ "主行/明细 1/9、券回补、佣金冲销、订单日志；拒绝→退款单 REFUSE、主行/明细 3/3、refuse_reason=备注、"
							+ "回补订单可售后数量、订单日志；事务内发布 SaaS ERP update/cancel 事件与微信模板消息；"
							+ "提交后异步：同意调度退款完成与发票红冲、拒绝发布聚水潭同步。"
							+ " 成功 data={status:true,result}：result 单号为审核后主行 35 键原样（数值 id/分/Unix 秒/JSON 字符串），"
							+ "批量为主行数组。失败：参数/业务 HTTP 200 + data.status_code=422；JWT 缺失 401（code 401001）；"
							+ "company_id 缺失「企业id必填」422。",
			operationId = "aftersales.review.refundcheck",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "退款审核字段（JSON body 或 query/form 双通道，body 优先）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesRefundCheckBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve",
														summary = "同意退款（实退省略回填应退）",
														value =
																"{\"aftersales_bn\":\"202311270000001\",\"check_refund\":true}"),
												@ExampleObject(
														name = "reject-batch",
														summary = "批量拒绝（JSON 数组字符串 + 拒绝原因）",
														value =
																"{\"aftersales_bn\":\"[202311270000001,202311270000002]\","
																		+ "\"check_refund\":false,\"refunds_memo\":\"商品已损坏，拒绝退款\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true,result=主行或主行数组}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422；"
								+ "店铺/POS 单据守卫拒绝 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesRefundCheckSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-approve",
											summary = "单号同意退款（主行 1/9）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":1,\"progress\":9,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":null,\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\","
															+ "\"merchant_id\":0,\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freight\":0,"
															+ "\"freight_type\":\"cash\"}}}"),
									@ExampleObject(
											name = "success-reject-batch",
											summary = "批量拒绝（result 为主行数组，3/3 + refuse_reason）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":[{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":3,\"progress\":3,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":\"商品已损坏，拒绝退款\",\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\","
															+ "\"merchant_id\":0,\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freight\":0,"
															+ "\"freight_type\":\"cash\"}]}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失（「、」连接，HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"售后单号不能为空、审核退款不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reject-memo",
											summary = "拒绝缺原因",
											value = "{\"data\":{\"message\":\"拒绝退款原因不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "非审核中状态",
											value =
													"{\"data\":{\"message\":\"售后202311270000001不是审核中，无需审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fee-cap",
											summary = "实退超应退",
											value = "{\"data\":{\"message\":\"实退金额必须小于等于应退金额\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-refund-success",
											summary = "退款单已成功",
											value = "{\"data\":{\"message\":\"退款单已退款成功，无需重复操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-jushuitan",
											summary = "聚水潭开启未收货",
											value = "{\"data\":{\"message\":\"卖家暂未收货，请先到聚水潭进行处理\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "店铺范围守卫拒绝（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.review】」；NON_NULL，data 省略）。"
								+ "店铺/POS 单据守卫拒绝不走本形态（HTTP 200 + data.status_code=403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.review】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.review")
	@PostMapping(value = "/aftersales/refundCheck", name = "售后退款审核", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> refundCheck(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(aftersalesRefundConfirmService.refundCheck(merged, request));
	}

	@Operation(
			summary = "导出售后报表",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（company_id/acting operator_id 缺失经「登录验证错误」包装为"
							+ " HTTP 200 + data.status_code=422；POS 取 pos_store_account_id，缺省 id）。"
							+ " 固定导出本公司 aftersales_status=2（已处理）的售后财务报表。"
							+ " 过滤：time_start_begin 与 time_start_end 须同时非空且非\"0\"才启用 create_time 闭区间"
							+ "（数字前缀解析 Unix 秒）；order_id 非空时精确匹配，非整数报「order_id 格式错误」。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」、超 15000 报「导出有误，最高导出15000条数据」（均 HTTP 200 + 422）。"
							+ " 副作用：投递异步导出文件任务（dispatch EXPORT_FILE_JOB，类型 aftersale_financial；"
							+ "非 local 环境 Redis slow 队列异步，local profile 同步执行）；文件不在本响应返回。"
							+ " 成功 data 固定 {status:true}。方法级 DingoResponse notFound=true（不影响本方法既有失败形态）。",
			operationId = "aftersales.financial.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFinancialExportSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-order-id",
											summary = "order_id 非整数（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"order_id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过导出上限",
											value = "{\"data\":{\"message\":\"导出有误，最高导出15000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id/operator 缺失（「登录验证错误」包装）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器直接写出 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」，"
								+ "data.status_code=401，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-expired",
											summary = "token 过期/校验失败（拦截器）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.financial.export】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.financial.export】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "aftersales.financial.export")
	@GetMapping(value = "/aftersales/financial/export", name = "导出售后报表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> financialExport(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "创建时间下界（Unix 秒；数字前缀解析。须与 time_start_end 同时非空且非\"0\"才启用时间过滤）",
							example = "1700000000")
					@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(
							description = "创建时间上界（Unix 秒；与 time_start_begin 构成闭区间，须同时提供）",
							example = "1700086400")
					@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(description = "订单 id（精确匹配；非空且非\"0\"时须为整数，否则报「order_id 格式错误」）", example = "1001")
					@RequestParam(value = "order_id", required = false) String orderId) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		aftersalesFinancialExportService.financialExport(companyId, operatorId, timeStartBegin, timeStartEnd, orderId);
		return ApiResult.ok(Map.of("status", true));
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		try {
			return DualJwtSupport.requireCompanyId(request);
		} catch (UnauthorizedException e) {
			throw new ResourceException("登录验证错误");
		}
	}

	private static long readOperatorIdFromJwt(HttpServletRequest request) {
		try {
			return DualJwtSupport.requireActingOperatorId(request);
		} catch (UnauthorizedException e) {
			throw new ResourceException("登录验证错误");
		}
	}

	@Operation(
			summary = "售后提醒内容获取",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。无业务入参。只读 Redis"
							+ " aftersalesRemind:{company_id}，无写库/异步/第三方副作用。"
							+ " data 固定 intro（存储原样转字符串，可含 HTML 标签）+ is_open（存储字符串 ==\"true\" 才为 true）；"
							+ "未配置/值空/解析失败返回默认 {intro:\"\",is_open:false}。"
							+ "已配置时设置接口整包存储的其余键透传回显（含 JWT 覆写的 company_id 及设置时传入的未识别键）。"
							+ " 失败：JWT 缺失 401（「未登录」不透传，固定英文句 + code 401001）；company_id 缺失 HTTP 200 +"
							+ " data.status_code=422「企业id必填」。",
			operationId = "aftersales.remind.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={intro,is_open,+透传键}；"
								+ "company_id 缺失也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesRemindGetSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（含整包存储透传的 company_id）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"intro\":\"亲，退货前请先联系客服确认地址哦\","
															+ "\"is_open\":true,\"company_id\":1}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（默认结构，无透传键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"intro\":\"\",\"is_open\":false}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.remind.get】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.remind.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.remind.get")
	@GetMapping(value = "/aftersales/remind/detail", name = "售后提醒内容获取")
	public ApiResult<Map<String, Object>> getRemind() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		return ApiResult.ok(aftersalesRemindService.getRemind(request, true));
	}

	@Operation(
			summary = "售后提醒内容设置",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。入参 2 键（intro/is_open）："
							+ "query/form 与 JSON body 双通道合并（body 优先）。"
							+ " 校验：intro 去 HTML 标签后码点数 ≤200（「售后内容最大长度不超过200个汉字」）；"
							+ "is_open 键存在时须为布尔或 true/false 字符串（忽略大小写），否则「是否开启参数不正确」；"
							+ "归一为 true 时去标签文本必填（「售后内容必填」）。"
							+ " 副作用：整个合并 map 原样 JSON 序列化覆盖写 Redis aftersalesRemind:{company_id}"
							+ "（company_id 由 JWT 覆写；intro 原样含标签存储、is_open 归一为字符串 \"true\"/\"false\"；"
							+ "未识别的额外键一并透传存储并在读取接口回显）。无异步/第三方调用。"
							+ " 成功 data 固定 {status:true}。"
							+ " 失败：参数校验 HTTP 200 + data.status_code=422；JWT 缺失 401（code 401001）；"
							+ "company_id 缺失「企业id必填」422。",
			operationId = "aftersales.remind.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "售后提醒字段（JSON body 或 query/form 双通道，body 优先）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesRemindSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "开启提醒并设置内容",
															value =
																	"{\"intro\":\"亲，退货前请先联系客服确认地址哦\",\"is_open\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "参数失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesRemindSetSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "内容超长（HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"售后内容最大长度不超过200个汉字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-is-open",
											summary = "is_open 非法",
											value = "{\"data\":{\"message\":\"是否开启参数不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-intro-required",
											summary = "开启但内容为空",
											value = "{\"data\":{\"message\":\"售后内容必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.remind.set】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.remind.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.remind.set")
	@PostMapping(value = "/aftersales/remind", name = "售后提醒内容设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setRemind(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(aftersalesRemindService.setRemind(merged, request));
	}

	@Operation(
			summary = "更新售后备注",
			description =
					"鉴权面 admin：AdminAuth 拦截器；服务层仅认 Operator JWT 请求属性（POS-only 会话在服务层按「未登录」"
							+ "包装为 401）。入参 2 键（aftersales_bn/remark）：query/form 与 JSON body 双通道合并（body 优先）。"
							+ " 校验：aftersales_bn 必填（空/\"0\" 报「售后单号必填」）；remark Unicode 码点数 >150 报"
							+ "「字数请不要超过150个！」；按 JWT company_id + 单号查主行，查无报「未查询到更新数据」。"
							+ " 语义：remark 键存在且非 null 时写 distributor_remark 并刷新 update_time（空串清空备注）后重读返回；"
							+ "键缺失或 null 时不写库仅回读。无异步/第三方副作用。"
							+ " 成功 data 为主行数组（35 键库值原样，同单号多行逐行返回，通常 1 行）。"
							+ " 失败：参数/业务 HTTP 200 + data.status_code=422；company_id 缺失「企业id必填」422。",
			operationId = "aftersales.remark.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "售后备注字段（JSON body 或 query/form 双通道，body 优先）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesRemarkUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "更新店铺备注",
															value =
																	"{\"aftersales_bn\":\"202311270000001\",\"remark\":\"已与客户电话确认\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=主行数组；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesRemarkUpdateSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "备注更新成功（返回更新后主行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{"
															+ "\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,"
															+ "\"user_id\":5,\"salesman_id\":0,\"item_bn\":\"BN001\",\"shop_id\":0,"
															+ "\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\","
															+ "\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,\"refund_point\":0,"
															+ "\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":null,"
															+ "\"refuse_reason\":null,\"memo\":null,\"sendback_data\":null,"
															+ "\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":null,"
															+ "\"distributor_remark\":\"已与客户电话确认\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\","
															+ "\"merchant_id\":0,\"is_partial_cancel\":false,\"return_type\":\"logistics\","
															+ "\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freight\":0,"
															+ "\"freight_type\":\"cash\"}]}"),
									@ExampleObject(
											name = "fail-bn",
											summary = "售后单号缺失（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"售后单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "备注超长",
											value = "{\"data\":{\"message\":\"字数请不要超过150个！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无售后单",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.remark.update】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.remark.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.remark.update")
	@PutMapping(value = "/aftersales/remark", name = "更新售后备注", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<List<Map<String, Object>>> updateRemark(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(aftersalesService.updateRemark(merged, request));
	}

	/**
	 * Admin {@code POST /api/v1/aftersales/apply}: merges request and body into {@link AftersalesApplyParams}, then
	 * delegates to {@link AftersalesApplyService#apply} which routes to {@link AftersalesApplyShopApplyByNumService#shopApplyByNum}.
	 *
	 * <p>For most aftersales types, after the surrounding transaction commits, asynchronous trade-refund work is published
	 * via {@link cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher} (async listener fan-out on the dispatch bus).
	 *
	 * <p>When {@code aftersales_type} is {@code REFUND_GOODS} or {@code EXCHANGING_GOODS}, after commit the apply-by-number
	 * handle flow ({@link cn.shopex.ecshopx.aftersales.service.AftersalesApplyShopApplyByNumHandleService}, ordered
	 * post-commit step {@code performPostCommitOrdered}) publishes in sequence through {@link cn.shopex.ecshopx.common.dispatch.TradeAftersalesDispatchPublisher}
	 * (system-link trade-aftersales event) and {@link cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeAftersalesSaasErpDispatchPublisher}
	 * (third-party trade-aftersales SaaS ERP event), each routed via {@code DispatchFacade.publishEvent} on the shared dispatch bus.
	 */
	@Operation(
			summary = "创建售后申请",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。入参 12 键（见 AftersalesApplyBody）："
							+ "query/form 与 JSON body 双通道合并（body 优先）；distributor_id 例外仅 query/form 生效；"
							+ "company_id/operator 身份取自 JWT。校验链：全空报文报组合文案；Bean Validation（订单号/类型/原因/明细/"
							+ "REFUND_GOODS 须选是否到店退货）文案按字段名排序以「，」连接；refund_fee/refund_point 必填非空"
							+ "（兼容入参，实际退款额按明细重算）。订单须存在且 order_type=normal（「实体类订单才能申请售后！」）；"
							+ "NOTPAY/CANCEL 拒绝、DONE 超售后时效拒绝；自提单须已核销；REFUND_GOODS/EXCHANGING_GOODS 须已发货；"
							+ "数量按类型扣减已申请/已发货/已取消校验；退运费须整单最后一笔且不超剩余。"
							+ " 匿名订单（user_id=0）REFUND_GOODS 非到店报「匿名订单只能申请仅退款或者到店退货」。"
							+ " POS JWT 单据守卫：跨门店「无权操作其他门店单据」、clerk 非本人经手「无权操作该单据」"
							+ "（均 HTTP 200 + data.status_code=403）。"
							+ " 副作用：按明细数量拆单写 aftersales/aftersales_detail（num=N 生成 N 张数量 1 售后单）；"
							+ "事务提交后异步 TradeRefund 派发；REFUND_GOODS/EXCHANGING_GOODS 提交后依序发布系统链路与"
							+ " SaaS ERP trade-aftersales 事件（服务内，非本方法）。"
							+ " 成功 data 固定 {status:true,result:true}，不返回新建售后单号。"
							+ " 失败：参数/业务校验 HTTP 200 + data.status_code=422；JWT 缺失 401（code 401001）；"
							+ "company_id 缺失 HTTP 200 + 422「企业id必填」。",
			operationId = "aftersales.apply",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "售后申请字段（JSON body 或 query/form 双通道，body 优先；distributor_id 仅 query/form）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesApplyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "only-refund",
															summary = "仅退款申请（1 件）",
															value =
																	"{\"order_id\":1001,\"aftersales_type\":\"ONLY_REFUND\","
																			+ "\"detail\":[{\"id\":\"1\",\"num\":\"1\"}],"
																			+ "\"reason\":\"不想要了\",\"refund_fee\":\"1.00\","
																			+ "\"refund_point\":\"0\",\"description\":\"拍错了\","
																			+ "\"evidence_pic\":[],\"freight\":0,\"salesman_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true,result:true}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422；"
								+ "POS 单据守卫拒绝 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesApplySuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "受理成功（按数量拆单创建）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "全空报文（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"订单号必填,必须为整数，售后类型必选，售后原因必选，退款金额必填，退还积分必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "字段校验失败（Bean Validation 文案按字段名排序连接）",
											value =
													"{\"data\":{\"message\":\"售后明细商品ID必填，售后原因必选，售后类型必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fee-required",
											summary = "退款金额/积分缺失（兼容必填校验）",
											value = "{\"data\":{\"message\":\"退款金额必填，退还积分必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-not-found",
											summary = "订单不存在",
											value = "{\"data\":{\"message\":\"订单号为1001的订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-type",
											summary = "非实体订单",
											value = "{\"data\":{\"message\":\"实体类订单才能申请售后！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-quantity",
											summary = "数量超剩余可退",
											value = "{\"data\":{\"message\":\"示例商品 剩余可申请售后的数量为1\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-trade",
											summary = "无有效支付交易单",
											value = "{\"data\":{\"message\":\"无有效支付交易单，无法申请售后\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pos-scope",
											summary = "POS 跨门店单据（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权操作其他门店单据\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.apply】」；NON_NULL，data 省略）。"
								+ "POS 单据守卫拒绝不走本形态（HTTP 200 + data.status_code=403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.apply】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.apply")
	@PostMapping(value = "/aftersales/apply", name = "创建售后申请", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> apply(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		// Avoid HttpServletRequest as a handler parameter together with @FlexibleBody (Undertow may commit an empty 200).
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		AftersalesApplyParams params = buildApplyParams(merged, request);
		return ApiResult.ok(aftersalesApplyService.apply(request, params));
	}

	/**
	 * Admin Open API entry for recording return logistics. Delegates exclusively to
	 * {@link cn.shopex.ecshopx.aftersales.service.AftersalesSendbackService#sendback}; the controller does not publish
	 * dispatch-bus messages itself.
	 */
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "售后管理员填写寄回信息",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。控制器合并 query/form 与 JSON body（body 优先）后"
							+ "白名单仅取 aftersales_bn/corp_code/logi_no 传入服务；receiver_address/receiver_mobile 被白名单"
							+ "丢弃，sendback_data 对应字段恒存空串。"
							+ " 校验：售后单号/物流公司/运单号必填（文案以「，」连接；company_id 由 JWT 注入后参与「企业ID必填」校验）；"
							+ "运单号 trim 后长度 6~30（文案写上限 20，代码实际 30）。"
							+ " 门槛：查无报「没有售后信息」；ONLY_REFUND 报「不需要回寄货品」；progress≠1 报"
							+ "「您已提交回寄信息，请勿重复提交」。"
							+ " 副作用（事务）：主行 progress=2 + sendback_data（corp_code/logi_no/receiver_address/receiver_mobile"
							+ " 4 键 JSON）+ update_time；明细 progress=2；订单处理日志「售后单寄回商品」。"
							+ "提交后依序：系统链路 trade-aftersales-logi 派发（重读完整详情）、聚水潭派发与 Spring 同步事件、"
							+ "旺店通 Spring 事件与派发、调度等待确认收货提醒任务。"
							+ " 成功 data 为提交后重读的完整售后详情（PhpParity 对齐，42 固定键 + 条件 supplier_info，"
							+ "结构同 GET /api/v1/aftersales/{aftersales_bn}；progress=2、sendback_data 为对象）。"
							+ " 失败：参数/业务 HTTP 200 + data.status_code=422；JWT 缺失 401（code 401001）；"
							+ "company_id 缺失「企业id必填」422。",
			operationId = "aftersales.sendback",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "寄回信息字段（JSON body 或 query/form 双通道，body 优先；白名单仅 3 键生效）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesSendbackBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sendback",
															summary = "填写顺丰运单",
															value =
																	"{\"aftersales_bn\":\"202311270000001\",\"corp_code\":\"SF\","
																			+ "\"logi_no\":\"SF1234567890\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=提交后完整售后详情；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesSendbackSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "寄回信息提交成功（退货退款单 progress=2，返回完整详情）",
											value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":\"202311270000001\",\"order_"
																+ "id\":\"1001\",\"company_id\":\"1\",\"user_id\":\"5\",\"salesman_id\":\"0\",\"item_bn\":\"B"
																+ "N001\",\"shop_id\":\"0\",\"distributor_id\":\"0\",\"supplier_id\":0,\"aftersales_type\":\""
																+ "REFUND_GOODS\",\"aftersales_status\":1,\"progress\":2,\"refund_fee\":100,\"refund_point\":"
																+ "0,\"reason\":\"不想要了\",\"description\":\"拍错了\",\"evidence_pic\":[],\"refuse_reason\":null,"
																+ "\"memo\":null,\"sendback_data\":{\"corp_code\":\"SF\",\"logi_no\":\"SF1234567890\",\"recei"
																+ "ver_address\":\"\",\"receiver_mobile\":\"\"},\"sendconfirm_data\":[],\"third_data\":null,"
																+ "\"aftersales_address\":\"\",\"distributor_remark\":\"\",\"create_time\":1700000000,\"updat"
																+ "e_time\":1700000000,\"contact\":\"张三\",\"mobile\":\"13800138000\",\"merchant_id\":\"0\",\""
																+ "is_partial_cancel\":false,\"return_type\":\"logistics\",\"return_distributor_id\":\"0\",\""
																+ "self_delivery_operator_id\":\"0\",\"freight\":0,\"freight_type\":\"cash\",\"salesman\":[],"
																+ "\"refund_info\":{},\"detail\":[{\"detail_id\":\"1\",\"company_id\":\"1\",\"distributor_id"
																+ "\":\"0\",\"user_id\":\"5\",\"aftersales_bn\":\"202311270000001\",\"order_id\":\"1001\",\"s"
																+ "ub_order_id\":\"1\",\"goods_id\":\"1\",\"item_id\":\"1\",\"item_bn\":\"BN001\",\"item_name"
																+ "\":\"示例商品\",\"order_item_type\":\"normal\",\"item_pic\":null,\"num\":1,\"refund_fee\":100,"
																+ "\"refund_point\":0,\"aftersales_type\":\"REFUND_GOODS\",\"progress\":2,\"aftersales_status"
																+ "\":1,\"create_time\":1700000000,\"update_time\":null,\"auto_refuse_time\":\"0\",\"refunded"
																+ "_num\":0,\"orderItem\":{\"id\":\"1\",\"order_id\":\"1001\",\"company_id\":\"1\",\"user_id"
																+ "\":\"5\",\"goods_id\":\"1\",\"item_id\":\"1\",\"item_bn\":\"BN001\",\"goods_bn\":\"GBN001"
																+ "\",\"cost_fee\":0,\"commission_fee\":0,\"shop_id\":\"0\",\"act_id\":\"0\",\"is_total_store"
																+ "\":false,\"distributor_id\":\"0\",\"item_name\":\"示例商品\",\"item_unit\":\"件\",\"pic\":null,"
																+ "\"num\":1,\"price\":100,\"cost_price\":0,\"market_price\":100,\"total_fee\":100,\"rebate\""
																+ ":0,\"total_rebate\":0,\"templates_id\":0,\"item_fee\":100,\"member_discount\":0,\"coupon_d"
																+ "iscount\":0,\"discount_fee\":0,\"discount_info\":[],\"order_item_type\":\"normal\",\"is_ra"
																+ "te\":false,\"auto_close_aftersales_time\":0,\"create_time\":1700000000,\"update_time\":nul"
																+ "l,\"delivery_corp\":null,\"delivery_code\":null,\"delivery_img\":null,\"delivery_time\":nu"
																+ "ll,\"delivery_status\":\"PENDING\",\"aftersales_status\":\"NO_APPLY\",\"refunded_fee\":0,"
																+ "\"fee_type\":\"CNY\",\"fee_rate\":1,\"fee_symbol\":\"￥\",\"cny_fee\":100,\"item_point\":0,"
																+ "\"point\":0,\"item_spec_desc\":null,\"volume\":0,\"weight\":0,\"point_fee\":0,\"is_logisti"
																+ "cs\":false,\"share_points\":0,\"delivery_item_num\":0,\"cancel_item_num\":0,\"get_points\""
																+ ":0,\"supplier_id\":0,\"is_prescription\":0,\"is_invoice\":0,\"supplier_name\":\"\"},\"supp"
																+ "lier_name\":\"\"}],\"order_info\":{\"order_id\":\"1001\",\"title\":null,\"company_id\":\"1"
																+ "\",\"user_id\":\"5\",\"act_id\":null,\"mobile\":null,\"commission_fee\":0,\"freight_fee\":"
																+ "0,\"freight_point\":0,\"freight_point_fee\":0,\"freight_type\":\"cash\",\"item_fee\":\"100"
																+ "\",\"item_point\":0,\"cost_fee\":0,\"total_fee\":\"100\",\"market_fee\":null,\"step_paid_f"
																+ "ee\":0,\"total_rebate\":0,\"distributor_id\":\"0\",\"order_holder\":\"self\",\"receipt_typ"
																+ "e\":\"logistics\",\"ziti_code\":\"0\",\"shop_id\":\"0\",\"ziti_status\":\"NOTZITI\",\"orde"
																+ "r_status\":null,\"order_source\":\"member\",\"order_type\":\"normal\",\"order_class\":\"no"
																+ "rmal\",\"auto_cancel_time\":null,\"auto_cancel_seconds\":0,\"auto_finish_time\":null,\"is_"
																+ "distribution\":false,\"source_id\":null,\"monitor_id\":null,\"salesman_id\":\"0\",\"pos_st"
																+ "ore_account_id\":0,\"delivery_corp\":null,\"delivery_corp_source\":null,\"delivery_code\":"
																+ "null,\"delivery_img\":null,\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CA"
																+ "NCEL\",\"delivery_time\":null,\"end_time\":null,\"end_date\":\"\",\"receiver_name\":null,"
																+ "\"receiver_mobile\":null,\"receiver_zip\":null,\"receiver_state\":null,\"receiver_city\":n"
																+ "ull,\"receiver_district\":null,\"receiver_address\":null,\"member_discount\":0,\"coupon_di"
																+ "scount\":0,\"discount_fee\":0,\"create_time\":1700000000,\"update_time\":null,\"fee_type\""
																+ ":\"CNY\",\"fee_rate\":1,\"fee_symbol\":\"￥\",\"cny_fee\":100,\"point\":0,\"pay_type\":\"\""
																+ ",\"pay_channel\":null,\"remark\":null,\"distributor_remark\":\"\",\"third_params\":[],\"in"
																+ "voice\":null,\"send_point\":0,\"is_rate\":false,\"is_invoiced\":false,\"invoice_number\":n"
																+ "ull,\"audit_status\":\"processing\",\"audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\""
																+ ":0,\"uppoint_use\":0,\"point_up_use\":0,\"pay_status\":\"NOTPAY\",\"get_points\":0,\"bonus"
																+ "_points\":0,\"get_point_type\":0,\"pack\":null,\"is_shopscreen\":false,\"is_logistics\":fa"
																+ "lse,\"is_profitsharing\":1,\"profitsharing_status\":1,\"order_auto_close_aftersales_time\""
																+ ":0,\"profitsharing_rate\":null,\"bind_auth_code\":null,\"extra_points\":0,\"sale_salesman_"
																+ "distributor_id\":\"0\",\"bind_salesman_id\":\"0\",\"bind_salesman_distributor_id\":\"0\","
																+ "\"chat_id\":null,\"is_consumption\":0,\"app_pay_type\":\"07\",\"app_pay_type_desc\":\"微信小程"
																+ "序\",\"merchant_id\":\"0\",\"subdistrict_parent_id\":\"0\",\"subdistrict_id\":\"0\",\"build"
																+ "ing_number\":\"\",\"house_number\":\"\",\"operator_id\":0,\"left_aftersales_num\":0,\"sour"
																+ "ce_from\":null,\"self_delivery_status\":\"NOTMERCHANT\",\"self_delivery_operator_id\":\"0"
																+ "\",\"self_delivery_fee\":0,\"self_delivery_time\":0,\"supplier_id\":0,\"self_delivery_end_"
																+ "time\":null,\"offline_payment_status\":-1,\"prescription_status\":0,\"invoice_status\":\"P"
																+ "ENDING\",\"dm_point_preid\":null,\"type\":0,\"taxable_fee\":0,\"identity_id\":null,\"ident"
																+ "ity_name\":null,\"total_tax\":0,\"is_online_order\":\"1\",\"discount_info\":[]},\"app_info"
																+ "\":{\"buttons\":[{\"type\":\"confirm\",\"name\":\"确认收货\"},{\"type\":\"contact\",\"name\":"
																+ "\"联系客户\"}],\"progress_msg\":\"消费者回寄，等待商家收货确认\",\"status_msg\":\"处理中\",\"order_info\":{\"or"
																+ "der_id\":\"1001\",\"title\":null,\"company_id\":\"1\",\"user_id\":\"5\",\"act_id\":null,\""
																+ "mobile\":null,\"commission_fee\":0,\"freight_fee\":0,\"freight_point\":0,\"freight_point_f"
																+ "ee\":0,\"freight_type\":\"cash\",\"item_fee\":\"100\",\"item_point\":0,\"cost_fee\":0,\"to"
																+ "tal_fee\":\"100\",\"market_fee\":null,\"step_paid_fee\":0,\"total_rebate\":0,\"distributor"
																+ "_id\":\"0\",\"order_holder\":\"self\",\"receipt_type\":\"logistics\",\"ziti_code\":\"0\","
																+ "\"shop_id\":\"0\",\"ziti_status\":\"NOTZITI\",\"order_status\":null,\"order_source\":\"mem"
																+ "ber\",\"order_type\":\"normal\",\"order_class\":\"normal\",\"auto_cancel_time\":null,\"aut"
																+ "o_cancel_seconds\":0,\"auto_finish_time\":null,\"is_distribution\":false,\"source_id\":nul"
																+ "l,\"monitor_id\":null,\"salesman_id\":\"0\",\"pos_store_account_id\":0,\"delivery_corp\":n"
																+ "ull,\"delivery_corp_source\":null,\"delivery_code\":null,\"delivery_img\":null,\"delivery_"
																+ "status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CANCEL\",\"delivery_time\":null,\"end_ti"
																+ "me\":null,\"end_date\":\"\",\"receiver_name\":null,\"receiver_mobile\":null,\"receiver_zip"
																+ "\":null,\"receiver_state\":null,\"receiver_city\":null,\"receiver_district\":null,\"receiv"
																+ "er_address\":null,\"member_discount\":0,\"coupon_discount\":0,\"discount_fee\":0,\"create_"
																+ "time\":1700000000,\"update_time\":null,\"fee_type\":\"CNY\",\"fee_rate\":1,\"fee_symbol\":"
																+ "\"￥\",\"cny_fee\":100,\"point\":0,\"pay_type\":\"\",\"pay_channel\":null,\"remark\":null,"
																+ "\"distributor_remark\":\"\",\"third_params\":[],\"invoice\":null,\"send_point\":0,\"is_rat"
																+ "e\":false,\"is_invoiced\":false,\"invoice_number\":null,\"audit_status\":\"processing\",\""
																+ "audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\":0,\"uppoint_use\":0,\"point_up_use\":"
																+ "0,\"pay_status\":\"NOTPAY\",\"get_points\":0,\"bonus_points\":0,\"get_point_type\":0,\"pac"
																+ "k\":null,\"is_shopscreen\":false,\"is_logistics\":false,\"is_profitsharing\":1,\"profitsha"
																+ "ring_status\":1,\"order_auto_close_aftersales_time\":0,\"profitsharing_rate\":null,\"bind_"
																+ "auth_code\":null,\"extra_points\":0,\"sale_salesman_distributor_id\":\"0\",\"bind_salesman"
																+ "_id\":\"0\",\"bind_salesman_distributor_id\":\"0\",\"chat_id\":null,\"is_consumption\":0,"
																+ "\"app_pay_type\":\"07\",\"app_pay_type_desc\":\"微信小程序\",\"merchant_id\":\"0\",\"subdistric"
																+ "t_parent_id\":\"0\",\"subdistrict_id\":\"0\",\"building_number\":\"\",\"house_number\":\""
																+ "\",\"operator_id\":0,\"left_aftersales_num\":0,\"source_from\":null,\"self_delivery_status"
																+ "\":\"NOTMERCHANT\",\"self_delivery_operator_id\":\"0\",\"self_delivery_fee\":0,\"self_deli"
																+ "very_time\":0,\"supplier_id\":0,\"self_delivery_end_time\":null,\"offline_payment_status\""
																+ ":-1,\"prescription_status\":0,\"invoice_status\":\"PENDING\",\"dm_point_preid\":null,\"typ"
																+ "e\":0,\"taxable_fee\":0,\"identity_id\":null,\"identity_name\":null,\"total_tax\":0,\"is_o"
																+ "nline_order\":\"1\",\"discount_info\":[]},\"create_date\":\"2023-11-15 06:13:20\"},\"distr"
																+ "ibutor_info\":{},\"is_jushuitan\":false}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失（「，」连接，HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"售后单号必填，物流公司不能为空，物流单号不能为空,运单号不能小于6,运单号不能大于20\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-logi-length",
											summary = "运单号长度非法（文案上限 20，实际校验 30）",
											value =
													"{\"data\":{\"message\":\"物流单号不能为空,运单号不能小于6,运单号不能大于20\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-only-refund",
											summary = "仅退款单无需回寄",
											value = "{\"data\":{\"message\":\"不需要回寄货品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "重复提交（progress≠1）",
											value = "{\"data\":{\"message\":\"您已提交回寄信息，请勿重复提交\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无售后单",
											value = "{\"data\":{\"message\":\"没有售后信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.sendback】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.sendback】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.sendback")
	@PostMapping(value = "/aftersales/sendback", name = "售后管理员填写寄回信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> sendback(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		LinkedHashMap<String, Object> whitelist = new LinkedHashMap<>();
		whitelist.put("aftersales_bn", merged.get("aftersales_bn"));
		whitelist.put("corp_code", merged.get("corp_code"));
		whitelist.put("logi_no", merged.get("logi_no"));
		return ApiResult.ok(aftersalesSendbackService.sendback(whitelist, request));
	}

	private static AftersalesApplyParams buildApplyParams(LinkedHashMap<String, Object> merged, HttpServletRequest request) {
		AftersalesApplyParams p = new AftersalesApplyParams();
		p.setDetail(merged.get("detail"));
		p.setOrderId(longVal(merged.get("order_id")));
		p.setAftersalesType(str(merged.get("aftersales_type")));
		p.setGoodsReturnedRaw(merged.get("goods_returned"));
		p.setReason(str(merged.get("reason")));
		p.setDescription(str(merged.get("description")));
		p.setEvidencePic(merged.get("evidence_pic"));
		Object rf = merged.get("refund_fee");
		p.setRefundFeeRaw(rf == null ? "" : String.valueOf(rf).trim());
		Object rp = merged.get("refund_point");
		p.setRefundPointRaw(rp == null ? "" : String.valueOf(rp).trim());
		Object fr = merged.get("freight");
		if (fr instanceof Number n) {
			p.setFreight(n.intValue());
		} else if (fr != null && !String.valueOf(fr).isBlank()) {
			try {
				p.setFreight(Integer.parseInt(String.valueOf(fr).trim()));
			} catch (NumberFormatException e) {
				p.setFreight(0);
			}
		}
		Object sm = merged.get("salesman_id");
		if (sm != null) {
			p.setSalesmanId(longVal(sm));
		}
		String dist = request.getParameter("distributor_id");
		if (dist != null && !dist.isBlank()) {
			p.setDistributorId(longVal(dist));
		}
		return p;
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}
}
