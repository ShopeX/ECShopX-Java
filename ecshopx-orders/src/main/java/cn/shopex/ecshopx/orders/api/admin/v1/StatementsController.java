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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementConfirmActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementConfirmSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementDetailExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementDetailExportBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementDetailExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementSummarizedActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementSummarizedExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementSummarizedExportBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementSummarizedExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementSummarizedSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.StatementsAdminComfirmStatementService;
import cn.shopex.ecshopx.orders.service.admin.StatementsAdminExportDetailService;
import cn.shopex.ecshopx.orders.service.admin.StatementsAdminExportSummarizedService;
import cn.shopex.ecshopx.orders.service.admin.StatementsAdminGetDetailService;
import cn.shopex.ecshopx.orders.service.admin.StatementsAdminGetSummarizedService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-结算单", description = "结算汇总/明细/确认结算/导出（orders statements）")
@RestController("ordersAdminV1Statements")
@RequestMapping("/api/v1/statement")
public class StatementsController {

	private final StatementsAdminComfirmStatementService statementsAdminComfirmStatementService;
	private final StatementsAdminExportDetailService statementsAdminExportDetailService;
	private final StatementsAdminExportSummarizedService statementsAdminExportSummarizedService;
	private final StatementsAdminGetDetailService statementsAdminGetDetailService;
	private final StatementsAdminGetSummarizedService statementsAdminGetSummarizedService;

	public StatementsController(
			StatementsAdminComfirmStatementService statementsAdminComfirmStatementService,
			StatementsAdminExportDetailService statementsAdminExportDetailService,
			StatementsAdminExportSummarizedService statementsAdminExportSummarizedService,
			StatementsAdminGetDetailService statementsAdminGetDetailService,
			StatementsAdminGetSummarizedService statementsAdminGetSummarizedService) {
		this.statementsAdminComfirmStatementService = statementsAdminComfirmStatementService;
		this.statementsAdminExportDetailService = statementsAdminExportDetailService;
		this.statementsAdminExportSummarizedService = statementsAdminExportSummarizedService;
		this.statementsAdminGetDetailService = statementsAdminGetDetailService;
		this.statementsAdminGetSummarizedService = statementsAdminGetSummarizedService;
	}

