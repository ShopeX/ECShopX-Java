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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsConstants;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingSuccessEnvelopeDoc;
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
import java.util.Collections;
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
@Tag(name = "H5-请求字段配置", description = "会员资料请求字段配置项（espier config front）")
@RestController("espierFrontV1ConfigRequestFields")
@RequestMapping("/api/v1/h5app")
public class ConfigRequestFieldsController {

	private final ConfigRequestFieldsApplicationService configRequestFieldsApplicationService;

	public ConfigRequestFieldsController(ConfigRequestFieldsApplicationService configRequestFieldsApplicationService) {
		this.configRequestFieldsApplicationService = configRequestFieldsApplicationService;
	}

	@Operation(
			summary = "请求字段配置项",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company_id 三级解析：拦截器 company 属性 → claims.company_id → **query company_id**（均须正 Long；全缺 → UnauthorizedException，类级 unauthorized=true → 真实 401 Dingo 401001）。"
					+ "module_type 缺省 1（会员个人信息；2 团长信息）；LeadingNumberParser 前缀数字宽松解析（非数字 → 0；超 int 界钳制）。distributorId 恒 0。"
					+ "data 恒 1 键 switch_first_auth_force_validation（Integer 0/1；Redis hash 兜底常量默认 0，intVal 归一）——updateConfig 仅写常量白名单键且该常量仅此一键（与 admin 同源 getConfig，复用 EspierRequestFieldSettingSuccessEnvelope）。只读 Redis 无写库。",
			operationId = "h5app.wxapp.espier.config.request.field.setting",
			parameters = {
				@Parameter(name = "module_type", in = ParameterIn.QUERY,
						description = "模块类型（缺省 1 会员个人信息；2 团长信息；前缀数字宽松解析，非数字 → 0）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id 兜底通道（拦截器属性/claims 均无公司时读取；正 Long；三处全缺 → 401）", example = "11", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={switch_first_auth_force_validation:0|1}（恒 1 键）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierRequestFieldSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "缺省关（0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"switch_first_auth_force_validation\":0}}"),
									@ExampleObject(
											name = "success-on",
											summary = "开（1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"switch_first_auth_force_validation\":1}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内三级公司解析全缺 → UnauthorizedException（类级 unauthorized=true）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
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
	@GetMapping(value = "/wxapp/espier/config/request_field_setting", name = "请求字段配置项")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "module_type", required = false) String moduleTypeParam) {
		int moduleType;
		if (moduleTypeParam == null) {
			moduleType = ConfigRequestFieldsConstants.MODULE_TYPE_MEMBER_INFO;
		} else {
			String s = moduleTypeParam.trim();
			long pl = LeadingNumberParser.parseAsLong(s);
			if (pl > Integer.MAX_VALUE) {
				moduleType = Integer.MAX_VALUE;
			} else if (pl < Integer.MIN_VALUE) {
				moduleType = Integer.MIN_VALUE;
			} else {
				moduleType = (int) pl;
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		int companyIdInt = (int) companyId;
		Map<String, Object> data = configRequestFieldsApplicationService.getConfig(companyIdInt, moduleType, 0);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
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
