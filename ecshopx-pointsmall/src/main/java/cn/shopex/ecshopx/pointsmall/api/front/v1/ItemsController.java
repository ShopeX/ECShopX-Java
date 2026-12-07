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

package cn.shopex.ecshopx.pointsmall.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontItemsListParam422EnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontItemsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontItemsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontLovelyListParam422EnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.front.v1.doc.PointsmallFrontLovelyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsFrontDetailService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsFrontListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import java.util.regex.Pattern;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-积分商城商品", description = "H5/wxapp 积分商城商品列表、猜你喜欢与详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("pointsmallItemsFrontV1")
@RequestMapping("/api/v1/h5app")
public class ItemsController {

	private static final Pattern INTEGER_STRING = Pattern.compile("^-?\\d+$");
	private static final Pattern POSITIVE_INTEGER_STRING = Pattern.compile("^\\d+$");

	private final PointsmallItemsFrontListService pointsmallItemsFrontListService;
	private final PointsmallItemsFrontDetailService pointsmallItemsFrontDetailService;

	public ItemsController(PointsmallItemsFrontListService pointsmallItemsFrontListService,
			PointsmallItemsFrontDetailService pointsmallItemsFrontDetailService) {
		this.pointsmallItemsFrontListService = pointsmallItemsFrontListService;
		this.pointsmallItemsFrontDetailService = pointsmallItemsFrontDetailService;
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingoValidationEnvelope(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	/**
	 * 与 {@link cn.shopex.ecshopx.common.exception.GlobalExceptionHandler} 中 ResourceException + DINGO 分支对齐；
	 * 若携带 {@link ResourceException#getFieldErrors()} 则输出兼容校验形态（message + errors + status_code）。
	 */
	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResourceException(ResourceException ex) {
		Map<String, List<String>> fe = ex.getFieldErrors();
		if (fe != null && !fe.isEmpty()) {
			int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
			return dingoValidationEnvelope(ex.getMessage(), fe, statusCode);
		}
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		if (ex.getEmbeddedBusinessCode() != null) {
			data.put("code", ex.getEmbeddedBusinessCode());
		}
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static ResponseEntity<?> dingoValidationEnvelope(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "商品列表",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/非法/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "page/pageSize **必填**（缺失/非整数/<1/pageSize>50 → **局部 handler 嵌入 422** 获取商品列表出错. + errors 校验码展开）。"
							+ "过滤：approve_status 逗号集（含 onsale/only_show 白名单才生效，否则回退双值）；item_id 多值；"
							+ "category_id/category 分类树（树空/交集空 → {total_count:0,list:[],cur} 早退）；keywords 名称包含；"
							+ "main_category 主分类扩展；start_price/end_price → point 区间；brand_id；item_type 缺省 services；"
							+ "goodsSort 1 销量/2 积分降/3 积分升/4 新品/默认 sort，再 item_id DESC；is_default=false 切 SKU 分支（无分页上限、无 brand_list）。"
							+ "data：total_count/list（行 allOf 后台基底，front 无分类名富化）+ cur 恒追加 + brand_list 默认分支 + tdk_data（is_tdk=1）。"
							+ "副作用：无（只读）。",
			operationId = "h5app.wxapp.pointsmall.goods.items",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**正整数；缺失/非整数/<1 → 嵌入 422 errors.validation.*）",
						schema = @Schema(type = "integer"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；1-50，越界 → 嵌入 422 errors.validation.*）",
						schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "approve_status", required = false,
						description = "上架状态集（可选；逗号分隔；含 onsale/only_show 才按集过滤，否则回退 onsale,only_show）",
						schema = @Schema(type = "string"), example = "onsale"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = false,
						description = "商品 ID 过滤（可选；多值/重复参数；与分类树取交集）",
						schema = @Schema(type = "string"), example = "1001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "category_id", required = false,
						description = "销售分类 ID（可选；分类树展开；树空 → 空结果早退）",
						schema = @Schema(type = "string"), example = "5"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "category", required = false,
						description = "销售分类 ID 回退键（可选；category_id 缺失时读取）",
						schema = @Schema(type = "string"), example = "5"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "keywords", required = false,
						description = "关键词（可选；item_name 包含匹配）",
						schema = @Schema(type = "string"), example = "洗车"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "main_category", required = false,
						description = "主分类 ID（可选；扩展子分类集过滤 item_category）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "start_price", required = false,
						description = "积分下限（可选；truthy → point ≥ 值）",
						schema = @Schema(type = "string"), example = "100"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "end_price", required = false,
						description = "积分上限（可选；truthy → point ≤ 值）",
						schema = @Schema(type = "string"), example = "5000"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "brand_id", required = false,
						description = "品牌 ID（可选；非 0 数字生效）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_type", required = false,
						description = "商品类型（可选；缺省 services）",
						schema = @Schema(type = "string", defaultValue = "services"), example = "services"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "goodsSort", required = false,
						description = "排序（可选；1 销量 DESC/2 积分 DESC/3 积分 ASC/4 新品 DESC/默认 sort DESC；再 item_id DESC）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_default", required = false,
						description = "默认商品过滤（可选；**=\"false\" 切 SKU 分支**：全量不分页、规格展开、无 brand_list；其余按默认商品）",
						schema = @Schema(type = "string"), example = "true"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID（可选；品牌筛选维度）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_tdk", required = false,
						description = "TDK 开关（可选；=\"1\" → data 追加 tdk_data{title,mate_description,mate_keywords}）",
						schema = @Schema(type = "string"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；缺省请求语言/JWT country_code/zh-CN；多语言切片 item_name/brief/intro）",
						schema = @Schema(type = "string"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；匿名链回退）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data：total_count/list（行双分支 oneOf）+ cur + brand_list（默认分支）+ tdk_data（is_tdk=1）；"
								+ "分类树空早退 {total_count:0,list:[],cur}。失败同 200：**嵌入 422** 获取商品列表出错.（errors 展开）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PointsmallFrontItemsListSuccessEnvelopeDoc.class,
									PointsmallFrontItemsListParam422EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商品分页（行节选，完整键集见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":12,\"list\":[{\"item_id\":1001,"
															+ "\"item_name\":\"洗车次卡\",\"itemName\":\"洗车次卡\",\"point\":1000,\"store\":100,"
															+ "\"goods_store\":\"100\",\"item_cat_id\":[5],\"type_labels\":[],\"pics\":[],"
															+ "\"approve_status\":\"onsale\",\"is_default\":true,\"nospec\":true}],"
															+ "\"cur\":{\"id\":\"1\",\"company_id\":\"38\",\"currency\":\"CNY\",\"title\":\"人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true},"
															+ "\"brand_list\":{\"total_count\":1,\"list\":[{\"attribute_id\":\"1\",\"attribute_name\":\"示例品牌\","
															+ "\"attribute_sort\":0,\"is_show\":\"true\",\"is_image\":\"true\",\"image_url\":\"\"}]}}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "分页校验失败（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
													+ "\"errors\":{\"page\":[\"validation.required\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/wxapp/pointsmall/goods/items", name = "商品列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);

		Map<String, List<String>> fieldErrors = validatePointsmallItemsListPageParams(request);
		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException("获取商品列表出错.", fieldErrors);
		}

		Map<String, Object> data = pointsmallItemsFrontListService.list(request, companyId);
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

	private static Map<String, List<String>> validatePointsmallItemsListPageParams(HttpServletRequest request) {
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		validatePointsmallListPage(request.getParameter("page"), fieldErrors);
		validatePointsmallListPageSize(request.getParameter("pageSize"), fieldErrors);
		return fieldErrors;
	}

	private static void validatePointsmallListPage(String raw, Map<String, List<String>> fieldErrors) {
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("page", List.of("validation.required"));
			return;
		}
		String s = raw.trim();
		if (!POSITIVE_INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("page", List.of("validation.integer"));
			return;
		}
		long v;
		try {
			v = Long.parseLong(s);
		} catch (NumberFormatException e) {
			fieldErrors.put("page", List.of("validation.integer"));
			return;
		}
		if (v < 1L) {
			fieldErrors.put("page", List.of("validation.min.numeric"));
			return;
		}
		if (v > Integer.MAX_VALUE) {
			fieldErrors.put("page", List.of("validation.integer"));
		}
	}

	private static void validatePointsmallListPageSize(String raw, Map<String, List<String>> fieldErrors) {
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("pageSize", List.of("validation.required"));
			return;
		}
		String s = raw.trim();
		if (!INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("pageSize", List.of("validation.integer"));
			return;
		}
		int v;
		try {
			v = Integer.parseInt(s);
		} catch (NumberFormatException e) {
			fieldErrors.put("pageSize", List.of("validation.integer"));
			return;
		}
		if (v < 1) {
			fieldErrors.put("pageSize", List.of("validation.min.numeric"));
			return;
		}
		if (v > 50) {
			fieldErrors.put("pageSize", List.of("validation.max.numeric"));
		}
	}

	@Operation(
			summary = "猜你喜欢商品列表",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（匿名链），缺失/非法/≤0 → 真实 401 Dingo 401001；禁用 JWT → 401002。"
							+ "item_id query **必填正整数**（排除当前商品；缺失/非正整数/<1 → **局部 handler 嵌入 422** "
							+ "获取商品列表出错. + errors 校验码展开）。"
							+ "固定过滤：approve_status onsale,only_show/audit_status approved/item_type=normal/is_default=true，"
							+ "销量 DESC 前 10 条。data 恒 4 键 {total_count,list,brand_list,cur}（行与商品列表默认分支同构；无 tdk_data）。"
							+ "副作用：无（只读）。",
			operationId = "h5app.wxapp.pointsmall.lovely.goods.items",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = true,
						description = "排除商品 ID（**必填**正整数；缺失/非正整数/<1 → 嵌入 422 errors.validation.*）",
						schema = @Schema(type = "integer"), example = "1001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；缺省请求语言/JWT country_code/zh-CN；多语言切片）",
						schema = @Schema(type = "string"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；匿名链回退）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 恒 {total_count,list,brand_list,cur}（销量降序前 10）。失败同 200：**嵌入 422** 获取商品列表出错.（errors 展开）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PointsmallFrontLovelyListSuccessEnvelopeDoc.class,
									PointsmallFrontLovelyListParam422EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "猜你喜欢（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":30,\"list\":[{\"item_id\":1002,"
															+ "\"item_name\":\"保养套餐\",\"itemName\":\"保养套餐\",\"point\":2000,\"store\":50,"
															+ "\"goods_store\":\"50\",\"item_cat_id\":[6],\"type_labels\":[],\"pics\":[]}],"
															+ "\"brand_list\":{\"total_count\":0,\"list\":[]},"
															+ "\"cur\":{\"company_id\":\"38\",\"currency\":\"CNY\",\"title\":\"人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true}}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "item_id 缺失（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
													+ "\"errors\":{\"item_id\":[\"validation.required\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/wxapp/pointsmall/lovely/goods/items", name = "猜你喜欢商品列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getLovelyItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);

		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		validateLovelyItemIdParam(request.getParameter("item_id"), fieldErrors);
		if (!fieldErrors.isEmpty()) {
			throw new ResourceException("获取商品列表出错.", fieldErrors);
		}
		long itemId = Long.parseLong(request.getParameter("item_id").trim());

		Map<String, Object> data = pointsmallItemsFrontListService.lovelyList(request, companyId, itemId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void validateLovelyItemIdParam(String raw, Map<String, List<String>> fieldErrors) {
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("item_id", List.of("validation.required"));
			return;
		}
		String s = raw.trim();
		if (!POSITIVE_INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("item_id", List.of("validation.integer"));
			return;
		}
		long v;
		try {
			v = Long.parseLong(s);
		} catch (NumberFormatException e) {
			fieldErrors.put("item_id", List.of("validation.integer"));
			return;
		}
		if (v < 1L) {
			fieldErrors.put("item_id", List.of("validation.min.numeric"));
		}
	}

	@Operation(
			summary = "商品详情",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（匿名链），缺失/非法/≤0 → 真实 401 Dingo 401001；禁用 JWT → 401002。"
							+ "**双定位**：goods_id query 非空白 → 按 goods_id 查 approved 默认商品；否则 path item_id 查 approved 商品"
							+ "（空白/非 Long/查无 → **局部 handler 嵌入 422** 商品不存在或者已下架）。"
							+ "validator 不过/组装为空 → **data={item_id:0} 兜底**。"
							+ "命中 data=后台 PointsmallItemsDetailData 基底 + H5 差量（activity_type=normal/cur/no_post 运费模板解码/"
							+ "store 覆写 item_total_store/rate_status Redis/tdk_data〔is_tdk=1，模板变量展开〕；"
							+ "attribute_ids/attr_values_custom H5 保留；无 item_params_list/item_spec_list）。"
							+ "woa_appid 取 claims（intro 图文处理）。副作用：无（只读）。",
			operationId = "h5app.wxapp.pointsmall.goods.items.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "item_id", required = true,
						description = "商品 ID（**必填**；goods_id query 存在时被忽略；空白/非 Long/approved 查无 → 嵌入 422）",
						schema = @Schema(type = "string"), example = "1001"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "goods_id", required = false,
						description = "货品 ID 定位（可选；非空白优先——按 goods_id 查 approved 默认商品；非正 Long/查无 → 422）",
						schema = @Schema(type = "string"), example = "501"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_tdk", required = false,
						description = "TDK 开关（可选；=\"1\" → data 追加 tdk_data 并覆写 title/mate_description/mate_keywords）",
						schema = @Schema(type = "string"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；TDK 语言切片）",
						schema = @Schema(type = "string"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；匿名链回退）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；claims company/woa_appid；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。命中 data=基底+H5 差量；validator/组装空 → {item_id:0}。失败同 200：**嵌入 422** 商品不存在或者已下架。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PointsmallFrontItemsDetailSuccessEnvelopeDoc.class,
									PointsmallFrontItemsDetailSuccessEnvelopeDoc.PointsmallFrontItemsDetailZeroEnvelopeDoc.class,
									PointsmallFrontItemsDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商品详情（节选，完整键集见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":1001,\"item_name\":\"洗车次卡\","
															+ "\"itemName\":\"洗车次卡\",\"item_type\":\"services\",\"point\":1000,\"store\":100,"
															+ "\"item_total_store\":100,\"activity_type\":\"normal\",\"rate_status\":true,"
															+ "\"no_post\":[],\"type_labels\":[],\"cur\":{\"company_id\":\"38\",\"currency\":\"CNY\","
															+ "\"title\":\"人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true}}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "校验兜底（item_id:0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "商品查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在或者已下架\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/wxapp/pointsmall/goods/items/{item_id}", name = "商品详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetail(
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		String woaAppid = readWoaAppidFromClaims(request);
		String goodsIdParam = request.getParameter("goods_id");
		Map<String, Object> data = pointsmallItemsFrontDetailService.getDetailPayload(request, companyId, itemId, goodsIdParam, woaAppid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String readWoaAppidFromClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			Object v = m.get("woa_appid");
			return v == null ? "" : String.valueOf(v).trim();
		}
		return "";
	}
}
