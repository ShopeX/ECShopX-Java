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
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingDeleteBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingItemListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingItemListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMarketingUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.MarketingActivityCreateService;
import cn.shopex.ecshopx.promotions.service.MarketingActivityDeleteService;
import cn.shopex.ecshopx.promotions.service.MarketingActivityInfoService;
import cn.shopex.ecshopx.promotions.service.MarketingActivityItemListService;
import cn.shopex.ecshopx.promotions.service.MarketingActivityListService;
import cn.shopex.ecshopx.promotions.service.MarketingActivityUpdateService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-满减满折", description = "满减满折活动创建/修改/删除/列表/详情/活动商品（marketing activity）")
@RestController("promotionsAdminV1MarketingActivity")
@RequestMapping("/api/v1/marketing")
public class MarketingActivityController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final MarketingActivityCreateService marketingActivityCreateService;
	private final MarketingActivityUpdateService marketingActivityUpdateService;
	private final MarketingActivityItemListService marketingActivityItemListService;
	private final MarketingActivityInfoService marketingActivityInfoService;
	private final MarketingActivityListService marketingActivityListService;
	private final MarketingActivityDeleteService marketingActivityDeleteService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public MarketingActivityController(
			MarketingActivityCreateService marketingActivityCreateService,
			MarketingActivityUpdateService marketingActivityUpdateService,
			MarketingActivityItemListService marketingActivityItemListService,
			MarketingActivityInfoService marketingActivityInfoService,
			MarketingActivityListService marketingActivityListService,
			MarketingActivityDeleteService marketingActivityDeleteService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.marketingActivityCreateService = marketingActivityCreateService;
		this.marketingActivityUpdateService = marketingActivityUpdateService;
		this.marketingActivityItemListService = marketingActivityItemListService;
		this.marketingActivityInfoService = marketingActivityInfoService;
		this.marketingActivityListService = marketingActivityListService;
		this.marketingActivityDeleteService = marketingActivityDeleteService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "创建满减满折",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map **required=true**（空 body → 422「请求体不能为空」）；"
							+ "**双通道 mergeInput：query 首个非空白值先取，body 同名键覆盖**；company_id/operator_type/source_id/source_type 由 JWT 强制覆盖。"
							+ "8 键支持 JSON 字符串自动解析（condition_value/shop_ids/item_ids/item_category/tag_ids/brand_ids/gifts/valid_grade），非法 → 422「{key} 格式错误」。"
							+ "operator_type=distributor → shop_ids 强制 [distributor_id]（请求值优先 JWT 兜底，非数字/负 → 422）；否则 shop_ids 缺失/空 → [0]。"
							+ "校验链：use_bound 归一（all/goods/category/tag/brand ↔ 0-4，2/3/4 须对应集合非空）→ 8 必填 → plus_price_buy 皮肤必填 → "
							+ "时间解析（Shanghai，end>start）→ marketing_type 8 枚举 / condition_type totalfee|quantity → "
							+ "use_bound=1 商品必填且非赠品 SKU、use_shop=1 店铺必填、marketing_id>0 存在性 → "
							+ "分类型规则（满折/满减递增与区间、满赠门槛、加价购价校验、任选 full/num、会员优先购 valid_grade+同商品同时段唯一）→ "
							+ "跨促销冲突 guard（秒杀/限购/拼团/砍价/组合/全场赠同时段唯一）。全部失败文案见 BizFail schema javadoc。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=活动行 41 键基础+条件 last_seconds（ongoing），上限 42；"
							+ "marketing_id/company_id 字符串、shop_ids 逗号分段保留空段、日期 yyyy/MM/dd HH:mm:ss Shanghai。"
							+ "副作用（@Transactional）：INSERT 活动 + 分类/商品/赠品关联（先删后插）+ 多语言 title/description upsert + 促销标签 Job；"
							+ "afterCommit：导购上架 Job + 活动提交事件；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(marketing.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建活动请求体（8 必填 + 分类型条件键；query 同名键被 body 覆盖；见 schema 逐键校验）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMarketingCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-full-minus",
														value = "{\"marketing_name\":\"双12满减\",\"marketing_type\":\"full_minus\","
																+ "\"marketing_desc\":\"满100减10\",\"start_time\":\"2026-12-10 00:00:00\","
																+ "\"end_time\":\"2026-12-13 00:00:00\",\"condition_type\":\"totalfee\","
																+ "\"condition_value\":[{\"full\":\"100\",\"minus\":\"10\"}],"
																+ "\"use_bound\":\"goods\",\"item_ids\":[101],\"use_shop\":0}"),
												@ExampleObject(
														name = "body-full-gift",
														value = "{\"marketing_name\":\"满赠\",\"marketing_type\":\"full_gift\","
																+ "\"marketing_desc\":\"满100赠\",\"start_time\":1765296000,\"end_time\":1765555200,"
																+ "\"condition_type\":\"totalfee\",\"condition_value\":[{\"full\":100}],"
																+ "\"gifts\":[{\"item_id\":201,\"filter_full\":100,\"gift_num\":1}],\"use_bound\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=活动行（41 键基础，上限 42）。"
								+ "业务失败：data.status_code=422（必填/格式/规则/冲突文案族，见 BizFail javadoc）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingCreateSuccessEnvelopeDoc.class,
													PromotionsMarketingCreateBizFailEnvelopeDoc.class,
													PromotionsMarketingCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（waiting 态，行 41 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"marketing_id\":1,\"marketing_type\":\"full_minus\",\"rel_marketing_id" +
													"\":0,\"marketing_name\":\"双12满减\",\"marketing_desc\":\"满100减10\",\"start_time\":1765296000,\"end_time\":176555520" +
													"0,\"start_date\":\"2026/12/10 00:00:00\",\"end_date\":\"2026/12/13 00:00:00\",\"release_time\":null,\"used_plat" +
													"form\":0,\"use_bound\":1,\"use_shop\":0,\"shop_ids\":[\"\",\"0\",\"\"],\"company_id\":1,\"condition_type\":\"totalfee\"" +
													",\"condition_value\":[{\"full\":\"100.00\",\"minus\":\"10.00\"}],\"check_status\":null,\"reason\":null,\"tag_ids\":[" +
													"],\"brand_ids\":[],\"valid_grade\":[],\"member_tag_ids\":[],\"member_tag_mode\":null,\"ad_pic\":null,\"item_typ" +
													"e\":null,\"in_proportion\":false,\"canjoin_repeat\":false,\"free_postage\":false,\"navbar_color\":null,\"activ" +
													"ity_background\":null,\"timeBackgroundColor\":null,\"is_increase_purchase\":false,\"promotion_tag\":null,\"j" +
													"oin_limit\":0,\"created\":1764806400,\"created_date\":\"2026/12/04 08:00:00\",\"updated\":1764806400,\"source_" +
													"id\":0,\"source_type\":\"admin\",\"status\":\"waiting\"}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rule",
											summary = "规则校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"满X元减Y元，X必须大于Y！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-conflict",
											summary = "同时段同商品冲突（嵌入 422，动态后缀）",
											value = "{\"data\":{\"message\":\"在相同时段内，同一个商品只能参加一个活动。marketing_id:1。示例商品()\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.add】\","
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
	@Activated(routeAlias = "marketing.add")
	@PostMapping(value = "/create", name = "创建满减满折")
	public ResponseEntity<ApiResult<Map<String, Object>>> createMarketingActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String operatorType = stringify(jwt.get("operator_type"));
		merged.put("operator_type", operatorType);
		Object dist = jwt.get("distributor_id");
		merged.put("source_id", dist instanceof Number n ? n.longValue() : 0L);
		merged.put("source_type", operatorType);
		parseJsonStringFields(merged);
		if ("distributor".equals(operatorType)) {
			Object q = merged.get("distributor_id");
			if (q == null || !StringUtils.hasText(String.valueOf(q))) {
				q = dist;
			}
			long distributorId = readNonNegativeLong(q, "distributor_id");
			merged.put("shop_ids", List.of(distributorId));
		} else {
			if (!merged.containsKey("shop_ids") || merged.get("shop_ids") == null || isEmptyCollection(merged.get("shop_ids"))) {
				merged.put("shop_ids", List.of(0L));
			}
		}
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = marketingActivityCreateService.createMarketingActivity(merged, requestLangTag);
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

	private void parseJsonStringFields(Map<String, Object> m) {
		parseToStructure(m, "condition_value", "活动规则格式错误");
		parseToStructure(m, "shop_ids", "shop_ids 格式错误");
		parseToStructure(m, "item_ids", "item_ids 格式错误");
		parseToStructure(m, "item_category", "item_category 格式错误");
		parseToStructure(m, "tag_ids", "tag_ids 格式错误");
		parseToStructure(m, "brand_ids", "brand_ids 格式错误");
		parseToStructure(m, "gifts", "gifts 格式错误");
		parseToStructure(m, "valid_grade", "valid_grade 格式错误");
	}

	private void parseToStructure(Map<String, Object> m, String key, String err) {
		Object v = m.get(key);
		if (!(v instanceof String s) || !StringUtils.hasText(s)) {
			return;
		}
		try {
			Object parsed = objectMapper.readValue(s, new TypeReference<Object>() {});
			m.put(key, parsed);
		} catch (Exception e) {
			throw new BadRequestException(err);
		}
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

	private static long readNonNegativeLong(Object v, String fieldLabel) {
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			if (id < 0L) {
				throw new BadRequestException(fieldLabel + " 格式错误");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException(fieldLabel + " 格式错误");
		}
	}

	private static String stringify(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private static boolean isEmptyCollection(Object v) {
		return v instanceof java.util.Collection<?> c && c.isEmpty();
	}

	private static void requirePositiveMarketingId(Map<String, Object> merged) {
		Object v = merged.get("marketing_id");
		if (v == null) {
			throw new BadRequestException("marketing_id 必填");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			if (id <= 0L) {
				throw new BadRequestException("marketing_id 必填");
			}
			merged.put("marketing_id", id);
		} catch (NumberFormatException e) {
			throw new BadRequestException("marketing_id 必填");
		}
	}

	@Operation(
			summary = "删除满减满折",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map（required=false）；**双通道 mergeInput：query 首个非空白值先取，body 同名键覆盖**。"
							+ "marketing_id **必填正整数**（缺失/非数字/≤0 → 422「marketing_id 必填」）。"
							+ "**isEnd 分支判定**：合并值缺失/null/false/0/空串/字符串 0 或 false → **物理删除**；"
							+ "或 query 阶段 isEnd 恰为字符串 false → 也物理删除（即使 body 覆盖为真值）；其余 → **提前结束**。"
							+ "物理删除：查无 → 422「活动不存在」；**status 非 waiting → 422「该活动不能删除」**；"
							+ "通过后 DELETE 活动/活动商品/赠品/促销标签四表，返回删除前快照（恒 40 键，marketing_name/desc 经多语言覆盖）。"
							+ "提前结束：查无 → 422「未查询到更新数据」；UPDATE 活动与活动商品 end_time/updated=now + 删促销标签；"
							+ "**UPDATE 影响 0 行 → status=false（setRollbackOnly，仍 HTTP 200 成功信封）**。"
							+ "错误文案经 MessageSource 按请求语言本地化（country_code 决定，缺省 zh-CN）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status：提前结束 Boolean / 物理删除快照对象。"
							+ "副作用（@Transactional）：见分支；两分支 afterCommit 均发导购上架 Job + 活动事件；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(marketing.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除请求体（marketing_id/isEnd/country_code；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMarketingDeleteBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-end", value = "{\"marketing_id\":1,\"isEnd\":true}"),
												@ExampleObject(name = "body-physical", value = "{\"marketing_id\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data.status 提前结束为 Boolean（false=更新 0 行回滚）、"
								+ "物理删除为快照对象（恒 40 键）。业务失败：data.status_code=422（marketing_id 必填 / 活动不存在 / 该活动不能删除 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingDeleteSuccessEnvelopeDoc.class,
													PromotionsMarketingDeleteBizFailEnvelopeDoc.class,
													PromotionsMarketingDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-end",
											summary = "提前结束成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-end-noop",
											summary = "提前结束更新 0 行（status=false，回滚仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "success-physical",
											summary = "物理删除成功（status=删除前快照，恒 40 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"marketing_id\":1,\"marketing_type\":\"full_minus\",\"rel_ma" +
													"rketing_id\":0,\"marketing_name\":\"双12满减\",\"marketing_desc\":\"满100减10\",\"start_time\":1765296000,\"end_time\"" +
													":1765555200,\"start_date\":\"2026/12/10 00:00:00\",\"end_date\":\"2026/12/13 00:00:00\",\"release_time\":null," +
													"\"used_platform\":0,\"use_bound\":1,\"tag_ids\":[],\"brand_ids\":[],\"use_shop\":0,\"shop_ids\":[\"\",\"0\",\"\"],\"val" +
													"id_grade\":[],\"member_tag_ids\":[],\"member_tag_mode\":null,\"condition_type\":\"totalfee\",\"condition_value" +
													"\":[{\"full\":\"100.00\",\"minus\":\"10.00\"}],\"in_proportion\":false,\"canjoin_repeat\":false,\"join_limit\":0,\"f" +
													"ree_postage\":false,\"promotion_tag\":null,\"check_status\":null,\"activity_background\":null,\"navbar_color" +
													"\":null,\"timeBackgroundColor\":null,\"reason\":null,\"item_type\":null,\"is_increase_purchase\":false,\"compa" +
													"ny_id\":1,\"created\":1764806400,\"created_date\":\"2026/12/04 08:00:00\",\"updated\":1764806400,\"source_type" +
													"\":\"admin\",\"source_id\":0,\"status\":\"waiting\"}}}"),
									@ExampleObject(
											name = "fail-not-waiting",
											summary = "非 waiting 不可物理删除（嵌入 422）",
											value = "{\"data\":{\"message\":\"该活动不能删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.delete】\","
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
	@Activated(routeAlias = "marketing.delete")
	@DeleteMapping(value = "/delete", name = "删除满减满折")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteMarketingActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body == null ? Map.of() : body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		requirePositiveMarketingId(merged);
		long marketingId = ((Number) merged.get("marketing_id")).longValue();
		String queryPhaseIsEnd = readIsEndFromMergeInputQueryPhase(request);
		boolean physical = isPhysicalDeleteBranch(merged.get("isEnd"), queryPhaseIsEnd);
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Object statusPayload =
				marketingActivityDeleteService.deleteMarketingActivity(
						companyId, marketingId, physical, requestLangTag);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", statusPayload);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String readIsEndFromMergeInputQueryPhase(HttpServletRequest request) {
		String[] v = request.getParameterMap().get("isEnd");
		if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
			return v[0];
		}
		return null;
	}

	private static boolean isPhysicalDeleteBranch(Object mergedIsEnd, String queryPhaseIsEnd) {
		return mergedInputMeansIsEndUnsetOrFalsy(mergedIsEnd)
				|| (queryPhaseIsEnd != null && "false".equals(queryPhaseIsEnd));
	}

	private static boolean mergedInputMeansIsEndUnsetOrFalsy(Object in) {
		if (in == null) {
			return true;
		}
		if (in instanceof Boolean b) {
			return !b;
		}
		if (in instanceof Number n) {
			return n.longValue() == 0L;
		}
		if (in instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return true;
			}
			if ("0".equals(t)) {
				return true;
			}
			if ("false".equals(t)) {
				return true;
			}
			return false;
		}
		return false;
	}

	@Operation(
			summary = "修改满减满折",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map **required=true**（空 body → 422「请求体不能为空」）；**query 首个非空白值先取，body 同名键覆盖**；"
							+ "company_id/operator_type/source_id/source_type 由 JWT 强制覆盖；8 键 JSON 字符串自动解析（同创建）。"
							+ "**marketing_id 必填正整数**（缺失/非数字/≤0 → 422「marketing_id 必填」）。"
							+ "校验链与创建一致（use_bound 归一 **update 互斥清空 tag_ids/brand_ids** → 8 必填 → 皮肤 → 时间 → 枚举 → 商品/店铺/时段 → 分类型规则 → 跨促销冲突）"
							+ "+ 活动存在性（查无 422「编辑的活动不存在」）+ **已结束（now>end_time）422「活动已结束，不允许修改」**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新后活动行（与创建同构 41 键基础+条件 last_seconds；created/release_time 保留原值）。"
							+ "副作用（@Transactional）：删旧分类关联 → updateById（0 行 → 422「未查询到更新数据」；参数与实体不符 → 422「活动数据不一致」）"
							+ "→ 重建分类/商品/赠品关联 + 多语言 upsert + 促销标签 Job；afterCommit 导购上架 Job + 活动事件；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(marketing.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改活动请求体（marketing_id + 创建全量键；query 同名键被 body 覆盖；逐键校验见 schema）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMarketingUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"marketing_id\":1,\"marketing_name\":\"双12满减(改)\",\"marketing_type\":\"full_minus\","
																	+ "\"marketing_desc\":\"满100减15\",\"start_time\":\"2026-12-10 00:00:00\","
																	+ "\"end_time\":\"2026-12-13 00:00:00\",\"condition_type\":\"totalfee\","
																	+ "\"condition_value\":[{\"full\":\"100\",\"minus\":\"15\"}],"
																	+ "\"use_bound\":\"goods\",\"item_ids\":[101],\"use_shop\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后活动行（41 键基础，上限 42）。"
								+ "业务失败：data.status_code=422（创建文案族 + marketing_id 必填 / 编辑的活动不存在 / 活动已结束，不允许修改 /"
								+ " 活动数据不一致 / 未查询到更新数据）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingUpdateSuccessEnvelopeDoc.class,
													PromotionsMarketingUpdateBizFailEnvelopeDoc.class,
													PromotionsMarketingUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（waiting 态，行 41 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"marketing_id\":1,\"marketing_type\":\"full_minus\",\"rel_marketing_id" +
													"\":0,\"marketing_name\":\"双12满减\",\"marketing_desc\":\"满100减10\",\"start_time\":1765296000,\"end_time\":176555520" +
													"0,\"start_date\":\"2026/12/10 00:00:00\",\"end_date\":\"2026/12/13 00:00:00\",\"release_time\":null,\"used_plat" +
													"form\":0,\"use_bound\":1,\"use_shop\":0,\"shop_ids\":[\"\",\"0\",\"\"],\"company_id\":1,\"condition_type\":\"totalfee\"" +
													",\"condition_value\":[{\"full\":\"100.00\",\"minus\":\"10.00\"}],\"check_status\":null,\"reason\":null,\"tag_ids\":[" +
													"],\"brand_ids\":[],\"valid_grade\":[],\"member_tag_ids\":[],\"member_tag_mode\":null,\"ad_pic\":null,\"item_typ" +
													"e\":null,\"in_proportion\":false,\"canjoin_repeat\":false,\"free_postage\":false,\"navbar_color\":null,\"activ" +
													"ity_background\":null,\"timeBackgroundColor\":null,\"is_increase_purchase\":false,\"promotion_tag\":null,\"j" +
													"oin_limit\":0,\"created\":1764806400,\"created_date\":\"2026/12/04 08:00:00\",\"updated\":1764806400,\"source_" +
													"id\":0,\"source_type\":\"admin\",\"status\":\"waiting\"}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "活动已结束（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，不允许修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"编辑的活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.update】\","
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
	@Activated(routeAlias = "marketing.update")
	@PutMapping(value = "/update", name = "修改满减满折")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMarketingActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String operatorType = stringify(jwt.get("operator_type"));
		merged.put("operator_type", operatorType);
		Object dist = jwt.get("distributor_id");
		merged.put("source_id", dist instanceof Number n ? n.longValue() : 0L);
		merged.put("source_type", operatorType);
		parseJsonStringFields(merged);
		if ("distributor".equals(operatorType)) {
			Object q = merged.get("distributor_id");
			if (q == null || !StringUtils.hasText(String.valueOf(q))) {
				q = dist;
			}
			long distributorId = readNonNegativeLong(q, "distributor_id");
			merged.put("shop_ids", List.of(distributorId));
		} else {
			if (!merged.containsKey("shop_ids") || merged.get("shop_ids") == null || isEmptyCollection(merged.get("shop_ids"))) {
				merged.put("shop_ids", List.of(0L));
			}
		}
		requirePositiveMarketingId(merged);
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = marketingActivityUpdateService.updateMarketingActivity(merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "满减满折列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 11 query：marketing_type **必填非空白**（否则 422「营销类型必填」，精确匹配）；"
							+ "marketing_id>0 精确；marketing_name LIKE（%_/\\ 转义）；status waiting/ongoing/end（小写化，未知忽略）；"
							+ "item_type 非空白非0 精确；start_time/end_time **成对**前导数字解析 → created ≥/≤（非法忽略）；"
							+ "operator_type=distributor → distributor_id（query 优先 JWT 兜底）shop_ids LIKE %,id,% 且 >0 时限定 source_id/source_type=distributor；"
							+ "其他操作员 store_id≥0 → shop_ids LIKE；page/pageSize 宽松回退 1/20。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "行 47 键基础+条件 last_seconds（基座 40 + items/itemTreeLists 恒 [] + gifts/giftsItemLists + source_name/edit_btn/member_grade）。"
							+ "marketing_id DESC，DB 分页；marketing_name/desc 多语言覆盖；member_grade 逐项映射等级名（查无 null 元素）。"
							+ "副作用：无（只读 + 多语言/店铺名/等级名 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(marketing.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 47 键基础，上限 48）。"
								+ "业务失败：data.status_code=422「营销类型必填」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingListSuccessEnvelopeDoc.class,
													PromotionsMarketingListBizFailEnvelopeDoc.class,
													PromotionsMarketingListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 47 键，waiting 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"marketing_id\":\"1\",\"marketing_type\":\"fu" +
													"ll_minus\",\"rel_marketing_id\":\"0\",\"marketing_name\":\"双12满减\",\"marketing_desc\":\"满100减10\",\"start_time\":17" +
													"65296000,\"end_time\":1765555200,\"start_date\":\"2026/12/10 00:00:00\",\"end_date\":\"2026/12/13 00:00:00\",\"" +
													"release_time\":null,\"used_platform\":0,\"use_bound\":1,\"tag_ids\":[],\"brand_ids\":[],\"use_shop\":0,\"shop_id" +
													"s\":[\"\",\"0\",\"\"],\"valid_grade\":[],\"member_tag_ids\":[],\"member_tag_mode\":null,\"condition_type\":\"totalfe" +
													"e\",\"condition_value\":[{\"full\":\"100.00\",\"minus\":\"10.00\"}],\"in_proportion\":false,\"canjoin_repeat\":fals" +
													"e,\"join_limit\":0,\"free_postage\":false,\"promotion_tag\":null,\"check_status\":null,\"activity_background\"" +
													":null,\"navbar_color\":null,\"timeBackgroundColor\":null,\"reason\":null,\"item_type\":null,\"is_increase_pur" +
													"chase\":false,\"company_id\":\"1\",\"created\":1764806400,\"created_date\":\"2026/12/04 08:00:00\",\"updated\":17" +
													"64806400,\"source_type\":\"admin\",\"source_id\":\"0\",\"status\":\"waiting\",\"items\":[],\"itemTreeLists\":[],\"gif" +
													"ts\":[],\"giftsItemLists\":[],\"source_name\":\"\",\"edit_btn\":\"Y\",\"member_grade\":[]}]}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "marketing_type 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"营销类型必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "marketing_type", required = true,
			description = "活动类型（**必填非空白**，否则嵌入 422「营销类型必填」；精确匹配，8 枚举见创建接口）",
			schema = @Schema(type = "string"), example = "full_minus")
	@Parameter(in = ParameterIn.QUERY, name = "marketing_id", required = false,
			description = "活动 ID（前导数字宽松解析；>0 才精确过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "marketing_name", required = false,
			description = "活动名称（LIKE 模糊；%_/\\ 转义）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "start_time", required = false,
			description = "创建时间下界（**须与 end_time 成对**且前导数字可解析才生效 → created ≥；非法忽略）",
			schema = @Schema(type = "string"), example = "1764518400")
	@Parameter(in = ParameterIn.QUERY, name = "end_time", required = false,
			description = "创建时间上界（须与 start_time 成对 → created ≤）",
			schema = @Schema(type = "string"), example = "1764806400")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "运行时状态（waiting 未开始 / ongoing 进行中 / end 已结束；小写化匹配，未知值忽略）",
			schema = @Schema(type = "string", allowableValues = {"waiting", "ongoing", "end"}), example = "waiting")
	@Parameter(in = ParameterIn.QUERY, name = "item_type", required = false,
			description = "商品类型（非空白且非0 才精确过滤 item_type 列）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "store_id", required = false,
			description = "店铺 ID（非 distributor 操作员：≥0 → shop_ids LIKE %,id,%；distributor 操作员忽略本参数）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（仅 distributor 操作员：query 优先 JWT distributor_id 兜底；shop_ids LIKE；>0 时另限定 source_id/source_type=distributor；也决定 edit_btn）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（前导数字宽松解析；非法回退 1；最小 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（非法回退 20；最小 1）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "marketing.list")
	@GetMapping(value = "/getlist", name = "满减满折列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMarketingActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "marketing_type", required = false) String marketingType,
			@Parameter(hidden = true) @RequestParam(name = "marketing_id", required = false) String marketingIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "marketing_name", required = false) String marketingName,
			@Parameter(hidden = true) @RequestParam(name = "start_time", required = false) String startTime,
			@Parameter(hidden = true) @RequestParam(name = "end_time", required = false) String endTime,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "item_type", required = false) String itemType,
			@Parameter(hidden = true) @RequestParam(name = "store_id", required = false) String storeIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String operatorType = stringify(jwt.get("operator_type"));
		Long jwtDistributorId =
				jwt.get("distributor_id") instanceof Number n
						? n.longValue()
						: parseOptionalLong(stringify(jwt.get("distributor_id")));
		if (!StringUtils.hasText(marketingType)) {
			throw new BadRequestException("营销类型必填");
		}
		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 20);
		String acceptLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				marketingActivityListService.getMarketingActivityList(
						companyId,
						operatorType,
						jwtDistributorId,
						marketingType.trim(),
						marketingIdRaw,
						marketingName,
						startTime,
						endTime,
						status,
						itemType,
						storeIdRaw,
						distributorIdRaw,
						page,
						pageSize,
						acceptLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "满减满折详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：marketing_id **必填正整数**（首字符非数字/+-、前导数字解析失败或 ≤0 → 422「marketing_id 必填」）。"
							+ "查无活动 → 422「活动不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：基座 40 键（start_time/end_time 覆盖为字符串 yyyy-MM-dd HH:mm:ss）"
							+ "+ ad_pic + items（活动商品行+valid/invalid）+ itemTreeLists（SKU 多规格树，spec_items 嵌套）"
							+ "+ gifts/giftsItemLists（full_gift 价0桶 / plus_price_buy 按价分组 {price,gift_item} / 其他 []）"
							+ "+ 条件 storeLists（shop_ids 含非0店铺时，店铺行+selfDeliveryRule）+ rel_category_ids/item_category（分类层级拆分）"
							+ "+ rel_tag_ids/tag_list + rel_brand_ids/brand_list + 条件 last_seconds（ongoing）。"
							+ "副作用：无（只读 + 多表 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(marketing.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=详情对象（基座 40 + 复合树，见 schema）。"
								+ "业务失败：data.status_code=422（marketing_id 必填 / 活动不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingInfoSuccessEnvelopeDoc.class,
													PromotionsMarketingInfoBizFailEnvelopeDoc.class,
													PromotionsMarketingInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（基座+items+itemTreeLists 摘要；SKU 行全量键见 PromotionsMarketingInfoSkuRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"marketing_id\":\"1\",\"marketing_type\":\"full_minus\",\"rel_marketing_" +
													"id\":\"0\",\"marketing_name\":\"双12满减\",\"marketing_desc\":\"满100减10\",\"start_time\":\"2026-12-10 00:00:00\",\"end_" +
													"time\":\"2026-12-13 00:00:00\",\"start_date\":\"2026/12/10 00:00:00\",\"end_date\":\"2026/12/13 00:00:00\",\"rel" +
													"ease_time\":null,\"used_platform\":0,\"use_bound\":1,\"tag_ids\":[],\"brand_ids\":[],\"use_shop\":0,\"shop_ids\":" +
													"[],\"valid_grade\":[],\"member_tag_ids\":[],\"member_tag_mode\":null,\"condition_type\":\"totalfee\",\"conditio" +
													"n_value\":[{\"full\":\"100.00\",\"minus\":\"10.00\"}],\"in_proportion\":false,\"canjoin_repeat\":false,\"join_limi" +
													"t\":0,\"free_postage\":false,\"promotion_tag\":null,\"check_status\":null,\"activity_background\":null,\"navba" +
													"r_color\":null,\"timeBackgroundColor\":null,\"reason\":null,\"item_type\":null,\"is_increase_purchase\":false" +
													",\"company_id\":\"1\",\"created\":1764806400,\"created_date\":\"2026/12/04 08:00:00\",\"updated\":1764806400,\"so" +
													"urce_type\":\"admin\",\"source_id\":\"0\",\"status\":\"waiting\",\"ad_pic\":null,\"items\":[{\"id\":1,\"marketing_id\":" +
													"1,\"item_id\":101,\"goods_id\":100,\"is_show\":true,\"item_spec_desc\":\"\",\"marketing_type\":\"full_minus\",\"ite" +
													"m_type\":\"normal\",\"item_name\":\"示例商品\",\"price\":1234,\"item_brief\":\"\",\"pics\":[],\"promotion_tag\":null,\"sta" +
													"rt_time\":1765296000,\"end_time\":1765555200,\"company_id\":1,\"created\":1764806400,\"updated\":1764806400,\"" +
													"status\":\"valid\"}],\"itemTreeLists\":[{\"item_id\":101,\"goods_id\":100,\"item_name\":\"示例商品\",\"price\":1234,\"st" +
													"ore\":10,\"nospec\":true,\"default_item_id\":101,\"item_type\":\"normal\",\"pics\":[],\"type_labels\":[],\"medicin" +
													"e_data\":{},\"logistics_store\":0}],\"gifts\":[],\"giftsItemLists\":[],\"rel_category_ids\":[],\"item_category" +
													"\":[],\"rel_tag_ids\":[],\"tag_list\":[],\"rel_brand_ids\":[],\"brand_list\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.info】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "marketing_id", required = true,
			description = "活动 ID（**必填正整数**；首字符非数字/+- 或解析失败/≤0 → 嵌入 422「marketing_id 必填」；前导数字宽松解析）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "marketing.info")
	@GetMapping(value = "/getinfo", name = "满减满折详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMarketingActivityInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "marketing_id", required = false) String marketingIdRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Long marketingId = parseOptionalLong(marketingIdRaw);
		if (marketingId == null || marketingId <= 0L) {
			throw new BadRequestException("marketing_id 必填");
		}
		Map<String, Object> data = marketingActivityInfoService.getMarketingActivityInfo(companyId, marketingId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "活动商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 3 query：page/pageSize（前导数字宽松解析，非法回退 1/20，最小 1）；"
							+ "marketing_id 可选（首字符非数字/+- 或解析失败 → null → 活动查无路径，**不报错**）。"
							+ "**活动查无 → activity=[]、行活动字段 null，仍成功**。"
							+ "分支：use_bound null/0 → 全场（店铺范围解析，data 增 newFilter/select_tags_list/brand_list 3 键）；"
							+ "关联 item_type=tag → 标签命中全量商品；brand/category → 按品牌/分类分页展开；normal → 关联分页。"
							+ "SKU 页固定 1/2000 上限，item_id DESC；行 = SKU 基础键（非 null 条件键）+ 规格/类型标签/药品富化 + 活动字段 merge"
							+ "（marketing_id/company_id 字符串、is_show/status 恒 true Boolean、item_brief=item_name）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**。副作用：无（只读）；GET 不触发 @ShopLog。"
							+ "@Activated(marketing.item.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "marketing.item.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/activity（查无 []）"
								+ "+ 全场分支 newFilter/select_tags_list/brand_list。本方法自身无 422 分支。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMarketingItemListSuccessEnvelopeDoc.class,
													PromotionsMarketingItemListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-full-store",
											summary = "全场分支（含 newFilter/select_tags_list/brand_list；activity 为摘要示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,\"company_id\":\"1\",\"item_na" +
													"me\":\"示例商品\",\"approve_status\":\"onsale\",\"store\":10,\"price\":1234,\"pics\":null,\"market_price\":1500,\"brief\"" +
													":\"\",\"item_type\":\"normal\",\"nospec\":true,\"goods_id\":100,\"item_category\":\"1\",\"type\":0,\"crossborder_tax_" +
													"rate\":\"\",\"taxstrategy_id\":0,\"taxation_num\":0,\"origincountry_id\":0,\"is_medicine\":0,\"is_prescription\":" +
													"0,\"special_type\":\"normal\",\"brand_logo\":\"\",\"distributor_id\":0,\"is_gift\":false,\"start_num\":0,\"default_" +
													"item_id\":101,\"logistics_store\":0,\"item_spec\":[],\"item_spec_desc\":\"\",\"type_labels\":[],\"medicine_data\"" +
													":{},\"marketing_id\":\"1\",\"marketing_type\":\"full_minus\",\"promotion_tag\":null,\"start_time\":1765296000,\"e" +
													"nd_time\":1765555200,\"is_show\":true,\"item_brief\":\"示例商品\",\"status\":true}],\"activity\":{\"marketing_id\":\"1" +
													"\",\"marketing_type\":\"full_minus\",\"status\":\"waiting\"},\"newFilter\":{\"company_id\":\"1\",\"distributor_id\":0" +
													"},\"select_tags_list\":[],\"brand_list\":{\"total_count\":0,\"list\":[]}}}"),
									@ExampleObject(
											name = "success-activity-missing",
											summary = "活动查无（activity=[]，行活动字段 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"activity\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【marketing.item.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（前导数字宽松解析；非法回退 1；最小 1；作用于关联/分类/品牌分支，SKU 页固定 1/2000）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（非法回退 20；最小 1）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "marketing_id", required = false,
			description = "活动 ID（可选；首字符非数字/+- 或前导解析失败 → null → 活动查无路径：activity=[]、行活动字段 null，不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "marketing.item.list")
	@GetMapping(value = "/getItemList", name = "活动商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(name = "marketing_id", required = false) String marketingIdRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 20);
		Long marketingId = parseOptionalLong(marketingIdRaw);
		Map<String, Object> data =
				marketingActivityItemListService.getActivityItemList(companyId, marketingId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePositivePagingInt(String raw, int defaultVal) {
		try {
			String s = raw == null ? "" : raw.trim();
			String digits = LeadingNumberParser.parseAsString(s);
			int v = Integer.parseInt(digits);
			return Math.max(1, v);
		} catch (Exception e) {
			return defaultVal;
		}
	}

	private static Long parseOptionalLong(String raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return null;
		}
		char c0 = t.charAt(0);
		if (!Character.isDigit(c0) && c0 != '+' && c0 != '-') {
			return null;
		}
		try {
			return Long.parseLong(LeadingNumberParser.parseAsString(t));
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
