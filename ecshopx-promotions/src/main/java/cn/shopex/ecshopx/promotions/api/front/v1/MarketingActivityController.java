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

package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMarketingItemListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMarketingItemListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontPlusPriceBuyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontPlusPriceBuyItemListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSkuMarketingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.MarketingActivityItemListService;
import cn.shopex.ecshopx.promotions.service.PlusPriceBuyItemListService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-营销活动", description = "H5/wxapp 满促活动与商品列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("promotionsFrontV1MarketingActivity")
@RequestMapping("/api/v1/h5app/wxapp/promotion")
public class MarketingActivityController {

	private final MarketingActivityItemListService marketingActivityItemListService;
	private final CompanyDefaultCurrencyService companyDefaultCurrencyService;
	private final MessageSource messageSource;
	private final MarketingActivityCatalogAccess marketingActivityCatalogAccess;
	private final SkuValidMarketingActivityService skuValidMarketingActivityService;
	private final PlusPriceBuyItemListService plusPriceBuyItemListService;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public MarketingActivityController(
			MarketingActivityItemListService marketingActivityItemListService,
			CompanyDefaultCurrencyService companyDefaultCurrencyService,
			MessageSource messageSource,
			MarketingActivityCatalogAccess marketingActivityCatalogAccess,
			SkuValidMarketingActivityService skuValidMarketingActivityService,
			PlusPriceBuyItemListService plusPriceBuyItemListService,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.marketingActivityItemListService = marketingActivityItemListService;
		this.companyDefaultCurrencyService = companyDefaultCurrencyService;
		this.messageSource = messageSource;
		this.marketingActivityCatalogAccess = marketingActivityCatalogAccess;
		this.skuValidMarketingActivityService = skuValidMarketingActivityService;
		this.plusPriceBuyItemListService = plusPriceBuyItemListService;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "加价购商品",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（分组默认 FrontToken；"
							+ "拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**marketing_id 缺失/解析失败/<1 → 直接返回 data=[]**（**早于鉴权与公司解析**，不报错）。"
							+ "活动查无或 marketing_type≠plus_price_buy → 嵌入 422「活动不存在」。"
							+ "page/pageSize 宽松解析（前导数字，max(1,…)，失败回落 1/20，无上限）。"
							+ "data 恒 4 键 {list,total_count,promotion_activity,cur}。"
							+ "**PHP 兼容线格式**：行内除 nospec/without_return/is_checked（布尔）与 plus_price/gift_num（原值）外，"
							+ "**其余标量字符串化**（Boolean→\"1\"/\"0\"，Number→toString），嵌套递归同规则；"
							+ "promotion_activity 亦多为字符串。"
							+ "行 = 赠品配置 16 键 + 命中 SKU 时并入商品行键与 plus_price + 条件 is_checked（Redis 选中项）。"
							+ "副作用：无写库（读 Redis 选中项）。",
			operationId = "h5app.wxapp.promotion.pluspricebuy.getItemList",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "marketing_id", required = false,
						description = "加价购活动 ID（可选；**缺失/非数字/<1 → data=[]**，不报错；命中但类型不符 → 嵌入 422）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；缺省 1；前导数字解析后 max(1,…)，失败回落 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；缺省 20；解析同上，**无上限**）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,total_count,promotion_activity,cur}；"
								+ "**marketing_id 缺失/非法时 data=[]**。业务失败同 200：{data:{message:活动不存在,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontPlusPriceBuyItemListSuccessEnvelopeDoc.class,
									PromotionsFrontPlusPriceBuyBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中活动（行节选；多数标量字符串化）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":\"701\",\"marketing_id\":\"12\",\"item_id\":\"1002\","
															+ "\"item_type\":\"normal\",\"item_name\":\"加价购商品\",\"price\":\"990\","
															+ "\"store\":\"100\",\"gift_num\":1,\"pics\":[\"https://cdn.example.com/g.jpg\"],"
															+ "\"without_return\":false,\"condition_type\":\"totalfee\","
															+ "\"filter_full\":\"100.00\",\"item_spec_desc\":\"\",\"company_id\":\"38\","
															+ "\"created\":\"1765123200\",\"updated\":\"1765123200\","
															+ "\"plus_price\":990,\"nospec\":true,\"logistics_store\":\"0\"}],"
															+ "\"total_count\":1,\"promotion_activity\":{\"marketing_id\":\"12\","
															+ "\"marketing_type\":\"plus_price_buy\",\"start_time\":\"1765296000\","
															+ "\"end_time\":\"1765555200\",\"left_time\":86400,\"company_id\":\"38\"},"
															+ "\"cur\":{\"id\":1,\"currency\":\"CNY\",\"symbol\":\"￥\",\"rate\":1}}}"),
									@ExampleObject(
											name = "success-empty-id",
											summary = "marketing_id 缺失/非法（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动不存在或类型不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。"
								+ "**marketing_id 非法时不会走到这里**（提前返回 []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/pluspricebuy/getItemList", name = "加价购商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getPlusPriceBuyItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "marketing_id", required = false) String marketingIdRaw,
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		Long mid = parseOptionalLong(marketingIdRaw);
		if (mid == null || mid < 1L) {
			return ResponseEntity.ok(ApiResult.<Object>ok(Collections.emptyList()));
		}
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 20);
		Map<String, Object> data = plusPriceBuyItemListService.getPlusPriceBuyItem(companyId, userId, mid, page, pageSize);
		data.put(
				"cur",
				companyDefaultCurrencyService.toCurResponseMap(companyDefaultCurrencyService.getCur(companyId)));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "SKU营销",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链失败或 company 属性非正 → 真实 401 Dingo 401001（固定英文文案）。**不校验 claims.user_id**（匿名 userId=0）。无 body。"
							+ "**item_id 可选**：给出时先查该 SKU 的 distributor_id 作为门店过滤依据，并只返回命中该 SKU 的活动；"
							+ "**缺省时返回该公司当前时间窗内全部可展示活动**（不做 SKU 命中过滤）。"
							+ "筛选链：排除 member_preference；use_bound>0 时须命中 SKU 且有关联行；shop_ids 门店匹配；"
							+ "platform 模式下 distributor_id 须等于 source_id；valid_grade 等级匹配；人群标签匹配。"
							+ "**data 恒 1 键 promotion_activity，无命中时值为 null（不是 []）**。"
							+ "行含活动字段 + items（**商品 ID 字符串为动态键**的映射，无关联时 []）+ condition_rules 文案 + status/last_seconds；"
							+ "**usedCount 仅 userId>0 时出现**（读 Redis 参与次数）；full_gift/plus_price_buy 另加 gifts（及 giftsItemLists/plusitems）。"
							+ "副作用：无写库（读 Redis）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.getskumarketing",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = false,
						description = "商品 ID（可选；前导数字解析；给出时按该 SKU 过滤活动并据其 distributor_id 做门店匹配，缺省则返回全部可展示活动）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）", example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={promotion_activity}（活动行数组；**无命中时该键值为 null**）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSkuMarketingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中活动（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"promotion_activity\":[{"
															+ "\"marketing_id\":\"12\",\"marketing_type\":\"full_discount\","
															+ "\"marketing_name\":\"双十一满减\",\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"use_bound\":1,\"use_shop\":0,\"shop_ids\":[\"all\"],\"valid_grade\":[],"
															+ "\"condition_type\":\"totalfee\",\"condition_value\":[{\"totalfee\":\"100\",\"discount\":\"10\"}],"
															+ "\"promotion_tag\":\"满减\",\"company_id\":\"38\",\"source_id\":\"0\","
															+ "\"items\":{\"1001\":{\"item_id\":\"1001\",\"marketing_id\":\"12\",\"price\":\"9900\"}},"
															+ "\"member_grade\":[],\"condition_rules\":\"满100元减10元\","
															+ "\"start_date\":\"2026-12-10 00:00:00\",\"end_date\":\"2026-12-13 00:00:00\","
															+ "\"status\":\"ongoing\",\"last_seconds\":86400,\"usedCount\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（值为 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"promotion_activity\":null}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或 company 属性非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/getskumarketing", name = "SKU营销", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getValidMarketingActivityByItemId(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "item_id", required = false) String itemIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		Long itemId = parseOptionalLong(itemIdRaw);
		long distributorId = 0L;
		if (itemId != null) {
			Map<String, Object> narrow = marketingActivityCatalogAccess.loadItemNarrowMapForSkuMarketing(companyId, itemId);
			if (narrow != null) {
				Object d = narrow.get("distributor_id");
				if (d instanceof Number n) {
					distributorId = n.longValue();
				}
			}
		}
		List<Map<String, Object>> listOrNull =
				skuValidMarketingActivityService.getValidMarketingActivityByItemId(companyId, itemId, userId, distributorId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("promotion_activity", listOrNull == null || listOrNull.isEmpty() ? null : listOrNull);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "满促商品",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer H5 JWT（不检查 disabled）→ appid/authorizer-appid → 固定系统公司 → query company_id → Origin；"
							+ "全失败或 company 属性非正 → 真实 401 Dingo 401001（固定英文文案）。**不校验 claims.user_id**（匿名时为 0，参与人群匹配）。无 body。"
							+ "**marketing_id 必填语义**：缺失/空白/首字符非数字或 +/-/解析失败/≤0 → 嵌入 422「活动已失效」；"
							+ "活动行查无 → 同文案；**人群不匹配 → 422「您不在该活动适用人群内」**。"
							+ "page/pageSize 宽松解析（前导数字，Math.max(1,…)，失败回落 1/20，**无上限**）。"
							+ "**分支**：use_bound=0/null → 全店商品分页，data 另加 newFilter/select_tags_list/brand_list；"
							+ "否则按关联 item_type 走 tag（**不分页**）/brand/category 或 normal 分页。"
							+ "随后统一按 item_id 取 SKU 行（**内部固定第 1 页、上限 2000**，item_id DESC）并合并活动字段。"
							+ "data：total_count/list/activity（活动缺失 → **[]**）+ 控制器追加 **cur**（默认币种，无行 → {}）。"
							+ "行含 SKU 基础键 + 规格/类型标签/药品条件键 + 活动字段（is_show/status 写死 true，company_id 被活动值覆盖为字符串）。"
							+ "副作用：无写库（默认币种读取可能触发币种初始化）。",
			operationId = "h5app.wxapp.promotion.fullpromotion.getitemlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "marketing_id", required = true,
						description = "满促活动 ID（**必填语义**；前导数字解析为正 long，否则嵌入 422「活动已失效」）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；缺省 1；前导数字解析后 Math.max(1,…)，失败回落 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；缺省 20；解析同上，**无上限**；tag 分支不分页）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）", example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list,activity,cur}（全店分支另加 newFilter/select_tags_list/brand_list）。"
								+ "业务失败同 200：{data:{message,status_code:422}}（活动已失效 / 您不在该活动适用人群内）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontMarketingItemListSuccessEnvelopeDoc.class,
									PromotionsFrontMarketingItemListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-fullstore",
											summary = "全店分支（含 newFilter/select_tags_list/brand_list；行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"item_id\":1001,\"company_id\":\"38\",\"item_name\":\"示例商品\","
															+ "\"approve_status\":\"onsale\",\"store\":100,\"price\":9900,"
															+ "\"pics\":[\"https://cdn.example.com/1.jpg\"],\"market_price\":19900,"
															+ "\"item_type\":\"normal\",\"nospec\":true,\"goods_id\":2001,"
															+ "\"brand_logo\":\"\",\"distributor_id\":0,\"logistics_store\":0,"
															+ "\"item_spec\":[],\"item_spec_desc\":\"\",\"type_labels\":[],"
															+ "\"medicine_data\":{},\"marketing_id\":\"12\",\"marketing_type\":\"full_discount\","
															+ "\"promotion_tag\":\"满减\",\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"is_show\":true,\"item_brief\":\"示例商品\",\"status\":true}],"
															+ "\"activity\":{\"marketing_id\":\"12\",\"marketing_type\":\"full_discount\","
															+ "\"use_bound\":0,\"status\":\"ongoing\",\"last_seconds\":86400,\"company_id\":\"38\"},"
															+ "\"newFilter\":{\"company_id\":\"38\",\"distributor_id\":0},"
															+ "\"select_tags_list\":[],\"brand_list\":{\"total_count\":0,\"list\":[]},"
															+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\",\"title\":\"中国人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true}}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "marketing_id 缺失/活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-crowd",
											summary = "不在适用人群（嵌入 422）",
											value = "{\"data\":{\"message\":\"您不在该活动适用人群内\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或 company 属性非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/fullpromotion/getitemlist", name = "满促商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getMarketingActivityItemsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "marketing_id", required = false) String marketingIdRaw,
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(name = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		Long marketingId = parseOptionalLong(marketingIdRaw);
		if (marketingId == null || marketingId <= 0L) {
			Locale locale = RequestMessageLocale.messageLocale(
					langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
			throw new ResourceException(
					messageSource.getMessage("promotions.marketing.activity_expired", null, locale));
		}
		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 20);
		Map<String, Object> data =
				marketingActivityItemListService.getActivityItemList(
						companyId, marketingId, page, pageSize, true, userId);
		CurrencyExchangeRate curRow = companyDefaultCurrencyService.getCur(companyId);
		data.put("cur", companyDefaultCurrencyService.toCurResponseMap(curRow));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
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

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long parseAuthUserIdFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("user_id");
		if (v == null) {
			return 0L;
		}
		try {
			long parsed = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return parsed > 0L ? parsed : 0L;
		} catch (NumberFormatException e) {
			return 0L;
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
