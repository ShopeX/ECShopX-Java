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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.ExtraPointActivityCreateService;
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
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
@Tag(name = "管理端-额外积分活动", description = "额外积分活动创建/列表/详情（promotions extrapoint）")
@RestController("promotionsAdminV1ExtraPointActivity")
@RequestMapping("/api/v1/promotions/extrapoint")
public class ExtraPointActivityController {

	private final ExtraPointActivityCreateService extraPointActivityCreateService;
	private final LangueProperties langueProperties;

	public ExtraPointActivityController(
			ExtraPointActivityCreateService extraPointActivityCreateService,
			LangueProperties langueProperties) {
		this.extraPointActivityCreateService = extraPointActivityCreateService;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "promotions.extrapoints.create")
	@PostMapping(name = "创建额外积分活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = ExtraPointActivityAdminSupport.mergeInput(request, body);
		Map<String, Object> jwt = ExtraPointActivityAdminSupport.readOperatorJwtMap(request);
		long companyId = ExtraPointActivityAdminSupport.readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = extraPointActivityCreateService.createActivity(merged, langTag, true, false);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "额外积分列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 5（经 request.getParameter 读取）：begin_time/end_time/title/page/pageSize。"
							+ "title 非 loose-empty → LIKE 模糊（%_/\\ 转义）；"
							+ "**begin_time 非 loose-empty 才启用时间过滤**：begin_time ≥ 归一秒（纯数字毫秒≥1e12 除 1000，否则前导数字），"
							+ "同时追加 end_time <= endBound——**end_time 缺失/loose-empty 时 endBound=null → SQL 恒假 → 空结果**（当前实现）；"
							+ "page 最小 1（非数字回退 1）；pageSize 缺省 10 钳制 [1,500]（非数字回退 10）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行 16 键基础，无 storeLists）。"
							+ "created DESC，DB 分页。副作用：无（只读）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.extrapoints.lists) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.extrapoints.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 16 键基础）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsExtraPointListSuccessEnvelopeDoc.class,
													PromotionsExtraPointListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 16 键基础）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"activity_id\":1,\"company_id\":1,\"type\":\"" +
													"shop\",\"title\":\"额外积分\",\"trigger_condition\":{},\"condition_value\":2,\"condition_type\":null,\"valid_grade\":" +
													"[],\"use_shop\":\"0\",\"shop_ids\":[],\"begin_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\"," +
													"\"created\":\"2026-12-04 08:00:00\",\"updated\":\"2026-12-04 08:00:00\",\"activity_status\":\"processing\",\"is_f" +
													"orever\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据 / begin_time 有值但 end_time 缺失（SQL 恒假）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.extrapoints.lists】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "begin_time", required = false,
			description = "开始时间下界（非 loose-empty 才启用；纯数字毫秒≥1e12 除 1000，否则前导数字 → begin_time ≥；**启用时 end_time 缺失会致空结果**）",
			schema = @Schema(type = "string"), example = "1765296000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
			description = "结束时间上界（仅 begin_time 启用时消费 → end_time ≤；缺失/loose-empty → SQL end_time<=NULL 恒假空结果）",
			schema = @Schema(type = "string"), example = "1765555200")
	@Parameter(in = ParameterIn.QUERY, name = "title", required = false,
			description = "活动名称（非 loose-empty → LIKE 模糊，%_/\\ 转义）",
			schema = @Schema(type = "string"), example = "额外积分")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（非数字/空白回退 1；最小 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（非数字/空白回退 10；钳制 [1,500]）",
			schema = @Schema(type = "string", defaultValue = "10"), example = "10")
	@Activated(routeAlias = "promotions.extrapoints.lists")
	@GetMapping(value = "/lists", name = "额外积分列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = ExtraPointActivityAdminSupport.readOperatorJwtMap(request);
		long companyId = ExtraPointActivityAdminSupport.readCompanyIdFromOperatorJwtMap(jwt);
		String beginTimeRaw = request.getParameter("begin_time");
		String endTimeRaw = request.getParameter("end_time");
		String titleRaw = request.getParameter("title");
		int page = readIntParam(request, "page", 1);
		int pageSize = readIntParam(request, "pageSize", 10);
		Map<String, Object> payload =
				extraPointActivityCreateService.getActivityList(companyId, beginTimeRaw, endTimeRaw, titleRaw, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static int readIntParam(HttpServletRequest req, String name, int defaultValue) {
		String v = req.getParameter(name);
		if (v == null || !StringUtils.hasText(v.trim())) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(v.trim());
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	@Operation(
			summary = "额外积分详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（Long.parseLong，非数字/≤0 → 0 → 空结果，不报错）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "查有（company_id+activity_id）→ 对象 16 键基础 + 条件 storeLists（时间四键 yyyy-MM-dd HH:mm:ss 字符串系统时区；"
							+ "trigger_condition JSON Map；condition_type 双层解码；activity_status ready/processing/end；is_forever=end==5000000000）；"
							+ "**id 非法/查无 → 空数组 []**。"
							+ "副作用：无（只读 + 店铺/自配送 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.extrapoints.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.extrapoints.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 查有为对象（16 键 + 条件 storeLists），id 非法/查无为 []。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsExtraPointInfoSuccessEnvelopeDoc.class,
													PromotionsExtraPointInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查有（16 键基础，processing 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"type\":\"shop\",\"title\":\"额外积分\",\"tri" +
													"gger_condition\":{},\"condition_value\":2,\"condition_type\":null,\"valid_grade\":[],\"use_shop\":\"0\",\"shop_i" +
													"ds\":[],\"begin_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\",\"created\":\"2026-12-04 08:" +
													"00:00\",\"updated\":\"2026-12-04 08:00:00\",\"activity_status\":\"processing\",\"is_forever\":false}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.extrapoints.info】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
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
			description = "活动 ID（Long.parseLong；非数字/≤0 → 成功 data=[]，不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.extrapoints.info")
	@GetMapping(value = "/{id}", name = "额外积分详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<?>> getActivityInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Map<String, Object> jwt = ExtraPointActivityAdminSupport.readOperatorJwtMap(request);
		long companyId = ExtraPointActivityAdminSupport.readCompanyIdFromOperatorJwtMap(jwt);
		String raw = id == null ? "" : id;
		long activityId;
		try {
			activityId = Long.parseLong(raw.trim());
		} catch (NumberFormatException e) {
			activityId = 0L;
		}
		Map<String, Object> payload = extraPointActivityCreateService.getActivityInfo(companyId, activityId);
		if (payload.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(payload));
	}
}
