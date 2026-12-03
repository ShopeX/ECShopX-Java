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
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentQueryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentQueryBadFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentQuerySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersPaymentSuccessEnvelopeDoc;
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

	@Operation(
			summary = "下单支付",
			operationId = "order.payment",
			description =
					"admin JWT（@AdminAuth 拦截器 + DualJwtSupport.claims：POS JWT 优先；claims 缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：query/form 全量合并 + JSON body 覆盖（**body 优先**）。"
							+ "order_id **必填**（null/空白/\"0\"/0/非数字 → 嵌入 422「订单号不存在」）；pay_type 与 auth_code **至少一个有效**"
							+ "（全无效 → 422「支付方式必填」；auth_code 有效缺省 wxpayh5，条码前缀 ^1[0-5]\\d{16}$ → wxpaypos、^(25-30)\\d{14,22}$ → alipaypos）；"
							+ "total_fee=0 且 point>0 → 强制 point；pay_channel 仅 adapay/bspay/offline_pay/paypal 透传。"
							+ "校验链：assoc 查无 → 延迟单分支（Redis 快照存在 → 仅 pos/wxpaypos/alipaypos，否则 422「暂不支持该支付方式」；"
							+ "快照 REFUNDED/已退款 trade → 422「订单已退款」；落单失败 → 422「订单创建失败，请稍后查询」并自动退款；否则 422「当前订单不存在」）；"
							+ "supplier_order → 422「暂不支持该订单类型的支付」；状态非 NOTPAY/PART_PAYMENT → 422「当前订单不需要支付」；"
							+ "类型不支持（membercard/非 normal 实体族）→ 422「无此类型订单！」；bundle 失败 → 422「当前订单不存在」；"
							+ "处方守卫（prescription_status≠0）：未开方 → 422「处方药商品请先开方」、作废 → 422「处方单已作废」、"
							+ "待审核 → 422「处方单待审核」、驳回 → 422「处方单审核未通过」；deposit 无 user_card_code → 422「请先登录」；"
							+ "alipaymini 无 alipay_user_id → 422「请在支付宝小程序授权登录」。"
							+ "doPayment：通道配置缺失 → 422「请先配置支付信息」/「不支持支付服务，请联系商家」；未知通道 → 422「无此类型支付」；"
							+ "point 积分≤0 → 422「积分不足」；付款码缺失 → 422「缺少付款码」；通道 SDK/HTTP 失败 → 422 通道 errmsg 或「支付失败」；"
							+ "trade CAS 失败 → 422「交易单状态更新失败」/「交易单不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 多通道形态并集（见 OrdersPaymentData）："
							+ "恒 pay_type/order_id（字符串）/team_id（**恒 null**）/order_info（153 键订单树，pay_type 覆写）+ 通道条件键"
							+ "（本地完结 pay_status/trade_info；pos 加 money；wxpayh5 mweb_url；wxpaypc code_url；wxpayapp 7 键签名组；"
							+ "wxpayjs/hfpay JSAPI 6 键；alipay/alipayh5 payment 表单；alipaymini orderString；alipaypos SUCCESS/USERPAYING；"
							+ "bspay/adapay 通道 pay_info 解码或二维码；offline_pay/paypal trade_id；doumen_intl pay_url；缓存 trade 原样回放）。"
							+ "副作用：UPDATE 订单 pay_type/pay_channel + INSERT/复用 NOTPAY trade + 本地完结/条码成功 CAS trade→SUCCESS"
							+ "（trade_no MMdd-序号 Redis 计数）+ trade-finish 发布（同步监听桥接商城 pay-success 异步扇出）+ point 扣积分/deposit 储值消费 + "
							+ "外部通道 SDK/HTTP + payment_params 回写；延迟单快照落单 + 拆单 + normal-order-add 发布（失败自动退款）。"
							+ "@Activated(order.payment) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			requestBody =
					@RequestBody(
							required = false,
							description = "下单支付请求体（order_id 必填 + pay_type/auth_code 至少一个；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersPaymentBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "pos",
														summary = "门店现金收款",
														value = "{\"order_id\":\"202311010001\",\"pay_type\":\"pos\"}"),
												@ExampleObject(
														name = "barcode",
														summary = "付款码收款（前缀自动判定微信/支付宝）",
														value = "{\"order_id\":\"202311010001\",\"auth_code\":\"134567890123456789\"}"),
												@ExampleObject(
														name = "wxpayjs",
														summary = "小程序 JSAPI 拉起",
														value = "{\"order_id\":\"202311010001\",\"pay_type\":\"wxpayjs\",\"open_id\":\"oABC123\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 多通道形态并集（见 OrdersPaymentData）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（订单号不存在 / 支付方式必填 / 当前订单不存在 /"
								+ " 暂不支持该订单类型的支付 / 当前订单不需要支付 / 无此类型订单！ / 处方药商品请先开方 / 处方单已作废 / 处方单待审核 /"
								+ " 处方单审核未通过 / 请先登录 / 请在支付宝小程序授权登录 / 请先配置支付信息 / 不支持支付服务，请联系商家 /"
								+ " 无此类型支付 / 积分不足 / 缺少付款码 / 支付失败 / 交易单不存在 / 交易单状态更新失败 / 暂不支持该支付方式 /"
								+ " 订单已退款 / 支付单不存在 / 订单创建失败，请稍后查询 / 通道 errmsg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersPaymentSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersPaymentActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-pos",
											summary = "pos 本地完结（data 展示代表键，order_info 153 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"money\":\"9900\",\"pay_status\":true,"
															+ "\"trade_info\":{\"order_id\":\"202311010001\",\"trade_id\":\"1001\",\"trade_source_type\":\"normal\"},"
															+ "\"pay_type\":\"pos\",\"order_id\":\"202311010001\",\"team_id\":null,"
															+ "\"order_info\":{\"order_id\":\"202311010001\",\"order_status\":\"NOTPAY\",\"pay_type\":\"pos\","
															+ "\"total_fee\":\"9900\",\"items\":[]}}}"),
									@ExampleObject(
											name = "success-wxpayjs",
											summary = "微信 JSAPI 拉起参数",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"appId\":\"wx1234567890\",\"timeStamp\":\"1700000000\","
															+ "\"nonceStr\":\"5K8264ILTKCH16CQ\",\"package\":\"prepay_id=wx201410272009395522657a690389285100\","
															+ "\"signType\":\"MD5\",\"paySign\":\"C380BEC2BFD727A4B6845133519F3AD6\","
															+ "\"trade_info\":{\"order_id\":\"202311010001\",\"trade_id\":\"1001\",\"trade_source_type\":\"normal\"},"
															+ "\"pay_type\":\"wxpayjs\",\"order_id\":\"202311010001\",\"team_id\":null,\"order_info\":{}}}"),
									@ExampleObject(
											name = "success-alipaypos-userpaying",
											summary = "支付宝条码用户支付中（pay_status=false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_status\":false,\"status\":\"USERPAYING\","
															+ "\"msg\":\"支付处理中\",\"pay_type\":\"alipaypos\",\"order_id\":\"202311010001\",\"team_id\":null,"
															+ "\"trade_info\":{\"order_id\":\"202311010001\",\"trade_id\":\"1001\",\"trade_source_type\":\"normal\"},\"order_info\":{}}}"),
									@ExampleObject(
											name = "fail-orderid",
											summary = "订单号无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单号不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-paytype",
											summary = "支付方式缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"支付方式必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "订单不需支付（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前订单不需要支付\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.payment】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "service claims/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "order.payment")
	@PostMapping(value = "/order/payment", name = "下单支付", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> payment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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
	@Operation(
			summary = "支付结果查询",
			operationId = "order.payment.query",
			description =
					"admin JWT（@AdminAuth 拦截器 + DualJwtSupport.claims：POS JWT 优先；claims 缺失 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参仅 query：trade_id **键存在则值必须非空且非\"0\"**（否则嵌入 400「支付单不存在」）；"
							+ "**键缺失 → service 兜底同样 400「支付单不存在」**（实际必填）。GET 不读 body。"
							+ "查询链：trade 查无 → 嵌入 400「支付单不存在」；trade 已 SUCCESS → 恒 2 键 {status:SUCCESS,msg:支付成功}（不再调通道）；"
							+ "否则按通道查询——wxpay*：微信 V2 orderquery（SUCCESS → status/msg〔trade_state_desc 优先〕/pay_type/trade_id/transaction_id 条件；"
							+ "USERPAYING → 支付处理中；其他 → 嵌入 422「支付失败」）；alipay*：trade.query（TRADE_SUCCESS/FINISHED → SUCCESS；否则 422「支付失败」）；"
							+ "doumen_intl：网关查询（SUCCEED→SUCCESS/FAILED→FAIL/其他→NOTPAY+处理中）；offline_pay/paypal → 恒 {status:FAIL,msg:支付失败}；"
							+ "其他通道（pos/point/deposit/bspay/adapay/hfpay 等）→ 嵌入 400「支付失败」。通道查询运行时异常 → 嵌入 400「支付失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 见 OrdersPaymentQueryData（status 驱动多形态；"
							+ "trade_id/pay_type 空白回填 trade 行值）。"
							+ "副作用：通道确认 SUCCESS → CAS trade NOTPAY→SUCCESS（trade_no MMdd-序号 Redis 计数；CAS 失败 → 嵌入 400"
							+ "「更新已处理，不需要更新」/「交易单状态更新失败」）+ trade-finish 发布（同步监听桥接商城 pay-success）+ "
							+ "**延迟单补落库**（supplementAfterPaymentQuery：快照落单/拆单/normal-order-add 发布；无快照自动退款；"
							+ "落单失败 → 422「订单创建失败，请稍后查询」）。"
							+ "@Activated(order.payment.query) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 见 OrdersPaymentQueryData。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：**400**（支付单不存在 / 支付失败〔通道异常归一或不支持通道〕 /"
								+ " 更新已处理，不需要更新 / 交易单状态更新失败；方法级 badRequest=DINGO_400）；"
								+ "422（支付失败〔通道状态非成功〕 / 订单创建失败，请稍后查询）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersPaymentQuerySuccessEnvelopeDoc.class,
													OrdersPaymentQueryBadFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersPaymentQueryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-already",
											summary = "trade 已支付（恒 2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"SUCCESS\",\"msg\":\"支付成功\"}}"),
									@ExampleObject(
											name = "success-channel",
											summary = "通道确认成功（CAS 完结）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"SUCCESS\",\"msg\":\"支付成功\","
															+ "\"pay_type\":\"wxpaypos\",\"trade_id\":\"1001\",\"transaction_id\":\"4200001234202311010001\"}}"),
									@ExampleObject(
											name = "success-userpaying",
											summary = "微信条码用户支付中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_type\":\"wxpaypos\",\"trade_id\":\"1001\","
															+ "\"status\":\"USERPAYING\",\"msg\":\"支付处理中\"}}"),
									@ExampleObject(
											name = "success-offline-fail",
											summary = "offline_pay/paypal 恒 FAIL",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"FAIL\",\"msg\":\"支付失败\","
															+ "\"pay_type\":\"offline_pay\",\"trade_id\":\"1001\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "支付单不存在（嵌入 400）",
											value = "{\"data\":{\"message\":\"支付单不存在\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-channel",
											summary = "通道状态非成功（嵌入 422）",
											value = "{\"data\":{\"message\":\"支付失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.payment.query】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "service claims 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "trade_id", required = true,
			description = "交易单号（**实际必填**：键存在但空/\"0\" → 嵌入 400「支付单不存在」；键缺失 service 兜底同 400；查无 → 400）",
			schema = @Schema(type = "string"), example = "1001")
	@Activated(routeAlias = "order.payment.query")
	@GetMapping(value = "/order/payment/query", name = "支付结果查询", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> queryPayment(@Parameter(hidden = true) HttpServletRequest request) {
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
