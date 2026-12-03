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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.AdminTradeListQueryService;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-交易", description = "交易列表（orders trade）")
@RestController("ordersAdminV1Trade")
@RequestMapping("/api/v1")
public class TradeController {

	private final AdminTradeListQueryService adminTradeListQueryService;

	public TradeController(AdminTradeListQueryService adminTradeListQueryService) {
		this.adminTradeListQueryService = adminTradeListQueryService;
	}

	@Operation(
			summary = "交易列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/**空 Map** → UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "**JWT company_id ≤0/非法 → 直接空信封（仍 200，不抛 401）**。入参仅 query（GET 不读 body）。"
							+ "过滤：company_id + JWT operator_type=merchant（忽略大小写）且 merchant_id>0 → merchant_id 精确"
							+ "+ status（trim 大写 → trade_state 精确）+ orderId（trim → order_id 精确，**并改排序 time_expire DESC,time_start DESC**）"
							+ "+ mobile（trim 长度 11 → 会员表查 user_id〔查有 eq user_id，查无 eq 固定加密手机号〕；**长度≠11 → 按 trade_id 精确**）"
							+ "+ order_type（service → IN(service,groups,seckill)；normal → IN(normal,normal_groups,normal_seckill,normal_community)；"
							+ "diposit/order_pay → 精确；其他忽略）"
							+ "+ shop_id（真值 → shop_id 精确并**跳过 JWT shop_ids 过滤**；未传且 JWT shop_ids 非空 → IN）"
							+ "+ distributor_id（BigDecimal 取整，0/非法忽略；JWT distributor_ids 非空时：query 值不在集合 → 忽略，"
							+ "在集合 → 精确；未传 query 且 JWT distributor_id 在集合 → 精确；否则 IN 集合；JWT 集合空 → query 精确）。"
							+ "时间窗：date_begin/date_end 与 time_start_begin/time_start_end（**后组覆盖前组；begin 空则整组忽略**）→ time_start 条件："
							+ "两端均 yyyy-MM-dd → 双分支（纯数字串按 Asia/Shanghai 当日 00:00:00–23:59:59 epoch 比较；非数字串字典序 ≥/≤）；否则字典序 ≥/≤。"
							+ "分页：page 缺省 1（<1 归 1，无上限）；pageSize 缺省 20（<1 归 20，**上限 1000**）；缺省排序 time_start DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**（ResponseEntity 200 包装），data 恒 3 键 total_count（Long）/list/datapass_block（int 0/1）；"
							+ "行 camelCase 基础 51 键 + 条件 6 订单/自配送键（orderId 可 parseLong 且本公司 normal 订单存在）+ 条件 distributor_name"
							+ "（见 OrdersTradeListRow）；mobile 按 datapass_block 脱敏（前3+******+第10位起）。"
							+ "副作用：**无**（只读 + 会员手机号/订单/操作员/店铺名 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(order.trade.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.trade.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/datapass_block"
								+ "（行 camelCase 基础 51 键 + 条件 7 键）。company_id 非法 → 空信封。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeListSuccessEnvelopeDoc.class,
													OrdersTradeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "交易列表（行基础 51 键；此例含条件订单 6 键 + distributor_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"discountInfo\":null,\"couponInfo\":null,\"initalRequest\":null,\"initalResponse\":null,"
															+ "\"paymentParams\":null,\"tradeId\":\"1001\",\"orderId\":\"202311010001\",\"companyId\":\"1\","
															+ "\"shopId\":\"0\",\"distributorId\":\"1\",\"dealerId\":\"0\",\"tradeSourceType\":\"normal\","
															+ "\"userId\":\"1\",\"mobile\":\"138******78\",\"openId\":null,\"mchId\":null,\"feeType\":\"CNY\","
															+ "\"tradeNo\":\"1101-1\",\"tradeState\":\"SUCCESS\",\"payType\":\"wxpayjs\",\"payChannel\":\"\","
															+ "\"transactionId\":null,\"authorizerAppid\":null,\"wxaAppid\":\"wx1234567890\",\"bankType\":\"CFT\","
															+ "\"body\":\"示例商品\",\"detail\":\"示例商品\",\"timeStart\":\"1700000000\",\"timeExpire\":\"1700003600\","
															+ "\"divMembers\":\"\",\"adapayFeeMode\":\"\",\"adapayDivStatus\":null,\"curFeeType\":\"CNY\","
															+ "\"curFeeRate\":1.0,\"curFeeSymbol\":\"￥\",\"bspayReqDate\":null,\"bspayDivMembers\":\"\","
															+ "\"bspayDivStatus\":null,\"bspayFeeMode\":null,\"totalFee\":90,\"discountFee\":0,\"payFee\":90,"
															+ "\"refundedFee\":0,\"adapayFee\":0,\"couponFee\":0,\"curPayFee\":0,\"bspayFee\":0,\"merchantId\":0,"
															+ "\"supplierId\":0,\"isSettled\":false,\"payDate\":\"2023-11-15 07:33:20\","
															+ "\"receipt_type\":\"logistics\",\"order_holder\":\"self\",\"self_delivery_fee\":0,"
															+ "\"self_delivery_operator_id\":0,\"self_delivery_operator_mobile\":\"\",\"self_delivery_operator_name\":\"\","
															+ "\"distributor_name\":\"示例店铺\"}],\"datapass_block\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据/company_id 非法（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.trade.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map/空 Map 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "注意：company_id ≤0/非法**不走 401**，返回 200 空信封。",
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；<1 归 1；非法归缺省；无上限）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；<1 归 20；**上限 1000**）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "交易状态（trim 转大写 → trade_state 精确：NOTPAY/SUCCESS/PAYERROR/REFUND 等）",
			schema = @Schema(type = "string"), example = "SUCCESS")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号或交易单号（trim 长度 11 → 会员表查 user_id，查无按固定加密手机号匹配；**长度≠11 → 按 trade_id 精确**）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "orderId", required = false,
			description = "订单号（trim → order_id 精确；有值时排序改为 time_expire DESC,time_start DESC）",
			schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
			description = "交易来源筛选（service → IN(service,groups,seckill)；normal → IN(normal,normal_groups,normal_seckill,normal_community)；"
					+ "diposit/order_pay → 精确；其他值忽略）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID（真值 → shop_id 精确并跳过 JWT shop_ids 过滤；未传且 JWT shop_ids 非空 → IN）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（BigDecimal 取整；0/非法忽略；JWT distributor_ids 非空时 query 值须在集合内才精确，否则回退 JWT 选中店铺/IN 集合）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "date_begin", required = false,
			description = "交易开始日期起（yyyy-MM-dd；与 date_end 成对；被 time_start_begin 覆盖）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "date_end", required = false,
			description = "交易开始日期止（yyyy-MM-dd；仅 date_begin 有值时生效；纯日期两端 → 当日 00:00:00–23:59:59 Asia/Shanghai）",
			schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "交易开始时间起（**覆盖 date_begin 组**；yyyy-MM-dd 或任意字符串字典序比较）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "交易开始时间止（仅 time_start_begin 有值时生效）",
			schema = @Schema(type = "string"), example = "2023-11-30")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（非空白且非 \"0\"/\"false\" → 1；@DataPass 拦截器对非豁免账号未获 datapass 授权时写同名 request 属性，属性真值同样触发；"
					+ "block=1 → mobile 前3+******+第10位起）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "order.trade.list")
	@DataPass
	@GetMapping(value = "/trade", name = "交易列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTradelist(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map) || map.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) attr;
		Map<String, Object> data = adminTradeListQueryService.getTradelist(jwt, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
