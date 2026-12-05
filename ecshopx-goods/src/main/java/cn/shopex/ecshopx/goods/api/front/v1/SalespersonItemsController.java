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
import cn.shopex.ecshopx.common.annotation.QywxSalespersonAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.QywxSalespersonAuthAttributes;
import cn.shopex.ecshopx.goods.service.salesperson.SalespersonItemsDetailService;
import cn.shopex.ecshopx.goods.service.salesperson.SalespersonItemsListService;
import cn.shopex.ecshopx.goods.service.salesperson.SalespersonItemsListServiceImpl;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsSalespersonItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsSalespersonItemDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsRecommendParam400EnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsQywxAuth400EnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsQywxAuth401EnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsQywxAuth403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@QywxSalespersonAuth
@Tag(name = "H5-导购商品", description = "企微导购商品列表/详情（goods salesperson items front）")
@RestController("goodsSalespersonItemsFrontV1")
@RequestMapping("/api/v1/h5app")
public class SalespersonItemsController {

	private final SalespersonItemsListService salespersonItemsListService;
	private final SalespersonItemsDetailService salespersonItemsDetailService;

	public SalespersonItemsController(SalespersonItemsListService salespersonItemsListService,
			SalespersonItemsDetailService salespersonItemsDetailService) {
		this.salespersonItemsListService = salespersonItemsListService;
		this.salespersonItemsDetailService = salespersonItemsDetailService;
	}

	@Operation(
			summary = "获取商品列表",
			description =
					"鉴权面企微导购：类级 @QywxSalespersonAuth（独立会话拦截器，非分组默认 FrontToken；失败真实 400 400001 / 401 401001 / 403 403001 Dingo 直写）。company/user_id 取导购会话属性（company 缺失/≤0 → 真实 401）。"
					+ "**全部入参经 request 读取（签名仅 request）**。page/pageSize 必填 int 1..50（缺失/非法/<1/>50 → BadRequest 获取商品列表出错.，**无 embedded → 类级 DINGO_400 → 嵌入 400**，区别 /goods/items 的 422）。"
					+ "distributor_id：首个 id>0 时校验店铺 is_valid=true，失败 → **data=[]（顶层空数组）**；CSV 多值/单值 ≠0 加 is_can_sale；false 忽略。"
					+ "过滤键（较 /goods/items 精简）：approve_status 白名单回落/category 别名与 category_id 树（树空/交集空 → 空列表仍附附加键）/keywords→item_name（无标签货号召回）/item_type 缺省 normal/main_category/tag_id/goodsSort/is_default/is_tdk/country_code；恒排除跨境 type、audit_status=approved、is_gift=0；无 ES/推广/价格区间参数。"
					+ "data：total_count/list/newFilter/brand_list/select_tags_list/cur 恒在（cur.rate Double 原样）+ 条件 nosalestore/tdk_data。行富化同 wxapp 列表（无 promoter 三键）。副作用：cur 缺省插 CNY 行；其余只读。",
			operationId = "h5app.wxapp.goods.salesperson.items.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填 int ≥1；缺失/非法 → 嵌入 400 获取商品列表出错.）", example = "1", schema = @Schema(type = "integer")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填 int 1..50）", example = "20", schema = @Schema(type = "integer")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（CSV/单值；首 id>0 校验 is_valid，失败 → data=[]；false 忽略）", example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "approve_status", in = ParameterIn.QUERY,
						description = "状态逗号多值（无 onsale/only_show 项回落二者）", example = "onsale", schema = @Schema(type = "string")),
				@Parameter(name = "category", in = ParameterIn.QUERY,
						description = "销售分类别名（等价 category_id）", schema = @Schema(type = "string")),
				@Parameter(name = "category_id", in = ParameterIn.QUERY,
						description = "销售分类 id（树展开；树空/交集空 → 空列表）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "keywords", in = ParameterIn.QUERY,
						description = "关键词（**映射 item_name**，无标签/货号召回）", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "item_type", in = ParameterIn.QUERY,
						description = "货品类型（缺省 normal）", example = "normal", schema = @Schema(type = "string", defaultValue = "normal")),
				@Parameter(name = "main_category", in = ParameterIn.QUERY,
						description = "主类目 id（展开 item_category keys）", schema = @Schema(type = "string")),
				@Parameter(name = "tag_id", in = ParameterIn.QUERY,
						description = "标签 id", schema = @Schema(type = "string")),
				@Parameter(name = "goodsSort", in = ParameterIn.QUERY,
						description = "排序 token（缺省空串）", schema = @Schema(type = "string")),
				@Parameter(name = "is_default", in = ParameterIn.QUERY,
						description = "默认商品维度（缺省 true；false → SKU 全量）", example = "true", schema = @Schema(type = "string", defaultValue = "true")),
				@Parameter(name = "is_tdk", in = ParameterIn.QUERY,
						description = "TDK 开关（1 → data.tdk_data）", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语种（多语言/TDK）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：列表对象（example 节选，行键集见 GoodsFrontItemsListRow）或 **data=[]**（店铺校验失败）。业务失败同 200：嵌入 400（分页校验，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSalespersonItemsListSuccessEnvelopeDoc.class,
													GoodsRecommendParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选+附加键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,\"item_name\":\"口罩\",\"price\":10000,\"store\":100,\"type\":\"0\",\"cart_num\":0,\"is_fav\":false}],\"newFilter\":{\"distributor_id\":[\"0\"],\"approve_status\":[\"onsale\",\"only_show\"]},\"brand_list\":{\"total_count\":0,\"list\":[]},\"select_tags_list\":[],\"cur\":{\"company_id\":\"11\",\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true}}}"),
									@ExampleObject(
											name = "success-invalid-distributor",
											summary = "店铺校验失败（顶层空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-paging",
											summary = "page 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（企微导购拦截器会话参数 BadRequest 直写）：Dingo {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-bad-request",
												value = "{\"data\":{\"message\":\"参数错误\",\"code\":400001,\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：企微导购拦截器会话缺失/非法（401001）或方法内 company 属性缺陷（类级 unauthorized=true → Dingo 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate wxapp user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403（企微导购拦截器 Forbidden 直写）：Dingo {data:{message,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"data\":{\"message\":\"无权限\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(value = "/wxapp/goods/salesperson/items", name = "获取商品列表")
	public ResponseEntity<ApiResult<Object>> getItemList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		Object out = salespersonItemsListService.execute(companyId, userId, request);
		if (out == SalespersonItemsListServiceImpl.EMPTY_TOP_LEVEL_ARRAY) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> dataMap = (Map<String, Object>) out;
		return ResponseEntity.ok(ApiResult.ok(dataMap));
	}

