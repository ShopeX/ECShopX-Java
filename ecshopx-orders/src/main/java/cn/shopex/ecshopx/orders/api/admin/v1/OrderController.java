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
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersBusinessReceiptActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersBusinessReceiptSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelDeliveryStaffActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelDeliveryStaffBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelDeliveryStaffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmCancelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmCancelBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmGoodsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmGoodsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmReceiptActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmReceiptBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersConfirmReceiptSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryPackagConfirmActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryPackagConfirmBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryPackagConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryStaffConfirmActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryStaffConfirmBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryStaffConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliverySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateOldActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateOldBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateOldSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaolistActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaolistSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaosetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaosetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceNumberActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceNumberBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceNumberSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoicedActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoicedBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoicedSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownConfirmActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownConfirmBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMarkdownSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersProcessDrugActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersProcessLogActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersProcessLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersQrWriteoffActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersQrWriteoffBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersQrWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersWriteoffActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersWriteoffBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersWriteoffInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersWriteoffInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRemarksUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRemarksUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRemarksUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSettingSetBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersProcessDrugBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersProcessDrugSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryDetailsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryDetailsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.AdminCancelDeliveryStaffService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderCancelService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderConfirmCancelService;
import cn.shopex.ecshopx.orders.service.admin.AdminProcessDrugOrdersService;
import cn.shopex.ecshopx.orders.service.admin.AdminConfirmDeliveryPackagService;
import cn.shopex.ecshopx.orders.service.admin.AdminConfirmDeliveryStaffService;
import cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderConfirmReceiptService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderMarkDownService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderProcessLogListService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderSetInvoicedService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryOldService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryService;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryTrackerPullService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderCancelInfoService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderDetailService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderListService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateRemarksService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleAdminRefundDepositService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateInvoiceNumberService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderQrWriteoffService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderWriteoffService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderValiditySettingSetService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryBusinessReceiptService;
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryConfirmGoodsService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminGetInvoiceListService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminSetInvoiceService;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;

@AdminAuth
@ShopLog
@Tag(name = "管理端-订单", description = "订单发票/同城配接单/确认退回/发货/改价/取消/核销/详情/列表等（orders admin）")
@RestController("ordersAdminV1Order")
@RequestMapping("/api/v1")
public class OrderController {

	private final UserOrderInvoiceAdminSetInvoiceService userOrderInvoiceAdminSetInvoiceService;
	private final UserOrderInvoiceAdminGetInvoiceListService userOrderInvoiceAdminGetInvoiceListService;
	private final LocalDeliveryBusinessReceiptService localDeliveryBusinessReceiptService;
	private final LocalDeliveryConfirmGoodsService localDeliveryConfirmGoodsService;
	private final AdminNormalOrderConfirmReceiptService adminNormalOrderConfirmReceiptService;
	private final AdminOrderDeliveryService adminOrderDeliveryService;
	private final AdminOrderSetInvoicedService adminOrderSetInvoicedService;
	private final AdminOrderUpdateInvoiceNumberService adminOrderUpdateInvoiceNumberService;
	private final AdminOrderMarkDownService adminOrderMarkDownService;
	private final AdminOrderProcessLogListService adminOrderProcessLogListService;
	private final AdminCancelDeliveryStaffService adminCancelDeliveryStaffService;
	private final AdminConfirmDeliveryPackagService adminConfirmDeliveryPackagService;
	private final AdminConfirmDeliveryStaffService adminConfirmDeliveryStaffService;
	private final AdminOrderCancelService adminOrderCancelService;
	private final AdminOrderConfirmCancelService adminOrderConfirmCancelService;
	private final AdminProcessDrugOrdersService adminProcessDrugOrdersService;
	private final AdminOrderValiditySettingSetService adminOrderValiditySettingSetService;
	private final OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	private final AdminOrderQrWriteoffService adminOrderQrWriteoffService;
	private final AdminOrderWriteoffService adminOrderWriteoffService;
	private final AdminOrderUpdateDeliveryService adminOrderUpdateDeliveryService;
	private final AdminOrderUpdateDeliveryOldService adminOrderUpdateDeliveryOldService;
	private final AdminOrderUpdateRemarksService adminOrderUpdateRemarksService;
	private final AdminDeliveryTrackerPullService adminDeliveryTrackerPullService;
	private final AdminOrderCancelInfoService adminOrderCancelInfoService;
	private final AdminOrderDetailService adminOrderDetailService;
	private final AdminOrderListService adminOrderListService;
	private final OrderPresaleAdminRefundDepositService orderPresaleAdminRefundDepositService;

