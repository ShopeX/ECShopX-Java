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

package cn.shopex.ecshopx.aftersales.api.front.v1;

import cn.shopex.ecshopx.aftersales.service.AftersalesAdminDetailService;
import cn.shopex.ecshopx.aftersales.service.AftersalesFrontRefundAmountService;
import cn.shopex.ecshopx.aftersales.service.AftersalesFrontH5ListService;
import cn.shopex.ecshopx.aftersales.service.AftersalesFrontWxappApplyService;
import cn.shopex.ecshopx.aftersales.service.AftersalesFrontWxappCloseService;
import cn.shopex.ecshopx.aftersales.service.AftersalesFrontWxappSendbackService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRemindService;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontAuthIdsFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontDisabledDingoEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontApplyBodyDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontApplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontCloseBodyDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontCloseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontCloseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontCloseCompany400EnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontPriceSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontPriceBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontRemindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontSendbackBodyDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontSendbackSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontSendbackParam400EnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontSendbackBizFailEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * H5 / wxapp aftersales HTTP surface. Apply flows delegate to domain services; asynchronous refund
 * work after a successful submit is published through the unified trade-refund dispatch fan-out
 * (same bus path as other refund producers), not inline in this controller.
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-售后", description = "H5/小程序售后申请与查询（aftersales front）")
@RestController("aftersalesFrontV1")
@RequestMapping("/api/v1/h5app")
public class AftersalesController {

	private static final List<String> WXAPP_APPLY_WHITELIST =
			List.of(
					"order_id",
					"self_delivery_operator_id",
					"user_id",
					"detail",
					"aftersales_type",
					"reason",
					"evidence_pic",
					"description",
					"return_type",
					"aftersales_address_id",
					"contact",
					"mobile",
					"refund_fee",
					"refund_point",
					"freight");

	private static final char FW_COMMA = '\uFF0C';

	private final AftersalesFrontWxappApplyService aftersalesFrontWxappApplyService;
	private final AftersalesFrontWxappCloseService aftersalesFrontWxappCloseService;
	private final AftersalesFrontWxappSendbackService aftersalesFrontWxappSendbackService;
	private final AftersalesFrontH5ListService aftersalesFrontH5ListService;
	private final AftersalesAdminDetailService aftersalesAdminDetailService;
	private final AftersalesFrontRefundAmountService aftersalesFrontRefundAmountService;
	private final AftersalesRemindService aftersalesRemindService;

	public AftersalesController(
			AftersalesFrontWxappApplyService aftersalesFrontWxappApplyService,
			AftersalesFrontWxappCloseService aftersalesFrontWxappCloseService,
			AftersalesFrontWxappSendbackService aftersalesFrontWxappSendbackService,
			AftersalesFrontH5ListService aftersalesFrontH5ListService,
			AftersalesAdminDetailService aftersalesAdminDetailService,
			AftersalesFrontRefundAmountService aftersalesFrontRefundAmountService,
			AftersalesRemindService aftersalesRemindService) {
		this.aftersalesFrontWxappApplyService = aftersalesFrontWxappApplyService;
		this.aftersalesFrontWxappCloseService = aftersalesFrontWxappCloseService;
		this.aftersalesFrontWxappSendbackService = aftersalesFrontWxappSendbackService;
		this.aftersalesFrontH5ListService = aftersalesFrontH5ListService;
		this.aftersalesAdminDetailService = aftersalesAdminDetailService;
		this.aftersalesFrontRefundAmountService = aftersalesFrontRefundAmountService;
		this.aftersalesRemindService = aftersalesRemindService;
	}

