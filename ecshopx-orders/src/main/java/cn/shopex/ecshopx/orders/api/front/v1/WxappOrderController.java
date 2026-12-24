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

package cn.shopex.ecshopx.orders.api.front.v1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontEpidemicDelBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontEpidemicDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontEpidemicInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontEpidemicMixedCatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontJsPayConfigBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontJsPayConfigBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontJsPayConfigParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontJsPayConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineBackaccountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineVoucherBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineVoucherEmptyEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineVoucherSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUpdateVoucherBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUpdateVoucherBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUpdateVoucherSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUploadVoucherBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUploadVoucherBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUploadVoucherParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOfflineUploadVoucherSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontUpdateDeliveryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontUpdateDeliveryBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontUpdateDeliveryForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontUpdateDeliveryParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontUpdateDeliverySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrdersCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrdersCountTwoKeyEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrdersCountTabsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPickupCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPickupCodeForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPickupCodeParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPickupCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTrackerPullBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTrackerPullParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontTrackerPullSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontZitiCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontZitiCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontFreightFeeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontFreightFeeBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontFreightFeeParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontFreightFeeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontGroupOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontGroupOrderDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontGroupOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCreateParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailNewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailNewParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailNewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderBindBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderBindBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderBindParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCancelBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCancelBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCancelParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCancelDeliveryStaffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCancelDeliveryStaffBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCancelDeliveryStaffForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCancelDeliveryStaffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontConfirmReceiptBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontConfirmReceiptBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontConfirmReceiptForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontConfirmReceiptSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDeliveryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDeliveryBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDeliveryForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderDeliverySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryPackagConfirmBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryPackagConfirmBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryPackagConfirmForbidden403EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDeliveryPackagConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderNewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderNewBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderNewParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontOrderNewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutCashierViewService;
import cn.shopex.ecshopx.orders.service.epidemic.OrderEpidemicRegisterFrontDelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUpdateVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUploadVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderBindUserOrderService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCancelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCreateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderFreightFeeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderJsPayConfigService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappFrontSelfDeliveryMutationService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappNormalOrderConfirmReceiptService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailNewService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterInfoService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterMixedCatsService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrderAndRightsLogService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrdersService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderListQuery;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderOfflineBackaccountService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderPickupCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderParamMergeSupport;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderTrackerPullService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderZitiQrCodeResult;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderZitiQrCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

/**
 * H5 / wxapp-facing order HTTP endpoints.
 *
 * <p><b>{@code POST /order/delivery} (self-delivery shipment)</b>: delegates to
 * {@link cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryService#delivery(jakarta.servlet.http.HttpServletRequest, java.util.Map, java.util.Map)},
 * which merges tenant and member context and runs the same physical delivery core as admin. Order process log (OPL)
 * dispatch is a single publication on that domain path via {@link cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort};
 * this controller does not publish OPL itself. Method-level {@link #delivery} documents the same contract.
 *
 * <p>To re-verify the shared core publish and async consume envelope for admin-shaped payloads, from the
 * {@code ecshopx-java} directory run:
 *
 * <pre>
 * mvn -pl ecshopx-orders -Dtest=AdminOrderDeliveryOrderProcessLogDispatchPublishProbeTest,AdminApiV1OrderDeliveryOrderProcessLogEventAsyncConsumeTest test
 * </pre>
 *
 * <p><b>Merchant vs courier for {@code /order/updateDelivery/{delivery_id}}</b>: this endpoint delegates to
 * {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryService#updateDelivery(long, long, String, Map)}
 * only. Order process log (OPL) dispatch is never invoked from this controller.
 *
 * <ul>
 *   <li><b>Merchant branch</b> — when the order {@code receipt_type} is {@code merchant}, OPL is emitted inside
 *       {@link cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryService} on that branch through the
 *       shared publish port.</li>
 *   <li><b>Courier branch</b> — when the order is not merchant self-delivery, OPL after the courier update path is
 *       emitted only from that same service on the courier branch through the same shared port.</li>
 * </ul>
 *
 * <p>Wxapp passes operator id {@code 0L} (no back-office operator on this channel), {@code operator_type=admin},
 * and merged request fields including {@code orders_delivery_id}, {@code company_id}, {@code delivery_corp}, and
 * {@code delivery_code}. Payload shape for the courier case is covered by the courier-branch tests below; the
 * probe test uses a non-zero operator id only as a Mockito stub, not as a production Wxapp value.
 *
 * <p>To re-verify dispatch for admin update-delivery (merchant and courier probe plus async consume), from the
 * {@code ecshopx-java} directory run:
 *
 * <pre>
 * mvn -pl ecshopx-orders -Dtest=AdminOrderUpdateDeliveryMerchantBranchOrderProcessLogDispatchPublishProbeTest,AdminOrderUpdateDeliveryMerchantBranchOrderProcessLogDispatchAsyncConsumeTest,AdminOrderUpdateDeliveryCourierBranchOrderProcessLogDispatchPublishProbeTest,AdminOrderUpdateDeliveryCourierBranchOrderProcessLogDispatchAsyncConsumeTest test
 * </pre>
 */
