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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontRecommendLikeParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontRecommendLikeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.RecommendLikeListService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-猜你喜欢", description = "H5/wxapp 猜你喜欢推荐商品列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("promotionsFrontV1RecommendLike")
@RequestMapping("/api/v1/h5app/wxapp/promotions")
public class RecommendLikeController {

	private final RecommendLikeListService recommendLikeListService;
	private final LangueProperties langueProperties;

	public RecommendLikeController(
			RecommendLikeListService recommendLikeListService, LangueProperties langueProperties) {
		this.recommendLikeListService = recommendLikeListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "猜你喜欢",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**distributor_id 严格 Long.parseLong**：非空白且解析失败 → 嵌入 400「distributor_id格式错误」；"
							+ "缺失/空白 → 0。page/pageSize 取前导数字后下限 1，非数字回落 **1/6**。"
							+ "**isCanSale 恒 TRUE**（与管理端不同）：平台分支恒过滤 items.approve_status='onsale'，"
							+ "店铺分支恒过滤 d_items.is_can_sale=1。"
							+ "**userId 取 claims.user_id**（管理端固定 0）→ 登录会员按真实等级算会员价，匿名走访客默认等级。"
							+ "**standard 商品模型且 distributor_id≠0** → INNER JOIN distribution_distributor_items，"
							+ "价格/库存取店铺侧；否则取平台 items。**SQL 无 ORDER BY**（DB 自然序）。"
							+ "data 恒 2 键 {total_count,list}；total_count=0 时提前返回空 list。"
							+ "行 = 16 个 SQL 固定列（JDBC NULL 也补键）+ 增强键："
							+ "promotion_activity/cross_border_tax/cross_border_tax_rate、条件 member_grade_name/member_price/activity_price、"
							+ "**动态 {lv_type}_price 键**；pics 按 JSON 解析（非法 → null）；type 增强后转字符串（join 缺失保持 null）；"
							+ "itemName 回填 item_name（null → 空串）；item_name/brief 按请求语言非空覆盖。"
							+ "副作用：无（只读 SELECT + 内存增强）。",
			operationId = "h5app.wxapp.promotions.recommendlike.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；取前导数字后下限 1，非数字静默按 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**缺省 6**；取前导数字后下限 1，非数字静默按 6；无上限校验）",
						example = "6", schema = @Schema(type = "string", defaultValue = "6")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（缺失/空白 → 0；**非数字 → 嵌入 400「distributor_id格式错误」**；"
								+ "≠0 且公司为 standard 商品模型时按门店商品 INNER JOIN）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（CountryCodeLocaleFilter 全局生效，**优先于 Accept-Language**；决定 item_name/brief 多语言覆盖）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Accept-Language", required = false,
						description = "请求语言（**query country_code 优先**；取首标签，非法回落默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}。"
								+ "失败同 200：{data:{message,status_code:400}}（distributor_id格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontRecommendLikeSuccessEnvelopeDoc.class,
									PromotionsFrontRecommendLikeParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"distributor_id\":0,\"price\":10000,\"store\":100,\"company_id\":38,"
															+ "\"id\":1,\"sort\":0,\"item_id\":1001,\"goods_id\":2001,"
															+ "\"item_name\":\"示例商品\",\"itemName\":\"示例商品\",\"brief\":\"商品简介\","
															+ "\"market_price\":12000,\"nospec\":\"true\",\"type\":\"0\","
															+ "\"approve_status\":\"onsale\","
															+ "\"pics\":[\"https://cdn.example.com/1.jpg\"],"
															+ "\"member_grade_name\":\"普通会员\",\"member_price\":9500,"
															+ "\"promotion_activity\":[{\"tag_type\":\"limited_time_sale\","
															+ "\"promotion_id\":9,\"activity_price\":9000,"
															+ "\"start_time\":1765296000,\"end_time\":1765555200}],"
															+ "\"activity_price\":9000,\"cross_border_tax\":0,"
															+ "\"cross_border_tax_rate\":0,\"vip_price\":9300}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无在售推荐商品（total_count=0 提前返回）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-distributor-id",
											summary = "distributor_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"distributor_id格式错误\",\"status_code\":400}}")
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
	@GetMapping(value = "/recommendlike", name = "猜你喜欢", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecommendLikeLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(name = "pageSize", required = false, defaultValue = "6") String pageSizeRaw,
			@RequestParam(name = "distributor_id", required = false) String distributorIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		int page = parsePositivePagingInt(pageRaw, 1);
		int pageSize = parsePositivePagingInt(pageSizeRaw, 6);
		long distributorId = parseDistributorIdFromQuery(distributorIdRaw);
		Map<String, Object> data =
				recommendLikeListService.getRecommendLikeLists(
						companyId,
						page,
						pageSize,
						distributorId,
						Boolean.TRUE,
						userId,
						RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseDistributorIdFromQuery(String raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id格式错误");
		}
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
}