	@Operation(
			summary = "结算汇总",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "过滤：company_id + merchant_type（**缺省 distributor**，真值可覆盖任意值）"
							+ "+ supplier_id（真值 → PHP floatval 前缀取整，非法 → 0）/distributor_id/merchant_id（真值且 parseLong 成功才精确，非法忽略；0 视为未传）"
							+ "+ statement_status（**ready → IN(ready,confirmed)**，其他值精确）"
							+ "+ start_time>（周期起）/end_time<（周期止）（真值且 parseLong 成功，超 int 夹边界，非数字忽略）。"
							+ "**JWT operator_type 越权收敛（覆盖请求过滤）**：distributor → 强制 distributor_id=JWT（缺省 0）；"
							+ "merchant → 强制 merchant_id=JWT（缺省 0）；supplier → 按 company_id+operator_id 查供应商得 supplier_id（缺失/查无 → 0）。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（<1 归缺省，无上限）；排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 total_count（int 截断）/list"
							+ "（行恒 28 键：Statements 25 键〔含 created/updated〕+ distributor_name/merchant_name/supplier_name〔查无空串〕，"
							+ "见 OrdersStatementSummarizedRow）"
							+ "+ total_statement_fee_ready/total_statement_fee_done（恒数字，SUM(statement_fee) 分，无匹配 0；"
							+ "合计仅按 company_id+merchant_type+operator 强制 ID 过滤，**不受**时间/状态/ID 请求过滤影响）。"
							+ "副作用：**无**（只读 + 名称/供应商 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(statement.summarized.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.summarized.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 total_count/list/total_statement_fee_ready/total_statement_fee_done（行 28 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementSummarizedSuccessEnvelopeDoc.class,
													OrdersStatementSummarizedActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结算汇总（行 28 键 + 两个合计）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"merchant_id\":0,\"supplier_id\":0,\"distributor_id\":1,\"merchant_type\":\"distributor\","
															+ "\"statement_no\":\"S202311010001\",\"order_num\":10,\"total_fee\":99000,\"freight_fee\":1000,"
															+ "\"intra_city_freight_fee\":0,\"rebate_fee\":500,\"refund_fee\":0,\"statement_fee\":97500,"
															+ "\"start_time\":1698768000,\"end_time\":1701360000,\"confirm_time\":1700000000,"
															+ "\"statement_time\":null,\"statement_status\":\"confirmed\",\"created\":1700000000,"
															+ "\"updated\":1700000000,\"point_fee\":0,\"refund_num\":0,\"refund_point\":0,\"refund_cost_fee\":0,"
															+ "\"distributor_name\":\"示例店铺\",\"merchant_name\":\"\",\"supplier_name\":\"\"}],"
															+ "\"total_statement_fee_ready\":97500,\"total_statement_fee_done\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无结算单（total_count=0，list []，合计 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],"
															+ "\"total_statement_fee_ready\":0,\"total_statement_fee_done\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.summarized.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；<1 归 1；非法归缺省）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；<1 归缺省；无上限）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（真值且 parseLong 成功才精确匹配；非法忽略；0/空白视为未传；JWT operator_type=distributor 时被 JWT 值覆盖）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "merchant_id", required = false,
			description = "商户 ID（真值且 parseLong 成功才精确匹配；非法忽略；0/空白视为未传；JWT operator_type=merchant 时被 JWT 值覆盖）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "supplier_id", required = false,
			description = "供应商 ID（真值 → PHP floatval 前缀取整，如 \"12abc\"→12，非法 → 0；0/空白视为未传；JWT operator_type=supplier 时被查表值覆盖）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "merchant_type", required = false,
			description = "结算主体类型（缺省 distributor；真值可覆盖为任意字符串精确匹配，如 supplier）",
			schema = @Schema(type = "string"), example = "distributor")
	@Parameter(in = ParameterIn.QUERY, name = "statement_status", required = false,
			description = "结算状态（ready → IN(ready,confirmed)；confirmed/done 等其他值精确匹配；0/空白视为未传）",
			schema = @Schema(type = "string"), example = "ready")
	@Parameter(in = ParameterIn.QUERY, name = "start_time", required = false,
			description = "结算周期起下限（Unix 秒；语句 start_time > 值；超 int 夹边界；非数字/0/空白忽略）",
			schema = @Schema(type = "string"), example = "1698768000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
			description = "结算周期止上限（Unix 秒；语句 end_time < 值；超 int 夹边界；非数字/0/空白忽略）",
			schema = @Schema(type = "string"), example = "1701360000")
	@Activated(routeAlias = "statement.summarized.get")
	@GetMapping(value = "/summarized", name = "结算汇总", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getSummarized(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "merchant_id", required = false) String merchantIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "supplier_id", required = false) String supplierIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "merchant_type", required = false) String merchantTypeRaw,
			@Parameter(hidden = true) @RequestParam(value = "statement_status", required = false) String statementStatusRaw,
			@Parameter(hidden = true) @RequestParam(value = "start_time", required = false) String startTimeRaw,
			@Parameter(hidden = true) @RequestParam(value = "end_time", required = false) String endTimeRaw) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		Long merchantIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("merchant_id"));
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		long operatorId = operatorIdObj == null ? 0L : operatorIdObj;

		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		if (distributorIdRaw != null) {
			params.put("distributor_id", distributorIdRaw);
		}
		if (merchantIdRaw != null) {
			params.put("merchant_id", merchantIdRaw);
		}
		if (supplierIdRaw != null) {
			params.put("supplier_id", supplierIdRaw);
		}
		if (merchantTypeRaw != null) {
			params.put("merchant_type", merchantTypeRaw);
		}
		if (statementStatusRaw != null) {
			params.put("statement_status", statementStatusRaw);
		}
		if (startTimeRaw != null) {
			params.put("start_time", startTimeRaw);
		}
		if (endTimeRaw != null) {
			params.put("end_time", endTimeRaw);
		}

		return ApiResult.ok(
				statementsAdminGetSummarizedService.getSummarized(
						companyId,
						operatorId,
						operatorType,
						distributorIdOrNull,
						merchantIdOrNull,
						params,
						pageRaw,
						pageSizeRaw));
	}

	@Operation(
			summary = "导出结算汇总",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_type/distributor_id/merchant_id/operator_id 宽松读。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 7 键（与结算汇总列表共用过滤器）："
							+ "merchant_type（**缺省 distributor**，真值覆盖任意值）、supplier_id（PHP floatval 前缀取整，非法 → 0）、"
							+ "distributor_id/merchant_id（parseLong 严格，非法忽略）、statement_status（**ready → IN(ready,confirmed)**，其他精确）、"
							+ "start_time>（周期起）/end_time<（周期止）（parseLong，int 夹边界，非数字忽略）；0/空白视为未传。"
							+ "**JWT operator_type 越权收敛（覆盖请求过滤）**：distributor → 强制 distributor_id=JWT（缺省 0）；"
							+ "merchant → 强制 merchant_id=JWT（缺省 0）；supplier → 按 company_id+operator_id 查供应商得 supplier_id（缺失/查无 → 0）。"
							+ "page/pageSize 不读取（导出全量）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；"
							+ "**无 count 闸门，0 条也入队成功**）。本方法无 BadRequest/Resource 路径（过滤全宽松）。"
							+ "副作用：供应商 lookup（supplier 会话）+ 导出任务入队"
							+ "（EXPORT_FILE_JOB_STATEMENTS_SUMMARIZED，**local profile SYNC 同步执行；否则 ASYNC Redis slow 队列**）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(statement.summarized.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.summarized.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出结算汇总请求体（7 键全可选；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersStatementSummarizedExportBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"merchant_type\":\"distributor\",\"supplier_id\":\"1\",\"distributor_id\":\"1\","
																			+ "\"merchant_id\":\"0\",\"statement_status\":\"ready\","
																			+ "\"start_time\":\"1698768000\",\"end_time\":\"1701360000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（0 条也成功）。"
								+ "本方法无 BadRequest/Resource 路径（过滤全宽松）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementSummarizedExportSuccessEnvelopeDoc.class,
													OrdersStatementSummarizedExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.summarized.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；入队/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "statement.summarized.export")
	@PostMapping(value = "/summarized/export", name = "导出结算汇总", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> exportSummarized(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		Long merchantIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("merchant_id"));
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		long operatorId = operatorIdObj == null ? 0L : operatorIdObj;

		statementsAdminExportSummarizedService.exportSummarized(
				companyId, operatorId, operatorType, distributorIdOrNull, merchantIdOrNull, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "确认结算",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_type/distributor_id/merchant_id/operator_id 宽松读。"
							+ "path statement_id：trim 空白 → 嵌入 422「参数格式错误」；非数字 → 422「结算单不存在」。"
							+ "**角色语义**：admin/staff → 须当前 confirmed（否则 422「商家未确认」）→ 置 done+statement_time（全租户范围）；"
							+ "distributor/merchant/supplier → 须当前 ready（否则 422「已确认」）→ 置 confirmed+confirm_time"
							+ "（范围分别 distributor_id/merchant_id/按 operator_id 查 supplier.id）；其他 operator_type → 422「没有权限操作」。"
							+ "已 done → 422「已结算」；角色维度查无 → 422「结算单不存在」；UPDATE 0 行/重查无 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=确认后重查结算单行（恒 23 键，见 OrdersStatementRow）。"
							+ "副作用：UPDATE statements 状态+时间（无 @Transactional，单条 UPDATE）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(statement.confirm.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.confirm.post")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=确认后结算单（23 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：参数格式错误 / 结算单不存在 /"
								+ " 已结算 / 商家未确认 / 已确认 / 没有权限操作 / 未查询到更新数据。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementConfirmSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersStatementConfirmActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认成功（data 23 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"merchant_id\":0,"
															+ "\"distributor_id\":1,\"statement_no\":\"S202311010001\",\"order_num\":10,"
															+ "\"total_fee\":99000,\"freight_fee\":1000,\"intra_city_freight_fee\":0,\"rebate_fee\":500,"
															+ "\"refund_fee\":0,\"statement_fee\":97500,\"start_time\":1698768000,\"end_time\":1701360000,"
															+ "\"supplier_id\":0,\"merchant_type\":\"distributor\",\"point_fee\":0,\"refund_num\":0,"
															+ "\"refund_point\":0,\"refund_cost_fee\":0,\"confirm_time\":1700000000,"
															+ "\"statement_time\":null,\"statement_status\":\"confirmed\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "结算单查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"结算单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-confirmed",
											summary = "平台结算但商家未确认（嵌入 422）",
											value = "{\"data\":{\"message\":\"商家未确认\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-done",
											summary = "已结算（嵌入 422）",
											value = "{\"data\":{\"message\":\"已结算\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.confirm.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务「没有权限操作」不走本形态（HTTP 200 嵌入 422）。",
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
	@Parameter(in = ParameterIn.PATH, name = "statement_id", required = true,
			description = "结算单 ID（trim 空白 → 422「参数格式错误」；非数字 → 422「结算单不存在」；角色维度查无同文案）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "statement.confirm.post")
	@PostMapping(value = "/confirm/{statement_id}", name = "确认结算", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> comfirmStatement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("statement_id") String statementId) {
		long statementIdLong = parseStatementIdPath(statementId);
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		Long merchantIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("merchant_id"));
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		long operatorId = operatorIdObj == null ? 0L : operatorIdObj;

		Map<String, Object> data =
				statementsAdminComfirmStatementService.comfirmStatement(
						companyId,
						statementIdLong,
						operatorType,
						distributorIdOrNull,
						merchantIdOrNull,
						operatorId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "结算明细",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_type/distributor_id/merchant_id/operator_id 宽松读。"
							+ "path statement_id：**原串字符串匹配 statement_id 列**（无数值校验；非数字/查无 → 空结果不报错）。"
							+ "过滤 query：start_time/end_time（真值且可 parseLong → created >/&lt;；超 int 夹边界；非数字忽略）、"
							+ "order_id（真值 → CAST LIKE 模糊，转义）；角色维度：distributor/merchant/supplier 会话分别加 "
							+ "distributor_id/merchant_id/supplier_id（supplier 按 operator_id 查 supplier.id）；admin/staff 全租户。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（<1 归缺省，**无上限**）；无显式排序。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int 截断）/list"
							+ "（行恒 29 键：25 存储键 + distributor_name/merchant_name/supplier_name〔查无空串〕+ "
							+ "**end_time 双形态**〔订单完成时间字符串 yyyy-MM-dd HH:mm:ss 或 int 0〕，见 OrdersStatementDetailRow）。"
							+ "副作用：**无**（只读 statement_details + 名称/订单 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(statement.detail.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.detail.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 29 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementDetailSuccessEnvelopeDoc.class,
													OrdersStatementDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结算明细（行 29 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"merchant_id\":0,\"supplier_id\":0,\"distributor_id\":1,\"statement_id\":1,"
															+ "\"statement_no\":\"S202311010001\",\"order_id\":202311010001,\"total_fee\":9900,"
															+ "\"freight_fee\":100,\"intra_city_freight_fee\":0,\"rebate_fee\":50,\"refund_fee\":0,"
															+ "\"statement_fee\":9750,\"pay_type\":\"wxpayjs\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"num\":2,\"item_fee\":9800,\"commission_fee\":0,\"cost_fee\":0,\"point_fee\":0,"
															+ "\"refund_num\":0,\"refund_point\":0,\"refund_cost_fee\":0,\"distributor_name\":\"示例店铺\","
															+ "\"merchant_name\":\"\",\"supplier_name\":\"\",\"end_time\":\"2023-11-01 12:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无明细（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.detail.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.PATH, name = "statement_id", required = true,
			description = "结算单 ID（**原串字符串匹配**，无数值校验；非数字/查无 → 空结果）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；<1 归 1；非法归缺省）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；<1 归缺省；**无上限**）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "start_time", required = false,
			description = "创建时间起（真值且可 parseLong → created > 值；超 int 夹边界；非数字忽略）",
			schema = @Schema(type = "string"), example = "1698768000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
			description = "创建时间止（created < 值；同 start_time 解析）", schema = @Schema(type = "string"), example = "1701360000")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（真值 → CAST LIKE 模糊匹配，%/_/\\\\ 转义）", schema = @Schema(type = "string"), example = "20231101")
	@Activated(routeAlias = "statement.detail.get")
	@GetMapping(value = "/detail/{statement_id}", name = "结算明细", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("statement_id") String statementId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "start_time", required = false) String startTimeRaw,
			@Parameter(hidden = true) @RequestParam(value = "end_time", required = false) String endTimeRaw,
			@Parameter(hidden = true) @RequestParam(value = "order_id", required = false) String orderIdRaw) {
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		Long merchantIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("merchant_id"));
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		long operatorId = operatorIdObj == null ? 0L : operatorIdObj;

		Map<String, Object> data =
				statementsAdminGetDetailService.getDetail(
						companyId,
						statementId,
						operatorType,
						distributorIdOrNull,
						merchantIdOrNull,
						operatorId,
						startTimeRaw,
						endTimeRaw,
						orderIdRaw,
						pageRaw,
						pageSizeRaw);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "导出结算明细",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_type/distributor_id/merchant_id/operator_id 宽松读。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 3 键："
							+ "statement_id（真值且 parseLong>0 才生效，**非法/≤0 静默忽略**；有效 → 按结算单 merchant_type 导出〔查无缺省 distributor〕；"
							+ "缺失 → merchant_type=distributor）、start_time/end_time（真值且可 parseLong → created >/&lt;；超 int 夹边界；非数字忽略）。"
							+ "角色维度：distributor/merchant/supplier 会话分别加 distributor_id/merchant_id/supplier_id"
							+ "（supplier 按 operator_id 查 supplier.id）；admin/staff 全租户。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；"
							+ "**无 count 闸门，0 条也入队成功**）。"
							+ "副作用：结算单 merchant_type 查询 + 供应商 lookup + 导出任务入队"
							+ "（EXPORT_FILE_JOB_STATEMENTS_DETAIL，**local profile SYNC 同步执行；否则 ASYNC Redis slow 队列**）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(statement.detail.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.detail.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出结算明细请求体（3 键全可选；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersStatementDetailExportBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"statement_id\":1,\"start_time\":\"1698768000\",\"end_time\":\"1701360000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（0 条也成功）。"
								+ "本方法无 BadRequest/Resource 路径（过滤全宽松）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementDetailExportSuccessEnvelopeDoc.class,
													OrdersStatementDetailExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.detail.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；local 同步导出异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "statement.detail.export")
	@PostMapping(value = "/detail/export", name = "导出结算明细", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> exportDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		Long merchantIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("merchant_id"));
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		long operatorId = operatorIdObj == null ? 0L : operatorIdObj;

		statementsAdminExportDetailService.exportDetail(
				companyId, operatorId, operatorType, distributorIdOrNull, merchantIdOrNull, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	private static long parseStatementIdPath(String statementId) {
		String tid = statementId == null ? "" : statementId.trim();
		if (tid.isEmpty()) {
			throw new BadRequestException("参数格式错误");
		}
		try {
			return Long.parseLong(tid);
		} catch (NumberFormatException e) {
			throw new ResourceException("结算单不存在");
		}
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
}
