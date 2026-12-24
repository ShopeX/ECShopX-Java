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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.GoodsCategoryItemSortService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryClassificationService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDeleteService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryInfoService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryQueryService;
import cn.shopex.ecshopx.goods.service.ItemsCategorySaleableFilterService;
import cn.shopex.ecshopx.goods.service.ItemsCategorySaveService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryUpdateService;
import cn.shopex.ecshopx.goods.service.dto.CategoryTreeNode;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryCreateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryCreatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryInfoPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryInfoValidationFailDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategorySaleableFilterGetPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategorySaleableFilterGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategorySaleableFilterSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategorySaleableFilterSetPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategorySaleableFilterSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryUpdatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCreatecategoryBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCreatecategoryPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCreatecategorySuccessEnvelopeDoc;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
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
import java.util.Optional;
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

@AdminAuth
@ShopLog
@Tag(name = "管理端-商品分类", description = "商品分类列表/详情/保存/更新/删除/平面创建与可售过滤开关（goods category）")
@RestController("goodsAdminV1ItemsCategory")
@RequestMapping("/api/v1/goods")
public class ItemsCategoryController {

	private final ItemsCategorySaveService itemsCategorySaveService;
	private final ItemsCategoryQueryService itemsCategoryQueryService;
	private final ItemsCategoryInfoService itemsCategoryInfoService;
	private final ItemsCategoryClassificationService itemsCategoryClassificationService;
	private final ObjectMapper objectMapper;
	private final ItemsCategoryDeleteService itemsCategoryDeleteService;
	private final ItemsCategoryUpdateService itemsCategoryUpdateService;
	private final ItemsCategorySaleableFilterService itemsCategorySaleableFilterService;
	private final LangueProperties langueProperties;
	private final GoodsCategoryItemSortService goodsCategoryItemSortService;

	public ItemsCategoryController(ItemsCategorySaveService itemsCategorySaveService,
			ItemsCategoryQueryService itemsCategoryQueryService, ItemsCategoryInfoService itemsCategoryInfoService,
			ItemsCategoryClassificationService itemsCategoryClassificationService, ObjectMapper objectMapper,
			ItemsCategoryDeleteService itemsCategoryDeleteService, ItemsCategoryUpdateService itemsCategoryUpdateService,
			ItemsCategorySaleableFilterService itemsCategorySaleableFilterService, LangueProperties langueProperties) {
		this(
				itemsCategorySaveService,
				itemsCategoryQueryService,
				itemsCategoryInfoService,
				itemsCategoryClassificationService,
				objectMapper,
				itemsCategoryDeleteService,
				itemsCategoryUpdateService,
				itemsCategorySaleableFilterService,
				langueProperties,
				null);
	}

	@org.springframework.beans.factory.annotation.Autowired
	public ItemsCategoryController(ItemsCategorySaveService itemsCategorySaveService,
			ItemsCategoryQueryService itemsCategoryQueryService, ItemsCategoryInfoService itemsCategoryInfoService,
			ItemsCategoryClassificationService itemsCategoryClassificationService, ObjectMapper objectMapper,
			ItemsCategoryDeleteService itemsCategoryDeleteService, ItemsCategoryUpdateService itemsCategoryUpdateService,
			ItemsCategorySaleableFilterService itemsCategorySaleableFilterService, LangueProperties langueProperties,
			@org.springframework.beans.factory.annotation.Autowired(required = false) GoodsCategoryItemSortService goodsCategoryItemSortService) {
		this.itemsCategorySaveService = itemsCategorySaveService;
		this.itemsCategoryQueryService = itemsCategoryQueryService;
		this.itemsCategoryInfoService = itemsCategoryInfoService;
		this.itemsCategoryClassificationService = itemsCategoryClassificationService;
		this.objectMapper = objectMapper;
		this.itemsCategoryDeleteService = itemsCategoryDeleteService;
		this.itemsCategoryUpdateService = itemsCategoryUpdateService;
		this.itemsCategorySaleableFilterService = itemsCategorySaleableFilterService;
		this.langueProperties = langueProperties;
		this.goodsCategoryItemSortService = goodsCategoryItemSortService;
	}

