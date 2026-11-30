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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayTradeInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayTradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.BspayTradeInfoService;
import cn.shopex.ecshopx.bspay.service.BspayTradeListQueryService;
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

@Tag(name = "BsPay 斗拱交易单（管理端）", description = "斗拱交易单列表与详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("bspayTradeAdminV1")
@RequestMapping("/api/v1/bspay")
public class TradeController {

	private final BspayTradeInfoService bspayTradeInfoService;
	private final BspayTradeListQueryService bspayTradeListQueryService;

	public TradeController(
			BspayTradeInfoService bspayTradeInfoService,
			BspayTradeListQueryService bspayTradeListQueryService) {
		this.bspayTradeInfoService = bspayTradeInfoService;
		this.bspayTradeListQueryService = bspayTradeListQueryService;
	}

	@Operation(
			summary = "交易单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT。过滤参数从 request 读取（无签名参数）。"
							+ "JWT company_id ≤0/店铺无 id/商户无 merchant_id/供应商无 id 时**返回空结果**（不报错）；"
							+ "staff 输出类型归一 admin；supplier 限 supplier_id=operator_id。"
							+ " 过滤：status（trim 转大写，HAVING 派生态 SUCCESS/PARTIAL_REFUND/FULL_REFUND）；"
							+ "can_div 键出现即生效（仅字面 \"true\" 为 true，**大小写敏感**，与导出接口不同）；"
							+ "bspay_fee_mode/bspay_div_status 转大写（adapay_fee_mode/adapay_div_status 为兼容别名）；"
							+ "pay_channel/order_id/trade_id（trim 后空/\"0\"/\"false\" 忽略）；"
							+ "distributor_name 非空非\"0\"（distributor JWT 报「无权筛选其他店铺」HTTP 200+403；查无返回空结果）；"
							+ "time_start_begin/time_start_end 前 10 字符 + 90 天跨度钳制（同导出）。"
							+ " 分页：page 缺省/非法按 1（<1 归 1）；pageSize 缺省/非法按 20，**≤0 时全量不分页**。"
							+ " data 三键：list（分组 SQL camelCase 14 列 + tradeState/divFee/canDiv 派生 + 条件 distributor_name，"
							+ "time_start 倒序）、total（**全量匹配**合计 totalFee/payFee 净额/bspayFee/divFee，camelCase 分）、"
							+ "total_count。canDiv=未全退且（无关联订单 或 售后关闭时间已过）。只读无副作用。",
			operationId = "bspay.trade.getList",
			parameters = {
				@Parameter(name = "status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "派生交易态（trim 转大写）：SUCCESS 未退 / PARTIAL_REFUND 部分退款 / FULL_REFUND 全额退款", example = "SUCCESS"),
				@Parameter(name = "can_div", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "是否可分账（键出现即生效；仅字面 \"true\" 为 true，大小写敏感）", example = "true"),
				@Parameter(name = "bspay_fee_mode", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "手续费模式（trim 转大写；adapay_fee_mode 为兼容别名）", example = "OUT"),
				@Parameter(name = "adapay_fee_mode", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "手续费模式兼容别名（仅 bspay_fee_mode 未填时生效）", example = "OUT"),
				@Parameter(name = "bspay_div_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "分账状态（trim 转大写；adapay_div_status 为兼容别名）", example = "NOTDIV"),
				@Parameter(name = "adapay_div_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "分账状态兼容别名（仅 bspay_div_status 未填时生效）", example = "NOTDIV"),
				@Parameter(name = "pay_channel", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "支付渠道（trim 后空/\"0\"/\"false\" 忽略）", example = "wx_lite"),
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "订单 id（trim 后空/\"0\"/\"false\" 忽略）", example = "1001"),
				@Parameter(name = "trade_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "交易单号（trim 后空/\"0\"/\"false\" 忽略）", example = "tx1"),
				@Parameter(name = "distributor_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺名模糊收敛（非空非\"0\"才生效；distributor JWT 拒绝；查无返回空结果）", example = "示例店铺"),
				@Parameter(name = "time_start_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "交易时间下界（取前 10 字符：Unix 秒或 yyyy-MM-dd；跨度超 90 天钳制）", example = "1700000000"),
				@Parameter(name = "time_start_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "交易时间上界（取前 10 字符；仅 time_start_begin 非空时生效）", example = "1700086400"),
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省/非法按 1，<1 归 1）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省/非法按 20；≤0 全量不分页）", example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,total,total_count}；"
								+ "店铺筛选越权也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayTradeListSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条未退款交易）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"tradeId\":\"tx1\",\"payType\":\"b"
																+ "spay\",\"orderId\":\"1001\",\"totalFee\":100,\"payFee\":100,\"refundedFee\":0,\"bspayDivSt"
																+ "atus\":\"NOTDIV\",\"bspayFeeMode\":\"OUT\",\"bspayFee\":1,\"timeStart\":\"1700000000\",\"d"
																+ "istributorId\":\"0\",\"payChannel\":\"wx_lite\",\"closeAftersalesTime\":null,\"normalOrder"
																+ "Id\":null,\"tradeState\":\"SUCCESS\",\"divFee\":0,\"canDiv\":true}],\"total\":{\"totalFee"
																+ "\":100,\"payFee\":100,\"bspayFee\":1,\"divFee\":0},\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配 / JWT 收束为空",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"total\":{\"totalFee\":0,\"payFee\":0,\"bspayFee\":0,\"divFee\":0},\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "distributor JWT 筛选店铺名（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权筛选其他店铺\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.trade.getList】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.trade.getList")
	@GetMapping(value = "/trade/list", name = "交易单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTradelist(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Map<String, Object> data = bspayTradeListQueryService.getTradelist(jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "交易单详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非法均按「未登录」401 包装）。"
							+ "路径 trade_id 查无返回 data=[]（成功空数组）；JWT company_id 与交易不符报"
							+ "「无权访问该交易单」（HTTP 200 + data.status_code=403）。"
							+ " data：trade 50 键移除 inital_request/inital_response 后 48 键（trade_state 有聚合支付行时"
							+ "取聚合派生态）+ username（members_info 查无空串）/refund_list（4 键退款摘要数组）/"
							+ "div_fee_info（分账汇总：无行 {total_div_fee:0,list:[]}，有行 total_div_fee/created/"
							+ "list:{total_count,list}，行 13 键 + 条件 username；非 admin JWT 仅看本类型行，"
							+ "total_div_fee 为全量求和）/distributor_name（≤0/查无「自营」）/mer_name（查无「-」）。"
							+ "只读无副作用。",
			operationId = "bspay.tradeInfo.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=详情对象或空数组 []；"
								+ "越权也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayTradeInfoSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（trade 展示代表键，全量 48+5 键见 schema）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"trade_id\":\"tx1\",\"order_id\":\"1001\",\"c"
																+ "ompany_id\":\"1\",\"shop_id\":\"0\",\"distributor_id\":\"0\",\"dealer_id\":\"0\",\"trade_s"
																+ "ource_type\":\"shop\",\"user_id\":\"5\",\"mobile\":\"13800138000\",\"total_fee\":100,\"pay"
																+ "_fee\":100,\"trade_no\":\"1127-1\",\"trade_state\":\"SUCCESS\",\"pay_type\":\"bspay\",\"pa"
																+ "y_channel\":\"wx_lite\",\"time_start\":\"1700000000\",\"refunded_fee\":0,\"bspay_fee_mode"
																+ "\":\"OUT\",\"bspay_fee\":1,\"bspay_div_status\":\"SUCCESS\",\"merchant_id\":0,\"username\""
																+ ":\"李四\",\"refund_list\":[],\"div_fee_info\":{\"total_div_fee\":0,\"list\":[]},\"distributo"
																+ "r_name\":\"自营\",\"mer_name\":\"-\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无交易单（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "跨公司访问（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权访问该交易单\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.tradeInfo.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.tradeInfo.get")
	@GetMapping(value = "/trade/info/{trade_id}", name = "交易单详情")
	public ResponseEntity<ApiResult<Object>> getTradeInfo(
			@Parameter(
							description = "交易单号（路径参数；查无返回 data=[]；跨公司报「无权访问该交易单」）",
							required = true,
							example = "tx1")
					@PathVariable("trade_id") String tradeId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object body = bspayTradeInfoService.getTradeInfo(tradeId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(body));
	}
}
