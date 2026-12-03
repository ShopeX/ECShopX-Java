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

package cn.shopex.ecshopx.popularize.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigSetBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigSetBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.service.PopularizeSettingSaveService;
import cn.shopex.ecshopx.popularize.service.PromoterGradeService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "管理端-分销配置", description = "分销配置/推广员等级读写（popularize setting）")
@RestController("popularizeSettingAdminV1")
@RequestMapping("/api/v1")
public class SettingController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PopularizeSettingSaveService popularizeSettingSaveService;
	private final PromoterGradeService promoterGradeService;

	public SettingController(
			PopularizeSettingSaveService popularizeSettingSaveService,
			PromoterGradeService promoterGradeService) {
		this.popularizeSettingSaveService = popularizeSettingSaveService;
		this.promoterGradeService = promoterGradeService;
	}

	@Operation(
			summary = "获取分销配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map → UnauthorizedException「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001，原文案不透出）。入参仅 query pathSource。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 分销配置（**24 键上限恒对象**，见 PopularizeConfigData）："
							+ "Redis 配置（缺失/解析失败 → 21 键缺省模板）+ popularize_ratio/recharge 嵌套补全 + commission_type null→money"
							+ "+ goods 归一（null→all/空 Map→[]）+ isOpenPopularize（字符串 true/false）+ 图片平台缺省"
							+ "+ **is_open_point（Boolean 追加，积分双开关）** + internalOpenIdentity 布尔化。"
							+ "**单层化**：operator_type=distributor/merchant 或 pathSource=/sellers/popularize/popularizegoods → "
							+ "popularize_ratio 两分支 first_level.name=业绩、移除 second_level。"
							+ "副作用：**无**（Redis 读 + 积分规则读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(popularize.config.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 分销配置 24 键上限。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeConfigGetSuccessEnvelopeDoc.class,
													PopularizeConfigGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未配置（缺省模板，节选示意完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_rebate\":1,\"limit_time\":0,"
															+ "\"is_open_wechat\":false,\"goods\":\"all\",\"commission_type\":\"money\","
															+ "\"change_promoter\":{\"type\":\"no_threshold\",\"filter\":{\"no_threshold\":0,"
															+ "\"vip_grade\":\"vip\",\"consume_money\":0,\"order_num\":0}},"
															+ "\"popularize_ratio\":{\"type\":\"profit\",\"profit\":{\"first_level\":{\"ratio\":0,\"name\":\"上级\"},"
															+ "\"second_level\":{\"ratio\":0,\"name\":\"上上级\"}}},"
															+ "\"isOpenPopularize\":\"false\",\"is_open_point\":false,\"internalOpenIdentity\":false}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.config.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "pathSource", required = false,
			description = "来源路径（=/sellers/popularize/popularizegoods 时单层化 popularize_ratio；distributor/merchant 会话同效）",
			schema = @Schema(type = "string"), example = "")
	@Activated(routeAlias = "popularize.config.get")
	@GetMapping(value = "/popularize/config", name = "获取分销配置信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "pathSource", required = false) String pathSource) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Object rawUd = request.getAttribute(OPERATOR_JWT_USER_DATA);
		String operatorType = null;
		if (rawUd instanceof Map<?, ?> ud) {
			Object o = ud.get("operator_type");
			if (o != null) {
				String t = String.valueOf(o).trim();
				operatorType = t.isEmpty() ? null : t;
			}
		}
		Map<String, Object> data = popularizeSettingSaveService.getConfig(companyId, operatorType, pathSource);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置分销配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参**仅 @FlexibleBody body**（query 不参与；缺失视为空 Map）。消费 23 键（基线合并写 Redis）："
							+ "isOpenPopularize（truthy true/1/\"true\"；**缺失即关闭**）；limit_rebate 等 6 键（非 null 才覆盖）；"
							+ "is_open_wechat（**缺失恒重置 false**）；9 个键存在即覆盖键；qrcode 两键（**缺失恒重置空串**）；"
							+ "commission_type（money/point 归一；**=point 须积分双开关全开**否则 422）；change_promoter（非空 Map）；"
							+ "popularize_ratio（**profit 合计 ≤100 / order_money ≤50** 否则 422；两级 ratio 归一 double、name 固定）；recharge（同归一无上限）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：Redis 写 is_open + config JSON（基线合并）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.config.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.config.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置分销配置请求体（23 键全可选；缺失键按各自规则保留/重置）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"isOpenPopularize\":true,\"commission_type\":\"money\",\"limit_rebate\":1,"
																			+ "\"popularize_ratio\":{\"type\":\"profit\",\"profit\":{\"first_level\":{\"ratio\":10},"
																			+ "\"second_level\":{\"ratio\":5}}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（未打开积分设置不可设置积分返佣 / 分佣比例超限）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeConfigSetSuccessEnvelopeDoc.class,
													PopularizeConfigSetBizFailEnvelopeDoc.class,
													PopularizeConfigSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-ratio",
											summary = "利润分佣超限（嵌入 422）",
											value = "{\"data\":{\"message\":\"按利润分佣不能总分佣比例不可超过100%\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-point",
											summary = "积分开关未开（嵌入 422）",
											value = "{\"data\":{\"message\":\"未打开积分设置不可设置积分返佣\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.config.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化失败 IllegalStateException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "popularize.config.set")
	@PostMapping(value = "/popularize/config", name = "设置分销配置信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> setConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		popularizeSettingSaveService.setConfig(companyId, body != null ? body : new LinkedHashMap<>());
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	@Operation(
			summary = "获取推广员等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。无请求参数。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：data = Redis promoterGradeConfig:{companyId} JSON"
							+ "（由设置推广员等级 POST 写入的固定形状 upgrade{stat_cycle,filter{children_num,children_sales_amount,grade_member}}"
							+ " + grade{first_grade,second_grade,third_grade}，每档 8 键）+ **恒在 isOpenPromoterGrade**"
							+ "（字符串 \"true\"/\"false\"，Redis isOpenPromoterGrade:{companyId} trim 严格 ==\"true\" 才 \"true\"）。"
							+ "**从未保存过配置或 JSON 解析失败 → data 仅 1 键 isOpenPromoterGrade**。"
							+ "消费方：推广员等级自动升级 Job（children_num/children_sales_amount 阈值）与列表等级展示名（custom_name）。"
							+ "副作用：无（仅 Redis GET ×2）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.config.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 未保存过配置仅 isOpenPromoterGrade 1 键，"
								+ "已保存 3 键 upgrade/grade/isOpenPromoterGrade（每档 8 键，见 schema）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterConfigGetSuccessEnvelopeDoc.class,
													PopularizePromoterConfigGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-saved",
											summary = "已保存过配置（3 键，每档 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"upgrade\":{\"stat_cycle\":null,\"filter\":{\"children_num\":true,"
															+ "\"children_sales_amount\":false,\"grade_member\":false}},"
															+ "\"grade\":{"
															+ "\"first_grade\":{\"name\":\"等级一\",\"grade_level\":1,\"custom_name\":\"等级一\","
															+ "\"children_num\":0,\"children_sales_amount\":0,\"grade_member\":\"\","
															+ "\"first_ratio\":0,\"second_ratio\":0},"
															+ "\"second_grade\":{\"name\":\"等级二\",\"grade_level\":2,\"custom_name\":\"银牌\","
															+ "\"children_num\":5,\"children_sales_amount\":0,\"grade_member\":\"\","
															+ "\"first_ratio\":0,\"second_ratio\":0},"
															+ "\"third_grade\":{\"name\":\"等级三\",\"grade_level\":3,\"custom_name\":\"金牌\","
															+ "\"children_num\":10,\"children_sales_amount\":0,\"grade_member\":\"\","
															+ "\"first_ratio\":0,\"second_ratio\":0}},"
															+ "\"isOpenPromoterGrade\":\"true\"}}"),
									@ExampleObject(
											name = "success-never-saved",
											summary = "从未保存过配置（data 仅 1 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenPromoterGrade\":\"false\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.config.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 访问异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "popularize.promoter.config.get")
	@GetMapping(value = "/popularize/promoter/config", name = "获取推广员等级")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromoterGradeConfig(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = promoterGradeService.getPromoterGradeConfig(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置推广员等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map，application/json 优先；required=false → 空 body/非法 JSON 解析为 null → 空 Map →"
							+ "upgrade 非对象 → 嵌入 422「请求参数错误」；非 JSON Content-Type 走 request 参数平铺 Map（无嵌套，同样 422）。"
							+ "校验顺序：upgrade/filter/grade 须为对象（422 请求参数错误）→ filter 三开关松散真值至少一个"
							+ "（422 请最少选择一个升级条件）→ 三档 first_grade/second_grade/third_grade 均必填且 custom_name 非 null"
							+ "（422 请填写等级名称）→ 二/三档按已启用开关必填 children_num / children_sales_amount"
							+ "（422 请填写升级直属下线数量 / 请填写升级销售总额）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：Redis SET isOpenPromoterGrade:{companyId}（**校验前无条件覆盖写**，Boolean true/\"1\"/\"true\" 忽略大小写→\"true\"，否则\"false\"）"
							+ "+ 校验通过后 SET promoterGradeConfig:{companyId}（固定形状 JSON，GET /popularize/promoter/config 原样读回；"
							+ "stat_cycle/custom_name/grade_member 原样透传，数值键 safeNumericLong 归一 Long，name/grade_level 服务端固定写入）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.config.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.config.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "等级配置请求体（upgrade/grade 必填对象；空 body → 嵌入 422「请求参数错误」）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body-full",
															value =
																	"{\"isOpenPromoterGrade\":\"true\","
																			+ "\"upgrade\":{\"stat_cycle\":null,\"filter\":{\"children_num\":\"true\","
																			+ "\"children_sales_amount\":\"false\",\"grade_member\":\"false\"}},"
																			+ "\"grade\":{"
																			+ "\"first_grade\":{\"custom_name\":\"等级一\"},"
																			+ "\"second_grade\":{\"custom_name\":\"银牌\",\"children_num\":5},"
																			+ "\"third_grade\":{\"custom_name\":\"金牌\",\"children_num\":10}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（请求参数错误 / 请最少选择一个升级条件 / 请填写等级名称 /"
								+ " 请填写升级直属下线数量 / 请填写升级销售总额）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterConfigSetSuccessEnvelopeDoc.class,
													PopularizePromoterConfigSetBizFailEnvelopeDoc.class,
													PopularizePromoterConfigSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-no-condition",
											summary = "未选升级条件（嵌入 422）",
											value = "{\"data\":{\"message\":\"请最少选择一个升级条件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "upgrade/filter/grade 非对象或空 body（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-grade-name",
											summary = "缺 custom_name（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写等级名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.config.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 写入异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "popularize.promoter.config.set")
	@PostMapping(value = "/popularize/promoter/config", name = "设置推广员等级")
	public ResponseEntity<ApiResult<Map<String, Object>>> setPromoterGradeConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		promoterGradeService.setPromoterGradeConfig(
				companyId, body != null ? body : new LinkedHashMap<>());
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
