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
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.ActivatedRequestAttributes;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsListRowDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsQinglongcodeInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsQinglongcodeSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsQinglongcodeSetBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyLogisticsQinglongcodeSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeLogisticsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeLogisticsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminCreateService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminDeleteService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminListService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsTradeListService;
import cn.shopex.ecshopx.orders.service.kdniao.KdniaoQinglongSettingAdminService;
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
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "管理端-公司物流", description = "公司物流关联创建/删除/列表/可用物流/青龙编码（orders company logistics）")
@RestController("ordersAdminV1CompanyRelLogistics")
@RequestMapping("/api/v1")
public class CompanyRelLogisticsController {

	private final CompanyRelLogisticsAdminCreateService companyRelLogisticsAdminCreateService;
	private final CompanyRelLogisticsAdminDeleteService companyRelLogisticsAdminDeleteService;
	private final CompanyRelLogisticsAdminListService companyRelLogisticsAdminListService;
	private final CompanyRelLogisticsTradeListService companyRelLogisticsTradeListService;
	private final KdniaoQinglongSettingAdminService kdniaoQinglongSettingAdminService;

	public CompanyRelLogisticsController(
			CompanyRelLogisticsAdminCreateService companyRelLogisticsAdminCreateService,
			CompanyRelLogisticsAdminDeleteService companyRelLogisticsAdminDeleteService,
			CompanyRelLogisticsAdminListService companyRelLogisticsAdminListService,
			CompanyRelLogisticsTradeListService companyRelLogisticsTradeListService,
			KdniaoQinglongSettingAdminService kdniaoQinglongSettingAdminService) {
		this.companyRelLogisticsAdminCreateService = companyRelLogisticsAdminCreateService;
		this.companyRelLogisticsAdminDeleteService = companyRelLogisticsAdminDeleteService;
		this.companyRelLogisticsAdminListService = companyRelLogisticsAdminListService;
		this.companyRelLogisticsTradeListService = companyRelLogisticsTradeListService;
		this.kdniaoQinglongSettingAdminService = kdniaoQinglongSettingAdminService;
	}