	@Operation(
			summary = "获取分类可售过滤开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "无请求字段。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 enabled（boolean）："
							+ "Redis GET goods:category:saleable_filter:{companyId} 值 \"1\" → true，未设置/其它 → false。"
							+ "副作用：无（只读 Redis）。"
							+ "@Activated(goods.category.saleable_filter.get) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.saleable_filter.get】」/「未激活」）。",
			operationId = "goods.category.saleable_filter.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 enabled（Redis 值 \"1\" → true，否则 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-on",
											summary = "开关开启",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true}}"),
									@ExampleObject(
											name = "success-off",
											summary = "开关关闭/未设置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":false}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterGetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterGetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：@Activated(goods.category.saleable_filter.get) 失败的 ResourceException 走默认分支 →"
								+ " 标准 ApiResult（无 data），msg 如「您没有操作权限【goods.category.saleable_filter.get】」/「未激活」（嵌入 500+业务码不体现）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterGetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.saleable_filter.get】\"}"))),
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
	@Activated(routeAlias = "goods.category.saleable_filter.get")
	@GetMapping(value = "/category/saleable-filter/get", name = "获取分类可售过滤开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSaleableCategoryFilterStatus(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		boolean enabled = itemsCategorySaleableFilterService.isEnabled(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("enabled", enabled)));
	}

	@Operation(
			summary = "设置分类可售过滤开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "enabled：**query 参数优先，body.enabled 兜底**（@FlexibleBody required，操作级 requestBody 声明，参数 hidden；"
							+ "体缺失 → 真实 400「请求体不能为空」）；均缺失 → ResourceException「enabled必填」（真实 422）。"
							+ "解析：Boolean 原值；Number intValue==1；字符串 \"1\"/\"true\"（忽略大小写）→ true；其余（含 false/0）→ false。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 enabled（boolean，回显解析值）。"
							+ "副作用：Redis SET goods:category:saleable_filter:{companyId}=\"1\"/\"0\"；无写库。"
							+ "@Activated(goods.category.saleable_filter.set) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.saleable_filter.set】」/「未激活」）。",
			operationId = "goods.category.saleable_filter.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置分类可售过滤开关入参（@FlexibleBody；enabled 必填，query 同名参数优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCategorySaleableFilterSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enabled\":\"true\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 enabled（回显解析后的开关值）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterSetSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "设置成功（data.enabled 回显）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——请求体不能为空 / company_id 缺失或无效。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterSetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterSetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——enabled必填（query 与 body 均缺失）；"
								+ "@Activated(goods.category.saleable_filter.set) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategorySaleableFilterSetPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-enabled",
											value = "{\"code\":422,\"msg\":\"enabled必填\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.saleable_filter.set】\"}")
								})),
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
	@Activated(routeAlias = "goods.category.saleable_filter.set")
	@PostMapping(value = "/category/saleable-filter", name = "设置分类可售过滤开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> setSaleableCategoryFilterStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "开关值（query 优先于 body.enabled；Boolean/Number==1/\"1\"/\"true\" → 开启，其余关闭；均缺失 → 真实 422「enabled必填」）",
					required = false, example = "true", schema = @Schema(type = "string"))
					@RequestParam(name = "enabled", required = false) String enabledParam,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object enabledRaw = enabledParam;
		if (enabledRaw == null && body != null) {
			enabledRaw = body.get("enabled");
		}
		if (enabledRaw == null) {
			throw new ResourceException("enabled必填");
		}
		boolean enabled = parseSaleableFilterEnabled(enabledRaw);
		long companyId = readRequiredLong(ud, "company_id");
		itemsCategorySaleableFilterService.setEnabled(companyId, enabled);
		return ResponseEntity.ok(ApiResult.ok(Map.of("enabled", enabled)));
	}

	/** 对齐 PHP：仅 1/'1'/true/'true' 为开启，其余（含 false/0）为关闭。 */
	private static boolean parseSaleableFilterEnabled(Object enabledRaw) {
		if (enabledRaw instanceof Boolean b) {
			return b;
		}
		if (enabledRaw instanceof Number n) {
			return n.intValue() == 1;
		}
		String s = enabledRaw.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	@Operation(
			summary = "分类详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：上述失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**；"
							+ "category_id 非数字（long 绑定失败）→ 真实 400「参数类型错误: category_id」。"
							+ "query：item_id 可选（空白/\"0\" → 不叠加商品自定义值；非整数 → **HTTP 200 校验错误体** {data:{message:\"参数错误.\","
							+ "errors:{item_id:[\"validation.integer\"]},status_code:422}}；<1 → validation.min.numeric）；"
							+ "is_point 缺省 \"0\"（仅 0/1，其它 → 同形态校验错误体 errors:{is_point:[\"validation.in\"]}）；country_code 缺省 zh-CN（多语言）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：分类不存在 → **空数组 []**；"
							+ "存在 → 详情对象（24 键 + id/label；is_main_category 为 Boolean、sort 为 Long、created/updated 为 Integer，与列表字符串化不同；"
							+ "taobao_category_info JSON 解码，空/非法 → []）。"
							+ "goods_params/goods_spec 双形态：未引用属性 ID → 客户端自定义原始 JSON 数组透传；引用 → 属性行数组（15 键 + attribute_values{total_count,list≤100}，"
							+ "goods_spec 按 attribute_id 倒序；item_params 类型进 goods_params，其余进 goods_spec）；传 item_id 时叠加 custom_attribute_value/attribute_value 条件键。"
							+ "副作用：无（只读；多语言/属性/自定义值均为查询 enrichment）。"
							+ "@Activated(goods.category.get) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.get】」/「未激活」）。",
			operationId = "goods.category.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为详情对象或空数组 []（分类不存在）。"
								+ "**item_id/is_point 校验失败也走 HTTP 200**：直接 {data:{message:\"参数错误.\",errors,status_code:422}}（无 code/msg 外层）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCategoryInfoSuccessEnvelopeDoc.class,
													GoodsCategoryInfoValidationFailDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分类详情（goods_params/goods_spec 未引用属性时为原始 JSON 数组，此处示意富化形态见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":\"1\",\"company_id\":\"1\","
															+ "\"category_name\":\"服装\",\"category_code\":null,\"parent_id\":\"0\",\"category_level\":1,"
															+ "\"is_main_category\":false,\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id\":\"0\","
															+ "\"sort\":0,\"goods_params\":[],\"goods_spec\":[],\"image_url\":null,"
															+ "\"crossborder_tax_rate\":null,\"created\":1764500000,\"updated\":1764500000,"
															+ "\"customize_page_id\":0,\"category_id_taobao\":\"0\",\"parent_id_taobao\":\"0\","
															+ "\"taobao_category_info\":[],\"invoice_tax_rate_id\":null,\"invoice_tax_rate\":null,"
															+ "\"regionauth_id\":\"0\",\"id\":\"1\",\"label\":\"服装\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "分类不存在/跨租户（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "item_id 非整数（HTTP 200 校验错误体，无 code/msg）",
											value =
													"{\"data\":{\"message\":\"参数错误.\",\"errors\":{\"item_id\":[\"validation.integer\"]},"
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-is-point",
											summary = "is_point 非 0/1（HTTP 200 校验错误体）",
											value =
													"{\"data\":{\"message\":\"参数错误.\",\"errors\":{\"is_point\":[\"validation.in\"]},"
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 参数类型错误: category_id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryInfoPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-company",
											value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"),
									@ExampleObject(
											name = "fail-category-type",
											value = "{\"code\":400,\"msg\":\"参数类型错误: category_id\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryInfoPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：@Activated(goods.category.get) 失败的 ResourceException 走默认分支 →"
								+ " 标准 ApiResult（无 data），msg 如「您没有操作权限【goods.category.get】」/「未激活」（嵌入 500+业务码不体现）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryInfoPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.get】\"}"))),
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
	@Activated(routeAlias = "goods.category.get")
	@GetMapping(value = "/category/{category_id}", name = "分类详情")
	public ResponseEntity<?> getCategoryInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分类主键 ID（必填，long；非数字 → 真实 400「参数类型错误: category_id」；不存在 → data=[]）",
					required = true, example = "1", schema = @Schema(type = "integer", format = "int64"))
					@PathVariable("category_id") long categoryId,
			@Parameter(description = "商品 ID（可选；空白/\"0\" → 不叠加自定义值；非整数/<1 → HTTP 200 校验错误体；命中时叠加 custom_attribute_value）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(name = "item_id", required = false) String itemIdRaw,
			@Parameter(description = "是否积分商城（可选，缺省 \"0\"；仅 0/1，其它 → HTTP 200 校验错误体 validation.in）",
					required = false, example = "0", schema = @Schema(type = "string", allowableValues = {"0", "1"}))
					@RequestParam(name = "is_point", required = false, defaultValue = "0") String isPointRaw,
			@Parameter(description = "语言标签（可选，缺省 zh-CN；多语言覆盖 category_name 并同步 label）",
					required = false, example = "zh-CN", schema = @Schema(type = "string"))
					@RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		CategoryInfoQueryParsed parsed = parseCategoryInfoQueryParams(itemIdRaw, isPointRaw);
		if (parsed.errorBody() != null) {
			return ResponseEntity.ok(parsed.errorBody());
		}
		Object data = itemsCategoryInfoService.getCategoryInfo(companyId, categoryId, parsed.itemIdOpt(), parsed.isPoint(),
				countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static CategoryInfoQueryParsed parseCategoryInfoQueryParams(String itemIdRaw, String isPointRaw) {
		if (!StringUtils.hasText(itemIdRaw) || "0".equals(itemIdRaw.trim())) {
			return new CategoryInfoQueryParsed(Optional.empty(), 0, null);
		}
		String trimmed = itemIdRaw.trim();
		long itemId;
		try {
			itemId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			return CategoryInfoQueryParsed.validationError(Map.of("item_id", List.of("validation.integer")));
		}
		if (itemId < 1L) {
			return CategoryInfoQueryParsed.validationError(Map.of("item_id", List.of("validation.min.numeric")));
		}
		int isPoint = parseIsPointZeroOrOneStrict(isPointRaw);
		if (isPoint < 0) {
			return CategoryInfoQueryParsed.validationError(Map.of("is_point", List.of("validation.in")));
		}
		return new CategoryInfoQueryParsed(Optional.of(itemId), isPoint, null);
	}

	private static int parseIsPointZeroOrOneStrict(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 0;
		}
		String t = raw.trim();
		if ("0".equals(t)) {
			return 0;
		}
		if ("1".equals(t)) {
			return 1;
		}
		return -1;
	}

	private record CategoryInfoQueryParsed(Optional<Long> itemIdOpt, int isPoint, Map<String, Object> errorBody) {
		static CategoryInfoQueryParsed validationError(Map<String, List<String>> errors) {
			Map<String, Object> inner = new LinkedHashMap<>();
			inner.put("message", "参数错误.");
			inner.put("errors", errors);
			inner.put("status_code", 422);
			return new CategoryInfoQueryParsed(Optional.empty(), 0, Map.of("data", inner));
		}
	}

	@Operation(
			summary = "分类列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**；"
							+ "distributor_id 非数字（Long 绑定失败）→ 真实 400「参数类型错误: distributor_id」。"
							+ "query 参数：is_main_category（1/true/yes → 主类目，缺省/0/false/no → 非主类目，其它非零整数 → 主）；"
							+ "category_level/parent_id 任一传入 → **单层模式**（树根=parent_id，起始层=category_level-1）；"
							+ "distributor_id（standard 产品模型强制按 0 过滤，否则参数优先、缺省 JWT distributor_id）；"
							+ "is_show 缺省 \"true\"（仅字面 \"false\" 为 false，控制非主类目空 children 的移除）；country_code 缺省 zh-CN（多语言覆盖 category_name）；"
							+ "ignore_none（1/true/yes/非零整数 → true，移除 0/1/2 级无子节点分类）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 为分类树数组**（非分页对象；sort 倒序 + created 升序全量）："
							+ "节点 25 平铺键（多数字符串化）+ level/children（category_level=3 无 children）；顶层另有 customize_page_name 且 sort 为数值；"
							+ "单层模式节点另有 has_children/has_custom_sort（字符串 \"0\"/\"1\"；has_custom_sort=1 表示该三级销售分类已在 goods_category_item_sort 设置商品自定义排序）；"
							+ "is_main_category=1 时三级节点有分润配置行则附加 profit_type/profit_conf_profit/profit_conf_popularize_profit。"
							+ "副作用：无（只读；多语言/分润/自定义页面名均为查询 enrichment）。"
							+ "@Activated(goods.category.lists) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.lists】」/「未激活」）。",
			operationId = "goods.category.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为分类树数组（节点结构见 GoodsCategoryListNode；无匹配 → []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryListSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "顶层节点示例（children 递归同构，此处为空；三级主类目节点另含分润 3 键）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":\"1\",\"company_id\":\"1\","
																+ "\"category_name\":\"服装\",\"category_code\":null,\"parent_id\":\"0\",\"category_level\":\"1\","
																+ "\"is_main_category\":\"0\",\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id\":\"0\","
																+ "\"sort\":0,\"goods_params\":null,\"goods_spec\":null,\"image_url\":null,"
																+ "\"crossborder_tax_rate\":null,\"created\":\"1764500000\",\"updated\":\"1764500000\","
																+ "\"customize_page_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taobao\":null,"
																+ "\"parent_id_taobao\":null,\"taobao_category_info\":null,\"invoice_tax_rate_id\":null,"
																+ "\"invoice_tax_rate\":null,\"regionauth_id\":\"0\",\"level\":0,\"children\":[],"
																+ "\"customize_page_name\":\"\"}]}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 参数类型错误: distributor_id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryListPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-company",
											value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"),
									@ExampleObject(
											name = "fail-distributor-type",
											value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：@Activated(goods.category.lists) 失败的 ResourceException 走默认分支 →"
								+ " 标准 ApiResult（无 data），msg 如「您没有操作权限【goods.category.lists】」/「未激活」（嵌入 500+业务码不体现）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.lists】\"}"))),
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
	@Parameter(name = "ignore_none", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
			description = "忽略无子节点分类（可选；1/true/yes/非零整数 → true，移除 0/1/2 级无子节点分类；缺省 false；经 request.getParameter 读取）",
			required = false, example = "0", schema = @Schema(type = "string"))
	@Activated(routeAlias = "goods.category.lists")
	@GetMapping(value = "/category", name = "分类列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "是否主类目（可选；1/true/yes → 主类目；缺省/0/false/no → 非主类目；其它非零整数 → 主类目）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(name = "is_main_category", required = false) String isMainCategory,
			@Parameter(description = "分类层级（可选；传入即单层模式，树起始层=本值-1；前导整数解析）",
					required = false, example = "1", schema = @Schema(type = "string"))
					@RequestParam(name = "category_level", required = false) String categoryLevel,
			@Parameter(description = "父分类 ID（可选；传入即单层模式，树根=本值；前导整数解析）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(name = "parent_id", required = false) String parentId,
			@Parameter(description = "门店 ID（可选，Long；standard 产品模型强制按 0 过滤；否则本参数优先，缺省 JWT distributor_id；非数字 → 真实 400）",
					required = false, example = "0", schema = @Schema(type = "integer", format = "int64"))
					@RequestParam(name = "distributor_id", required = false) Long distributorId,
			@Parameter(description = "是否展示子分类（可选，缺省 \"true\"；仅字面 \"false\" 为 false → 非主类目空 children 移除）",
					required = false, example = "true", schema = @Schema(type = "string"))
					@RequestParam(name = "is_show", required = false, defaultValue = "true") String isShow,
			@Parameter(description = "语言标签（可选，缺省 zh-CN；多语言覆盖 category_name）",
					required = false, example = "zh-CN", schema = @Schema(type = "string"))
					@RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);
		boolean isShowBool = !"false".equals(isShow);
		boolean ignoreNone = parseIgnoreNone(request);
		List<Map<String, Object>> data = itemsCategoryQueryService.getCategory(companyId, isMainCategory, categoryLevel,
				parentId, distributorId, isShowBool, ignoreNone, countryCode, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean parseIgnoreNone(HttpServletRequest request) {
		String raw = request.getParameter("ignore_none");
		if (raw == null || !StringUtils.hasText(raw)) {
			return false;
		}
		String t = raw.trim();
		if ("1".equals(t)) {
			return true;
		}
		if ("true".equalsIgnoreCase(t) || "yes".equalsIgnoreCase(t)) {
			return true;
		}
		try {
			return Integer.parseInt(t) != 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	@Operation(
			summary = "更新分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "path 参数 category_id：空白/非数字/<1 → ResourceException「更新的分类不存在」（真实 422）；行不存在同文案。"
							+ "请求体 @FlexibleBody Map（required，操作级 requestBody 声明，参数 hidden；体缺失 → 真实 400「请求体不能为空」）："
							+ "JSON body 或 form 双通道；**白名单差量**（键存在才更新）：category_name（trim + 当前语种切片 upsert）/sort（非数字 → 422「排序必须大于等于0」）/"
							+ "image_url（非 null 才写）/is_show_front（非数字缺省 1）/category_code（空白 → \"\"）/is_main_category（Boolean 归一）/"
							+ "parent_id（null/非数字/<0 → 422「父级ID必须大于等于0」）/taobao_category_info（JSON 串化）/"
							+ "category_id_taobao/parent_id_taobao/customize_page_id（非数字 → 0）/goods_spec/goods_params。"
							+ "goods_spec/goods_params truthy 才处理：JSON 字符串或结构解码，差量移除已关联商品的属性 → 422「分类下存在商品已关联拟移除的属性」；"
							+ "JSON 非法 → 真实 400「JSON 格式错误」/「{field} JSON 无法解析」/「{field} 序列化失败」。"
							+ "country_code：query 参数优先、body 键兜底（多语言切片语种）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 为更新后的分类详情对象**（与分类详情接口同一 getCategoryInfo 输出，"
							+ "结构见 GoodsCategoryInfoDetail；本接口 data 恒对象，空结果会抛 422）。"
							+ "副作用：UPDATE items_category（局部列）+ 多语言切片 upsert + 数云开放平台分类同步（dispatchIfAuthAllows）。"
							+ "@Activated(goods.category.update) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.update】」/「未激活」）。",
			operationId = "goods.category.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新分类入参（@FlexibleBody；白名单差量，键存在才更新；country_code query 优先、body 兜底）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCategoryUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"category_name\":\"服装\",\"sort\":1,\"is_show_front\":1,"
																			+ "\"is_main_category\":false,\"parent_id\":0,\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后分类详情对象（结构同分类详情接口 GoodsCategoryInfoDetail）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryInfoSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "更新成功（data 为详情对象，字段示意）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":\"1\",\"company_id\":\"1\","
																+ "\"category_name\":\"服装\",\"category_code\":\"\",\"parent_id\":\"0\",\"category_level\":1,"
																+ "\"is_main_category\":false,\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id\":\"0\","
																+ "\"sort\":1,\"goods_params\":[],\"goods_spec\":[],\"image_url\":null,"
																+ "\"crossborder_tax_rate\":null,\"created\":1764500000,\"updated\":1764500100,"
																+ "\"customize_page_id\":0,\"category_id_taobao\":\"0\",\"parent_id_taobao\":\"0\","
																+ "\"taobao_category_info\":[],\"invoice_tax_rate_id\":null,\"invoice_tax_rate\":null,"
																+ "\"regionauth_id\":\"0\",\"id\":\"1\",\"label\":\"服装\"}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——请求体不能为空 / company_id 缺失或无效 /"
								+ " JSON 格式错误 / goods_spec JSON 无法解析 / goods_params JSON 无法解析 / goods_spec 序列化失败 / goods_params 序列化失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryUpdatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-json",
											value = "{\"code\":400,\"msg\":\"JSON 格式错误\"}"),
									@ExampleObject(
											name = "fail-company",
											value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryUpdatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——更新的分类不存在 / 排序必须大于等于0 /"
								+ " 父级ID必须大于等于0 / 分类下存在商品已关联拟移除的属性 / goods 参数序列化失败；"
								+ "@Activated(goods.category.update) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryUpdatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-not-found",
											value = "{\"code\":422,\"msg\":\"更新的分类不存在\"}"),
									@ExampleObject(
											name = "fail-attr-associated",
											value = "{\"code\":422,\"msg\":\"分类下存在商品已关联拟移除的属性\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.update】\"}")
								})),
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
	@Activated(routeAlias = "goods.category.update")
	@PutMapping(value = "/category/{category_id}", name = "更新分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分类主键 ID（必填；trim 后须为 ≥1 的 long，否则真实 HTTP 422「更新的分类不存在」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("category_id") String categoryIdRaw,
			@Parameter(description = "语言标签（可选；优先于 body country_code；多语言切片语种，缺省回落请求语种/zh-CN）",
					required = false, example = "zh-CN", schema = @Schema(type = "string"))
					@RequestParam(name = "country_code", required = false) String countryCodeParam,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long categoryId = parseCategoryIdPathForUpdate(categoryIdRaw);
		Map<String, Object> payload = body != null ? body : Map.of();
		String countryCode = resolveCountryCode(countryCodeParam, payload);
		Map<String, Object> data = itemsCategoryUpdateService.updateCategory(companyId, categoryId, payload, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "path 参数 category_id：空白/非数字/<1 → BadRequest「删除分类出错.」（真实 400）。"
							+ "删除前校验：子树（自身+子+孙）关联商品存在 → ResourceException「分类下存在商品」；"
							+ "主类目路径后代（含自身）存在商品 → 「类目下存在商品」（均真实 422）。"
							+ "**无行数检查，幂等**：无匹配行也返回 status:true。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（事务）：DELETE items_rel_cats 关联 + 本分类 + 直接子分类 + 孙分类（三层级联）。"
							+ "@Activated(goods.category.delete) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.delete】」/「未激活」）。",
			operationId = "goods.category.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配行也幂等 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryDeleteSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "删除成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 删除分类出错.（category_id 空白/非数字/<1）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryDeletePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-id",
											value = "{\"code\":400,\"msg\":\"删除分类出错.\"}"),
									@ExampleObject(
											name = "fail-company",
											value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——分类下存在商品 / 类目下存在商品 / 删除失败；"
								+ "@Activated(goods.category.delete) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryDeletePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-items-under",
											value = "{\"code\":422,\"msg\":\"分类下存在商品\"}"),
									@ExampleObject(
											name = "fail-main-items",
											value = "{\"code\":422,\"msg\":\"类目下存在商品\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.delete】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.category.delete")
	@DeleteMapping(value = "/category/{category_id}", name = "删除分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分类主键 ID（必填；trim 后须为 ≥1 的 long，否则真实 HTTP 400「删除分类出错.」；无匹配行幂等成功）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("category_id") String categoryIdRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long categoryId = parseCategoryIdPath(categoryIdRaw, "删除分类出错.");
		itemsCategoryDeleteService.deleteItemsCategory(companyId, categoryId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取三级销售分类自定义商品排序列表",
			description = "仅允许三级销售分类（is_main_category=false 且 category_level=3）；返回按 custom_sort 升序排列的 SPU 聚合行。",
			operationId = "goods.category.item_sort.get")
	@Activated(routeAlias = "goods.category.get")
	@GetMapping(value = "/category/{category_id}/item-sort", name = "获取三级分类自定义商品排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCategoryItemSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "三级销售分类 ID", required = true, example = "301")
					@PathVariable("category_id") String categoryIdRaw,
			@Parameter(description = "语言标签（可选，缺省回落 Accept-Language/zh-CN）", required = false, example = "zh-CN")
					@RequestParam(name = "country_code", required = false) String countryCodeParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		if (goodsCategoryItemSortService == null) {
			throw new ResourceException("自定义商品排序服务未启用");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);
		long categoryId = parseCategoryIdPathForUpdate(categoryIdRaw);
		String countryCode = resolveCountryCode(countryCodeParam, Map.of());
		Map<String, Object> data =
				goodsCategoryItemSortService.getCategoryItemSortList(companyId, jwtDistributorId, categoryId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存三级销售分类自定义商品排序",
			description = "全量覆写指定三级销售分类的自定义商品排序（支持 body.items 数组，传空数组代表清空）。仅影响当前分类。",
			operationId = "goods.category.item_sort.save")
	@Activated(routeAlias = "goods.category.update")
	@PutMapping(value = "/category/{category_id}/item-sort", name = "保存三级分类自定义商品排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveCategoryItemSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "三级销售分类 ID", required = true, example = "301")
					@PathVariable("category_id") String categoryIdRaw,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		if (goodsCategoryItemSortService == null) {
			throw new ResourceException("自定义商品排序服务未启用");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);
		long categoryId = parseCategoryIdPathForUpdate(categoryIdRaw);
		List<Map<String, Object>> items = extractCategoryItemSortPayload(body);
		goodsCategoryItemSortService.saveCategoryItemSort(companyId, jwtDistributorId, categoryId, items);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> extractCategoryItemSortPayload(Map<String, Object> body) {
		if (body == null || body.isEmpty()) {
			return List.of();
		}
		Object rawItems = body.containsKey("items") ? body.get("items") : body.get("list");
		if (rawItems == null) {
			return List.of();
		}
		if (rawItems instanceof String s) {
			if (!StringUtils.hasText(s)) {
				return List.of();
			}
			try {
				return objectMapper.readValue(
						s, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
			} catch (JsonProcessingException e) {
				throw new BadRequestException("items JSON 无法解析");
			}
		}
		if (rawItems instanceof List<?> list) {
			List<Map<String, Object>> out = new java.util.ArrayList<>(list.size());
			for (Object o : list) {
				if (!(o instanceof Map<?, ?> m)) {
					throw new BadRequestException("items 元素格式无效");
				}
				out.add((Map<String, Object>) m);
			}
			return out;
		}
		throw new BadRequestException("items 须为数组");
	}

	private static long parseCategoryIdPathForUpdate(String categoryIdRaw) {
		if (!StringUtils.hasText(categoryIdRaw)) {
			throw new ResourceException("更新的分类不存在");
		}
		String t = categoryIdRaw.trim();
		try {
			long categoryId = Long.parseLong(t);
			if (categoryId < 1L) {
				throw new ResourceException("更新的分类不存在");
			}
			return categoryId;
		} catch (NumberFormatException e) {
			throw new ResourceException("更新的分类不存在");
		}
	}

	private static long parseCategoryIdPath(String categoryIdRaw, String msg) {
		if (!StringUtils.hasText(categoryIdRaw)) {
			throw new BadRequestException(msg);
		}
		String t = categoryIdRaw.trim();
		long categoryId;
		try {
			categoryId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException(msg);
		}
		if (categoryId < 1L) {
			throw new BadRequestException(msg);
		}
		return categoryId;
	}

	@Operation(
			summary = "添加分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "请求体 @FlexibleBody Map（required，操作级 requestBody 声明，参数 hidden；体缺失 → 真实 400「请求体不能为空」）："
							+ "**仅 form 键生效，须为分类节点数组的 JSON 字符串**（非字符串 → 400「form 须为 JSON 字符串」；解析失败 → 「form JSON 无法解析」；"
							+ "root null → 「form 须为分类节点数组」；非数组 → 「分类名称必填」）。"
							+ "节点校验（递归）：category_name 必填非空白（「分类名称必填」）、≤50 UTF-8 字节（「分类名称长度最多16个汉字或50个字符」）；"
							+ "category_id 键存在须 >0（「category_id 无效」）；customize_page_id 空值归 0。"
							+ "保存语义：category_code 命中本公司已有分类 → 转更新该 id；category_id>0 更新否则新增；level/parent_id/path 由树结构计算并回写 path；"
							+ "distributor_id 按节点解析（JWT 缺省）；序列化失败 → 真实 422「goods 参数序列化失败」；无 id 回写/其它异常 → 422「保存失败」或异常原文。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（事务）：递归 INSERT/UPDATE items_category + path 回写；**提交后**发布分类新增 dispatch + 数云开放平台分类同步（2/3 级）。"
							+ "@Activated(goods.category.create) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.category.create】」/「未激活」）。",
			operationId = "goods.category.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加分类入参（@FlexibleBody；仅 form 键生效：分类节点数组的 JSON 字符串，节点结构见 GoodsCategoryCreateNode）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCategoryCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"form\":\"[{\\\"category_name\\\":\\\"服装\\\",\\\"is_main_category\\\":false,"
																			+ "\\\"children\\\":[{\\\"category_name\\\":\\\"男装\\\"}]}]\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryCreateSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "保存成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——请求体不能为空 / form 须为 JSON 字符串 /"
								+ " form JSON 无法解析 / form 须为分类节点数组 / 分类名称必填 / category_id 无效 /"
								+ " 分类名称长度最多16个汉字或50个字符 / company_id 缺失或无效。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-form",
											value = "{\"code\":400,\"msg\":\"form 须为 JSON 字符串\"}"),
									@ExampleObject(
											name = "fail-name",
											value = "{\"code\":400,\"msg\":\"分类名称必填\"}"),
									@ExampleObject(
											name = "fail-name-length",
											value = "{\"code\":400,\"msg\":\"分类名称长度最多16个汉字或50个字符\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryCreatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——保存失败 / goods 参数序列化失败 / 其它包装异常原文；"
								+ "@Activated(goods.category.create) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCategoryCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-save",
											value = "{\"code\":422,\"msg\":\"保存失败\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.category.create】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.category.create")
	@PostMapping(value = "/category", name = "添加分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> createCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object formObj = body != null ? body.get("form") : null;
		if (!(formObj instanceof String formStr)) {
			throw new BadRequestException("form 须为 JSON 字符串");
		}
		JsonNode root;
		try {
			root = objectMapper.readTree(formStr);
		} catch (JsonProcessingException e) {
			throw new BadRequestException("form JSON 无法解析");
		}
		if (root == null) {
			throw new BadRequestException("form 须为分类节点数组");
		}
		if (!root.isArray()) {
			throw new BadRequestException("分类名称必填");
		}
		List<CategoryTreeNode> nodes = CategoryTreeNode.fromJsonArray(root);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long distributorId = readDistributorId(ud);

		itemsCategorySaveService.saveItemsCategory(companyId, distributorId, nodes);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "平面创建分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException「未登录」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "请求体 @FlexibleBody Map（required，操作级 requestBody 声明，参数 hidden；体缺失/空 → 真实 400「请求体不能为空」；"
							+ "JSON 解析失败无专用处理器 → 真实 500 固定文案）；非 JSON 通道取 form/query 参数（Activated 选店 distributor_id 属性注入）。"
							+ "校验（真实 422）：category_name 必填非空白「分类名称必填」（无长度上限）；sort 键必填且 ≥0「排序必须大于等于0」；"
							+ "parent_id 键存在须 ≥0「父级ID必须大于等于0」；同公司+同父级+同名+同 is_main_category+同 distributor_id 重复「分类名称已存在」；"
							+ "父级不存在「父级分类不存在」；无 id 回写「保存失败」；序列化失败「goods 参数序列化失败」。"
							+ "语义：parent_id 键缺失 → 根分类（parent_id=0，level=1，path=自身 id）；键存在 → 子分类（父为根 → level=2，否则父 level+1；"
							+ "path=父 path,自身 id）。is_main_category 真值 → 主类目（distributor_id 恒 0），否则取 JWT distributor_id（缺省 0）。"
							+ "country_code：body 键优先 → query → Accept-Language/缺省 zh-CN（多语言分类名存储语种）。"
							+ "**成功响应体为 {\"data\":{\"status\":true}}（无 code/msg 键，非标准 ApiResult）**。"
							+ "副作用（事务）：INSERT items_category + path 回写 + 多语言分类名 upsert；无 dispatch。"
							+ "@Activated(goods.createcategory.create) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.createcategory.create】」/「未激活」）。",
			operationId = "goods.createcategory.create",
			parameters =
					@Parameter(
							name = "Accept-Language",
							in = ParameterIn.HEADER,
							description = "语言回落（可选；body/query country_code 均缺失时生效；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU 及别名）",
							required = false,
							example = "zh-CN"),
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "平面创建分类入参（@FlexibleBody；category_name/sort 必填；parent_id 键存在与否决定根/子分类）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCreatecategoryBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-root",
														summary = "创建根分类（无 parent_id 键）",
														value = "{\"category_name\":\"服装\",\"sort\":0,\"is_main_category\":false}"),
												@ExampleObject(
														name = "body-child",
														summary = "创建子分类（parent_id 键存在）",
														value =
																"{\"category_name\":\"男装\",\"sort\":1,\"parent_id\":10,"
																		+ "\"customize_page_id\":0,\"country_code\":\"zh-CN\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功响应体 {data:{status:true}}（无 code/msg 键，非标准 ApiResult）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCreatecategorySuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "创建成功",
												value = "{\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——请求体不能为空（体缺失/空 JSON/空 form）/"
								+ " distributor_id 无效（JWT distributor_id 非数字）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCreatecategoryPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-body-empty",
												value = "{\"code\":400,\"msg\":\"请求体不能为空\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCreatecategoryPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——分类名称必填 / 排序必须大于等于0 / 父级ID必须大于等于0 /"
								+ " 分类名称已存在 / 父级分类不存在 / 保存失败 / goods 参数序列化失败；"
								+ "@Activated(goods.createcategory.create) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsCreatecategoryPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-duplicate",
											value = "{\"code\":422,\"msg\":\"分类名称已存在\"}"),
									@ExampleObject(
											name = "fail-parent",
											value = "{\"code\":422,\"msg\":\"父级分类不存在\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.createcategory.create】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；请求体 JSON 解析失败（JsonProcessingException 无专用处理器）"
								+ "与其它未捕获运行时异常也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.createcategory.create")
	@PostMapping(value = "/createcategory", name = "平面创建分类")
	public ResponseEntity<Map<String, Object>> createClassification(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "语言标签（可选；body country_code 优先于本 query 参数；多语言分类名存储语种，缺省回落 Accept-Language/zh-CN）",
					required = false, example = "zh-CN")
					@RequestParam(name = "country_code", required = false) String countryCodeParam,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readJwtLongOrUnauthorized(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);
		Map<String, Object> p = body != null ? body : Map.of();
		validateCreateClassificationBody(p);
		LinkedHashMap<String, Object> normalized = new LinkedHashMap<>(p);
		normalizeCustomizePageId(normalized);
		String countryCode = resolveCountryCode(countryCodeParam, normalized);
		itemsCategoryClassificationService.createClassification(companyId, jwtDistributorId, normalized, countryCode);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	private static void validateCreateClassificationBody(Map<String, Object> body) {
		Object nameObj = body.get("category_name");
		if (nameObj == null || !StringUtils.hasText(nameObj.toString().trim())) {
			throw new ResourceException("分类名称必填");
		}
		if (!body.containsKey("sort") || body.get("sort") == null) {
			throw new ResourceException("排序必须大于等于0");
		}
		long sort = parseNonNegativeLongStrict(body.get("sort"), "排序必须大于等于0");
		if (sort < 0L) {
			throw new ResourceException("排序必须大于等于0");
		}
		if (body.containsKey("parent_id")) {
			parseNonNegativeLongStrict(body.get("parent_id"), "父级ID必须大于等于0");
		}
	}

	private static void normalizeCustomizePageId(Map<String, Object> body) {
		if (!body.containsKey("customize_page_id")) {
			return;
		}
		Object v = body.get("customize_page_id");
		if (v == null) {
			body.put("customize_page_id", 0L);
			return;
		}
		if (v instanceof String s && !StringUtils.hasText(s)) {
			body.put("customize_page_id", 0L);
		}
	}

	private static long parseNonNegativeLongStrict(Object v, String err) {
		if (v == null) {
			throw new ResourceException(err);
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new ResourceException(err);
		}
	}

	/** Write path: body {@code country_code} → query → Accept-Language / default. */
	private String resolveCountryCode(String queryParam, Map<String, Object> body) {
		return RequestCountryCode.resolve(langueProperties, queryParam, body);
	}

	private static long readJwtLongOrUnauthorized(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static long readDistributorId(Map<?, ?> ud) {
		Object v = ud.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}
}
