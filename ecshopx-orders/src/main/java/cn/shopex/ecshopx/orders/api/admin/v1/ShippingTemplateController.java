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
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateDeleteFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersShippingTemplateUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.shippingtemplate.ShippingTemplateAdminCreateService;
import cn.shopex.ecshopx.orders.service.shippingtemplate.ShippingTemplateAdminDeleteService;
import cn.shopex.ecshopx.orders.service.shippingtemplate.ShippingTemplateAdminInfoService;
import cn.shopex.ecshopx.orders.service.shippingtemplate.ShippingTemplateAdminListService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-运费模板", description = "运费模板列表/详情/创建/更新/删除（orders shipping templates）")
@RestController("ordersAdminV1ShippingTemplate")
@RequestMapping("/api/v1/shipping/templates")
public class ShippingTemplateController {

	private final ShippingTemplateAdminCreateService shippingTemplateAdminCreateService;
	private final ShippingTemplateAdminDeleteService shippingTemplateAdminDeleteService;
	private final ShippingTemplateAdminInfoService shippingTemplateAdminInfoService;
	private final ShippingTemplateAdminListService shippingTemplateAdminListService;
	private final LangueProperties langueProperties;

	public ShippingTemplateController(
			ShippingTemplateAdminCreateService shippingTemplateAdminCreateService,
			ShippingTemplateAdminDeleteService shippingTemplateAdminDeleteService,
			ShippingTemplateAdminInfoService shippingTemplateAdminInfoService,
			ShippingTemplateAdminListService shippingTemplateAdminListService,
			LangueProperties langueProperties) {
		this.shippingTemplateAdminCreateService = shippingTemplateAdminCreateService;
		this.shippingTemplateAdminDeleteService = shippingTemplateAdminDeleteService;
		this.shippingTemplateAdminInfoService = shippingTemplateAdminInfoService;
		this.shippingTemplateAdminListService = shippingTemplateAdminListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "运费模板列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "过滤：status **真值（非空白非 \"0\"）→ 仅启用行**，否则不过滤；is_free **宽松 ≠ -1 即精确匹配**"
							+ "（**空白串也参与匹配 is_free=''**；-1/数值 -1 → 忽略）；valuation 真值 → 精确匹配（1/2/3/4）。"
							+ "范围：supplier_id 恒精确（supplier 会话=operator_id，否则 0）；distributor 会话 → distributor_id=JWT 值；"
							+ "公司 productModel=platform → distributor_id=JWT 值、standard → distributor_id=0；其余不加 distributor 条件。"
							+ "分页：page 缺省 1、pageSize 缺省 50 **上限 200**（非法/<1/超 int 归缺省）；create_time DESC。"
							+ "语言：country_code query 优先 / Accept-Language header → name 语言切片批量覆写。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 16 键，"
							+ "复用 OrdersShippingTemplateDetailRow）。"
							+ "副作用：**无**（只读 + 语言切片/productModel 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(shipping.templates.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shipping.templates.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 16 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersShippingTemplateListSuccessEnvelopeDoc.class,
													OrdersShippingTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "模板列表（行 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"template_id\":1,"
															+ "\"company_id\":1,\"distributor_id\":0,\"supplier_id\":0,\"name\":\"全国模板\","
															+ "\"is_free\":\"0\",\"valuation\":\"1\",\"protect\":null,\"protect_rate\":null,\"minprice\":null,"
															+ "\"status\":true,\"fee_conf\":\"[]\",\"nopost_conf\":\"[]\",\"free_conf\":\"[]\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无模板（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shipping.templates.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "启用过滤（**真值〔非空白非 \"0\"〕→ 仅启用行**；否则不过滤）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "is_free", required = false,
			description = "包邮过滤（**宽松 ≠ -1 即精确匹配**：\"0\"/\"1\"；**空白串也匹配 is_free=''**；-1/数值 -1 忽略；键缺失不过滤）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "valuation", required = false,
			description = "计价方式过滤（真值 → 精确：1 重量/2 件数/3 金额/4 体积；空白/\"0\" 忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；非法/<1/超 int 归缺省）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 50；**上限 200**；非法/<1 归缺省）", schema = @Schema(type = "integer"), example = "50")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（query 优先于 Accept-Language header；决定 name 语言切片覆写）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（country_code 缺失时生效）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "shipping.templates.list")
	@GetMapping(value = "/list", name = "运费模板列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getShippingTemplatesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "is_free", required = false) String isFree,
			@Parameter(hidden = true) @RequestParam(value = "valuation", required = false) String valuation,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize) {
		long companyId = readCompanyIdFromJwt(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Map<String, Object> payload =
				shippingTemplateAdminListService.getShippingTemplatesList(
						companyId, jwt, status, isFree, valuation, page, pageSize, acceptLanguage);
		return ApiResult.ok(payload);
	}

	@Operation(
			summary = "运费模板详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "path id：宽松 parseLong，**非数字/≤0 → data []（仍 200，不报错）**；"
							+ "查询**仅 template_id+company_id 匹配（不含 distributor/supplier 范围）**，查无 → data []。"
							+ "语言：country_code query 优先 / Accept-Language header → name 语言切片覆写。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 详情行恒 16 键"
							+ "（复用 OrdersShippingTemplateDetailRow）；无效/查无 → **[]**。"
							+ "副作用：**无**（只读 + 语言切片读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(shipping.templates.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shipping.templates.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=详情行（16 键）或 **[]**（id 无效/查无）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersShippingTemplateInfoSuccessEnvelopeDoc.class,
													OrdersShippingTemplateInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情命中（data 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"template_id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"supplier_id\":0,\"name\":\"全国模板\",\"is_free\":\"0\",\"valuation\":\"1\",\"protect\":null,"
															+ "\"protect_rate\":null,\"minprice\":null,\"status\":true,"
															+ "\"fee_conf\":\"[{\\\"add_fee\\\":\\\"10\\\",\\\"add_standard\\\":\\\"1\\\",\\\"start_fee\\\":\\\"5\\\",\\\"start_standard\\\":\\\"1\\\"}]\","
															+ "\"nopost_conf\":\"[]\",\"free_conf\":\"[]\",\"create_time\":1700000000,\"update_time\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 无效/查无（data []，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shipping.templates.info】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "模板 ID（宽松 parseLong；非数字/≤0 → data []；仅 company 范围匹配，查无 → []）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（query 优先于 Accept-Language header；决定 name 语言切片覆写）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（country_code 缺失时生效）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "shipping.templates.info")
	@GetMapping(value = "/info/{id}", name = "运费模板详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getShippingTemplatesInfo(
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Object payload =
				shippingTemplateAdminInfoService.getShippingTemplatesInfo(id, companyId, acceptLanguage);
		return ApiResult.ok(payload);
	}

	@Operation(
			summary = "添加运费模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；distributor_id 宽松读（缺省 0）；"
							+ "operator_type=supplier → supplier_id=operator_id，否则 0。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**；company_id/distributor_id/supplier_id 被 JWT 覆写）。"
							+ "name **必填**（trim 空白 → 嵌入 422「模板名称不能为空!」；默认语言同公司/店铺/供应商重名 → 422「运费模板已存在」）；"
							+ "valuation **必填** 1 重量/2 件数/3 金额/4 体积（否则 422「计价方式参数存在问题」）；"
							+ "is_free/status 可选 0/1 缺省 0（越界 → 422「是否包邮参数存在问题」/「是否启用参数存在问题」）；"
							+ "is_free=1 → 仅 nopost_conf 生效；valuation 1/2/4 非包邮 → fee_conf **必填数组**"
							+ "（首行 add_fee/add_standard 缺失 → 422「默认运费必填」、start_fee/start_standard 缺失 → 422「增件运费必填」；"
							+ "非首行 area 须数组否则 422「地区格式错误」）；valuation=3 fee_conf 可选 rules 结构"
							+ "（down 非空须 >up 否则 422「运费金额上下限不合理」）；free_conf 可选（freetype **必填 1..3** 否则 422「包邮条件参数错误」）；"
							+ "结构非法 → 422「fee_conf 格式错误」/「free_conf 格式错误」。"
							+ "语言：country_code query 优先 / Accept-Language header → name 写对应语言切片（非默认语言不查重不改主表名）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=新建模板详情（恒 16 键，见 OrdersShippingTemplateDetailRow；"
							+ "protect/protect_rate/minprice 恒 null）。"
							+ "副作用（@Transactional）：INSERT shipping_templates（template_id 空 → 422「运费模板创建失败」回滚）+ "
							+ "name 语言切片 saveLang；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(shipping.templates.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shipping.templates.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加运费模板请求体（name/valuation 必填；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersShippingTemplateCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "weight",
														summary = "按重量计费 + 满重包邮",
														value =
																"{\"name\":\"全国模板\",\"valuation\":1,\"is_free\":0,\"status\":1,"
																		+ "\"fee_conf\":[{\"add_fee\":\"10\",\"add_standard\":\"1\",\"start_fee\":\"5\",\"start_standard\":\"1\"}],"
																		+ "\"free_conf\":[{\"freetype\":1,\"inweight\":\"5\",\"upmoney\":\"99\"}],\"nopost_conf\":[]}"),
												@ExampleObject(
														name = "money",
														summary = "按金额阶梯计费",
														value =
																"{\"name\":\"金额模板\",\"valuation\":3,\"fee_conf\":[{\"rules\":[{\"up\":\"100\",\"down\":\"0\",\"basefee\":\"10\"}]}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=新建模板详情（16 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：模板名称不能为空! / 计价方式参数存在问题 /"
								+ " 是否包邮参数存在问题 / 是否启用参数存在问题 / fee_conf 格式错误 / free_conf 格式错误 / 默认运费必填 /"
								+ " 增件运费必填 / 地区格式错误 / 包邮条件参数错误 / 运费金额上下限不合理 / 运费模板已存在 / 运费模板创建失败。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersShippingTemplateCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersShippingTemplateCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"template_id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"supplier_id\":0,\"name\":\"全国模板\",\"is_free\":\"0\",\"valuation\":\"1\",\"protect\":null,"
															+ "\"protect_rate\":null,\"minprice\":null,\"status\":true,"
															+ "\"fee_conf\":\"[{\\\"add_fee\\\":\\\"10\\\",\\\"add_standard\\\":\\\"1\\\",\\\"start_fee\\\":\\\"5\\\",\\\"start_standard\\\":\\\"1\\\"}]\","
															+ "\"nopost_conf\":\"[]\",\"free_conf\":\"[{\\\"freetype\\\":1,\\\"inweight\\\":\\\"5\\\",\\\"upmoney\\\":\\\"99\\\"}]\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"模板名称不能为空!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "重名（嵌入 422）",
											value = "{\"data\":{\"message\":\"运费模板已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-feeconf",
											summary = "fee_conf 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"fee_conf 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shipping.templates.create】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（query 优先于 Accept-Language header；决定 name 语言切片，非默认语言不查重）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（country_code 缺失时生效）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "shipping.templates.create")
	@PostMapping(value = "/create", name = "添加运费模板", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createShippingTemplates(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		long distributorId = distributorIdOrNull != null ? distributorIdOrNull : 0L;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		long supplierId;
		if ("supplier".equals(operatorType)) {
			Long sid = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
			supplierId = sid != null ? sid : 0L;
		} else {
			supplierId = 0L;
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				shippingTemplateAdminCreateService.createShippingTemplates(
						companyId, distributorId, supplierId, merged, requestLang);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "更新运费模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；distributor_id 宽松读（缺省 0）；"
							+ "operator_type=supplier → supplier_id=operator_id，否则 0。"
							+ "path id：四键（template_id/company_id/distributor_id/supplier_id）查无 → 嵌入 422「运费模板未创建」。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；键集合与校验同创建端点"
							+ "（name/valuation 必填、is_free/status 0/1、fee/free_conf 结构校验，文案见创建端点）；"
							+ "**更新特有：valuation 归一后须与存储一致（缺省存 \"1\"），否则 422「计价方式不能修改」**；"
							+ "默认语言改名且他行重名 → 422「运费模板已存在」；非默认语言仅写语言切片不改主表 name；"
							+ "UPDATE 0 行/重查无 → 422「未查询到更新数据」。"
							+ "覆写语义：status/nopost_conf 恒覆写（nopost 缺失 → []）；is_free/valuation/fee_conf/free_conf 按键存在覆写。"
							+ "语言：country_code query 优先 / Accept-Language header。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新后重查详情（恒 16 键，复用 OrdersShippingTemplateDetailRow）。"
							+ "副作用（@Transactional）：UPDATE shipping_templates + name 语言切片 updateLangData；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(shipping.templates.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shipping.templates.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新运费模板请求体（name/valuation 必填且 valuation 不可变更；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersShippingTemplateUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"全国模板V2\",\"valuation\":1,\"is_free\":0,\"status\":1,"
																			+ "\"fee_conf\":[{\"add_fee\":\"12\",\"add_standard\":\"1\",\"start_fee\":\"6\",\"start_standard\":\"1\"}],"
																			+ "\"nopost_conf\":[]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后详情（16 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：运费模板未创建 / 计价方式不能修改 /"
								+ " 运费模板已存在 / 未查询到更新数据 / 模板名称不能为空! / 计价方式参数存在问题 / 是否包邮参数存在问题 /"
								+ " 是否启用参数存在问题 / fee_conf 格式错误 / free_conf 格式错误 / 默认运费必填 / 增件运费必填 /"
								+ " 地区格式错误 / 包邮条件参数错误 / 运费金额上下限不合理。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersShippingTemplateUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersShippingTemplateUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"template_id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"supplier_id\":0,\"name\":\"全国模板V2\",\"is_free\":\"0\",\"valuation\":\"1\",\"protect\":null,"
															+ "\"protect_rate\":null,\"minprice\":null,\"status\":true,"
															+ "\"fee_conf\":\"[{\\\"add_fee\\\":\\\"12\\\",\\\"add_standard\\\":\\\"1\\\",\\\"start_fee\\\":\\\"6\\\",\\\"start_standard\\\":\\\"1\\\"}]\","
															+ "\"nopost_conf\":\"[]\",\"free_conf\":\"[]\",\"create_time\":1700000000,\"update_time\":1700000100}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "模板查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"运费模板未创建\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-valuation",
											summary = "计价方式变更（嵌入 422）",
											value = "{\"data\":{\"message\":\"计价方式不能修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shipping.templates.update】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "模板 ID（四键〔template_id/company_id/distributor_id/supplier_id〕查无 → 嵌入 422「运费模板未创建」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（query 优先于 Accept-Language header；非默认语言仅写语言切片不改主表 name）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（country_code 缺失时生效）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "shipping.templates.update")
	@PutMapping(value = "/update/{id}", name = "更新运费模板", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateShippingTemplates(
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		long distributorId = distributorIdOrNull != null ? distributorIdOrNull : 0L;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		long supplierId;
		if ("supplier".equals(operatorType)) {
			Long sid = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
			supplierId = sid != null ? sid : 0L;
		} else {
			supplierId = 0L;
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				shippingTemplateAdminCreateService.updateShippingTemplates(
						id, companyId, distributorId, supplierId, merged, requestLang);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "删除运费模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）；distributor_id 宽松读（缺省 0）；"
							+ "operator_type=supplier → supplier_id=operator_id，否则 0。"
							+ "path id：trim 后**字符串匹配 template_id 列**（无数值校验）+ company_id/distributor_id/supplier_id 四键精确。"
							+ "校验链：商品关联计数 >0 → 嵌入 422「有商品关联, 不能删除」；DELETE 0 行 → 422「删除的数据不存在」。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 ApiResult 信封、无 JSON）**。"
							+ "副作用（@Transactional）：逐语言删除 name 语言切片（common_lang_mod deleteLang，500 条分页遍历）+ "
							+ "DELETE shipping_templates；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(shipping.templates.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shipping.templates.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**空响应体**（无 JSON）。"
								+ "失败走 HTTP 200 Dingo 信封 {data:{message,status_code:422}}：有商品关联, 不能删除 / 删除的数据不存在。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersShippingTemplateDeleteFailEnvelopeDoc.class,
													OrdersShippingTemplateDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-relation",
											summary = "有商品关联（嵌入 422）",
											value = "{\"data\":{\"message\":\"有商品关联, 不能删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "模板查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除的数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shipping.templates.delete】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "模板 ID（trim 后字符串匹配 template_id 列，无数值校验；四键查无 → 嵌入 422「删除的数据不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "shipping.templates.delete")
	@DeleteMapping(value = "/delete/{id}", name = "删除运费模板", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Void> deleteShippingTemplates(
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		Long distributorIdOrNull = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("distributor_id"));
		long distributorId = distributorIdOrNull != null ? distributorIdOrNull : 0L;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(jwt.get("operator_type"));
		long supplierId;
		if ("supplier".equals(operatorType)) {
			Long sid = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
			supplierId = sid != null ? sid : 0L;
		} else {
			supplierId = 0L;
		}
		shippingTemplateAdminDeleteService.deleteShippingTemplates(id, companyId, distributorId, supplierId);
		return ResponseEntity.ok().build();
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
