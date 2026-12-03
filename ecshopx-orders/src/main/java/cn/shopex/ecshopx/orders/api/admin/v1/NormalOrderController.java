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
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCheckoutActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCheckoutBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCheckoutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminCheckoutService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminCreateUserOrderService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminPaymentQueryService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "管理端-代客订单", description = "店务代客下单流程（购物车结算/代客下单/支付）；admin JWT（@AdminAuth + DualJwtSupport POS/Operator 双 JWT）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@RestController("ordersAdminV1NormalOrder")
@RequestMapping("/api/v1")
public class NormalOrderController {

	private final NormalOrderAdminCreateUserOrderService normalOrderAdminCreateUserOrderService;
	private final NormalOrderAdminCheckoutService normalOrderAdminCheckoutService;
	private final NormalOrderAdminPaymentService normalOrderAdminPaymentService;
	private final NormalOrderAdminPaymentQueryService normalOrderAdminPaymentQueryService;

	public NormalOrderController(
			NormalOrderAdminCreateUserOrderService normalOrderAdminCreateUserOrderService,
			NormalOrderAdminCheckoutService normalOrderAdminCheckoutService,
			NormalOrderAdminPaymentService normalOrderAdminPaymentService,
			NormalOrderAdminPaymentQueryService normalOrderAdminPaymentQueryService) {
		this.normalOrderAdminCreateUserOrderService = normalOrderAdminCreateUserOrderService;
		this.normalOrderAdminCheckoutService = normalOrderAdminCheckoutService;
		this.normalOrderAdminPaymentService = normalOrderAdminPaymentService;
		this.normalOrderAdminPaymentQueryService = normalOrderAdminPaymentQueryService;
	}

