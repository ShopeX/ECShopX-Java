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

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentConfigBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentConfigParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentQueryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentQueryBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentQueryParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentQuerySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentRechargeEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPaymentSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappPaymentService;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-支付", description = "H5/wxapp 发起支付、支付参数、支付结果查询与预存款支付")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("ordersFrontV1WxappPayment")
@RequestMapping("/api/v1/h5app/wxapp")
public class WxappPaymentController {

	private static final Logger log = LoggerFactory.getLogger(WxappPaymentController.class);

	private final WxappPaymentService wxappPaymentService;
	private final ObjectMapper objectMapper;

	public WxappPaymentController(WxappPaymentService wxappPaymentService, ObjectMapper objectMapper) {
		this.wxappPaymentService = wxappPaymentService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取支付参数",
			description =
					"鉴权面 front：方法级 @FrontAuth（覆盖类级 FrontNoAuth；分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；claims 属性全缺/company_id≤0 → 真实 401 固定文案。无 body（GET query）。"
							+ "**双分支**：order_id 非空白非 \"0\" → 订单分支（assoc 查无 → 422 当前订单不存在；状态非 NOTPAY/PART_PAYMENT → 422 当前订单不需要支付）；"
							+ "否则消费支付分支（poiid+shop_id 必填 → 400 请选择消费门店；total_fee>0 → 400 请输入正确的消费金额；isDiscount=true 会员折扣）。"
							+ "pay_type 仅 wxpay/hfpay/deposit（→ 400 请选择支付方式）；open_id/wxapp_appid claims 别名回退 + 会员微信关联回查，"
							+ "仍缺 → 400 缺少会员open_id或者小程序appid参数；distributor_id truthy 校验店铺有效（→ 422 您所选的店铺已关闭）并解析快诊门店。"
							+ "**副作用**：deposit 预存款扣减/交易创建；wxpay/hfpay 第三方统一下单；本入口不回写订单 pay_type。"
							+ "data=通道支付参数（OrdersPaymentData 并集；wxpay/hfpay JSAPI 键 + trade_info 3 键；deposit pay_status=true；**无 order_info 覆写**）。",
			operationId = "h5app.wxapp.payment.config",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号（可选；非空白非 \"0\" → 订单分支；否则消费支付分支需 poiid/shop_id/total_fee）",
						schema = @Schema(type = "string"), example = "202612070001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_type", required = true,
						description = "支付通道（**必填**；仅 wxpay/hfpay/deposit，lowercase；其余 → 嵌入 400 请选择支付方式）",
						schema = @Schema(type = "string", allowableValues = {"wxpay", "hfpay", "deposit"}), example = "wxpay"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "member_card_code", required = false,
						description = "会员卡号（可选；优先于 user_card_code 覆写 auth.user_card_code）",
						schema = @Schema(type = "string"), example = ""),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_card_code", required = false,
						description = "用户卡号（可选；member_card_code 空白时读取）",
						schema = @Schema(type = "string"), example = ""),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "poiid", required = false,
						description = "消费门店 poi（**消费支付分支必填**；空白 → 400 请选择消费门店）",
						schema = @Schema(type = "string"), example = "POI001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shop_id", required = false,
						description = "门店 ID（**消费支付分支必填**；空白 → 400 请选择消费门店；distributor 快诊门店可覆写）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "total_fee", required = false,
						description = "消费金额（分；**消费支付分支必填 >0**；≤0/非数字 → 400 请输入正确的消费金额）",
						schema = @Schema(type = "string"), example = "9900"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID（可选；truthy → 校验 is_valid=true，查无 → 422 您所选的店铺已关闭；快诊门店 ID 覆写 shop_id）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "coupon_code", required = false,
						description = "优惠券码（可选；透传 coupon_code）", schema = @Schema(type = "string"), example = ""),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "return_url", required = false,
						description = "支付完成回跳地址（可选；透传）", schema = @Schema(type = "string"), example = "https://m.example.com/pay/result"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "body", required = false,
						description = "消费支付描述（可选；**仅消费支付分支**；detail 空白时回退本值）", schema = @Schema(type = "string"), example = "门店消费"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "detail", required = false,
						description = "消费支付详情（可选；仅消费支付分支；空白回退 body）", schema = @Schema(type = "string"), example = ""),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "client_ip", required = false,
						description = "客户端 IP（可选；空白回退 spbill_create_ip）", schema = @Schema(type = "string"), example = "1.2.3.4"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "spbill_create_ip", required = false,
						description = "客户端 IP 回退键（可选）", schema = @Schema(type = "string"), example = "1.2.3.4")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=通道支付参数（wxpay/hfpay JSAPI + trade_info；deposit pay_status=true）。"
								+ "失败同 200：**嵌入 400**（门店/金额/open_id/支付方式）或嵌入 422（订单/店铺/通道系列）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontPaymentConfigSuccessEnvelopeDoc.class,
									OrdersFrontPaymentConfigParam400EnvelopeDoc.class,
									OrdersFrontPaymentConfigBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-wxpay",
											summary = "wxpay JSAPI 拉起",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"wxpay\",\"appId\":\"wx1234567890\","
															+ "\"timeStamp\":\"1765123200\",\"nonceStr\":\"5K8264ILTKCH16CQ2502SI8ZNMTM67VS\","
															+ "\"package\":\"prepay_id=wx201410272009395522657a690389285100\",\"signType\":\"MD5\","
															+ "\"paySign\":\"C380BEC2BFD727A4B6845133519F3AD6\","
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"202612070001T1\",\"trade_source_type\":\"normal_normal\"}}}"),
									@ExampleObject(
											name = "success-deposit",
											summary = "deposit 本地完结",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"deposit\",\"pay_status\":true,"
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"202612070001T1\",\"trade_source_type\":\"normal_normal\"}}}"),
									@ExampleObject(
											name = "fail-paytype",
											summary = "支付方式非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"请选择支付方式\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-order",
											summary = "订单状态不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前订单不需要支付\",\"status_code\":422}}")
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
								schema = @Schema(implementation = cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc.class),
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
	@GetMapping(value = "/payment/config", name = "获取支付参数")
	public ResponseEntity<ApiResult<Map<String, Object>>> doPayment(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> query = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Map<String, Object> result = wxappPaymentService.doPayment(request, query);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "预存款支付",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**占位端点**：方法体恒返回 HTTP 200 **空 body**（ResponseEntity<Void>.ok().build()），"
							+ "无入参读取、无业务逻辑、无副作用；预存款实际扣减在 /payment 的 deposit 通道内完成。",
			operationId = "h5app.wxapp.payment_deposit")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空 body**（无 JSON 信封）。",
				content = @Content),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
								schema = @Schema(implementation = cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}")))
	})
	@FrontAuth
	@PostMapping(value = "/payment_deposit", name = "预存款支付")
	public ResponseEntity<Void> depositPayment() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "发起支付",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认；本方法无 @FrontAuth）。可选 Authorization Bearer JWT；"
							+ "company_id 三级回退：claims → H5_COMPANY_ID 属性（匿名链 appid/authorizer-appid/固定租户/query company_id/Origin）→ "
							+ "**merged.company_id**，全缺 → 真实 401 Dingo 401001 固定文案（「无权访问该API,非法访问！」不透出）；禁用 JWT → 401002。"
							+ "user_id 缺省 0（**不强制登录**；deposit 需 claims.user_card_code、alipaymini 需 claims.alipay_user_id）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；三 mediaType 等价。"
							+ "order_id 必填（null/空白/\"0\"/非 Long → **嵌入 400** 订单号不存在）；**前两位大写 CZ → 充值分支**"
							+ "（deposit_trade，仅 wxpay 系，data 加 order_type=recharge + trade_info 2 键）。"
							+ "pay_type 与 auth_code 至少其一（缺 → 400 支付方式必填；缺省 wxpayh5；条码前缀强制 wxpaypos/alipaypos）；"
							+ "adapay 需 pay_channel。订单校验：assoc 查无/状态非 NOTPAY、PART_PAYMENT → 400 当前订单不需要支付；"
							+ "supplier_order → 400 暂不支持该订单类型的支付；类型不支持 → 400 无此类型订单！；处方门禁 → 嵌入 422 系列。"
							+ "total_fee=0 且 point>0 强制 point。**副作用**：UPDATE normal_orders.pay_type/pay_channel；"
							+ "doPayment 交易创建/积分/预存款扣减/第三方统一下单（通道形态并集见 OrdersPaymentData）。"
							+ "data=通道支付参数 + order_id/team_id/order_info（153 键；**items 拆出 logistics_items**）+ 条件 auth_code。",
			operationId = "h5app.wxapp.payment",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "发起支付入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontPaymentBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "order",
													summary = "订单支付",
													value = "{\"order_id\":\"202612070001\",\"pay_type\":\"wxpayjs\",\"return_url\":\"https://m.example.com/pay/result\"}"),
											@ExampleObject(
													name = "recharge",
													summary = "CZ 充值分支",
													value = "{\"order_id\":\"CZ202612070001\",\"pay_type\":\"wxpay\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontPaymentBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontPaymentBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=通道支付参数并集（订单分支含 order_info/logistics_items；CZ 分支 order_type=recharge）。"
								+ "失败同 200：**嵌入 400**（订单号/支付方式/订单状态/通道系列）或嵌入 422（处方/积分/交易单/配置系列）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontPaymentSuccessEnvelopeDoc.class,
									OrdersFrontPaymentRechargeEnvelopeDoc.class,
									OrdersFrontPaymentParam400EnvelopeDoc.class,
									OrdersFrontPaymentBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-jsapi",
											summary = "微信 JSAPI 拉起（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"wxpayjs\",\"appId\":\"wx1234567890\","
															+ "\"timeStamp\":\"1765123200\",\"nonceStr\":\"5K8264ILTKCH16CQ2502SI8ZNMTM67VS\","
															+ "\"package\":\"prepay_id=wx201410272009395522657a690389285100\",\"signType\":\"MD5\","
															+ "\"paySign\":\"C380BEC2BFD727A4B6845133519F3AD6\","
															+ "\"trade_info\":{\"order_id\":\"202612070001\",\"trade_id\":\"202612070001T1\",\"trade_source_type\":\"normal_normal\"},"
															+ "\"order_id\":\"202612070001\",\"team_id\":null,"
															+ "\"order_info\":{\"order_id\":\"202612070001\",\"total_fee\":20500,\"pay_type\":\"wxpayjs\","
															+ "\"items\":[],\"logistics_items\":[]}}}"),
									@ExampleObject(
											name = "success-recharge",
											summary = "CZ 充值（JSAPI 形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"appId\":\"wx1234567890\",\"timeStamp\":\"1765123200\","
															+ "\"nonceStr\":\"5K8264ILTKCH16CQ2502SI8ZNMTM67VS\",\"package\":\"prepay_id=wx201410272009395522657a690389285100\","
															+ "\"signType\":\"MD5\",\"paySign\":\"C380BEC2BFD727A4B6845133519F3AD6\","
															+ "\"trade_info\":{\"order_id\":\"CZ202612070001\",\"trade_id\":\"CZ202612070001\"},\"order_type\":\"recharge\"}}"),
									@ExampleObject(
											name = "fail-paytype",
											summary = "支付方式缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"支付方式必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-prescription",
											summary = "处方门禁（嵌入 422）",
											value = "{\"data\":{\"message\":\"处方药商品请先开方\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 三级回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@PostMapping(
			value = "/payment",
			name = "发起支付",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> payment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		LinkedHashMap<String, Object> auth = resolveH5Auth(request, merged);

		try {
			String json = objectMapper.writeValueAsString(merged);
			log.info("payment params: {}", json);
		} catch (JsonProcessingException e) {
			log.warn("payment params serialization: {}", e.toString());
		}

		Map<String, Object> payResult = wxappPaymentService.payment(request, merged, auth);
		splitLogisticsItems(payResult);

		try {
			String outJson = objectMapper.writeValueAsString(payResult);
			log.info("payment payResult: {}", outJson);
		} catch (JsonProcessingException e) {
			log.warn("payment payResult serialization: {}", e.toString());
		}

		return ResponseEntity.ok(ApiResult.ok(payResult));
	}

	private LinkedHashMap<String, Object> resolveH5Auth(HttpServletRequest request, Map<String, Object> merged) {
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
			companyId = parsePositiveLongOrZero(merged.get("company_id"));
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
		return authMap;
	}

	@SuppressWarnings("unchecked")
	private static void splitLogisticsItems(Map<String, Object> payResult) {
		Object oi = payResult.get("order_info");
		if (!(oi instanceof Map<?, ?>)) {
			return;
		}
		Map<String, Object> orderInfo = (Map<String, Object>) oi;
		Object itemsRaw = orderInfo.get("items");
		if (!(itemsRaw instanceof List<?> items)) {
			return;
		}
		List<Map<String, Object>> logistics = new ArrayList<>();
		List<Map<String, Object>> normal = new ArrayList<>();
		for (Object el : items) {
			if (!(el instanceof Map<?, ?> im)) {
				continue;
			}
			Map<String, Object> item = (Map<String, Object>) im;
			if (isLogisticsItem(item)) {
				logistics.add(item);
			} else {
				normal.add(item);
			}
		}
		orderInfo.put("items", normal);
		orderInfo.put("logistics_items", logistics);
		payResult.put("order_info", orderInfo);
	}

	private static boolean isLogisticsItem(Map<String, Object> item) {
		Object flag = item.get("is_logistics");
		if (Boolean.TRUE.equals(flag)) {
			return true;
		}
		return flag instanceof Number n && n.intValue() == 1;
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

	@Operation(
			summary = "支付结果查询",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认；本方法无 @FrontAuth、无 claims 读取）。"
							+ "FrontNoAuth 拦截器匿名公司解析失败 → 真实 401 Dingo 401001；禁用 JWT → 401002。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；三 mediaType 等价。"
							+ "trade_id 必填（缺失/宽松 falsy → **嵌入 400** 支付单不存在；trade 查无同文案）。"
							+ "**三种 data 形态**：trade 已 SUCCESS → 2 键 {status,msg}（不查渠道）；"
							+ "渠道查询（wxpay 系/alipay 系/doumen_intl）→ {status,msg,pay_type,trade_id}+条件 transaction_id"
							+ "（USERPAYING 支付中；offline_pay/paypal 恒 FAIL）；其余通道 → 400 支付失败。"
							+ "**副作用**：渠道 SUCCESS 时 finalizeTradeSuccessAfterChannelQuery（trade 置 SUCCESS + 交易完成后续管线）；否则只读。",
			operationId = "h5app.wxapp.payment.query",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "支付结果查询入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontPaymentQueryBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"trade_id\":\"202612070001T1\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontPaymentQueryBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontPaymentQueryBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data：已 SUCCESS 2 键 / 渠道 4-5 键（USERPAYING/FAIL 见字段说明）。"
								+ "失败同 200：**嵌入 400**（支付单不存在/支付失败）或嵌入 422 支付失败（渠道返回失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontPaymentQuerySuccessEnvelopeDoc.class,
									OrdersFrontPaymentQueryParam400EnvelopeDoc.class,
									OrdersFrontPaymentQueryBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-done",
											summary = "trade 已 SUCCESS（2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"SUCCESS\",\"msg\":\"支付成功\"}}"),
									@ExampleObject(
											name = "success-channel",
											summary = "渠道查询成功（5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"wxpayjs\",\"trade_id\":\"202612070001T1\","
															+ "\"status\":\"SUCCESS\",\"msg\":\"支付成功\",\"transaction_id\":\"4200001234202311010001\"}}"),
									@ExampleObject(
											name = "success-paying",
											summary = "微信支付中（USERPAYING）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"wxpaypos\",\"trade_id\":\"202612070001T1\","
															+ "\"status\":\"USERPAYING\",\"msg\":\"支付处理中\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "支付单查无（嵌入 400）",
											value = "{\"data\":{\"message\":\"支付单不存在\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-channel",
											summary = "渠道返回失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"支付失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@PostMapping(
			value = "/payment/query",
			name = "支付结果查询",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> query(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		if (merged.containsKey("trade_id") && isFalsyTradeId(merged.get("trade_id"))) {
			throw new BadRequestException("支付单号不存在", 400);
		}
		String tradeId;
		if (!merged.containsKey("trade_id")) {
			tradeId = null;
		} else {
			tradeId = stringifyTradeIdForQuery(merged.get("trade_id"));
		}
		Map<String, Object> data = wxappPaymentService.query(tradeId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean isFalsyTradeId(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof Boolean b) {
			return !b;
		}
		if (v instanceof Number n) {
			return n.longValue() == 0L;
		}
		if (v instanceof CharSequence cs) {
			if (!StringUtils.hasText(cs.toString())) {
				return true;
			}
			String t = cs.toString().trim();
			return !StringUtils.hasText(t) || "0".equals(t);
		}
		if (v instanceof java.util.Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		return false;
	}

	private static String stringifyTradeIdForQuery(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return Long.toString(n.longValue());
		}
		String s = String.valueOf(raw).trim();
		if (s.isEmpty()) {
			return null;
		}
		return s;
	}
}