	@Operation(
			summary = "创建公司物流",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId / requireDualJwtClaims：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 5 键：corp_id（**必填** int，null/空白/非整数 → 422「物流公司id必填」）、corp_name（**必填**，空白 → 422「物流公司简称必填」）、"
							+ "corp_code（**必填**，空白 → 422「快递鸟代码必填」）、kuaidi_code（**必填**，空白 → 422「快递100代码必填」）、"
							+ "distributor_id（可选缺省 0；小数/科学计数/负数/非数字 → 422「distributor_id 格式错误」，允许前导 +）。"
							+ "company_id 超出 int 范围 → 422「company_id 无效」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键 id/corp_id/company_id/corp_code/kuaidi_code/corp_name/distributor_id/supplier_id。"
							+ "副作用（@Transactional）：INSERT company_rel_logistics（supplier 会话 supplier_id=operator_id，否则 0）。"
							+ "@Activated(company.logistics.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.logistics.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建公司物流请求体（corp_id/corp_name/corp_code/kuaidi_code 必填；distributor_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCompanyLogisticsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"corp_id\":1,\"corp_name\":\"顺丰\",\"corp_code\":\"SF\",\"kuaidi_code\":\"shunfeng\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键公司物流关联。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 物流公司id必填 / 物流公司简称必填 /"
								+ " 快递鸟代码必填 / 快递100代码必填 / distributor_id 格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyLogisticsCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyLogisticsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"corp_id\":1,\"company_id\":1,\"corp_code\":\"SF\","
															+ "\"kuaidi_code\":\"shunfeng\",\"corp_name\":\"顺丰\",\"distributor_id\":0,\"supplier_id\":0}}"),
									@ExampleObject(
											name = "fail-corpid",
											summary = "物流公司id必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"物流公司id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"distributor_id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.logistics.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId/requireDualJwtClaims 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "company.logistics.create")
	@PostMapping(value = "/company/logistics/create", name = "创建公司物流", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createCompanyLogistics(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = requireDualJwtClaims(request);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long operatorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		Map<String, Object> data =
				companyRelLogisticsAdminCreateService.createCompanyLogistics(companyId, operatorType, operatorIdOrNull, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "公司启用物流",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId / requireDualJwtClaims：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 参数（均可选）：distributor_id（缺省 0；POS/distributor 会话用 JWT/激活上下文值，否则用本值，非数字→0）、"
							+ "corp_name（精确匹配物流公司简称，启用行始终保留）、status（1 仅启用、2 仅未启用、null/空白/0/非数字 不筛选）。"
							+ "company_id 超出 int 范围 → 422「参数错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（long）/list（物流行数组，**异构**）。"
							+ "list=启用行（is_enable=true，按 corp_name 首字符排序）+ 未启用行；无 corp_name 筛选且 status 非筛选态或 status=1 时前插虚拟「其他」行。"
							+ "物流公司行 13 键（corp_id/id 为 integer，未启用 id/company_id=null）+ 启用行 is_enable；虚拟其他行 9 键（corp_id/id 为字符串 \"0\"）。"
							+ "副作用：只读查询（logistics + company_rel_logistics）。"
							+ "@Activated(company.logistics.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.logistics.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（异构物流行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（参数错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyLogisticsListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyLogisticsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（启用物流公司行 + 虚拟其他行，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"corp_id\":1,\"corp_code\":\"SF\",\"kuaidi_code\":\"shunfeng\",\"full_name\":\"顺丰速运\",\"corp_name\":\"顺丰\","
															+ "\"order_sort\":99,\"custom\":false,\"created\":1700000000,\"updated\":1700000000,\"phone\":\"\",\"logo\":\"\","
															+ "\"id\":10,\"company_id\":1,\"is_enable\":true},"
															+ "{\"company_id\":1,\"corp_code\":\"OTHER\",\"corp_id\":\"0\",\"corp_name\":\"其他\",\"id\":\"0\",\"is_enable\":true,"
															+ "\"kuaidi_code\":\"\",\"phone\":\"\",\"logo\":\"https://b-img-cdn.yuanyuanke.cn/...\"}]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数错误（company_id 超 int，嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.logistics.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId/requireDualJwtClaims 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID（缺省 0；POS/distributor 会话用 JWT/激活上下文值，否则用本值，非数字→0）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "corp_name", required = false,
			description = "物流公司简称精确匹配（启用行始终保留）",
			schema = @Schema(type = "string"), example = "顺丰")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "启用状态筛选（1 仅启用、2 仅未启用；null/空白/0/非数字 不筛选）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "company.logistics.list")
	@GetMapping(value = "/company/logistics/list", name = "公司启用物流", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getCompanyLogisticsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@RequestParam(value = "corp_name", required = false) String corpName,
			@RequestParam(value = "status", required = false) String status) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = requireDualJwtClaims(request);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long operatorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		int distributorId = resolveDistributorId(request, distributorIdRaw, operatorType, jwt);
		return ApiResult.ok(
				companyRelLogisticsAdminListService.getCompanyLogisticsList(
						companyId, operatorType, operatorIdOrNull, distributorId, corpName, status));
	}

	@Operation(
			summary = "删除公司物流",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId / requireDualJwtClaims：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 id（物流公司 corp_id；null/空白 → 422「物流公司id必填」；非数字 → 解析为空 → 幂等成功不删除）。"
							+ "query distributor_id（可选，缺省 0；POS 会话或 operator_type=distributor 时用 JWT/激活上下文 distributor_id，否则用本值，非数字→0）。"
							+ "company_id 超出 int 范围 → 422「company_id 无效」。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 body，非 ApiResult）**；按 corp_id+company_id+distributor_id+supplier_id 删除关联。"
							+ "副作用：DELETE company_rel_logistics（supplier 会话按 operator_id 限定 supplier_id，否则 0）。"
							+ "@Activated(company.logistics.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.logistics.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体（ResponseEntity<Void>，无 body）**；id 非数字时幂等成功亦空体。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}，下方 oneOf 仅描述失败信封）：422（物流公司id必填 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyLogisticsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-corpid",
											summary = "物流公司id必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"物流公司id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.logistics.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId/requireDualJwtClaims 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "company.logistics.delete")
	@DeleteMapping(value = "/company/logistics/{id}", name = "删除公司物流")
	public ResponseEntity<Void> deleteCompanyLogistics(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "物流公司 corp_id（null/空白 → 422「物流公司id必填」；非数字 → 幂等成功不删除）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商/门店 ID（缺省 0；POS/distributor 会话用 JWT/激活上下文值，否则用本值，非数字→0）",
					schema = @Schema(type = "string", defaultValue = "0"), example = "0")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = requireDualJwtClaims(request);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long operatorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		int distributorId = resolveDistributorId(request, distributorIdRaw, operatorType, jwt);
		companyRelLogisticsAdminDeleteService.deleteCompanyLogistics(
				companyId, operatorType, operatorIdOrNull, id, distributorId);
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "可用物流列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId / requireDualJwtClaims：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 仅 distributor_id（可选缺省 0；POS 会话用 JWT distributor_id〔>0〕，operator_type=distributor 用 JWT/激活上下文值〔>0〕，"
							+ "否则用本值 parseInt，非数字/空白 → 0）。"
							+ "supplier 会话（operator_type=supplier 且 operator_id 非 null）→ supplier_id=operator_id，否则 0；"
							+ "过滤 company_id+distributor_id+supplier_id。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long，COUNT 不含虚拟行）/list"
							+ "（**首元素恒虚拟 {value:\"OTHER\",name:\"其他\"}**；DB 行恒 2 键 value/name，id DESC **LIMIT 100 可少于 total_count**；"
							+ "value：Redis kuaidiTypeOpenConfig=kuaidi100 → kuaidi_code，否则 corp_code；name=corp_name）。"
							+ "本方法无 BadRequest/Resource 路径（distributor_id 全宽松）。"
							+ "副作用：**无**（只读 Redis + SELECT）；GET 不触发 @ShopLog。"
							+ "@Activated(trade.logistics.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.logistics.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（首元素恒虚拟其他行）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeLogisticsListSuccessEnvelopeDoc.class,
													OrdersTradeLogisticsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可用物流（虚拟其他行 + DB 行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":["
															+ "{\"value\":\"OTHER\",\"name\":\"其他\"},{\"value\":\"SF\",\"name\":\"顺丰\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关联（total_count=0，仅虚拟其他行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":["
															+ "{\"value\":\"OTHER\",\"name\":\"其他\"}]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.logistics.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId/requireDualJwtClaims 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID（缺省 0；POS/distributor 会话用 JWT/激活上下文值〔>0〕，否则用本值 parseInt，非数字/空白 → 0）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Activated(routeAlias = "trade.logistics.list")
	@GetMapping(value = "/trade/logistics/list", name = "可用物流列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getLogisticsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> jwt = requireDualJwtClaims(request);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		Long operatorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		int distributorId = resolveDistributorId(request, distributorIdRaw, operatorType, jwt);
		return ApiResult.ok(
				companyRelLogisticsTradeListService.getLogisticsList(
						companyId, operatorType, operatorIdOrNull, distributorId));
	}

	@Operation(
			summary = "设置青龙编码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 1 键：qinglong_code（**必填**；缺失/null/空数组/空对象/空白 → 422「青龙物流编码必填」；"
							+ "其余非 null 值按 String.valueOf().trim() 字符串化后存储）。company_id 由 JWT 注入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（boolean，固定 true）。"
							+ "副作用：Redis SET（key=kdniaoQingLongSetting:sha1(companyId)，value=trim 后编码）；无 DB 写/异步/第三方调用。"
							+ "@Activated(company.logistics.qinglongcode) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.logistics.qinglongcode",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置青龙编码请求体（qinglong_code 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCompanyLogisticsQinglongcodeSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"qinglong_code\":\"QL001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（青龙物流编码必填）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyLogisticsQinglongcodeSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyLogisticsQinglongcodeSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data 1 键 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-qinglongcode",
											summary = "青龙物流编码必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"青龙物流编码必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.logistics.qinglongcode】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 写异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.logistics.qinglongcode")
	@PostMapping(value = "/company/logistics/qinglongcode", name = "设置青龙编码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setQinglongcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		kdniaoQinglongSettingAdminService.setQinglongcode(companyId, merged);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "青龙编码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**无显式入参**（company_id 由 JWT 注入）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 qinglong_code（字符串；Redis 未设置 → 空串）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：只读 Redis（key=kdniaoQingLongSetting:sha1(companyId)）。"
							+ "@Activated(company.logistics.qinglongcode.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.logistics.qinglongcode.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 qinglong_code（未设置 → 空串）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelopeDoc.class,
													OrdersCompanyLogisticsQinglongcodeInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "青龙编码查询成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"qinglong_code\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.logistics.qinglongcode.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.logistics.qinglongcode.info")
	@GetMapping(value = "/company/logistics/qinglongcode", name = "青龙编码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getQinglongcode(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		String code = kdniaoQinglongSettingAdminService.getQinglongcode(companyId);
		return ApiResult.ok(Map.of("qinglong_code", code));
	}

	private static int resolveDistributorId(
			HttpServletRequest request,
			String distributorIdRaw,
			String operatorType,
			Map<String, Object> jwt) {
		if (DualJwtSupport.isPosSession(request)) {
			Long posDistributorId = DualJwtSupport.longClaim(jwt, "distributor_id");
			if (posDistributorId != null && posDistributorId > 0L) {
				return posDistributorId.intValue();
			}
		}
		if ("distributor".equals(operatorType)) {
			Long selected = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
			if (selected == null || selected <= 0L) {
				selected =
						EspierAdminJwtControllerSupport.parseLongOrNull(
								request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID));
			}
			if (selected != null && selected > 0L) {
				return selected.intValue();
			}
		}
		return parseDistributorIdRaw(distributorIdRaw);
	}

	private static int parseDistributorIdRaw(String distributorIdRaw) {
		if (distributorIdRaw == null || distributorIdRaw.trim().isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static Map<String, Object> requireDualJwtClaims(HttpServletRequest request) {
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		return jwt;
	}
}