	@Operation(
			summary = "购物车结算",
			operationId = "order.checkout",
			description =
					"admin JWT（@AdminAuth 拦截器 + DualJwtSupport：POS JWT 优先，company_id/经手操作员 ID 缺失 → 包装 401）。"
							+ "入参双通道：query/form 全量合并 + JSON body 覆盖（**body 优先**）；仅 OrdersCheckoutBody 所列键生效。"
							+ "**items 不从请求读取**——从操作员购物车（is_checked 且 num>0）重建；购物车为空 → 嵌入 422「购物车为空」。"
							+ "iscrossborder/identity_id/chat_id/self_delivery_time/isShopScreen/pay_channel 不被 paramBuilder 复制 → 恒缺省（跨境分支不可达）。"
							+ "**只读预览，不落库**：order_id 仅预生成，无 INSERT/UPDATE；副作用为 Redis/营销/库存/会员积分查询。"
							+ "编排：paramBuilder → order_type 断言（normal_shopadmin）→ needParams → 购物车重建 → itemCheck（≤100 种/≤10 供应商）→ "
							+ "distributorCheck → format（促销合并/优惠券自动最优/定向人群专属优惠）→ 积分抵扣（point_use>0 或 pay_type=point 时提前执行）→ "
							+ "markdown 改价（键存在时）→ enrichment（订单元信息/币种/积分规则/积分抵扣/SKU 合并/行富化/汇总）。"
							+ "失败语义：类级 @DingoResponse(badRequest=DINGO_422) → ResourceException/BadRequestException 均 HTTP 200 嵌入 422 "
							+ "{data:{message,status_code:422}}；unauthorized=true → 方法内 UnauthorizedException 包装 401（401001，原文案不透出）；"
							+ "@Activated(order.checkout) 失败 → HTTP 200 {data:{message,status_code:500,code}}。无真实 400/422。",
			requestBody =
					@RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCheckoutBodyDoc.class),
											examples =
													@ExampleObject(
															name = "checkout-body",
															summary = "会员结算 + 整单改价（body 优先于同名 query）",
															value =
																	"{\"user_id\":1,\"cart_type\":\"cart\",\"pay_type\":\"pos\",\"not_use_coupon\":0,"
																			+ "\"coupon_discount\":\"0\",\"point_use\":\"0\",\"remark\":\"\",\"distributor_id\":0,"
																			+ "\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\","
																			+ "\"markdown\":{\"down_type\":\"total\",\"total_fee\":9900}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"三形态：① 成功标准 ApiResult（data=订单预览 od，79 固定键 + 20 条件键；金额分；"
								+ "order_id/company_id/operator_id/total_fee 为 String，item_fee/market_fee/cost_fee 为 int；"
								+ "移除键 order_type_slug/promotion/items_promotion/max_point_ziti）；"
								+ "② 业务失败 Dingo 嵌入 422（badRequest=DINGO_422；购物车/商品/店铺/积分/改价校验文案，见 examples）；"
								+ "③ @Activated 激活/菜单权限失败（status_code=500 + code 400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCheckoutSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCheckoutActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结算成功（cart/pos/ziti 缺省路径，积分抵扣关闭）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"company_id\":\"1\",\"user_id\":1,\"mobile\":\"13800000000\",\"distributor_id\":0,"
															+ "\"shop_id\":0,\"receipt_type\":\"ziti\",\"order_type\":\"normal\",\"order_class\":\"shopadmin\","
															+ "\"is_online_order\":false,\"uses_platform_item_stock\":0,\"order_source\":\"shop_offline\","
															+ "\"pay_type\":\"pos\",\"operator_id\":\"1\",\"salesman_id\":0,\"freight_fee\":0,\"point_fee\":0,"
															+ "\"point_use\":\"0\",\"remark\":\"\",\"authorizer_appid\":\"\",\"wxa_appid\":\"\",\"discount_info\":{},"
															+ "\"discount_fee\":0,\"member_discount\":0,\"goods_discount\":0,\"order_holder\":\"self\","
															+ "\"items\":[{\"item_id\":\"1\",\"num\":\"1\",\"company_id\":\"1\",\"user_id\":1,\"distributor_id\":0,"
															+ "\"shop_id\":0,\"price\":9900,\"item_name\":\"示例商品\",\"goods_id\":\"1\",\"item_bn\":\"BN001\","
															+ "\"goods_bn\":\"GBN001\",\"item_unit\":\"个\",\"weight\":0,\"volume\":0,"
															+ "\"pic\":\"https://example.com/item.jpg\",\"cost_price\":\"5000\",\"market_price\":\"9900\","
															+ "\"activity_id\":0,\"activity_type\":\"normal\",\"discount_info\":[],\"total_fee\":9900,"
															+ "\"item_fee\":9900,\"discount_fee\":0,\"order_item_type\":\"normal\","
															+ "\"order_id\":\"202311010001\",\"fee_rate\":1.0,\"fee_type\":\"CNY\",\"fee_symbol\":\"￥\","
															+ "\"mobile\":\"13800000000\",\"sale_price\":\"9900\",\"commission_fee\":\"0\",\"rebate\":0,"
															+ "\"total_rebate\":0,\"cost_fee\":5000,\"item_point\":0,\"point\":0,\"is_logistics\":false,"
															+ "\"item_spec_desc\":\"\",\"default_item_id\":\"1\",\"type\":\"0\",\"crossborder_tax_rate\":\"\","
															+ "\"taxstrategy_id\":\"0\",\"taxation_num\":\"0\",\"origincountry_id\":\"0\",\"is_profit\":\"0\","
															+ "\"is_epidemic\":\"0\",\"supplier_id\":\"0\",\"aftersales_end_date\":0,\"tax_rate\":\"0\","
															+ "\"is_medicine\":\"0\",\"is_prescription\":\"0\"}],"
															+ "\"item_fee\":9900,\"total_fee\":\"9900\",\"market_fee\":9900,\"title\":\"示例商品\","
															+ "\"order_id\":\"202311010001\",\"order_status\":\"NOTPAY\",\"auto_cancel_time\":1700000900,"
															+ "\"store_name\":\"\",\"is_distribution\":false,\"operator_desc\":\"\",\"promoter_user_id\":0,"
															+ "\"promoter_shop_id\":0,\"sale_salesman_distributor_id\":0,\"bind_salesman_id\":0,"
															+ "\"bind_salesman_distributor_id\":0,\"chat_id\":0,\"third_params\":[],\"get_point_type\":1,"
															+ "\"is_profitsharing\":1,\"profitsharing_rate\":\"\",\"pack\":\"\",\"freight_type\":\"cash\","
															+ "\"self_delivery_time\":0,\"salespersonInfo\":{\"user_id\":\"\",\"name\":\"\",\"mobile\":\"\"},"
															+ "\"invoice_status\":\"\",\"is_logistics\":false,\"item_point\":0,\"point\":0,\"commission_fee\":0,"
															+ "\"total_rebate\":0,\"supplier_freight_fee\":[],\"is_shopscreen\":0,\"source_id\":0,\"monitor_id\":0,"
															+ "\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\",\"pay_channel\":null,"
															+ "\"app_pay_type\":\"07\",\"merchant_id\":\"0\",\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\","
															+ "\"point_rule\":{\"name\":\"积分\",\"isOpenMemberPoint\":\"true\",\"gain_point\":\"1\","
															+ "\"gain_limit\":\"1\",\"gain_time\":\"0\",\"isOpenDeductPoint\":\"false\","
															+ "\"deduct_proportion_limit\":\"100\",\"deduct_point\":\"100\",\"access\":\"order\","
															+ "\"rule_desc\":\"\",\"point_pay_first\":\"0\",\"can_deduct_freight\":\"0\","
															+ "\"include_freight\":\"true\",\"popularize_commission_type\":\"money\"},"
															+ "\"user_point\":100,\"totalItemNum\":1,\"cost_fee\":5000,\"item_fee_new\":9900,"
															+ "\"source_from\":\"dianwu\",\"promotion_discount\":0,"
															+ "\"deduct_point_rule\":{\"deduct_proportion_limit\":0,\"deduct_point\":0,\"full_amount\":false},"
															+ "\"max_point\":0,\"limit_point\":0,\"is_open_deduct_point\":false,"
															+ "\"ziti_code\":\"123456\",\"ziti_status\":\"PENDING\"}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "操作员购物车无勾选行（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "user_id>0 会员查无 / 游客使用积分（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-limit",
											summary = "商品种类超 100（嵌入 422）",
											value = "{\"data\":{\"message\":\"单次购买商品种类不能超过100种\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "店铺四态不可买（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺不存在或已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-point-closed",
											summary = "积分抵扣未开启却使用积分（嵌入 422，文案含积分名）",
											value = "{\"data\":{\"message\":\"积分抵扣未开启\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-markdown",
											summary = "改价金额超原价（嵌入 422）",
											value = "{\"data\":{\"message\":\"改价金额不能超过商品原价\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.checkout】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id≤0/经手操作员 ID≤0 "
								+ "抛 UnauthorizedException(\"未登录\")，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/第三方运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.checkout")
	@PostMapping(value = "/checkout", name = "购物车结算", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> checkout(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> data = normalOrderAdminCheckoutService.checkout(companyId, operatorId, request, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "代客下单",
			operationId = "order.create",
			description =
					"admin JWT（@AdminAuth 拦截器 + DualJwtSupport：POS JWT 优先，company_id/经手操作员 ID 缺失/≤0 → 包装 401）。"
							+ "入参双通道：query/form 全量合并 + JSON body 覆盖（**body 优先**）；仅 OrdersCreateBody 所列 17 键生效（与购物车结算共用 paramBuilder）。"
							+ "**items 不从请求读取**——从操作员购物车（is_checked 且 num>0）重建；购物车为空 → 嵌入 422「购物车为空」。"
							+ "固定注入：promotion=normal/order_source=shop_offline/is_online_order=false/order_type=normal_shopadmin/source_from=dianwu；"
							+ "cart_type=fastbuy → receipt_type=logistics，其余 → ziti；pay_type 缺省 pos；"
							+ "iscrossborder/identity_id/chat_id/self_delivery_time/isShopScreen/pay_channel 不被 paramBuilder 复制 → 恒缺省（跨境分支不可达）。"
							+ "编排：order_type 断言 → logistics 详细地址禁表情（422「详细地址不允许有表情符号」）→ needParams → 购物车重建 → "
							+ "itemCheck（≤100 种/≤10 供应商/商品有效性）→ distributorCheck（店铺四态/自提支持）→ format（促销合并/优惠券自动最优）→ "
							+ "deposit 余额校验（pay_type=deposit 且 user_id>0 余额<应付 → 422「余额不足」）→ 计价快照（积分抵扣/markdown 改价/enrichment/会员任务）。"
							+ "**延迟建单，本端点不落库**：order_id 预生成后写 Redis 待支付快照（shopadmin:deferred:{company_id}:{order_id}，"
							+ "TTL=auto_cancel_time-now 缺省 900 秒，分布式锁 120 秒）；真正 INSERT/扣库存/提交后副作用在下单支付环节执行。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 27 键延迟建单快照："
							+ "order_id/company_id 数字 + order_status/pay_status 恒 NOTPAY + od 20 键（金额分；total_fee/operator_id String，"
							+ "item_fee/market_fee int；items 行结构同购物车结算 OrdersCheckoutItemRow）+ order_source/promotion/source_from。"
							+ "失败语义：类级 @DingoResponse(badRequest=DINGO_422) → ResourceException/BadRequestException 均 HTTP 200 嵌入 422 "
							+ "{data:{message,status_code:422}}；unauthorized=true → 方法内 UnauthorizedException 包装 401（401001，原文案不透出）；"
							+ "@Activated(order.create) 失败 → HTTP 200 {data:{message,status_code:500,code}}。无真实 400/422。",
			requestBody =
					@RequestBody(
							required = false,
							description = "代客下单请求体（17 键均可选；items 从操作员购物车重建；可改经 query/form 传递，JSON body 同名键覆盖 query/form）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "会员代客下单 + 整单改价（body 优先于同名 query）",
															value =
																	"{\"user_id\":1,\"cart_type\":\"cart\",\"pay_type\":\"pos\",\"not_use_coupon\":0,"
																			+ "\"coupon_discount\":\"0\",\"point_use\":\"0\",\"remark\":\"\",\"distributor_id\":0,"
																			+ "\"receiver_name\":\"张三\",\"receiver_mobile\":\"13800000000\","
																			+ "\"markdown\":{\"down_type\":\"total\",\"total_fee\":9900}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"三形态：① 成功标准 ApiResult（data=延迟建单快照恒 27 键；order_status/pay_status=NOTPAY；金额分；"
								+ "order_id/company_id 数字，total_fee/operator_id String，item_fee/market_fee int）；"
								+ "② 业务失败 Dingo 嵌入 422（购物车/会员/商品/店铺/积分/改价/余额/地址校验文案，见 examples）；"
								+ "③ @Activated 激活/菜单权限失败（status_code=500 + code 400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "代客下单成功（cart/pos/ziti 缺省路径，data 27 键，未落库待支付）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202311010001,\"company_id\":1,"
															+ "\"order_status\":\"NOTPAY\",\"pay_status\":\"NOTPAY\",\"discount_fee\":0,\"discount_info\":{},"
															+ "\"items\":[{\"item_id\":\"1\",\"num\":\"1\",\"company_id\":\"1\",\"user_id\":1,\"distributor_id\":0,"
															+ "\"shop_id\":0,\"price\":9900,\"item_name\":\"示例商品\",\"goods_id\":\"1\",\"item_bn\":\"BN001\","
															+ "\"goods_bn\":\"GBN001\",\"item_unit\":\"个\",\"weight\":0,\"volume\":0,"
															+ "\"pic\":\"https://example.com/item.jpg\",\"cost_price\":\"5000\",\"market_price\":\"9900\","
															+ "\"activity_id\":0,\"activity_type\":\"normal\",\"discount_info\":[],\"total_fee\":9900,"
															+ "\"item_fee\":9900,\"discount_fee\":0,\"order_item_type\":\"normal\","
															+ "\"order_id\":\"202311010001\",\"fee_rate\":1.0,\"fee_type\":\"CNY\",\"fee_symbol\":\"￥\","
															+ "\"mobile\":\"13800000000\",\"sale_price\":\"9900\",\"commission_fee\":\"0\",\"rebate\":0,"
															+ "\"total_rebate\":0,\"cost_fee\":5000,\"item_point\":0,\"point\":0,\"is_logistics\":false,"
															+ "\"item_spec_desc\":\"\",\"default_item_id\":\"1\",\"type\":\"0\",\"crossborder_tax_rate\":\"\","
															+ "\"taxstrategy_id\":\"0\",\"taxation_num\":\"0\",\"origincountry_id\":\"0\",\"is_profit\":\"0\","
															+ "\"is_epidemic\":\"0\",\"supplier_id\":\"0\",\"aftersales_end_date\":0,\"tax_rate\":\"0\","
															+ "\"is_medicine\":\"0\",\"is_prescription\":\"0\"}],"
															+ "\"item_fee\":9900,\"market_fee\":9900,\"auto_cancel_time\":1700000900,"
															+ "\"mobile\":\"13800000000\",\"title\":\"示例商品\",\"order_class\":\"shopadmin\",\"order_type\":\"normal\","
															+ "\"total_fee\":\"9900\",\"pay_type\":\"pos\",\"receipt_type\":\"ziti\",\"point_fee\":0,\"point_use\":\"0\","
															+ "\"operator_id\":\"1\",\"salesman_id\":0,\"distributor_id\":0,\"wxa_appid\":\"\",\"authorizer_appid\":\"\","
															+ "\"order_source\":\"shop_offline\",\"promotion\":\"normal\",\"source_from\":\"dianwu\"}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "操作员购物车无勾选行（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "user_id>0 会员查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-limit",
											summary = "商品种类超 100（嵌入 422）",
											value = "{\"data\":{\"message\":\"单次购买商品种类不能超过100种\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "店铺四态不可买（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺不存在或已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "deposit 余额不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"余额不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-markdown",
											summary = "改价金额超原价（嵌入 422）",
											value = "{\"data\":{\"message\":\"改价金额不能超过商品原价\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 DualJwtSupport claims 缺失/company_id≤0/经手操作员 ID≤0 "
								+ "抛 UnauthorizedException(\"未登录\")，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/第三方运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.create")
	@PostMapping(value = "/order/create", name = "代客下单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createUserOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> data =
				normalOrderAdminCreateUserOrderService.createUserOrder(companyId, operatorId, request, merged);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "order.payment")
	@PostMapping(value = "/order/payment", name = "下单支付", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> payment(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> data = normalOrderAdminPaymentService.payment(request, merged);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@Activated(routeAlias = "order.payment.query")
	@GetMapping(value = "/order/payment/query", name = "支付结果查询", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> queryPayment(HttpServletRequest request) {
		boolean tradeIdKeyPresent = request.getParameterMap().containsKey("trade_id");
		String raw = request.getParameter("trade_id");
		if (tradeIdKeyPresent && (raw == null || raw.isEmpty() || "0".equals(raw))) {
			throw new BadRequestException("支付单号不存在", 400);
		}
		String tradeId = tradeIdKeyPresent ? raw : null;
		Map<String, Object> data = normalOrderAdminPaymentQueryService.queryPayment(request, tradeId);
		return ApiResult.ok(data);
	}

}
