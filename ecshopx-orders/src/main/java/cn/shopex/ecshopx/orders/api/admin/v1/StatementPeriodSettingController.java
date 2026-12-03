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
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementPeriodDefaultActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementPeriodDefaultSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementPeriodDistributorActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersStatementPeriodDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.StatementPeriodSettingAdminGetDefaultSettingService;
import cn.shopex.ecshopx.orders.service.admin.StatementPeriodSettingAdminGetDistributorSettingService;
import cn.shopex.ecshopx.orders.service.admin.StatementPeriodSettingAdminGetSupplierSettingService;
import cn.shopex.ecshopx.orders.service.admin.StatementPeriodSettingAdminSaveSettingService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-结算周期设置", description = "默认/店铺/供应商结算周期查询与保存（orders statement period）")
@RestController("ordersAdminV1StatementPeriodSetting")
@RequestMapping("/api/v1/statement/period")
public class StatementPeriodSettingController {

	private final StatementPeriodSettingAdminSaveSettingService statementPeriodSettingAdminSaveSettingService;
	private final StatementPeriodSettingAdminGetDefaultSettingService statementPeriodSettingAdminGetDefaultSettingService;
	private final StatementPeriodSettingAdminGetDistributorSettingService
			statementPeriodSettingAdminGetDistributorSettingService;
	private final StatementPeriodSettingAdminGetSupplierSettingService
			statementPeriodSettingAdminGetSupplierSettingService;

	public StatementPeriodSettingController(
			StatementPeriodSettingAdminSaveSettingService statementPeriodSettingAdminSaveSettingService,
			StatementPeriodSettingAdminGetDefaultSettingService statementPeriodSettingAdminGetDefaultSettingService,
			StatementPeriodSettingAdminGetDistributorSettingService
					statementPeriodSettingAdminGetDistributorSettingService,
			StatementPeriodSettingAdminGetSupplierSettingService
					statementPeriodSettingAdminGetSupplierSettingService) {
		this.statementPeriodSettingAdminSaveSettingService = statementPeriodSettingAdminSaveSettingService;
		this.statementPeriodSettingAdminGetDefaultSettingService = statementPeriodSettingAdminGetDefaultSettingService;
		this.statementPeriodSettingAdminGetDistributorSettingService =
				statementPeriodSettingAdminGetDistributorSettingService;
		this.statementPeriodSettingAdminGetSupplierSettingService =
				statementPeriodSettingAdminGetSupplierSettingService;
	}

	@Operation(
			summary = "默认结算周期",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "merchant_type 可选（**键缺失 → distributor**；键存在含空白原值参与匹配）。"
							+ "查询：company_id+distributor_id=0+merchant_type，updated DESC 首条。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 7 键"
							+ "（period **解码数组 [周期数, 单位 day/week/month]**，null/空/解码失败 → null）；未配置 → **[]**（仍 200）。"
							+ "副作用：**无**（只读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(statement.period.default.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.period.default.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=默认周期（7 键）或 **[]**（未配置）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementPeriodDefaultSuccessEnvelopeDoc.class,
													OrdersStatementPeriodDefaultActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认周期命中（data 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"merchant_id\":0,"
															+ "\"distributor_id\":0,\"period\":[7,\"day\"],\"supplier_id\":0,\"merchant_type\":\"distributor\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（data []，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.period.default.setting.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "merchant_type", required = false,
			description = "结算主体类型（**键缺失 → distributor**；键存在含空白原值匹配；如 distributor/merchant/supplier）",
			schema = @Schema(type = "string"), example = "distributor")
	@Activated(routeAlias = "statement.period.default.setting.get")
	@GetMapping(value = "/default/setting", name = "默认结算周期")
	public ApiResult<Object> getDefaultSetting(@Parameter(hidden = true) HttpServletRequest request) {
		String raw = request.getParameter("merchant_type");
		String merchantType = (raw == null) ? "distributor" : raw;
		long companyId = readCompanyIdFromJwt(request);
		Object data = statementPeriodSettingAdminGetDefaultSettingService.getDefaultSetting(companyId, merchantType);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "店铺结算周期",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "过滤：company_id + merchant_type=distributor + **distributor_id>0（排除默认设置）**；"
							+ "distributor_id/merchant_id 真值且 parseLong>0 才精确匹配（非法/≤0 忽略）。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（<1 归缺省，无上限）；无显式排序。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int 截断）/list"
							+ "（行恒 11 键：9 存储键〔period 解码数组 [周期数, day/week/month]〕+ distributor_name/merchant_name〔查无空串〕，"
							+ "见 OrdersStatementPeriodDistributorRow）。"
							+ "副作用：**无**（只读 + 名称 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(statement.period.distributor.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "statement.period.distributor.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 11 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersStatementPeriodDistributorSuccessEnvelopeDoc.class,
													OrdersStatementPeriodDistributorActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "店铺周期列表（行 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":2,\"company_id\":1,"
															+ "\"merchant_id\":0,\"distributor_id\":1,\"supplier_id\":0,\"merchant_type\":\"distributor\","
															+ "\"period\":[15,\"day\"],\"created\":1700000000,\"updated\":1700000000,"
															+ "\"distributor_name\":\"示例店铺\",\"merchant_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无设置（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【statement.period.distributor.setting.get】\","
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
			description = "店铺 ID（真值且 parseLong>0 才精确匹配；非法/≤0 忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "merchant_id", required = false,
			description = "商户 ID（真值且 parseLong>0 才精确匹配；非法/≤0 忽略）", schema = @Schema(type = "string"), example = "0")
	@Activated(routeAlias = "statement.period.distributor.setting.get")
	@GetMapping(value = "/distributor/setting", name = "店铺结算周期")
	public ApiResult<Map<String, Object>> getDistributorSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data =
				statementPeriodSettingAdminGetDistributorSettingService.getDistributorSetting(
						companyId,
						request.getParameter("page"),
						request.getParameter("pageSize"),
						request.getParameter("distributor_id"),
						request.getParameter("merchant_id"));
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "statement.period.supplier.setting.get")
	@GetMapping(value = "/supplier/setting", name = "供应商结算周期")
	public ApiResult<Map<String, Object>> getSupplierSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data =
				statementPeriodSettingAdminGetSupplierSettingService.getSupplierSetting(
						companyId,
						request.getParameter("page"),
						request.getParameter("pageSize"),
						request.getParameter("supplier_name"),
						request.getParameter("supplier_id"));
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "statement.period.setting.set")
	@PostMapping(value = "/setting", name = "保存结算周期", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> saveSetting(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ApiResult.ok(
				statementPeriodSettingAdminSaveSettingService.saveSetting(readCompanyIdFromJwt(request), merged));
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
