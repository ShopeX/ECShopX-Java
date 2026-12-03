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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.RecommendLikeCreateService;
import cn.shopex.ecshopx.promotions.service.RecommendLikeDeleteService;
import cn.shopex.ecshopx.promotions.service.RecommendLikeItemsService;
import cn.shopex.ecshopx.promotions.service.RecommendLikeListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeItemsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeUpdateSuccessEnvelopeDoc;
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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-猜你喜欢", description = "猜你喜欢列表/商品/添加/编辑/删除（promotions recommendlike）")
@RestController("promotionsAdminV1RecommendLike")
@RequestMapping("/api/v1/promotions")
public class RecommendLikeController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final RecommendLikeCreateService recommendLikeCreateService;
	private final RecommendLikeListService recommendLikeListService;
	private final RecommendLikeItemsService recommendLikeItemsService;
	private final RecommendLikeDeleteService recommendLikeDeleteService;
	private final LangueProperties langueProperties;

	public RecommendLikeController(
			RecommendLikeCreateService recommendLikeCreateService,
			RecommendLikeListService recommendLikeListService,
			RecommendLikeItemsService recommendLikeItemsService,
			RecommendLikeDeleteService recommendLikeDeleteService,
			LangueProperties langueProperties) {
		this.recommendLikeCreateService = recommendLikeCreateService;
		this.recommendLikeListService = recommendLikeListService;
		this.recommendLikeItemsService = recommendLikeItemsService;
		this.recommendLikeDeleteService = recommendLikeDeleteService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "猜你喜欢列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 4 query（getParameter 直读）：page（空白回退 1；非整数/＜1 → 422「分页参数错误」）、"
							+ "pageSize（空白回退 20；非整数 → 同 422；**≤0 → 不加 LIMIT 全量**）、"
							+ "distributor_id（宽松解析回退 0；**standard 模型且 ≠0 → INNER JOIN 店铺商品**，价格/库存/在售取店铺侧）、"
							+ "is_can_sale（**键存在且有有效值 → 仅在售**：店铺分支 is_can_sale=1 / 平台分支 approve_status=onsale；否则不过滤）。"
							+ "多语言 langTag 由 CountryCodeLocaleFilter（country_code query 优先于 Accept-Language）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "行=16 SQL 固定列（NULL 补键，pics JSON 解析，type 转字符串）+ 会员价（访客默认等级 member_grade_name/member_price 条件）"
							+ "+ promotion_activity（标签 2 恒 4 条件键）/activity_price 条件 + cross_border_tax/rate（跨境含税覆写）"
							+ "+ **动态 {lv_type}_price 键**（VIP 等级定制价/折扣）。**无 ORDER BY**；userId 固定 0。"
							+ "副作用：无（只读 + 增强 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(recommendlike.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "recommendlike.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 16 SQL 键 + 增强键）。"
								+ "参数失败：data.status_code=422「分页参数错误」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRecommendLikeListSuccessEnvelopeDoc.class,
													PromotionsRecommendLikeListBizFailEnvelopeDoc.class,
													PromotionsRecommendLikeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（含会员价/促销/跨境税/动态 vip_price 键示意）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"distributor_i"
																	+ "d\":0,\"price\":10000,\"store\":100,\"company_id\":1,\"id\":1,\"sort\":0,\"item_id\":101"
																	+ ",\"goods_id\":11,\"item_name\":\"口罩\",\"itemName\":\"口罩\",\"brief\":\"一次性口罩\",\"market_p"
																	+ "rice\":12000,\"nospec\":true,\"type\":\"1\",\"approve_status\":\"onsale\",\"pics\":[\"ht"
																	+ "tps://cdn.example.com/item.jpg\"],\"member_grade_name\":\"普通会员\",\"member_price\":9500,"
																	+ "\"promotion_activity\":[{\"promotion_id\":1,\"tag_type\":\"limited_time_sale\",\"activit"
																	+ "y_price\":9000,\"start_time\":1765296000,\"end_time\":1765555200,\"item_id\":101}],\"act"
																	+ "ivity_price\":9000,\"cross_border_tax\":0,\"cross_border_tax_rate\":0,\"vip_price\":9200"
																	+ "}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【recommendlike.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（空白回退 1；非整数/＜1 → 嵌入 422「分页参数错误」）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（空白回退 20；非整数 → 同 422；≤0 → 不加 LIMIT 全量返回）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
			description = "店铺 ID（宽松解析回退 0；standard 模型且 ≠0 → INNER JOIN distribution_distributor_items，价格/库存/在售取店铺侧）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "is_can_sale",
			description = "仅在售过滤（**键存在且有有效值 → true**：店铺分支 d_items.is_can_sale=1 / 平台分支 items.approve_status=onsale；缺失/空值不过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；item_name/brief 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "recommendlike.list")
	@GetMapping(value = "/recommendlike", name = "猜你喜欢列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecommendLikeLists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		int page = parseRecommendLikePage(request.getParameter("page"));
		int pageSize = parseRecommendLikePageSize(request.getParameter("pageSize"));
		long distributorId = optionalLong(request.getParameter("distributor_id"), 0L);
		Boolean isCanSale = resolveIsCanSaleFilter(request);
		String acceptLanguageHeader = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				recommendLikeListService.getRecommendLikeLists(
						companyId, page, pageSize, distributorId, isCanSale, 0L, acceptLanguageHeader);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "编辑猜你喜欢",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：id/item_id/sort 全可选宽松解析。"
							+ "**id null/非法 → WHERE id IS NULL 恒查无 → 新建行（upsert 壳）**；查有 → 仅覆盖非 0 的 item_id/sort"
							+ "（distributor_id 不参与编辑）。**本端点无业务 422**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 5 键 id/company_id/distributor_id/item_id/sort（DB 实体值）。"
							+ "副作用：查有 UPDATE / 查无 INSERT promotions_recommend_like_items；无 @Transactional、无异步任务。PUT 触发 @ShopLog。"
							+ "@Activated(recommendlike.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "recommendlike.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsRecommendLikeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改记录 1 的排序为 2",
															value = "{\"id\":1,\"sort\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键（DB 实体值）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRecommendLikeUpdateSuccessEnvelopeDoc.class,
													PromotionsRecommendLikeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（5 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"item_id\":101,\"sort\":2}}"),
									@ExampleObject(
											name = "success-insert",
											summary = "id 缺失 → 新建行（sort=0 不落库为 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,\"distributor_id\":null,"
															+ "\"item_id\":102,\"sort\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【recommendlike.update】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（含 INSERT 生成 ID 缺失的 NPE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "recommendlike.update")
	@PutMapping(value = "/recommendlike", name = "编辑猜你喜欢")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateRecommendLike(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Map<String, Object> result = recommendLikeCreateService.updateRecommendLike(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "猜你喜欢商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：is_all（缺失/空白/false/0（忽略大小写）→ 精简形态；**其余非空值 → 全量形态**）。"
							+ "多语言 langTag 由 CountryCodeLocaleFilter（country_code query 优先于 Accept-Language）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "精简 → 恒 1 键 item_ids（已配置 SKU ID 数组）；全量 → 恒 2 键 total_count/list"
							+ "（**item_id IN 配置 ids 且 is_default=true 的平台商品全量行**，GoodsItemsListRowMapper.toRow + "
							+ "库存/type_labels/多语言/enrichAll/药品增强，行复用 GoodsItemsListRow；无配置 → 0/[]）。"
							+ "副作用：无（只读 + 商品增强 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(**recommendlike.list**，复用列表别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "recommendlike.items.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 精简 {item_ids} / 全量 {total_count,list}。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRecommendLikeItemsSuccessEnvelopeDoc.class,
													PromotionsRecommendLikeItemsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-ids",
											summary = "精简形态（is_all 缺省；item_ids）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_ids\":[101,102]}}"),
									@ExampleObject(
											name = "success-full",
											summary = "全量形态（is_all=1；行仅示意部分键，全量见 GoodsItemsListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,"
															+ "\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,\"approve_status\":\"onsale\"}]}}"),
									@ExampleObject(
											name = "success-full-empty",
											summary = "全量形态无配置（0/[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【recommendlike.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "is_all",
			description = "全量开关（缺失/空白/false/0 忽略大小写 → 精简 item_ids；其余非空值 → 全量默认商品行）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；全量形态 item_name/brief 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "recommendlike.list")
	@GetMapping(value = "/recommendlikes", name = "猜你喜欢商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecommendLikeItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		boolean isAllFull = parseRecommendLikeIsAll(request.getParameter("is_all"));
		String acceptLanguageHeader = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				recommendLikeItemsService.getRecommendLikeItems(companyId, isAllFull, acceptLanguageHeader);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "添加猜你喜欢",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：items **必填非空数组**（422 请选择商品/items必须是数组/商品数据格式错误）；"
							+ "每行 item_id/sort 必填可解析（各自 422 文案；sort 允许 0 但 **0 不落库**）、distributor_id 可选 ≠0 才落库。"
							+ "**既有不在本次请求中的商品数 + 本次行数 >30 → 422「不能超过30件商品」**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 company_id/items（**请求行原样回显**）。"
							+ "副作用：逐行 upsert promotions_recommend_like_items（同 company+item_id 查有 UPDATE 否则 INSERT）；"
							+ "**无 @Transactional、无异步任务**。POST 触发 @ShopLog。"
							+ "@Activated(recommendlike.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "recommendlike.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsRecommendLikeCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "添加 2 个商品",
													value =
															"{\"items\":[{\"item_id\":101,\"sort\":1},{\"item_id\":102,\"sort\":2}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（items 请求回显）。"
								+ "业务失败：data.status_code=422（7 条硬编码文案见 BizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRecommendLikeCreateSuccessEnvelopeDoc.class,
													PromotionsRecommendLikeCreateBizFailEnvelopeDoc.class,
													PromotionsRecommendLikeCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（items 回显）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"items\":[{\"item_id\":101"
																	+ ",\"sort\":1,\"distributor_id\":0}]}}"),
									@ExampleObject(
											name = "fail-max-30",
											summary = "超 30 件（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能超过30件商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "items 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【recommendlike.save】\","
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
	@Activated(routeAlias = "recommendlike.save")
	@PostMapping(value = "/recommendlike", name = "添加猜你喜欢")
	public ResponseEntity<ApiResult<Map<String, Object>>> createRecommendLike(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);

		if (!merged.containsKey("items") || itemsCollectionIsEmpty(merged.get("items"))) {
			throw new ResourceException("请选择商品");
		}
		Object rawItems = merged.get("items");
		List<Map<String, Object>> items = tryNormalizeItemRows(rawItems);
		if (items == null) {
			throw new ResourceException("items必须是数组");
		}
		validateRecommendLikeItems(items);
		Map<String, Object> result = recommendLikeCreateService.createRecommendLike(companyId, items);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "删除猜你喜欢",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（**\"all\" → 按 company 全删，status=Integer 行数**；数字 → deleteById；空白/非数字 → 无操作仍 true）。"
							+ "**单 ID 删除 deleteById(pk) 不带 company 条件（跨公司可删）**；无 422 校验。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（all → Integer 行数；其余 Boolean true）。"
							+ "副作用：DELETE promotions_recommend_like_items；无 @Transactional、无异步任务。DELETE 触发 @ShopLog。"
							+ "@Activated(recommendlike.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "recommendlike.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（all → 行数 Integer；其余 true）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsRecommendLikeDeleteSuccessEnvelopeDoc.class,
													PromotionsRecommendLikeDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "单 ID 删除（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-all",
											summary = "id=all 全删（status=删除行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":5}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【recommendlike.delete】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "记录 ID 或 \"all\"（all → 按 company 全删返回行数；数字 → deleteById **不带 company 条件**；空白/非数字 → 无操作仍 true）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "recommendlike.delete")
	@DeleteMapping(value = "/recommendlike/{id}", name = "删除猜你喜欢")
	public ResponseEntity<ApiResult<Map<String, Object>>> delRecommendLike(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> data = recommendLikeDeleteService.delRecommendLike(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void validateRecommendLikeItems(List<Map<String, Object>> items) {
		for (Map<String, Object> m : items) {
			if (!m.containsKey("item_id")) {
				throw new ResourceException("商品id不能为空");
			}
			Long itemId = parseLong(m.get("item_id"));
			if (itemId == null) {
				throw new ResourceException("商品id不能为空");
			}
			if (!m.containsKey("sort")) {
				throw new ResourceException("排序不能为空");
			}
			Integer sort = parseIntegerAllowingZero(m.get("sort"));
			if (sort == null) {
				throw new ResourceException("排序格式错误");
			}
		}
	}

	private static boolean itemsCollectionIsEmpty(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?>) {
			return false;
		}
		if (v instanceof CharSequence cs) {
			return cs.length() == 0;
		}
		if (v instanceof Boolean b) {
			return !b;
		}
		if (v instanceof Number n) {
			if (n instanceof BigDecimal bd) {
				return bd.signum() == 0;
			}
			double d = n.doubleValue();
			return d == 0.0;
		}
		return false;
	}

	private static List<Map<String, Object>> tryNormalizeItemRows(Object raw) {
		if (raw instanceof List<?> list) {
			return normalizeListElements(list);
		}
		if (raw instanceof Collection<?> coll) {
			return normalizeListElements(new ArrayList<>(coll));
		}
		if (raw instanceof Object[] arr) {
			return normalizeListElements(Arrays.asList(arr));
		}
		return null;
	}

	private static List<Map<String, Object>> normalizeListElements(List<?> list) {
		List<Map<String, Object>> out = new ArrayList<>(list.size());
		for (Object e : list) {
			if (!(e instanceof Map<?, ?> m)) {
				throw new ResourceException("商品数据格式错误");
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			for (Map.Entry<?, ?> en : m.entrySet()) {
				Object k = en.getKey();
				if (k != null) {
					row.put(k.toString(), en.getValue());
				}
			}
			out.add(row);
		}
		return out;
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

	private static Long parseLong(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = o.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Integer parseIntegerAllowingZero(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		String s = o.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long optionalLong(Object o, long default0) {
		if (o == null) {
			return default0;
		}
		Long p = parseLong(o);
		return p != null ? p : default0;
	}

	private static Boolean resolveIsCanSaleFilter(HttpServletRequest request) {
		if (!request.getParameterMap().containsKey("is_can_sale")) {
			return null;
		}
		if (ValuePresence.hasEffectiveValue(request.getParameter("is_can_sale"))) {
			return Boolean.TRUE;
		}
		return null;
	}

	private static int parseRecommendLikePage(String raw) {
		if (raw == null || raw.trim().isEmpty()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			if (v < 1) {
				throw new BadRequestException("分页参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
	}

	private static int parseRecommendLikePageSize(String raw) {
		if (raw == null || raw.trim().isEmpty()) {
			return 20;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
	}

	/**
	 * {@code is_all}：缺失或空为 false；{@code false}/{@code 0}（忽略大小写）为 false；{@code true}/{@code 1} 为 true；其余非空字符串为 true。
	 */
	private static boolean parseRecommendLikeIsAll(String raw) {
		if (raw == null) {
			return false;
		}
		String s = raw.trim();
		if (s.isEmpty()) {
			return false;
		}
		String lower = s.toLowerCase();
		if ("false".equals(lower) || "0".equals(lower)) {
			return false;
		}
		return true;
	}
}
