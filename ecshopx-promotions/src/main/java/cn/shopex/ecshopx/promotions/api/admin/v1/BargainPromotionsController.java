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
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainTerminateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainTerminateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainTerminateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsBargainUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.BargainPromotionCreateService;
import cn.shopex.ecshopx.promotions.service.BargainPromotionsDeleteService;
import cn.shopex.ecshopx.promotions.service.BargainPromotionsListService;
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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
@Tag(name = "管理端-助力砍价", description = "助力活动创建/列表/详情/更新/终止/删除（promotions bargains）")
@RestController("promotionsAdminV1BargainPromotions")
@RequestMapping("/api/v1/promotions/bargains")
public class BargainPromotionsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final BargainPromotionCreateService bargainPromotionCreateService;
	private final BargainPromotionsListService bargainPromotionsListService;
	private final BargainPromotionsDeleteService bargainPromotionsDeleteService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public BargainPromotionsController(
			BargainPromotionCreateService bargainPromotionCreateService,
			BargainPromotionsListService bargainPromotionsListService,
			BargainPromotionsDeleteService bargainPromotionsDeleteService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.bargainPromotionCreateService = bargainPromotionCreateService;
		this.bargainPromotionsListService = bargainPromotionsListService;
		this.bargainPromotionsDeleteService = bargainPromotionsDeleteService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "Promotions.bargains.add")
	@PostMapping(name = "创建助力")
	public ResponseEntity<ApiResult<Map<String, Object>>> createBargain(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = bargainPromotionCreateService.createBargain(merged, requestLangTag);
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

	@Activated(routeAlias = "Promotions.bargains.list")
	@GetMapping(name = "助力列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBargainList(
			HttpServletRequest request,
			@RequestParam(name = "page", required = false) Integer page,
			@RequestParam(name = "pageSize", required = false) Integer pageSize) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		int p = page == null ? 1 : page;
		int s = pageSize == null ? 50 : pageSize;
		String itemNameContains = null;
		if (request.getParameterMap().containsKey("item_name")) {
			String in = request.getParameter("item_name");
			if (StringUtils.hasText(in)) {
				itemNameContains = in.trim();
			}
		}
		String titleContains = null;
		if (request.getParameterMap().containsKey("title")
				&& StringUtils.hasText(request.getParameter("item_name"))) {
			titleContains = String.valueOf(request.getParameter("title"));
		}
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				bargainPromotionsListService.getBargainList(
						companyId, itemNameContains, titleContains, p, s, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "助力详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：bargain_id（trim 空白 → 422「助力活动 id 必填」；非数字 → 422「活动id格式不正确」，本地化）。"
							+ "selectById 查无 / company_id null 或不符 → 422「只能查看本商户的助力活动详情」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=详情行恒 23 键（title/ad_pic 多语言非空覆盖；"
							+ "bargain_range JSON 解析空/非法→[]；people_range 空→null；help_pics 空→[]；"
							+ "**people_range/help_pics DB JSON 非法 → 422「数据解析失败」**；is_expired=end_time<now；item_id 字符串）。"
							+ "副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(Promotions.bargains.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.bargains.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=详情行恒 23 键。"
								+ "业务失败：data.status_code=422（助力活动 id 必填 / 活动id格式不正确 / 只能查看本商户的助力活动详情 / 数据解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsBargainDetailSuccessEnvelopeDoc.class,
													PromotionsBargainDetailBizFailEnvelopeDoc.class,
													PromotionsBargainDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（行恒 23 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_id\":1,\"company_id\":1,\"title\":\"砍价购\",\"ad_pic\":null,\"item_" +
													"name\":\"示例商品\",\"item_pics\":null,\"item_intro\":null,\"mkt_price\":2000,\"price\":1500,\"limit_num\":1,\"order_n" +
													"um\":0,\"bargain_rules\":null,\"bargain_range\":[],\"people_range\":null,\"min_price\":100,\"begin_time\":17652" +
													"96000,\"end_time\":1765555200,\"share_msg\":null,\"help_pics\":[],\"created\":1764806400,\"updated\":176480640" +
													"0,\"is_expired\":false,\"item_id\":\"101\"}}"),
									@ExampleObject(
											name = "fail-foreign",
											summary = "查无/跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能查看本商户的助力活动详情\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.bargains.detail】\","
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
	@Parameter(in = ParameterIn.PATH, name = "bargain_id", required = true,
			description = "助力活动 ID（trim 空白 → 嵌入 422「助力活动 id 必填」；非数字 → 422「活动id格式不正确」；查无/跨公司 → 422）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "Promotions.bargains.detail")
	@GetMapping(value = "/{bargain_id}", name = "助力详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBargainDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("bargain_id") String bargainId) {
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		String raw = bargainId == null ? "" : bargainId.trim();
		if (!StringUtils.hasText(raw)) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.bargain.bargain_id_required", null, locale),
					Map.of("bargain_id", List.of("validation.required")));
		}
		long bargainIdLong;
		try {
			bargainIdLong = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.bargain.bargain_id_invalid", null, locale),
					Map.of("bargain_id", List.of("validation.invalid")));
		}
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Map<String, Object> row =
				bargainPromotionsListService.getBargainDetail(companyId, bargainIdLong, acceptLanguage);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "更新助力",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：path bargain_id（**恒覆盖 merged 同名键**；必填 ≥0，空白「助力活动 id 必填」/非数字或负「活动id格式不正确」）"
							+ "+ @FlexibleBody Map required=true（空 body → 422「请求体不能为空」；query 先取 body 覆盖）；company_id 由 JWT 强制覆盖。"
							+ "校验链：12 项参数（6 必填 trim + price/mkt_price 正小数元 + limit_num 正整数 + people_range{min,max} + help_pics 非空数组 + item_id 数字）→ "
							+ "时间必填 begin<end → 元转分 DOWN 截断 → min_price ∈(0,price] 且 <mkt_price → 差价 ≥1 元 → min≥1/max≥1/max>min → "
							+ "跨促销冲突 guard → 赠品 SKU 拒绝 → **有用户发起不可编辑** → 查无 → **已结束不可编辑**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新后回读行恒 23 键（cutdown_range/order_num/created 保留原值）。"
							+ "副作用：updateById 全字段覆盖 + 多语言 upsert + 回读；**无 @Transactional**；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(Promotions.bargains.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.bargains.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新助力请求体（12 必填 + 时间/底价；bargain_id 取路径；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsBargainUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"title\":\"砍价购(改)\",\"ad_pic\":\"https://example.com/ad.png\","
																	+ "\"item_name\":\"示例商品\",\"item_pics\":\"https://example.com/item.png\","
																	+ "\"item_id\":101,\"price\":\"15.00\",\"mkt_price\":\"20.00\",\"min_price\":\"1.00\","
																	+ "\"limit_num\":1,\"bargain_rules\":\"每人砍一刀\","
																	+ "\"people_range\":{\"min\":2,\"max\":5},\"share_msg\":\"快来帮我砍价\","
																	+ "\"help_pics\":[\"https://example.com/flip.png\"],"
																	+ "\"begin_time\":\"2026-12-10\",\"end_time\":\"2026-12-13\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后行恒 23 键。"
								+ "业务失败：data.status_code=422（文案族见 BizFail javadoc：参数/时间/价格/人数/冲突/赠品/已发起/已结束/查无）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsBargainUpdateSuccessEnvelopeDoc.class,
													PromotionsBargainUpdateBizFailEnvelopeDoc.class,
													PromotionsBargainUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（行恒 23 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_id\":1,\"company_id\":1,\"title\":\"砍价购(改)\",\"ad_pic\":\"https:/" +
													"/example.com/ad.png\",\"item_name\":\"示例商品\",\"item_pics\":\"https://example.com/item.png\",\"item_intro\":null" +
													",\"mkt_price\":2000,\"price\":1500,\"limit_num\":1,\"order_num\":0,\"bargain_rules\":\"每人砍一刀\",\"bargain_range\":[" +
													"],\"people_range\":{\"min\":2,\"max\":5},\"min_price\":100,\"begin_time\":1765296000,\"end_time\":1765555200,\"sh" +
													"are_msg\":\"快来帮我砍价\",\"help_pics\":[\"https://example.com/flip.png\"],\"created\":1764806400,\"updated\":176480" +
													"9600,\"is_expired\":false,\"item_id\":\"101\"}}"),
									@ExampleObject(
											name = "fail-has-users",
											summary = "已有用户发起（嵌入 422）",
											value = "{\"data\":{\"message\":\"助力活动已经有用户发起，不能编辑！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "活动已结束（嵌入 422）",
											value = "{\"data\":{\"message\":\"助力活动已经结束，不能编辑！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.bargains.update】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "bargain_id", required = true,
			description = "助力活动 ID（恒覆盖 body/query 同名键；空白 → 422「助力活动 id 必填」；非数字或负数 → 422「活动id格式不正确」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "Promotions.bargains.update")
	@PutMapping(value = "/{bargain_id}", name = "更新助力", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateBargain(
			@Parameter(hidden = true) @PathVariable("bargain_id") String bargainId,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = mergeInput(request, body);
		merged.put("bargain_id", bargainId);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = bargainPromotionCreateService.updateBargain(merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "终止助力",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**本方法不读取 Operator JWT company_id**（无「未登录」/包装 401001 分支；也无 company 归属校验，selectById 跨公司可终止）。"
							+ "入参 1 path：bargain_id（空白/非数字/<1 → 422「废除助力活动出错.」三种共用，本地化）。"
							+ "selectById 查无 → 422「助力活动不存在！」；**end_time>now → UPDATE end_time/updated=now**（0 行/回读 null → 422「bargain_id={id}的助力活动不存在」）；"
							+ "**已过期 → 不写库直接回读返回（幂等成功）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=终止后行恒 23 键（复用详情行结构；people_range/help_pics DB JSON 非法 → 422「数据解析失败」）。"
							+ "副作用（@Transactional）：条件 UPDATE；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(Promotions.bargains.terminate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.bargains.terminate")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=终止后行恒 23 键（已过期幂等成功）。"
								+ "业务失败：data.status_code=422（废除助力活动出错. / 助力活动不存在！ / bargain_id={id}的助力活动不存在 / 数据解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsBargainTerminateSuccessEnvelopeDoc.class,
													PromotionsBargainTerminateBizFailEnvelopeDoc.class,
													PromotionsBargainTerminateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "终止成功（end_time=now，行恒 23 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_id\":1,\"company_id\":1,\"title\":\"砍价购\",\"ad_pic\":null,\"item_" +
													"name\":\"示例商品\",\"item_pics\":null,\"item_intro\":null,\"mkt_price\":2000,\"price\":1500,\"limit_num\":1,\"order_n" +
													"um\":0,\"bargain_rules\":null,\"bargain_range\":[],\"people_range\":{\"min\":2,\"max\":5},\"min_price\":100,\"begi" +
													"n_time\":1765296000,\"end_time\":1764809600,\"share_msg\":null,\"help_pics\":[],\"created\":1764806400,\"updat" +
													"ed\":1764809600,\"is_expired\":false,\"item_id\":\"101\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "路径 id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"废除助力活动出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"助力活动不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.bargains.terminate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）。本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Parameter(in = ParameterIn.PATH, name = "bargain_id", required = true,
			description = "助力活动 ID（空白/非数字/<1 → 嵌入 422「废除助力活动出错.」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "Promotions.bargains.terminate")
	@PutMapping(value = "/termination/{bargain_id}", name = "终止助力")
	public ResponseEntity<ApiResult<Map<String, Object>>> terminateBargain(
			@Parameter(hidden = true) @PathVariable("bargain_id") String bargainId) {
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> row = bargainPromotionCreateService.terminateBargain(bargainId, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "删除助力",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：bargain_id（trim 后空白 → 422「助力活动 id 必填」；非数字 → 422「活动id格式不正确」；<1 → 422「删除助力活动出错.」；文案本地化）。"
							+ "业务校验：selectById 查无 → 422「bargain_id={id}的砍价活动不存在」；company 不符 → 422「删除助力活动信息有误.」；"
							+ "**user_bargains 有参与记录 → 422「助力活动已经有用户发起，不能删除.」**；deleteById 0 行 → 422「bargain_id={id}的助力活动不存在」。"
							+ "**成功为 HTTP 200 空 body（Content-Type application/json，无任何 JSON 字段）**。"
							+ "副作用（@Transactional）：物理 DELETE promotions_bargain_promotions；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "失败信封 fieldErrors 不透出（GlobalExceptionHandler 不展开）。"
							+ "@Activated(**Promotions.bargains.update**，删除复用 update 别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.bargains.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**空 body**（无 JSON）。业务失败也走 HTTP 200：data.status_code=422（7 条文案见 BizFail javadoc）；"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content = {
					@Content(
							mediaType = "application/json",
							schema =
									@Schema(
											oneOf = {
												PromotionsBargainDeleteBizFailEnvelopeDoc.class,
												PromotionsBargainDeleteActivatedFailEnvelopeDoc.class
											}),
							examples = {
								@ExampleObject(
										name = "success-empty-body",
										summary = "删除成功（实际响应为空 body，此空对象仅为占位示意）",
										value = "{}"),
								@ExampleObject(
										name = "fail-has-users",
										summary = "已有用户发起（嵌入 422）",
										value = "{\"data\":{\"message\":\"助力活动已经有用户发起，不能删除.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-not-found",
										summary = "活动查无（嵌入 422，bargain_id 回填）",
										value = "{\"data\":{\"message\":\"bargain_id=1的砍价活动不存在\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-activated",
										summary = "@Activated 菜单权限失败（status_code=500 + code）",
										value =
												"{\"data\":{\"message\":\"您没有操作权限【Promotions.bargains.update】\","
														+ "\"status_code\":500,\"code\":400500}}")
							})
				}),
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
	@Parameter(in = ParameterIn.PATH, name = "bargain_id", required = true,
			description = "助力活动 ID（trim 空白 → 422「助力活动 id 必填」；非数字 → 422「活动id格式不正确」；<1 → 422「删除助力活动出错.」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "Promotions.bargains.update")
	@DeleteMapping(value = "/{bargain_id}", name = "删除助力")
	public ResponseEntity<Void> deleteBargain(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("bargain_id") String bargainId) {
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long bargainIdLong = parseBargainIdPathForDelete(bargainId, locale);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		bargainPromotionsDeleteService.deleteBargain(companyId, bargainIdLong, locale);
		return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).build();
	}

	private long parseBargainIdPathForDelete(String bargainId, Locale locale) {
		String raw = bargainId == null ? "" : bargainId.trim();
		if (!StringUtils.hasText(raw)) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.bargain.bargain_id_required", null, locale),
					Map.of("bargain_id", List.of("validation.required")));
		}
		long id;
		try {
			id = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.bargain.bargain_id_invalid", null, locale),
					Map.of("bargain_id", List.of("validation.invalid")));
		}
		if (id < 1L) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.bargain.delete_bargain_error", null, locale),
					Map.of("bargain_id", List.of("validation.min.numeric")));
		}
		return id;
	}
}
