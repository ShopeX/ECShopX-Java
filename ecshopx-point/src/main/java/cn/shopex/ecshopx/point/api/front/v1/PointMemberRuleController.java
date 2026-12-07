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

package cn.shopex.ecshopx.point.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.point.api.front.v1.doc.PointFrontRuleSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-积分规则", description = "H5/wxapp 积分名称与规则说明")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("pointMemberRuleFrontV1")
@RequestMapping("/api/v1/h5app")
public class PointMemberRuleController {

	private final PointMemberRuleReadService pointMemberRuleReadService;

	public PointMemberRuleController(PointMemberRuleReadService pointMemberRuleReadService) {
		this.pointMemberRuleReadService = pointMemberRuleReadService;
	}

	@Operation(
			summary = "获取积分规则",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/非数字/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "country_code 可选（空白 → zh-CN，语言切片）。"
							+ "data 恒 2 键 {name,rule_desc}（全量规则配置仅透出这两键，null → 空串）。副作用：无（只读配置）。",
			operationId = "h5app.wxapp.point.rule",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；空白 → zh-CN）",
						schema = @Schema(type = "string"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {name,rule_desc}。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PointFrontRuleSuccessEnvelopeDoc.class),
								examples = @ExampleObject(
										name = "success",
										value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"name\":\"积分\",\"rule_desc\":\"<p>消费 1 元积 1 分</p>\"}}"))),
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
	@GetMapping(value = "/wxapp/point/rule", name = "获取积分规则")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		String countryCode = request.getParameter("country_code");
		if (!StringUtils.hasText(countryCode)) {
			countryCode = "zh-CN";
		} else {
			countryCode = countryCode.trim();
		}
		Map<String, Object> full = pointMemberRuleReadService.getPointRule(companyId, countryCode);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("name", full.get("name") == null ? "" : String.valueOf(full.get("name")));
		data.put("rule_desc", full.get("rule_desc") == null ? "" : String.valueOf(full.get("rule_desc")));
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
}
