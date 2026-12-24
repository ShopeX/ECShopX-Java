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

package cn.shopex.ecshopx.goods.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.goods.service.ItemsCategoryQueryService;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontCategoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontChildrenCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontCategoryInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontLevelCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontPromoterCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontShopCategoryLevelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontBizFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@Tag(name = "H5-商品分类", description = "wxapp 商品分类树/子分类/等级/店铺上架/详情/推广分类（goods category front）")
@RestController("goodsFrontV1Category")
@RequestMapping("/api/v1/h5app/wxapp/goods")
public class CategoryController {

	private final ItemsCategoryQueryService itemsCategoryQueryService;

	public CategoryController(ItemsCategoryQueryService itemsCategoryQueryService) {
		this.itemsCategoryQueryService = itemsCategoryQueryService;
	}

	@Operation(
			summary = "商品分类",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；JWT distributor_id 参与店铺规则解析。"
					+ "is_main_category（1/true/yes 主类目；缺省/0/false 非主；按产品模型/店铺解析可覆写）；distributor_id 原生 Long（非数字 → Spring 转换失败）；only_top 真值（1/true/yes/非零数字）→ 单层顶级；country_code 缺省 zh-CN 多语言覆盖。"
					+ "恒过滤 is_show_front=1；非主类目无树且满足回退条件 → 主类目重查；若最终为销售分类且开启「分类可售过滤开关」（goods:category:saleable_filter:{companyId}=1），"
					+ "按 distributor_id=0 主站在售商品或 distributor_id>0 门店可售商品剪枝（剪空不回退主类目）；顶层无效 customize_page_id 归 0；is_main_category 全树覆写 Boolean。"
					+ "**data 为树数组**（白名单节点：category_id/category_name/category_level/parent_id/url_key〔未配置为空串〕/is_main_category/level/children 恒在 + 条件 image_url/customize_page_id/has_children〔仅单层〕/profit 3 键〔主类目三级有配置〕）。sort DESC, created ASC。只读。",
			operationId = "h5app.wxapp.goods.category.list",
			parameters = {
				@Parameter(name = "is_main_category", in = ParameterIn.QUERY,
						description = "主类目开关（1/true/yes 主；缺省/0/false 非主；产品模型可覆写）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（原生 Long；非数字 → Spring 类型转换失败；参与产品模型店铺规则）", example = "0", schema = @Schema(type = "integer")),
				@Parameter(name = "only_top", in = ParameterIn.QUERY,
						description = "仅顶级（1/true/yes/非零数字 → parent_id=0 单层；缺省 false）", example = "false", schema = @Schema(type = "string", defaultValue = "false")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖 category_name；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=分类树数组（白名单节点键集见 GoodsFrontCategoryNode；无命中 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontCategoryListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两级树（非主类目）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":\"1\",\"category_name\":\"服装\",\"category_level\":\"1\",\"parent_id\":\"0\",\"image_url\":null,\"customize_page_id\":null,\"is_main_category\":false,\"level\":0,\"children\":[{\"category_id\":\"2\",\"category_name\":\"上衣\",\"category_level\":\"2\",\"parent_id\":\"1\",\"image_url\":null,\"customize_page_id\":null,\"is_main_category\":false,\"level\":1,\"children\":[]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/category", name = "商品分类")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "is_main_category", required = false) String isMainCategory,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) Long distributorId,
			@Parameter(hidden = true) @RequestParam(name = "only_top", required = false, defaultValue = "false") String onlyTop,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		long companyId = parseCompanyIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		List<Map<String, Object>> data = itemsCategoryQueryService.getWxappCategoryList(companyId, isMainCategory,
				distributorId, onlyTop, countryCode, jwtDistributorId);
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

