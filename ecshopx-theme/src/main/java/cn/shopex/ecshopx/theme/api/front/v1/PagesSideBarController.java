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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontSideBarInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontSideBarInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.theme.service.PagesSideBarWxappSidebarInfoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-侧边栏", description = "H5/wxapp 页面侧边栏设置查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1PagesSideBar")
@RequestMapping("/api/v1/h5app/wxapp/sidebar")
public class PagesSideBarController {

	private final PagesSideBarWxappSidebarInfoService pagesSideBarWxappSidebarInfoService;

	@Operation(
			summary = "侧边栏设置",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/非数字/≤0 → **真实 401**（固定英文文案）。无 body。"
							+ "**page_type 必填且先于 company 校验**：缺省/空白 → 嵌入 422「validation.required」"
							+ "（**未翻译的 i18n key 字面量**）。类级 badRequest=NONE，本方法不抛 BadRequest，无 400。"
							+ "**regionauth_id 未传时用 long 0；传了则原样字符串参与 SQL 等值比较**（非数字通常无命中）。"
							+ "匹配：company_id + regionauth_id + disabled=false + "
							+ "**pages LIKE %,{page_type},%**（逗号包围的成员匹配，%/_/\\\\ 已转义），LIMIT 1。"
							+ "**成功为标准 ApiResult，data 双形态**：命中 → **9 键对象**；查无 → **空数组 []**。"
							+ "**pages 为 DB 逗号串原值（不拆数组，与后管 getInfo 不同）**；setting 为 JSON 文本原值可 null。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.sidebar.info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_type", required = true,
						description = "页面标识（**必填**；按 ,page_type, 在 pages 逗号串中做成员匹配；缺省 → 嵌入 422）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（**未传 → 0**；传了原样参与 SQL 等值比较，非数字通常查无 → data=[]）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为 9 键配置对象或空数组 []。"
								+ "失败同 200：{data:{message:\"validation.required\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontSideBarInfoSuccessEnvelopeDoc.class,
									ThemeFrontSideBarInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中侧边栏（pages 为逗号串原值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":38,"
															+ "\"regionauth_id\":0,\"name\":\"首页侧边栏\","
															+ "\"pages\":\",index,goods_detail,\",\"disabled\":false,"
															+ "\"setting\":\"{\\\"items\\\":[{\\\"text\\\":\\\"客服\\\","
															+ "\\\"type\\\":\\\"contact\\\"}]}\",\"created\":1764892800,"
															+ "\"updated\":1764892800}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配配置（**空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-page-type",
											summary = "page_type 缺省（嵌入 422，key 字面量）",
											value = "{\"data\":{\"message\":\"validation.required\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 上下文缺失/非数字/≤0 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
	@GetMapping(value = "/info", name = "侧边栏设置")
	public ApiResult<Object> getPagesSideBar(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page_type", required = false) String pageType,
			@RequestParam(name = "regionauth_id", required = false) String regionauthIdParam) {
		if (pageType == null || !StringUtils.hasText(pageType.trim())) {
			throw new ResourceException("validation.required");
		}
		long companyId = parseCompanyIdFromRequest(request);
		Object regionScalar = (regionauthIdParam == null) ? 0L : regionauthIdParam;
		Object data = pagesSideBarWxappSidebarInfoService.getPagesSideBar(companyId, regionScalar, pageType);
		return ApiResult.ok(data);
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