	@Operation(
			summary = "获取商品详情",
			description =
					"鉴权面企微导购：类级 @QywxSalespersonAuth（独立会话；失败真实 400 400001 / 401 401001 / 403 403001）。company 缺失/≤0 → 真实 401；user_id/woa_appid 取导购会话。"
					+ "goods_id/item_id/distributor_id 均 request 宽松 Long（空白/非数字 → 0；distributor_id 另接受 undefined/null 字面量）。"
					+ "goods_id>0 反查 approved 默认 SKU（缺失回落 item_id）；item 缺失/audit_status≠approved/详情无效 → **data={item_id:0} 不抛错**。"
					+ "活动限定 SKU 集换 id；distributor_id>0 店铺 merge 否则 platform 详情。"
					+ "**区别 wxapp 详情**：无活动/normal 分支与后置 16-28 步；仅会员价+promoter_price 归一+cur（rate Double）+store 对齐+promotion_activity（首条附 activity_name，缺省「未知活动」）；不剔除 is_total_store。副作用：cur 缺省插 CNY 行；其余只读。",
			operationId = "h5app.wxapp.goods.salesperson.itemsinfo",
			parameters = {
				@Parameter(name = "goods_id", in = ParameterIn.QUERY,
						description = "SPU id（宽松 Long；>0 反查 approved 默认 SKU）", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = ParameterIn.QUERY,
						description = "SKU id（宽松 Long；无效 → data={item_id:0}）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；undefined/null → 0；>0 店铺 merge）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情行+导购覆盖（example 节选，完整键集见 GoodsSalespersonItemDetailData）；无效 → {item_id:0}。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsSalespersonItemDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,\"store\":50,\"promoter_price\":0,\"promotion_activity\":[],\"cur\":{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true},\"spec_items\":[]}}"),
									@ExampleObject(
											name = "success-invalid",
											summary = "商品无效（仅 item_id:0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":0}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（企微导购拦截器会话参数 BadRequest 直写）：Dingo {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-bad-request",
												value = "{\"data\":{\"message\":\"参数错误\",\"code\":400001,\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：企微导购拦截器会话缺失/非法（401001）或方法内 company 属性缺陷。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate wxapp user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403（企微导购拦截器 Forbidden 直写）：Dingo {data:{message,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsQywxAuth403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"data\":{\"message\":\"无权限\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(value = "/wxapp/goods/salesperson/itemsinfo", name = "获取商品详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetail(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		long goodsId = parseLongParam(request, "goods_id", 0L);
		long itemId = parseLongParam(request, "item_id", 0L);
		long distributorId = parseDistributorIdParam(request);
		String woaAppid = parseOptionalWoaAppidFromRequest(request);
		Map<String, Object> data = salespersonItemsDetailService.execute(companyId, userId, goodsId, itemId, distributorId, woaAppid, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseLongParam(HttpServletRequest request, String name, long defaultVal) {
		String v = request.getParameter(name);
		if (!StringUtils.hasText(v)) {
			return defaultVal;
		}
		try {
			return Long.parseLong(v.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static long parseDistributorIdParam(HttpServletRequest request) {
		String raw = request.getParameter("distributor_id");
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t) || "undefined".equalsIgnoreCase(t) || "null".equalsIgnoreCase(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@SuppressWarnings("unchecked")
	private static String parseOptionalWoaAppidFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return "";
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object woa = claims.get("woa_appid");
		if (woa == null) {
			return "";
		}
		return woa.toString().trim();
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> auth = (Map<String, Object>) rawMap;
		Object companyObj = auth.get("company_id");
		long companyId;
		if (companyObj instanceof Number n) {
			companyId = n.longValue();
		} else if (companyObj instanceof String s && StringUtils.hasText(s)) {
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
	private static long parseOptionalUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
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