	@SuppressWarnings("unchecked")
	private static long parseJwtDistributorIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return 0L;
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object v = claims.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "分类子分类",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；JWT distributor_id 参与店铺规则。"
					+ "cat_id（path）原样字符串作 parent_id 等值（**不校验数字/存在性**，无匹配 → total_count 0 空列表）；distributor_id 原生 Long 非 null 且 ≠0 才过滤；country_code 缺省 zh-CN 多语言覆盖。"
					+ "data 2 固定键 total_count/list；**行为 fromListEntity 25 平铺键**（多数字符串化；is_main_category 保持字符串 1/0 不覆写 Boolean；无 children/level/分润/白名单裁剪）；created DESC 固定第 1 页 100 条。只读。",
			operationId = "h5app.wxapp.goods.category.children",
			parameters = {
				@Parameter(name = "cat_id", in = ParameterIn.PATH, required = true,
						description = "父分类 id（原样字符串等值 parent_id；不校验数字；无匹配 → 空列表）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（原生 Long；非 null 且 ≠0 才过滤；非数字 → Spring 转换失败）", example = "0", schema = @Schema(type = "integer")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖 category_name；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list}（行 25 平铺键；无命中 list=[]）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontChildrenCategorySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行 25 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"category_id\""
											+ ":\"2\",\"company_id\":\"11\",\"category_name\":\"上衣\",\"category_code\":null,\"parent_id"
											+ "\":\"1\",\"category_level\":\"2\",\"is_main_category\":\"0\",\"is_show_front\":\"1\",\"p"
											+ "ath\":\"0,1\",\"distributor_id\":\"0\",\"sort\":\"0\",\"goods_params\":null,\"goods_spec"
											+ "\":null,\"image_url\":null,\"crossborder_tax_rate\":null,\"created\":\"1767139200\",\"up"
											+ "dated\":\"0\",\"customize_page_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taoba"
											+ "o\":null,\"parent_id_taobao\":null,\"taobao_category_info\":null,\"invoice_tax_rate_id\""
											+ ":null,\"invoice_tax_rate\":null,\"regionauth_id\":\"0\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/category/{cat_id}", name = "分类子分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> getChildrenCategorys(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("cat_id") String catId,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) Long distributorId,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		long companyId = parseCompanyIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		Map<String, Object> data = itemsCategoryQueryService.getWxappChildrenCategorys(companyId, catId, distributorId,
				countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "指定等级分类列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；JWT distributor_id 参与店铺规则。"
					+ "**category_level 被接收但忽略**（签名 unused）；is_main_category 1/true/yes 主类目缺省非主；distributor_id 宽松 Long >0 才过滤；country_code 缺省 zh-CN。"
					+ "链路：distributor_id>0 且销售分类且开启分类可售过滤开关 → 仅取该店可售商品关联的顶级销售分类（空则直接返回 0）；"
					+ "否则推广 goodsMode=select → 仅 rebate=1 商品；有效店铺+平台在售商品 → 关联分类 → 顶级类目 id 集 → 平面列表。"
					+ "data 2 固定键 total_count/list（行 fromListEntity 25 平铺键，is_main_category 字符串 1/0；created DESC 全量不分页）。只读。",
			operationId = "h5app.wxapp.goods.categorylevel",
			parameters = {
				@Parameter(name = "is_main_category", in = ParameterIn.QUERY,
						description = "主类目开关（1/true/yes 主；缺省/0/false 非主）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；空白/非数字/≤0 忽略；>0 过滤）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖 category_name；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN")),
				@Parameter(name = "category_level", in = ParameterIn.QUERY,
						description = "**被接收但忽略**（历史参数，服务端不读取）", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list}（顶级类目 25 平铺键行；无命中 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontLevelCategorySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选，完整 25 键见 GoodsFrontCategoryFlatRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"category_id\":\"1\",\"company_id\":\"11\",\"category_name\":\"服装\",\"category_code\":null,\"parent_id\":\"0\",\"category_level\":\"1\",\"is_main_category\":\"1\",\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id\":\"0\",\"sort\":\"0\",\"goods_params\":null,\"goods_spec\":null,\"image_url\":null,\"crossborder_tax_rate\":null,\"created\":\"1767139200\",\"updated\":\"0\",\"customize_page_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taobao\":null,\"parent_id_taobao\":null,\"taobao_category_info\":null,\"invoice_tax_rate_id\":null,\"invoice_tax_rate\":null,\"regionauth_id\":\"0\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/categorylevel", name = "指定等级分类列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLevelCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "is_main_category", required = false) String isMainCategory,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode,
			@Parameter(hidden = true) @RequestParam(name = "category_level", required = false) String categoryLevelIgnored) {
		long companyId = parseCompanyIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		Map<String, Object> data = itemsCategoryQueryService.getWxappLevelCategoryList(companyId, isMainCategory,
				distributorIdRaw, countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "小店上架分类",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选（导购门店维度）；JWT distributor_id 参与合并。"
					+ "shop_user_id 正 Long 优先作推广范围 user（否则登录会员）；goodsMode=all 全部推广商品否则 rebate=1 → 上架货品 → 关联分类顶级 id（空则不限类目范围）。"
					+ "推广货品已推导 category_id_in 时不再叠导购门店 distributor 过滤（避免平台销售分类 distributor_id=0 被门店 IN 滤空）；"
					+ "否则推广范围 user 导购门店 id 集（前 500）→ distributor_id_in，或 distributor_id 宽松 Long >0。is_main_category 1/true/yes 主类目；country_code 缺省 zh-CN。"
					+ "data 2 固定键 total_count/list（25 平铺键行复用 GoodsFrontCategoryFlatRow；created DESC 全量）。只读。",
			operationId = "h5app.wxapp.goods.shopcategorylevel",
			parameters = {
				@Parameter(name = "shop_user_id", in = ParameterIn.QUERY,
						description = "推广范围会员 id（正 Long 优先；非法回落登录会员）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；导购门店集非空时被忽略）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "is_main_category", in = ParameterIn.QUERY,
						description = "主类目开关（1/true/yes 主；缺省非主）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list}（25 平铺键行；无命中 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontShopCategoryLevelSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选，完整 25 键见 GoodsFrontCategoryFlatRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"category_id\":\"1\",\"company_id\":\"11\",\"category_name\":\"服装\",\"category_code\":null,\"parent_id\":\"0\",\"category_level\":\"1\",\"is_main_category\":\"1\",\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id\":\"0\",\"sort\":\"0\",\"goods_params\":null,\"goods_spec\":null,\"image_url\":null,\"crossborder_tax_rate\":null,\"created\":\"1767139200\",\"updated\":\"0\",\"customize_page_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taobao\":null,\"parent_id_taobao\":null,\"taobao_category_info\":null,\"invoice_tax_rate_id\":null,\"invoice_tax_rate\":null,\"regionauth_id\":\"0\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/shopcategorylevel", name = "小店上架分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShopShelvesCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "shop_user_id", required = false) String shopUserIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "is_main_category", required = false) String isMainCategory,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		long companyId = parseCompanyIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		long authUserId = parseOptionalUserIdFromRequest(request);
		Map<String, Object> data = itemsCategoryQueryService.getWxappShopShelvesCategoryList(companyId, shopUserIdRaw,
				authUserId, distributorIdRaw, isMainCategory, countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品分类信息",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；JWT distributor_id 参与店铺规则。"
					+ "category_id 必填（缺失/空白 → BadRequest fieldErrors category_id=validation.required embedded 422；非数字/<1 → 请传递商品分类，类级 DINGO_400 → 嵌入 422）；distributor_id 宽松 Long（空白/非数字/≤0 视为未传，>0 过滤子树）；country_code 缺省 zh-CN。"
					+ "分类不存在 → 嵌入 422 未获取到分类详情；子树建树为空 → 422 未获取到分类信息。"
					+ "data 单节点 9 固定键（category_id/category_name/category_level〔有效值优先否则树 level〕/parent_id/path/sort/image_url/distributor_id/customize_page_id〔null→字符串 0〕）+ **仅有非空子列表才输出 children**（子树递归同白名单）。只读。",
			operationId = "h5app.wxapp.goods.categoryinfo",
			parameters = {
				@Parameter(name = "category_id", in = ParameterIn.QUERY, required = true,
						description = "分类 id（必填正 Long；缺失 → 422 请传递商品分类〔fieldErrors〕；非数字/<1 → 422）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松解析；空白/非数字/≤0 视为未传；>0 过滤子树）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖 category_name；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=单节点 9 键（有子分类附 children 子树）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（请传递商品分类/未获取到分类详情/未获取到分类信息，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontCategoryInfoSuccessEnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-with-children",
											summary = "含子树",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":\"1\",\"category_name\":\"服装\",\"category_level\":\"1\",\"parent_id\":\"0\",\"path\":\"0\",\"sort\":\"0\",\"image_url\":null,\"distributor_id\":\"0\",\"customize_page_id\":\"0\",\"children\":[{\"category_id\":\"2\",\"category_name\":\"上衣\",\"category_level\":\"2\",\"parent_id\":\"1\",\"path\":\"0,1\",\"sort\":\"0\",\"image_url\":null,\"distributor_id\":\"0\",\"customize_page_id\":\"0\"}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "分类不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未获取到分类详情\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/categoryinfo", name = "商品分类信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCategoryInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "category_id", required = false) String categoryIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		long companyId = parseCompanyIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		Long distributorIdParam = parseOptionalWxappDistributorId(distributorIdRaw);
		Map<String, Object> data = itemsCategoryQueryService.getWxappCategoryInfoByRaw(companyId, categoryIdRaw, distributorIdParam,
				countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseRequiredCategoryId(String categoryIdRaw) {
		if (categoryIdRaw == null || !StringUtils.hasText(categoryIdRaw.trim())) {
			throw new BadRequestException("请传递商品分类",
					Map.of("category_id", List.of("validation.required")), 422);
		}
		try {
			long v = Long.parseLong(categoryIdRaw.trim());
			if (v < 1L) {
				throw new BadRequestException("请传递商品分类");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("请传递商品分类");
		}
	}

	/**
	 * 与现网一致：空白视为未传；非数字或 {@code <=0} 视为未传；不抛参数异常。
	 */
	private static Long parseOptionalWxappDistributorId(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return null;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "店铺推广分类",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选（业务员多店维度解析）；JWT distributor_id 参与合并（可被跳过）。"
					+ "is_main_category 1/true/yes 主类目（缺省非主）；distributor_id 原样串（多店维度解析）；country_code 缺省 zh-CN。"
					+ "**区别 /category**：不写 is_show_front 过滤；无产品模型覆写/回退逻辑（非主无树 → 主类目重查并移除店铺过滤）；无 ECX-925 排序；节点白名单**无 customize_page_id/is_main_category**。"
					+ "data 树数组（7 键节点+条件分润 3 键+children 恒在；无命中 []）。只读。",
			operationId = "h5app.wxapp.goods.promoter.category",
			parameters = {
				@Parameter(name = "is_main_category", in = ParameterIn.QUERY,
						description = "主类目开关（1/true/yes 主；缺省/0/false 非主）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（原样串；业务员多店维度解析）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言覆盖 category_name；缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=推广分类树数组（节点键集见 GoodsFrontPromoterCategoryNode；无命中 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontPromoterCategorySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":\"1\",\"category_name\":\"服装\",\"category_level\":\"1\",\"parent_id\":\"0\",\"image_url\":null,\"level\":0,\"children\":[{\"category_id\":\"2\",\"category_name\":\"上衣\",\"category_level\":\"2\",\"parent_id\":\"1\",\"image_url\":null,\"level\":1,\"children\":[]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/promoter/category", name = "店铺推广分类")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getPromoterCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "is_main_category", required = false) String isMainCategory,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		long jwtDistributorId = parseJwtDistributorIdFromRequest(request);
		List<Map<String, Object>> data = itemsCategoryQueryService.getWxappPromoterCategoryList(companyId, userId,
				isMainCategory, distributorIdRaw, countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@SuppressWarnings("unchecked")
	private static long parseOptionalUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return 0L;
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			return 0L;
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			return v > 0L ? v : 0L;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return 0L;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
