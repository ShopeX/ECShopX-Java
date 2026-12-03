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
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundErrorLogsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundErrorLogsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundErrorLogsResubmitActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundErrorLogsResubmitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRefundErrorLogsResubmitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.refund.RefundErrorLogsService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-退款错误日志", description = "退款错误列表/重提（orders refund error logs）")
@RestController("ordersAdminV1RefundErrorLogs")
@RequestMapping("/api/v1/trade/refunderrorlogs")
public class RefundErrorLogsController {

	private final RefundErrorLogsService refundErrorLogsService;

	public RefundErrorLogsController(RefundErrorLogsService refundErrorLogsService) {
		this.refundErrorLogsService = refundErrorLogsService;
	}

	@Operation(
			summary = "退款错误列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参仅 query（GET 不读 body）。"
							+ "过滤：JWT company_id（**null/空白 → IS NULL**；数字 eq；非数字字符串原样 eq）"
							+ "+ operator_type=merchant → merchant_id=JWT merchant_id；supplier → supplier_id=JWT operator_id（同宽松规则，忽略大小写）。"
							+ "distributor_id：query 原文（非空白且非 \"0\"）——JWT distributor_ids 集合空 → 原样 eq；集合非空 → query 须宽松命中集合"
							+ "（字符串等或 parseLong 等）才 eq，**不命中则不加过滤**；query 缺失且集合非空 → IN 集合。"
							+ "status：waiting → is_resubmit=false；is_resubmit → true；其他忽略。order_id：trim 非空白且非 \"0\" → 原样 eq。"
							+ "start_time+end_time：**须同时提供且均非空白非 \"0\"** → create_time ≥/≤（原文比较）。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（**parseInt 原样，无 <1 归一、无上限**）；排序 id DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list"
							+ "（行恒 14 键；data_json 存储 JSON 字符串原样不解码，见 OrdersRefundErrorLogsRow）。"
							+ "副作用：**无**（只读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径（过滤全宽松）。"
							+ "@Activated(trade.refunderrorlogs.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.refunderrorlogs.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 14 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRefundErrorLogsListSuccessEnvelopeDoc.class,
													OrdersRefundErrorLogsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "退款错误列表（行 14 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"company_id\":1,\"order_id\":202311010001,\"supplier_id\":0,\"wxa_appid\":\"wx1234567890\","
															+ "\"data_json\":\"{\\\"refund_bn\\\":1,\\\"company_id\\\":1}\",\"status\":\"FAIL\","
															+ "\"error_code\":\"REFUND_FAIL\",\"error_desc\":\"余额不足\",\"is_resubmit\":false,"
															+ "\"create_time\":1700000000,\"update_time\":null,\"merchant_id\":0,\"distributor_id\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.refunderrorlogs.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/非 Map 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（含 pageSize 负数 LIMIT）未捕获也走此形态。",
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
			description = "每页条数（缺省 20；**parseInt 原样，无 <1 归一、无上限**；0 → 空页，负数 → SQL 错误 500）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（原文 eq；空白/\"0\" 视为未传；JWT distributor_ids 非空时须宽松命中集合才生效，不命中不加过滤；未传且集合非空 → IN 集合）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "重提状态（waiting → is_resubmit=false；is_resubmit → true；其他值忽略）",
			schema = @Schema(type = "string", allowableValues = {"waiting", "is_resubmit"}), example = "waiting")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（trim 非空白且非 \"0\" → 原样精确匹配）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "start_time", required = false,
			description = "创建时间起（**须与 end_time 同时提供且均非空白非 \"0\"** → create_time ≥ 值，原文比较）",
			schema = @Schema(type = "string"), example = "1698768000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
			description = "创建时间止（须与 start_time 同时有效 → create_time ≤ 值，原文比较）",
			schema = @Schema(type = "string"), example = "1701360000")
	@Activated(routeAlias = "trade.refunderrorlogs.list")
	@GetMapping(value = "/list", name = "退款错误列表")
	public ApiResult<Map<String, Object>> getList(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) attr;
		return ApiResult.ok(refundErrorLogsService.getList(jwtMap, request));
	}

	@Operation(
			summary = "重新提交退款",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**方法不读 JWT**（company_id 取自错误日志 data_json，无方法级 401 路径，无公司归属校验）。"
							+ "入参仅 path id（trim；非 ^\\\\d{1,19}$ 或 ≤0 → BadRequest「参数错误」）。"
							+ "前置校验（全部经 OrdersAdminV1ExceptionAdvice → HTTP 200 + data.status_code=422）：查无 →「记录不存在」；"
							+ "data_json 缺失/解析失败/缺 refund_bn・company_id 或非正 →「参数错误」；退款单查无 →「退款单不存在」；"
							+ "支付完结异常单（refund_status=PAY_AFTER_CANCEL/DUP_PAY，或 PROCESSING+refund_type=1+无售后单+退运费 0）→"
							+ "「支付完结异常退款单不支持错误日志重提，请在退款单列表操作」。"
							+ "doRefund 重跑渠道退款（resubmit=true **跳过积分返还分支**）：trade_id 缺失/无 SUCCESS 交易 →「支付信息未找到！」；"
							+ "localpay →「0元订单不支持退款」；**渠道 FAIL 不阻断成功**（记新错误日志 + 退款单置 CHANGE 后照常返回）；"
							+ "退款单 UPDATE 0 行 →「退款单状态更新失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 14 键 = 更新后错误日志行回显"
							+ "（is_resubmit=true、update_time=当前秒；与列表行同构 OrdersRefundErrorLogsRow）；"
							+ "错误日志 UPDATE ≠1 行或重查为空 →「未查询到更新数据」。"
							+ "副作用：渠道退款调用 + 退款单 UPDATE（SUCCESS/CHANGE）+ 错误日志 UPDATE + TradeRefundFinish 事件/统计任务/Spring 事件发布"
							+ "+ adapay 订单流程日志（FAIL 时另记新错误日志）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(trade.refunderrorlogs.resubmit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.refunderrorlogs.resubmit")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键更新后错误日志行（渠道 FAIL 也走此形态）。"
								+ "业务失败：data.status_code=422（参数错误 / 记录不存在 / 退款单不存在 / 支付完结异常… / 支付信息未找到！ /"
								+ " 0元订单不支持退款 / 退款单状态更新失败 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRefundErrorLogsResubmitSuccessEnvelopeDoc.class,
													OrdersRefundErrorLogsResubmitBizFailEnvelopeDoc.class,
													OrdersRefundErrorLogsResubmitActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重提受理（data 14 键，is_resubmit=true）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"order_id\":202311010001,"
															+ "\"supplier_id\":0,\"wxa_appid\":\"wx1234567890\","
															+ "\"data_json\":\"{\\\"refund_bn\\\":1,\\\"company_id\\\":1}\",\"status\":\"FAIL\","
															+ "\"error_code\":\"REFUND_FAIL\",\"error_desc\":\"余额不足\",\"is_resubmit\":true,"
															+ "\"create_time\":1700000000,\"update_time\":1700003600,\"merchant_id\":0,\"distributor_id\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "日志查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"记录不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-abnormal",
											summary = "支付完结异常单隔离（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"支付完结异常退款单不支持错误日志重提，请在退款单列表操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.refunderrorlogs.resubmit】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。"
								+ "本方法不读 JWT，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；渠道调用异常已在 doRefund 内捕获记错误日志，"
								+ "其余 DB/事件异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "错误日志 ID（trim；须 ^\\d{1,19}$ 且 >0，否则嵌入 422「参数错误」；查无 →「记录不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "trade.refunderrorlogs.resubmit")
	@PutMapping(value = "/resubmit/{id}", name = "重新提交退款")
	public ApiResult<Map<String, Object>> resubmitRefund(@Parameter(hidden = true) @PathVariable("id") String id) {
		return ApiResult.ok(refundErrorLogsService.resubmitRefund(id));
	}
}
