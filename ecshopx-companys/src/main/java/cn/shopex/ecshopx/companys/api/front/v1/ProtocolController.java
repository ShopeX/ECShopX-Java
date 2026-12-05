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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.service.protocol.ShopProtocolSetService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysProtocolSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysProtocolUpdateTimeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-站点协议", description = "H5 站点协议查询（companys protocol front）")
@RestController("companysFrontV1Protocol")
@RequestMapping("/api/v1/h5app/wxapp/shops")
public class ProtocolController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final ShopProtocolSetService shopProtocolSetService;

	public ProtocolController(ShopProtocolSetService shopProtocolSetService) {
		this.shopProtocolSetService = shopProtocolSetService;
	}

	@Operation(
			summary = "站点协议信息",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。type 可选（空白"
					+ " → 恒 5 键全空串直接返回）；country_code 可选（协议 Redis hash 按语言）。data 恒 5 键全字符串（type/title/content/up"
					+ "date_date/take_effect_date；命中 coalesceString；无该协议全空串）。Redis 缺失 DB 回填缓存为副作用。只读为主，无业务失败分支。",
			operationId = "h5app.wxapp.shops.protocol",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.QUERY,
						description = "协议类型（如 member_register/privacy；空白 → 全空串）", example = "member_register", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（协议按语言存储）", example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=协议恒 5 键（无 → 全空串）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysProtocolSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中协议",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"member_register\",\"title\":\"会员注册协议\",\"content\":\"<p>协议内容</p>\",\"update_date\":\"2026-01-01\",\"take_effect_date\":\"2026-01-01\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "type 空白/无协议（全空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"\",\"title\":\"\",\"content\":\"\",\"update_date\":\"\",\"take_effect_date\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/protocol", name = "站点协议信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requirePositiveH5CompanyId(request);
		String typeParam = type == null ? "" : type;
		LinkedHashMap<String, Object> result = new LinkedHashMap<>(5);
		result.put("type", "");
		result.put("title", "");
		result.put("content", "");
		result.put("update_date", "");
		result.put("take_effect_date", "");
		if (!StringUtils.hasText(typeParam)) {
			return ResponseEntity.ok(ApiResult.ok(result));
		}
		String trimmed = typeParam.trim();
		Map<String, Object> data = shopProtocolSetService.get(companyId, trimmed, countryCode);
		Object rawRow = data.get(trimmed);
		if (rawRow instanceof Map<?, ?> src) {
			result.put("type", coalesceString(src.get("type")));
			result.put("title", coalesceString(src.get("title")));
			result.put("content", coalesceString(src.get("content")));
			result.put("update_date", coalesceString(src.get("update_date")));
			result.put("take_effect_date", coalesceString(src.get("take_effect_date")));
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String coalesceString(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}

	@Operation(
			summary = "协议发布时间",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。country_co"
					+ "de 可选（协议按语言）。data 恒 1 键 update_time：privacy 与 member_register 的 update_time 取最大（均 0 → In"
					+ "teger 0，否则 Long）。只读为主（Redis 缺失 DB 回填），无业务失败分支。",
			operationId = "h5app.wxapp.shops.protocolUpdateTime",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（协议按语言存储）", example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={update_time}（均无 → 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysProtocolUpdateTimeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有发布时间",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"update_time\":1767225600}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "均无（update_time=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"update_time\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/protocolUpdateTime", name = "协议发布时间")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUpdateTime(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requirePositiveH5CompanyId(request);
		long t = shopProtocolSetService.getUpdateTime(companyId, countryCode);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>(1);
		data.put("update_time", t == 0L ? Integer.valueOf(0) : Long.valueOf(t));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

}
