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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontPackageInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontPackageInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontPackageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageInfoService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-组合商品", description = "H5/wxapp 组合促销列表与详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("promotionsFrontV1PackagePromotions")
@RequestMapping("/api/v1/h5app/wxapp/promotions")
public class PackagePromotionsController {

	private final PackagePromotionFrontPackageListService packagePromotionFrontPackageListService;
	private final PackagePromotionFrontPackageInfoService packagePromotionFrontPackageInfoService;

	public PackagePromotionsController(
			PackagePromotionFrontPackageListService packagePromotionFrontPackageListService,
			PackagePromotionFrontPackageInfoService packagePromotionFrontPackageInfoService) {
		this.packagePromotionFrontPackageListService = packagePromotionFrontPackageListService;
		this.packagePromotionFrontPackageInfoService = packagePromotionFrontPackageInfoService;
	}

	@Operation(
			summary = "组合商品列表",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**本端点无任何参数校验失败分支**：item_id 缺失/空白/非数字/≤0 → **静默返回空页**"
							+ "（{total_count:0,list:[]}，HTTP 200/code 200），不报错。"
							+ "**item_id 先经 items 表解析 goods_id**（SELECT goods_id FROM items WHERE item_id=? LIMIT 1，"
							+ "**该查询不带 company_id 条件**）；查无行或 goods_id 为 NULL/≤0 同样静默空页。"
							+ "page/pageSize 取前导数字后 Math.max(1, v)，**非数字回落 1/20，无上限**。"
							+ "distributor_id 取前导数字（非数字 → 0）。"
							+ "活动查询限定 company_id + goods_id + **package_status='AGREE'** + "
							+ "**start_time<now 且 end_time>now**（均严格），按 **start_time DESC** 分页。"
							+ "**门店回退**：distributor_id>0 时先按 source_type='distributor' + source_id 查，"
							+ "**本页为空或 total_count=0 时自动改用不限门店重查**。"
							+ "data 恒 2 键 {total_count,list}，行恒 19 键；"
							+ "因查询已限定进行中，**status 恒 ongoing、package_status 恒 AGREE**；"
							+ "valid_grade 由逗号串拆成数组（空 → []），source_id null → 0。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotions.package.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = false,
						description = "商品 SKU ID（**业务上必需**，但缺失/非数字/≤0 **不报错而是返回空页**；"
								+ "取前导数字解析，再经 items.goods_id 换算）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；取前导数字后下限 1，非数字静默按 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（缺省 20；取前导数字后下限 1，非数字静默按 20；无上限校验）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（缺省 0；>0 时先按门店筛选，**本页为空则自动回退到不限门店**；非数字 → 0）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。标准 ApiResult data={total_count,list}（行 19 键）。"
								+ "**无业务失败信封**：item_id 无效/商品解析失败一律返回空页而非错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontPackageListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"package_id\":301,\"company_id\":38,\"goods_id\":2001,"
															+ "\"main_item_id\":1001,\"main_item_price\":9900,"
															+ "\"package_name\":\"双十一组合装\",\"valid_grade\":[\"1\",\"2\"],"
															+ "\"used_platform\":0,\"free_postage\":false,"
															+ "\"package_total_price\":19800,\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"package_status\":\"AGREE\",\"reason\":\"\","
															+ "\"created\":1764806400,\"updated\":1764806400,"
															+ "\"source_type\":\"distributor\",\"source_id\":5,"
															+ "\"status\":\"ongoing\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "item_id 缺失/非数字/商品解析失败，或无进行中组合（静默空页）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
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
	@GetMapping(value = "/package", name = "组合商品列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "item_id", required = false) String itemIdRaw,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);

		String itemIdText = itemIdRaw == null ? "" : itemIdRaw.trim();
		long itemId;
		if (itemIdText.isEmpty()) {
			itemId = 0L;
		} else {
			itemId = cn.shopex.ecshopx.common.util.LeadingNumberParser.parseAsLong(itemIdText);
		}

		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 20);

		String distributorText = distributorIdRaw == null ? "" : distributorIdRaw.trim();
		long distributorId = LeadingNumberParser.parseAsLong(distributorText);

		Map<String, Object> result =
				packagePromotionFrontPackageListService.lists(companyId, itemId, page, pageSize, distributorId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "组合商品详情",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body、无 query。"
							+ "**packageId 取前导数字**（非数字 → 0），按 (package_id, company_id) 查无 → "
							+ "嵌入 422「未查到相关组合商品」（服务内硬编码文案）。"
							+ "**与列表不同：详情不过滤 package_status 与时间窗**，未审核/已取消/已结束的活动同样返回。"
							+ "data 恒 22 键 = 活动 18 键 + mainItem + main_package_price + package_price + itemLists。"
							+ "**mainItem / itemLists 元素为商品详情对象**（PlatformItemsDetailCoreService + "
							+ "PackagePromotionFrontItemsDetailWireService：剔除 13 个列表占位键、brand_logo/spec_pics 归一为数组、"
							+ "rebate/weight 数字串归一为数值、point_num 条件删除）；商品查无 → **{}**。"
							+ "主 SKU 关联按 main_item_id ASC LIMIT 1000 取**第一组**；子商品关联按 created DESC LIMIT 1000 **每组一个对象**。"
							+ "**price / package_price 被覆写为对应聚合的最小值**。"
							+ "**两个价格映射为动态键（item_id 字符串）**：main_package_price 仅收录 SKU 加载成功项；"
							+ "package_price 的 market_price 对每个非空 item_id 都写入，price 仅 SKU 命中时写入。"
							+ "authorizer_appid 取 claims.woa_appid（影响图文详情与视频地址解析）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotions.package.info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "packageId", required = true,
						description = "组合促销规则 ID（**取前导数字解析**，非数字 → 0 → 查无 → 嵌入 422「未查到相关组合商品」）",
						example = "301", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 22 键。"
								+ "失败同 200：{data:{message,status_code:422}}（未查到相关组合商品）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontPackageInfoSuccessEnvelopeDoc.class,
									PromotionsFrontPackageInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":301,"
															+ "\"company_id\":38,\"goods_id\":2001,\"main_item_id\":1001,"
															+ "\"main_item_price\":9900,\"package_name\":\"双十一组合装\","
															+ "\"valid_grade\":[\"1\",\"2\"],\"used_platform\":0,"
															+ "\"free_postage\":false,\"package_total_price\":19800,"
															+ "\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"package_status\":\"AGREE\",\"reason\":\"\",\"created\":1764806400,"
															+ "\"updated\":1764806400,\"source_type\":\"distributor\",\"source_id\":5,"
															+ "\"mainItem\":{\"item_id\":1001,\"item_name\":\"示例商品\",\"price\":9900,"
															+ "\"package_price\":8800,\"nospec\":true,\"spec_items\":[],"
															+ "\"brand_logo\":[],\"spec_pics\":[],\"item_spec_desc\":[],"
															+ "\"item_total_store\":100,\"item_total_sales\":0,"
															+ "\"distributor_info\":[],\"templates_name\":\"\",\"cross_border_tax\":0},"
															+ "\"main_package_price\":{\"1001\":{\"market_price\":9900,\"price\":8800}},"
															+ "\"package_price\":{\"1002\":{\"market_price\":5900,\"price\":4900}},"
															+ "\"itemLists\":[{\"item_id\":1002,\"item_name\":\"子商品\","
															+ "\"price\":5900,\"package_price\":4900,\"nospec\":true,"
															+ "\"spec_items\":[],\"brand_logo\":[],\"spec_pics\":[],"
															+ "\"item_spec_desc\":[],\"item_total_store\":50,"
															+ "\"item_total_sales\":0,\"distributor_info\":[],"
															+ "\"templates_name\":\"\",\"cross_border_tax\":0}]}}"),
									@ExampleObject(
											name = "success-no-items",
											summary = "无可用主/子 SKU：mainItem 为 {}，itemLists 为 []，价格映射为 {}",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":302,"
															+ "\"company_id\":38,\"goods_id\":2002,\"main_item_id\":1010,"
															+ "\"main_item_price\":0,\"package_name\":\"空组合\",\"valid_grade\":[],"
															+ "\"used_platform\":0,\"free_postage\":false,\"package_total_price\":0,"
															+ "\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"package_status\":\"NO_REVIEWED\",\"reason\":\"\",\"created\":1764806400,"
															+ "\"updated\":1764806400,\"source_type\":null,\"source_id\":0,"
															+ "\"mainItem\":{},\"main_package_price\":{},\"package_price\":{},"
															+ "\"itemLists\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "packageId 非法或跨公司查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查到相关组合商品\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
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
	@GetMapping(value = "/package/{packageId}", name = "组合商品详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("packageId") String packageIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		String authorizerAppId =
				Objects.toString(readH5AuthClaimsMap(request).get("woa_appid"), "").trim();
		String raw = packageIdRaw == null ? "" : packageIdRaw.trim();
		long packageId = LeadingNumberParser.parseAsLong(raw);
		Map<String, Object> body =
				packagePromotionFrontPackageInfoService.info(companyId, packageId, authorizerAppId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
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
}
