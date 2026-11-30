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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDistributorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayTradeInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayTradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayDistributorListService;
import cn.shopex.ecshopx.adapay.service.AdapayTradeInfoService;
import cn.shopex.ecshopx.adapay.service.AdapayTradeListQueryService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 交易单", description = "汇付 Adapay 交易单列表/详情与店铺下拉数据")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("adapayTradeAdminV1")
@RequestMapping("/api/v1/adapay")
public class AdapayTradeController {

	private final AdapayDistributorListService adapayDistributorListService;
	private final AdapayTradeInfoService adapayTradeInfoService;
	private final AdapayTradeListQueryService adapayTradeListQueryService;

	public AdapayTradeController(
			AdapayDistributorListService adapayDistributorListService,
			AdapayTradeInfoService adapayTradeInfoService,
			AdapayTradeListQueryService adapayTradeListQueryService) {
		this.adapayDistributorListService = adapayDistributorListService;
		this.adapayTradeInfoService = adapayTradeInfoService;
		this.adapayTradeListQueryService = adapayTradeListQueryService;
	}

	@Operation(
			summary = "交易单列表",
			description =
					"按 JWT 租户与身份查询已支付交易单聚合列表（trade SUCCESS 且非 membercard，"
							+ "LEFT JOIN SUCCESS 退款与普通订单，GROUP BY trade_id，time_start 降序；"
							+ "过滤参数从 query 读取，无 body）："
							+ " status（SUCCESS/PARTIAL_REFUND/FULL_REFUND，HAVING 聚合过滤）、can_div（仅 \"true\" "
							+ "为 true）、adapay_fee_mode/adapay_div_status（大写）、pay_channel/order_id/trade_id 精确、"
							+ "time_start_begin/end（取前 10 字符，Unix 秒或日期；跨度超 90 天自动收缩起点）、"
							+ "distributor_name（模糊查 id 集，查无返回空结果；distributor JWT 禁用→403"
							+ "「无权筛选其他店铺」）。身份范围：distributor 强制本店；dealer 强制主账号。"
							+ " 分页：page 缺省 1、pageSize（camelCase）缺省 20；≤0 全量。"
							+ " data={list,total,total_count}；行键 camelCase（Mapper 别名）+ 派生 tradeState/divFee/"
							+ "canDiv/distributor_name；total 为全量聚合（totalFee/payFee 净额/divFee/adapayFee，分）。"
							+ " company_id 非法/身份 id 缺失返回空结果（list=[],total 全 0）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失报 401「未登录」。只读，无副作用。",
			operationId = "adapay.trade.getList")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,total,total_count}；"
								+ "distributor 传 distributor_name 走 HTTP 200 Dingo 403「无权筛选其他店铺」。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayTradeListSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 笔已支付未退款）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"tradeId\":\"3651023000015\",\"payType\":\"adapay\","
															+ "\"orderId\":\"1001\",\"totalFee\":100,\"payFee\":100,"
															+ "\"refundedFee\":0,\"adapayDivStatus\":\"NOTDIV\","
															+ "\"adapayFeeMode\":\"I\",\"adapayFee\":0,"
															+ "\"timeStart\":\"1700000000\",\"distributorId\":\"0\","
															+ "\"payChannel\":\"wx_lite\",\"closeAftersalesTime\":null,"
															+ "\"normalOrderId\":\"1001\",\"tradeState\":\"SUCCESS\","
															+ "\"divFee\":0,\"canDiv\":false}],"
															+ "\"total\":{\"totalFee\":100,\"payFee\":100,\"divFee\":0,"
															+ "\"adapayFee\":0},\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配交易",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"total\":{\"totalFee\":0,\"payFee\":0,\"divFee\":0,"
															+ "\"adapayFee\":0},\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "店铺端越权筛选（HTTP 200，Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"无权筛选其他店铺\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺失时抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.trade.getList")
	@GetMapping(value = "/trade/list", name = "交易单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTradelist(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "聚合交易态过滤：SUCCESS 未退款 / PARTIAL_REFUND 部分退款 / FULL_REFUND 全额退款；可选",
							example = "SUCCESS")
					@org.springframework.web.bind.annotation.RequestParam(name = "status", required = false)
					String statusFilter,
			@Parameter(description = "是否可分账过滤：仅 \"true\" 为 true，其余非空值为 false；可选", example = "true")
					@org.springframework.web.bind.annotation.RequestParam(name = "can_div", required = false)
					String canDivFilter,
			@Parameter(description = "手续费模式过滤（trim+大写：I/O）；可选", example = "I")
					@org.springframework.web.bind.annotation.RequestParam(name = "adapay_fee_mode", required = false)
					String feeModeFilter,
			@Parameter(description = "分账状态过滤（trim+大写，如 DIVED/NOTDIV）；可选", example = "NOTDIV")
					@org.springframework.web.bind.annotation.RequestParam(name = "adapay_div_status", required = false)
					String divStatusFilter,
			@Parameter(description = "支付渠道过滤（trim 精确）；可选", example = "wx_lite")
					@org.springframework.web.bind.annotation.RequestParam(name = "pay_channel", required = false)
					String payChannelFilter,
			@Parameter(description = "订单 id 过滤（trim 精确）；可选", example = "1001")
					@org.springframework.web.bind.annotation.RequestParam(name = "order_id", required = false)
					String orderIdFilter,
			@Parameter(description = "交易单号过滤（trim 精确）；可选", example = "3651023000015")
					@org.springframework.web.bind.annotation.RequestParam(name = "trade_id", required = false)
					String tradeIdFilter,
			@Parameter(
							description = "交易开始时间起（取前 10 字符；Unix 秒或 yyyy-MM-dd；跨度>90 天自动收缩）；可选",
							example = "1700000000")
					@org.springframework.web.bind.annotation.RequestParam(name = "time_start_begin", required = false)
					String timeStartBeginFilter,
			@Parameter(description = "交易开始时间止（取前 10 字符）；仅随 time_start_begin 生效；可选", example = "1700086400")
					@org.springframework.web.bind.annotation.RequestParam(name = "time_start_end", required = false)
					String timeStartEndFilter,
			@Parameter(
							description = "店铺名称模糊过滤（查无返回空结果）；可选；distributor JWT 禁用（403）",
							example = "示例店铺")
					@org.springframework.web.bind.annotation.RequestParam(name = "distributor_name", required = false)
					String distributorNameFilter,
			@Parameter(description = "页码；缺省 1；非整数归 1", example = "1")
					@org.springframework.web.bind.annotation.RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(description = "每页条数（camelCase）；缺省 20；≤0 全量", example = "20")
					@org.springframework.web.bind.annotation.RequestParam(name = "pageSize", required = false)
					String pageSizeParam) {
		// 文档参数仅声明契约；实际过滤仍由服务从 request 读取（签名新增参数不影响既有绑定）。
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Map<String, Object> data = adapayTradeListQueryService.getTradelist(jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "交易单详情",
			description =
					"按路径 trade_id 查询交易单详情：查无返回 data=[]（空数组）；"
							+ "trade.company_id 与 JWT company_id 不一致报 ForbiddenException「无权访问该交易单」"
							+ "（HTTP 200 + Dingo data.status_code=403）。"
							+ " data：trade 46 键（inital_request/inital_response 已移除）+ 派生 5 键——"
							+ "trade_state（有聚合支付行取聚合派生态，否则库值）、username（会员姓名）、"
							+ "refund_list（退款片段 4 键）、div_fee_info（无分账 {total_div_fee:0,list:[]}；"
							+ "有分账 {total_div_fee,create_time,list:{total_count,list:[12 键行]}}，"
							+ "非 admin JWT 仅本类型行；username 按分账方类型装饰）、distributor_name（查无「自营」）、"
							+ "mer_name（进件商户名，查无 \"-\"）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.tradeInfo.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 为详情对象或 []；"
								+ "跨租户也走 HTTP 200：Dingo 信封 data.message=无权访问该交易单 +"
								+ " data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayTradeInfoSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（含聚合态与分账；样例值取自测试夹具/代码规则）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"trade_id\":\"3651023000015\","
															+ "\"order_id\":\"1001\",\"company_id\":\"1\",\"shop_id\":\"0\","
															+ "\"distributor_id\":\"0\",\"dealer_id\":\"0\","
															+ "\"trade_source_type\":\"shop\",\"user_id\":\"5\","
															+ "\"mobile\":\"13800138000\",\"open_id\":null,\"discount_info\":null,"
															+ "\"mch_id\":null,\"total_fee\":100,\"discount_fee\":0,"
															+ "\"fee_type\":\"CNY\",\"pay_fee\":100,\"trade_no\":\"1127-1\","
															+ "\"trade_state\":\"SUCCESS\",\"pay_type\":\"adapay\","
															+ "\"pay_channel\":\"wx_lite\",\"transaction_id\":\"tx1\","
															+ "\"authorizer_appid\":null,\"wxa_appid\":null,"
															+ "\"bank_type\":\"ALIPAY\",\"body\":null,\"detail\":null,"
															+ "\"time_start\":null,\"time_expire\":\"1700000000\","
															+ "\"div_members\":\"\",\"refunded_fee\":0,\"adapay_fee_mode\":\"I\","
															+ "\"adapay_fee\":0,\"adapay_div_status\":\"DIVED\","
															+ "\"cur_fee_type\":\"CNY\",\"cur_fee_rate\":1.0,"
															+ "\"cur_fee_symbol\":\"￥\",\"cur_pay_fee\":100,\"coupon_fee\":0,"
															+ "\"coupon_info\":null,\"merchant_id\":0,\"is_settled\":false,"
															+ "\"payment_params\":null,\"supplier_id\":0,\"bspay_req_date\":null,"
															+ "\"bspay_div_members\":\"\",\"bspay_div_status\":null,"
															+ "\"bspay_fee_mode\":null,\"bspay_fee\":0,\"username\":\"李四\","
															+ "\"refund_list\":[],\"div_fee_info\":{\"total_div_fee\":90,"
															+ "\"create_time\":1700000000,\"list\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"trade_id\":\"3651023000015\","
															+ "\"order_id\":\"1001\",\"company_id\":\"1\","
															+ "\"distributor_id\":\"0\",\"operator_type\":\"admin\","
															+ "\"pay_fee\":100,\"div_fee\":90,\"adapay_member_id\":0,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"username\":\"示例科技有限公司\"}]}},"
															+ "\"distributor_name\":\"自营\",\"mer_name\":\"示例科技有限公司\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无交易（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "跨租户访问（HTTP 200，Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"无权访问该交易单\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.tradeInfo.get")
	@GetMapping(value = "/trade/info/{trade_id}", name = "交易单详情")
	public ResponseEntity<ApiResult<Object>> getTradeInfo(
			@Parameter(description = "交易单号（trade.trade_id）", required = true, example = "3651023000015")
					@PathVariable("trade_id") String tradeId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object body = adapayTradeInfoService.getTradeInfo(tradeId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "获取店铺列表",
			description =
					"按 JWT operator_type 返回店铺下拉数据（无 query/path/body 入参，无分页参数）："
							+ " admin → 按 JWT company_id 查 distribution_distributor 前 100 条"
							+ "（created 降序，行 {distributor_id,name}；company_id 缺失/≤0 报 401「未登录」）；"
							+ "dealer → JWT distributor_ids 原样透传（List 直接用；JSON 数组字符串解析；"
							+ "非法/缺失为 []；元素通常 {name,distributor_id字符串}，由 dealer/rel 维护）；"
							+ "其余 operator_type → 空数组。data 仅 {list} 一键，无 count/pager。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.distributor.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success、data={list}（元素形态随 operator_type）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayDistributorListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-admin",
											summary = "admin：租户店铺（distributor_id 数值 + name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"distributor_id\":1,\"name\":\"示例店铺\"}]}}"),
									@ExampleObject(
											name = "success-dealer",
											summary = "dealer：JWT distributor_ids 透传（distributor_id 为字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"name\":\"示例店铺\",\"distributor_id\":\"1\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "其余身份或无关联店铺",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "admin 分支 JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.distributor.list")
	@GetMapping(value = "/distributor/list", name = "获取店铺列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Map<String, Object> data = adapayDistributorListService.getDistributorList(jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
