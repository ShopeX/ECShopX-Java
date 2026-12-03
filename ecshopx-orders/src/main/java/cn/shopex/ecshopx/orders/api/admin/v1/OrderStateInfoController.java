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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPayOrderInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPayOrderInfoBadFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPayOrderInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundOrderInfoBadFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundOrderInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.OrderStateInfoPayOrderInfoService;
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
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-支付/退款单状态", description = "支付单/退款单通道状态查询（orders state info）")
@RestController("ordersAdminV1OrderStateInfo")
@RequestMapping("/api/v1/order")
public class OrderStateInfoController {

	private final OrderStateInfoPayOrderInfoService orderStateInfoPayOrderInfoService;

	public OrderStateInfoController(OrderStateInfoPayOrderInfoService orderStateInfoPayOrderInfoService) {
		this.orderStateInfoPayOrderInfoService = orderStateInfoPayOrderInfoService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "支付单状态",
			operationId = "order.payorderinfo.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "path trade_id：null/空白/\"0\" → 嵌入 422「无单号!」；query pay_type **必填**（trim+lowercase；"
							+ "缺失/未知 → 嵌入 400「无此类型支付！」）。"
							+ "**data 五形态（ApiResult<Object>）**：① wxpay/wxpaypc/wxpayh5/wxpayjs/wxpayapp/wxpaypos → "
							+ "微信 V2 orderquery XML 顶层子元素**扁平字符串 Map**（trade 查无也用 stub 查询，distributor 取 trade 行〔查无 0〕）；"
							+ "② alipay/alipayh5/alipayapp/alipaypos/alipaymini/point/deposit/hfpay/offline_pay/pos → **恒 []**；"
							+ "③ adapay/bspay → 公司内 trade 查无 → 嵌入 400「交易ID不存在」；transaction_id 空 → []；"
							+ "否则通道查询 data 节点**JSON 字符串原样透传**；④ chinaums → 银联商务 /query 响应顶层键 Map（merOrderId=配置前缀+trade_id）；"
							+ "⑤ paypal → PayPal 原生 payment/order Map（任何失败 → {id,status:ERROR,error}，仍 code=200）。"
							+ "失败：微信配置缺失/查询失败 → 嵌入 400「不支持支付服务，请联系商家」/「支付失败」；"
							+ "adapay → 400「请检查adapay支付配置」/「AdaPay 查询失败」；bspay → 400「请先配置支付信息」/"
							+ "「缺少原交易信息，无法查询斗拱订单」/「斗拱查询失败」；chinaums → 400「请检查银联支付相关配置是否完成」/"
							+ "「交易缺少 transaction_id」/「银联商务订单查询签名失败/参数错误/无响应」。"
							+ "副作用：**无 DB 写**（只读 trade/aftersales_refund + 通道查询 HTTP/SDK）；GET 不触发 @ShopLog。"
							+ "@Activated(order.info.get，与订单详情共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 五形态（微信扁平 Map / [] / 通道 JSON 字符串 / 银联 Map / PayPal Map）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（无单号!）；"
								+ "400（无此类型支付！ / 不支持支付服务，请联系商家 / 支付失败 / 交易ID不存在 / 请检查adapay支付配置 / AdaPay 查询失败 /"
								+ " 请先配置支付信息 / 缺少原交易信息，无法查询斗拱订单 / 斗拱查询失败 / 请检查银联支付相关配置是否完成 /"
								+ " 交易缺少 transaction_id / 银联商务订单查询签名失败 / 银联商务订单查询参数错误 / 银联商务订单查询无响应）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersPayOrderInfoSuccessEnvelopeDoc.class,
													OrdersPayOrderInfoBadFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersPayOrderInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-wechat",
											summary = "微信通道（扁平字符串 Map，键随响应变化）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"return_code\":\"SUCCESS\",\"return_msg\":\"OK\","
															+ "\"result_code\":\"SUCCESS\",\"trade_state\":\"SUCCESS\",\"trade_state_desc\":\"支付成功\","
															+ "\"transaction_id\":\"4200001234202311010001\",\"out_trade_no\":\"1001\",\"total_fee\":\"9900\","
															+ "\"trade_type\":\"MICROPAY\",\"time_end\":\"20231101120000\"}}"),
									@ExampleObject(
											name = "success-empty-list",
											summary = "alipay*/point/deposit/hfpay/offline_pay/pos 或 adapay/bspay 无 transaction_id（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-adapay-string",
											summary = "adapay/bspay（data 为通道 JSON **字符串**）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":\"{\\\"id\\\":\\\"0021120231101\\\",\\\"status\\\":\\\"succeeded\\\",\\\"pay_amt\\\":\\\"99.00\\\"}\"}"),
									@ExampleObject(
											name = "success-paypal-error",
											summary = "PayPal 查询失败（仍 code=200，data 错误 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":\"1001\",\"status\":\"ERROR\",\"error\":\"PayPal 支付未配置\"}}"),
									@ExampleObject(
											name = "fail-noid",
											summary = "trade_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"无单号!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-paytype",
											summary = "pay_type 缺失/未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"无此类型支付！\",\"status_code\":400}}"),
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
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "service JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；通道 SDK 未包装运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "trade_id", required = true,
			description = "交易单号（null/空白/\"0\" → 嵌入 422「无单号!」；微信通道查无 trade 也可查询；adapay/bspay/chinaums 须公司内存在）",
			schema = @Schema(type = "string"), example = "1001")
	@Parameter(in = ParameterIn.QUERY, name = "pay_type", required = true,
			description = "支付通道（**必填**，trim+lowercase）：wxpay/wxpaypc/wxpayh5/wxpayjs/wxpayapp/wxpaypos（微信查询）/ "
					+ "alipay/alipayh5/alipayapp/alipaypos/alipaymini/point/deposit/hfpay/offline_pay/pos（恒 []）/ adapay/bspay/chinaums/paypal；"
					+ "缺失/未知 → 嵌入 400「无此类型支付！」",
			schema = @Schema(type = "string"), example = "wxpaypos")
	@Activated(routeAlias = "order.info.get")
	@GetMapping(value = "/payorderinfo/{trade_id}", name = "支付单状态", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getPayOrderInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("trade_id") String tradeId,
			@Parameter(hidden = true) @RequestParam(value = "pay_type", required = false) String payType) {
		return ApiResult.ok(orderStateInfoPayOrderInfoService.getPayOrderInfo(request, tradeId, payType));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "退款单状态",
			operationId = "order.refundorderinfo.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "path refund_bn：null/空白/trim 后 \"0\" → 嵌入 422「无单号!」；query pay_type **必填**（trim+lowercase；"
							+ "**缺失/未知 → BadRequest 嵌入 500「无此类型支付！」**，与支付单状态端点的 400 不同）。"
							+ "**data 五形态（ApiResult<Object>）**：① wxpay 系 → 微信 V2 **refundquery** XML 顶层扁平字符串 Map"
							+ "（distributor 取 aftersales_refund 首行〔**跨公司查询**，仅用于配置定位〕，查无 0）；"
							+ "② alipay 系/point/deposit/hfpay/offline_pay/pos → **恒 []**；③ **adapay/bspay 也恒 []**（与支付单状态不同）；"
							+ "④ chinaums → 公司内退款单查无 → 嵌入 400「退款单不存在」、refund_id 空 → 400「退款缺少 refund_id」，"
							+ "否则银联商务退款查询响应顶层键 Map；⑤ paypal → refund_id 空 → {id,status:ERROR,error:缺少 refund_id，无法查询 PayPal 退款}；"
							+ "否则 v2 refunds 原生 Map（任何失败 → ERROR 3 键，仍 code=200）。"
							+ "失败：微信配置缺失 → 嵌入 400「不支持支付服务，请联系商家」、查询失败 → 400「支付失败」；"
							+ "chinaums → 400「请检查银联支付相关配置是否完成」/「银联商务退款查询签名失败」等。"
							+ "副作用：**无 DB 写**（只读 aftersales_refund + 通道查询 HTTP/SDK）；GET 不触发 @ShopLog。"
							+ "@Activated(order.info.get，与订单详情/支付单状态共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 五形态（微信 refundquery 扁平 Map / [] / 银联 Map / PayPal Map）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（无单号!）；"
								+ "**500（无此类型支付！，pay_type 缺失/未知的 BadRequest 嵌入码）**；"
								+ "400（不支持支付服务，请联系商家 / 支付失败 / 退款单不存在 / 退款缺少 refund_id /"
								+ " 请检查银联支付相关配置是否完成 / 银联商务退款查询签名失败〔及参数错误/无响应〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRefundOrderInfoSuccessEnvelopeDoc.class,
													OrdersRefundOrderInfoBadFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersPayOrderInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-wechat",
											summary = "微信通道（refundquery 扁平字符串 Map）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"return_code\":\"SUCCESS\",\"result_code\":\"SUCCESS\","
															+ "\"transaction_id\":\"4200001234202311010001\",\"out_trade_no\":\"1001\",\"total_fee\":\"9900\","
															+ "\"refund_fee\":\"9900\",\"refund_count\":\"1\",\"out_refund_no_0\":\"20231101000101\","
															+ "\"refund_id_0\":\"50000000382019052709732678859\",\"refund_status_0\":\"SUCCESS\",\"refund_fee_0\":\"9900\"}}"),
									@ExampleObject(
											name = "success-empty-list",
											summary = "alipay 系/point/deposit/hfpay/offline_pay/pos/adapay/bspay（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-paypal-missing-rid",
											summary = "PayPal 缺 refund_id（仍 code=200，ERROR 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":\"20231101000101\",\"status\":\"ERROR\","
															+ "\"error\":\"缺少 refund_id，无法查询 PayPal 退款\"}}"),
									@ExampleObject(
											name = "fail-noid",
											summary = "refund_bn 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"无单号!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-paytype-500",
											summary = "pay_type 缺失/未知（BadRequest **嵌入 500**）",
											value = "{\"data\":{\"message\":\"无此类型支付！\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-chinaums",
											summary = "银联退款单查无（嵌入 400）",
											value = "{\"data\":{\"message\":\"退款单不存在\",\"status_code\":400}}"),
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
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "service JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；通道 SDK 未包装运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "refund_bn", required = true,
			description = "退款单号（null/空白/trim 后 \"0\" → 嵌入 422「无单号!」；微信通道查无退款行也可查询；chinaums 须公司内存在且 refund_id 非空）",
			schema = @Schema(type = "string"), example = "20231101000101")
	@Parameter(in = ParameterIn.QUERY, name = "pay_type", required = true,
			description = "支付通道（**必填**，trim+lowercase）：wxpay/wxpaypc/wxpayh5/wxpayjs/wxpayapp/wxpaypos（微信 refundquery）/ "
					+ "alipay/alipayh5/alipayapp/alipaypos/alipaymini/point/deposit/hfpay/offline_pay/pos/adapay/bspay（恒 []）/ chinaums/paypal；"
					+ "**缺失/未知 → BadRequest 嵌入 500「无此类型支付！」**",
			schema = @Schema(type = "string"), example = "wxpaypos")
	@Activated(routeAlias = "order.info.get")
	@GetMapping(value = "/refundorderinfo/{refund_bn}", name = "退款单状态", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getRefundOrderInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("refund_bn") String refundBn,
			@Parameter(hidden = true) @RequestParam(value = "pay_type", required = false) String payType) {
		return ApiResult.ok(orderStateInfoPayOrderInfoService.getRefundOrderInfo(request, refundBn, payType));
	}
}
