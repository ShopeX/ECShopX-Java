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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryListsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryListsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryProcessListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryProcessListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryListsService;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryProcessLogListService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-发货单", description = "发货单列表/订单物流日志（orders admin delivery）；admin JWT（@AdminAuth，Operator JWT company_id）")
@RestController("ordersAdminV1Delivery")
@RequestMapping("/api/v1")
public class DeliveryController {

	private final AdminDeliveryListsService adminDeliveryListsService;
	private final AdminDeliveryProcessLogListService adminDeliveryProcessLogListService;

	public DeliveryController(
			AdminDeliveryListsService adminDeliveryListsService,
			AdminDeliveryProcessLogListService adminDeliveryProcessLogListService) {
		this.adminDeliveryListsService = adminDeliveryListsService;
		this.adminDeliveryProcessLogListService = adminDeliveryProcessLogListService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "发货单列表",
			operationId = "order.delivery.lists",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "operator_type/operator_id 宽松读取（supplier 会话按 supplier_id=operator_id 过滤，超 int 范围 → -1 → 空结果）。"
							+ "入参仅 query order_id（可选，三态）：**缺失/空白 → 查 order_id IS NULL 的发货单**；数字 → 精确匹配；非数字 → 按 0 匹配（通常空结果）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为发货单行数组：行恒 17 键 + **条件键 supplier_name**"
							+ "（仅 supplier_id>0 的行追加，supplier 查无 → 空串）；delivery_time 为格式化字符串 yyyy-MM-dd HH:mm:ss（Asia/Shanghai，null 按 0）；"
							+ "无匹配 → []。"
							+ "**只读**：SELECT orders_delivery + 条件 SELECT supplier；无 DB 写/异步/第三方调用；GET 不触发 @ShopLog 操作员日志。"
							+ "本方法无 BadRequest/Resource 路径（**无嵌入 422**）；失败仅 @Activated(order.delivery.lists)"
							+ "（HTTP 200 嵌入 500 + code 400500/400002/42014）、真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 发货单行数组（行恒 17 键 + 条件键 supplier_name；无匹配 → []）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryListsSuccessEnvelopeDoc.class,
													OrdersDeliveryListsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发货单行（含条件键 supplier_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"orders_delivery_id\":1,\"company_id\":1,"
															+ "\"supplier_id\":1,\"order_id\":202311010001,\"user_id\":1,\"delivery_corp\":\"SF\","
															+ "\"delivery_corp_name\":\"顺丰\",\"delivery_code\":\"SF1234567890\","
															+ "\"delivery_time\":\"2023-11-14 22:13:20\",\"delivery_corp_source\":\"kuaidi100\","
															+ "\"receiver_mobile\":\"13800000000\",\"package_type\":\"batch\",\"created\":1700000000,"
															+ "\"updated\":1700000000,\"self_delivery_operator_id\":0,\"delivery_remark\":\"已打包\","
															+ "\"delivery_pics\":\"[]\",\"supplier_name\":\"示例供应商\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配发货单（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.delivery.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "order.delivery.lists")
	@GetMapping(value = "/delivery/lists", name = "发货单列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<List<LinkedHashMap<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
					description = "订单号（可选，三态：缺失/空白 → 查 order_id IS NULL 的发货单；数字 → 精确匹配；非数字 → 按 0 匹配，通常空结果）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		return ApiResult.ok(
				adminDeliveryListsService.lists(
						companyId, operatorType == null ? "" : operatorType, operatorId, orderIdParam));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "订单物流日志",
			operationId = "delivery.process.list",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "operator_type/operator_id 宽松读取（supplier 会话 delivery_list 按 supplier_id=operator_id 过滤）。"
							+ "入参仅 query order_id（**业务必填**：缺失/空白 → 422「订单不存在」；非数字按 0 查、查无 → 同文案）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键："
							+ "delivery_list（发货单行数组，行恒 17 键 + 条件键 supplier_name，同 order.delivery.lists）+ "
							+ "logs（物流时间线数组，节点恒 5 键 time/msg/level/delivery_remark/pics，按 time 升序；"
							+ "恒「买家已下单」；trade 有效 → 「买家已付款」；dada → 「商家已接单」+同城配送日志〔level 1〕；"
							+ "merchant → is_show 自配送日志〔level 1，delivery_remark/pics 取日志值〕；其余 → 「商家已发货」/「物流信息修改」；"
							+ "end_time>0 → 「收货人确认签收」，dada_status=10 → 「未妥投」；文案经敏感字段解密）。"
							+ "**只读**：SELECT orders_delivery/supplier/normal_orders/trade/normal_orders_rel_dada/order_process_log；"
							+ "无 DB 写/异步/第三方调用；GET 不触发 @ShopLog 操作员日志。"
							+ "业务失败仅嵌入 422「订单不存在」；@Activated(delivery.process.list) 失败 → HTTP 200 + data.status_code=500 + "
							+ "data.code（400500/400002/42014）；真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 delivery_list + logs（时间线节点恒 5 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：订单不存在。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDeliveryProcessListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDeliveryProcessListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "物流日志（delivery_list 行 + logs 时间线）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"delivery_list\":[{\"orders_delivery_id\":1,"
															+ "\"company_id\":1,\"supplier_id\":0,\"order_id\":202311010001,\"user_id\":1,"
															+ "\"delivery_corp\":\"SF\",\"delivery_corp_name\":\"顺丰\",\"delivery_code\":\"SF1234567890\","
															+ "\"delivery_time\":\"2023-11-14 22:13:20\",\"delivery_corp_source\":\"kuaidi100\","
															+ "\"receiver_mobile\":\"13800000000\",\"package_type\":\"batch\",\"created\":1700000000,"
															+ "\"updated\":1700000000,\"self_delivery_operator_id\":0,\"delivery_remark\":\"已打包\","
															+ "\"delivery_pics\":\"[]\"}],\"logs\":[{\"time\":1700000000,\"msg\":\"买家已下单\",\"level\":0,"
															+ "\"delivery_remark\":\"\",\"pics\":[]},{\"time\":1700000100,\"msg\":\"商家已发货\",\"level\":0,"
															+ "\"delivery_remark\":\"\",\"pics\":[]}]}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "订单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【delivery.process.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "delivery.process.list")
	@GetMapping(value = "/delivery/process/list", name = "订单物流日志", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<LinkedHashMap<String, Object>> processLogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "order_id", required = true,
					description = "订单号（**业务必填**；缺失/空白 → 嵌入 422「订单不存在」；非数字按 0 查、查无 → 同文案）",
					schema = @Schema(type = "string"), example = "202311010001")
			@RequestParam(name = "order_id", required = false) String orderIdParam) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String operatorType = "";
		if (attr instanceof Map<?, ?> jwt) {
			operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		}
		long operatorId = readOperatorIdFromJwt(request);
		return ApiResult.ok(
				adminDeliveryProcessLogListService.processLogList(
						companyId, operatorType == null ? "" : operatorType, operatorId, orderIdParam));
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static long readOperatorIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			return 0L;
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object op = jwt.get("operator_id");
		if (op == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(op).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
