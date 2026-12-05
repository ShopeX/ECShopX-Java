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

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendErrorCodes;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendErrorMessages;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendMatchService;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendRequestParser;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendSalabilityResolver;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendScene;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsRecommendMatchBodyDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsRecommendMatchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsRecommendParam400EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-商品推荐", description = "商品推荐匹配/结算合并（goods recommend front）")
@RestController("goodsFrontV1GoodsRecommend")
@RequestMapping("/api/v1/h5app/wxapp/goods/recommendations")
public class GoodsRecommendFrontController {

	private final GoodsRecommendMatchService matchService;

	private final GoodsRecommendSalabilityResolver salabilityResolver;

	private final MessageSource messageSource;

	private final LangueProperties langueProperties;

	public GoodsRecommendFrontController(
			GoodsRecommendMatchService matchService,
			GoodsRecommendSalabilityResolver salabilityResolver,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.matchService = matchService;
		this.salabilityResolver = salabilityResolver;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "匹配商品推荐",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选（会员价）。"
					+ "@Activated(goods.recommend.match) **仅对 Operator JWT 会话生效**（匿名 user=null 放行）。"
					+ "@FlexibleBody Map + query/form 双通道（**body 优先**，query 首值仅补缺键）。"
					+ "scene 必填 detail/cart/checkout/order_detail（大小写不敏感；非法 → 嵌入 400 推荐展示设置不符合要求）；main_item_ids/exclude_item_ids 数组/CSV/单值/{item_id} 对象（非法 → 嵌入 400 商品 ID 无效；去重保序 >0）。"
					+ "distributor_id 上下文：standard 须 >0，platform 须缺省/0；无效 → **空结果不报错**；main 空/场景关闭/无候选亦空结果。"
					+ "data 恒 2 键 items/total；行 10 固定键+会员条件键；可售过滤（无货/下架剔除）、exclude 按 goods_id、同 SPU 去重、场景 sort/limit。只读。",
			operationId = "h5app.wxapp.goods.recommendations.match",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "匹配入参（@FlexibleBody；query/form 同名键补缺；scene 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsRecommendMatchBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"scene\":\"detail\",\"distributor_id\":9,\"main_item_ids\":[101],\"exclude_item_ids\":[102]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={items,total}（空态四源均 {items:[],total:0}）。业务失败：嵌入 400（scene/item_ids 文案，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsRecommendMatchSuccessEnvelopeDoc.class,
													GoodsRecommendParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"items\":[{\"item_id\":201,\"item_name\":\"推荐商品\",\"price\":9000,\"market_price\":12000,\"sales\":5,\"pics\":null,\"distributor_id\":0,\"approve_status\":\"onsale\",\"store\":50,\"matched_main_item_id\":101}],\"total\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "上下文无效/场景关闭/无候选",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"items\":[],\"total\":0}}"),
									@ExampleObject(
											name = "fail-scene",
											summary = "scene 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"推荐展示设置不符合要求\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.recommend.match")
	@PostMapping(value = "/match", name = "匹配商品推荐", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> match(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		GoodsRecommendScene scene = GoodsRecommendScene.parse(stringVal(input.get("scene")));
		if (scene == null) {
			throw badRequest(GoodsRecommendErrorCodes.DISPLAY_SETTING_INVALID);
		}
		OptionalLong matchDistributorId =
				GoodsRecommendRequestParser.resolveDistributorIdForMatch(
						salabilityResolver.resolveProductModel(companyId), input.get("distributor_id"));
		if (matchDistributorId.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(matchService.emptyMatchResult()));
		}
		List<Long> mainItemIds = parseItemIds(input.get("main_item_ids"));
		List<Long> excludeItemIds = parseItemIds(input.get("exclude_item_ids"));
		long userId = parseOptionalUserIdFromRequest(request);
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				matchService.match(
						companyId,
						scene,
						mainItemIds,
						matchDistributorId.getAsLong(),
						excludeItemIds,
						userId,
						acceptLanguage);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private List<Long> parseItemIds(Object raw) {
		try {
			return GoodsRecommendRequestParser.parseItemIds(raw);
		} catch (IllegalArgumentException e) {
			throw badRequest(GoodsRecommendErrorCodes.ITEM_IDS_INVALID);
		}
	}

	private BadRequestException badRequest(String errorCode) {
		return new BadRequestException(GoodsRecommendErrorMessages.message(messageSource, errorCode));
	}

	private static long parseCompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (companyAttr instanceof Number n) {
			long companyId = n.longValue();
			if (companyId > 0) {
				return companyId;
			}
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				long companyId = Long.parseLong(s.trim());
				if (companyId > 0) {
					return companyId;
				}
			} catch (NumberFormatException ignored) {
				// fall through
			}
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>();
		if (body != null) {
			input.putAll(body);
		}
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0]) && !input.containsKey(k)) {
				input.put(k, v[0]);
			}
		});
		return input;
	}

	private static String stringVal(Object raw) {
		return raw == null ? "" : raw.toString().trim();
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
