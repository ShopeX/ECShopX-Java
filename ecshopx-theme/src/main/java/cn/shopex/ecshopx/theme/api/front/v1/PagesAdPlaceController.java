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

package cn.shopex.ecshopx.theme.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontAdListBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontAdListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontAdListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceWxappAdListService;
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
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-广告位", description = "H5/wxapp 页面广告位（弹窗/轮播）列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1PagesAdPlace")
@RequestMapping("/api/v1/h5app/wxapp/ad")
public class PagesAdPlaceController {

	private final PagesAdPlaceWxappAdListService pagesAdPlaceWxappAdListService;

	@Operation(
			summary = "广告列表",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（不校验会员 JWT，也不校验禁用）；"
							+ "但**必须有 company 上下文**（H5_COMPANY_ID 属性缺失/非数字/≤0 → 真实 401，固定英文文案）。"
							+ "claims 有有效 user_id 时按会员标签过滤，**匿名时剔除所有带标签的广告**。无 body。"
							+ "**ad_type 必填且只接受 popup/carousel**（缺省/空白 → 嵌入 422「validation.required」，"
							+ "其他值 → 「validation.in」，**文案是未翻译的 i18n key 字面量**）；**page_type 必填**（缺省 → validation.required）。"
							+ "**regionauth_id 缺省 0**：非整数 → 嵌入 400「The regionauth id must be an integer.」，"
							+ "负数 → 「The regionauth id must be non-negative.」；"
							+ "**distributor_id 空白/≤0 视为不筛门店**，非整数 → 「The distributor id must be an integer.」"
							+ "（类级 badRequest=DINGO_400，**均为 HTTP 200 嵌入 400**）。"
							+ "查询恒定：source_id IS NULL、audit_status=approved、start_time ≤ now ≤ end_time、"
							+ "pages 精确等于 page_type、regionauth_id 精确匹配。"
							+ "传有效 distributor_id 时**追加 use_bound=1 且绑定该门店的一批**，合并后按 (sort,id) 倒序。"
							+ "**成功为标准 ApiResult，data 为数组，行恒 25 键**（列映射 21 + ad_place_id + distributor_id "
							+ "+ rel_tags + rel_distributors；**不含派生 status**）；"
							+ "ad_place_id/distributor_id 仅在门店批次有值，其余 null；setting 为 DB JSON 字符串原值不解码。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.ad.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "ad_type", required = true,
						description = "广告类型（**必填**；只接受 popup/carousel，否则嵌入 422 validation.in）",
						example = "carousel",
						schema = @Schema(type = "string", allowableValues = {"popup", "carousel"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_type", required = true,
						description = "页面标识（**必填**；与 pages 字段精确相等匹配；缺省 → 嵌入 422 validation.required）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（**缺省 0**；非整数或负数 → 嵌入 400）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**空白/≤0 → 不筛门店**；>0 时追加该门店的定向广告；非整数 → 嵌入 400）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为广告行数组（行恒 25 键）。"
								+ "参数失败同 200：data.status_code=400；校验失败同 200：data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontAdListSuccessEnvelopeDoc.class,
									ThemeFrontAdListBadRequestEnvelopeDoc.class,
									ThemeFrontAdListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "平台轮播广告（未传门店：ad_place_id/distributor_id 为 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{"
															+ "\"id\":501,\"company_id\":38,\"regionauth_id\":0,\"use_bound\":0,"
															+ "\"ad_type\":\"carousel\",\"name\":\"首页轮播\",\"pages\":\"index\","
															+ "\"start_time\":1764892800,\"end_time\":1767484800,"
															+ "\"created\":1764892800,\"updated\":1764892800,"
															+ "\"setting\":\"[{\\\"image\\\":\\\"https://cdn.example.com/ad/1.jpg\\\","
															+ "\\\"link\\\":\\\"/goods/3001\\\"}]\",\"auto_play\":1,"
															+ "\"play_interval\":3,\"auto_close\":0,\"close_delay\":10,"
															+ "\"source_id\":null,\"audit_status\":\"approved\",\"audit_remark\":\"\","
															+ "\"sort\":10,\"tracking_code\":\"\",\"ad_place_id\":null,"
															+ "\"distributor_id\":null,\"rel_tags\":[],\"rel_distributors\":[]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（或匿名且全部广告带标签）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-ad-type",
											summary = "ad_type 非法（嵌入 422，key 字面量）",
											value = "{\"data\":{\"message\":\"validation.in\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-regionauth",
											summary = "regionauth_id 非整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"The regionauth id must be an integer.\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 上下文缺失/非数字/≤0 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**与会员登录无关**（@FrontNoAuth，匿名可访问）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/list", name = "广告列表")
	public ApiResult<List<Map<String, Object>>> getAdList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "ad_type", required = false) String adType,
			@RequestParam(name = "page_type", required = false) String pageType,
			@RequestParam(name = "regionauth_id", required = false, defaultValue = "0") String regionauthIdParam,
			@RequestParam(name = "distributor_id", required = false) String distributorIdParam) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		long regionauthId = parseLongDefaultZero(regionauthIdParam);
		Long distributorId = parseOptionalPositiveLongQuery(distributorIdParam);
		List<Map<String, Object>> data =
				pagesAdPlaceWxappAdListService.getAdList(
						companyId, userId, adType, pageType, regionauthId, distributorId);
		return ApiResult.ok(data);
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

	private static long parseLongDefaultZero(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		String trim = raw.trim();
		try {
			long v = Long.parseLong(trim);
			if (v < 0L) {
				throw new BadRequestException("The regionauth id must be non-negative.");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The regionauth id must be an integer.");
		}
	}

	private static Long parseOptionalPositiveLongQuery(String raw) {
		if (raw == null) {
			return null;
		}
		String trim = raw.trim();
		if (trim.isEmpty()) {
			return null;
		}
		try {
			long v = Long.parseLong(trim);
			return v > 0L ? v : null;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The distributor id must be an integer.");
		}
	}
}
