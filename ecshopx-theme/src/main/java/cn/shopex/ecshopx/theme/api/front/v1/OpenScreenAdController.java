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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontOpenScreenAdSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.theme.service.OpenScreenAdWxappGetInfoService;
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

import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-开屏广告", description = "H5/wxapp 开屏广告配置查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1OpenScreenAd")
@RequestMapping("/api/v1/h5app/wxapp")
public class OpenScreenAdController {

	private final OpenScreenAdWxappGetInfoService openScreenAdWxappGetInfoService;

	@Operation(
			summary = "开屏广告",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问，不校验会员 JWT，也不校验禁用）。"
							+ "但**必须有 company 上下文**：H5_COMPANY_ID 属性缺失/空白/非数字/≤0 → "
							+ "UnauthorizedException「无权访问该API,非法访问！」→ **真实 401 固定英文文案**（原文案不出现）。"
							+ "**无 query、无 path、无 body**。"
							+ "命中规则：company_id 匹配 + is_enable=1 + start_time ≤ now ≤ end_time，**按 id 倒序取最新一条**。"
							+ "**成功为标准 ApiResult，data 双形态**：命中 → **15 键对象**；无有效配置 → **空数组 []**（仍成功）。"
							+ "**ad_url 由 DB JSON 文本解码为任意 JSON 值；空白/null/非法 JSON → null**"
							+ "（与后管端点「空白保留原文」的行为不同）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.openscreenad")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。标准 ApiResult：data 为 15 键开屏广告配置对象，或空数组 []（无有效配置）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeFrontOpenScreenAdSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中启用中的开屏广告",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":6,\"company_id\":38,"
															+ "\"ad_material\":\"https://cdn.example.com/ad/splash.jpg\","
															+ "\"is_enable\":1,\"show_time\":\"first\",\"position\":\"0\","
															+ "\"is_jump\":1,\"material_type\":1,\"waiting_time\":3,"
															+ "\"ad_url\":{\"type\":\"goods\",\"id\":3001},\"app\":\"0\","
															+ "\"start_time\":0,\"end_time\":2147483647,"
															+ "\"created\":1764892800,\"updated\":1764892800}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无启用/不在展示窗口内（**空数组而非 {}**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-ad-url-null",
											summary = "ad_url 空白或非法 JSON → null",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":6,\"company_id\":38,"
															+ "\"ad_material\":\"https://cdn.example.com/ad/splash.jpg\","
															+ "\"is_enable\":1,\"show_time\":\"always\",\"position\":\"0\","
															+ "\"is_jump\":0,\"material_type\":1,\"waiting_time\":0,"
															+ "\"ad_url\":null,\"app\":\"0\",\"start_time\":0,"
															+ "\"end_time\":2147483647,\"created\":1764892800,"
															+ "\"updated\":1764892800}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 上下文缺失/非数字/≤0 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**与会员登录无关**（@FrontNoAuth）。",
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
	@GetMapping(value = "/openscreenad", name = "开屏广告")
	public ApiResult<Object> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		Object payload = openScreenAdWxappGetInfoService.getInfo(companyId);
		return ApiResult.ok(payload);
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