@Tag(name = "H5-订单", description = "H5/小程序订单（创建、列表、详情、取消、收货、疫情登记、线下支付凭证等）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@RestController("ordersFrontV1WxappOrder")
@RequestMapping("/api/v1/h5app/wxapp")
public class WxappOrderController {

	private final OrderEpidemicRegisterFrontDelService orderEpidemicRegisterFrontDelService;

	private final WxappOfflinePaymentUploadVoucherService wxappOfflinePaymentUploadVoucherService;

	private final WxappOfflinePaymentUpdateVoucherService wxappOfflinePaymentUpdateVoucherService;

	private final WxappOrderBindUserOrderService wxappOrderBindUserOrderService;

	private final WxappOrderCreateService wxappOrderCreateService;

	private final WxappOrderFreightFeeService wxappOrderFreightFeeService;

	private final WxappOrderCancelService wxappOrderCancelService;

	private final WxappFrontSelfDeliveryMutationService wxappFrontSelfDeliveryMutationService;

	private final WxappNormalOrderConfirmReceiptService wxappNormalOrderConfirmReceiptService;

	private final WxappOrderDeliveryService wxappOrderDeliveryService;

	private final WxappOrderJsPayConfigService wxappOrderJsPayConfigService;

	private final WxappOrderDetailService wxappOrderDetailService;

	private final WxappOrderDetailNewService wxappOrderDetailNewService;

	private final WxappOrderListService wxappOrderListService;

	private final WxappOrderPickupCodeService wxappOrderPickupCodeService;

	private final WxappOrderCountOrderAndRightsLogService wxappOrderCountOrderAndRightsLogService;

	private final WxappEpidemicRegisterInfoService wxappEpidemicRegisterInfoService;

	private final WxappEpidemicRegisterMixedCatsService wxappEpidemicRegisterMixedCatsService;

	private final WxappOrderCountOrdersService wxappOrderCountOrdersService;

	private final WxappGroupOrderListService wxappGroupOrderListService;

	private final WxappGroupOrderDetailService wxappGroupOrderDetailService;

	private final WxappOrderOfflineBackaccountService wxappOrderOfflineBackaccountService;

	private final WxappOrderTrackerPullService wxappOrderTrackerPullService;

	private final WxappOrderZitiQrCodeService wxappOrderZitiQrCodeService;

	private final OrderCheckoutCashierViewService orderCheckoutCashierViewService;

	public WxappOrderController(
			OrderEpidemicRegisterFrontDelService orderEpidemicRegisterFrontDelService,
			WxappOfflinePaymentUploadVoucherService wxappOfflinePaymentUploadVoucherService,
			WxappOfflinePaymentUpdateVoucherService wxappOfflinePaymentUpdateVoucherService,
			WxappOrderBindUserOrderService wxappOrderBindUserOrderService,
			WxappOrderCreateService wxappOrderCreateService,
			WxappOrderFreightFeeService wxappOrderFreightFeeService,
			WxappOrderCancelService wxappOrderCancelService,
			WxappFrontSelfDeliveryMutationService wxappFrontSelfDeliveryMutationService,
			WxappNormalOrderConfirmReceiptService wxappNormalOrderConfirmReceiptService,
			WxappOrderDeliveryService wxappOrderDeliveryService,
			WxappOrderJsPayConfigService wxappOrderJsPayConfigService,
			WxappOrderDetailService wxappOrderDetailService,
			WxappOrderDetailNewService wxappOrderDetailNewService,
			WxappOrderListService wxappOrderListService,
			WxappOrderPickupCodeService wxappOrderPickupCodeService,
			WxappOrderCountOrderAndRightsLogService wxappOrderCountOrderAndRightsLogService,
			WxappEpidemicRegisterInfoService wxappEpidemicRegisterInfoService,
			WxappEpidemicRegisterMixedCatsService wxappEpidemicRegisterMixedCatsService,
			WxappOrderCountOrdersService wxappOrderCountOrdersService,
			WxappGroupOrderListService wxappGroupOrderListService,
			WxappGroupOrderDetailService wxappGroupOrderDetailService,
			WxappOrderOfflineBackaccountService wxappOrderOfflineBackaccountService,
			WxappOrderTrackerPullService wxappOrderTrackerPullService,
			WxappOrderZitiQrCodeService wxappOrderZitiQrCodeService,
			OrderCheckoutCashierViewService orderCheckoutCashierViewService) {
		this.orderEpidemicRegisterFrontDelService = orderEpidemicRegisterFrontDelService;
		this.wxappOfflinePaymentUploadVoucherService = wxappOfflinePaymentUploadVoucherService;
		this.wxappOfflinePaymentUpdateVoucherService = wxappOfflinePaymentUpdateVoucherService;
		this.wxappOrderBindUserOrderService = wxappOrderBindUserOrderService;
		this.wxappOrderCreateService = wxappOrderCreateService;
		this.wxappOrderFreightFeeService = wxappOrderFreightFeeService;
		this.wxappOrderCancelService = wxappOrderCancelService;
		this.wxappFrontSelfDeliveryMutationService = wxappFrontSelfDeliveryMutationService;
		this.wxappNormalOrderConfirmReceiptService = wxappNormalOrderConfirmReceiptService;
		this.wxappOrderDeliveryService = wxappOrderDeliveryService;
		this.wxappOrderJsPayConfigService = wxappOrderJsPayConfigService;
		this.wxappOrderDetailService = wxappOrderDetailService;
		this.wxappOrderDetailNewService = wxappOrderDetailNewService;
		this.wxappOrderListService = wxappOrderListService;
		this.wxappOrderPickupCodeService = wxappOrderPickupCodeService;
		this.wxappOrderCountOrderAndRightsLogService = wxappOrderCountOrderAndRightsLogService;
		this.wxappEpidemicRegisterInfoService = wxappEpidemicRegisterInfoService;
		this.wxappEpidemicRegisterMixedCatsService = wxappEpidemicRegisterMixedCatsService;
		this.wxappOrderCountOrdersService = wxappOrderCountOrdersService;
		this.wxappGroupOrderListService = wxappGroupOrderListService;
		this.wxappGroupOrderDetailService = wxappGroupOrderDetailService;
		this.wxappOrderOfflineBackaccountService = wxappOrderOfflineBackaccountService;
		this.wxappOrderTrackerPullService = wxappOrderTrackerPullService;
		this.wxappOrderZitiQrCodeService = wxappOrderZitiQrCodeService;
		this.orderCheckoutCashierViewService = orderCheckoutCashierViewService;
	}

	@Operation(
			summary = "Js支付配置",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "入参仅 url（可选，缺失 → 空串；trim 后参与 JS-SDK 签名并回显）。"
							+ "公司须已授权绑定公众号（未绑定 → **嵌入 400** 当前账号未绑定公众号或小程序，请先授权绑定）；"
							+ "jsapi_ticket Redis 缓存 7000s，未命中调微信 getJsapiTicket（失败 → 嵌入 422 微信接口调用失败）。"
							+ "**副作用**：Redis 读/写 ticket 缓存 + 条件第三方微信 API；无 DB 写入。"
							+ "data 恒 8 键 JS-SDK 配置（beta/debug 恒 false、jsApiList 恒 10 项、appId/nonceStr/timestamp/url/signature）。",
			operationId = "h5app.wxapp.order.jspayconfig",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "Js支付配置入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema；仅 url 可选键）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontJsPayConfigBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"url\":\"https://m.example.com/order/pay?order_id=202612070001\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontJsPayConfigBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontJsPayConfigBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 8 键 JS-SDK 配置。失败同 200：**嵌入 400 未绑定公众号**或嵌入 422 微信接口调用失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontJsPayConfigSuccessEnvelopeDoc.class,
									OrdersFrontJsPayConfigParam400EnvelopeDoc.class,
									OrdersFrontJsPayConfigBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"beta\":false,\"debug\":false,"
															+ "\"jsApiList\":[\"chooseImage\",\"previewImage\",\"checkJsApi\",\"scanQRCode\",\"hideOptionMenu\","
															+ "\"showOptionMenu\",\"hideMenuItems\",\"showMenuItems\",\"hideAllNonBaseMenuItem\",\"showAllNonBaseMenuItem\"],"
															+ "\"appId\":\"wx1234567890abcdef\",\"nonceStr\":\"a1B2c3D4e5F6g7H8\",\"timestamp\":1765123200,"
															+ "\"url\":\"https://m.example.com/order/pay?order_id=202612070001\","
															+ "\"signature\":\"0f9de62fce790f9a083d5c99e95740ceb90c27ed\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（嵌入 400）",
											value = "{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wechat",
											summary = "微信 ticket 获取失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信接口调用失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/jspayconfig",
			name = "Js支付配置",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getJsPayConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String pageUrl = merged.get("url") == null ? "" : String.valueOf(merged.get("url")).trim();
		Map<String, Object> data = wxappOrderJsPayConfigService.getJsPayConfig(companyId, pageUrl);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建订单支付",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id/mobile/nickname/appid 三键由 claims 覆写；"
							+ "source_from（wxapp/aliapp/pc/h5/unknow）与 client_ip（X-Forwarded-For 首段）服务端解析。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_type 缺省 service（17 slug；membercard 直接创建会员卡订单；supplier_order mapper 拒绝）；pay_type 缺省 wxpay；"
							+ "receipt_type **缺省 logistics**（normal/normal_pointsmall 收件人姓名/手机/省市区/地址必填校验，地址禁 emoji）。"
							+ "创单校验链同 getFreightFee（isCheck=true）；epidemic_register_info JSON 校验后 INSERT 登记；work_userid 解析 salesman_id。"
							+ "**副作用（重）**：订单/订单行/trade INSERT、库存/积分/预充点扣减、拼团/员工购扩展、疫情登记 INSERT、"
							+ "**第三方支付调用**（微信 V2 统一下单、支付宝 SDK、Adapay/BSPay/汇付 SDK、抖盟国际）、流程日志/支付提醒异步 dispatch。"
							+ "data=支付通道拉起参数（形态随 pay_type：JSAPI 6 键/H5 mweb_url/Native code_url/APP 7 键/支付宝 payment 表单或 orderString/"
							+ "本地支付 pay_status=true/offline_pay/paypal 回显/adapay/bspay 通道 Map）+ 恒 trade_info/team_id/order_created；"
							+ "adapay/bspay 命中缓存 payment_params 直接回放。失败：嵌入 422（创单+支付段文案）/ 嵌入 400（身份证/疫情登记/pay_channel/付款码等）。",
			operationId = "h5app.wxapp.order.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "创建订单支付入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema；创单键+支付通道键）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOrderCreateBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "normal-wxpay",
													summary = "普通单微信支付",
													value = "{\"order_type\":\"normal\",\"pay_type\":\"wxpay\",\"receipt_type\":\"logistics\",\"distributor_id\":9,\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":\"黄浦区\",\"receiver_address\":\"示例路1号\"}"),
											@ExampleObject(
													name = "offline-point",
													summary = "离线直购积分支付",
													value = "{\"order_type\":\"normal\",\"cart_type\":\"offline\",\"items\":[{\"item_id\":1001,\"num\":2}],\"receipt_type\":\"ziti\",\"pay_type\":\"point\",\"point_use\":200}"),
											@ExampleObject(
													name = "service",
													summary = "服务商品（默认 order_type）",
													value = "{\"item_id\":1001,\"item_num\":2,\"pay_type\":\"wxpay\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOrderCreateBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOrderCreateBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=支付拉起参数（形态随 pay_type，见嵌套 schema）+ trade_info/team_id/order_created。"
								+ "失败同 200：嵌入 422（创单/支付业务文案）或嵌入 400（身份证/疫情登记/pay_channel/付款码/推荐加购）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderCreateSuccessEnvelopeDoc.class,
									OrdersFrontOrderCreateBizFailEnvelopeDoc.class,
									OrdersFrontOrderCreateParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-jsapi",
											summary = "微信小程序/JSAPI 拉起",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"appId\":\"wx123\",\"timeStamp\":\"1765123200\",\"nonceStr\":\"abc\","
															+ "\"package\":\"prepay_id=wx202612070001\",\"signType\":\"MD5\",\"paySign\":\"SIGN\","
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"T202612070001\",\"trade_source_type\":\"normal\"},"
															+ "\"team_id\":null,\"order_created\":1765123200}}"),
									@ExampleObject(
											name = "success-local",
											summary = "本地支付完结（point/deposit/零元单）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_status\":true,"
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"T202612070001\",\"trade_source_type\":\"normal\"},"
															+ "\"team_id\":null,\"order_created\":1765123200}}"),
									@ExampleObject(
											name = "fail-pay-config",
											summary = "支付配置缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持支付服务，请联系商家\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-adapay-channel",
											summary = "adapay 缺 pay_channel（嵌入 400）",
											value = "{\"data\":{\"message\":\"adapay支付方式  pay_channel必传\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order",
			name = "创建订单支付",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOrderCreateService.createOrder(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "疫情登记信息",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。**无入参、无 body**。"
							+ "order_epidemic_register 按 company+user+is_use=1 计数；list=**首页 5 条**（id 降序，17 键行；"
							+ "name/mobile/cert_id **解密明文**，无 @DataPass 脱敏）。只读无副作用；无业务失败分支。data 恒 {total_count,list}。",
			operationId = "h5app.wxapp.epidemic.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data={total_count（is_use=1 总数）,list（首页 5 条 17 键行，空 [])}；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontEpidemicInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":["
															+ "{\"id\":1,\"order_id\":8001,\"user_id\":101,\"company_id\":38,\"distributor_id\":9,"
															+ "\"name\":\"张三\",\"mobile\":\"13800000000\",\"cert_id\":\"310101199001011234\","
															+ "\"temperature\":\"36.5\",\"job\":null,\"symptom\":null,\"symptom_des\":null,"
															+ "\"is_risk_area\":0,\"is_use\":1,\"order_time\":1764892800,"
															+ "\"created\":1764892800,\"updated\":1764892800}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无登记",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/epidemic/info", name = "疫情登记信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> epidemicRegisterInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> data = wxappEpidemicRegisterInfoService.epidemicRegisterInfo(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "疫情登记类目",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**无入参、无 body、无 DB**：纯静态枚举。data 恒 {temperature（21 项体温选项）,job（20 项职业选项）}。"
							+ "只读无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.epidemic.mixed.cat")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data={temperature（21 项）,job（20 项）}静态枚举；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontEpidemicMixedCatSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "静态枚举（temperature 节选）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{"
																+ "\"temperature\":[\"36.0℃及以下\",\"36.1℃\",\"36.2℃\",\"37.9℃\",\"38.0℃及以上\"],"
																+ "\"job\":[\"非高危职业\",\"进口冷链\",\"口岸检疫\",\"公共交通\",\"生鲜市场\",\"船舶引航\","
																+ "\"物流运输\",\"航空空勤\",\"家政护理\",\"保安保洁\",\"旅馆酒店\",\"维修装修\",\"个体经营\","
																+ "\"出国学习工作\",\"教育培训\",\"环卫绿化\",\"养老院\",\"儿童福利院\",\"救助管理机构\","
																+ "\"集中隔离点和居家隔离服务人员\"]}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/epidemic/mixed/cat", name = "疫情登记类目", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> epidemicRegisterMixedCats() {
		Map<String, Object> data = wxappEpidemicRegisterMixedCatsService.epidemicRegisterMixedCats();
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除疫情登记",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。**无 body**。"
							+ "path id 必填（空白/非 Long → 嵌入 422 未查询到更新数据）。"
							+ "**副作用**：软删 UPDATE order_epidemic_register.is_use=0（WHERE id+company+user，@Transactional）；"
							+ "记录未命中/更新 0 行 → 嵌入 422 同文案。成功 data 恒 {status:true}。",
			operationId = "h5app.wxapp.epidemic.info.del",
			parameters = {
				@Parameter(name = "id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "登记 ID（Long；空白/非数字 → 嵌入 422 未查询到更新数据）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:true}。业务失败同 200：嵌入 422（未查询到更新数据：id 非法/归属不符/0 行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontEpidemicDelSuccessEnvelopeDoc.class,
									OrdersFrontEpidemicDelBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/未命中（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/epidemic/info/del/{id}", name = "删除疫情登记", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> delEpidemicRegister(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		orderEpidemicRegisterFrontDelService.delEpidemicRegister(id, companyId, userId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "订单详情",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；company 缺失/≤0 → 嵌入 400 缺少 company_id。**@DataPass 出口**："
							+ "x-datapass-block header 真值时 receiver_name/receiver_mobile/receiver_address 脱敏。"
							+ "path order_id 前缀路由（CZ=充值 bundle；TD=trade 回查 canonical，null → []）；assoc 查无/orderInfo 空 → []；"
							+ "三管道（normal 系 checkaftersales=true detailFrom=from / membercard / supplier_order）。"
							+ "**访问 gate**：本人或 self_delivery_operator_id 命中订单配送员，否则 []（prescription_order_random 真值仅记日志）。"
							+ "data=bundle 5 键 + offline_aftersales_is_open 恒在 + distributor（normal 管道）；orderInfo=admin 163 键上限 + wxapp 差量"
							+ "（delivery_info/pickupcode_status/is_split/logistics_items/promotion_discount/item_fee_new/发票 5 键/promoter/salesperson/店铺/parity 标签）；"
							+ "tradeInfo/tradeList camelCase 51 键；invoice_list 真值且运费>0 且无运费发票 → items 追加运费行（9 键 shippingFeeLine888）。只读。",
			operationId = "h5app.wxapp.order.detail",
			parameters = {
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "订单号（CZ=充值单；TD=交易单号回查；空白/\"0\" → 嵌入 400 订单号必填；非 Long → 400 参数错误）",
						example = "202612070001", schema = @Schema(type = "string")),
				@Parameter(name = "invoice_list", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "发票列表模式（真值〔非空非 0〕且运费>0 且无运费发票 → items 追加运费行）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "from", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "详情来源（缺省 front_list；影响 dada 状态文案映射）",
						example = "front_list", schema = @Schema(type = "string", defaultValue = "front_list")),
				@Parameter(name = "self_delivery_operator_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "自配送员 ID（单值或数组；命中订单 self_delivery_operator_ids 时放行非本人访问）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "prescription_order_random", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "处方单随机码（真值且非本人时仅记 Redis miss 日志，不拦截）",
						schema = @Schema(type = "string", defaultValue = ""))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态：订单 bundle（orderInfo 163+ 差量键/tradeInfo/tradeList/cancelData/afterSaleInfo/offline_aftersales_is_open/distributor）/ "
								+ "CZ 充值 bundle 2 键 / []（查无/归属不符）。失败同 200：嵌入 422（无此类型订单！/添加失败）或嵌入 400（订单号必填/参数错误/缺少 company_id/支付单不存在；订单不存在变体嵌入 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderDetailSuccessEnvelopeDoc.class,
									OrdersFrontOrderDetailBizFailEnvelopeDoc.class,
									OrdersFrontOrderDetailParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单 bundle（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"orderInfo\":{\"order_id\":\"202612070001\",\"company_id\":38,\"user_id\":101,"
															+ "\"order_status\":\"NOTPAY\",\"total_fee\":20500,\"items\":[],\"delivery_info\":[],"
															+ "\"pickupcode_status\":false,\"is_split\":false,\"logistics_items\":[],"
															+ "\"promotion_discount\":0,\"item_fee_new\":20000,\"invoice_id\":0,\"invoice_info\":[],"
															+ "\"invoice_status\":1,\"invoice_able\":true,\"invoice_amount\":20000,"
															+ "\"promoter_user_id\":0,\"salespersonInfo\":{\"user_id\":\"\",\"name\":\"\",\"mobile\":\"\"},"
															+ "\"distributor_name\":\"平台自营\",\"distributor_info\":{},\"app_pay_type_desc\":\"微信小程序\"},"
															+ "\"tradeInfo\":{},\"tradeList\":[],\"cancelData\":[],\"afterSaleInfo\":{\"list\":[],\"total_count\":0},"
															+ "\"offline_aftersales_is_open\":0,\"distributor\":{}}}"),
									@ExampleObject(
											name = "success-recharge",
											summary = "CZ 充值 bundle",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"orderInfo\":{\"order_id\":\"CZ202612070001\",\"order_type\":\"\",\"pay_type\":\"wxpay\","
															+ "\"point\":\"\",\"title\":\"余额充值\",\"total_fee\":10000,\"create_time\":1765123200,\"order_status\":\"DONE\"},"
															+ "\"tradeInfo\":{\"orderId\":\"CZ202612070001\",\"tradeState\":\"SUCCESS\"}}}"),
									@ExampleObject(
											name = "success-not-owner",
											summary = "查无/归属不符（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "订单不存在（嵌入 500）",
											value = "{\"data\":{\"message\":\"订单号为202612070001的订单不存在\",\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@DataPass
	@GetMapping(value = "/order/{order_id}", name = "订单详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getOrderDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderId,
			@Parameter(hidden = true) @RequestParam(name = "invoice_list", required = false, defaultValue = "0") String invoiceList,
			@Parameter(hidden = true) @RequestParam(name = "from", required = false, defaultValue = "front_list") String from,
			@Parameter(hidden = true) @RequestParam(name = "prescription_order_random", required = false, defaultValue = "")
					String prescriptionOrderRandom) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> paramMap = FlexibleHttpServletParameterMap.toObjectMap(request);
		List<String> selfDeliveryOperatorIdParam = selfDeliveryOperatorIdsFromRaw(paramMap.get("self_delivery_operator_id"));
		Object data =
				wxappOrderDetailService.getOrderDetail(
						request,
						auth,
						orderId,
						invoiceList,
						from,
						selfDeliveryOperatorIdParam,
						prescriptionOrderRandom);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<String> selfDeliveryOperatorIdsFromRaw(Object raw) {
		if (raw == null) {
			return Collections.emptyList();
		}
		if (raw instanceof String s) {
			if (s.trim().isEmpty()) {
				return Collections.emptyList();
			}
			return List.of(s.trim());
		}
		if (raw instanceof List<?> list) {
			List<String> out = new ArrayList<>();
			for (Object e : list) {
				String t = String.valueOf(e).trim();
				if (!t.isEmpty()) {
					out.add(t);
				}
			}
			return out;
		}
		return Collections.emptyList();
	}

	@Operation(
			summary = "订单详情新",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "company_id/user_id 取自 claims（company 缺失/≤0 → 嵌入 400 缺少 company_id）。**无 query/body**。"
							+ "path order_id 前缀路由：**CZ**=充值单摘要（11 键）；**TD**=trade 前缀回查 canonical 订单号；其他按 order_associations → "
							+ "effectiveOrderType 三管道（normal 系 buildOrderBundle checkaftersales=true detailFrom=front_list / membercard / supplier_order）。"
							+ "**归属校验**：订单 user_id ≠ claims.user_id → data=[]（不报错）。"
							+ "主形态 data 恒 12 键摘要 + orderInfo.invoice_record（订单详情 153 键树 allOf 复用 admin 发票行形态，mark_down 优惠已过滤，"
							+ "+invoice_id/invoice_info/invoice_status/invoice_able/invoice_amount 5 键；无 admin parity 归一/DataPass）。只读无副作用。",
			operationId = "h5app.wxapp.order_new.detail",
			parameters = {
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "订单号（CZ 前缀=充值单；TD 前缀=交易单号回查；空白/\"0\" → 嵌入 400 订单号必填；非 Long → 400 参数错误）",
						example = "202612070001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态：订单摘要 12 键（含 orderInfo.invoice_record 树）/ CZ 充值摘要 11 键 / []（归属不符）。"
								+ "失败同 200：嵌入 422（无此类型订单！/添加失败）或嵌入 400（订单号必填/无此订单/参数错误/缺少 company_id/支付单不存在；订单不存在变体嵌入 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderDetailNewSuccessEnvelopeDoc.class,
									OrdersFrontOrderDetailNewBizFailEnvelopeDoc.class,
									OrdersFrontOrderDetailNewParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单摘要（invoice_record 节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"order_id\":\"202612070001\",\"user_id\":101,\"order_type\":\"normal\",\"pay_type\":\"wxpay\","
															+ "\"point\":0,\"title\":\"示例商品\",\"total_fee\":20500,\"create_time\":1765123200,"
															+ "\"payDate\":\"1765124100\",\"tradeId\":\"T202612070001\",\"payStatus\":\"success\","
															+ "\"orderInfo\":{\"invoice_record\":{\"order_id\":\"202612070001\",\"company_id\":38,\"user_id\":101,"
															+ "\"order_status\":\"NOTPAY\",\"total_fee\":20500,\"items\":[],\"can_apply_aftersales\":0,"
															+ "\"invoice_id\":0,\"invoice_info\":{},\"invoice_status\":1,\"invoice_able\":true,\"invoice_amount\":0}}}}"),
									@ExampleObject(
											name = "success-recharge",
											summary = "CZ 充值单摘要",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"CZ202612070001\",\"user_id\":101,"
															+ "\"order_type\":\"recharge\",\"pay_type\":\"wxpay\",\"point\":0,\"title\":\"充值100.00元\","
															+ "\"total_fee\":10000,\"create_time\":1765123200,\"payDate\":\"1765124100\","
															+ "\"tradeId\":\"4200001234202612070001\",\"payStatus\":\"success\"}}"),
									@ExampleObject(
											name = "success-not-owner",
											summary = "归属不符（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "订单不存在（嵌入 500）",
											value = "{\"data\":{\"message\":\"订单号为202612070001的订单不存在\",\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/order_new/{order_id}", name = "订单详情新", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getOrderDetailNew(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderId) {
		Map<String, Object> auth = new LinkedHashMap<>();
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (rawAuth instanceof Map<?, ?> authRaw) {
			for (Map.Entry<?, ?> e : authRaw.entrySet()) {
				auth.put(String.valueOf(e.getKey()), e.getValue());
			}
		}
		Object data = wxappOrderDetailNewService.getOrderDetailNew(auth, orderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "订单列表",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案。company_id/user_id 取自 claims。无 body。"
							+ "**早退**：claims.user_id 宽松 falsy（null/false/0/空串/\"0\"）→ data={list:[],total_count:[]}（total_count 空数组形态）。"
							+ "order_type 缺省 service（supplier_order/membercard/未注册类型 → 嵌入 422 无此类型订单！）；"
							+ "非 service 且 order_status 非空 → 排除 NOTPAY；service → order_status=DONE；bargain 强制 order_class=bargain；"
							+ "否则 order_class 白名单 in（normal/groups/seckill/shopguide/shopadmin/bargain/pointsmall/excard/drug/employee_purchase）。"
							+ "status 快捷 tab：1/2 待收货、3 已完成自提、4 待自提、5 待付款、6 已付款、7 已完成（is_rate 生效）、8 部分发货。"
							+ "is_distribution 非空 → 按 claims.mobile 解析归属 distributor_id；distributor_id/self_delivery_operator_id truthy 时**不锁 user_id**（店铺/配送员视角）。"
							+ "invoice_list 非 0 → 可开票单过滤（DONE/未取消/total_fee>0/开票期限内，行 items 重读未开票行+运费行）。"
							+ "data 恒 {list,pager,rate_status}：行=后台 OrdersListNormalRow 基底 + wxapp 富化差量（发票 4 键/is_split/item_fee_new/market_fee/"
							+ "source_name/create_date/offline_pay_check_status/企业购 6 条件键）；**PHP 对齐删 trade 等 10 键**（见 schema 描述）；"
							+ "service 族行基底 OrdersListServiceRow。pager{count,page_no,page_size}（pageSize 默认 50）。只读无副作用。",
			operationId = "h5app.wxapp.orders",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；默认 1；≤0/非数字回退 1）", schema = @Schema(type = "integer", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；默认 50；≤0/非数字回退 50；无上限）", schema = @Schema(type = "integer", defaultValue = "50"), example = "50"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "from", required = false,
						description = "列表上下文（可选；默认 front_list；影响状态文案渲染）", schema = @Schema(type = "string"), example = "front_list"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_start_begin", required = false,
						description = "创建时间起（可选；**键存在才生效**；日期 yyyy-MM-dd → 当日 00:00:00，表达式/Unix 秒均可，解析失败忽略）",
						schema = @Schema(type = "string"), example = "2026-12-01"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_start_end", required = false,
						description = "创建时间止（可选；随 time_start_begin 键生效；日期 → 当日 23:59:59）",
						schema = @Schema(type = "string"), example = "2026-12-07"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号过滤（可选；trim 非空生效）", schema = @Schema(type = "string"), example = "202612070001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
						description = "手机号过滤（可选；trim 非空生效）", schema = @Schema(type = "string"), example = "13800000000"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "活动 ID 过滤（可选；映射 act_id）", schema = @Schema(type = "string"), example = "5"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_type", required = false,
						description = "订单类型（可选；**缺省 service**；supplier_order/membercard/未注册类型 → 嵌入 422 无此类型订单！；bargain 强制 order_class=bargain）",
						schema = @Schema(type = "string", defaultValue = "service"), example = "normal"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "invoice_list", required = false,
						description = "可开票单列表（可选；非 0 生效：DONE/未取消/total_fee>0/开票期限内，行 items 重读未开票行）",
						schema = @Schema(type = "string"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_class", required = false,
						description = "订单种类（可选；employee_purchase 精确；其余走 10 类白名单 in）", schema = @Schema(type = "string"), example = "normal"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_status", required = false,
						description = "订单状态（可选；非空时非 service 排除 NOTPAY / service 固定 DONE；status 键存在时被覆盖）",
						schema = @Schema(type = "string"), example = "DONE"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "delivery_status", required = false,
						description = "发货状态（可选；truthy 生效；status 键存在时被清除）", schema = @Schema(type = "string"), example = "DONE"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "self_delivery_status", required = false,
						description = "自配送状态（可选；truthy 生效）", schema = @Schema(type = "string"), example = "DELIVERING"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "self_delivery_operator_id", required = false,
						description = "自配送员 ID（可选；truthy 生效且**不锁 user_id**——配送员视角）", schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "快捷 tab（可选；1/2 待收货、3 已完成自提、4 待自提、5 待付款、6 已付款、7 已完成〔is_rate 生效〕、8 部分发货；其余忽略）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_distribution", required = false,
						description = "分销视角（可选；**非空即生效**：按 claims.mobile 解析归属 distributor_id）", schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID（可选；truthy 生效且**不锁 user_id**——店铺视角）", schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_rate", required = false,
						description = "是否已评价（可选；**仅 status=7 时生效**；缺省 0）", schema = @Schema(type = "string"), example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={list,pager,rate_status}（行=后台基底+wxapp 差量，PHP 对齐删 trade 等 10 键）；"
								+ "user_id falsy 早退 {list:[],total_count:[]}。失败同 200：嵌入 422 无此类型订单！",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderListSuccessEnvelopeDoc.class,
									OrdersFrontOrderListSuccessEnvelopeDoc.OrdersFrontOrderListEarlyEmptyEnvelopeDoc.class,
									OrdersFrontOrderListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单分页（行节选，完整键集见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"order_id\":\"202612070001\",\"company_id\":38,"
															+ "\"user_id\":101,\"order_class\":\"normal\",\"order_type\":\"normal\",\"order_status\":\"WAIT_BUYER_CONFIRM\","
															+ "\"delivery_status\":\"DONE\",\"total_fee\":20500,\"freight_fee\":0,\"invoice_info\":[],"
															+ "\"invoice_amount\":20500,\"invoice_able\":true,\"invoice_id\":0,\"is_split\":false,"
															+ "\"item_fee_new\":20500,\"source_name\":\"-\",\"create_date\":\"2026-12-07 10:00:00\","
															+ "\"offline_pay_check_status\":0,\"app_info\":[],\"dada\":[],"
															+ "\"items\":[{\"item_id\":1001,\"item_name\":\"示例商品\",\"num\":2,\"total_fee\":20500,"
															+ "\"item_fee_new\":20500,\"market_fee\":23800}]}],"
															+ "\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":50},\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-early-empty",
											summary = "user_id falsy 早退（total_count 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":[]}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型不支持（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/orders", name = "订单列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getOrderList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(name = "from", required = false) String from,
			@Parameter(hidden = true) @RequestParam(name = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(name = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderId,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "activity_id", required = false) String activityId,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false) String orderType,
			@Parameter(hidden = true) @RequestParam(name = "invoice_list", required = false) String invoiceList,
			@Parameter(hidden = true) @RequestParam(name = "order_class", required = false) String orderClass,
			@Parameter(hidden = true) @RequestParam(name = "order_status", required = false) String orderStatus,
			@Parameter(hidden = true) @RequestParam(name = "delivery_status", required = false) String deliveryStatus,
			@Parameter(hidden = true) @RequestParam(name = "self_delivery_status", required = false) String selfDeliveryStatus,
			@Parameter(hidden = true) @RequestParam(name = "self_delivery_operator_id", required = false) String selfDeliveryOperatorId,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "is_distribution", required = false) String isDistribution,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(name = "is_rate", required = false) String isRate) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object data = wxappOrderListService.getOrderList(request, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "拼团订单列表",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。**无 body**。"
							+ "user_id=0 → data={list:[],total_count:[]}（total_count 空数组形态）。"
							+ "查当前用户参团的团（team_member JOIN，m.disabled=0）；group_goods_type **缺省 services**（键存在时空串也精确匹配）；"
							+ "team_status 仅 1/2/3 生效（其他值/缺省忽略过滤）；created DESC 分页。"
							+ "行=团 15 列 + member_list（团员 9 键，全局 pageSize*10 截断）+ 活动命中 person_num/itemId/itemName/price/pics（items 展示优先回退活动值）。"
							+ "只读无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.groupOrders",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "页码（缺省 1；非数字 → 1；下限 1）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "每页条数（缺省 50；非数字 → 50；>100 → 100；≤0 → 10）", example = "50",
						schema = @Schema(type = "string", defaultValue = "50")),
				@Parameter(name = "team_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "团状态过滤（仅 1 拼团中/2 成功/3 失败生效；其他值/缺省=不过滤）", example = "1",
						schema = @Schema(type = "string", allowableValues = {"1", "2", "3"})),
				@Parameter(name = "group_goods_type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "团商品类型（**缺省 services**；键存在时原值精确匹配〔含空串〕）", example = "services",
						schema = @Schema(type = "string", defaultValue = "services"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data={total_count（Long；user_id=0 时 []）,list（团行数组）}；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontGroupOrderListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "参团命中（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":["
															+ "{\"id\":1,\"team_id\":\"T202612100001\",\"company_id\":38,\"act_id\":5,\"head_mid\":101,"
															+ "\"begin_time\":1765332000,\"end_time\":1765418400,\"join_person_num\":1,\"team_status\":1,"
															+ "\"group_goods_type\":\"services\",\"disabled\":false,\"created\":1765332000,\"updated\":1765332000,"
															+ "\"order_id\":\"202612070001\",\"member_info\":{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"},"
															+ "\"member_list\":[{\"member_id\":101,\"order_id\":\"202612070001\",\"join_time\":1765332000,"
															+ "\"member_info\":{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"},"
															+ "\"team_id\":\"T202612100001\",\"company_id\":38,\"act_id\":5,\"group_goods_type\":\"services\",\"disabled\":false}],"
															+ "\"person_num\":2,\"itemId\":501,\"itemName\":\"示例商品\",\"price\":9900,\"pics\":\"[\\\"https://cdn.example.com/a.jpg\\\"]\"}]}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "user_id=0（total_count 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/groupOrders", name = "拼团订单列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getGroupOrderList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(name = "team_status", required = false) String teamStatus,
			@Parameter(hidden = true) @RequestParam(name = "group_goods_type", required = false) String groupGoodsType) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long userId = longVal(auth.get("user_id"));
		long companyId = longVal(auth.get("company_id"));
		boolean teamStatusKeyPresent = request.getParameterMap().containsKey("team_status");
		boolean groupGoodsTypeKeyPresent = request.getParameterMap().containsKey("group_goods_type");
		Map<String, Object> data =
				wxappGroupOrderListService.getGroupOrderList(
						new WxappGroupOrderListQuery(
								userId,
								companyId,
								page,
								pageSize,
								teamStatusKeyPresent,
								teamStatus,
								groupGoodsTypeKeyPresent,
								groupGoodsType));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "订单权益统计",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案。company_id/user_id 取自 claims。无 body。"
							+ "order_type 可选（**键缺省 → service**；键存在空串也按空串处理）。"
							+ "**data 键数随类型变化**：service → 4 键 {rightsLogTotal,rightsTotal,orderTotal,couponTotal}；"
							+ "其余 → 2 键 {orderTotal,couponTotal}。orderTotal=已完成订单计数（order_type 非空白非 \"0\" 加类型过滤）；"
							+ "couponTotal=有效卡券计数。**user_id falsy → 4 键全 0**。只读无副作用；无业务失败信封。",
			operationId = "h5app.wxapp.orders.count",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_type",
						required = false,
						description = "订单类型（可选；**键缺省 → service**〔含权益计数〕；其余值仅订单/卡券计数；空白/\"0\" 不加类型过滤）",
						schema = @Schema(type = "string"),
						example = "service")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。service → data 4 键；其余 order_type → 2 键；user_id falsy → 4 键全 0。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrdersCountSuccessEnvelopeDoc.class,
									OrdersFrontOrdersCountTwoKeyEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-service",
											summary = "service（4 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rightsLogTotal\":3,\"rightsTotal\":2,\"orderTotal\":5,\"couponTotal\":1}}"),
									@ExampleObject(
											name = "success-normal",
											summary = "非 service（2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"orderTotal\":5,\"couponTotal\":1}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "user_id falsy（4 键全 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rightsLogTotal\":0,\"rightsTotal\":0,\"orderTotal\":0,\"couponTotal\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/orders/count", name = "订单权益统计", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> countOrderAndRightsLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false) String orderType) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		boolean orderTypeKeyPresent = request.getParameterMap().containsKey("order_type");
		Map<String, Object> data =
				wxappOrderCountOrderAndRightsLogService.countOrderAndRightsLog(auth, orderType, orderTypeKeyPresent);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "订单数量",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案。company_id/user_id/mobile 取自 claims。无 body。"
							+ "**user_id falsy → data={} 空对象**。参数经 FlexibleParameterMap 读取（query/form 均可）。"
							+ "**data 键集随 order_type 变化**（键缺省 → service）：service/bargain → {service_notpay,service_payed,rate_status}；"
							+ "normal → 10 键（6 个 normal_* tab 计数 + 3 个售后计数 + rate_status）；其余 → 仅 {rate_status}。"
							+ "is_distribution truthy → 按 claims.mobile 解析 distributor_id 改店铺维度计数；order_class 逗号分隔/数组覆盖默认 8 类白名单；"
							+ "activity_id 过滤 act_id。只读无副作用；无业务失败信封。",
			operationId = "h5app.wxapp.orderscount",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_type",
						required = false,
						description = "订单类型（可选；**键缺省 → service**；service/bargain/normal 三分支，其余仅 rate_status）",
						schema = @Schema(type = "string"),
						example = "normal"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "is_distribution",
						required = false,
						description = "分销视角（可选；truthy〔非 0/非 false/非空白〕→ 按 claims.mobile 解析归属店铺计数）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_class",
						required = false,
						description = "订单种类集合（可选；仅 normal 分支；逗号分隔或数组；缺省 8 类：normal/groups/seckill/shopguide/bargain/pointsmall/excard/employee_purchase）",
						schema = @Schema(type = "string"),
						example = "normal,groups"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "activity_id",
						required = false,
						description = "活动 ID 过滤（可选；仅 normal 分支；trim 非空 → act_id）",
						schema = @Schema(type = "string"),
						example = "5")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 键集随 order_type：service/bargain 3 键 / normal 10 键 / 其余 1 键；user_id falsy → {}。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontOrdersCountTabsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "normal（10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"normal_notpay_notdelivery\":1,\"normal_payed_notdelivery\":2,"
															+ "\"normal_payed_daifahuo\":1,\"normal_payed_daishouhuo\":1,\"normal_payed_daiziti\":0,"
															+ "\"normal_not_rate\":3,\"aftersales_pending\":0,\"aftersales_processing\":1,\"aftersales\":1,"
															+ "\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-service",
											summary = "service/bargain（3 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"service_notpay\":1,\"service_payed\":2,\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-other",
											summary = "其余类型（仅 rate_status）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "user_id falsy（空对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/orderscount", name = "订单数量", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> countOrders(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> data = wxappOrderCountOrdersService.countOrders(request, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "物流跟踪",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。无 body。"
							+ "order_type 可选（null/空白/\"0\" → normal，lowercase；supplier_order → **嵌入 400** 暂不支持该订单类型的物流查询；"
							+ "非 membercard 且非 normal 实体管线 → 嵌入 422 无此类型订单！）；order_id 必填（缺失/空白/非 Long → 400 参数错误）。"
							+ "**data 三形态**：快递轨迹 2 键 AcceptTime/AcceptStation（顺丰 BSP 优先 → kdniao/kuaidi100）；"
							+ "**非本人/无单号/查询异常 → 单元素占位「暂无物流信息」**（不报错）；"
							+ "receipt_type=merchant → 自配时间线 5 键 {time,msg,level,delivery_remark,pics}（is_show=true 流程日志）。"
							+ "副作用：第三方快递查询 + 只读 SELECT/Redis；无 DB 写。",
			operationId = "h5app.wxapp.trackerpull",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_type", required = false,
						description = "订单类型（可选；null/空白/\"0\" → normal；membercard 走会员卡 bundle；supplier_order → 400）",
						schema = @Schema(type = "string"), example = "normal"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = true,
						description = "订单号（**必填**；缺失/空白/非 Long → 嵌入 400 参数错误）",
						schema = @Schema(type = "string"), example = "202612070001")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 三形态：快递轨迹 2 键 / 占位「暂无物流信息」/ merchant 时间线 5 键。"
								+ "失败同 200：**嵌入 400**（类型/参数）或嵌入 422（无此类型订单！/订单不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontTrackerPullSuccessEnvelopeDoc.class,
									OrdersFrontTrackerPullSuccessEnvelopeDoc.OrdersFrontTrackerMerchantEnvelopeDoc.class,
									OrdersFrontTrackerPullParam400EnvelopeDoc.class,
									OrdersFrontTrackerPullBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-traces",
											summary = "快递轨迹（2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"AcceptTime\":\"2026-12-07 10:00:00\",\"AcceptStation\":\"快件已签收\"}]}"),
									@ExampleObject(
											name = "success-placeholder",
											summary = "非本人/无单号/异常（占位）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"AcceptTime\":\"2026-12-07 12:00:00\",\"AcceptStation\":\"暂无物流信息\"}]}"),
									@ExampleObject(
											name = "success-merchant",
											summary = "merchant 自配时间线（5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"time\":1765123200,\"msg\":\"配送中\",\"level\":1,"
															+ "\"delivery_remark\":\"\",\"pics\":[]}]}"),
									@ExampleObject(
											name = "fail-type",
											summary = "supplier_order（嵌入 400）",
											value = "{\"data\":{\"message\":\"暂不支持该订单类型的物流查询\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/trackerpull", name = "物流跟踪", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> trackerpull(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "order_type", required = false) String orderType,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderId) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object data = wxappOrderTrackerPullService.trackerpull(auth, orderType, orderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Cancels a normal order for the authenticated wxapp buyer or eligible group chief.
	 *
	 * <p>Delegation: {@link cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCancelService#cancelOrder}.
	 * When shipment is still {@code PENDING}, cancellation is the full normal-order path through
	 * {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderFullCancelService#execute(long, java.lang.String, long, long, long, java.lang.String, long, java.lang.String, java.util.Map, java.lang.String)}.
	 * On the paid ({@code PAYED}) branch that service registers a single trade-refund publication to run after
	 * transaction commit via {@link cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher#publish},
	 * matching the same post-commit dispatch contract as the admin full-cancel flow. Non-{@code PENDING} shipment
	 * uses partial cancellation and does not follow that full-cancel contract.
	 */
	@Operation(
			summary = "取消订单",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案。company_id/user_id/mobile/chief_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id 必填（空白 → 嵌入 400 订单号必填；非 Long → 400 订单号格式错误）。"
							+ "**身份 gate**：本人（cancel_from=buyer）或团长（claims.chief_id 匹配 community rel，cancel_from=chief），否则 422 订单数据异常；"
							+ "仅 normal 实体单；拼团未完成（WAIT_GROUPS_SUCCESS+groups）不可取消。"
							+ "other_reason 非空覆盖 cancel_reason；已支付整单取消原因必填。"
							+ "**双路由**：delivery_status=PENDING → 整单取消（data=取消单 21 键；NOTPAY 关单+积分回退；PAYED 建待审核取消单+退款 dispatch）；"
							+ "否则部分发货取消（data=售后结果 7 键；auto_aftersales 自动审核仅退款）。"
							+ "**副作用（重）**：cancel_orders/售后单 INSERT、订单/行状态回写、积分回退、退款/ERP/流程日志/通知异步 dispatch。",
			operationId = "h5app.wxapp.order.cancel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "取消订单入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOrderCancelBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "notpay",
													summary = "未支付直接取消",
													value = "{\"order_id\":\"202612070001\"}"),
											@ExampleObject(
													name = "payed",
													summary = "已支付取消（原因必填）",
													value = "{\"order_id\":\"202612070001\",\"cancel_reason\":\"不想要了\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOrderCancelBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOrderCancelBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：整单取消=取消单行 21 键上限 / 部分取消=售后结果恒 7 键。"
								+ "失败同 200：嵌入 422（gate/整单/部分三段文案）或嵌入 400（订单号必填/格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderCancelSuccessEnvelopeDoc.class,
									OrdersFrontOrderCancelBizFailEnvelopeDoc.class,
									OrdersFrontOrderCancelParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-full",
											summary = "整单取消（已支付待审核）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cancel_id\":\"1\",\"order_id\":\"202612070001\","
															+ "\"company_id\":\"38\",\"shop_id\":0,\"user_id\":\"101\",\"distributor_id\":\"9\","
															+ "\"order_type\":\"normal\",\"total_fee\":\"20500\",\"progress\":0,\"cancel_from\":\"buyer\","
															+ "\"cancel_reason\":\"不想要了\",\"shop_reject_reason\":null,\"refund_status\":\"WAIT_CHECK\","
															+ "\"create_time\":1765123200,\"update_time\":1765123200,\"fee_type\":\"CNY\",\"fee_rate\":1,"
															+ "\"fee_symbol\":\"￥\",\"point\":0,\"pay_type\":\"wxpay\",\"supplier_id\":0}}"),
									@ExampleObject(
											name = "success-partial",
											summary = "部分发货取消（售后结果）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":202612070002,\"company_id\":38,"
															+ "\"order_id\":202612070001,\"user_id\":101,\"refund_fee\":10000,\"refund_point\":0,\"supplier_id\":0}}"),
									@ExampleObject(
											name = "fail-shipped",
											summary = "已发货不可取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"已发货订单不能取消\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "order_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"订单号必填\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/cancel",
			name = "取消订单",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOrderCancelService.cancelOrder(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "确认收货",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id 必填（null/空白/\"0\" → 嵌入 422 订单号必填；非 Long → 422 订单号格式错误）。"
							+ "**本人 gate**：非本人 → **嵌入 403 订单数据异常**（ForbiddenException DINGO 路径，HTTP 仍 200）。"
							+ "校验链：仅 normal 实体单 → WAIT_BUYER_CONFIRM → 已发货（DONE/PARTAIL）→ 未取消 → 无售后中行。"
							+ "**副作用（事务）**：normal_orders/order_associations/供应商子单 DONE 回写 + auto_close_aftersales_time；"
							+ "afterCommit：流程日志「订单完成」、银联分账（chinaums）、赠送积分、佣金结算、分润计划关闭。"
							+ "data=确认后订单行（toServiceOrderData 基础 126 键；order_id String/company_id Long 覆写；order_status=DONE）。",
			operationId = "h5app.wxapp.order.confirmReceipt",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "确认收货入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontConfirmReceiptBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontConfirmReceiptBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontConfirmReceiptBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=确认后订单行（126 键，order_status=DONE）。"
								+ "失败同 200：嵌入 422（订单号/状态/售后 8 条文案）或**嵌入 403 订单数据异常**（非本人）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontConfirmReceiptSuccessEnvelopeDoc.class,
									OrdersFrontConfirmReceiptBizFailEnvelopeDoc.class,
									OrdersFrontConfirmReceiptForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认后订单行（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202612070001\",\"company_id\":38,"
															+ "\"user_id\":101,\"title\":\"示例商品\",\"order_status\":\"DONE\",\"delivery_status\":\"DONE\","
															+ "\"total_fee\":20500,\"end_time\":1765123200,\"order_auto_close_aftersales_time\":1765728000}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有需要完成的订单!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "非本人（嵌入 403）",
											value = "{\"data\":{\"message\":\"订单数据异常\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/confirmReceipt",
			name = "确认收货",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> confirmReceipt(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappNormalOrderConfirmReceiptService.confirmReceipt(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自提码",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。无 body。"
							+ "order_type 缺省 normal（lowercase；13 类白名单外 → 嵌入 422 无此类型订单！）；"
							+ "order_id 可选（数字字符串〔含小数/科学计数，BigDecimal 取整〕才查订单；非数字/查无 → 空串骨架）。"
							+ "**data 双形态**：result.user_id 与 claims.user_id 宽松等值 → 基础 4 键 {user_id,barcode_url,qrcode_url,code}"
							+ "（命中加 ziti_status；**pickup_code 恒追加**——提货码开关开 → 同 12 位码，否则 null）；"
							+ "不等 → **data=[] 空数组**。code=ziti_code+6 位随机；图片内容 ZT_+code。"
							+ "**副作用（GET 有写）**：Redis 自提码映射 TTL 1800s；提货码开启时镜像 admin-pickupcode TTL 1800s"
							+ "（bundle 失败 → 422 订单不存在）。",
			operationId = "h5app.wxapp.ziticode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_type", required = false,
						description = "订单类型（可选；缺省 normal；13 类白名单：normal/bargain/normal_bargain/normal_groups/normal_seckill/"
								+ "service_seckill/normal_drug/normal_shopguide/normal_pointsmall/normal_excard/normal_community/"
								+ "normal_shopadmin/normal_employee_purchase；其余 → 422）",
						schema = @Schema(type = "string", defaultValue = "normal"), example = "normal"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号（可选；数字字符串才查订单；非数字/查无 → 空串骨架，claims.user_id 空/0 时展示骨架否则 []）",
						schema = @Schema(type = "string"), example = "202612070001")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。展示 data 4-6 键（pickup_code 恒追加可 null）；非本人/骨架不匹配 data=[]。失败同 200：嵌入 422（类型/镜像订单不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontZitiCodeSuccessEnvelopeDoc.class,
									OrdersFrontZitiCodeSuccessEnvelopeDoc.OrdersFrontZitiCodeEmptyEnvelopeDoc.class,
									OrdersFrontZitiCodeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "自提码（命中 + 提货码开）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":101,"
															+ "\"barcode_url\":\"data:image/jpg;base64,/9j/4AAQSkZJRg==\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,/9j/4AAQSkZJRg==\","
															+ "\"code\":\"123456789012\",\"ziti_status\":\"PENDING\",\"pickup_code\":\"123456789012\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "非本人/骨架不匹配（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型不支持（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/ziticode", name = "自提码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getZitiQRCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "order_type", defaultValue = "normal") String orderType,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderId) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Object jwtUserId = auth.get("user_id");
		WxappOrderZitiQrCodeResult r =
				wxappOrderZitiQrCodeService.getZitiQRCode(companyId, jwtUserId, orderType, orderId);
		if (r.emptyMask()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(r.dataIfShown()));
	}

	@Operation(
			summary = "绑定订单",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案；**user_id≤0 → 嵌入 422 还未授权，请授权手机号！**（原文透出）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "path order_id 必填（空白/\"0\" → 嵌入 400 订单号必填；非 Long → 422 订单不存在或者验证码错误）；"
							+ "auth_code 必填（空白/\"0\" → 嵌入 400 小票验证码必填；与订单 bind_auth_code 精确匹配）。"
							+ "已绑定订单（user_id>0）→ 422 该订单已绑定用户。"
							+ "**副作用（@Transactional）**：normal_orders/order_associations/normal_orders_items/trade（存在时）四表 user_id/mobile 回写"
							+ "+ 售后单绑定 + 新客标签 reconcile。data 恒 {status:true}。",
			operationId = "h5app.wxapp.order.bind",
			parameters = {
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "订单号（空白/\"0\" → 嵌入 400；非 Long → 422 订单不存在或者验证码错误）",
						example = "202612070001", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定订单入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOrderBindBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"auth_code\":\"123456\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOrderBindBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOrderBindBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:true}。失败同 200：嵌入 422（授权/验证码/已绑定/会员/更新 7 条文案）或嵌入 400（订单号必填/小票验证码必填）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderBindSuccessEnvelopeDoc.class,
									OrdersFrontOrderBindBizFailEnvelopeDoc.class,
									OrdersFrontOrderBindParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "验证码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不存在或者验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auth-code",
											summary = "auth_code 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"小票验证码必填\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/bind/{order_id}",
			name = "绑定订单",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> bindUserOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		LinkedHashMap<String, Object> params = WxappOrderParamMergeSupport.applyDefaultsAndAuth(merged, auth);
		long companyId = longVal(params.get("company_id"));
		long jwtUserId = longVal(params.get("user_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		if (jwtUserId <= 0L) {
			throw new ResourceException("还未授权，请授权手机号！");
		}

		if (orderId == null || orderId.isBlank() || "0".equals(orderId.trim())) {
			throw new BadRequestException("订单号必填");
		}
		Object authCodeRaw = merged.get("auth_code");
		String authCode = authCodeRaw == null ? "" : String.valueOf(authCodeRaw).trim();
		if (authCode.isBlank() || "0".equals(authCode)) {
			throw new BadRequestException("小票验证码必填");
		}

		wxappOrderBindUserOrderService.bindUserOrder(companyId, jwtUserId, orderId.trim(), authCode);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long longVal(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String resolveOrderIdForCancelDeliveryStaff(Map<String, Object> merged) {
		if (merged == null) {
			throw new ResourceException("订单号必填");
		}
		if (!merged.containsKey("order_id")) {
			throw new ResourceException("订单号必填");
		}
		Object v = merged.get("order_id");
		if (v == null) {
			throw new ResourceException("订单号必填");
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			throw new ResourceException("订单号必填");
		}
		return s;
	}

	@Operation(
			summary = "自配送发货",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id/user_id 取自 claims，"
							+ "operator_type=user/operator_id=claims.user_id/supplier_id=0 强制覆写。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id 必填（键缺失/null/空白 → 嵌入 422 订单号缺少！；非 Long → 按 0 查无 → 此订单不存在！）。"
							+ "**门禁（先于一切发货校验）**：仅 receipt_type=merchant 单，且会员手机号匹配的 self_delivery_staff 运营商"
							+ " distributor_ids 须覆盖订单 distributor_id；任一不满足 → **嵌入 403 无权操作该单据**（ForbiddenException DINGO 路径，HTTP 仍 200）。"
							+ "类型路由：supplier_order → 嵌入 422 当前订单类型不支持发货；service 系/bargain/normal_bargain/非 normal 族 → "
							+ "**成功但 data 省略**（仅 {code:200,msg:success}，无副作用）；normal 实体族 → 与后台订单发货共用核心执行发货。"
							+ "**副作用（事务）**：INSERT orders_delivery/orders_delivery_items；UPDATE 商品行发货数/订单（含 self_delivery_status、"
							+ "auto_finish_time）/order_associations；Redis merchant 自动单号 DeliveryNo 自增；流程日志「订单发货」；"
							+ "afterCommit：微信发货信息、normal-order-delivery 营销 fan-out、SaasErp、第三方 trade 更新、发货成功通知（sep 逐商品）。"
							+ "data=发货后订单关联视图（35 键，与后台 OrdersDeliveryData 同构；delivery_status=DONE/PARTAIL，DONE 时 order_status=WAIT_BUYER_CONFIRM）。",
			operationId = "h5app.wxapp.order.delivery",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "自配送发货入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOrderDeliveryBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\",\"delivery_type\":\"batch\","
																+ "\"delivery_corp\":\"SF\",\"self_delivery_status\":\"DELIVERING\","
																+ "\"self_delivery_operator_id\":1}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOrderDeliveryBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOrderDeliveryBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。normal 实体族成功 data=发货后订单关联视图（35 键）；非 normal 实体族成功仅 {code,msg}（data 省略，无副作用）。"
								+ "失败同 200：嵌入 422（订单号/类型/必填/状态/拆单等文案）或**嵌入 403 无权操作该单据**（门禁失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderDeliverySuccessEnvelopeDoc.class,
									OrdersFrontOrderDeliveryBizFailEnvelopeDoc.class,
									OrdersFrontOrderDeliveryForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发货后订单关联视图（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202612070001,\"company_id\":38,"
															+ "\"user_id\":101,\"title\":\"示例商品\",\"order_class\":\"normal\",\"order_type\":\"normal\","
															+ "\"order_status\":\"WAIT_BUYER_CONFIRM\",\"delivery_status\":\"DONE\",\"delivery_corp\":\"SF\","
															+ "\"delivery_code\":\"20261207#_1\",\"delivery_time\":1765123200,\"total_fee\":20500,"
															+ "\"cancel_status\":\"NO_APPLY_CANCEL\",\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\"}}"),
									@ExampleObject(
											name = "success-no-data",
											summary = "非 normal 实体族成功（data 省略，无副作用）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-status",
											summary = "重复发货（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已发货，不能重复发货\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "门禁失败（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权操作该单据\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；delivery_type 非 batch/sep 的拆单分支空指针亦落此。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	/**
	 * Wxapp self-delivery: {@code POST /api/v1/h5app/wxapp/order/delivery} with an authenticated member session.
	 *
	 * @apiNote Order process log publication is handled only inside {@link WxappOrderDeliveryService#delivery} and its
	 * downstream delivery pipeline (via {@link cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort}), which
	 * runs the same physical delivery core as
	 * {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderDeliveryCoreService#deliveryNormalPhysical}; this
	 * controller method must not invoke a second publish for the same shipment. Compare
	 * {@link cn.shopex.ecshopx.orders.api.admin.v1.OrderController#delivery}.
	 * <p>This Spring route resolves {@code company_id} from the authenticated member context (JWT or H5 session claims
	 * on the request), which {@link WxappOrderDeliveryService#delivery} merges into the request map before
	 * {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderDeliveryCoreService#deliveryNormalPhysical}. The
	 * normal-order delivery dispatch event uses a two-key payload only ({@code order_id}, {@code company_id}).
	 * {@link cn.shopex.ecshopx.dispatch.DispatchMessage} literals and the marketing fan-out envelope for this channel
	 * are regression-locked in
	 * {@link cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryServiceNormalOrderDeliveryTriggerProbeTest}.</p>
	 * <p>That same probe class also locks the third-party CRM normal-order-delivery child dispatch envelope and drives
	 * {@link cn.shopex.ecshopx.dispatch.DispatchConsumerRuntime#consume} against it in-process.</p>
	 * <p>{@code delivery_whenNormalPhysical_thenPlanSection6DmCrmChildDispatchMessageLiteralsAndWxappTraceMatchAndDispatchConsumerRuntimeConsumes_event237_entry02}
	 * in {@link cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryServiceNormalOrderDeliveryTriggerProbeTest}
	 * regression-locks the two-key parent {@link cn.shopex.ecshopx.dispatch.DispatchMessage} template, the DmCrm child
	 * envelope, and in-process {@link cn.shopex.ecshopx.dispatch.DispatchConsumerRuntime#consume} for entry-02
	 * ({@code event237}).</p>
	 */
	@PostMapping(
			value = "/order/delivery",
			name = "自配送发货",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> delivery(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOrderDeliveryService.delivery(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新自配送",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id/operator_type=admin 覆写，operator_id=claims.user_id。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "delivery_corp/delivery_code 必填（缺失 → 嵌入 422，**先于门禁**）。path delivery_id 定位发货单。"
							+ "**门禁**（AccessGuard.assertAuthorizedForDeliveryId）：发货单查无 → 422 发货单不存在；"
							+ "订单 receipt_type=merchant 且会员为归属自配送员，否则 → **嵌入 403 无权操作该单据**（HTTP 仍 200）。"
							+ "**仅 merchant 分支可达**：self_delivery_status 必填（枚举 PACKAGED/DELIVERING/DONE/CONFIRMING 大小写敏感，"
							+ "失败 → **嵌入 400**）；CONFIRMING 清零配送员与费用；DONE 写送达时间；fee=0 且配送员>0 计费回写（失败 → 422）。"
							+ "**副作用（@Transactional）**：UPDATE orders_normal_orders（状态/费用/配送员/送达时间/update_time，非 1 行 → 422 未查询到更新数据）；"
							+ "流程日志（已打包/配送中/商品已送达/取消配送，operator_type=admin）。"
							+ "data=**更新前**发货单 17 键视图（merchant 分支不改发货单行）。",
			operationId = "h5app.wxapp.order.updateDelivery",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "delivery_id",
						required = true,
						description = "发货单主键（**必填**；空白/查无（id+company_id）/order_id 无效 → 嵌入 422 发货单不存在）",
						schema = @Schema(type = "string"),
						example = "1")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新自配送入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontUpdateDeliveryBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"delivery_corp\":\"SF\",\"delivery_code\":\"SF1234567890\","
																+ "\"self_delivery_status\":\"DELIVERING\",\"self_delivery_operator_id\":1,"
																+ "\"delivery_remark\":\"配送中\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontUpdateDeliveryBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontUpdateDeliveryBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=更新前发货单 17 键视图。失败同 200：嵌入 422（必填/发货单/订单/计费/回写）、"
								+ "**嵌入 400**（状态/配送员校验）或**嵌入 403 无权操作该单据**（门禁）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontUpdateDeliverySuccessEnvelopeDoc.class,
									OrdersFrontUpdateDeliveryParam400EnvelopeDoc.class,
									OrdersFrontUpdateDeliveryBizFailEnvelopeDoc.class,
									OrdersFrontUpdateDeliveryForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新前发货单视图（17 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"orders_delivery_id\":1,\"company_id\":38,\"supplier_id\":0,"
															+ "\"order_id\":202612070001,\"user_id\":101,\"delivery_corp\":\"SF\",\"delivery_corp_name\":\"顺丰\","
															+ "\"delivery_code\":\"20261207#_1\",\"delivery_time\":1765123200,\"package_type\":\"batch\","
															+ "\"created\":1765123200,\"updated\":1765123200,\"self_delivery_operator_id\":1,"
															+ "\"delivery_remark\":\"已打包\",\"delivery_pics\":\"[]\"}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"自配送状态无效\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-delivery",
											summary = "发货单查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"发货单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "非归属配送员（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权操作该单据\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/updateDelivery/{delivery_id}",
			name = "更新自配送",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	/**
	 * @apiNote OPL dispatch and merchant vs courier routing are documented on {@link WxappOrderController}; this
	 *           method authorizes via {@link WxappFrontSelfDeliveryMutationService} then delegates.
	 */
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDelivery(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("delivery_id") String deliveryId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		String pathId = deliveryId == null ? "" : deliveryId.trim();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		requireDeliveryCorpAndCodeForUpdate(merged);
		merged.put("orders_delivery_id", pathId);
		merged.put("company_id", companyId);
		merged.put("operator_type", "admin");
		Map<String, Object> data =
				wxappFrontSelfDeliveryMutationService.updateDelivery(
						companyId, longVal(auth.get("user_id")), pathId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void requireDeliveryCorpAndCodeForUpdate(Map<String, Object> merged) {
		Object dc = merged.get("delivery_corp");
		if (dc == null || !StringUtils.hasText(String.valueOf(dc).trim())) {
			throw new ResourceException("物流公司编码必填");
		}
		Object code = merged.get("delivery_code");
		if (code == null || !StringUtils.hasText(String.valueOf(code).trim())) {
			throw new ResourceException("物流公司快递号必填");
		}
	}

	@Operation(
			summary = "取消配送",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id 必填（键缺失/null/空白 → 嵌入 422 订单号必填；非 Long/≤0 → 422 订单号缺少！）。"
							+ "**业务权限 gate**（AccessGuard）：订单 receipt_type=merchant 且当前会员为自配送员且订单店铺在其归属集合，"
							+ "否则 → **嵌入 403 无权操作该单据**（ForbiddenException DINGO 路径，HTTP 仍 200）。"
							+ "仅 normal 实体族订单；self_delivery_status=CONFIRMING/DONE 不可取消。"
							+ "**副作用（@Transactional）**：normal_orders.self_delivery_operator_id=0/fee=0/status（RECEIVEORDER→CONFIRMING）回写 + 流程日志。"
							+ "data 恒 {status:true}。",
			operationId = "h5app.wxapp.order.cancel.deliverystaff",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "取消配送入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontCancelDeliveryStaffBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontCancelDeliveryStaffBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontCancelDeliveryStaffBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:true}。失败同 200：嵌入 422（订单号/类型/状态 7 条文案）或**嵌入 403 无权操作该单据**（业务权限 gate）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCancelDeliveryStaffSuccessEnvelopeDoc.class,
									OrdersFrontCancelDeliveryStaffBizFailEnvelopeDoc.class,
									OrdersFrontCancelDeliveryStaffForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态不可取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态不可以取消配送\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "非归属配送员（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权操作该单据\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/cancel/deliverystaff",
			name = "取消配送",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelDeliveryStaff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = resolveOrderIdForCancelDeliveryStaff(merged);
		wxappFrontSelfDeliveryMutationService.cancelDeliveryStaff(
				companyId, longVal(auth.get("user_id")), orderIdRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Confirms self-delivery packaged status for the tenant order. Authorizes then delegates to {@link
	 * WxappFrontSelfDeliveryMutationService#confirmDeliveryPackag(long, long, String)}; order-process log
	 * publication stays inside the admin service via {@code OrderProcessLogPublishPort} (after commit), not from
	 * this controller.
	 */
	@Operation(
			summary = "打包确认",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价；"
							+ "显式 @RequestParam order_id 仅双读声明，实际取值以 merged 为准。"
							+ "order_id 必填（键缺失/null/空白 → 嵌入 422 订单号必填；非 Long/≤0 → 422 订单号缺少！）。"
							+ "**业务权限 gate**（AccessGuard）：订单 receipt_type=merchant 且当前会员为自配送员且订单店铺在其归属集合，"
							+ "否则 → **嵌入 403 无权操作该单据**（ForbiddenException DINGO 路径，HTTP 仍 200）。"
							+ "仅 normal 实体族订单（supplier_order/service 系/bargain 系/membercard → 422 不支持该订单类型）；"
							+ "self_delivery_status=DELIVERING/DONE → 422 当前状态不可以确认打包。"
							+ "**副作用（@Transactional）**：normal_orders.self_delivery_status=PACKAGED/update_time 回写（非 1 行 → 422 订单不存在）"
							+ "+ 流程日志「商家已打包」（operator_type=system/operator_id=0）；无异步/第三方。"
							+ "data 恒 {status:true}。",
			operationId = "h5app.wxapp.order.deliverypackag.confirm",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "打包确认入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontDeliveryPackagConfirmBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontDeliveryPackagConfirmBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontDeliveryPackagConfirmBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:true}。失败同 200：嵌入 422（订单号/类型/状态 7 条文案）或**嵌入 403 无权操作该单据**（业务权限 gate）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontDeliveryPackagConfirmSuccessEnvelopeDoc.class,
									OrdersFrontDeliveryPackagConfirmBizFailEnvelopeDoc.class,
									OrdersFrontDeliveryPackagConfirmForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态不可确认打包（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态不可以确认打包\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "非归属配送员（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权操作该单据\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/deliverypackag/confirm",
			name = "打包确认",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> confirmDeliveryPackag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String orderIdRaw = resolveOrderIdForCancelDeliveryStaff(merged);
		wxappFrontSelfDeliveryMutationService.confirmDeliveryPackag(
				companyId, longVal(auth.get("user_id")), orderIdRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "线下收款账户",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案。company_id 取自 claims。无 body。"
							+ "country_code 可选（空白/\"0\" → zh-CN，否则原值作语言标签）。"
							+ "data 恒 2 键 {setting,list}：setting=offline_pay 支付配置（Redis 5 键，pay_name 语言覆盖；未配置 → []）；"
							+ "list=收款账户全量（is_default DESC + created DESC，行 11 键，is_default 域 Boolean 原样；"
							+ "bank_account_name/bank_name/remark 多语言切片覆盖；无账户 → []）。"
							+ "副作用：无（只读 Redis + SELECT；无异步/第三方）。无业务失败信封。",
			operationId = "h5app.wxapp.order.offline.backaccount",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "country_code",
						required = false,
						description = "语言标签（可选；空白/\"0\" → zh-CN；否则原值用于配置语言切片与账户多语言覆盖）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"),
						example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {setting,list}（setting 5 键或 []；list 行 11 键或 []）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontOfflineBackaccountSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"setting\":{\"pay_name\":\"线下支付\",\"pay_tips\":\"\","
															+ "\"pay_desc\":\"请转账至以下账户\",\"auto_cancel_time\":24,\"is_open\":\"true\"},"
															+ "\"list\":[{\"id\":1,\"company_id\":38,\"bank_account_name\":\"示例科技有限公司\","
															+ "\"bank_account_no\":\"6222020000000000000\",\"bank_name\":\"中国工商银行\",\"china_ums_no\":\"102100000013\","
															+ "\"pic\":\"\",\"remark\":\"\",\"is_default\":true,\"created\":1764500000,\"updated\":1764500000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/无账户（双 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"setting\":[],\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(
			value = "/order/offline/backaccount",
			name = "线下收款账户",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getOfflineAccount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false) String countryCode) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> data = wxappOrderOfflineBackaccountService.getOfflineAccount(companyId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "上传凭证",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案。company_id/user_id 由 claims 覆写（凭证行 user_id 取 order.user_id）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id/bank_account_id 必填正 Long；voucher_pic 必填非空数组（或 JSON 数组字符串，失败 → **嵌入 400** 凭证图片缺少！）。"
							+ "**前置校验链**：订单查无 → 422 订单不存在；order_status≠NOTPAY → 422 订单已支付，请勿重复操作；"
							+ "pay_type≠offline_pay → 422 订单支付方式错误；归属（promoter_user_id truthy 比 salesman_id，否则本人）→ 422 订单用户错误；"
							+ "**同单已有凭证 → 422 转账凭证已存在，请勿重复上传**；收款账户查无 → 422 收款账户不存在。"
							+ "pay_fee 非法/不一致回退订单 total_fee（不报错）；transfer_remark 码点截断 100。"
							+ "**副作用**：INSERT offline_payment（check_status=0，订单/账户快照）；UPDATE normal_orders.offline_payment_status=0"
							+ "（0 行 → 422 未查询到更新数据）；流程日志「线下转账提交」（operator_type=user）。"
							+ "data=新建凭证行（24 键，voucher_pic 解码数组，与获取/修改凭证同构）。",
			operationId = "h5app.wxapp.order.offline.upload.voucher",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "上传凭证入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOfflineUploadVoucherBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\",\"bank_account_id\":1,"
																+ "\"voucher_pic\":[\"https://example.com/voucher/1.jpg\"],"
																+ "\"transfer_remark\":\"已转账\",\"pay_fee\":20500,"
																+ "\"pay_account_name\":\"张三\",\"pay_account_bank\":\"招商银行\","
																+ "\"pay_account_no\":\"6225880000000000\",\"pay_sn\":\"20261207123456\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOfflineUploadVoucherBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOfflineUploadVoucherBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=新建凭证行（24 键，check_status=0）。失败同 200：**嵌入 400 凭证图片缺少！**或嵌入 422（必填/订单/归属/重复/账户 9 条文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOfflineUploadVoucherSuccessEnvelopeDoc.class,
									OrdersFrontOfflineUploadVoucherParam400EnvelopeDoc.class,
									OrdersFrontOfflineUploadVoucherBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新建凭证行（24 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":202612070001,\"company_id\":38,"
															+ "\"user_id\":101,\"shop_id\":0,\"distributor_id\":0,\"total_fee\":20500,\"pay_fee\":20500,"
															+ "\"check_status\":0,\"bank_account_id\":1,\"bank_account_name\":\"示例科技有限公司\","
															+ "\"bank_account_no\":\"6222020000000000000\",\"bank_name\":\"中国工商银行\","
															+ "\"voucher_pic\":[\"https://example.com/voucher/1.jpg\"],\"transfer_remark\":\"已转账\","
															+ "\"pay_account_name\":\"张三\",\"pay_sn\":\"20261207123456\",\"create_time\":1765123200,\"update_time\":1765123200}}"),
									@ExampleObject(
											name = "fail-pic",
											summary = "凭证图片缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"凭证图片缺少！\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同单重复上传（嵌入 422）",
											value = "{\"data\":{\"message\":\"转账凭证已存在，请勿重复上传\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/offline/upload/voucher",
			name = "上传凭证",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadOfflineVoucher(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOfflinePaymentUploadVoucherService.uploadOfflineVoucher(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "结算快照收银台",
			description =
					"鉴权面 front：@FrontAuth；company_id/user_id 取自登录 claims。"
							+ "query order_id 为预留订单号、order_created 须为 false；仅返回当前会员 PAYING 前台结算快照的收银台字段，"
							+ "不复用正式订单详情接口。",
			operationId = "h5app.wxapp.checkout.cashier",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_id",
						required = true,
						description = "预留订单号",
						schema = @Schema(type = "string"),
						example = "1001"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_created",
						required = true,
						description = "须为 false（先支付后创单）",
						schema = @Schema(type = "string"),
						example = "false")
			})
	@FrontAuth
	@GetMapping(
			value = "/checkout/cashier",
			name = "结算快照收银台",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> checkoutCashier(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderIdParam,
			@Parameter(hidden = true) @RequestParam(value = "order_created", required = false) String orderCreatedParam) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		if (!isFrontCheckoutNotCreated(orderCreatedParam)) {
			throw new ResourceException("结算已失效，请重新提交结算");
		}
		long reservedOrderId = longVal(orderIdParam);
		if (reservedOrderId <= 0L) {
			throw new BadRequestException("缺少订单号");
		}
		Object data = orderCheckoutCashierViewService.view(companyId, userId, reservedOrderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean isFrontCheckoutNotCreated(String orderCreated) {
		if (orderCreated == null) {
			return false;
		}
		String raw = orderCreated.trim();
		return "false".equalsIgnoreCase(raw) || "0".equals(raw);
	}

	@Operation(
			summary = "获取凭证",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案。无 body。"
							+ "order_id query 必填（缺失/null/空白 → 嵌入 422 订单号缺少！，**先于 claims 数值校验**）。"
							+ "**本人限定**：订单查无/非本人（order.user_id≠claims.user_id）/凭证行查无/order_id 非 Long → "
							+ "**成功返回 data=[]**（不报错）。命中 → data=24 键线下付款凭证行（offline_payment 全字段 SNAKE_CASE，"
							+ "voucher_pic 覆写为解码数组，null/空串/解析失败 → []）。"
							+ "副作用：无（只读 SELECT；无异步/第三方）。",
			operationId = "h5app.wxapp.order.offline.get.voucher",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_id",
						required = true,
						description = "订单号（**必填**；缺失/null/空白 → 嵌入 422 订单号缺少！；非 Long/查无/非本人 → data=[]）",
						schema = @Schema(type = "string"),
						example = "202612070001")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。命中 data=24 键凭证行（voucher_pic 解码数组）；查无/非本人/非 Long data=[]。"
								+ "失败同 200：嵌入 422 订单号缺少！",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOfflineVoucherSuccessEnvelopeDoc.class,
									OrdersFrontOfflineVoucherEmptyEnvelopeDoc.class,
									OrdersFrontOfflineVoucherBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "凭证行（24 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":202612070001,\"company_id\":38,"
															+ "\"user_id\":101,\"shop_id\":0,\"distributor_id\":0,\"total_fee\":20500,\"pay_fee\":20500,"
															+ "\"check_status\":0,\"bank_account_id\":1,\"bank_account_name\":\"示例科技有限公司\","
															+ "\"bank_account_no\":\"6222020000000000000\",\"bank_name\":\"中国工商银行\",\"china_ums_no\":\"102100000013\","
															+ "\"pay_account_name\":\"张三\",\"pay_account_bank\":\"招商银行\",\"pay_account_no\":\"6225880000000000\","
															+ "\"pay_sn\":\"20261207123456\",\"voucher_pic\":[\"https://example.com/voucher/1.jpg\"],"
															+ "\"transfer_remark\":\"\",\"operator_name\":null,\"remark\":null,\"create_time\":1765123200,\"update_time\":1765123200}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无/非本人/非 Long（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "order_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号缺少！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(
			value = "/order/offline/get/voucher",
			name = "获取凭证",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getOfflineVoucher(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderIdParam) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (orderIdParam == null || orderIdParam.isBlank()) {
			throw new ResourceException("订单号缺少！");
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Object data =
				wxappOfflinePaymentUploadVoucherService.getOfflineVoucher(companyId, userId, orderIdParam);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "修改凭证",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案。company_id/user_id 由 claims 覆写。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "id/order_id/bank_account_id 必填正 Long；voucher_pic 必填非空数组（或 JSON 数组字符串）。"
							+ "**前置校验链**：凭证查无/租户或订单不匹配 → 422 凭证不存在；订单查无 → 422 订单不存在；"
							+ "order_status≠NOTPAY → 422 订单已支付，请勿重复操作；pay_type≠offline_pay → 422 订单支付方式错误；"
							+ "归属（promoter_user_id truthy 比 salesman_id，否则本人）→ 422 订单用户错误；"
							+ "**仅 check_status=2 已拒绝凭证可改**（否则 422 不能修改凭证）；收款账户查无 → 422 收款账户不存在。"
							+ "pay_fee 非法/不一致回退订单 total_fee（不报错）；transfer_remark 码点截断 100；付款账户四键出现才更新。"
							+ "**副作用**：UPDATE offline_payment（账户四键快照/check_status=0/pay_fee/凭证图/备注/update_time）；"
							+ "UPDATE normal_orders.offline_payment_status=0；流程日志「线下转账提交」（operator_type=user）。"
							+ "data=更新后凭证行（24 键，voucher_pic 解码数组，与获取凭证同构）。",
			operationId = "h5app.wxapp.order.offline.update.voucher",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改凭证入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOfflineUpdateVoucherBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"id\":1,\"order_id\":\"202612070001\",\"bank_account_id\":1,"
																+ "\"voucher_pic\":[\"https://example.com/voucher/2.jpg\"],"
																+ "\"transfer_remark\":\"已重新转账\",\"pay_fee\":20500,"
																+ "\"pay_account_name\":\"张三\",\"pay_account_bank\":\"招商银行\","
																+ "\"pay_account_no\":\"6225880000000000\",\"pay_sn\":\"20261207123456\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOfflineUpdateVoucherBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOfflineUpdateVoucherBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=更新后凭证行（24 键，check_status=0）。失败同 200：嵌入 422（必填/凭证/订单/归属/状态/账户 12 条文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOfflineUpdateVoucherSuccessEnvelopeDoc.class,
									OrdersFrontOfflineUpdateVoucherBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后凭证行（24 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":202612070001,\"company_id\":38,"
															+ "\"user_id\":101,\"total_fee\":20500,\"pay_fee\":20500,\"check_status\":0,\"bank_account_id\":1,"
															+ "\"bank_account_name\":\"示例科技有限公司\",\"bank_account_no\":\"6222020000000000000\","
															+ "\"bank_name\":\"中国工商银行\",\"voucher_pic\":[\"https://example.com/voucher/2.jpg\"],"
															+ "\"transfer_remark\":\"已重新转账\",\"pay_account_name\":\"张三\",\"pay_sn\":\"20261207123456\","
															+ "\"update_time\":1765123200}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "非已拒绝凭证（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能修改凭证\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-paid",
											summary = "订单已支付（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已支付，请勿重复操作\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/order/offline/update/voucher",
			name = "修改凭证",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateOfflineVoucher(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOfflinePaymentUpdateVoucherService.updateOfflineVoucher(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "提货码",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id≤0 → 真实 401 固定文案；claims.user_id≤0 → 嵌入 422 还未授权，请授权手机号！。无 body。"
							+ "path order_id 必填（空串/\"0\" → **嵌入 400** 订单号必填；纯空白/非 Long/assoc 查无 → 400 此订单不存在！）。"
							+ "**本人 gate**：assoc.user_id≠claims.user_id → **嵌入 403 操作失败**（HTTP 仍 200）。"
							+ "校验链：仅 normal 实体管线（否则 422 无此类型订单！）→ 提货码开关（关/community 单 → 422 商家未开启订单提货码）→ "
							+ "PAYED+ziti PENDING（否则 422 订单不在待核销状态，无法获取提货码！）→ mobile 非空白 → Redis 频控（TTL>240s → 422 发送过于频繁）。"
							+ "**副作用（GET 有写）**：12 位提货码（ziti_code+6 位随机）写 Redis TTL 1800s + 自提二维码映射；"
							+ "场景短信 order_pickup 发送至订单 mobile（**提货码不在响应中**）。data 恒 {status:true}。",
			operationId = "h5app.wxapp.pickupcode",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "order_id",
						required = true,
						description = "订单号（**必填**；空串/\"0\" → 嵌入 400 订单号必填；纯空白/非 Long/查无 → 400 此订单不存在！）",
						schema = @Schema(type = "string"),
						example = "202612070001")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {status:true}（提货码经短信发送）。失败同 200：**嵌入 400**（订单号）、"
								+ "嵌入 422（授权/类型/开关/状态/手机/频控 7 条）或**嵌入 403 操作失败**（非本人）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontPickupCodeSuccessEnvelopeDoc.class,
									OrdersFrontPickupCodeParam400EnvelopeDoc.class,
									OrdersFrontPickupCodeBizFailEnvelopeDoc.class,
									OrdersFrontPickupCodeForbidden403EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "非待核销（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不在待核销状态，无法获取提货码！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-throttle",
											summary = "频控（嵌入 422）",
											value = "{\"data\":{\"message\":\"发送过于频繁，请 1200 秒后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "非本人（嵌入 403）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。业务权限 403 走 HTTP 200 嵌入（见 200 examples）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/pickupcode/{order_id}", name = "提货码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderPickupCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderId) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		long jwtUserId = longVal(auth.get("user_id"));
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		if (jwtUserId <= 0L) {
			throw new ResourceException("还未授权，请授权手机号！");
		}
		boolean ok = wxappOrderPickupCodeService.getOrderPickupCode(companyId, jwtUserId, orderId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.valueOf(ok));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "拼团订单详情",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 三级回退（claims → H5_COMPANY_ID 属性〔匿名 appid/固定租户/Origin 解析〕→ query company_id），"
							+ "全缺 → 真实 401 Dingo 401001 固定文案（「无权访问该API,非法访问！」不透出）；禁用 JWT → 401002。**无 body**。"
							+ "path teamId 必填（团 ID 号字符串；查无 → data=[]）。**归属校验**：活动 company 与请求 company 不符 → 嵌入 422 拼团活动不存在；"
							+ "活动 goods_id 无效 → 422 拼团活动商品无效。"
							+ "data 恒 3 键 {team_info（15 键，标量字符串化+status/progress）、activity_info（30 键，items 展示优先回退活动值）、"
							+ "member_list（{total_count,list}，团员 10 键 join_time DESC LIMIT 99）}。只读无副作用。",
			operationId = "h5app.wxapp.groupOrders.detail",
			parameters = {
				@Parameter(name = "teamId", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "团 ID 号（查无 → data=[]）", example = "T202612100001",
						schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = false,
						description = "匿名公司 ID（仅 claims 与属性全缺时回退读取；正 Long；须与活动 company 一致）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(name = "Authorization", in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={team_info,activity_info,member_list} 或 []（teamId 查无）。业务失败同 200：嵌入 422（拼团活动不存在/拼团活动商品无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontGroupOrderDetailSuccessEnvelopeDoc.class,
									OrdersFrontGroupOrderDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "团详情（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"team_info\":{\"id\":\"1\",\"team_id\":\"T202612100001\",\"company_id\":\"38\",\"act_id\":\"5\","
															+ "\"head_mid\":\"101\",\"begin_time\":\"1765332000\",\"end_time\":\"1765418400\","
															+ "\"join_person_num\":\"1\",\"team_status\":\"1\",\"group_goods_type\":\"services\","
															+ "\"disabled\":false,\"created\":1765332000,\"updated\":1765332000,\"status\":2,\"progress\":2},"
															+ "\"activity_info\":{\"groups_activity_id\":\"5\",\"company_id\":\"38\",\"act_name\":\"双12拼团\","
															+ "\"goods_id\":\"501\",\"group_goods_type\":\"services\",\"pics\":[\"https://cdn.example.com/a.jpg\"],"
															+ "\"act_price\":\"9900\",\"person_num\":2,\"begin_time\":\"1765332000\",\"end_time\":\"1765418400\","
															+ "\"limit_buy_num\":\"5\",\"limit_time\":24,\"store\":\"100\",\"free_post\":true,\"rig_up\":true,"
															+ "\"robot\":true,\"share_desc\":\"\",\"disabled\":false,\"created\":1764892800,\"updated\":1764892800,"
															+ "\"remaining_time\":3600,\"last_seconds\":3600,\"show_status\":\"noend\","
															+ "\"items\":[{\"item_id\":1001,\"act_price\":9900,\"store\":100,\"item_spec_desc\":\"\",\"item_title\":\"\",\"item_pic\":\"\"}],"
															+ "\"itemId\":\"501\",\"itemName\":\"示例商品\",\"price\":9900,\"over_time\":3600,\"shop_id\":9,\"status\":2},"
															+ "\"member_list\":{\"total_count\":1,\"list\":[{\"id\":\"1\",\"team_id\":\"T202612100001\","
															+ "\"company_id\":\"38\",\"act_id\":\"5\",\"member_id\":\"101\",\"join_time\":\"1765332000\","
															+ "\"order_id\":\"202612070001\",\"group_goods_type\":\"services\","
															+ "\"member_info\":{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"},\"disabled\":false}]}}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "teamId 查无（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "活动 company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"拼团活动不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 三级回退全缺 → Dingo 固定文案 401001；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/groupOrders/{teamId}",
			name = "拼团订单详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getGroupOrderDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("teamId") String teamId) {
		LinkedHashMap<String, Object> authMap;
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (rawAuth instanceof Map<?, ?> authRaw) {
			authMap = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : authRaw.entrySet()) {
				authMap.put(String.valueOf(e.getKey()), e.getValue());
			}
		} else {
			authMap = new LinkedHashMap<>();
		}
		long requestCompanyId = parsePositiveLongOrZero(authMap.get("company_id"));
		if (requestCompanyId <= 0L) {
			requestCompanyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
			if (requestCompanyId > 0L) {
				authMap.put("company_id", requestCompanyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			requestCompanyId =
					parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
			if (requestCompanyId > 0L) {
				authMap.put("company_id", requestCompanyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		requestCompanyId = parsePositiveLongOrZero(authMap.get("company_id"));
		Object data = wxappGroupOrderDetailService.getGroupOrderDetail(teamId, requestCompanyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "运费优惠信息",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 三级回退（claims → H5_COMPANY_ID 属性〔匿名 appid/固定租户/Origin 解析〕→ query company_id），全缺 → 真实 401 Dingo 401001 固定文案；"
							+ "user_id 缺省 0（匿名可预览）。mobile/nickname/appid 三键由 claims 覆写。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_type 缺省 service（17 slug 路由；service 走单品校验 item_id/item_num/mobile 必填；normal 走购物车/fastbuy/offline items；"
							+ "normal_groups 拼团校验 bargain_id 必填；normal_employee_purchase 员工购链；membercard **直接创建会员卡订单落库**；supplier_order mapper 拒绝）。"
							+ "receipt_type logistics 计运费（地区不配送 → 422）；ziti 自提；merchant 同城自配 deliveryTimeList；"
							+ "distributor_id≠0 白名单校验（非本店会员 → 422）。自动选券/积分抵扣/满赠加价购合并/推荐加购（recommend_item_id）全链。"
							+ "**副作用**：normal 购物车回读失效行回写 is_checked=false；membercard INSERT vip_grade_order+order_associations；其余只读预览（order_id 预生成不落库）。"
							+ "data 三形态：预览 od（allOf OrdersCheckoutData + wxapp 差量；无 phpTypes 转换，order_type_slug/promotion/items_promotion/max_point_ziti 保留）/ "
							+ "库存阻断 block / 会员卡订单。失败：嵌入 422（分支文案见 BizFail）/ 嵌入 400（身份证/推荐加购）。",
			operationId = "h5app.wxapp.getFreightFee",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "结算预览入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema；键集随 order_type 分支）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontFreightFeeBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "normal-cart",
													summary = "普通单购物车结算",
													value = "{\"order_type\":\"normal\",\"receipt_type\":\"logistics\",\"distributor_id\":9,\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":\"黄浦区\",\"receiver_address\":\"示例路1号\"}"),
											@ExampleObject(
													name = "service",
													summary = "服务商品单品（默认 order_type）",
													value = "{\"item_id\":1001,\"item_num\":2}"),
											@ExampleObject(
													name = "offline",
													summary = "离线直购",
													value = "{\"order_type\":\"normal\",\"cart_type\":\"offline\",\"items\":[{\"item_id\":1001,\"num\":2}],\"receipt_type\":\"ziti\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontFreightFeeBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontFreightFeeBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态：预览 od（含 items/logistics_items/invoice_status 等，键集见嵌套 schema）/ 库存阻断 block / 会员卡订单。"
								+ "失败同 200：嵌入 422（分支业务文案）或嵌入 400（身份证格式/推荐加购）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontFreightFeeSuccessEnvelopeDoc.class,
									OrdersFrontFreightFeeBizFailEnvelopeDoc.class,
									OrdersFrontFreightFeeParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-preview",
											summary = "预览 od（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"company_id\":38,\"user_id\":101,\"mobile\":\"13800000000\",\"distributor_id\":9,\"shop_id\":0,"
															+ "\"receipt_type\":\"logistics\",\"order_type\":\"normal\",\"order_class\":\"normal\",\"order_type_slug\":\"normal\","
															+ "\"is_online_order\":true,\"order_source\":\"member\",\"pay_type\":\"wxpay\",\"pay_channel\":\"wxpay\","
															+ "\"freight_fee\":500,\"discount_fee\":0,\"member_discount\":0,\"goods_discount\":0,"
															+ "\"items\":[{\"item_id\":1001,\"num\":2,\"price\":10000,\"item_name\":\"示例商品\",\"total_fee\":20000,"
															+ "\"item_fee\":20000,\"discount_fee\":0,\"order_item_type\":\"normal\",\"order_id\":\"202612070001\",\"is_logistics\":false}],"
															+ "\"logistics_items\":[],\"item_fee\":\"20000\",\"total_fee\":20500,\"market_fee\":\"20000\",\"title\":\"示例商品\","
															+ "\"order_id\":202612070001,\"order_status\":\"NOTPAY\",\"auto_cancel_time\":1765124100,"
															+ "\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\",\"merchant_id\":0,\"app_pay_type\":\"07\","
															+ "\"totalItemNum\":2,\"cost_fee\":0,\"item_fee_new\":20000,\"promotion_discount\":0,"
															+ "\"point_rule\":{\"name\":\"积分\",\"isOpenMemberPoint\":false,\"isOpenDeductPoint\":false},"
															+ "\"user_point\":\"100\",\"max_point\":0,\"limit_point\":0,\"is_open_deduct_point\":false,"
															+ "\"deduct_point_rule\":{\"deduct_proportion_limit\":0,\"deduct_point\":0,\"full_amount\":false},"
															+ "\"supplier_freight_fee\":{},\"invoice_status\":0}}"),
									@ExampleObject(
											name = "success-block",
											summary = "库存阻断",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"items\":[],\"item_fee\":0,\"total_fee\":0,\"freight_fee\":0,"
															+ "\"discount_fee\":0,\"store_adjust_block_checkout\":true,"
															+ "\"store_quantity_adjustments\":[{\"item_id\":1001,\"item_name\":\"示例商品\",\"original_num\":5,\"available_num\":0,\"receipt_type\":\"logistics\"}],"
															+ "\"store_quantity_adjust_tip\":\"「示例商品」暂无库存\\n确认后将切换为自提\",\"suggested_receipt_type\":\"ziti\","
															+ "\"invoice_status\":0,\"logistics_items\":[]}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "购物车为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "身份证格式（嵌入 400）",
											value = "{\"data\":{\"message\":\"身份证格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 三级回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/getFreightFee",
			name = "运费优惠信息",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderFreightFeeInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> authMap;
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (rawAuth instanceof Map<?, ?> authRaw) {
			authMap = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : authRaw.entrySet()) {
				authMap.put(String.valueOf(e.getKey()), e.getValue());
			}
		} else {
			authMap = new LinkedHashMap<>();
		}
		long companyId = parsePositiveLongOrZero(authMap.get("company_id"));
		if (companyId <= 0L) {
			companyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
			if (companyId > 0L) {
				authMap.put("company_id", companyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			companyId = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
			if (companyId > 0L) {
				authMap.put("company_id", companyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (!authMap.containsKey("user_id") || authMap.get("user_id") == null) {
			authMap.put("user_id", 0L);
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOrderFreightFeeService.getOrderFreightFeeInfo(request, merged, authMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建订单",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 三级回退（claims → H5_COMPANY_ID 属性〔匿名 appid/固定租户/Origin 解析〕→ query company_id），"
							+ "全缺 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002；user_id 缺省 0（匿名建单）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "与 /order 差异：**pay_type 缺省空串**（仅建单，支付走 /wxapp/payment）；order_type 键缺失/null 才缺省 service（空串 → 422）；"
							+ "不处理 epidemic_register_info；promoter_user_id 显式归一。创单校验链同 /order（isCheck=true **落库**：订单/行/库存/积分/拼团/员工购）。"
							+ "**自动支付分支**：请求 pay_type=point 且 total_fee=0 且非处方 → 本地积分完结（pay_status=true+trade_info）；paypal 返回通道形态。"
							+ "主形态 data 恒 5 键 {order_id,pay_type,order_type,team_id,total_fee}；"
							+ "后支付创单开关开启且命中范围时 data 含预留 order_id、order_created=false（正式订单尚未生成）。"
							+ "副作用：创建订单全链写库 + 流程日志/支付提醒异步 dispatch。失败：嵌入 422（创单/自动支付段）/ 嵌入 400（身份证/推荐加购）。",
			operationId = "h5app.wxapp.order_new.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "创建订单入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontOrderNewBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "normal",
													summary = "普通单建单（后续 /payment 支付）",
													value = "{\"order_type\":\"normal\",\"pay_type\":\"wxpay\",\"receipt_type\":\"logistics\",\"distributor_id\":9,\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"receiver_state\":\"上海市\",\"receiver_city\":\"上海市\",\"receiver_district\":\"黄浦区\",\"receiver_address\":\"示例路1号\"}"),
											@ExampleObject(
													name = "point-auto",
													summary = "纯积分自动支付（总额 0）",
													value = "{\"order_type\":\"normal_pointsmall\",\"pay_type\":\"point\",\"cart_type\":\"cart\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontOrderNewBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontOrderNewBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。主形态 data=订单摘要恒 5 键；自动积分支付分支 data=支付结果（pay_status/trade_info；paypal 通道形态）。"
								+ "失败同 200：嵌入 422（创单文案）或嵌入 400（身份证/推荐加购）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontOrderNewSuccessEnvelopeDoc.class,
									OrdersFrontOrderNewBizFailEnvelopeDoc.class,
									OrdersFrontOrderNewParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单摘要（主形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"202612070001\","
															+ "\"pay_type\":\"wxpay\",\"order_type\":\"normal\",\"team_id\":null,\"total_fee\":20500}}"),
									@ExampleObject(
											name = "success-point-auto",
											summary = "自动积分支付完结",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_status\":true,"
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"T202612070001\",\"trade_source_type\":\"normal_pointsmall\"}}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "order_type 空串（嵌入 422）",
											value = "{\"data\":{\"message\":\"无此类型订单！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "身份证格式（嵌入 400）",
											value = "{\"data\":{\"message\":\"身份证格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 三级回退全缺 → Dingo 固定文案 401001；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/order_new",
			name = "创建订单",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createNewOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> authMap;
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> authRaw) {
			authMap = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : authRaw.entrySet()) {
				authMap.put(String.valueOf(e.getKey()), e.getValue());
			}
		} else {
			authMap = new LinkedHashMap<>();
		}
		long companyId = parsePositiveLongOrZero(authMap.get("company_id"));
		if (companyId <= 0L) {
			companyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
			if (companyId > 0L) {
				authMap.put("company_id", companyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			companyId = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
			if (companyId > 0L) {
				authMap.put("company_id", companyId);
			}
		}
		if (parsePositiveLongOrZero(authMap.get("company_id")) <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (!authMap.containsKey("user_id") || authMap.get("user_id") == null) {
			authMap.put("user_id", 0L);
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = wxappOrderCreateService.createNewOrder(request, merged, authMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
