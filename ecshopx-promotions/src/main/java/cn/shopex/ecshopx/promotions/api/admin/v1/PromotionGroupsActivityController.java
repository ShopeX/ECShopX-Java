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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityCreateService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityDeleteService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityDetailService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityFinishService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityListService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityUpdateService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsTeamInfoService;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsTeamListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsGroupsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsGroupsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsGroupsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsGroupsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsGroupsDeleteBizFailEnvelopeDoc;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
@Tag(name = "管理端-拼团", description = "拼团活动列表/详情/创建/更新/结束/删除与拼团数据（promotions groups）")
@RestController("promotionsAdminV1PromotionGroupsActivity")
@RequestMapping("/api/v1/promotions/groups")
public class PromotionGroupsActivityController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PromotionGroupsActivityCreateService promotionGroupsActivityCreateService;
	private final PromotionGroupsActivityDeleteService promotionGroupsActivityDeleteService;
	private final PromotionGroupsActivityFinishService promotionGroupsActivityFinishService;
	private final PromotionGroupsActivityListService promotionGroupsActivityListService;
	private final PromotionGroupsActivityDetailService promotionGroupsActivityDetailService;
	private final PromotionGroupsActivityUpdateService promotionGroupsActivityUpdateService;
	private final PromotionGroupsTeamInfoService promotionGroupsTeamInfoService;
	private final PromotionGroupsTeamListService promotionGroupsTeamListService;
	private final LangueProperties langueProperties;

	public PromotionGroupsActivityController(
			PromotionGroupsActivityCreateService promotionGroupsActivityCreateService,
			PromotionGroupsActivityDeleteService promotionGroupsActivityDeleteService,
			PromotionGroupsActivityFinishService promotionGroupsActivityFinishService,
			PromotionGroupsActivityListService promotionGroupsActivityListService,
			PromotionGroupsActivityDetailService promotionGroupsActivityDetailService,
			PromotionGroupsActivityUpdateService promotionGroupsActivityUpdateService,
			PromotionGroupsTeamInfoService promotionGroupsTeamInfoService,
			PromotionGroupsTeamListService promotionGroupsTeamListService,
			LangueProperties langueProperties) {
		this.promotionGroupsActivityCreateService = promotionGroupsActivityCreateService;
		this.promotionGroupsActivityDeleteService = promotionGroupsActivityDeleteService;
		this.promotionGroupsActivityFinishService = promotionGroupsActivityFinishService;
		this.promotionGroupsActivityListService = promotionGroupsActivityListService;
		this.promotionGroupsActivityDetailService = promotionGroupsActivityDetailService;
		this.promotionGroupsActivityUpdateService = promotionGroupsActivityUpdateService;
		this.promotionGroupsTeamInfoService = promotionGroupsTeamInfoService;
		this.promotionGroupsTeamListService = promotionGroupsTeamListService;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "promotions.groups.list")
	@GetMapping(name = "拼团列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromotionGroupsActivityList(
			HttpServletRequest request,
			@RequestParam(value = "page", required = false) String pageRaw,
			@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(value = "keywords", required = false) String keywords,
			@RequestParam(value = "view", required = false) Integer view) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				promotionGroupsActivityListService.getPromotionGroupsActivityList(
						companyId, pageRaw, pageSizeRaw, keywords, view, null, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "拼团详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：groupId（**非数字 → 嵌入 422「参数格式错误」**，Long.parseLong(trim)）。"
							+ "只查 disabled=false；id+company 查无 → 嵌入 422「拼团活动不存在」（硬编码中文）。"
							+ "goods 子构建另读 query（透传商品详情 Facade）：distributor_id（standard 模型+distributor 操作员+>0 → 分销合并分支）、"
							+ "operate_source（缺省 platform；supplier 且 page_from 空 → 供应商分支）、page_from、attribute_ids（重复参数或逗号分隔；非数字忽略）。"
							+ "多语言：country_code query 优先，其次 Accept-Language（CountryCodeLocaleFilter）；act_name/pics/share_desc 非空翻译覆盖。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 25 键；"
							+ "show_status=nostart/noend（**与列表 notstart/online/expire 口径不同**）；remaining_time=last_seconds；"
							+ "items 恒非空（无 rel_goods → 1 条合成旧版行）；goods 查有为商品详情行（GoodsItemsDetailRow），否则 []。"
							+ "副作用：无（只读 + 多语言/商品详情 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.groups.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.groups.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 25 键（goods 可为详情对象或 []）。"
								+ "业务失败：data.status_code=422（参数格式错误 / 拼团活动不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsGroupsDetailSuccessEnvelopeDoc.class,
													PromotionsGroupsDetailBizFailEnvelopeDoc.class,
													PromotionsGroupsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（25 键；goods 仅示意部分键，全量见 GoodsItemsDetailRow）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"groups_activity_id\":1,\"company_id\":1,\""
																	+ "act_name\":\"双12拼团\",\"goods_id\":11,\"group_goods_type\":\"services\",\"pics\":\"https:"
																	+ "//cdn.example.com/cover.jpg\",\"act_price\":9900,\"person_num\":3,\"begin_time\":1765296"
																	+ "000,\"end_time\":1765555200,\"limit_buy_num\":2,\"limit_time\":24,\"store\":100,\"free_p"
																	+ "ost\":true,\"rig_up\":true,\"robot\":true,\"share_desc\":\"快来拼团\",\"disabled\":false,\"c"
																	+ "reated\":1764806400,\"updated\":1764806400,\"remaining_time\":259200,\"last_seconds\":25"
																	+ "9200,\"show_status\":\"noend\",\"items\":[{\"item_id\":101,\"act_price\":9900,\"store\":"
																	+ "100,\"item_spec_desc\":\"红色 L\",\"item_title\":\"口罩 红色 L\",\"item_pic\":\"https://cdn.ex"
																	+ "ample.com/sku.jpg\"}],\"goods\":{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\""
																	+ "price\":10000,\"item_type\":\"normal\",\"item_category\":[10],\"spec_items\":[],\"item_t"
																	+ "otal_store\":100,\"item_total_sales\":0,\"distributor_sale_status\":true,\"tagList\":[]}"
																	+ "}}"),
									@ExampleObject(
											name = "success-goods-empty",
											summary = "商品详情查无/异常（goods=[]，其余 24 键不变）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"groups_activity_id\":1,\"company_id\":1,"
															+ "\"act_name\":\"双12拼团\",\"goods_id\":11,\"group_goods_type\":\"services\","
															+ "\"pics\":\"https://cdn.example.com/cover.jpg\",\"act_price\":9900,\"person_num\":3,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,\"limit_buy_num\":2,\"limit_time\":24,"
															+ "\"store\":100,\"free_post\":true,\"rig_up\":true,\"robot\":true,\"share_desc\":\"快来拼团\","
															+ "\"disabled\":false,\"created\":1764806400,\"updated\":1764806400,\"remaining_time\":259200,"
															+ "\"last_seconds\":259200,\"show_status\":\"noend\",\"items\":[{\"item_id\":11,"
															+ "\"act_price\":9900,\"store\":100,\"item_spec_desc\":\"\",\"item_title\":\"\",\"item_pic\":\"\"}],\"goods\":[]}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "groupId 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/已禁用（嵌入 422）",
											value = "{\"data\":{\"message\":\"拼团活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.groups.detail】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "groupId", required = true,
			description = "拼团活动 ID（数字字符串；非数字 → 嵌入 422「参数格式错误」；查无/已禁用 → 422「拼团活动不存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
			description = "分销员 ID（透传商品详情子构建：standard 模型 + distributor 操作员 + >0 → 分销合并分支；其余分支忽略）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(in = ParameterIn.QUERY, name = "operate_source",
			description = "商品详情来源（缺省 platform；supplier 且 page_from 空 → 供应商分支，item_params_list 兜底 []；platform → tagList 富化）",
			schema = @Schema(type = "string", allowableValues = {"platform", "supplier"}), example = "platform")
	@Parameter(in = ParameterIn.QUERY, name = "page_from",
			description = "页面来源（非空时 supplier 分支失效，走平台/分销分支）",
			schema = @Schema(type = "string"), example = "admin")
	@Parameter(in = ParameterIn.QUERY, name = "attribute_ids",
			description = "属性 ID 筛选（可重复参数或逗号分隔；非数字忽略；非空 → item_params_list/item_spec_list 富化）",
			schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（query 优先于 Accept-Language；仅非空翻译覆盖 act_name/pics/share_desc 及商品详情多语言）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.groups.detail")
	@GetMapping(value = "/{groupId}", name = "拼团详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromotionGroupsActivityDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("groupId") String groupId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String requestLangTag = RequestLangTag.current(langueProperties);
		long groupsActivityId;
		try {
			groupsActivityId = Long.parseLong(groupId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数格式错误");
		}
		Map<String, Object> data =
				promotionGroupsActivityDetailService.getPromotionGroupsActivityDetail(
						companyId, groupsActivityId, requestLangTag, request, jwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "promotions.groups.teamlist")
	@GetMapping(value = "/{groupId}/team", name = "获取拼团数据详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromotionGroupsTeamList(
			HttpServletRequest request,
			@PathVariable("groupId") String groupId,
			@RequestParam(value = "page", required = false) String pageRaw,
			@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(value = "view", required = false) Integer view,
			@RequestParam(value = "start_time", required = false) Long startTime,
			@RequestParam(value = "end_time", required = false) Long endTime) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String requestLangTag = RequestLangTag.current(langueProperties);
		long actId = LeadingNumberParser.parseAsLong(groupId != null ? groupId : "");
		Map<String, Object> data =
				promotionGroupsTeamListService.getPromotionGroupsTeamList(
						companyId, actId, pageRaw, pageSizeRaw, view, startTime, endTime, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "promotions.groups.teaminfo")
	@GetMapping(value = "/team/{teamId}", name = "拼团成员")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromotionGroupsTeamInfo(
			HttpServletRequest request,
			@PathVariable("teamId") String teamId,
			@RequestParam(value = "page", required = false) String pageRaw,
			@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(value = "start_time", required = false) Long startTime,
			@RequestParam(value = "end_time", required = false) Long endTime,
			@RequestParam(value = "order_id", required = false) String orderId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> data =
				promotionGroupsTeamInfoService.getPromotionGroupsTeamInfo(
						companyId, teamId, pageRaw, pageSizeRaw, startTime, endTime, orderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "promotions.groups.create")
	@PostMapping(name = "创建拼团")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPromotionGroupsActivity(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = java.util.Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = promotionGroupsActivityCreateService.createPromotionGroupsActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								input.put(k, v[0]);
							}
						});
		if (body != null) {
			input.putAll(body);
		}
		return input;
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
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

	@Activated(routeAlias = "promotions.groups.update")
	@PutMapping(
			value = "/{groupId}",
			name = "更新拼团",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePromotionGroupsActivity(
			@PathVariable("groupId") String groupId,
			@FlexibleBody Map<String, Object> body,
			HttpServletRequest request) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = java.util.Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row =
				promotionGroupsActivityUpdateService.updatePromotionGroupsActivity(merged, groupId, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Activated(routeAlias = "promotions.groups.finish")
	@PutMapping(
			value = "/finish/{groupId}",
			name = "结束拼团",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> finishPromotionGroupsActivity(
			HttpServletRequest request, @PathVariable("groupId") String groupId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> row = promotionGroupsActivityFinishService.finishPromotionGroupsActivity(companyId, groupId);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "删除拼团",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：groupId（空白/非数字 → 嵌入 422「未查询到更新数据」，本地化；**无独立格式错误文案**）。"
							+ "id+company 查无 / UPDATE 0 行 → 同文案嵌入 422。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，Content-Type: application/json，无 ApiResult 信封、无 data）**。"
							+ "副作用（@Transactional）：**软删除** disabled=true、updated=now（非物理删除）；"
							+ "DELETE promotions_items_tag（promotion_id+company+tag_type=single_group）；"
							+ "DELETE promotion_groups_rel_goods 关联行 + Redis DEL group_item_store:{actId}:{itemId}（逐 SKU）与 group_item_store:{actId}（legacy）；"
							+ "事务提交后 ASYNC Redis default 队列入队 job:138 SalespersonItemsShelvesJob（activityType=group，分销员商品上下架）。"
							+ "DELETE 触发 @ShopLog 操作员日志（尽力而为）。"
							+ "@Activated(promotions.groups.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.groups.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体（无 JSON、无信封）**。"
								+ "业务失败：JSON {\"data\":{message,status_code:422}}（无 code 键；groupId 空白/非数字/查无/UPDATE 0 行 →「未查询到更新数据」）。"
								+ "@Activated 失败：{\"data\":{message,status_code:500,code}}（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsGroupsDeleteBizFailEnvelopeDoc.class,
													PromotionsGroupsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "删除成功（HTTP 200，**空响应体**，无任何 JSON）",
											value = ""),
									@ExampleObject(
											name = "fail-not-found",
											summary = "groupId 非法/查无（嵌入 422，无 code 键）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.groups.delete】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "groupId", required = true,
			description = "拼团活动 ID（数字字符串；空白/非数字 → 嵌入 422「未查询到更新数据」，与查无同文案）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.groups.delete")
	@DeleteMapping(value = "/{groupId}", name = "删除拼团")
	public ResponseEntity<Void> deletePromotionGroupsActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("groupId") String groupId) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		promotionGroupsActivityDeleteService.deletePromotionGroupsActivity(companyId, groupId);
		return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).build();
	}
}