	/**
	 * Wxapp aftersales apply. Delegates to the shop quantity-split apply stack
	 * ({@link AftersalesFrontWxappApplyService} →
	 * {@link cn.shopex.ecshopx.aftersales.service.AftersalesApplyShopApplyByNumService}); each split
	 * iteration runs transactional persistence then ordered post-commit publishers from
	 * {@link cn.shopex.ecshopx.aftersales.service.AftersalesApplyShopApplyByNumHandleService}.
	 *
	 * <p>For {@code REFUND_GOODS} and {@code EXCHANGING_GOODS}, after a successful transaction the handle
	 * publishes {@code EVENT_TRADE_AFTERSALES} (system link fan-out) and the third-party trade-aftersales
	 * Saas ERP event on the dispatch bus, then wait-deal notice and other integration publishers—never
	 * from this controller directly. Other aftersales types use the trade-refund fan-out instead of that
	 * pair.
	 */
	@Operation(
			summary = "订单售后申请",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）；JWT company_id/user_id 缺失/非数字 → 嵌入 "
					+ "422（企业id必填/会员id必填）。@FlexibleBody(required=false)：query/form 折叠 + body putAll；**15 键白名单**"
					+ "（order_id/self_delivery_operator_id/user_id/detail/aftersales_type/reason/evidence_pic/d"
					+ "escription/return_type/aftersales_address_id/contact/mobile/refund_fee/refund_point/frei"
					+ "ght），白名单外键忽略；非法 JSON 不报错 → null。**self_delivery_operator_id truthy → 自配送员=JWT user_id，us"
					+ "er_id 改取 body（必填严格 long）**；否则 user_id 恒 JWT。必填矩阵全角逗号拼接 422：order_id/detail/aftersales_ty"
					+ "pe/reason；offline（忽略大小写）加 aftersales_address_id/contact/mobile 三必填 + 非 platform 须开启到店退货。"
					+ "detail 数组或 JSON 字符串（元素仅 id/num 读取；非法 → 422 请提交审核售后的商品）。校验链：订单关联存在 + order_type=normal → "
					+ "checkApply（订单状态 NOTPAY/CANCEL 拒绝、DONE 超时效拒绝、ziti 须核销、退换货须已发货、剩余数量、运费整单末次+已付+不超剩余）→ handl"
					+ "e 金额/积分不超剩余（消息 i18n aftersales.apply.*，缺省中文见 BizFailData 类注释全集）。副作用：**按 num 拆单逐件事务落库**（售"
					+ "后单/明细/订单联动/佣金；**中途失败已提交件不回滚**），提交后有序发布 EVENT_TRADE_AFTERSALES + Saas ERP（退换货）或 trade-ref"
					+ "und fan-out（其他）等异步集成。成功 data 恒 2 键 {status:true,result:true}。REFUND_GOODS 强制 goods_retur"
					+ "ned=false。",
			operationId = "h5app.wxapp.aftersales.apply",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "15 键白名单；order_id/detail/aftersales_type/reason 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesFrontApplyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "apply-body",
															summary = "仅退款申请",
															value = "{\"order_id\":202601010001,\"aftersales_type\":\"ONLY_REFUND\",\"detail\":[{\"id\":1,\"n"
					+ "um\":1}],\"reason\":\"不想要了\",\"refund_fee\":100,\"refund_point\":0,\"freight\":0,\"retur"
					+ "n_type\":\"logistics\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true,result:true}。业务失败：data.status_code=422（必填矩阵全角逗号拼接 / 订单・数量・金额・运费・门店等校验文案，全集见 AftersalesFrontApplyBizFailData 类注释）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontApplySuccessEnvelopeDoc.class,
													AftersalesFrontApplyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "申请成功（status/result 恒 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":true}}"),
									@ExampleObject(
											name = "fail-matrix",
											summary = "必填矩阵缺失（嵌入 422，全角逗号拼接）",
											value = "{\"data\":{\"message\":\"订单号必填,必须为整数，售后商品明细必填，售后类型必选，售后原因必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-notfound",
											summary = "订单关联不存在（嵌入 422，动态 id）",
											value = "{\"data\":{\"message\":\"订单号为202601010001的订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-quantity",
											summary = "超剩余数量（嵌入 422，动态商品名/数量）",
											value = "{\"data\":{\"message\":\"示例商品 剩余可申请售后的数量为0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fee-exceeded",
											summary = "退款金额超剩余（嵌入 422，动态金额）",
											value = "{\"data\":{\"message\":\"售后申请金额不能超过剩余金额! 200 > 100\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/集成异常未捕获走此形态（已提交件不回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/wxapp/aftersales",
			name = "订单售后申请",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> apply(
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		HttpServletRequest request = attrs.getRequest();
		Map<String, Object> raw = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			raw.putAll(body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		for (String k : WXAPP_APPLY_WHITELIST) {
			if (raw.containsKey(k)) {
				merged.put(k, raw.get(k));
			}
		}
		return ResponseEntity.ok(ApiResult.ok(aftersalesFrontWxappApplyService.apply(request, merged)));
	}

	@Operation(
			summary = "编辑售后单",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（缺失/无效 → 真实 401 Dingo {code:401001}；claims.disabled → 真实 403 Dingo {code:403001}）。"
					+ "**桩端点**：方法体仅返回 HTTP 200 空响应体（ResponseEntity<Void>），无入参、不读取 JWT 属性、无任何业务逻辑/副作用。"
					+ "类级 DINGO/DINGO_400/unauthorized=true（本方法不触发）。",
			operationId = "h5app.wxapp.aftersales.modify"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：H5 Bearer JWT 缺失/无效/过期 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/aftersales/modify", name = "编辑售后单")
	public ResponseEntity<Void> modify() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "获取售后列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（缺失/无效 → 真实 401 Dingo 401001；disabled → 真实 403 Ding"
					+ "o 403001）；身份取 WxappMemberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 真实 401 Dingo 401001"
					+ "）；claims.company_id/user_id 缺失/空白 → HTTP 200 嵌入 422（企业ID必填 / 用户ID必填 / 全角逗号拼接）。过滤：aftersa"
					+ "les_status 整数字符串（^-?\\\\d+$，负数允许）才生效；aftersales_type/order_id/order_class loose-empty（nu"
					+ "ll/false/0/\\\"0\\\"/空白/空集合）忽略；is_prescription_order 键存在即 join 订单表（\\\"0\\\" → prescript"
					+ "ion_status=0；\\\"1\\\" → >0；其他值 join 但无处方条件）；order_class 非 loose-empty 也 join；**self_del"
					+ "ivery_operator_id 有效值 → 过滤自配送员并移除 user_id 过滤（跨用户查询）**。page 缺省 1（<1 → 1）；pageSize 缺省 10（<"
					+ "1/非数字 → 10）；create_time DESC。行 = 35 键 DB 原样 + enrich 恒 5 键（self_delivery_operator_mobile"
					+ "/name、user_delete、detail 明细数组、distributor_info）；aftersales_address null/空/\\\"0\\\" 且有默认"
					+ "地址 → 5 键对象；detail 元素 23 键 + is_prescription 条件键；distributor_info：>0 命中 4 键 brief（id 字符串）"
					+ "、=0 平台自营 73 键占位行、未命中 {}。只读无副作用。",
			operationId = "h5app.wxapp.aftersales.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1/非数字 → 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 10；<1/非数字 → 10）", example = "10", schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(name = "aftersales_status", in = ParameterIn.QUERY,
						description = "售后状态过滤（整数字符串才生效，负数允许；其他忽略）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "aftersales_type", in = ParameterIn.QUERY,
						description = "售后类型过滤（loose-empty 忽略：null/false/0/0串/空白）", example = "REFUND_GOODS", schema = @Schema(type = "string")),
				@Parameter(name = "order_id", in = ParameterIn.QUERY,
						description = "订单号精确过滤（loose-empty 忽略）", example = "202601010001", schema = @Schema(type = "string")),
				@Parameter(name = "order_class", in = ParameterIn.QUERY,
						description = "订单类型过滤（非 loose-empty 时 join 订单表 o.order_class 精确匹配）", example = "normal", schema = @Schema(type = "string")),
				@Parameter(name = "is_prescription_order", in = ParameterIn.QUERY,
						description = "处方单过滤（键存在即 join：0 → prescription_status=0；1 → >0；其他值仅 join 无过滤）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "self_delivery_operator_id", in = ParameterIn.QUERY,
						description = "自配送员过滤（有效值时**移除 user_id 过滤，跨用户查询**）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 40 键）。业务失败：data.status_code=422（企业ID必填 / 用户ID必填 / 企业ID必填，用户ID必填）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontListSuccessEnvelopeDoc.class,
													AftersalesFrontAuthIdsFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行 40 键；本例 distributor_id=10 → distributor_info 4 键 brief；=0 时 73 键平台自营占位行见 AftersalesFrontDistributorSelfInfo）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"aftersales_bn"
					+ "\":202601010001,\"order_id\":202601010001,\"company_id\":1,\"user_id\":1001,\"salesman_i"
					+ "d\":0,\"item_bn\":null,\"shop_id\":0,\"distributor_id\":10,\"supplier_id\":0,\"aftersales"
					+ "_type\":\"REFUND_GOODS\",\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,\"ref"
					+ "und_point\":0,\"reason\":\"不想要了\",\"description\":null,\"evidence_pic\":null,\"refuse_re"
					+ "ason\":null,\"memo\":null,\"sendback_data\":null,\"sendconfirm_data\":null,\"third_data"
					+ "\":null,\"aftersales_address\":null,\"distributor_remark\":\"\",\"create_time\":17672256"
					+ "00,\"update_time\":null,\"contact\":null,\"mobile\":null,\"merchant_id\":0,\"is_partial_"
					+ "cancel\":false,\"return_type\":\"logistics\",\"return_distributor_id\":0,\"self_delivery"
					+ "_operator_id\":0,\"freight\":0,\"freight_type\":\"cash\",\"self_delivery_operator_mobile"
					+ "\":\"\",\"self_delivery_operator_name\":\"\",\"user_delete\":false,\"detail\":[{\"detail"
					+ "_id\":1,\"company_id\":1,\"distributor_id\":0,\"user_id\":1001,\"aftersales_bn\":2026010"
					+ "10001,\"order_id\":\"202601010001\",\"sub_order_id\":1,\"goods_id\":1,\"item_id\":1,\"it"
					+ "em_bn\":\"BN001\",\"item_name\":\"示例商品\",\"order_item_type\":\"normal\",\"item_pic\":nul"
					+ "l,\"num\":1,\"refund_fee\":100,\"refund_point\":0,\"aftersales_type\":\"REFUND_GOODS\","
					+ "\"progress\":0,\"aftersales_status\":0,\"create_time\":1767225600,\"update_time\":null,"
					+ "\"auto_refuse_time\":\"0\",\"refunded_num\":0}],\"distributor_info\":{\"distributor_id\""
					+ ":\"10\",\"company_id\":\"1\",\"logo\":\"\",\"name\":\"示例门店\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-auth-ids",
											summary = "JWT company_id/user_id 缺失（嵌入 422，全角逗号拼接）",
											value = "{\"data\":{\"message\":\"企业ID必填，用户ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/aftersales", name = "获取售后列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAftersalesList(@Parameter(hidden = true) HttpServletRequest request) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		return ResponseEntity.ok(ApiResult.ok(aftersalesFrontH5ListService.getAftersalesList(request)));
	}

	@Operation(
			summary = "获取售后单详情",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）。query：aftersales_bn 必填（trim 后原串 SQL"
					+ " 匹配）；user_id 缺省 JWT（提供时覆盖；严格 long；0 → 不按会员过滤）；company_id 恒 JWT。矩阵（全角逗号拼接 422）：售后单号必填/企业i"
					+ "d必填/会员id必填；无行/多行/他会员 → 422 没有售后信息。data=主表 35 键（10 ID 键 parity 字符串化 null→0串；evidence_pic "
					+ "解析为数组；sendback/sendconfirm JSON 对象或 []；aftersales_address 三形态：默认地址 5 键对象/原串/JSON 解析 {}）+"
					+ " salesman（非 0 命中 5 键否则 []）+ refund_info（33 键或 {}）+ detail（23 键 + orderItem 66 键/null + s"
					+ "upplier_name + 单明细退款摘要条件键）+ order_info/app_info.order_info（122 键 parity 规范化）+ app_info（b"
					+ "uttons/progress_msg/status_msg/create_date）+ supplier_info（条件键：supplier_id≠0，operators 2"
					+ "5 列含 password）+ distributor_info（71 键或 {}）+ is_jushuitan。只读无副作用。",
			operationId = "h5app.wxapp.aftersales.info",
			parameters = {
				@Parameter(name = "aftersales_bn", in = ParameterIn.QUERY, required = true,
						description = "售后单号（必填；trim 原串匹配；无行/多行 → 422 没有售后信息）", example = "202601010001", schema = @Schema(type = "string")),
				@Parameter(name = "user_id", in = ParameterIn.QUERY,
						description = "会员 id（缺省 JWT user_id；严格 long；0 → 不按会员过滤）", example = "1001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=主表 35 键 + 附加键（refund_info 33 键/detail 元素 26 键/order_info 122 键/app_info 5 键/distributor_info 71 键/supplier_info 条件 25 键，逐层见 schema）。业务失败：data.status_code=422（矩阵拼接 / 没有售后信息）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontInfoSuccessEnvelopeDoc.class,
													AftersalesFrontInfoBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（空条件形态：salesman=[]、refund_info/order_info/distributor_info={}、detail=[]、无 supplier_info；满形态键集见各 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":\"202601010001\",\"order_i"
					+ "d\":\"202601010001\",\"company_id\":\"1\",\"user_id\":\"1001\",\"salesman_id\":\"0\",\"i"
					+ "tem_bn\":null,\"shop_id\":\"0\",\"distributor_id\":\"0\",\"supplier_id\":0,\"aftersales_"
					+ "type\":\"ONLY_REFUND\",\"aftersales_status\":0,\"progress\":0,\"refund_fee\":100,\"refun"
					+ "d_point\":0,\"reason\":\"不想要了\",\"description\":null,\"evidence_pic\":[],\"refuse_reason"
					+ "\":null,\"memo\":null,\"sendback_data\":[],\"sendconfirm_data\":[],\"third_data\":null,"
					+ "\"aftersales_address\":\"\",\"distributor_remark\":\"\",\"create_time\":1767225600,\"upd"
					+ "ate_time\":null,\"contact\":null,\"mobile\":null,\"merchant_id\":\"0\",\"is_partial_canc"
					+ "el\":false,\"return_type\":\"logistics\",\"return_distributor_id\":\"0\",\"self_delivery"
					+ "_operator_id\":\"0\",\"freight\":0,\"freight_type\":\"cash\",\"salesman\":[],\"refund_in"
					+ "fo\":{},\"detail\":[],\"order_info\":{},\"app_info\":{\"buttons\":[{\"type\":\"check\","
					+ "\"name\":\"处理售后\"},{\"type\":\"contact\",\"name\":\"联系客户\"}],\"progress_msg\":\"等待商家处理\""
					+ ",\"status_msg\":\"待处理\",\"order_info\":{},\"create_date\":\"2026-01-01 00:00:00\"},\"dis"
					+ "tributor_info\":{},\"is_jushuitan\":false}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "无行/多行/他会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有售后信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-matrix",
											summary = "必填矩阵缺失（嵌入 422，全角逗号拼接）",
											value = "{\"data\":{\"message\":\"售后单号必填，企业id必填，会员id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；controller mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/aftersales/info", name = "获取售后单详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAftersalesDetail(@Parameter(hidden = true) HttpServletRequest request) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		Map<String, Object> raw = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Map<String, Object> auth = mergeAuth(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("aftersales_bn", raw.get("aftersales_bn"));
		merged.put("company_id", auth.get("company_id"));
		Object u = raw.get("user_id");
		merged.put("user_id", u != null ? u : auth.get("user_id"));
		validateAftersalesDetailMatrix(merged);
		long companyId = parseLongStrictResource(merged.get("company_id"), "企业id必填");
		String aftersalesBnString = String.valueOf(merged.get("aftersales_bn")).trim();
		long userIdForScope = parseLongStrictResource(merged.get("user_id"), "会员id必填");
		Map<String, Object> data =
				aftersalesAdminDetailService.loadFullAftersalesForMember(
						companyId, aftersalesBnString, userIdForScope);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "售后消费者回寄",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）。**company_id 恒 JWT**（controller par"
					+ "seLongStrict → 嵌入 400 企业ID必填）。@FlexibleBody(required=false)：query/form 折叠 + body putAll；"
					+ "非法 JSON 不报错。**双分支**：aftersales_data 非 null List/数组 → 批量（空数组 → data=[]；元素标量售后单号否则 400；共享 "
					+ "corp_code/logi_no；user_id 取 body 否则 JWT）；否则单条（aftersales_bn 必填；**user_id 恒 JWT 覆盖**）。参数校"
					+ "验 BadRequest → **嵌入 400 全角逗号拼接**（售后单号必填/企业ID必填/用户ID必填/物流公司不能为空/物流单号不能为空,运单号不能小于6,运单号不能大于"
					+ "20）；**logi_no 实际 6..30（文案写 20 上限 30）**；loose-empty 0/0串/false 视空。守卫（422）：无行/多行 → 没有售后信息；"
					+ "ONLY_REFUND → 不需要回寄货品；progress≠1 → 您已提交回寄信息，请勿重复提交；主表更新 0 行 → 没有售后信息；明细 0 行 → 未查询到更新数据。副"
					+ "作用（每单独立事务）：主表/明细 progress=2 + sendback_data{corp_code,logi_no,receiver_address,receiver_"
					+ "mobile} + 过程日志；提交后重载详情聚合 → logi dispatch + 待确认通知 + 聚水潭/旺店通发布；**批量中途失败已执行单不回滚**。成功 data：单"
					+ "条 → 详情聚合（同 GET info 结构，见 AftersalesFrontInfoData）；批量 → 聚合数组；空批量 → []。",
			operationId = "h5app.wxapp.aftersales.sendback",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "单条 aftersales_bn 或批量 aftersales_data；corp_code/logi_no 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesFrontSendbackBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sendback-body",
															summary = "单条回寄",
															value = "{\"aftersales_bn\":202601010001,\"corp_code\":\"SF\",\"logi_no\":\"SF1234567890\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情聚合（单条）/聚合数组（批量）/[]（空批量），结构见 AftersalesFrontInfoData。失败：data.status_code=400（参数矩阵拼接，DINGO_400）或 422（没有售后信息 / 不需要回寄货品 / 您已提交回寄信息，请勿重复提交 / 售后单数据异常 / 未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontSendbackSuccessEnvelopeDoc.class,
													AftersalesFrontSendbackParam400EnvelopeDoc.class,
													AftersalesFrontSendbackBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "单条回寄成功（data=详情聚合；完整键集见 AftersalesFrontInfoData，本例为关键字段截选示意）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":\"202601010001\",\"progress\":2,\"sendback_data\":{\"corp_code\":\"SF\",\"logi_no\":\"SF1234567890\",\"receiver_address\":\"\",\"receiver_mobile\":\"\"}}}"),
									@ExampleObject(
											name = "success-batch-empty",
											summary = "空批量（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数矩阵（嵌入 400，全角逗号拼接）",
											value = "{\"data\":{\"message\":\"物流公司不能为空，物流单号不能为空,运单号不能小于6,运单号不能大于20\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "progress≠1 重复提交（嵌入 422）",
											value = "{\"data\":{\"message\":\"您已提交回寄信息，请勿重复提交\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-only-refund",
											summary = "仅退款单（嵌入 422）",
											value = "{\"data\":{\"message\":\"不需要回寄货品\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；service readAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/wxapp/aftersales/sendback",
			name = "售后消费者回寄",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> sendback(
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		HttpServletRequest request = attrs.getRequest();
		LinkedHashMap<String, Object> raw =
				new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			raw.putAll(body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(raw);
		Map<String, Object> auth = mergeAuth(request);
		merged.put("company_id", parseLongStrict(auth.get("company_id"), "企业ID必填"));
		return ResponseEntity.ok(ApiResult.ok(aftersalesFrontWxappSendbackService.sendback(request, merged)));
	}

	@Operation(
			summary = "售后关闭",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）。**company_id 恒取 JWT**（缺失/非数字 → BadR"
					+ "equestException → **嵌入 400 企业id必填**，DINGO_400；service 内同文案为 422）。@FlexibleBody(required="
					+ "false)：query/form 折叠 + body putAll；**仅 aftersales_bn/user_id 两键被取用**；非法 JSON 不报错 → null。"
					+ "aftersales_bn 必填严格 long（422 售后单号必填）；user_id 缺省 JWT（提供时覆盖；0 → 服务不按用户过滤）。矩阵校验（全角逗号拼接 422）："
					+ "售后单号必填/企业id必填/会员id必填。守卫：本租户+user_id 过滤无行 → 422 没有售后信息；status=4 → 422 售后已撤销， 不需要重复操作！；sta"
					+ "tus=3 → 422 售后已驳回， 不需要撤销！；status 5/1/2 → 422 售后单已被受理,不能撤销,请联系商家处理！。副作用（事务）：主表/明细 → after"
					+ "sales_status=4、progress=7、update_time=now + 退款单 refund_status=CANCEL（不存在 → 422 售后退款单不存在；"
					+ "任一更新 0 行 → 422 未查询到更新数据回滚）+ 订单剩余售后数量回补 + 订单过程日志（operator_type 取 claims 缺省 user）；提交后发布取消 "
					+ "Spring 事件/dispatch/Saas ERP/聚水潭同步 + 取消通知 job。成功 data=关闭后主表重查行恒 35 键（status=4、progress=7）"
					+ "。memo「消费者主动关闭售后」仅日志参数。",
			operationId = "h5app.wxapp.aftersales.close",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "aftersales_bn 必填；user_id 可选（缺省 JWT）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesFrontCloseBodyDoc.class),
											examples =
													@ExampleObject(
															name = "close-body",
															summary = "消费者主动关闭",
															value = "{\"aftersales_bn\":202601010001}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=关闭后主表行恒 35 键（status=4、progress=7）。业务失败：data.status_code=422（矩阵拼接 / 没有售后信息 / 状态守卫三文案 / 售后退款单不存在 / 未查询到更新数据）或 400（企业id必填，controller BadRequestException/DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontCloseSuccessEnvelopeDoc.class,
													AftersalesFrontCloseBizFailEnvelopeDoc.class,
													AftersalesFrontCloseCompany400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关闭成功（35 键主表行；status=4、progress=7）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aftersales_bn\":202601010001,\"order_id\":"
					+ "202601010001,\"company_id\":1,\"user_id\":1001,\"salesman_id\":0,\"item_bn\":null,\"shop"
					+ "_id\":0,\"distributor_id\":0,\"supplier_id\":0,\"aftersales_type\":\"ONLY_REFUND\",\"aft"
					+ "ersales_status\":4,\"progress\":7,\"refund_fee\":100,\"refund_point\":0,\"reason\":\"不想要"
					+ "了\",\"description\":null,\"evidence_pic\":null,\"refuse_reason\":null,\"memo\":null,\"se"
					+ "ndback_data\":null,\"sendconfirm_data\":null,\"third_data\":null,\"aftersales_address\":"
					+ "null,\"distributor_remark\":\"\",\"create_time\":1767225600,\"update_time\":1767229200,"
					+ "\"contact\":null,\"mobile\":null,\"merchant_id\":0,\"is_partial_cancel\":false,\"return_"
					+ "type\":\"logistics\",\"return_distributor_id\":0,\"self_delivery_operator_id\":0,\"freig"
					+ "ht\":0,\"freight_type\":\"cash\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "本租户+用户过滤无行（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有售后信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-already-closed",
											summary = "已撤销（嵌入 422；原文含空格）",
											value = "{\"data\":{\"message\":\"售后已撤销， 不需要重复操作！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-accepted",
											summary = "已受理不能撤销（嵌入 422）",
											value = "{\"data\":{\"message\":\"售后单已被受理,不能撤销,请联系商家处理！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 缺失/非数字（**嵌入 400**，DINGO_400）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；controller mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/aftersales/close", name = "售后关闭")
	public ResponseEntity<ApiResult<Map<String, Object>>> closeConfirm(
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		HttpServletRequest request = attrs.getRequest();
		Map<String, Object> raw = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			raw.putAll(body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		if (raw.containsKey("aftersales_bn")) {
			merged.put("aftersales_bn", raw.get("aftersales_bn"));
		}
		if (raw.containsKey("user_id")) {
			merged.put("user_id", raw.get("user_id"));
		}
		Map<String, Object> auth = mergeAuth(request);
		merged.put("company_id", parseLongStrict(auth.get("company_id"), "企业id必填"));
		merged.put("user_id", merged.containsKey("user_id") ? merged.get("user_id") : auth.get("user_id"));
		return ResponseEntity.ok(ApiResult.ok(aftersalesFrontWxappCloseService.closeConfirm(request, merged)));
	}

	private Map<String, Object> mergeAuth(HttpServletRequest request) {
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
		return auth;
	}

	private static long parseLongStrict(Object o, String absentMessage) {
		if (o == null) {
			throw new BadRequestException(absentMessage);
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(o).trim();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException(absentMessage);
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(absentMessage);
		}
	}

	private static void validateRefundAmountMatrix(LinkedHashMap<String, Object> merged) {
		List<String> segments = new ArrayList<>();
		if (isBlank(merged.get("order_id"))) {
			segments.add("订单号必传");
		}
		if (isBlank(merged.get("item_id"))) {
			segments.add("商品ID必传");
		}
		if (isBlank(merged.get("number"))) {
			segments.add("商品数量必传");
		}
		if (isBlank(merged.get("company_id"))) {
			segments.add("企业ID必填");
		}
		if (isBlank(merged.get("user_id"))) {
			segments.add("用户ID必填");
		}
		if (!segments.isEmpty()) {
			throw new ResourceException(trimEdgeFullWidthComma(String.join(String.valueOf(FW_COMMA), segments)));
		}
	}

	private static void validateAftersalesDetailMatrix(LinkedHashMap<String, Object> merged) {
		List<String> segments = new ArrayList<>();
		if (isBlank(merged.get("aftersales_bn"))) {
			segments.add("售后单号必填");
		}
		if (isBlank(merged.get("company_id"))) {
			segments.add("企业id必填");
		}
		if (isBlank(merged.get("user_id"))) {
			segments.add("会员id必填");
		}
		if (!segments.isEmpty()) {
			throw new ResourceException(trimEdgeFullWidthComma(String.join(String.valueOf(FW_COMMA), segments)));
		}
	}

	private static boolean isBlank(Object o) {
		return o == null || !StringUtils.hasText(String.valueOf(o).trim());
	}

	private static String trimEdgeFullWidthComma(String s) {
		if (s == null) {
			return "";
		}
		String r = s;
		while (r.startsWith(String.valueOf(FW_COMMA))) {
			r = r.substring(1);
		}
		while (r.endsWith(String.valueOf(FW_COMMA))) {
			r = r.substring(0, r.length() - 1);
		}
		return r;
	}

	private static long parseLongStrictResource(Object o, String absentMessage) {
		if (o == null) {
			throw new ResourceException(absentMessage);
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(o).trim();
		if (!StringUtils.hasText(s)) {
			throw new ResourceException(absentMessage);
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new ResourceException(absentMessage);
		}
	}

	@Operation(
			summary = "获取售后商品价格",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）；company_id/user_id 恒 JWT（缺失/非数字 → 4"
					+ "22 企业ID必填/用户ID必填）。query：order_id/item_id/number 必填（矩阵全角逗号拼接 422：订单号必传/商品ID必传/商品数量必传/企业ID"
					+ "必填/用户ID必填）；number 非整数 → 422 商品数量必传；order_id 非 long → 422 订单号必传。aftersales_bn 可选（提供且非空白 →"
					+ " 排除该售后单已申请数量〔编辑场景〕；非 long → 422 售后单号无效）。守卫：订单不存在 → 422 订单号为{id}的订单不存在；item_id（字符串 trim 匹"
					+ "配）无订单行 → 422 商品不存在；number>购买数 → 422 超过购买数量；number>剩余可申请数 → 422 超过申请数量。算法（分）：total_fee=0 "
					+ "回退 item_fee；number=购买数 → 全额；整除 → 单价×number；否则 floor 单价×number，number=剩余数 → total_fee−已退合"
					+ "计（尾差兜底）。成功 data 恒 1 键 {price}。只读无副作用。",
			operationId = "h5app.wxapp.aftersales.item.price",
			parameters = {
				@Parameter(name = "order_id", in = ParameterIn.QUERY, required = true,
						description = "订单号（必填 long；不存在 → 422 订单号为{id}的订单不存在）", example = "202601010001", schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = ParameterIn.QUERY, required = true,
						description = "货品 id（必填；字符串 trim 匹配订单行；无 → 422 商品不存在）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "number", in = ParameterIn.QUERY, required = true,
						description = "售后数量（必填整数；>购买数 → 超过购买数量；>剩余可申请数 → 超过申请数量）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "aftersales_bn", in = ParameterIn.QUERY,
						description = "售后单号（可选；编辑场景排除本单已申请数量；非 long → 422 售后单号无效）", example = "202601010001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={price}（分）。业务失败：data.status_code=422（矩阵拼接 / 订单・商品・数量守卫 / 售后单号无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontPriceSuccessEnvelopeDoc.class,
													AftersalesFrontPriceBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可退金额（分）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"price\":100}}"),
									@ExampleObject(
											name = "fail-matrix",
											summary = "必填矩阵缺失（嵌入 422，全角逗号拼接）",
											value = "{\"data\":{\"message\":\"订单号必传，商品ID必传，商品数量必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-notfound",
											summary = "订单不存在（嵌入 422，动态 id）",
											value = "{\"data\":{\"message\":\"订单号为202601010001的订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-quantity",
											summary = "超剩余可申请数量（嵌入 422）",
											value = "{\"data\":{\"message\":\"超过申请数量\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；controller mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/wxapp/aftersales/item/price",
			name = "获取售后商品价格",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRefundAmount(@Parameter(hidden = true) HttpServletRequest request) {
		ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attrs == null) {
			throw new ResourceException("请求上下文不可用");
		}
		Map<String, Object> raw = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Map<String, Object> auth = mergeAuth(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("order_id", raw.get("order_id"));
		merged.put("item_id", raw.get("item_id"));
		merged.put("number", raw.get("number"));
		merged.put("company_id", auth.get("company_id"));
		merged.put("user_id", auth.get("user_id"));
		validateRefundAmountMatrix(merged);
		long companyId = parseLongStrictResource(merged.get("company_id"), "企业ID必填");
		long userId = parseLongStrictResource(merged.get("user_id"), "用户ID必填");
		String orderId = String.valueOf(merged.get("order_id")).trim();
		String itemId = String.valueOf(merged.get("item_id")).trim();
		int aftersalesItemNum;
		try {
			aftersalesItemNum = Integer.parseInt(String.valueOf(merged.get("number")).trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("商品数量必传");
		}
		Object bnRaw = raw.get("aftersales_bn");
		int up =
				(bnRaw != null && StringUtils.hasText(String.valueOf(bnRaw).trim())) ? 1 : 0;
		String abnOpt = up == 1 ? String.valueOf(bnRaw).trim() : null;
		long price =
				aftersalesFrontRefundAmountService.getRefundAmount(
						companyId, userId, orderId, itemId, aftersalesItemNum, up, abnOpt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("price", price)));
	}

	@Operation(
			summary = "售后提醒内容获取",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）；**company_id 不校验格式**（null → Redis k"
					+ "ey 后缀空串）。无入参。Redis aftersalesRemind:{company_id}：无值/非法 JSON/空对象 → {intro:空串,is_open:fals"
					+ "e}；命中 → 存储 Map putAll 透传（固定键 intro/is_open + 保存时写入的 company_id 等动态键），intro 规范化字符串（null →"
					+ " 空串）、**is_open 仅存储值为字符串 true 才 true**（布尔 true 也归 false）。只读无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.aftersales.remind.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={intro,is_open}（+存储透传键）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontRemindSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中配置（intro/is_open + company_id 透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"intro\":\"支持7天无理由退货\",\"is_open\":true,\"company_id\":1}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（intro 空串、is_open=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"intro\":\"\",\"is_open\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；service mergeJwtCompanyId 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/aftersales/remind/detail", name = "售后提醒内容获取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRemind(@Parameter(hidden = true) HttpServletRequest request) {
		return ResponseEntity.ok(ApiResult.ok(aftersalesRemindService.getRemind(request, false)));
	}
}
