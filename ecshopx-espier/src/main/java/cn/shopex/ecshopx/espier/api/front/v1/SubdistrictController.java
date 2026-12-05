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

package cn.shopex.ecshopx.espier.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.service.subdistrict.SubdistrictFrontApplicationService;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontSubdistrictSuccessEnvelopeDoc;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-街道社区", description = "街道社区两层树查询（espier subdistrict front）")
@RestController("espierFrontV1Subdistrict")
@RequestMapping("/api/v1/h5app/wxapp/espier")
public class SubdistrictController {

	private final SubdistrictFrontApplicationService subdistrictFrontApplicationService;

	public SubdistrictController(SubdistrictFrontApplicationService subdistrictFrontApplicationService) {
		this.subdistrictFrontApplicationService = subdistrictFrontApplicationService;
	}

	@Operation(
			summary = "获取街道社区列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company_id 三级解析：拦截器属性 → claims → query company_id（均正 Long；全缺 → 真实 401 Dingo 401001）。"
					+ "**返回非标准 ApiResult：恒仅 {data:[顶层节点]}，无 code/msg**。两层树：顶层 parent_id=0（9 键 + children），子层 9 键无 children；label ASC。"
					+ "receiver_state/city/district 任一非空 → 三 LIKE 同时启用（缺省项空串通配；district 先去「区」字）。"
					+ "distributor_id[]（bracket 多值）≥2 → OR LIKE ,id,；裸 distributor_id 重复取末值单值（BigDecimal 负数 → 忽略店铺条件）；两形式均缺省 → LIKE ,0,（平台街道）。"
					+ "行键：distributor_id DB 逗号包围串拆字符串数组；regions_id JSON 解码（失败静默 null）。只读。",
			operationId = "h5app.wxapp.espier.subdistrict.list",
			parameters = {
				@Parameter(name = "receiver_state", in = ParameterIn.QUERY,
						description = "省名（非空启用地区 LIKE 过滤）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(name = "receiver_city", in = ParameterIn.QUERY,
						description = "市名（地区过滤组合项）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(name = "receiver_district", in = ParameterIn.QUERY,
						description = "区名（LIKE 前去「区」字）", example = "浦东新区", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id 单值（重复键取末值；负数忽略条件；缺省与 bracket 均无 → 匹配平台 ,0,）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id[]", in = ParameterIn.QUERY,
						description = "店铺 id 多值（bracket 形式优先；≥2 值 OR 匹配 ,id,）", example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id 兜底通道（拦截器/claims 均无公司时读取；三处全缺 → 401）", example = "11", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：裸信封 {data:[顶层节点]}（9 键 + children 两层；无命中 []）。本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontSubdistrictSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两层树（顶层 10 键/子层 9 键全量）",
											value = "{\"data\":[{\"id\":1,\"company_id\":11,\"label\":\"示例街道\",\"parent_id\":0,\"distributor_"
											+ "id\":[\"0\"],\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\",\"regions_id\":[310"
											+ "000,310100,310115],\"children\":[{\"id\":2,\"company_id\":11,\"label\":\"示例社区\",\"parent"
											+ "_id\":1,\"distributor_id\":[\"0\"],\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区"
											+ "\",\"regions_id\":[310000,310100,310115]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内三级公司解析全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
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
	@GetMapping(value = "/subdistrict", name = "获取街道社区列表")
	public ResponseEntity<Map<String, Object>> get(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "receiver_state", required = false) String receiverState,
			@Parameter(hidden = true) @RequestParam(value = "receiver_city", required = false) String receiverCity,
			@Parameter(hidden = true) @RequestParam(value = "receiver_district", required = false) String receiverDistrict) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		List<String> normalizedDistributorIds = resolveDistributorIdParams(request);
		List<Map<String, Object>> body =
				subdistrictFrontApplicationService.get(
						companyId, normalizedDistributorIds, receiverState, receiverCity, receiverDistrict);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	/**
	 * Resolves distributor id filter arguments from the query string.
	 * <p>
	 * Bracket-style name {@code distributor_id[]} carries an explicit multi-value payload: every
	 * non-null entry is returned, and the application service uses {@code List} size {@code >= 2} to
	 * apply disjunctive (OR-style) matching across those values.
	 * <p>
	 * For the bare name {@code distributor_id}, {@link HttpServletRequest#getParameterValues(String)}
	 * may return more than one string when the same key is repeated. That servlet-level aggregation is
	 * not treated as the same contract as bracket-style multi-value input: repeated bare keys are
	 * normalized to the last value and wrapped as a single-element list so the service stays on its
	 * scalar branch. If neither form is present, returns {@code null}.
	 */
	private static List<String> resolveDistributorIdParams(HttpServletRequest request) {
		String[] bracketed = request.getParameterValues("distributor_id[]");
		if (bracketed != null && bracketed.length > 0) {
			List<String> list = new ArrayList<>(bracketed.length);
			for (String s : bracketed) {
				if (s != null) {
					list.add(s);
				}
			}
			return list.isEmpty() ? null : list;
		}
		String[] scalar = request.getParameterValues("distributor_id");
		if (scalar == null || scalar.length == 0) {
			return null;
		}
		if (scalar.length == 1) {
			return List.of(scalar[0]);
		}
		return List.of(scalar[scalar.length - 1]);
	}

	private static long resolveCompanyIdForFrontNoAuth(HttpServletRequest request, Map<String, Object> claims) {
		long fromAttr = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		long fromQuery = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
		if (fromQuery > 0L) {
			return fromQuery;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
