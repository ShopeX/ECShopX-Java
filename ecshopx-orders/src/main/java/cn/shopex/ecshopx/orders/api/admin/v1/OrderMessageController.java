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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageNewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageNewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersMessageUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.service.WorkWechatMessageService;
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
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-店务消息", description = "企业微信店务通知未读数/列表/已读更新（orders work wechat message）")
@RestController("ordersAdminV1OrderMessage")
@RequestMapping("/api/v1/order/message")
public class OrderMessageController {

	private final WorkWechatMessageService workWechatMessageService;

	public OrderMessageController(WorkWechatMessageService workWechatMessageService) {
		this.workWechatMessageService = workWechatMessageService;
	}

	@Operation(
			summary = "店务未读消息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map、company_id 或 operator_id 缺失/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "入参仅 query/form（GET 不读 body）：distributor_id **必填**（缺失 → 嵌入 422「店铺编号必填」；"
							+ "严格 parseLong，非数字 → 422「店铺编号类型错误」；0=平台自营）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 7 键 num_type_1/2/3（各类型 is_read=0 未读数）+"
							+ " date_type_1/2/3（各类型最新消息日期 MM月dd日，Asia/Shanghai，**不限已读**，无消息 → 空串）+ is_empty（全 0 且全空白 → 1）。"
							+ "过滤：distributor_id+company_id+operator_id+msg_type（1 售后/2 待发货/3 未妥投；company/operator 取 JWT）。"
							+ "副作用：**无**（只读 SELECT work_wechat_message）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(order.message.new) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.message.new")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 7 键 num_type_1/2/3 + date_type_1/2/3 + is_empty。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（店铺编号必填 / 店铺编号类型错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersMessageNewSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersMessageNewActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "未读统计成功（data 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"num_type_1\":2,\"num_type_2\":5,\"num_type_3\":0,"
															+ "\"date_type_1\":\"11月15日\",\"date_type_2\":\"11月16日\",\"date_type_3\":\"\",\"is_empty\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无任何消息（is_empty=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"num_type_1\":0,\"num_type_2\":0,\"num_type_3\":0,"
															+ "\"date_type_1\":\"\",\"date_type_2\":\"\",\"date_type_3\":\"\",\"is_empty\":1}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺编号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.message.new】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id/operator_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = true,
			description = "店铺 ID（**必填**；严格 parseLong，非数字 → 422「店铺编号类型错误」；0=平台自营）",
			schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Activated(routeAlias = "order.message.new")
	@GetMapping(value = "/new", name = "店务未读消息")
	public ApiResult<Map<String, Object>> getNewInfo(@Parameter(hidden = true) HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));

		Object distributorObj = merged.get("distributor_id");
		if (distributorObj == null) {
			throw new BadRequestException("店铺编号必填");
		}
		long distributorId = parseLongStrict(distributorObj, "店铺编号类型错误");

		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		Map<String, Object> data = workWechatMessageService.getNewInfo(companyId, operatorId, distributorId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "店务消息列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map、company_id 或 operator_id 缺失/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "入参仅 query/form（GET 不读 body）：msg_type/distributor_id/page/pageSize **均必填**（缺失 → 嵌入 422"
							+ "「消息类型必填」/「店铺编号必填」/「页码必填」/「每页数量必填」；非数字 → 422「消息类型参数类型错误」/「店铺编号类型错误」/"
							+ "「页码类型错误」/「每页数量类型错误」）；id 可选游标（null/空白/\"0\"/0/false → 忽略；非数字 → 422「消息id类型错误」；>0 → id<游标 过滤）。"
							+ "过滤：distributor_id+company_id+operator_id+msg_type 精确匹配（company/operator 取 JWT）；id DESC；"
							+ "pageSize>0 → Page(page,pageSize)（page 无 <1 归一，≤0 时 OFFSET 0）；**pageSize≤0 → 全量不分页**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 9 键，见 OrdersMessageListRow；total=0 → []）。"
							+ "副作用：**无**（只读 SELECT work_wechat_message）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(order.message.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.message.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（消息类型必填 / 消息类型参数类型错误 /"
								+ " 店铺编号必填 / 店铺编号类型错误 / 页码必填 / 页码类型错误 / 每页数量必填 / 每页数量类型错误 / 消息id类型错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersMessageListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersMessageListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键，行 9 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":25,\"list\":[{\"id\":101,"
															+ "\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"msg_type\":2,"
															+ "\"content\":\"{\\\"orderId\\\":\\\"202311010001\\\"}\",\"add_time\":1700000000,"
															+ "\"is_read\":0,\"up_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无消息（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-msgtype",
											summary = "msg_type 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"消息类型必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"页码类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.message.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id/operator_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "msg_type", required = true,
			description = "消息类型（**必填**；1 售后订单 / 2 待发货订单 / 3 未妥投订单；严格 parseInt，非数字 → 422「消息类型参数类型错误」）",
			schema = @Schema(type = "integer"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = true,
			description = "店铺 ID（**必填**；严格 parseLong，非数字 → 422「店铺编号类型错误」；0=平台自营）",
			schema = @Schema(type = "integer", format = "int64"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**；严格 parseInt；无 <1 归一，≤0 时 OFFSET 0；pageSize≤0 时忽略分页）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页数量（**必填**；严格 parseInt；**≤0 → 全量不分页**）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "消息 ID 游标（可选；null/空白/\"0\"/0/false → 忽略；非数字 → 422「消息id类型错误」；>0 → 仅返回 id<该值 的行）",
			schema = @Schema(type = "integer", format = "int64"), example = "100")
	@Activated(routeAlias = "order.message.list")
	@GetMapping(value = "/list", name = "店务消息列表")
	public ApiResult<Map<String, Object>> getList(@Parameter(hidden = true) HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));

		Object msgTypeObj = merged.get("msg_type");
		if (msgTypeObj == null) {
			throw new BadRequestException("消息类型必填");
		}
		int msgType = parseIntStrict(msgTypeObj, "消息类型参数类型错误");

		Object distributorObj = merged.get("distributor_id");
		if (distributorObj == null) {
			throw new BadRequestException("店铺编号必填");
		}
		long distributorId = parseLongStrict(distributorObj, "店铺编号类型错误");

		Object pageObj = merged.get("page");
		if (pageObj == null) {
			throw new BadRequestException("页码必填");
		}
		int page = parseIntStrict(pageObj, "页码类型错误");

		Object pageSizeObj = merged.get("pageSize");
		if (pageSizeObj == null) {
			throw new BadRequestException("每页数量必填");
		}
		int pageSize = parseIntStrict(pageSizeObj, "每页数量类型错误");

		Long cursorLt = null;
		Object idObj = merged.get("id");
		if (!isEmptyForMessageGate(idObj)) {
			long idVal = parseLongStrict(idObj, "消息id类型错误");
			if (idVal > 0) {
				cursorLt = idVal;
			}
		}

		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		Map<String, Object> data = workWechatMessageService.getList(
				companyId, operatorId, msgType, distributorId, cursorLt, page, pageSize);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "更新消息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map、company_id 或 operator_id 缺失/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。"
							+ "入参双通道：merged=query/form 参数先入 + @FlexibleBody body 后入（**同名键 body 覆盖 query/form**）。"
							+ "msg_type/distributor_id **必填**（缺失 → 嵌入 422「消息类型必填」/「店铺编号必填」；非数字 → 422「消息类型参数类型错误」/「店铺编号类型错误」）；"
							+ "order_id/after_sales_bn/is_all_read **至少一个有效值**（null/空白/\"0\"/0/false/空集合无效；全无效 → 422「缺少参数」）。"
							+ "order_id/after_sales_bn 有效 → content LIKE 定向片段（orderId/afterSalesBn JSON 键匹配，\\\\ % _ 转义；"
							+ "**同时有效时 after_sales_bn 覆盖 order_id**）；仅 is_all_read 有效 → 整批标记。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 result（固定「更新成功」；0 行匹配也返回成功）。"
							+ "副作用：UPDATE work_wechat_message SET is_read=1/up_time=当前秒 WHERE msg_type+company_id+operator_id+"
							+ "distributor_id+is_read=0（+ 可选 content LIKE；无 @Transactional，不校验订单存在性）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.message.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.message.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新消息请求体（msg_type/distributor_id 必填 + order_id/after_sales_bn/is_all_read 至少一个；可经 query/form 传递，JSON body 同名键覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersMessageUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "by-order",
														summary = "按订单号标记已读",
														value = "{\"msg_type\":2,\"distributor_id\":0,\"order_id\":\"202311010001\"}"),
												@ExampleObject(
														name = "all-read",
														summary = "整批标记已读",
														value = "{\"msg_type\":2,\"distributor_id\":0,\"is_all_read\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 result=「更新成功」。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（消息类型必填 / 消息类型参数类型错误 /"
								+ " 店铺编号必填 / 店铺编号类型错误 / 缺少参数）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersMessageUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersMessageUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "标记已读成功（data result）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":\"更新成功\"}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "三键全无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-msgtype",
											summary = "msg_type 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"消息类型参数类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.message.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id/operator_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.message.update")
	@PostMapping(value = "/update", name = "更新消息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateMsg(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object msgTypeObj = merged.get("msg_type");
		if (msgTypeObj == null) {
			throw new BadRequestException("消息类型必填");
		}
		int msgType = parseIntStrict(msgTypeObj, "消息类型参数类型错误");

		Object distributorObj = merged.get("distributor_id");
		if (distributorObj == null) {
			throw new BadRequestException("店铺编号必填");
		}
		long distributorId = parseLongStrict(distributorObj, "店铺编号类型错误");

		if (isEmptyForMessageGate(merged.get("order_id"))
				&& isEmptyForMessageGate(merged.get("after_sales_bn"))
				&& isEmptyForMessageGate(merged.get("is_all_read"))) {
			throw new BadRequestException("缺少参数");
		}

		String fragment = null;
		if (!isEmptyForMessageGate(merged.get("order_id"))) {
			fragment = "\"orderId\":\"" + escapeLikeMeta(String.valueOf(merged.get("order_id"))) + "\"";
		}
		if (!isEmptyForMessageGate(merged.get("after_sales_bn"))) {
			fragment = "\"afterSalesBn\":\"" + escapeLikeMeta(String.valueOf(merged.get("after_sales_bn"))) + "\"";
		}

		long companyId = readCompanyIdFromJwt(request);
		long operatorId = readOperatorIdFromJwt(request);
		int up = (int) (System.currentTimeMillis() / 1000);
		workWechatMessageService.updateMsg(companyId, operatorId, msgType, distributorId, fragment, up);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("result", "更新成功");
		return ApiResult.ok(data);
	}

	private static int parseIntStrict(Object v, String typeMsg) {
		if (v instanceof Number n) {
			return n.intValue();
		}
		if (v instanceof String s) {
			try {
				return Integer.parseInt(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException(typeMsg);
			}
		}
		throw new BadRequestException(typeMsg);
	}

	private static long parseLongStrict(Object v, String typeMsg) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException(typeMsg);
			}
		}
		throw new BadRequestException(typeMsg);
	}

	private static boolean isEmptyForMessageGate(Object value) {
		if (value == null) {
			return true;
		}
		if (value instanceof String s) {
			String t = s.trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (value instanceof Number n) {
			return n.intValue() == 0;
		}
		if (value instanceof Boolean b) {
			return !b;
		}
		if (value instanceof Collection<?> c) {
			return c.isEmpty();
		}
		return false;
	}

	private static String escapeLikeMeta(String raw) {
		if (raw == null) {
			return "";
		}
		if (raw.isEmpty()) {
			return "";
		}
		return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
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
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object operatorIdObj = jwt.get("operator_id");
		if (operatorIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