	public OrderController(
			UserOrderInvoiceAdminSetInvoiceService userOrderInvoiceAdminSetInvoiceService,
			UserOrderInvoiceAdminGetInvoiceListService userOrderInvoiceAdminGetInvoiceListService,
			LocalDeliveryBusinessReceiptService localDeliveryBusinessReceiptService,
			LocalDeliveryConfirmGoodsService localDeliveryConfirmGoodsService,
			AdminNormalOrderConfirmReceiptService adminNormalOrderConfirmReceiptService,
			AdminOrderDeliveryService adminOrderDeliveryService,
			AdminOrderSetInvoicedService adminOrderSetInvoicedService,
			AdminOrderUpdateInvoiceNumberService adminOrderUpdateInvoiceNumberService,
			AdminOrderMarkDownService adminOrderMarkDownService,
			AdminOrderProcessLogListService adminOrderProcessLogListService,
			AdminCancelDeliveryStaffService adminCancelDeliveryStaffService,
			AdminConfirmDeliveryPackagService adminConfirmDeliveryPackagService,
			AdminConfirmDeliveryStaffService adminConfirmDeliveryStaffService,
			AdminOrderCancelService adminOrderCancelService,
			AdminOrderConfirmCancelService adminOrderConfirmCancelService,
			AdminProcessDrugOrdersService adminProcessDrugOrdersService,
			AdminOrderValiditySettingSetService adminOrderValiditySettingSetService,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			AdminOrderQrWriteoffService adminOrderQrWriteoffService,
			AdminOrderWriteoffService adminOrderWriteoffService,
			AdminOrderUpdateDeliveryService adminOrderUpdateDeliveryService,
			AdminOrderUpdateDeliveryOldService adminOrderUpdateDeliveryOldService,
			AdminOrderUpdateRemarksService adminOrderUpdateRemarksService,
			AdminDeliveryTrackerPullService adminDeliveryTrackerPullService,
			AdminOrderCancelInfoService adminOrderCancelInfoService,
			AdminOrderDetailService adminOrderDetailService,
			AdminOrderListService adminOrderListService,
			OrderPresaleAdminRefundDepositService orderPresaleAdminRefundDepositService) {
		this.userOrderInvoiceAdminSetInvoiceService = userOrderInvoiceAdminSetInvoiceService;
		this.userOrderInvoiceAdminGetInvoiceListService = userOrderInvoiceAdminGetInvoiceListService;
		this.localDeliveryBusinessReceiptService = localDeliveryBusinessReceiptService;
		this.localDeliveryConfirmGoodsService = localDeliveryConfirmGoodsService;
		this.adminNormalOrderConfirmReceiptService = adminNormalOrderConfirmReceiptService;
		this.adminOrderDeliveryService = adminOrderDeliveryService;
		this.adminOrderSetInvoicedService = adminOrderSetInvoicedService;
		this.adminOrderUpdateInvoiceNumberService = adminOrderUpdateInvoiceNumberService;
		this.adminOrderMarkDownService = adminOrderMarkDownService;
		this.adminOrderProcessLogListService = adminOrderProcessLogListService;
		this.adminCancelDeliveryStaffService = adminCancelDeliveryStaffService;
		this.adminConfirmDeliveryPackagService = adminConfirmDeliveryPackagService;
		this.adminConfirmDeliveryStaffService = adminConfirmDeliveryStaffService;
		this.adminOrderCancelService = adminOrderCancelService;
		this.adminOrderConfirmCancelService = adminOrderConfirmCancelService;
		this.adminProcessDrugOrdersService = adminProcessDrugOrdersService;
		this.adminOrderValiditySettingSetService = adminOrderValiditySettingSetService;
		this.orderValiditySettingRedisReadService = orderValiditySettingRedisReadService;
		this.adminOrderQrWriteoffService = adminOrderQrWriteoffService;
		this.adminOrderWriteoffService = adminOrderWriteoffService;
		this.adminOrderUpdateDeliveryService = adminOrderUpdateDeliveryService;
		this.adminOrderUpdateDeliveryOldService = adminOrderUpdateDeliveryOldService;
		this.adminOrderUpdateRemarksService = adminOrderUpdateRemarksService;
		this.adminDeliveryTrackerPullService = adminDeliveryTrackerPullService;
		this.adminOrderCancelInfoService = adminOrderCancelInfoService;
		this.adminOrderDetailService = adminOrderDetailService;
		this.adminOrderListService = adminOrderListService;
		this.orderPresaleAdminRefundDepositService = orderPresaleAdminRefundDepositService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport（Operator/POS 双 JWT，POS 优先）：company_id 缺失/非法或 claims 空 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001）。"
							+ "入参仅 query/form（GET 不读 body）。**分派**：order_type 缺省 → association 表（17 键行）；"
							+ "normal（可配 order_class：groups/seckill/drug/shopguide/pointsmall/excard/community/shopadmin/employee_purchase/bargain；"
							+ "order_class=crossborder → type=1）/membercard → normal 族行；service（order_class=groups/seckill）/groups → service 行；"
							+ "supplier_order → supplier 行；bargain → normal_bargain；**未知组合 → 嵌入 422「无此类型订单！」**。"
							+ "order_class=point/deposit → 改写 pay_type 过滤（不改分派）。"
							+ "分页 page/pageSize 宽松 parseInt（非法归缺省 1/20，<1 归 1）；order_by=asc 且 order_type 非空 → create_time ASC，否则 DESC。"
							+ "过滤（AdminOrderListFilterBuilder）：order_id **<16 位模糊 LIKE，≥16 位精确**；order_status 别名"
							+ "（ordercancel/refundprocess/refundsuccess/notship/cancelapply/ziti/shipping/payed_partial/finish/reviewpass/"
							+ "done_noinvoice/done_invoice，其余大写直配）；main_status 有效时**重置 order_status 相关过滤**再套用同别名；"
							+ "时间 4 键日期自动补 00:00:00/23:59:59；salesman_mobile 查无 → salesman_id=-1；supplier_name 查无 → order_id=0（空结果）；"
							+ "salespersonname → 导购名查 user_id 集合（normal 族 salesman_id|in / association promoter_user_id）；"
							+ "JWT 范围：merchant → merchant_id、supplier → supplier_id、非 admin 且 normal/service/缺省 → shop_ids 兜底 shop_id|in、"
							+ "distributor → distributor_id 兜底；order_class_exclude 仅 order_type=normal 生效（逗号分隔 notin）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 list（四形态行，见 OrdersListSuccessEnvelope）/"
							+ "pager{count,page_no,page_size}/filter（生效条件回显，键名运行时决定）/datapass_block。"
							+ "行富化：normal 族 decorate（items/trade snake 50 键/cancelData/dada/app_info/处方问诊/店铺标签等）+ user_delete；"
							+ "post（order_type 非空）salesman_info 33 键/distributor_info/username/source_name/item_holder/supplier_name；"
							+ "app_info.buttons 首位恒插「备注」按钮。**DataPass 遮罩**（datapass_block≠0）：receiver_name/mobile/receiver_mobile/"
							+ "receiver_address/username/导购 name/mobile 脱敏、operator_desc 分段脱敏、buttons 剔除 contact、行加 data_masking=true。"
							+ "副作用：**无**（只读多表 SELECT + lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(order.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 list/pager/filter/datapass_block。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（无此类型订单！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "normal 族（行展示代表键，全量见 OrdersListNormalRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"order_id\":\"202311010001\",\"company_id\":1,"
															+ "\"user_id\":1,\"order_type\":\"normal\",\"order_class\":\"normal\",\"order_status\":\"PAYED\","
															+ "\"total_fee\":\"90\",\"create_time\":1700000000,\"items\":[],\"trade\":{},"
															+ "\"cancelData\":{},\"can_apply_cancel\":0,\"can_apply_aftersales\":1,\"dada\":{},"
															+ "\"prescription_data\":[],\"diagnosis_data\":[],\"user_delete\":false,"
															+ "\"salesman_info\":[],\"distributor_info\":{\"name\":\"平台自营\"},\"distributor_name\":\"平台自营\","
															+ "\"app_info\":{\"buttons\":[{\"type\":\"remark\",\"name\":\"备注\"}]}}],"
															+ "\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":20},"
															+ "\"filter\":{\"company_id\":1,\"order_type\":\"normal\"},\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-association",
											summary = "order_type 缺省（association 17 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"order_id\":\"202311010001\",\"company_id\":1,"
															+ "\"title\":\"示例商品\",\"user_id\":1,\"mobile\":\"13800000000\",\"order_type\":\"normal\","
															+ "\"order_class\":\"normal\",\"order_status\":\"PAYED\",\"shop_id\":0,\"distributor_id\":0,"
															+ "\"source_id\":0,\"monitor_id\":0,\"promoter_user_id\":0,\"total_fee\":90,"
															+ "\"create_time\":1700000000,\"salesman_id\":0,\"items\":[]}],"
															+ "\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":20},\"filter\":{\"company_id\":1},\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "未知订单类型（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；宽松 parseInt，非法归缺省；<1 归 1）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；宽松 parseInt；<1 归 1）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
			description = "订单类型分派（缺省 → association 表；normal/service/supplier_order/membercard/bargain/groups；未知 → 422「无此类型订单！」）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "order_class", required = false,
			description = "订单种类（normal 下：groups/seckill/drug/shopguide/pointsmall/excard/community/shopadmin/employee_purchase/bargain/crossborder〔→type=1〕；"
					+ "service 下：groups/seckill；point/deposit → 改写 pay_type 过滤）",
			schema = @Schema(type = "string"), example = "groups")
	@Parameter(in = ParameterIn.QUERY, name = "order_by", required = false,
			description = "排序（asc → create_time 升序，仅 order_type 非空生效；其余降序）", schema = @Schema(type = "string"), example = "desc")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（**<16 位模糊 LIKE，≥16 位精确匹配**）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "order_status", required = false,
			description = "订单状态（别名 ordercancel/refundprocess/refundsuccess/notship/cancelapply/ziti/shipping/payed_partial/finish/reviewpass/"
					+ "done_noinvoice/done_invoice；其余值大写直配；空白/\"0\" 忽略）",
			schema = @Schema(type = "string"), example = "notship")
	@Parameter(in = ParameterIn.QUERY, name = "main_status", required = false,
			description = "主状态（有效时**重置 order_status 相关过滤**后套用同别名映射）", schema = @Schema(type = "string"), example = "notpay")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "下单时间起（日期自动补 00:00:00；支持日期时间/@epoch/相对表达式；非法忽略）", schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "下单时间止（日期自动补 23:59:59）", schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "delivery_time_begin", required = false,
			description = "发货时间起（同下单时间解析）", schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "delivery_time_end", required = false,
			description = "发货时间止（日期补 23:59:59）", schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "pay_type", required = false,
			description = "支付方式精确匹配（order_class=point/deposit 时被覆写）", schema = @Schema(type = "string"), example = "wxpayjs")
	@Parameter(in = ParameterIn.QUERY, name = "purchase_mode", required = false,
			description = "企业购购买方式（cash/prepaid_point；EXISTS 关联过滤）", schema = @Schema(type = "string"), example = "cash")
	@Parameter(in = ParameterIn.QUERY, name = "receiver_name", required = false,
			description = "收货人姓名精确匹配", schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "receiver_mobile", required = false,
			description = "收货人手机号精确匹配", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "invoice_status", required = false,
			description = "开票状态：DONE/PENDING/PARTAIL", schema = @Schema(type = "string"), example = "PENDING")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "下单手机号精确匹配", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID 精确匹配", schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "source_id", required = false,
			description = "来源 ID 精确匹配", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "monitor_id", required = false,
			description = "监控页面 ID 精确匹配", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "act_id", required = false,
			description = "营销活动 ID 精确匹配", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "enterprise_id", required = false,
			description = "企业 ID（入 filter 回显；normal 查询未见消费点）", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "source_from", required = false,
			description = "来源端（入 filter 回显；pc/h5/wxapp/aliapp/unknow/dianwu）", schema = @Schema(type = "string"), example = "wxapp")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_identity", required = false,
			description = "推广员身份（入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "推广员手机号（入 filter 回显）", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "receipt_type", required = false,
			description = "收货方式：logistics/ziti/dada/merchant（order_status 别名可覆写）", schema = @Schema(type = "string"), example = "logistics")
	@Parameter(in = ParameterIn.QUERY, name = "self_delivery_status", required = false,
			description = "自配送状态：CONFIRMING/RECEIVEORDER/PACKAGED/DELIVERING/DONE/NOTMERCHANT", schema = @Schema(type = "string"), example = "PACKAGED")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_type", required = false,
			description = "店铺类型（入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "order_class_exclude", required = false,
			description = "排除订单种类（逗号分隔 notin；**仅 order_type=normal 生效**）", schema = @Schema(type = "string"), example = "pointsmall,excard")
	@Parameter(in = ParameterIn.QUERY, name = "is_invoiced", required = false,
			description = "是否已开票（非 0 → true）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "is_online_order", required = false,
			description = "是否线上订单（仅 \"0\"/\"1\" 生效）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID 精确匹配（优先于 JWT shop_ids 兜底）", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID 精确匹配（association 路径映射到 shop_id 列；优先于 JWT distributor 兜底）", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "subdistrict_parent_id", required = false,
			description = "街道 ID（入 filter 回显）", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "subdistrict_id", required = false,
			description = "社区 ID（入 filter 回显）", schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "delivery_staff_id", required = false,
			description = "自配送员 ID（→ self_delivery_operator_id 精确匹配）", schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
			description = "商品名（EXISTS 订单商品行 LIKE 模糊）", schema = @Schema(type = "string"), example = "示例商品")
	@Parameter(in = ParameterIn.QUERY, name = "title", required = false,
			description = "订单标题 LIKE 模糊", schema = @Schema(type = "string"), example = "示例")
	@Parameter(in = ParameterIn.QUERY, name = "order_holder", required = false,
			description = "订单归属（逗号分隔 in：self/distributor/supplier/self_supplier）", schema = @Schema(type = "string"), example = "self,distributor")
	@Parameter(in = ParameterIn.QUERY, name = "salesman_mobile", required = false,
			description = "导购手机号（查 salesman_id；**查无 → -1 → 空结果**）", schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "salespersonname", required = false,
			description = "导购姓名（查明文名 → user_id 集合；normal 族 salesman_id|in / association promoter_user_id；查无忽略）", schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "supplier_name", required = false,
			description = "供应商名（模糊查 operator_id 集合 EXISTS 过滤；**查无 → order_id=0 → 空结果**）", schema = @Schema(type = "string"), example = "示例供应商")
	@Parameter(in = ParameterIn.QUERY, name = "is_prescription_order", required = false,
			description = "处方单过滤（仅 \"0\"/\"1\" 生效；EXISTS orders_prescription；启用后接受 user_family_* 5 键）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "user_family_name", required = false,
			description = "用药人姓名（仅 is_prescription_order 有效时入 filter；LIKE）", schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "user_family_id_card", required = false,
			description = "用药人身份证号（仅处方过滤时入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "user_family_phone", required = false,
			description = "用药人手机号（仅处方过滤时入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "user_family_gender", required = false,
			description = "用药人性别（仅处方过滤时入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "user_family_age", required = false,
			description = "用药人年龄（仅处方过滤时入 filter 回显）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（真值 → 收货人/手机号/用户名/导购信息脱敏 + data_masking=true + buttons 剔除 contact；非数字真值 → 1）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "order.list.get")
	@GetMapping(value = "/orders", name = "订单列表")
	public ApiResult<Map<String, Object>> getOrderList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		return ApiResult.ok(adminOrderListService.getOrderList(companyId, jwt, request));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DataPass
	@Operation(
			summary = "订单详情",
			operationId = "order.info.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.requireCompanyId（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字/≤0 → "
							+ "UnauthorizedException → 真实 401 包装信封（code=401001，原文案不透出）；claims 空 → 「未登录」401。**本端点 company_id 有 ≤0 校验**。"
							+ "入参：path order_id（trim；空白/非数字/公司范围 assoc 查无 → 422「此订单不存在！」）；"
							+ "query x-datapass-block 可选（遮罩开关真值：非空白且非 \"0\"/\"false\"；@DataPass 拦截器对非豁免账号未获 datapass 授权时写同名 request 属性，属性真值同样触发遮罩）。"
							+ "类型门槛：effectiveOrderType（order_type 小写；normal/service 且 order_class 异于自身且非 normal/service → ot_oc）须 supportsNormalPipeline"
							+ "（normal/normal_shopadmin/service/service_* 前缀/bargain/normal_bargain/normal_* 前缀；membercard/supplier_order 排除），否则 → 422「无此类型订单！」。"
							+ "复用 buildOrderBundle(checkaftersales=true)：orderInfo 163 键上限（基础 126 + bundle 27 + 覆盖 6 + parity 7 − 移除 3）；"
							+ "afterSaleInfo 恒 {list,total_count} 信封；can_apply_aftersales 计算（PENDING/CANCEL 阻断）；NOTPAY 超时合成 CANCEL；"
							+ "tradeInfo/tradeList camelCase 51 键（tradeInfo 无交易 {}）。订单行查无 → **BadRequestException 嵌入 500**「订单号为{id}的订单不存在」（HTTP 200 + data.status_code=500）。"
							+ "覆盖层：supplier 会话（operator_type=supplier 且 supplier_id>0）items 过滤 + supplier_order 三状态覆写 + 状态文案重算；"
							+ "profit（order_profit 行 30 键或 []）；user_delete；app_info.delivery_log 时间线（元素恒 5 键）；"
							+ "DataPass 遮罩（mobile/receiver_name/receiver_mobile/receiver_address 脱敏、buttons 剔除 contact）；"
							+ "salespersonInfo（5 键或 []）；pos_store_account_info（7 键或 {}）；sale_salesman_distributor_info（formatted 77 键或 []）；"
							+ "distributor/distributor_info（77 键上限，同一对象；平台退运费=0 覆盖）；community_activity（条件键 order_class=community，18 键或 null）；"
							+ "派生费用 4 键（point_freight_fee/item_total_fee/promotion_discount/item_fee_new）；"
							+ "PHP parity（13 ID 键字符串化、act_id 0→null、third_params null→[]、cancelData/dada 空→[]、trade camel、profit 23 键字符串化 + rule 解码）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 8 键上限。"
							+ "**只读无副作用**：SELECT + Redis 读（取消设置/线下支付/支付类型描述/自配送规则/平台售后设置）；无 DB 写/异步/第三方；GET 不触发 @ShopLog。"
							+ "@Activated(order.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 8 键上限（orderInfo 163 键上限见 OrdersOrderDetailOrderInfo）。"
								+ "失败也走 HTTP 200：data.status_code=422（此订单不存在！ / 无此类型订单！ / 参数错误 / OrdersBundle/Order.order_not_found）"
								+ "或 **500 嵌入码**（订单号为{id}的订单不存在，BadRequestException(500)）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersOrderDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersOrderDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（orderInfo 展示代表键，全量 163 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"orderInfo\":{\"order_id\":\"202311010001\",\"company_id\":\"1\","
															+ "\"user_id\":\"1\",\"distributor_id\":\"0\",\"order_status\":\"PAYED\","
															+ "\"order_class\":\"normal\",\"receipt_type\":\"logistics\","
															+ "\"pay_status\":\"PAYED\",\"create_time\":1700000000,\"items\":[],"
															+ "\"can_apply_cancel\":1,\"can_apply_aftersales\":1,\"refund_freight\":0,"
															+ "\"refund_freight_amount\":0,\"dada\":[],\"order_status_msg\":\"已付款待发货\","
															+ "\"estimate_get_points\":\"0\",\"delivery_type\":\"new\","
															+ "\"latest_aftersale_time\":0,\"user_delete\":false,"
															+ "\"salespersonInfo\":[],\"pos_store_account_info\":{},"
															+ "\"sale_salesman_distributor_info\":[],\"distributor_name\":\"平台自营\","
															+ "\"distributor_info\":{\"distributor_id\":0,\"company_id\":\"1\","
															+ "\"name\":\"平台自营\",\"store_name\":\"平台自营\",\"store_address\":\"\"},"
															+ "\"subdistrict_parent\":\"\",\"subdistrict\":\"\","
															+ "\"point_freight_fee\":0,\"item_total_fee\":\"90\","
															+ "\"promotion_discount\":0,\"item_fee_new\":100,"
															+ "\"orders_purchase_info\":null},"
															+ "\"tradeInfo\":{},\"tradeList\":[],\"cancelData\":[],"
															+ "\"afterSaleInfo\":{\"list\":[],\"total_count\":0},"
															+ "\"profit\":[],\"distributor\":{\"distributor_id\":0,"
															+ "\"company_id\":\"1\",\"name\":\"平台自营\"}}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "此订单不存在！（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "无此类型订单！（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-500",
											summary = "订单行查无（HTTP 仍 200，data.status_code=500 嵌入码）",
											value =
													"{\"data\":{\"message\":\"订单号为202311010001的订单不存在\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 requireCompanyId claims 缺失/company_id null/非数字/≤0 或 claims 空抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
			description = "订单号（path；trim；空白/非数字/公司范围 assoc 查无 → 嵌入 422「此订单不存在！」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（可选；非空白且非 \"0\"/\"false\" 即真值 → mobile/receiver_* 脱敏、buttons 剔除 contact；拦截器属性真值同样触发）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "order.info.get")
	@GetMapping(value = "/order/{order_id}", name = "订单详情")
	public ApiResult<Map<String, Object>> getOrderDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderId) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		return ApiResult.ok(adminOrderDetailService.getOrderDetail(companyId, orderId, jwt, request));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单操作详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001）；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失 → null/0）。"
							+ "path orderId：**任意字符串**（trim 后字符串匹配 order_id 列，无数值校验；查无 → data []）。GET 不读 body。"
							+ "过滤：company_id 精确 + operator_type=supplier 会话仅 supplier_id ∈ {0, JWT operator_id}（平台记录+本供应商）；"
							+ "create_time DESC, id DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为行数组（每行恒 15 键，见 OrdersProcessLogRow）："
							+ "operator_name 存储值解密，admin 且 operator_id>0 → 操作员 mobile 覆写；pics 存储 JSON 解码（null/空/失败 → null）；"
							+ "params 存储 JSON 字符串原样透传。"
							+ "**DataPass 遮罩**：请求属性或 query x-datapass-block 真值（非 0/false/空白）→ operator_name 为 CN 手机号时脱敏。"
							+ "副作用：**无**（只读 SELECT orders_process_log + 操作员信息 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(order.process.log.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.process.log.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 行数组（15 键；无记录 []）。"
								+ "本方法无 BadRequest/Resource 路径。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersProcessLogSuccessEnvelopeDoc.class,
													OrdersProcessLogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "操作记录（行 15 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,\"order_id\":202311010001,\"company_id\":1,"
															+ "\"supplier_id\":0,\"operator_type\":\"admin\",\"operator_id\":1,\"operator_name\":\"13800000000\","
															+ "\"remarks\":\"订单改价\",\"detail\":\"订单号：202311010001，手动改价\","
															+ "\"params\":\"{\\\"order_id\\\":202311010001,\\\"down_type\\\":\\\"total\\\",\\\"total_fee\\\":9900}\","
															+ "\"is_show\":true,\"pics\":null,\"delivery_remark\":null,\"create_time\":1700000000,\"update_time\":1700000000}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-masked",
											summary = "DataPass 遮罩（operator_name 脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,\"order_id\":202311010001,\"company_id\":1,"
															+ "\"supplier_id\":0,\"operator_type\":\"admin\",\"operator_id\":1,\"operator_name\":\"138****0000\","
															+ "\"remarks\":\"订单改价\",\"detail\":\"订单号：202311010001，手动改价\",\"params\":null,"
															+ "\"is_show\":true,\"pics\":null,\"delivery_remark\":null,\"create_time\":1700000000,\"update_time\":null}]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.process.log.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.PATH, name = "orderId", required = true,
			description = "订单号（**任意字符串**，trim 后字符串匹配 order_id 列，无数值校验；查无 → data []）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（真值〔非 0/false/空白〕→ operator_name 为 CN 手机号时脱敏；亦可由 DataPass 拦截器写请求属性）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "order.process.log.get")
	@GetMapping(value = "/order/process/{orderId}", name = "订单操作详情")
	public ApiResult<List<Map<String, Object>>> getOrderProcessLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = null;
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorIdJwt = readOperatorIdFromJwt(request);
		boolean dataMask = parseDatapassBlockForOrderProcessLog(request) != 0;
		List<Map<String, Object>> rows =
				adminOrderProcessLogListService.getOrderProcessLog(
						companyId, operatorType, operatorIdJwt, orderId, dataMask);
		return ApiResult.ok(rows);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发票列表",
			operationId = "invoice.list.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；company_id 无 ≤0 校验。"
							+ "入参 6 个可选 query（宽松解析，非法归缺省）：user_id/id/status（缺省 0=不过滤，非 0 精确匹配；非数字按 0）、"
							+ "order_id（缺省 \"0\"；空白/\"0\" 不过滤，否则字符串精确匹配）、page（缺省 1，<1 归 1）、pageSize（缺省 20，<1 归 20，无上限）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（id 降序分页）。"
							+ "行 = **存储 invoice JSON 原样透传（键名运行时决定；证实键 fapiaoinfo/fapiaoinfo_red/fapiaoinfo_query/fapiaoinfo_query_red）**"
							+ "+ 固定追加 10 键：orderInfo（**三态**：false〔order_id 空白/非数字/关联查无〕/ {}〔详情构建「订单不存在」降级〕/ 153 键订单详情树）、"
							+ "id/order_id/user_id/status、type_hz 恒「电子发票」、tax_rate 恒 \"0.13\"、user_name 恒「李健」、download_url 恒固定 COS URL（代码硬编码）、"
							+ "amount（元字符串 2 位小数：orderInfo.total_fee/100；fapiaoinfo 为 list/map 时覆写 Σ price×num）。"
							+ "失败：关联存在但订单行缺失 → BadRequest 嵌入 **500**「订单号为{id}的订单不存在」；其余 Resource 上抛 → 嵌入 422；"
							+ "@Activated(invoice.list.get) 失败 → 嵌入 500 + code（400500/400002/42014）；真实 401/403/500。"
							+ "**只读**：SELECT orders_user_invoice + 逐行订单详情构建（orders/items/assoc/trade/cancel/rel_dada/rel_ziti/delivery/商品目录/规格/企业购）；"
							+ "无 DB 写/异步/第三方；GET 不触发 @ShopLog 操作员日志。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：500（订单号为{id}的订单不存在，BadRequest 嵌入码）/"
								+ " 422（其余 Resource 文案）；@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersFapiaolistSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersFapiaolistActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发票行（orderInfo 降级 {} 形态；对象形态见 OrdersFapiaolistOrderInfo 153 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"orderInfo\":{},\"id\":1,"
															+ "\"order_id\":\"202311010001\",\"user_id\":1,\"status\":0,\"type_hz\":\"电子发票\","
															+ "\"tax_rate\":\"0.13\",\"user_name\":\"李健\","
															+ "\"download_url\":\"https://erp-test-1300056727.cos.ap-chengdu.myqcloud.com/pc/JPG/15b9aecdf66b4f4fb40e36784f6eb3db-_MG_9228.JPG\","
															+ "\"amount\":\"0.00\",\"fapiaoinfo\":[{\"price\":0.9,\"num\":1}]}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配发票（list 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-order-notfound",
											summary = "关联存在但订单行缺失（嵌入 500）",
											value = "{\"data\":{\"message\":\"订单号为202311010001的订单不存在\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【invoice.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "invoice.list.get")
	@GetMapping(value = "/fapiaolist", name = "发票列表")
	public ApiResult<Map<String, Object>> getInvoiceList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
					description = "用户 ID 过滤（缺省 \"0\"=不过滤；非数字按 0；非 0 精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "user_id", required = false, defaultValue = "0") String userIdStr,
			@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
					description = "发票记录 ID 过滤（缺省 \"0\"=不过滤；非数字按 0；非 0 精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "id", required = false, defaultValue = "0") String idStr,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（缺省 \"0\"；空白/\"0\" 不过滤；否则字符串精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "order_id", required = false, defaultValue = "0") String orderIdStr,
			@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
					description = "开票状态过滤（缺省 \"0\"=不过滤；非数字按 0；非 0 精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "status", required = false, defaultValue = "0") String statusStr,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（缺省 1；非数字/<1 归 1）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageStr,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（缺省 20；非数字/<1 归 20；无上限）",
					schema = @Schema(type = "string"), example = "20")
			@RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeStr) {
		long companyId = readCompanyIdFromJwt(request);
		long uid = parseLongDefault(userIdStr, 0L);
		Long filterUserId = uid == 0L ? null : Long.valueOf(uid);
		Long filterId =
				parseLongDefault(idStr, 0L) == 0L
						? null
						: Long.valueOf(parseLongDefault(idStr, 0L));
		String orderIdRaw = orderIdStr == null ? "" : orderIdStr.trim();
		String filterOrderId =
				orderIdRaw.isEmpty() || "0".equals(orderIdRaw) ? null : orderIdRaw;
		int filterStatus = parseIntDefault(statusStr, 0);
		int page = parseIntDefault(pageStr, 1);
		if (page < 1) {
			page = 1;
		}
		int pageSize = parseIntDefault(pageSizeStr, 20);
		if (pageSize < 1) {
			pageSize = 20;
		}
		return ApiResult.ok(
				userOrderInvoiceAdminGetInvoiceListService.getInvoiceList(
						companyId, filterUserId, filterId, filterOrderId, filterStatus, page, pageSize));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发票操作",
			operationId = "invoice.set",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；company_id 无 ≤0 校验。"
							+ "入参 6 个可选 query：user_id/order_id（过滤，0/空白不过滤）、id（过滤 + **操作目标行**）、"
							+ "**status 为操作类型（非过滤）**：2 开票（id 命中行、行 status=1 且无 fapiaoinfo → 航信开票 kptype=1 + 查询）、"
							+ "5 红冲（id 命中行、行 status=2 → 航信红冲 kptype=2 + 查询）、8 仅查询（页内全部行）、其余仅列表；"
							+ "page（缺省 1，<1 归 1）、pageSize（缺省 20，<1 归 20，无上限）。"
							+ "**GET 触发写操作**：航信 returnCode=0000 → UPDATE 行 status 为请求 status；否则仅更新 invoice JSON。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count + 条件键 query_res（最后查询结果）/"
							+ "red_res（最后红冲结果）。行 = 存储 invoice JSON 透传（键名运行时决定）+ 固定 6 键（id/order_id/user_id/status/"
							+ "type_hz 恒空串/amount 恒 \"0\"）+ 条件键 fapiaoinfo/fapiaoinfo_red（航信开票结果 4 键含 FPQQLSH）/"
							+ "fapiaoinfo_query/fapiaoinfo_query_red（查询 result [{c_url}]）。"
							+ "失败均嵌入（HTTP 200）：422 发票数据格式错误/订单号缺失/发票接口配置不完整/发票接口地址未配置/航信接口调用失败: {msg}/"
							+ "未查询到更新数据/订单详情构建 Resource 文案；500 订单号为{id}的订单不存在（BadRequest 嵌入码）；"
							+ "@Activated(invoice.set) 失败 → 嵌入 500 + code（400500/400002/42014）；真实 401/403/500。"
							+ "副作用：UPDATE orders_user_invoice + 第三方航信 POST XML（DES 加密，开票/红冲/查询）+ "
							+ "SELECT 发票分页/订单详情/会员信息/发票配置；GET 不触发 @ShopLog 操作员日志。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count + 条件键 query_res/red_res。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（发票数据格式错误 / 订单号缺失 / 发票接口配置不完整 /"
								+ " 发票接口地址未配置 / 航信接口调用失败: {msg} / 未查询到更新数据）；500（订单号为{id}的订单不存在，BadRequest 嵌入码）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersFapiaosetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersFapiaosetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "status=8 查询操作（行含 fapiaoinfo_query + data.query_res）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"order_id\":\"202311010001\","
															+ "\"user_id\":1,\"status\":1,\"type_hz\":\"\",\"amount\":\"0\","
															+ "\"fapiaoinfo_query\":[{\"c_url\":\"https://example.com/fapiao/1.pdf\"}]}],"
															+ "\"total_count\":1,\"query_res\":{\"returnCode\":\"0000\",\"returnMessage\":\"成功\","
															+ "\"result\":[{\"c_url\":\"https://example.com/fapiao/1.pdf\"}]}}}"),
									@ExampleObject(
											name = "success-issue",
											summary = "status=2 开票成功（行含 fapiaoinfo，status 回写 2）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"order_id\":\"202311010001\","
															+ "\"user_id\":1,\"status\":2,\"type_hz\":\"\",\"amount\":\"0\","
															+ "\"fapiaoinfo\":{\"returnCode\":\"0000\",\"returnMessage\":\"成功\",\"result\":[],"
															+ "\"FPQQLSH\":\"HX1_202311010001_1700000000000\"},"
															+ "\"fapiaoinfo_query\":[{\"c_url\":\"https://example.com/fapiao/1.pdf\"}]}],"
															+ "\"total_count\":1,\"query_res\":{\"returnCode\":\"0000\",\"returnMessage\":\"成功\","
															+ "\"result\":[{\"c_url\":\"https://example.com/fapiao/1.pdf\"}]}}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "发票接口配置不完整（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票接口配置不完整\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-hangxin",
											summary = "航信接口调用失败（嵌入 422，msg 动态）",
											value = "{\"data\":{\"message\":\"航信接口调用失败: Connection refused\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【invoice.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/航信运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "invoice.set")
	@GetMapping(value = "/fapiaoset", name = "发票操作")
	public ApiResult<Map<String, Object>> setInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
					description = "用户 ID 过滤（缺省 \"0\"=不过滤；非数字按 0；非 0 精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "user_id", required = false, defaultValue = "0") String userIdStr,
			@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
					description = "发票记录 ID（过滤 + **操作目标行**：status=2/5 仅对 id 命中的行执行开票/红冲；缺省 \"0\"=不过滤且不触发开票/红冲）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "id", required = false, defaultValue = "0") String idStr,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号过滤（缺省 \"0\"；空白/\"0\" 不过滤；否则字符串精确匹配）",
					schema = @Schema(type = "string"), example = "0")
			@RequestParam(name = "order_id", required = false, defaultValue = "0") String orderIdStr,
			@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
					description = "**操作类型（非过滤）**：2 开票（行 status=1 且无 fapiaoinfo）/ 5 红冲（行 status=2）/ 8 仅查询 / 其余仅列表；缺省 0",
					schema = @Schema(type = "string"), example = "8")
			@RequestParam(name = "status", required = false, defaultValue = "0") String statusStr,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（缺省 1；非数字/<1 归 1）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageStr,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（缺省 20；非数字/<1 归 20；无上限）",
					schema = @Schema(type = "string"), example = "20")
			@RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeStr) {
		long companyId = readCompanyIdFromJwt(request);
		long uid = parseLongDefault(userIdStr, 0L);
		Long filterUserId = uid == 0L ? null : uid;
		long requestInvoiceId = parseLongDefault(idStr, 0L);
		String orderIdRaw = orderIdStr == null ? "" : orderIdStr.trim();
		String filterOrderId =
				orderIdRaw.isEmpty() || "0".equals(orderIdRaw) ? null : orderIdRaw;
		int status = parseIntDefault(statusStr, 0);
		int page = parseIntDefault(pageStr, 1);
		if (page < 1) {
			page = 1;
		}
		int pageSize = parseIntDefault(pageSizeStr, 20);
		if (pageSize < 1) {
			pageSize = 20;
		}
		Map<String, Object> payload =
				userOrderInvoiceAdminSetInvoiceService.setInvoice(
						companyId, status, requestInvoiceId, filterUserId, filterOrderId, page, pageSize);
		return ApiResult.ok(payload);
	}

	private static long parseWriteoffOrderIdOrNotFound(String orderIdPath) {
		if (orderIdPath == null || orderIdPath.isBlank()) {
			throw new ResourceException("此订单不存在！");
		}
		try {
			long id = Long.parseLong(orderIdPath.trim());
			if (id <= 0L) {
				throw new ResourceException("此订单不存在！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new ResourceException("此订单不存在！");
		}
	}

	private static String mergeWriteoffPickupcode(String pickupcodeParam, Map<String, Object> body) {
		if (body != null && body.containsKey("pickupcode")) {
			Object raw = body.get("pickupcode");
			if (raw != null) {
				String t = String.valueOf(raw).trim();
				if (StringUtils.hasText(t)) {
					return t;
				}
			}
		}
		if (pickupcodeParam != null) {
			String t = pickupcodeParam.trim();
			if (StringUtils.hasText(t)) {
				return t;
			}
		}
		return null;
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Map<String, Object> jwt = cn.shopex.ecshopx.common.auth.DualJwtSupport.claims(request);
		if (jwt == null) {
			throw new UnauthorizedException("未登录");
		}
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

	private static int parseDatapassBlockForOrderProcessLog(HttpServletRequest request) {
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Number n && n.intValue() != 0) {
			return 1;
		}
		if (Boolean.TRUE.equals(attr)) {
			return 1;
		}
		if (attr != null) {
			String t = attr.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return 1;
			}
		}
		String p = request.getParameter("x-datapass-block");
		if (p == null || p.trim().isEmpty() || "0".equals(p.trim()) || "false".equalsIgnoreCase(p.trim())) {
			return 0;
		}
		return 1;
	}

	private static long parseLongDefault(String s, long dflt) {
		if (s == null || s.isBlank()) {
			return dflt;
		}
		try {
			return Long.parseLong(s.trim());
		} catch (NumberFormatException e) {
			return dflt;
		}
	}

	private static int parseIntDefault(String s, int dflt) {
		if (s == null || s.isBlank()) {
			return dflt;
		}
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return dflt;
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "取消订单申请信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；不读取 operator_type/operator_id。"
							+ "入参：path order_id 必填（trim 非空白，空白 → 嵌入 422「此订单不存在！」；**无数值校验**，SQL 字符串绑定比较 order_id={0}，"
							+ "非数字通常查无 → 空数组）；query order_type 可选（null/空串/\"0\" → normal；18 类白名单按小写判定：service/bargain/normal_bargain/"
							+ "normal/supplier_order/service_groups/groups/normal_groups/membercard/normal_seckill/service_seckill/normal_drug/"
							+ "normal_shopguide/normal_pointsmall/normal_excard/normal_community/normal_shopadmin/normal_employee_purchase，"
							+ "不在白名单 → 嵌入 422「无此类型订单！」；**查询按原值精确匹配 order_type**，如 NORMAL 过白名单但通常查无 → 空数组）。无 body。"
							+ "查询 orders_cancel_orders（company_id+order_id+order_type LIMIT 1）：查无 → **data=[] 空数组**；"
							+ "命中 → data 恒 22 键取消申请视图（cancelRowToFullMap 21 键原生类型：cancel_id/order_id/company_id/supplier_id/shop_id/"
							+ "user_id/distributor_id/total_fee 数字、fee_rate 浮点；+ freight_fee 取 orders_normal_orders.freight_fee，订单查无/null 归一 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**。"
							+ "副作用：无（只读 2 次 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。"
							+ "@Activated(order.cancel.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.cancel.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；命中取消单 data 恒 22 键取消申请视图；查无 data=[] 空数组。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：此订单不存在！（path 空白）/ 无此类型订单！（order_type 不在白名单）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCancelInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCancelInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中取消申请（data 22 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":1001,\"order_id\":202311010001,"
															+ "\"company_id\":1,\"supplier_id\":0,\"shop_id\":0,\"user_id\":1,\"distributor_id\":0,"
															+ "\"order_type\":\"normal\",\"total_fee\":90,\"progress\":0,\"cancel_from\":\"shop\","
															+ "\"cancel_reason\":\"客户现在不想购买\",\"shop_reject_reason\":null,\"refund_status\":\"WAIT_CHECK\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"fee_type\":\"CNY\",\"fee_rate\":1.0,"
															+ "\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"wechat\",\"freight_fee\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无取消单（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "path order_id 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "order_type 不在白名单（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.cancel.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.cancel.info")
	@GetMapping(value = "/order/{order_id}/cancelinfo", name = "取消订单申请信息")
	public ApiResult<Object> getOrderCancelInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
					description = "订单号（path 必填；trim 非空白，空白 → 嵌入 422「此订单不存在！」；无数值校验，SQL 字符串绑定比较，非数字通常查无 → data=[]）",
					schema = @Schema(type = "string"), example = "202311010001")
			@PathVariable("order_id") String orderId,
			@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
					description = "订单类型（可选；null/空串/\"0\" → normal；18 类白名单按小写判定，不在白名单 → 嵌入 422「无此类型订单！」；"
							+ "查询按原值精确匹配，大写值过白名单但通常查无 → data=[]）",
					schema = @Schema(type = "string"), example = "normal")
			@RequestParam(name = "order_type", required = false) String orderType) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(
				adminOrderCancelInfoService.getOrderCancelInfo(companyId, orderId, orderType));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "确认取消审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0）。supplier 会话（operator_type=supplier）以 operator_id 为 "
							+ "supplier_id 审核本供应商售前取消退款（抽象白名单含 normal/预售等；normal_pointsmall 走积分商城逐笔分支）。"
							+ "入参：path order_id 必填（trim 空白 → 嵌入 422「订单号必填」；Long.parseLong 失败 → 422「订单号格式错误」；覆写 body/query 同名键）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）。"
							+ "请求 4 用户键：check_cancel（必填，1 同意/0 拒绝；布尔与 \"true\"/\"false\" 忽略大小写归一 1/0；空 → 422「是否同意必填」；"
							+ "非 0/1 → 422「是否同意取值无效」）、shop_reject_reason（拒绝时必填，trim 空白 → 422「拒绝退款时原因必填」）、"
							+ "order_type（可选，null/trim 空 → normal；normal_pointsmall 积分商城分支；supplier_order/membercard/15 类抽象白名单外 → 422「无此类型订单！」）、"
							+ "refund_bn（可选，trim 空/\"0\"/≤0 视为未指定；指定按单号定位不限状态，未指定抽象分支取最新 READY 售前退款单"
							+ "（refund_type=1 且 aftersales_bn IS NULL），积分商城分支取 7 状态列表逐笔处理）。"
							+ "退款单查无：抽象 → 422「未找到可处理的退款单」；积分商城 → 422「没有查到退款单，无法同意取消订单」。"
							+ "同意校验（ensureRefundReadyForPass）：SUCCESS/REFUSE/AUDIT_SUCCESS/CANCEL/PROCESSING/CHANGE → 422「该退款单已退款成功/已拒绝/"
							+ "已审核通过/已撤销/处理中/状态异常」；其他非 READY → 422「退款单状态不允许审核通过」；拒绝要求 READY，否则 422「退款单非待审核状态，不可拒审」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为审核后重读取消单视图（cancelOrderRowToResponseMap 21 键原生类型）："
							+ "同意抽象分支 + action=pass_refund 共 22 键（progress=2/refund_status=AUDIT_SUCCESS）；"
							+ "拒绝 21 键无 action（progress=4/refund_status=SHOP_CHECK_FAILS/shop_reject_reason=入参理由）；"
							+ "积分商城逐笔 REQUIRES_NEW 返回最后一笔 21 键无 action。"
							+ "副作用（@Transactional）：UPDATE aftersales_refund（同意 AUDIT_SUCCESS/拒绝 REFUSE，0 行 → 422「退款单更新失败」）"
							+ "+ orders_cancel_orders + 主单/关联单/条件供应商子单（同意 CANCEL+SUCCESS + 库存/优惠恢复；拒绝 cancel_status FAILS）+ 主单取消状态 reconcile；"
							+ "同意另：订单查无 → 422「订单不存在」；发票状态 cancel + 流程日志 + 佣金关闭 + order_profit 置 0 + 积分退还 + 员工内购恢复 "
							+ "+ PAYED 聚水潭/旺店通 trade-cancel dispatch（action=pass_refund）+ WdtErp SpringEvent + 达达 rel 置 5；"
							+ "拒绝另：流程日志 + 达达 rel=5 时第三方 reAddOrder 并回置 1；取消单重读查无 → 422「取消单数据异常」。"
							+ "提交后：同意 SaasErpOrderSyncSpringEvent + 第三方 trade 更新 dispatch；拒绝 SaaS ERP 退款取消 + 旺店通 dispatch。"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.cancel.info，与取消申请信息共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.confirmCancel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "确认取消审核请求体（check_cancel 必填，拒绝加 shop_reject_reason；可改经 query/form 传递，JSON body 同名键覆盖 query/form；body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersConfirmCancelBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-pass",
														summary = "同意取消退款",
														value = "{\"check_cancel\":1}"),
												@ExampleObject(
														name = "body-reject",
														summary = "拒绝取消退款（理由必填）",
														value = "{\"check_cancel\":0,\"shop_reject_reason\":\"商品已出库，无法退款\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；同意抽象分支 data 22 键（含 action=pass_refund）；"
								+ "拒绝/积分商城 data 21 键（无 action）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号必填 / 订单号格式错误 / 是否同意必填 /"
								+ " 是否同意取值无效 / 拒绝退款时原因必填 / 无此类型订单！ / 未找到可处理的退款单 /"
								+ " 没有查到退款单，无法同意取消订单 / 该退款单已退款成功 / 该退款单已拒绝 / 该退款单已审核通过 / 该退款单已撤销 /"
								+ " 该退款单处理中 / 该退款单状态异常 / 退款单状态不允许审核通过 / 退款单非待审核状态，不可拒审 / 退款单更新失败 /"
								+ " 订单不存在 / 取消单数据异常。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersConfirmCancelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersConfirmCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-pass",
											summary = "同意成功（data 22 键，progress=2/refund_status=AUDIT_SUCCESS + action）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":1001,\"order_id\":\"202311010001\","
															+ "\"company_id\":1,\"supplier_id\":0,\"shop_id\":0,\"user_id\":1,\"distributor_id\":0,"
															+ "\"order_type\":\"normal\",\"total_fee\":90,\"progress\":2,\"cancel_from\":\"shop\","
															+ "\"cancel_reason\":\"客户现在不想购买\",\"shop_reject_reason\":null,\"refund_status\":\"AUDIT_SUCCESS\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"fee_type\":\"CNY\",\"fee_rate\":1.0,"
															+ "\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"wechat\",\"action\":\"pass_refund\"}}"),
									@ExampleObject(
											name = "success-reject",
											summary = "拒绝成功（data 21 键无 action，progress=4/refund_status=SHOP_CHECK_FAILS）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":1001,\"order_id\":\"202311010001\","
															+ "\"company_id\":1,\"supplier_id\":0,\"shop_id\":0,\"user_id\":1,\"distributor_id\":0,"
															+ "\"order_type\":\"normal\",\"total_fee\":90,\"progress\":4,\"cancel_from\":\"shop\","
															+ "\"cancel_reason\":\"客户现在不想购买\",\"shop_reject_reason\":\"商品已出库，无法退款\","
															+ "\"refund_status\":\"SHOP_CHECK_FAILS\",\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"wechat\"}}"),
									@ExampleObject(
											name = "fail-check-cancel",
											summary = "check_cancel 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否同意必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reject-reason",
											summary = "拒绝未填理由（嵌入 422）",
											value = "{\"data\":{\"message\":\"拒绝退款时原因必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-refund-notfound",
											summary = "无可处理退款单（嵌入 422）",
											value = "{\"data\":{\"message\":\"未找到可处理的退款单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code，别名与取消申请信息共用）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.cancel.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
		@Parameter(in = ParameterIn.QUERY, name = "check_cancel", required = false,
				description = "是否同意取消（query/form 通道；业务必填 1/0，布尔与 \"true\"/\"false\" 归一；JSON body 同名键优先覆盖；空 → 嵌入 422「是否同意必填」）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "shop_reject_reason", required = false,
				description = "商家拒绝理由（query/form 通道；check_cancel=0 时业务必填，trim 空白 → 嵌入 422「拒绝退款时原因必填」）",
				schema = @Schema(type = "string"), example = "商品已出库，无法退款"),
		@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
				description = "订单类型（query/form 通道；可选，null/trim 空 → normal；normal_pointsmall 积分商城分支；白名单外 → 嵌入 422「无此类型订单！」）",
				schema = @Schema(type = "string"), example = "normal"),
		@Parameter(in = ParameterIn.QUERY, name = "refund_bn", required = false,
				description = "退款单号（query/form 通道；可选，trim 空/\"0\"/≤0 视为未指定；未指定取最新 READY 售前退款单）",
				schema = @Schema(type = "string"), example = "2202311141234567890")
	})
	@Activated(routeAlias = "order.cancel.info")
	@PostMapping(
			value = "/order/{order_id}/confirmcancel",
			name = "确认取消审核",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> confirmOrderCancel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
					description = "订单号（path 必填；trim 空白 → 嵌入 422「订单号必填」；Long.parseLong 失败 → 422「订单号格式错误」；覆写 body/query 同名键）",
					schema = @Schema(type = "string"), example = "202311010001")
			@PathVariable("order_id") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", orderId);
		Map<String, Object> data =
				adminOrderConfirmCancelService.confirmOrderCancel(
						companyId, operatorType, operatorId, orderId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "处方单处理",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0，仅拒绝取消链使用；拒绝恒按平台 scope supplier_id=0）。"
							+ "入参：path order_id 必填（trim 空白/assoc 查无 → 嵌入 422「无效的订单号」；**无数值校验**，SQL 字符串绑定比较）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "body/query 的 order_id 被 path 值覆写。assoc.order_type（trim 小写）service/supplier_order/membercard/15 类白名单外 → 422「无此类型订单！」。"
							+ "请求 5 用户键：status（可选；缺失/null → 同意；布尔原值；字符串 trim 忽略大小写 \"true\" → 同意；\"false\"/数字/其他 → 拒绝）、"
							+ "receipt_type（可选，缺省 ziti；忽略大小写 ziti → 同意时写自提门店；其他值仅置 ziti_status=APPROVE）、"
							+ "shop_id（同意且 ziti（含缺省）时必填；truthy 且 Long.parseLong 非 0，否则 422「请选择自提门店」）、"
							+ "reject_reason（可选，拒绝原因 trim 写入取消单 cancel_reason）、other_reason（可选，拒绝整单已付兜底原因；"
							+ "已付拒绝两者均空 → 422「取消原因必选，」）。拒绝路径 cancel_reason/cancel_from=shop 由服务覆写，"
							+ "company_id/user_id/mobile 缺省由 JWT/assoc 注入（用户同名键仅透传流程日志）。"
							+ "同意：assoc.order_status=CANCEL → 422「订单已被取消，不要审核」；UPDATE 主单 ziti_status=APPROVE 0 行 → 422「订单号为{id}的订单不存在」。"
							+ "拒绝：按 assoc.delivery_status PENDING → 整单取消（cancel_from=shop）/非 PENDING → 部分取消，复用取消链全部校验文案"
							+ "（订单已取消/订单状态已不能申请取消/已发货订单不能取消/订单已审核成功，不能取消/骑手已取货，订单不能取消/"
							+ "存在待审核的子单取消，请先处理后再整单取消/不能重复取消订单/订单取消失败！/支付信息未找到！/订单状态不能申请取消/"
							+ "非部分发货订单不能取消/没有可退款商品/查询订单明细错误）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；同意/拒绝成功同形）。"
							+ "副作用（@Transactional）：同意 UPDATE orders_normal_orders.ziti_status=APPROVE（ziti 时加 shop_id/receipt_type）"
							+ "+ 条件 order_associations.shop_id/update_time + 条件 supplier_order 同写（无异步/第三方/流程日志）；"
							+ "拒绝复用整单/部分取消写链（取消单/退款单/售后单/主单关单/库存优惠积分恢复/发票状态/佣金/ERP dispatch/提交后 TradeRefund 等/流程日志）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.process.drug) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.process.drug",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "处方单处理请求体（status 缺省同意；同意且 receipt_type=ziti（缺省）时 shop_id 必填；拒绝可加 reject_reason；可改经 query/form 传递，body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersProcessDrugBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-approve",
														summary = "同意（自提门店）",
														value = "{\"status\":true,\"receipt_type\":\"ziti\",\"shop_id\":1}"),
												@ExampleObject(
														name = "body-reject",
														summary = "拒绝（走取消订单链路）",
														value = "{\"status\":false,\"reject_reason\":\"处方审核不通过\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（同意/拒绝同形）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：无效的订单号 / 无此类型订单！ /"
								+ " 订单已被取消，不要审核 / 请选择自提门店 / 订单号为{id}的订单不存在 / 取消原因必选， / 订单已取消 /"
								+ " 订单状态已不能申请取消 / 已发货订单不能取消 / 订单已审核成功，不能取消 / 骑手已取货，订单不能取消 /"
								+ " 存在待审核的子单取消，请先处理后再整单取消 / 不能重复取消订单 / 订单取消失败！ / 支付信息未找到！ /"
								+ " 订单状态不能申请取消 / 非部分发货订单不能取消 / 没有可退款商品 / 查询订单明细错误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersProcessDrugSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersProcessDrugActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "处理成功（data status=true，同意/拒绝同形）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号空白/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的订单号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ziti-shop",
											summary = "同意自提未选门店（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择自提门店\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-canceled",
											summary = "订单已取消不可审核（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已被取消，不要审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.process.drug】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
		@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
				description = "审核动作（query/form 通道；可选，缺失/null → 同意；\"true\" 忽略大小写 → 同意；\"false\"/数字/其他 → 拒绝；JSON body 同名键优先覆盖）",
				schema = @Schema(type = "string"), example = "true"),
		@Parameter(in = ParameterIn.QUERY, name = "receipt_type", required = false,
				description = "收货方式（query/form 通道；可选，缺省 ziti；ziti → 同意时写自提门店；其他值仅置 ziti_status=APPROVE）",
				schema = @Schema(type = "string"), example = "ziti"),
		@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
				description = "自提门店 ID（query/form 通道；同意且 receipt_type=ziti（含缺省）时业务必填，非 0 数字，否则 → 嵌入 422「请选择自提门店」）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "reject_reason", required = false,
				description = "拒绝原因（query/form 通道；可选，拒绝分支写入取消单 cancel_reason；已付拒绝与 other_reason 均空 → 嵌入 422「取消原因必选，」）",
				schema = @Schema(type = "string"), example = "处方审核不通过"),
		@Parameter(in = ParameterIn.QUERY, name = "other_reason", required = false,
				description = "其他原因文案（query/form 通道；可选，拒绝整单已付兜底原因校验，随流程日志 params 透传）",
				schema = @Schema(type = "string"), example = "处方信息有误")
	})
	@Activated(routeAlias = "order.process.drug")
	@PutMapping(
			value = "/order/{order_id}/processdrug",
			name = "处方单处理",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> processDrugOrders(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
					description = "订单号（path 必填；trim 空白/assoc 查无 → 嵌入 422「无效的订单号」；无数值校验，SQL 字符串绑定比较；覆写 body/query 同名键）",
					schema = @Schema(type = "string"), example = "202311010001")
			@PathVariable("order_id") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", orderId);
		adminProcessDrugOrdersService.processDrugOrders(
				companyId, operatorType, operatorId, orderId, merged);
		return ApiResult.ok(Map.of("status", true));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单配置设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001）。"
							+ "入参双通道：merged=query/form 先入 + @FlexibleBody body 后入（**同名键 body 覆盖**）；8 键全部可选，"
							+ "**缺失键归默认后整体覆写 Redis（非增量补丁）**：order_cancel_time（分钟，宽松 parseInt 缺省 15，"
							+ "**<5 → 嵌入 422「订单自动取消时间需大于等于5分钟」**）、order_finish_time（天，缺失/null/空白 → 7，否则原值透传）、"
							+ "latest_aftersale_time/auto_refuse_time/is_refund_freight/create_order_after_pay（宽松 parseInt 缺省 0；"
							+ "create_order_after_pay 仅 1 开启后生成订单）、"
							+ "auto_aftersales（宽松真值；**开启时聚水潭/旺店通 ERP 已开启且有 PAYED+WAIT_PROCESS 取消申请 → "
							+ "422「有未审核的取消订单申请，不能开启自动审批同意」**）、offline_aftersales（仅 true/\"true\" 开启）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=写入后重读配置（恒 10 键，同 GET /orders/setting/get）。"
							+ "副作用：Redis hash order_validity_setting 整体覆写 8 键 JSON + **is_refund_freight 宽松 ==1 时发布 "
							+ "RefundFreightAutoZy 事件（异步）**；ERP 校验只读 COUNT。"
							+ "@Activated(ordersetting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "ordersetting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "订单配置设置请求体（8 键全可选，缺失归默认整体覆写；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"order_cancel_time\":15,\"order_finish_time\":7,\"latest_aftersale_time\":0,"
																			+ "\"auto_refuse_time\":0,\"auto_aftersales\":false,\"offline_aftersales\":false,"
																			+ "\"is_refund_freight\":0,\"create_order_after_pay\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=写入后配置（恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单自动取消时间需大于等于5分钟 /"
								+ " 有未审核的取消订单申请，不能开启自动审批同意。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersSettingSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_finish_time\":7,\"order_cancel_time\":15,"
															+ "\"notpay_order_wxapp_notice\":0,\"latest_aftersale_time\":0,\"aftersale_close_time\":7,"
															+ "\"auto_refuse_time\":0,\"auto_aftersales\":false,\"offline_aftersales\":false,"
															+ "\"is_refund_freight\":0,\"create_order_after_pay\":0}}"),
									@ExampleObject(
											name = "fail-cancel-time",
											summary = "取消时间 <5 分钟（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单自动取消时间需大于等于5分钟\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-erp",
											summary = "ERP 开启且有待审核取消申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"有未审核的取消订单申请，不能开启自动审批同意\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【ordersetting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 写异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ordersetting.set")
	@PostMapping(
			value = "/orders/setting/set",
			name = "订单配置设置",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setOrderSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = adminOrderValiditySettingSetService.setOrderSetting(companyId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001）。"
							+ "**无任何请求参数**（query/body 均不读取；company_id 取 JWT）。GET 不读 body。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 10 键（Redis hash order_validity_setting "
							+ "field={companyId} JSON + 默认逐键兜底，解码失败全默认）：order_finish_time（天，默认 7，存储原值透传）/"
							+ "order_cancel_time（**分钟**，默认 15）/notpay_order_wxapp_notice（0/1，默认 0）/latest_aftersale_time（天，默认 0）/"
							+ "aftersale_close_time（天，默认 7）/auto_refuse_time（天，默认 0）/auto_aftersales（布尔，默认 false）/"
							+ "offline_aftersales（布尔，默认 false）/is_refund_freight（0/1，默认 0）/create_order_after_pay（0/1，默认 0，1 支付后再生成订单）。"
							+ "副作用：**无**（只读 Redis）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(orders.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "orders.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 10 键（未配置时全默认值）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersSettingGetSuccessEnvelopeDoc.class,
													OrdersSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单配置（10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_finish_time\":7,\"order_cancel_time\":15,"
															+ "\"notpay_order_wxapp_notice\":0,\"latest_aftersale_time\":0,\"aftersale_close_time\":7,"
															+ "\"auto_refuse_time\":0,\"auto_aftersales\":false,\"offline_aftersales\":false,"
															+ "\"is_refund_freight\":0,\"create_order_after_pay\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【orders.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "orders.setting.get")
	@GetMapping(value = "/orders/setting/get", name = "订单配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getOrderSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = orderValiditySettingRedisReadService.getOrderSetting(companyId);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	/**
	 * Admin {@code POST /order/{order_id}/cancel}: delegates to {@link AdminOrderCancelService#cancelOrder}. When the
	 * order is still awaiting shipment, whole-order cancellation runs in {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderFullCancelService},
	 * which schedules {@link cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher#publish} only after the
	 * surrounding database transaction commits (dispatch bus fan-out for SaaS ERP trade refund).
	 */
	@Operation(
			summary = "取消订单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0）。supplier 会话（operator_type=supplier）以 operator_id 为 "
							+ "supplier_id 走供应商子单取消（>Integer.MAX_VALUE → 嵌入 422「供应商ID无效」）。"
							+ "入参：path order_id 必填数字字符串（Long.parseLong trim 失败 → 嵌入 422「订单号格式错误」）；"
							+ "merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；其他 CT → form/query 参数 map）；"
							+ "body/query 的 order_id 被 path 值覆写、cancel_from 整单路径强制 shop，均非用户输入。"
							+ "请求 2 用户键：cancel_reason（必填，1..12 整数：1 客户现在不想购买/2 客户商品价格较贵/3 客户价格波动/4 客户商品缺货/5 客户重复下单/"
							+ "6 客户订单商品选择有误/7 客户支付方式选择有误/8 客户收货信息填写有误/9 客户发票信息填写有误/10 客户无法支付订单/11 客户长时间未付款/12 客户其他原因；"
							+ "缺失/越界/非数字 → 嵌入 422「取消原因无效」）、other_reason（可选，仅整单已付分支读取，随流程日志 params 透传）。"
							+ "路由：assoc 查无 → 422「订单号为{id}的订单不存在」；order_type≠normal → 422「实体类订单才能取消订单！」；"
							+ "delivery_status（supplier 会话按 supplier_order.delivery_status，子单查无 → 422「供应商订单不存在」）"
							+ "PENDING → AdminNormalOrderFullCancelService 整单取消（cancel_from=shop）；非 PENDING → AdminNormalOrderPartialCancelService "
							+ "部分取消（剩余未发货仅退款售后，要求主单 PAYED+PARTAIL）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：整单取消恒 21 键取消单视图（cancelToMap；"
							+ "NOTPAY → progress=3/refund_status=SUCCESS 直接关单；PAYED → progress=0/refund_status=WAIT_CHECK 建退款单待审核；"
							+ "dada 收货单 bypass 状态校验，dada_status∉{0,1,2,9,100} → 422「骑手已取货，订单不能取消」）；"
							+ "部分取消恒 7 键售后视图（aftersales_bn/company_id/order_id/user_id/refund_fee/refund_point/supplier_id）。"
							+ "副作用（@Transactional）：整单 INSERT orders_cancel_orders（repeat_cancel 开启或商家已驳回可 UPDATE 重申，否则 422「不能重复取消订单」）；"
							+ "NOTPAY 关单（UPDATE 主单/关联单 CANCEL+SUCCESS）+ 库存/优惠恢复 + 积分退还/抵扣积分扣回；"
							+ "PAYED 先校验无待审核子单取消（否则 422「存在待审核的子单取消，请先处理后再整单取消」）+ 创建退款单（无 SUCCESS trade → 422「支付信息未找到！」）"
							+ "+ 条件达达 formalCancel 第三方调用 + 主单 WAIT_PROCESS + 发票状态 cancel + 流程日志 publish（申请取消订单/取消订单）"
							+ "+ 聚水潭/旺店通 trade-cancel dispatch + WdtErp SpringEvent；SaasErpRefundSpringEvent 同步发布；"
							+ "提交后 TradeRefund（SaaS ERP 退款 fan-out）+ NormalOrderCancel dispatch。"
							+ "部分取消 INSERT aftersales/aftersales_detail/aftersales_refund（ONLY_REFUND，READY）+ 流程日志（订单售后）+ Redis 售后统计"
							+ "+ UPDATE items.cancel_item_num 累加 + 供应商子单收口（CANCEL/WAIT_BUYER_CONFIRM）/平台子单收口 + 主单全部明细处理完 reconcile 推进待收货"
							+ "+ 售后待处理通知 dispatch；auto_aftersales=true 自动审核（同意退款）并注册退款完成/发票红冲/聚水潭售后提交后调度；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.cancel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "取消订单请求体（cancel_reason 必填 1..12，可改经 query/form 传递；JSON body 同名键覆盖 query/form；body 可省）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCancelBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "按原因键取消",
														value = "{\"cancel_reason\":1}"),
												@ExampleObject(
														name = "body-other-reason",
														summary = "附其他原因文案（随流程日志透传）",
														value = "{\"cancel_reason\":12,\"other_reason\":\"客户要求取消\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；整单取消 data 恒 21 键取消单视图；部分取消 data 恒 7 键售后视图。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号格式错误 / 订单号为{id}的订单不存在 /"
								+ " 实体类订单才能取消订单！ / 取消原因无效 / 供应商ID无效 / 供应商订单不存在 / 订单已取消 / 订单状态已不能申请取消 /"
								+ " 已发货订单不能取消 / 订单已审核成功，不能取消 / 骑手已取货，订单不能取消 / 存在待审核的子单取消，请先处理后再整单取消 /"
								+ " 不能重复取消订单 / 订单取消失败！ / 支付信息未找到！ / 订单状态不能申请取消 / 非部分发货订单不能取消 /"
								+ " 没有可退款商品 / 查询订单明细错误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCancelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-full-notpay",
											summary = "未付整单取消成功（data 21 键，progress=3/refund_status=SUCCESS）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":\"1001\",\"order_id\":\"202311010001\","
															+ "\"company_id\":\"1\",\"shop_id\":0,\"user_id\":\"1\",\"distributor_id\":\"0\","
															+ "\"order_type\":\"normal\",\"total_fee\":\"90\",\"progress\":3,\"cancel_from\":\"shop\","
															+ "\"cancel_reason\":\"客户现在不想购买\",\"shop_reject_reason\":null,\"refund_status\":\"SUCCESS\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"fee_type\":\"CNY\",\"fee_rate\":1,"
															+ "\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"\",\"supplier_id\":0}}"),
									@ExampleObject(
											name = "success-full-payed",
											summary = "已付整单取消申请成功（data 21 键，progress=0/refund_status=WAIT_CHECK 待审核）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":\"1002\",\"order_id\":\"202311010001\","
															+ "\"company_id\":\"1\",\"shop_id\":0,\"user_id\":\"1\",\"distributor_id\":\"0\","
															+ "\"order_type\":\"normal\",\"total_fee\":\"90\",\"progress\":0,\"cancel_from\":\"shop\","
															+ "\"cancel_reason\":\"客户重复下单\",\"shop_reject_reason\":null,\"refund_status\":\"WAIT_CHECK\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"fee_type\":\"CNY\",\"fee_rate\":1,"
															+ "\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"wechat\",\"supplier_id\":0}}"),
									@ExampleObject(
											name = "success-partial",
											summary = "部分发货订单部分取消成功（data 7 键售后视图）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":202311141234567,\"company_id\":1,"
															+ "\"order_id\":202311010001,\"user_id\":1,\"refund_fee\":90,\"refund_point\":0,\"supplier_id\":0}}"),
									@ExampleObject(
											name = "fail-reason",
											summary = "cancel_reason 缺失/越界/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"取消原因无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "订单不存在（嵌入 422，文案含入参订单号）",
											value = "{\"data\":{\"message\":\"订单号为202311010001的订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-delivered",
											summary = "整单路径已发货（嵌入 422）",
											value = "{\"data\":{\"message\":\"已发货订单不能取消\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
		@Parameter(in = ParameterIn.QUERY, name = "cancel_reason", required = false,
				description = "取消原因键（query/form 通道；业务必填 1..12 整数，JSON body 同名键优先覆盖；缺失/越界/非数字 → 嵌入 422「取消原因无效」）",
				schema = @Schema(type = "integer", minimum = "1", maximum = "12"), example = "1"),
		@Parameter(in = ParameterIn.QUERY, name = "other_reason", required = false,
				description = "其他原因文案（query/form 通道；可选，仅整单已付分支读取，随流程日志 params 透传）",
				schema = @Schema(type = "string"), example = "客户要求取消")
	})
	@Activated(routeAlias = "order.cancel")
	@PostMapping(value = "/order/{order_id}/cancel", name = "取消订单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> cancelOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
					description = "订单号（path 必填；trim 后 Long.parseLong，非数字 → 嵌入 422「订单号格式错误」；覆写 body/query 同名键）",
					schema = @Schema(type = "string"), example = "202311010001")
			@PathVariable("order_id") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", orderId);
		Map<String, Object> data =
				adminOrderCancelService.cancelOrder(companyId, operatorType, operatorId, orderId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "order.refund.deposit")
	@PostMapping(
			value = "/order/{order_id}/refund_deposit",
			name = "预售补退定金",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> refundPresaleDeposit(
			HttpServletRequest request, @PathVariable("order_id") String orderId) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		long oid;
		try {
			oid = Long.parseLong(orderId == null ? "" : orderId.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("订单号无效");
		}
		Map<String, Object> data =
				orderPresaleAdminRefundDepositService.refundDeposit(
						companyId, oid, operatorType, operatorId);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	/**
	 * Admin batch shipment: {@code POST /api/v1/delivery} with {@code delivery_type=batch} and operator context from
	 * the authenticated admin session.
	 *
	 * @apiNote
	 * <p>The merchant admin wxapp shipment HTTP path {@code POST /api/v1/admin/wxapp/order/delivery} binds tenant scope
	 * from the operator JWT as {@code company_id}, forces batch shipment via {@code delivery_type=batch}, and carries
	 * salesperson {@code operator_type} / {@code operator_id}. This handler mirrors that contract with
	 * {@code readCompanyIdFromJwt}, {@code merged.put("delivery_type", "batch")}, JWT-derived {@code operator_type} and
	 * {@code operator_id}, and delegation to {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryService#delivery}.
	 * The surface path here is {@code POST /api/v1/delivery}. Orchestration and marketing-center fan-out evidence:
	 * {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryServiceAdminApiOrdersDeliveryNormalOrderDeliveryTriggerProbeTest}.</p>
	 * <p>Order process log publication is handled only inside {@link AdminOrderDeliveryService#delivery} and its
	 * downstream delivery pipeline (via {@link OrderProcessLogPublishPort}); this controller method must not invoke a
	 * second publish for the same shipment.
	 * <p>{@link cn.shopex.ecshopx.common.dispatch.OrdersDispatchEventNames#EVENT_NORMAL_ORDER_DELIVERY} is emitted only
	 * from {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderDeliveryCoreService} after the surrounding
	 * transaction commits. Unit tests: {@code AdminOrderDeliveryServiceAdminApiOrdersDeliveryNormalOrderDeliveryTriggerProbeTest},
	 * {@code AdminNormalOrderDeliveryCoreServiceWxappApiOrderDeliveryNormalOrderDeliveryDispatchPublishProbeTest} (no
	 * extra bus publish at this HTTP layer), including
	 * {@code deliveryNormalPhysical_salespersonBatch_afterCommit_invokesNormalOrderDeliveryPublisherOnceWithOrderAndCompanyPayload}
	 * for salesperson + batch merged params through core to the after-commit publisher.
	 * <p>{@code mvn -pl ecshopx-orders test -Dtest=AdminOrderDeliveryServiceAdminApiOrdersDeliveryNormalOrderDeliveryTriggerProbeTest}
	 * covers admin delivery orchestration and the marketing-center listener path via {@code DispatchConsumerRuntime}.
	 * <p>Marketing fan-out child {@code DispatchMessage} field literals are asserted in
	 * {@code delivery_whenNormalPhysicalSalespersonBatch_thenMarketingChildDispatchMessageLiteralsMatchPlanAndDispatchConsumerRuntimeConsumes}.
	 * <p><strong>DmCrm</strong> normal-order-delivery fan-out for the shipment sync slice is asserted in
	 * {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryServiceAdminApiOrdersDeliveryNormalOrderDeliveryTriggerProbeTest}
	 * {@code delivery_whenNormalPhysicalSalespersonBatch_thenPlanSection6DmCrmChildDispatchMessageLiteralsAndDispatchConsumerRuntimeConsumes},
	 * which locks plan section 6 DmCrm child {@code DispatchMessage} literals and records {@code DispatchConsumerRuntime}
	 * consumption evidence for that downstream path.</p>
	 * <p>The core service probe {@code deliveryNormalPhysical_salespersonBatch_afterCommit_event237DmCrmAnchor_publishOnce_twoKeyMap_9002_22}
	 * in {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderDeliveryCoreServiceWxappApiOrderDeliveryNormalOrderDeliveryDispatchPublishProbeTest}
	 * records the post-commit parent shipment-domain publish carrying only {@code order_id} and {@code company_id}.</p>
	 * <p>Further {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryServiceAdminApiOrdersDeliveryNormalOrderDeliveryTriggerProbeTest}
	 * coverage asserts AdminApi shipment orchestration through core into the shared dispatch bus: parent and DmCrm child
	 * {@code DispatchMessage} field shapes plus {@code DispatchConsumerRuntime} consumption are locked in
	 * {@code delivery_whenNormalPhysicalSalespersonBatch_event237_entry03_thenDmCrmParentAndChildDispatchMessage606505AndDispatchConsumerRuntimeConsumes}.</p>
	 */
	@Operation(
			summary = "订单发货",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport（Operator/POS 双 JWT，POS 优先）：requireCompanyId 缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；requireActingOperatorId（POS pos_store_account_id 回退 id / "
							+ "Operator operator_id）缺失/≤0 → 同 401；operator_type 宽松读取。"
							+ "POS 会话写守卫（PosOrderDocAccessGuard）：跨门店 → **HTTP 200 嵌入 403「无权操作其他门店单据」**；"
							+ "clerk 非本人经手/无经手 → 嵌入 403「无权操作该单据」；订单查无 → 嵌入 422「订单不存在」。"
							+ "入参 **CT 依赖**：application/json → JSON body；其他 CT → form/query 参数 map（控制器不再额外合并 query）。"
							+ "请求 10 用户键：order_id（必填 >0 数字字符串）、delivery_type（必填 batch/sep；supplier 会话非 sep 自动转 sep；其余值 → 500）、"
							+ "delivery_corp（必填）、delivery_code（必填；merchant 自配空白 → Redis 自动生成 yyyyMMdd#_n）、"
							+ "sepInfo（sep 必填，JSON 数组 [{id,delivery_num}]，delivery_num 正整数）、"
							+ "self_delivery_status/self_delivery_operator_id（merchant 必填）、delivery_remark/delivery_pics/upload_remaining（可选；"
							+ "upload_remaining=\"1\" 时 batch 仅发剩余）。company_id/operator_type/operator_id/supplier_id 由 JWT 注入。"
							+ "校验失败均 HTTP 200 嵌入 422（订单号缺少！/供应商标识无效/此订单不存在！/订单号为{id}的订单不存在/当前订单类型不支持发货/"
							+ "订单未支付・已取消・退款待处理・已发货不能发货/自配送必选配送状态・配送员/缺少类型・快递公司・物流单号・拆单发货信息/"
							+ "拆单信息不正确/发货商品数量・不正确・已发货・大于购买数量/供应商商品请由供应商发货/订单商品明细不存在/没有可发货的商品/"
							+ "创建发货单失败/订单关联信息不存在）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：normal 实体族 data 恒 35 键订单关联视图"
							+ "（delivery_status=DONE/PARTAIL，DONE 时 order_status=WAIT_BUYER_CONFIRM）；"
							+ "**service/bargain/非 normal 族 → 服务返回 null → data 省略（仅 code/msg，无副作用）**。"
							+ "副作用（@Transactional）：INSERT orders_delivery/orders_delivery_items；UPDATE normal_orders_items/orders_normal_orders/"
							+ "order_associations/条件 supplier_order；Redis 读 kuaidiTypeOpenConfig + merchant 自动单号自增；流程日志 publish（订单发货）；"
							+ "提交后异步 dispatch：微信发货信息/营销中心 normal-order-delivery fan-out/SaasErp 同步（有 SUCCESS trade）/第三方 trade 更新；"
							+ "发货成功通知（sep 逐商品）；@ShopLog 非 GET 操作员日志。"
							+ "@Activated(order.delivery) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.delivery",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "订单发货请求体（order_id/delivery_type/delivery_corp/delivery_code 必填；sep 加 sepInfo；merchant 自配加 self_delivery_status/self_delivery_operator_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDeliveryBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-batch",
														summary = "整单发货",
														value =
																"{\"order_id\":\"202311010001\",\"delivery_type\":\"batch\",\"delivery_corp\":\"SF\","
																		+ "\"delivery_code\":\"SF1234567890\"}"),
												@ExampleObject(
														name = "body-sep",
														summary = "拆单发货",
														value =
																"{\"order_id\":\"202311010001\",\"delivery_type\":\"sep\",\"delivery_corp\":\"SF\","
																		+ "\"delivery_code\":\"SF1234567890\",\"sepInfo\":\"[{\\\"id\\\":1,\\\"delivery_num\\\":2}]\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；normal 实体族 data 恒 35 键订单关联视图；"
								+ "service/bargain/非 normal 族 data 省略（无副作用）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（订单号缺少！/ 供应商标识无效 / 此订单不存在！ /"
								+ " 订单号为{id}的订单不存在 / 订单不存在 / 当前订单类型不支持发货 / 订单未支付，不能发货 / 订单已取消，不能发货 /"
								+ " 订单有退款待处理，不能发货 / 订单已发货，不能重复发货 / 自配送订单发货必须选择配送状态 / 自配送订单发货必须选择配送员 /"
								+ " 缺少类型 / 缺少快递公司 / 缺少物流单号 / 缺少拆单发货信息 / 缺少订单id / 拆单信息不正确 / 发货商品数量格式错误 /"
								+ " 发货商品数量错误 / 发货商品不正确 / 发货商品已发货 / 供应商商品请由供应商发货 / 发货商品数量大于购买数量 /"
								+ " 订单商品明细不存在 / 没有可发货的商品 / 创建发货单失败 / 订单关联信息不存在）；"
								+ "403（POS 守卫：无权操作其他门店单据 / 无权操作该单据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliverySuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "整单发货成功（data 35 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"authorizer_appid\":null,"
															+ "\"wxa_appid\":\"wx1234567890\",\"title\":\"示例商品\",\"total_fee\":90,\"company_id\":1,"
															+ "\"shop_id\":0,\"store_name\":\"示例店铺\",\"user_id\":1,\"salesman_id\":0,"
															+ "\"promoter_user_id\":0,\"promoter_shop_id\":0,\"source_id\":0,\"monitor_id\":0,"
															+ "\"mobile\":\"13800000000\",\"order_class\":\"normal\",\"order_type\":\"normal\","
															+ "\"order_status\":\"WAIT_BUYER_CONFIRM\",\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"is_distribution\":false,\"total_rebate\":0,\"delivery_corp\":\"SF\","
															+ "\"delivery_code\":\"SF1234567890\",\"member_discount\":0,\"coupon_discount\":10,"
															+ "\"coupon_discount_desc\":[],\"member_discount_desc\":[],\"delivery_status\":\"DONE\","
															+ "\"delivery_time\":1700000000,\"cancel_status\":\"NO_APPLY_CANCEL\",\"end_time\":null,"
															+ "\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\"}}"),
									@ExampleObject(
											name = "success-nodata",
											summary = "service/bargain/非 normal 族（data 省略，无副作用）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号缺少（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号缺少！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "订单已发货（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已发货，不能重复发货\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pos-403",
											summary = "POS 跨门店守卫（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无权操作其他门店单据\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.delivery】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 requireCompanyId/requireActingOperatorId 抛 UnauthorizedException，"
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意：POS 写守卫 ForbiddenException 走 HTTP 200 嵌入 403（见 200 响应），非本形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；delivery_type 非 batch/sep 时拆单分支空指针、"
								+ "DB/异步运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.delivery")
	@PostMapping(value = "/delivery", name = "订单发货", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> delivery(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String orderIdRaw = deliveryOrderIdFromBody(body);
		if (orderIdRaw == null) {
			throw new ResourceException("订单号缺少！");
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		String operatorType =
				jwt == null
						? ""
						: EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", orderIdRaw);
		Map<String, Object> result =
				adminOrderDeliveryService.delivery(companyId, operatorType, operatorId, merged);
		return ApiResult.ok(result);
	}

	private static String deliveryOrderIdFromBody(Map<String, Object> body) {
		if (body == null || !body.containsKey("order_id")) {
			return null;
		}
		String t = String.valueOf(body.get("order_id")).trim();
		if (t.isEmpty() || "0".equals(t)) {
			return null;
		}
		return t;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发货信息修改",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_id 宽松读 Operator JWT（缺失/非法 → 0，仅流程日志）。"
							+ "入参：path orders_delivery_id（trim，公司范围查发货单，查无 → 422「发货单不存在」）+ 双通道 merged=query+body（body 覆盖）。"
							+ "delivery_corp/delivery_code **两分支均必填**（null/空白 → 422「物流公司编码必填」/「物流公司快递号必填」）。"
							+ "按订单 receipt_type 分支：**merchant 自配** → self_delivery_status 必填且 ∈ PACKAGED/DELIVERING/DONE/CONFIRMING"
							+ "（大小写敏感；缺失 → 422「自配送状态必填」，非法 → 「自配送状态无效」）；self_delivery_operator_id 可选"
							+ "（null/空白 → 0；非数字 → 422「配送员标识无效」；CONFIRMING 取消配送清零配送员与费用；订单费用 0 且配送员 >0 → 计费："
							+ "员工查无 → 422「选择的配送员不存在，请确认」，结算方式非 order/amount → 「配送员结算方式无效」，amount 方式 total_fee 非数字 → 「订单不存在」）；"
							+ "UPDATE orders_normal_orders（状态/费用/配送员/DONE 送达时间），≠1 行 → 422「未查询到更新数据」；**返回更新前发货单 17 键**。"
							+ "**courier 快递** → UPDATE orders_delivery（corp/code/corp_name/updated；corp_name 按 kuaidi100 开关查 company_rel_logistics，查无 → 「其他」），"
							+ "≠1 行/重读 null → 422「未查询到更新数据」；**返回更新后发货单 17 键**。订单查无 → 422「订单号为{id}的订单不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 17 键发货单视图。"
							+ "副作用（@Transactional）：UPDATE orders_normal_orders 或 orders_delivery + Redis 读 kuaidiTypeOpenConfig + "
							+ "流程日志 publish（merchant 按状态文案：已打包/配送中/商品已送达/取消配送；courier「订单发货」）+ @ShopLog 非 GET 操作员日志；无第三方 HTTP。"
							+ "@Activated(order.delivery.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.delivery.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "发货信息修改请求体（delivery_corp/delivery_code 必填；merchant 自配分支加 self_delivery_status）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDeliveryUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-courier",
														summary = "快递分支修改",
														value = "{\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\"}"),
												@ExampleObject(
														name = "body-merchant",
														summary = "merchant 自配分支",
														value =
																"{\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\","
																		+ "\"self_delivery_status\":\"DONE\",\"self_delivery_operator_id\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 17 键发货单视图"
								+ "（merchant 分支更新前行 / courier 分支更新后行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：物流公司编码必填 / 物流公司快递号必填 /"
								+ " 发货单不存在 / 订单号为{id}的订单不存在 / 自配送状态必填 / 自配送状态无效 / 配送员标识无效 /"
								+ " 选择的配送员不存在，请确认 / 配送员结算方式无效 / 订单不存在 / 未查询到更新数据。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data 17 键发货单）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"orders_delivery_id\":1,\"company_id\":1,"
															+ "\"supplier_id\":0,\"order_id\":202311010001,\"user_id\":1,\"delivery_corp\":\"SF\","
															+ "\"delivery_corp_name\":\"顺丰\",\"delivery_code\":\"SF1234567890\",\"delivery_time\":1700000000,"
															+ "\"delivery_corp_source\":\"kuaidi100\",\"receiver_mobile\":\"13800000000\","
															+ "\"package_type\":\"batch\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"self_delivery_operator_id\":0,\"delivery_remark\":\"已打包\",\"delivery_pics\":\"[]\"}}"),
									@ExampleObject(
											name = "fail-corp",
											summary = "物流公司编码必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"物流公司编码必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "自配送状态无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"自配送状态无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "发货单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"发货单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.delivery.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/流程日志运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "orders_delivery_id", required = true,
			description = "发货单主键（trim 后公司范围查询；查无 → 嵌入 422「发货单不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "order.delivery.update")
	@PutMapping(
			value = "/delivery/{orders_delivery_id}",
			name = "发货信息修改",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateDelivery(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orders_delivery_id") String ordersDeliveryId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String pathOrdersDeliveryId = ordersDeliveryId == null ? "" : ordersDeliveryId.trim();
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		requireDeliveryCorpAndCodeForUpdate(merged);
		merged.put("orders_delivery_id", pathOrdersDeliveryId);
		merged.put("company_id", companyId);
		merged.put("operator_type", "admin");
		merged.put("operator_id", operatorId);
		Map<String, Object> data =
				adminOrderUpdateDeliveryService.updateDelivery(companyId, operatorId, pathOrdersDeliveryId, merged);
		return ApiResult.ok(data);
	}

	private static void requireDeliveryCorpAndCodeForUpdate(Map<String, Object> merged) {
		Object dc = merged.get("delivery_corp");
		if (dc == null || !StringUtils.hasText(String.valueOf(dc).trim())) {
			throw new BadRequestException("物流公司编码必填");
		}
		Object code = merged.get("delivery_code");
		if (code == null || !StringUtils.hasText(String.valueOf(code).trim())) {
			throw new BadRequestException("物流公司快递号必填");
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发货信息修改旧",
			operationId = "order.delivery.update.old",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_id 宽松读 Operator JWT（缺失/非法 → 0，仅流程日志与 dispatch）。"
							+ "入参：path orderId（trim；空白/公司范围 CAST 字符串匹配查无 → 422「此订单不存在！」）+ 双通道 merged=form/query 先入、**body 覆盖**；"
							+ "order_id/company_id/operator_type=admin/operator_id 由控制器强制注入，用户键不可覆盖。"
							+ "delivery_type 可选（null/空白/\"0\" → batch；必须 batch/sep，否则 → 422「订单发货类型必选」）。"
							+ "**batch 整单**：delivery_corp/delivery_code 必填（trim 空白 → 422「快递公司必填」/「快递单号必填」）；UPDATE 全部子行+订单+关联。"
							+ "**sep 拆单**：sepInfo 必填（JSON 数组或数组字符串；null/空白 → 422「拆单信息必填」；非数组/元素非对象/item_id 不可解析 → 「拆单信息格式错误」；"
							+ "元素 item_id 必填，delivery_corp/delivery_code 任一空白 → 跳过该元素；子订单查无 → 「订单号为{orderId},商品id为{item_id}的子订单不存在」）；"
							+ "顶层 delivery_corp/delivery_code 可选（缺失 → null、null → \"\"、否则 trim）写入订单/关联；有未覆盖子订单 → delivery_status=PARTAIL。"
							+ "校验：effective 类型须 normal 实体族（normal/normal_shopadmin/normal_groups/normal_drug/normal_* 前缀；membercard/supplier_order 排除），"
							+ "否则 → 422「当前订单类型不支持发货」；order_status 须 WAIT_BUYER_CONFIRM，否则 → 「订单号为{orderId}的订单未发货，不能修改发货信息」；"
							+ "订单行查无 → 「订单号为{orderId}的订单不存在」；sep 子订单集空 → 「子订单不存在」；assoc UPDATE ≠1 行/重读 null → 「订单关联信息不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 35 键订单关联视图（OrdersDeliveryData，更新后重读行）。"
							+ "副作用（@Transactional）：UPDATE orders_normal_orders_items/orders_normal_orders/order_associations + 流程日志 publish（订单发货）"
							+ "+ 提交后异步 normal-order-delivery dispatch（{order_id,company_id}）；无 @ShopLog；无第三方 HTTP。"
							+ "@Activated routeAlias=order.delivery.update（与新版发货信息修改共用；operationId 用 .old 后缀保证唯一）失败 → "
							+ "HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "发货信息修改旧请求体（batch 分支 delivery_corp/delivery_code 必填；sep 分支 sepInfo 必填；body 覆盖同名 form/query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDeliveryUpdateOldBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-batch",
														summary = "batch 整单修改",
														value =
																"{\"delivery_type\":\"batch\",\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\"}"),
												@ExampleObject(
														name = "body-sep",
														summary = "sep 拆单修改",
														value =
																"{\"delivery_type\":\"sep\",\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\","
																		+ "\"sepInfo\":[{\"item_id\":1001,\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\"}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 35 键订单关联视图（更新后重读行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：此订单不存在！ / 当前订单类型不支持发货 /"
								+ " 订单发货类型必选 / 快递公司必填 / 快递单号必填 / 拆单信息必填 / 拆单信息格式错误 / 子订单不存在 /"
								+ " 订单号为{orderId}的订单不存在 / 订单号为{orderId}的订单未发货，不能修改发货信息 /"
								+ " 订单号为{orderId},商品id为{item_id}的子订单不存在 / 订单关联信息不存在。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryUpdateOldSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryUpdateOldActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data 35 键订单关联视图）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"authorizer_appid\":\"\","
															+ "\"wxa_appid\":\"wx1234567890\",\"title\":\"示例商品\",\"total_fee\":90,\"company_id\":1,"
															+ "\"shop_id\":0,\"store_name\":\"示例店铺\",\"user_id\":1,\"salesman_id\":0,"
															+ "\"promoter_user_id\":0,\"promoter_shop_id\":0,\"source_id\":0,\"monitor_id\":0,"
															+ "\"mobile\":\"13800000000\",\"order_class\":\"normal\",\"order_type\":\"normal\","
															+ "\"order_status\":\"WAIT_BUYER_CONFIRM\",\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"is_distribution\":false,\"total_rebate\":0,\"delivery_corp\":\"SF\","
															+ "\"delivery_code\":\"SF1234567890\",\"member_discount\":0,\"coupon_discount\":10,"
															+ "\"coupon_discount_desc\":[],\"member_discount_desc\":[],\"delivery_status\":\"DONE\","
															+ "\"delivery_time\":1700000000,\"cancel_status\":\"NO_APPLY_CANCEL\",\"end_time\":0,"
															+ "\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "订单发货类型必选（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单发货类型必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notshipped",
											summary = "订单未发货不能修改（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"订单号为202311010001的订单未发货，不能修改发货信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "此订单不存在！（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.delivery.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/流程日志运行时异常未捕获也走此形态。",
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
			description = "订单号（path；trim 后公司范围 CAST 字符串匹配；空白/查无 → 嵌入 422「此订单不存在！」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Activated(routeAlias = "order.delivery.update")
	@PutMapping(
			value = "/old_delivery/{orderId}",
			name = "发货信息修改旧",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateDeliveryOld(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String pathOrderIdRaw = orderId == null ? "" : orderId.trim();
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", pathOrderIdRaw);
		merged.put("company_id", companyId);
		merged.put("operator_type", "admin");
		merged.put("operator_id", operatorId);
		Map<String, Object> data =
				adminOrderUpdateDeliveryOldService.updateDeliveryOld(
						companyId, operatorId, pathOrderIdRaw, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单备注",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001）；operator_id 宽松读（缺失 → 0，仅日志）。"
							+ "path orderId：trim 后**字符串匹配 CAST(order_id AS CHAR)**（无数值校验；空白/查无 → 嵌入 422「此订单不存在！」）；"
							+ "**控制器强制覆写 merged 的 order_id/company_id/operator_type=admin/operator_id**（客户端同值无效）。"
							+ "入参双通道：query/form + @FlexibleBody body（**body 覆盖**）；仅读 remark/is_distribution 2 键："
							+ "remark trim **码点 >150 → 422「字数请不要超过150个！」**；is_distribution **仅 true/1/\"true\"/\"1\"** → 商家备注 "
							+ "distributor_remark（允许空串清空），否则平台备注 remark（**空白 → 422「订单备注必填」**）。"
							+ "校验链：assoc 查无 → 422「此订单不存在！」；类型非 normal 实体族（membercard/supplier_order/service 拒绝）→ "
							+ "422「当前订单类型不支持修改备注」；主单查无 → 422「订单号为{id}的订单不存在」；更新后 assoc 重查无 → 422「此订单不存在！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新后订单关联视图（恒 35 键，复用 OrdersDeliveryData；"
							+ "**不含备注键**——备注写入主单）。"
							+ "副作用：UPDATE orders_normal_orders.remark 或 distributor_remark（无 @Transactional）+ 流程日志「订单备注」"
							+ "（operator_type=admin，detail 区分商家备注，提交后异步 Redis 队列）。"
							+ "@Activated(order.remarks.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.remarks.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "订单备注请求体（remark + is_distribution；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersRemarksUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "platform",
														summary = "平台备注",
														value = "{\"remark\":\"尽快发货\"}"),
												@ExampleObject(
														name = "distributor",
														summary = "商家备注（允许空串清空）",
														value = "{\"remark\":\"\",\"is_distribution\":true}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=订单关联视图（35 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：此订单不存在！ / 字数请不要超过150个！ /"
								+ " 当前订单类型不支持修改备注 / 订单备注必填 / 订单号为{id}的订单不存在。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRemarksUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRemarksUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "备注成功（data 展示代表键，全量 35 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"company_id\":1,"
															+ "\"title\":\"示例商品\",\"total_fee\":9900,\"order_status\":\"PAYED\",\"order_type\":\"normal\","
															+ "\"order_class\":\"normal\",\"delivery_status\":\"PENDING\",\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"coupon_discount_desc\":[],\"member_discount_desc\":[],\"create_time\":1700000000}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "备注超 150 码点（嵌入 422）",
											value = "{\"data\":{\"message\":\"字数请不要超过150个！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "平台备注空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单备注必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型不支持（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前订单类型不支持修改备注\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.remarks.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
			description = "订单号（trim 后字符串匹配 CAST(order_id AS CHAR)，无数值校验；空白/查无 → 嵌入 422「此订单不存在！」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Activated(routeAlias = "order.remarks.update")
	@PutMapping(
			value = "/remarks/{orderId}",
			name = "订单备注",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateRemarks(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String pathOrderIdRaw = orderId == null ? "" : orderId.trim();
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("order_id", pathOrderIdRaw);
		merged.put("company_id", companyId);
		merged.put("operator_type", "admin");
		merged.put("operator_id", operatorId);
		Map<String, Object> data =
				adminOrderUpdateRemarksService.updateRemarks(
						companyId, operatorId, pathOrderIdRaw, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "物流详情",
			operationId = "order.delivery.details",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "入参仅 query（toObjectMap）：delivery_corp（必填，空白 → 422「快递公司编码不能为空」）、"
							+ "delivery_code（必填，空白 → 422「快递单号编码不能为空」）、"
							+ "delivery_corp_source（可选，trim 后恰为 \"kuaidi100\" → 快递100 分支，否则快递鸟分支）。"
							+ "**kdniao**：Redis kdniaoKuaidiSetting 配置（EBusinessID/ApiKey〔回退 appkey〕缺失 → 422「无效的快递查询配置」；"
							+ "request_type 缺省 8001）→ POST api.kdniao.com EbusinessOrderHandle（MD5+Base64 签名）；"
							+ "Success=true → Traces 归一 AcceptTime/AcceptStation（HTML 剥离，AcceptStation 空白回退 Station），**按 AcceptTime 降序**；"
							+ "失败 → 422 Reason 动态或「查询失败，请到快递公司官网查询」。"
							+ "**kuaidi100**：Redis kuaidi100KuaidiSetting 配置（app_key/app_secret 缺失 → 422「无效的快递查询配置」）"
							+ "+ SELECT orders_delivery 取 receiver_mobile（查无 → 空串）+ 全大写 corp 查 logistics 映射 kuaidi_code（查无 → 原值）"
							+ "→ POST poll.kuaidi100.com/poll/query.do（MD5 大写签名）；result=false 或 status_code≠200 → 422 message 动态或"
							+ "「查询失败，请到快递公司官网查询」；data 数组 ftime/context 归一同 2 键（保持 API 顺序）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为轨迹数组（元素恒 2 键 AcceptTime/AcceptStation，均字符串；无轨迹 → []）。"
							+ "副作用：第三方快递鸟/快递100 API + Redis 配置读 + SELECT orders_delivery/logistics（**无 DB 写**）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(order.delivery.details) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 轨迹数组（元素恒 2 键 AcceptTime/AcceptStation；无轨迹 → []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：快递公司编码不能为空 / 快递单号编码不能为空 /"
								+ " 无效的快递查询配置 / 查询失败，请到快递公司官网查询 / kdniao Reason 动态 / kuaidi100 message 动态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryDetailsSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryDetailsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "轨迹查询成功（元素 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"AcceptTime\":\"2023-11-14 22:13:20\","
															+ "\"AcceptStation\":\"快件已签收\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无轨迹（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-corp",
											summary = "快递公司编码不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"快递公司编码不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "快递查询配置缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的快递查询配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-query",
											summary = "第三方查询失败（嵌入 422，Reason/message 动态或固定文案）",
											value = "{\"data\":{\"message\":\"查询失败，请到快递公司官网查询\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.delivery.details】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
		@Parameter(in = ParameterIn.QUERY, name = "delivery_corp", required = true,
				description = "快递公司编码（必填；trim 空白 → 嵌入 422「快递公司编码不能为空」；kuaidi100 分支全大写值查 logistics 映射 kuaidi_code）",
				schema = @Schema(type = "string"), example = "SF"),
		@Parameter(in = ParameterIn.QUERY, name = "delivery_code", required = true,
				description = "快递单号（必填；trim 空白 → 嵌入 422「快递单号编码不能为空」）",
				schema = @Schema(type = "string"), example = "SF1234567890"),
		@Parameter(in = ParameterIn.QUERY, name = "delivery_corp_source", required = false,
				description = "快递代码来源（可选；trim 后恰为 \"kuaidi100\" → 快递100 分支，其余/缺失 → 快递鸟分支）",
				schema = @Schema(type = "string"), example = "kuaidi100")
	})
	@Activated(routeAlias = "order.delivery.details")
	@GetMapping(value = "/delivery/details", name = "物流详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<List<LinkedHashMap<String, String>>> trackerpull(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> merged = FlexibleHttpServletParameterMap.toObjectMap(request);
		String deliveryCorp =
				merged.get("delivery_corp") == null ? "" : String.valueOf(merged.get("delivery_corp")).trim();
		String deliveryCode =
				merged.get("delivery_code") == null ? "" : String.valueOf(merged.get("delivery_code")).trim();
		boolean useKuaidi100 =
				merged.containsKey("delivery_corp_source")
						&& "kuaidi100".equals(String.valueOf(merged.get("delivery_corp_source")).trim());
		return ApiResult.ok(
				adminDeliveryTrackerPullService.trackerpull(
						companyId, deliveryCorp, deliveryCode, useKuaidi100));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "确认送达",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_id 宽松读 Operator JWT（缺失/非法 → 0，仅用于提交后流程日志）。"
							+ "入参 order_id 双通道：**query 优先**（trim 非空白且非 \"0\"），否则 body.order_id（字符串化 trim，非空白且非 \"0\"）；"
							+ "两通道均无效 → 422「参数有误！订单号不存在！」；非数字 → 422「订单号为{orderId}的订单不存在」。"
							+ "校验链：assoc 查无 → 422 同文案；order_type≠normal → 422「实体类订单才能取消订单！」；"
							+ "无 merchant 自配且 DONE 行 → 422「操作失败！该订单不属于商家自配或未发货！」；order_status≠WAIT_BUYER_CONFIRM → 422「没有需要完成的订单!」；"
							+ "delivery_status∉{DONE,PARTAIL} → 422「未发货订单不可确认收货」；cancel_status∉{FAILS,NO_APPLY_CANCEL} → 422「已取消订单不能确认收货!」；"
							+ "items 售后中（WAIT_SELLER_AGREE/WAIT_BUYER_RETURN_GOODS/WAIT_SELLER_CONFIRM_GOODS）→ 422「售后中的订单不能确认收货!」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 126 键订单视图"
							+ "（order_id 覆写字符串/company_id 覆写 JWT 值；order_status=DONE、end_time/order_auto_close_aftersales_time 本次写入；"
							+ "discount_info 为存储 JSON 透传，证实键 type/info/rule/discount_fee）。"
							+ "副作用：事务内 UPDATE orders_normal_orders（WAIT_BUYER_CONFIRM→DONE，0 行 → 422「没有需要完成的订单!」）/order_associations/"
							+ "条件 supplier_order/条件 items 售后关闭时间；提交后供应商同步 + 流程日志 publish（订单完成）+ 条件银商分账（chinaums 且 distributor>0）"
							+ "+ 条件赠积分（bonus_points>0 且 user_id>0）+ 分销佣金结算 + 分账计划关闭时间写入；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.confirmReceipt) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.confirmReceipt",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "确认送达请求体（body 通道；query order_id 非空白且非 \"0\" 时优先，body 可省；走 body 时 order_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersConfirmReceiptBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 126 键订单视图（order_status=DONE）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：参数有误！订单号不存在！ / 订单号为{orderId}的订单不存在 /"
								+ " 实体类订单才能取消订单！ / 操作失败！该订单不属于商家自配或未发货！ / 没有需要完成的订单! / 未发货订单不可确认收货 /"
								+ " 已取消订单不能确认收货! / 售后中的订单不能确认收货!。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersConfirmReceiptSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersConfirmReceiptActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认送达成功（data 126 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202311010001\",\"title\":\"示例商品\","
															+ "\"company_id\":1,\"user_id\":1,\"act_id\":0,\"mobile\":\"13800000000\",\"commission_fee\":0,"
															+ "\"freight_fee\":0,\"freight_point\":0,\"freight_point_fee\":0,\"freight_type\":\"cash\","
															+ "\"item_fee\":\"100\",\"item_point\":0,\"cost_fee\":0,\"total_fee\":\"90\",\"market_fee\":\"100\","
															+ "\"step_paid_fee\":0,\"total_rebate\":0,\"distributor_id\":0,\"order_holder\":\"self\","
															+ "\"receipt_type\":\"merchant\",\"ziti_code\":0,\"shop_id\":0,\"ziti_status\":\"NOTZITI\","
															+ "\"order_status\":\"DONE\",\"order_source\":\"member\",\"order_type\":\"normal\",\"order_class\":\"normal\","
															+ "\"auto_cancel_time\":\"0\",\"auto_cancel_seconds\":-1700000000,\"auto_finish_time\":null,"
															+ "\"is_distribution\":false,\"source_id\":null,\"monitor_id\":null,\"salesman_id\":0,"
															+ "\"pos_store_account_id\":0,\"delivery_corp\":null,\"delivery_corp_source\":null,\"delivery_code\":null,"
															+ "\"delivery_img\":null,\"delivery_status\":\"DONE\",\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"delivery_time\":1700000000,\"end_time\":1700000000,\"end_date\":\"2023-11-14 22:13:20\","
															+ "\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_zip\":null,"
															+ "\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":\"浦东新区\","
															+ "\"receiver_address\":\"示例路 1 号\",\"member_discount\":0,\"coupon_discount\":10,\"discount_fee\":10,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,\"fee_type\":\"CNY\",\"fee_rate\":1.0,"
															+ "\"fee_symbol\":\"￥\",\"cny_fee\":90,\"point\":0,\"pay_type\":\"wechat\",\"pay_channel\":null,"
															+ "\"remark\":null,\"distributor_remark\":\"\",\"third_params\":null,\"invoice\":null,\"send_point\":0,"
															+ "\"is_rate\":false,\"is_invoiced\":false,\"invoice_number\":null,\"audit_status\":\"processing\","
															+ "\"audit_msg\":\"正在审核订单\",\"point_fee\":0,\"point_use\":0,\"uppoint_use\":0,\"point_up_use\":0,"
															+ "\"pay_status\":\"PAYED\",\"get_points\":0,\"bonus_points\":0,\"get_point_type\":0,\"pack\":null,"
															+ "\"is_shopscreen\":false,\"is_logistics\":false,\"is_profitsharing\":1,\"profitsharing_status\":1,"
															+ "\"order_auto_close_aftersales_time\":1700604800,\"profitsharing_rate\":null,\"bind_auth_code\":null,"
															+ "\"extra_points\":0,\"sale_salesman_distributor_id\":0,\"bind_salesman_id\":0,"
															+ "\"bind_salesman_distributor_id\":0,\"chat_id\":null,\"is_consumption\":0,\"app_pay_type\":\"07\","
															+ "\"app_pay_type_desc\":\"{}\",\"merchant_id\":0,\"subdistrict_parent_id\":0,\"subdistrict_id\":0,"
															+ "\"building_number\":\"\",\"house_number\":\"\",\"operator_id\":0,\"left_aftersales_num\":0,"
															+ "\"source_from\":\"wxapp\",\"self_delivery_status\":\"DONE\",\"self_delivery_operator_id\":0,"
															+ "\"self_delivery_fee\":0,\"self_delivery_time\":0,\"supplier_id\":0,\"self_delivery_end_time\":null,"
															+ "\"offline_payment_status\":-1,\"prescription_status\":0,\"invoice_status\":\"PENDING\","
															+ "\"dm_point_preid\":null,\"type\":0,\"taxable_fee\":0,\"identity_id\":null,\"identity_name\":null,"
															+ "\"total_tax\":0,\"coupon_discount_desc\":\"\",\"member_discount_desc\":\"\",\"is_online_order\":\"1\","
															+ "\"original_order_id\":null,\"discount_info\":[{\"type\":\"coupon_discount\",\"info\":\"满减\","
															+ "\"rule\":\"满减\",\"discount_fee\":10}]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "两通道均无有效订单号（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数有误！订单号不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "订单不存在/非数字（嵌入 422，文案含入参订单号）",
											value = "{\"data\":{\"message\":\"订单号为202311010001的订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "order_status≠WAIT_BUYER_CONFIRM（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有需要完成的订单!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.confirmReceipt】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/提交后副作用运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.confirmReceipt")
	@PostMapping(value = "/confirmReceipt", name = "确认送达", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> confirmReceipt(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query 通道；trim 非空白且非 \"0\" 时**优先于 body.order_id**；数字字符串；无效时回退 body，两通道均无效 → 嵌入 422「参数有误！订单号不存在！」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String orderIdRaw = firstNonBlankOrderId(orderIdParam, body);
		if (orderIdRaw == null) {
			throw new BadRequestException("参数有误！订单号不存在！");
		}
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		Map<String, Object> data =
				adminNormalOrderConfirmReceiptService.confirmReceipt(companyId, operatorId, orderIdRaw);
		return ApiResult.ok(data);
	}

	private static String firstNonBlankOrderId(String orderIdParam, Map<String, Object> body) {
		if (orderIdParam != null) {
			String t = orderIdParam.trim();
			if (!t.isEmpty() && !"0".equals(t)) {
				return t;
			}
		}
		if (body == null || body.get("order_id") == null) {
			return null;
		}
		String t = String.valueOf(body.get("order_id")).trim();
		if (t.isEmpty() || "0".equals(t)) {
			return null;
		}
		return t;
	}

	private static String resolveOrderIdForAdminCancelDeliveryStaff(Map<String, Object> merged) {
		if (merged == null) {
			throw new BadRequestException("订单号必填");
		}
		if (!merged.containsKey("order_id")) {
			throw new BadRequestException("订单号必填");
		}
		Object v = merged.get("order_id");
		if (v == null) {
			throw new BadRequestException("订单号必填");
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			throw new BadRequestException("订单号必填");
		}
		return s;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "设置发票号",
			operationId = "order.invoicenumber.set",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；company_id 无 ≤0 校验；不读取 operator_type/operator_id。"
							+ "入参双通道 **query 优先**：merged=body 先入；query order_id（trim 非空白且非 \"0\"）覆盖 body；"
							+ "query invoice_number（非 null，trim 后覆盖，空白 query 覆盖成空串）覆盖 body。请求 2 键均必填："
							+ "order_id（缺失/null/空白/\"0\" → 422「订单号不能为空」；非数字/关联查无 → 「无效的订单号」）、"
							+ "invoice_number（缺失/null/空白 → 422「发票号不能为空」）。"
							+ "校验链：assoc 查无 → 「无效的订单号」；order_type（trim 小写）为 supplier_order/membercard 或不在 16 类白名单 → 「无此类型订单！」"
							+ "（白名单：service、bargain、normal_bargain、normal、service_groups、groups、normal_groups、normal_seckill、"
							+ "service_seckill、normal_drug、normal_shopguide、normal_pointsmall、normal_excard、normal_community、"
							+ "normal_shopadmin、normal_employee_purchase）；订单行缺失/发票载荷 null/空白/\"[]\"/\"{}\" → 「此订单无发票信息」；"
							+ "UPDATE invoice_number 0 行 → 「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（布尔，固定 true）。"
							+ "副作用：UPDATE orders_normal_orders.invoice_number（单列）；无 @ShopLog 操作员日志；无异步/第三方。"
							+ "@Activated(order.invoicenumber.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置发票号请求体（order_id/invoice_number 必填；query 同名键优先覆盖 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoiceNumberBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\",\"invoice_number\":\"24312000000012345678\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号不能为空 / 发票号不能为空 /"
								+ " 无效的订单号 / 无此类型订单！ / 此订单无发票信息 / 未查询到更新数据。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoiceNumberSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoiceNumberActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invoicenumber",
											summary = "发票号不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票号不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-noinvoice",
											summary = "此订单无发票信息（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单无发票信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.invoicenumber.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.invoicenumber.set")
	@PostMapping(value = "/invoice/number", name = "设置发票号", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateInvoiceNumber(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query 通道；trim 非空白且非 \"0\" 时**优先于 body.order_id**；业务必填，两通道均无 → 嵌入 422「订单号不能为空」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(in = ParameterIn.QUERY, name = "invoice_number", required = false,
					description = "发票号（query 通道；非 null 时 trim 后**优先于 body.invoice_number**，空白 query 覆盖成空串 → 嵌入 422「发票号不能为空」；业务必填）",
					schema = @Schema(type = "string"), example = "24312000000012345678")
			@RequestParam(name = "invoice_number", required = false) String invoiceNumberParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		if (orderIdParam != null) {
			String t = orderIdParam.trim();
			if (!t.isEmpty() && !"0".equals(t)) {
				merged.put("order_id", t);
			}
		}
		if (invoiceNumberParam != null) {
			merged.put("invoice_number", invoiceNumberParam.trim());
		}
		Map<String, Object> data =
				adminOrderUpdateInvoiceNumberService.updateInvoiceNumber(companyId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "设置开票状态",
			operationId = "order.invoiced.invoiced",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」→ 真实 401 包装信封（code=401001）；company_id 无 ≤0 校验；"
							+ "operator_type 宽松读取（supplier 分支判定）；operator_id 宽松（缺失/非法 → 0，supplier 会话作 supplier_id）。"
							+ "入参双通道 **query 优先**：merged=body 先入；query order_id（trim 非空白且非 \"0\"）覆盖 body；"
							+ "query status（非 null，含空白原值）覆盖 body。请求 2 键均必填："
							+ "order_id（缺失/null/空白/\"0\" → 422「订单号不能为空」；非数字/关联查无 → 「无效的订单号」）、"
							+ "status（缺失/null/空白 → 422「状态不能为空」；trim 等于 \"true\"/\"1\" → 已开票 true，**其余任意值静默 → false 不报错**）。"
							+ "分支：supplier 会话按 company+supplier_id=operator_id+order 查 supplier_order，UPDATE is_invoiced（无行数校验）；"
							+ "非 supplier：assoc 查无 → 「无效的订单号」；order_type=membercard → 「无此类型订单！」；"
							+ "订单行缺失/发票载荷 null/空白/\"[]\"/\"{}\" → 「此订单无发票信息」；UPDATE is_invoiced 0 行 → 「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（布尔，固定 true）。"
							+ "副作用：UPDATE supplier_order 或 orders_normal_orders 的 is_invoiced + @ShopLog 非 GET 操作员日志；无异步/第三方。"
							+ "@Activated(order.invoiced.invoiced) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；真实 401/403/500。",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置开票状态请求体（order_id/status 必填；query 同名键优先覆盖 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersInvoicedBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\",\"status\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号不能为空 / 状态不能为空 /"
								+ " 无效的订单号 / 此订单无发票信息 / 无此类型订单！ / 未查询到更新数据。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersInvoicedSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersInvoicedActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-noinvoice",
											summary = "此订单无发票信息（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单无发票信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.invoiced.invoiced】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.invoiced.invoiced")
	@PostMapping(value = "/invoice/invoiced", name = "设置开票状态", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setInvoiced(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query 通道；trim 非空白且非 \"0\" 时**优先于 body.order_id**；业务必填，两通道均无 → 嵌入 422「订单号不能为空」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
					description = "开票状态（query 通道；非 null 时**优先于 body.status**，含空白原值；业务必填；\"true\"/\"1\" → 已开票，其余值静默 → 未开票）",
					schema = @Schema(type = "string"), example = "1")
			@RequestParam(name = "status", required = false) String statusParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		if (orderIdParam != null) {
			String t = orderIdParam.trim();
			if (!t.isEmpty() && !"0".equals(t)) {
				merged.put("order_id", t);
			}
		}
		if (statusParam != null) {
			merged.put("status", statusParam);
		}
		Map<String, Object> data =
				adminOrderSetInvoicedService.setInvoiced(companyId, operatorType, operatorId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "自提核销信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.claims：null/company_id 缺失/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "入参仅 path order_id（trim；空白/非数字/≤0 → Resource「此订单不存在！」嵌入 422）。"
							+ "assoc（company_id+order_id）查无 → 同文案；effectiveOrderType（order_type 小写；normal/service 且 "
							+ "order_class 异于自身且非 normal/service → ot_oc）空/supplier_order/membercard → 422「无此类型订单！」。"
							+ "service 族（service/service_groups/groups/service_seckill）：service_orders 行查无 → 422「此订单不存在！」，"
							+ "**items 恒 null**；normal 族：buildOrderBundle(checkaftersales=false)（BadRequest 转「此订单不存在！」），"
							+ "items=**非 parity 原始行 79 键上限**（不经 PhpParityApplier；保留 add_service_info 等 5 键、ID/Float 原样、"
							+ "无 aftersales 3 键；after_sales_fee 恒 0；无 supplier 过滤/DataPass 遮罩，见 OrdersWriteoffInfoItem）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 order_id（恒字符串）/items/pickupcode_status"
							+ "（Boolean；Redis pickupcode_status 真值，**order_class=community 强制 false**）。"
							+ "副作用：**无**（只读 + Redis 读）；GET 不触发 @ShopLog。"
							+ "@Activated(order.writeoff.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.writeoff.info.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 order_id/items/pickupcode_status。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（此订单不存在！ / 无此类型订单！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersWriteoffInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersWriteoffInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "normal 族（items 非 parity 行，节选 4 键示意完整行见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202311010001\","
															+ "\"items\":[{\"id\":1,\"order_id\":202311010001,\"item_name\":\"示例商品\","
															+ "\"num\":1,\"total_fee\":9900,\"after_sales_fee\":0,\"remain_fee\":9900,"
															+ "\"item_holder\":\"self\",\"supplier_name\":\"\"}],\"pickupcode_status\":true}}"),
									@ExampleObject(
											name = "success-service",
											summary = "service 族（items 恒 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202311010002\","
															+ "\"items\":null,\"pickupcode_status\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "订单查无/path 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"此订单不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "supplier_order/membercard 等（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.writeoff.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.claims null/company_id 缺失/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
			description = "订单号（trim；空白/非数字/≤0 → 嵌入 422「此订单不存在！」；assoc 查无同文案）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Activated(routeAlias = "order.writeoff.info.get")
	@GetMapping(value = "/writeoff/{order_id}", name = "自提核销信息")
	public ApiResult<Map<String, Object>> getOrderWriteoffInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderIdPath) {
		long companyId = readCompanyIdFromJwt(request);
		long orderId = parseWriteoffOrderIdOrNotFound(orderIdPath);
		return ApiResult.ok(adminOrderWriteoffService.getOrderWriteoffInfo(companyId, orderId));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "自提核销",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.claims：null/company_id 缺失/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001）；"
							+ "operator_id 宽松读（Operator JWT 属性缺失/非法 → 0）。"
							+ "入参：path order_id（trim；空白/非数字/≤0 → 嵌入 422「此订单不存在！」）"
							+ "+ pickupcode 双通道（**body 非空白值优先于 query**；均空 → null）。"
							+ "assoc 查无 → 422「此订单不存在！」；提货码开关（Redis pickupcode_status 真值，**order_class=community 强制关**）"
							+ "开启时 pickupcode 必填（null/空白/\"0\"/数值 0 → 422「提货码必填!」），"
							+ "提货人手机号缺失 → 422「提货人手机号不存在」，Redis 短信码校验失败 → 422「提货码验证错误」（校验即消费）。"
							+ "effectiveOrderType 空/supplier_order/membercard → 422「无此类型订单！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data **双形态异构**："
							+ "service 族（service/service_groups/groups/service_seckill）→ assoc 行 36 键（OrdersWriteoffServiceAssocData，"
							+ "coupon/member_discount_desc 恒 []）；normal 族 → 核销后重查 toServiceOrderData 126 键订单视图"
							+ "（字段与 OrdersConfirmReceiptData 同源；ziti_status/order_status/delivery_status=DONE）。"
							+ "副作用（@Transactional）：normal 主单/商品行/assoc DONE 族 + left_aftersales_num=Σnum + 自动关闭售后时间"
							+ "（now+latest_aftersale_time 天）+ 流程日志（提交后异步）+ 微信发货上报/ERP trade 同步；"
							+ "service 主单/assoc DONE + 子单处理 + 流程日志；**admin 路径不校验 ziti PENDING**"
							+ "（UPDATE 0 行才拦截「订单状态已变更，无法核销」）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.writeoff.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.writeoff.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "自提核销请求体（pickupcode 开关开启时必填；body 非空白值优先于 query pickupcode）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersWriteoffBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"pickupcode\":\"123456\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 双形态（service assoc 36 键 / normal 订单视图 126 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（此订单不存在！ / 无此类型订单！ /"
								+ " 提货码必填! / 提货人手机号不存在 / 提货码验证错误 / 订单状态已变更，无法核销）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersWriteoffSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersWriteoffActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-service",
											summary = "service 族核销（assoc 行 36 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010002,\"authorizer_appid\":\"\","
															+ "\"wxa_appid\":\"wx1234567890\",\"title\":\"示例服务\",\"total_fee\":9900,\"company_id\":1,"
															+ "\"shop_id\":0,\"store_name\":\"\",\"user_id\":1,\"promoter_user_id\":null,\"promoter_shop_id\":null,"
															+ "\"salesman_id\":0,\"source_id\":null,\"monitor_id\":null,\"mobile\":\"13800138000\","
															+ "\"order_class\":\"groups\",\"order_type\":\"service\",\"order_status\":\"DONE\","
															+ "\"create_time\":1700000000,\"update_time\":1700003600,\"is_distribution\":false,"
															+ "\"total_rebate\":0,\"delivery_corp\":null,\"delivery_code\":null,\"member_discount\":0,"
															+ "\"coupon_discount\":0,\"coupon_discount_desc\":[],\"member_discount_desc\":[],"
															+ "\"delivery_status\":\"DONE\",\"delivery_time\":1700003600,\"cancel_status\":\"NO_APPLY_CANCEL\","
															+ "\"end_time\":1700003600,\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\","
															+ "\"left_aftersales_num\":1}}"),
									@ExampleObject(
											name = "success-normal",
											summary = "normal 族核销（126 键订单视图，节选示意完整字段见 OrdersConfirmReceiptData）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"company_id\":1,"
															+ "\"order_status\":\"DONE\",\"ziti_status\":\"DONE\",\"delivery_status\":\"DONE\"}}"),
									@ExampleObject(
											name = "fail-pickup-required",
											summary = "提货码缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"提货码必填!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pickup-verify",
											summary = "提货码校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"提货码验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "并发状态变更（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单状态已变更，无法核销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.writeoff.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.claims null/company_id 缺失/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "order_id", required = true,
			description = "订单号（trim；空白/非数字/≤0 → 嵌入 422「此订单不存在！」；assoc 查无同文案）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "pickupcode", required = false,
			description = "提货码（开关开启时必填；**body 同名非空白值优先**；null/空白/\"0\"/数值 0 → 嵌入 422「提货码必填!」）",
			schema = @Schema(type = "string"), example = "123456")
	@Activated(routeAlias = "order.writeoff.set")
	@PostMapping(value = "/writeoff/{order_id}", name = "自提核销", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> orderWriteoff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderIdPath,
			@Parameter(hidden = true) @RequestParam(name = "pickupcode", required = false) String pickupcodeParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		long orderId = parseWriteoffOrderIdOrNotFound(orderIdPath);
		String mergedPickup = mergeWriteoffPickupcode(pickupcodeParam, body);
		Map<String, Object> data =
				adminOrderWriteoffService.orderWriteoff(companyId, orderId, operatorId, mergedPickup);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "扫码核销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport（Operator/POS 双 JWT）：company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001）；POS 会话经手操作员 ID 缺失 → 401；"
							+ "**范围**：POS → distributor_id 单值（shopIds 空时跳过 shop 校验）；Operator → JWT shop_ids/distributor_ids 集合。"
							+ "入参仅 code 1 键双通道：body 先入 + **query code trim 非空白且非 \"0\" 时覆盖 body（query 优先）**；"
							+ "null/布尔/集合/对象/空白/\"0\" → 嵌入 422「code参数必填」（Number 字符串化）。"
							+ "校验链：Redis orderziticode:{code} 无映射 → 422「核销码已过期」；订单查无 → 422「订单不存在」；"
							+ "shop_id>0 不在 JWT shop_ids（非 POS distributor 范围）或 distributor_id>0 不在范围 → 422「请确认是否有店铺核销权限！」；"
							+ "code 前 6 位前导数字 ≠ 订单 ziti_code → 422「核销自提订单有误」；已完成自提（ziti_status/order_status 均 DONE）→ "
							+ "422「该订单已完成自提，请重新确认」；cancel_status=WAIT_PROCESS → 422「订单有未处理的取消申请，不能核销」；"
							+ "事务内 UPDATE 0 行 → 422「订单状态已变更，无法核销」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=核销后订单视图（126 键，见 OrdersQrWriteoffSuccessEnvelope；"
							+ "order_id Long/company_id 存储值，DONE 族状态）。"
							+ "副作用（@Transactional）：UPDATE 主单 DONE 族/left_aftersales_num/自动关闭售后时间（now+latest_aftersale_time 天）+ "
							+ "商品行 DONE/关闭时间 + assoc DONE + 分销结算/会员消费累计 + 流程日志「订单核销」（is_show=false，提交后异步）+ "
							+ "chinaums 店铺订单分账关系 + 微信发货信息上报（提交后异步）+ ERP trade 同步发布；**不删除核销码映射**（重复扫码被已完成拦截）。"
							+ "@Activated(order.writeoff.qr.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.writeoff.qr.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "扫码核销请求体（仅 code 键，必填；query code 有效时优先于 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersQrWriteoffBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"code\":\"123456abcdef\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=核销后订单视图（126 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：code参数必填 / 核销码已过期 / 订单不存在 /"
								+ " 请确认是否有店铺核销权限！ / 核销自提订单有误 / 该订单已完成自提，请重新确认 /"
								+ " 订单有未处理的取消申请，不能核销 / 此订单不存在！ / 订单状态已变更，无法核销。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersQrWriteoffSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersQrWriteoffActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（data 展示代表键，全量 126 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"company_id\":1,"
															+ "\"order_status\":\"DONE\",\"ziti_status\":\"DONE\",\"delivery_status\":\"DONE\","
															+ "\"receipt_type\":\"ziti\",\"total_fee\":\"9900\",\"left_aftersales_num\":2,"
															+ "\"order_auto_close_aftersales_time\":1700604800}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "code 缺失/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"code参数必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "核销码过期（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销码已过期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "无店铺核销权限（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认是否有店铺核销权限！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-done",
											summary = "重复核销（嵌入 422）",
											value = "{\"data\":{\"message\":\"该订单已完成自提，请重新确认\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.writeoff.qr.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id/POS 经手 ID 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.writeoff.qr.set")
	@PostMapping(value = "/qr_writeoff", name = "扫码核销", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> orderWriteoffQR(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "code", required = false,
					description = "核销码（query 通道；trim 非空白且非 \"0\" 时**优先于 body.code**；业务必填，两通道均无 → 嵌入 422「code参数必填」）",
					schema = @Schema(type = "string"), example = "123456abcdef")
			@RequestParam(name = "code", required = false) String codeParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromJwt(request);
		long operatorId;
		List<Long> shopIds = List.of();
		List<Long> distributorIds = List.of();
		if (DualJwtSupport.isPosSession(request)) {
			operatorId = DualJwtSupport.requireActingOperatorId(request);
			Map<String, Object> posJwt = DualJwtSupport.claims(request);
			Long posDistributorId = DualJwtSupport.longClaim(posJwt, "distributor_id");
			if (posDistributorId != null && posDistributorId > 0L) {
				distributorIds = List.of(posDistributorId);
			}
		} else {
			operatorId = readOperatorIdFromJwt(request);
			Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
			if (attr instanceof Map<?, ?> jwt) {
				shopIds = extractOperatorShopIds(jwt.get("shop_ids"));
				distributorIds = extractOperatorDistributorIds(jwt.get("distributor_ids"));
			}
		}
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		if (codeParam != null) {
			String t = codeParam.trim();
			if (StringUtils.hasText(t) && !"0".equals(t)) {
				merged.put("code", t);
			}
		}
		Object rawCode = merged.get("code");
		String code = requireNonEmptyQrCode(rawCode);
		Map<String, Object> data =
				adminOrderQrWriteoffService.orderWriteoffQR(
						companyId, operatorId, shopIds, distributorIds, code);
		return ApiResult.ok(data);
	}

	private static String requireNonEmptyQrCode(Object rawCode) {
		if (rawCode == null) {
			throw new ResourceException("code参数必填");
		}
		if (rawCode instanceof java.util.Collection<?>) {
			throw new ResourceException("code参数必填");
		}
		if (rawCode instanceof Map<?, ?>) {
			throw new ResourceException("code参数必填");
		}
		if (rawCode.getClass().isArray()) {
			throw new ResourceException("code参数必填");
		}
		if (rawCode instanceof Boolean) {
			throw new ResourceException("code参数必填");
		}
		String s;
		if (rawCode instanceof CharSequence) {
			s = rawCode.toString().trim();
		} else if (rawCode instanceof Number) {
			s = Long.toString(((Number) rawCode).longValue());
		} else {
			throw new ResourceException("code参数必填");
		}
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new ResourceException("code参数必填");
		}
		return s;
	}

	private static List<Long> extractOperatorShopIds(Object raw) {
		return extractIdsFromNestedList(raw, "shop_id");
	}

	private static List<Long> extractOperatorDistributorIds(Object raw) {
		return extractIdsFromNestedList(raw, "distributor_id");
	}

	private static List<Long> extractIdsFromNestedList(Object raw, String key) {
		List<Long> out = new ArrayList<>();
		if (!(raw instanceof List<?> list)) {
			return out;
		}
		for (Object row : list) {
			if (row instanceof Map<?, ?> m) {
				Object id = m.get(key);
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

	@Operation(
			summary = "达达商家接单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport（Operator/POS 双 JWT）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → **真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}**（原文案不透出）；"
							+ "operator_id 宽松读取（缺失/非法 → 0，仅用于流程日志）。"
							+ "入参仅 path orderId：**任意字符串**（trim 后 SQL CAST(order_id AS CHAR) 字符串匹配，无数值校验；不匹配 → 422「未查询到达达相关数据」）。无 query/body。"
							+ "服务：driver 配置 common.local-delivery-dirver（缺省 dada，仅 dada/shansong，否则 422「同城配仅支持达达和闪送」）；"
							+ "公司范围 rel_dada 查无 → 422「未查询到达达相关数据」/shansong「未查询到闪送订单」；dada_status≠0 → 422「订单状态不正确，无需此操作」/shansong 变体；"
							+ "**dada**：距 update_time 超 175 秒 → 重新询价（queryDeliverFee，运费 buyerPays 时累加）+ 发单 addAfterQuery；窗口内用既有运单号发单（空 → 422「达达发单缺少运单号」）；"
							+ "询价/发单失败 → 422（达达询价参数构造失败/请求异常/达达询价失败或 msg 动态/无结果/未返回运单号/运费格式错误/source_id 未配置/达达接口未启用〔NoOp 缺省〕/达达发单失败或 msg 动态）；"
							+ "**shansong**：orderPlaceApi（失败 → 422 闪送发单缺少订单号/请求失败/无响应/闪送发单失败或 msg 动态/调用异常/闪送接口未启用〔NoOp 缺省〕）；"
							+ "UPDATE rel_dada SET dada_status=1/accept_time/update_time（+新运单号）WHERE company+orderId，0 行 → 422「未查询到更新数据」；订单流程日志 publish（商家接单）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：第三方达达/闪送 API 调用 + UPDATE rel_dada + 订单流程日志。"
							+ "@Activated(order.businessreceipt) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.businessreceipt")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：同城配仅支持达达和闪送 / 未查询到达达相关数据 / 未查询到闪送订单 /"
								+ " 订单状态不正确，无需此操作 / 闪送订单状态不正确，无需此操作 / 达达询价・发单链路文案（含动态 msg）/ 闪送发单链路文案（含动态 msg）/"
								+ " 达达接口未启用 / 闪送接口未启用 / 达达商户 source_id 未配置 / 未查询到更新数据。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersBusinessReceiptSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersBusinessReceiptActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "接单成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "公司内达达关联查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到达达相关数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "dada_status≠0（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单状态不正确，无需此操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dada",
											summary = "达达发单失败（嵌入 422，msg 动态）",
											value = "{\"data\":{\"message\":\"达达发单失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-noop",
											summary = "达达 HTTP 未启用（NoOp 缺省，嵌入 422）",
											value = "{\"data\":{\"message\":\"达达接口未启用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.businessreceipt】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
			description = "订单号（**任意字符串**，trim 后 CAST(order_id AS CHAR) 字符串匹配，无数值校验；公司内查无 → 嵌入 422「未查询到达达相关数据」/shansong「未查询到闪送订单」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "order.businessreceipt")
	@PostMapping(value = "/businessreceipt/{orderId}", name = "达达商家接单")
	public ApiResult<Map<String, Object>> businessReceipt(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId) {
		String raw = orderId == null ? "" : orderId.trim();
		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		localDeliveryBusinessReceiptService.businessReceipt(companyId, raw, operatorId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	private static long readOperatorIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			return 0L;
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object op = jwt.get("operator_id");
		if (op == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(op).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "达达确认退回",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → **真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}**（原文案不透出）；"
							+ "company_id 无 ≤0 校验，可解析即通过。"
							+ "入参仅 path orderId：**任意字符串**（trim 后 SQL CAST(order_id AS CHAR) 字符串匹配，无数值校验；不匹配 → 422「未查询到达达相关数据」/shansong「未查询到闪送订单」）。无 query/body。"
							+ "服务：driver 配置 common.local-delivery-dirver（缺省 dada，仅 dada/shansong，否则 422「同城配仅支持达达和闪送」）；"
							+ "公司范围 rel_dada 查无 → 422；dada_status≠9 → 422「订单状态不正确，无需此操作」；"
							+ "**dada**：confirmGoods POST /api/order/confirm/goods（http-enabled=true；失败 → 422 订单号缺失/达达商户 source_id 未配置/"
							+ "达达确认退回参数构造失败/达达开放平台未配置 appKey 或 appSecret/达达接口请求失败/达达接口无响应/达达接口调用异常/达达确认退回请求异常/"
							+ "达达确认退回失败或 msg 动态；NoOp 缺省 → 422「达达接口未启用」）；"
							+ "**shansong**：运单号必填（空 → 422「闪送确认退回缺少运单号」），confirmGoodsReturn POST /openapi/merchants/v5/confirmGoodsReturn"
							+ "（http-enabled=true；失败 → 422 请先配置闪送应用信息/闪送确认退回请求失败/闪送接口无响应/闪送确认退回失败或 msg 动态/闪送确认退回调用异常；"
							+ "NoOp 缺省 → 422「闪送接口未启用」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：条件第三方达达/闪送 API 调用（**无 DB 写**）+ @ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.confirm.goods) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.confirm.goods")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：同城配仅支持达达和闪送 / 未查询到达达相关数据 / 未查询到闪送订单 /"
								+ " 订单状态不正确，无需此操作 / 闪送确认退回缺少运单号 / 达达确认退回链路文案（含动态 msg）/ 闪送确认退回链路文案（含动态 msg）/"
								+ " 请先配置闪送应用信息 / 达达接口未启用 / 闪送接口未启用 / 达达商户 source_id 未配置。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersConfirmGoodsSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersConfirmGoodsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认退回成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "公司内达达关联查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到达达相关数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "dada_status≠9（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单状态不正确，无需此操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dada",
											summary = "达达确认退回失败（嵌入 422，msg 动态）",
											value = "{\"data\":{\"message\":\"达达确认退回失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-noop",
											summary = "达达 HTTP 未启用（NoOp 缺省，嵌入 422）",
											value = "{\"data\":{\"message\":\"达达接口未启用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.confirm.goods】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
			description = "订单号（**任意字符串**，trim 后 CAST(order_id AS CHAR) 字符串匹配，无数值校验；公司内查无 → 嵌入 422「未查询到达达相关数据」/shansong「未查询到闪送订单」）",
			schema = @Schema(type = "string"), example = "202311010001")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "order.confirm.goods")
	@PostMapping(value = "/confirm/goods/{orderId}", name = "达达确认退回")
	public ApiResult<Map<String, Object>> confirmGoods(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("orderId") String orderId) {
		String raw = orderId == null ? "" : orderId.trim();
		long companyId = readCompanyIdFromJwt(request);
		localDeliveryConfirmGoodsService.confirmGoods(companyId, raw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单改价",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验。"
							+ "**本端点为改价预览（previewOnly），不落库**；确认落库走 POST /api/v1/order/markdown/confirm。"
							+ "入参双通道：merged=query/form 参数先入 + @FlexibleBody body 后入（**同名键 body 覆盖 query/form**）。"
							+ "order_id **必填**（缺失/null/trim 空白/\"0\" → 嵌入 422「订单号必填」；Long.parseLong 失败 → 422「参数错误」）。"
							+ "down_type **可选**（键缺失 → 仅运费预览；键存在须 total/items，否则 422「确认整单还是按件改价」）；"
							+ "total 模式 total_fee 必填可 parseLong（否则 422「整单改价金额必填」；负数忽略整单改价）；"
							+ "items 模式 items 须非空数组、每行 item_id 非空（否则 422「按件改价商品ID必填」）、"
							+ "每行 total_fee/discount 至少一个有效值（0/\"0\"/null/false/空串无效，否则 422「按件改价商品总价和折扣必须设置一个」）；"
							+ "freight_fee 可选非 null 生效（<0 → 422「运费不能为负」）。"
							+ "校验链：POS 会话写守卫（PosOrderDocAccessGuard）——跨门店 → **嵌入 403「无权操作其他门店单据」**、"
							+ "clerk 非本人经手/无经手 → 嵌入 403「无权操作该单据」、POS 下订单查无 → 422「订单不存在」；"
							+ "assoc 查无 → 422「订单不存在」；order_status≠NOTPAY → 422「只有未支付的订单才能改价」；"
							+ "类型不支持（membercard/supplier_order/非 normal 实体族；normal/normal_*/service/service_*/bargain/normal_bargain 放行）→ 422「无此类型订单！」；"
							+ "主单查无 → **嵌入 500**「订单号为{id}的订单不存在」（BadRequest 嵌入码）；改价超原价 → 422「改价金额不能超过商品原价」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=改价预览订单信息树（155 键上限，见 OrdersMarkdownData；"
							+ "与 OrdersFapiaolistOrderInfo 同源 + point_freight_fee/item_total_fee；total_fee 改价后为 Long；"
							+ "discount_info 改价发生时为 Map 含 mark_down 条目）。"
							+ "副作用：**无持久化**（只读 SELECT assoc/orders/items/trade/cancel/rel_dada/rel_ziti/delivery + 目录/规格/企业购；"
							+ "无 DB 写/异步/第三方）；@ShopLog 非 GET 操作员日志（尽力而为）；@DataPass 注解存在但本方法无遮罩应用。"
							+ "@Activated(order.markdown) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.markdown",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "订单改价预览请求体（order_id 必填，可经 query/form 传递；JSON body 同名键覆盖 query/form）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersMarkdownBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "total",
														summary = "整单改价",
														value = "{\"order_id\":\"202311010001\",\"down_type\":\"total\",\"total_fee\":9900,\"freight_fee\":0}"),
												@ExampleObject(
														name = "items",
														summary = "按件改价（discount 百分比优先）",
														value =
																"{\"order_id\":\"202311010001\",\"down_type\":\"items\","
																		+ "\"items\":[{\"item_id\":1,\"discount\":90},{\"item_id\":2,\"total_fee\":5000}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=改价预览订单信息树（155 键上限，见 OrdersMarkdownData）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（订单号必填 / 参数错误 / 确认整单还是按件改价 /"
								+ " 整单改价金额必填 / 按件改价商品ID必填 / 按件改价商品总价和折扣必须设置一个 / 运费不能为负 / 订单不存在 /"
								+ " 只有未支付的订单才能改价 / 无此类型订单！ / 改价金额不能超过商品原价）；"
								+ "403（POS 守卫：无权操作其他门店单据 / 无权操作该单据）；"
								+ "500（订单号为{id}的订单不存在，BadRequest 嵌入码）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersMarkdownSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersMarkdownActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "改价预览成功（data 展示代表键，全量 155 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202311010001\",\"company_id\":1,"
															+ "\"user_id\":1,\"order_status\":\"NOTPAY\",\"pay_status\":\"NOTPAY\",\"order_type\":\"normal\","
															+ "\"order_class\":\"normal\",\"item_fee\":\"9900\",\"total_fee\":9900,\"freight_fee\":0,"
															+ "\"discount_fee\":100,\"point_freight_fee\":0,\"item_total_fee\":9900,"
															+ "\"discount_info\":{\"mark_down\":{\"type\":\"mark_down\",\"info\":\"订单改价\","
															+ "\"rule\":\"订单改价优惠\",\"discount_fee\":100}},"
															+ "\"items\":[{\"id\":1,\"item_id\":1,\"num\":2,\"price\":5000,\"total_fee\":9900,"
															+ "\"discount_fee\":100,\"discount_info\":[{\"type\":\"mark_down\",\"info\":\"订单改价\","
															+ "\"rule\":\"订单改价优惠\",\"discount_fee\":100}]}],\"can_apply_cancel\":1,"
															+ "\"can_apply_aftersales\":0,\"refund_freight\":0,\"refund_freight_amount\":0,"
															+ "\"estimate_get_points\":0,\"latest_aftersale_time\":0,\"delivery_type\":\"new\",\"dada\":{}}}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "非未支付订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"只有未支付的订单才能改价\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-overprice",
											summary = "改价超原价（嵌入 422）",
											value = "{\"data\":{\"message\":\"改价金额不能超过商品原价\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pos-403",
											summary = "POS 跨门店守卫（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无权操作其他门店单据\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-order-row",
											summary = "主单查无（嵌入 500，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"订单号为202311010001的订单不存在\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.markdown】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "POS 守卫 ForbiddenException 不走本形态（HTTP 200 Dingo 403）。",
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
	@DataPass
	@Activated(routeAlias = "order.markdown")
	@PostMapping(value = "/order/markdown", name = "订单改价", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> markDown(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = firstNonBlankOrderId(null, merged);
		if (orderIdRaw == null) {
			throw new BadRequestException("订单号必填");
		}
		merged.put("order_id", orderIdRaw);
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = adminOrderMarkDownService.markDown(companyId, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "改价确认",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ readCompanyIdFromJwt（DualJwtSupport.claims，Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0，仅用于流程日志；operator_type 空日志记 system）。"
							+ "**本端点为改价确认（落库）**；预览走 POST /api/v1/order/markdown。"
							+ "入参双通道：merged=query/form 参数先入 + @FlexibleBody body 后入（**同名键 body 覆盖 query/form**）；"
							+ "键集合与校验与预览一致：order_id **必填**（缺失/null/空白/\"0\" → 嵌入 422「订单号必填」；非数字 → 422「参数错误」）；"
							+ "down_type 可选（键缺失 → 仅运费调整；须 total/items 否则 422「确认整单还是按件改价」）；"
							+ "total 模式 total_fee 必填可 parseLong（否则 422「整单改价金额必填」）；items 模式行 item_id 非空、total_fee/discount 至少一个有效值"
							+ "（否则 422「按件改价商品ID必填」/「按件改价商品总价和折扣必须设置一个」）；freight_fee <0 → 422「运费不能为负」。"
							+ "校验链与预览一致（POS 守卫嵌入 403「无权操作其他门店单据」/「无权操作该单据」；assoc 查无 422「订单不存在」；"
							+ "非 NOTPAY → 422「只有未支付的订单才能改价」；类型不支持 → 422「无此类型订单！」；主单查无 → 嵌入 500「订单号为{id}的订单不存在」；"
							+ "改价超原价 → 422「改价金额不能超过商品原价」）；**confirm 额外**：应用后 total_fee≤0 → 422「订单支付金额必须大于0」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=改价后订单信息树（155 键上限，见 OrdersMarkdownData；"
							+ "user_id>0 时积分重算：get_points **BigDecimal**〔关闭/≤0 → 0〕、extra_points、items 行 get_points 覆写）。"
							+ "副作用（persistAfterMarkdown @Transactional，仅 discount_info 含 mark_down 或 total_fee 变化时写）："
							+ "UPDATE order_associations（total_fee/update_time）+ orders_normal_orders（total_fee/discount_fee/freight_fee/get_points/"
							+ "extra_points/discount_info 条件/update_time）+ 改价命中行 orders_normal_orders_items；"
							+ "订单号无效 → 422「订单号无效」；持久化异常 → 422 原异常 message 或「订单更新失败」；"
							+ "**事务提交后异步流程日志**（Redis 队列 EVENT_ORDER_PROCESS_LOG，remarks=订单改价，detail=订单号：{id}，手动改价，is_show=true）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）；@DataPass 注解存在但本方法无遮罩应用。"
							+ "@Activated(order.markdown.confirm) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.markdown.confirm",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "改价确认请求体（order_id 必填，可经 query/form 传递；JSON body 同名键覆盖 query/form；键集合与预览一致）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersMarkdownConfirmBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "total",
														summary = "整单改价确认",
														value = "{\"order_id\":\"202311010001\",\"down_type\":\"total\",\"total_fee\":9900,\"freight_fee\":0}"),
												@ExampleObject(
														name = "items",
														summary = "按件改价确认",
														value =
																"{\"order_id\":\"202311010001\",\"down_type\":\"items\","
																		+ "\"items\":[{\"item_id\":1,\"discount\":90},{\"item_id\":2,\"total_fee\":5000}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=改价后订单信息树（155 键上限，见 OrdersMarkdownData）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（订单号必填 / 参数错误 / 确认整单还是按件改价 /"
								+ " 整单改价金额必填 / 按件改价商品ID必填 / 按件改价商品总价和折扣必须设置一个 / 运费不能为负 / 订单不存在 /"
								+ " 只有未支付的订单才能改价 / 无此类型订单！ / 改价金额不能超过商品原价 / 订单支付金额必须大于0 / 订单号无效 /"
								+ " 订单更新失败〔或持久化原异常 message〕）；403（POS 守卫：无权操作其他门店单据 / 无权操作该单据）；"
								+ "500（订单号为{id}的订单不存在，BadRequest 嵌入码）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersMarkdownConfirmSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersMarkdownConfirmActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "改价确认成功（data 展示代表键，全量 155 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202311010001\",\"company_id\":1,"
															+ "\"user_id\":1,\"order_status\":\"NOTPAY\",\"pay_status\":\"NOTPAY\",\"item_fee\":\"9900\","
															+ "\"total_fee\":9900,\"freight_fee\":0,\"discount_fee\":100,\"get_points\":99,\"extra_points\":0,"
															+ "\"point_freight_fee\":0,\"item_total_fee\":9900,"
															+ "\"discount_info\":{\"mark_down\":{\"type\":\"mark_down\",\"info\":\"订单改价\","
															+ "\"rule\":\"订单改价优惠\",\"discount_fee\":100}},"
															+ "\"items\":[{\"id\":1,\"item_id\":1,\"num\":2,\"total_fee\":9900,\"discount_fee\":100,"
															+ "\"get_points\":99,\"discount_info\":[{\"type\":\"mark_down\",\"info\":\"订单改价\","
															+ "\"rule\":\"订单改价优惠\",\"discount_fee\":100}]}],\"can_apply_cancel\":1,"
															+ "\"can_apply_aftersales\":0,\"estimate_get_points\":0,\"delivery_type\":\"new\",\"dada\":{}}}"),
									@ExampleObject(
											name = "fail-zero-total",
											summary = "改价后支付金额≤0（嵌入 422，confirm 独有）",
											value = "{\"data\":{\"message\":\"订单支付金额必须大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "非未支付订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"只有未支付的订单才能改价\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-persist",
											summary = "持久化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单更新失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pos-403",
											summary = "POS 跨门店守卫（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无权操作其他门店单据\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.markdown.confirm】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "POS 守卫 ForbiddenException 不走本形态（HTTP 200 Dingo 403）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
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
	@Activated(routeAlias = "order.markdown.confirm")
	@PostMapping(value = "/order/markdown/confirm", name = "改价确认", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> confirmMarkDown(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = firstNonBlankOrderId(null, merged);
		if (orderIdRaw == null) {
			throw new BadRequestException("订单号必填");
		}
		merged.put("order_id", orderIdRaw);
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		Map<String, Object> data =
				adminOrderMarkDownService.confirmMarkDown(
						companyId, operatorId, operatorType == null ? "" : operatorType, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "打包确认",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0，仅用于流程日志；operator_type 空日志记 system）。"
							+ "入参仅 order_id 双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；"
							+ "其他 CT → form/query 参数 map）；缺失/null/trim 空白 → 嵌入 422「订单号必填」；Long.parseLong 失败 → 422「订单不存在」。"
							+ "校验链：assoc 查无 → 422「订单不存在」；effectiveOrderType（order_type/order_class 小写，normal/service 与异类 class 组合为 {type}_{class}）"
							+ "supplier_order/service/service_ 前缀/bargain/normal_bargain/membercard/非 normal 实体族（normal 与 normal_* 放行）→ 422「不支持该订单类型」；"
							+ "主单查无 → 422「订单号为{原入参}的订单不存在」；self_delivery_status DELIVERING/DONE → 422「当前状态不可以确认打包」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用（@Transactional）：UPDATE orders_normal_orders SET self_delivery_status=PACKAGED/update_time（非 1 行 → 422「订单不存在」）"
							+ "+ 流程日志 publish（商家已打包，is_show=true）；无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.deliverypackag.confirm) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.deliverypackag.confirm",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "打包确认请求体（body 通道；order_id 可改经 query/form 传递，JSON body 同名键覆盖 query/form；走 body 时 order_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDeliveryPackagConfirmBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号必填 / 订单不存在（非数字/assoc 查无/更新非 1 行）/"
								+ " 不支持该订单类型 / 订单号为{原入参}的订单不存在 / 当前状态不可以确认打包。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryPackagConfirmSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryPackagConfirmActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "打包确认成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "order_id 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "非 normal 实体族（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持该订单类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "self_delivery_status DELIVERING/DONE（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态不可以确认打包\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.deliverypackag.confirm】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.deliverypackag.confirm")
	@PostMapping(
			value = "/order/deliverypackag/confirm",
			name = "打包确认",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> confirmDeliveryPackag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query/form 通道；业务必填，JSON body 同名键优先覆盖；trim 空白 → 嵌入 422「订单号必填」；非数字 → 422「订单不存在」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = resolveOrderIdForAdminCancelDeliveryStaff(merged);
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		adminConfirmDeliveryPackagService.confirmDeliveryPackag(
				companyId, operatorType == null ? "" : operatorType, operatorId, orderIdRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "自配送员确认",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0，仅用于流程日志；operator_type 空日志记 system）。"
							+ "入参 2 键均 **query 优先**双通道：order_id（query trim 非空白且非 \"0\" 优先，否则 body.order_id 字符串化 trim 非空白且非 \"0\"；"
							+ "两通道均无效 → 嵌入 422「订单号必填」；非数字 → 422「订单不存在」）、"
							+ "self_delivery_operator_id（query trim 非空白优先〔无 \"0\" 排除〕，否则 body 键字符串化 trim 非空白；"
							+ "缺失/空白/非数字 → 422「必须选择一个配送员」）。"
							+ "校验链：assoc 查无 → 422「订单不存在」；effectiveOrderType supplier_order/service/service_ 前缀/bargain/normal_bargain/"
							+ "membercard/非 normal 实体族（normal 与 normal_* 放行）→ 422「不支持该订单类型」；主单查无 → 422「订单号为{原入参}的订单不存在」；"
							+ "receipt_type≠merchant → 422「普通快递和到店自提订单不能分配配送员」；order_status NOTPAY/CANCEL/DONE → 422「订单当前不可以分配配送员」；"
							+ "已分配配送员（重读双检）→ 422「订单已经分配配送员，不可重新分配」；配送员账号查无 → 422「选择的配送员不存在，请确认」；"
							+ "配送费：payment_method=order 固定 payment_fee 分 / amount 按 payment_fee*total_fee/10000 百分比 HALF_UP 取整分 /"
							+ "其他结算方式 → 422「配送员结算方式无效」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用（@Transactional）：UPDATE orders_normal_orders SET self_delivery_operator_id/self_delivery_fee/update_time"
							+ "（self_delivery_status 非 DELIVERING 时置 RECEIVEORDER；非 1 行 → 422「订单不存在」）+ 流程日志 publish（商家已接单，is_show=true）；"
							+ "无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.deliverystaff.confirm) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.deliverystaff.confirm",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "自配送员确认请求体（body 通道；两键 query 优先，query 无效时回退 body；走 body 时 order_id/self_delivery_operator_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDeliveryStaffConfirmBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\",\"self_delivery_operator_id\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号必填 / 必须选择一个配送员 /"
								+ " 订单不存在（非数字/assoc 查无/更新非 1 行）/ 不支持该订单类型 / 订单号为{原入参}的订单不存在 /"
								+ " 普通快递和到店自提订单不能分配配送员 / 订单当前不可以分配配送员 / 订单已经分配配送员，不可重新分配 /"
								+ " 选择的配送员不存在，请确认 / 配送员结算方式无效。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryStaffConfirmSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryStaffConfirmActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分配配送员成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "order_id 两通道均无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-staff",
											summary = "配送员缺失/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"必须选择一个配送员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-receipt",
											summary = "非 merchant 自配订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"普通快递和到店自提订单不能分配配送员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-assigned",
											summary = "已分配配送员（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已经分配配送员，不可重新分配\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.deliverystaff.confirm】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.deliverystaff.confirm")
	@PostMapping(
			value = "/order/deliverystaff/confirm",
			name = "自配送员确认",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> confirmDeliveryStaff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query 通道；trim 非空白且非 \"0\" 时**优先于 body.order_id**；业务必填，两通道均无效 → 嵌入 422「订单号必填」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(in = ParameterIn.QUERY, name = "self_delivery_operator_id", required = false,
					description = "配送员操作员 ID（query 通道；trim 非空白时**优先于 body 同名键**；业务必填，缺失/空白/非数字 → 嵌入 422「必须选择一个配送员」）",
					schema = @Schema(type = "string"), example = "2")
			@RequestParam(name = "self_delivery_operator_id", required = false)
					String selfDeliveryOperatorIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String orderIdRaw = firstNonBlankOrderId(orderIdParam, body);
		if (orderIdRaw == null) {
			throw new BadRequestException("订单号必填");
		}
		String opRaw = firstNonBlankSelfDeliveryOperatorId(selfDeliveryOperatorIdParam, body);
		if (opRaw == null) {
			throw new BadRequestException("必须选择一个配送员");
		}
		long selfDeliveryOpId;
		try {
			selfDeliveryOpId = Long.parseLong(opRaw);
		} catch (NumberFormatException e) {
			throw new BadRequestException("必须选择一个配送员");
		}
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		adminConfirmDeliveryStaffService.confirmDeliveryStaff(
				companyId,
				operatorType == null ? "" : operatorType,
				operatorId,
				orderIdRaw,
				selfDeliveryOpId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	private static String firstNonBlankSelfDeliveryOperatorId(
			String param, Map<String, Object> body) {
		if (param != null) {
			String t = param.trim();
			if (!t.isEmpty()) {
				return t;
			}
		}
		if (body == null || !body.containsKey("self_delivery_operator_id")) {
			return null;
		}
		Object v = body.get("self_delivery_operator_id");
		if (v == null) {
			return null;
		}
		String t = String.valueOf(v).trim();
		if (t.isEmpty()) {
			return null;
		}
		return t;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "自配送取消",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ DualJwtSupport.claims（Operator/POS 双 JWT，POS 优先）：claims 缺失/company_id null/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封（code=401001，原文案不透出）；company_id 无 ≤0 校验；"
							+ "operator_type/operator_id 宽松读 Operator JWT（缺失/非法 → \"\"/0，仅用于流程日志；operator_type 空日志记 system）。"
							+ "入参仅 order_id 双通道：merged=query/form 参数先入 + body 后入（CT application/json → JSON body **同名键覆盖 query/form**；"
							+ "其他 CT → form/query 参数 map）；缺失/null/trim 空白 → 嵌入 422「订单号必填」；Long.parseLong 失败 → 422「订单不存在」。"
							+ "校验链：assoc 查无 → 422「订单不存在」；effectiveOrderType（order_type/order_class 小写，normal/service 与异类 class 组合为 {type}_{class}）"
							+ "supplier_order/service/service_*/bargain/normal_bargain/membercard/非 normal 实体族（normal 与 normal_* 放行）→ 422「不支持该订单类型」；"
							+ "主单查无 → 422「订单号为{原入参}的订单不存在」；self_delivery_status CONFIRMING/DONE → 422「当前状态不可以取消配送」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用（@Transactional）：UPDATE orders_normal_orders SET self_delivery_operator_id=0/self_delivery_fee=0/"
							+ "self_delivery_status（RECEIVEORDER → CONFIRMING，其余保持原值）/update_time（非 1 行 → 422「订单不存在」）"
							+ "+ 流程日志 publish（配送取消，is_show=true）；无异步/第三方；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.deliverystaff.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.deliverystaff.cancel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "自配送取消请求体（body 通道；order_id 可改经 query/form 传递，JSON body 同名键覆盖 query/form；走 body 时 order_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCancelDeliveryStaffBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"order_id\":\"202311010001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单号必填 / 订单不存在（非数字/assoc 查无/更新非 1 行）/"
								+ " 不支持该订单类型 / 订单号为{原入参}的订单不存在 / 当前状态不可以取消配送。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCancelDeliveryStaffSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCancelDeliveryStaffActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "order_id 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "非 normal 实体族（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持该订单类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "self_delivery_status CONFIRMING/DONE（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态不可以取消配送\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.deliverystaff.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id 异常抛 UnauthorizedException，"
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
	@Activated(routeAlias = "order.deliverystaff.cancel")
	@PostMapping(
			value = "/order/cancel/deliverystaff",
			name = "自配送取消",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> cancelDeliveryStaff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（query/form 通道；业务必填，JSON body 同名键优先覆盖；trim 空白 → 嵌入 422「订单号必填」；非数字 → 422「订单不存在」）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = resolveOrderIdForAdminCancelDeliveryStaff(merged);
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		adminCancelDeliveryStaffService.cancelDeliveryStaff(
				companyId, operatorType == null ? "" : operatorType, operatorId, orderIdRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}
}
