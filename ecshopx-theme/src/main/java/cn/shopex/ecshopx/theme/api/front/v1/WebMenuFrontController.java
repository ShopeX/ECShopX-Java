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
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontWebMenuTreeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontWebMenuTreeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.service.WebMenuFrontReadService;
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
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-Web导航菜单", description = "H5/PC 站点的 Web 导航菜单树查询（免会员登录，需 company 上下文）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1WebMenu")
@RequestMapping("/api/v1/h5app")
public class WebMenuFrontController {

	private final WebMenuFrontReadService webMenuFrontReadService;

	@Operation(
			summary = "Web导航菜单树",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（不校验会员 JWT，也不校验禁用）。"
							+ "但**必须有 company 上下文**：H5_COMPANY_ID 请求属性缺失/空白/非数字/≤0 → "
							+ "UnauthorizedException「缺少 company 上下文」，类级 unauthorized=true 且未开启 passMessage → "
							+ "**真实 401 固定英文文案**（原文案不出现在响应中）。无 body、无 query。"
							+ "**path key 为菜单标识符**（原样匹配，不做数字化）；按 (company_id, key, status=1) 查菜单，"
							+ "查无 → **嵌入 422「菜单不存在」**（硬编码中文）。"
							+ "**成功为标准 ApiResult，data 恒 4 键 {id,name,key,items}**；"
							+ "items 为顶层节点数组，**节点恒 8 键**（比后管少 parent_id/status），children 递归同构、叶子为 []。"
							+ "菜单项仅取 status=1，按 parent_id → sort → id 升序；"
							+ "**parent_id 为 null/0 → 根；父不在本菜单 ID 集内的孤儿节点被丢弃**；"
							+ "link_extra 为 DB JSON 解码的对象/数组（空白/非法/标量 → []）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.web.menus.bykey",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "key", required = true,
						description = "菜单标识符（web_menu.key，原样精确匹配；查无启用菜单 → 嵌入 422「菜单不存在」）",
						example = "header", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 4 键（items 节点 8 键，children 递归）。"
								+ "失败同 200：{data:{message:\"菜单不存在\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontWebMenuTreeSuccessEnvelopeDoc.class,
									ThemeFrontWebMenuTreeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两级导航（叶子 children 为 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":7,\"name\":\"顶部导航\","
															+ "\"key\":\"header\",\"items\":[{\"id\":101,\"name\":\"首页\","
															+ "\"image_url\":\"https://example.com/menu/home.png\","
															+ "\"link_type\":\"url\",\"link_value\":\"/index\",\"link_extra\":{},"
															+ "\"sort\":0,\"children\":[{\"id\":102,\"name\":\"新品\","
															+ "\"image_url\":null,\"link_type\":\"url\",\"link_value\":\"/new\","
															+ "\"link_extra\":[],\"sort\":1,\"children\":[]}]}]}}"),
									@ExampleObject(
											name = "success-empty-items",
											summary = "菜单存在但无启用菜单项",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":7,\"name\":\"顶部导航\","
															+ "\"key\":\"header\",\"items\":[]}}"),
									@ExampleObject(
											name = "fail-menu-not-found",
											summary = "key 查无启用菜单（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：缺少 company 上下文（H5_COMPANY_ID 属性缺失/非数字/≤0）→ "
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
	@GetMapping(value = "/web/menus/{key}", name = "Web导航菜单树")
	public ApiResult<Map<String, Object>> byKey(
			@Parameter(hidden = true) HttpServletRequest request, @PathVariable("key") String key) {
		long companyId = parseCompanyId(request);
		return ApiResult.ok(webMenuFrontReadService.byKey(companyId, key));
	}

	@Operation(
			summary = "根据ID获取Web导航菜单树",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（不校验会员 JWT，也不校验禁用）。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/空白/非数字/≤0 → **真实 401**（固定英文文案）。"
							+ "无 query、无 body。"
							+ "**path id 宽松解析**：空白/非数字 → 0（不报 400），随后按 (id, company_id, status=1) 查无 → "
							+ "**嵌入 422「菜单不存在」**（与 byKey 同一文案）。"
							+ "**成功为标准 ApiResult，data 恒 4 键 {id,name,key,items}**；"
							+ "items 为顶层节点数组，**节点恒 8 键**，children 递归同构、叶子 []。"
							+ "菜单项仅取 status=1，按 parent_id → sort → id 升序；"
							+ "**父不在本菜单 ID 集内的孤儿节点被丢弃**；link_extra 为 DB JSON 解码值（空白/非法/标量 → []）。"
							+ "**与 byKey 的唯一差异是定位方式**（主键 + 公司 + 启用 vs 标识符 + 公司 + 启用），响应结构完全一致。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.web.menus.byid",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "id", required = true,
						description = "菜单 ID（web_menu.id；**空白/非数字宽松归 0** → 查无 → 嵌入 422「菜单不存在」）",
						example = "7", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 4 键（items 节点 8 键，children 递归）。"
								+ "失败同 200：{data:{message:\"菜单不存在\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontWebMenuTreeSuccessEnvelopeDoc.class,
									ThemeFrontWebMenuTreeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "按 ID 命中菜单（结构与 byKey 一致）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":7,\"name\":\"顶部导航\","
															+ "\"key\":\"header\",\"items\":[{\"id\":101,\"name\":\"首页\","
															+ "\"image_url\":\"https://example.com/menu/home.png\","
															+ "\"link_type\":\"url\",\"link_value\":\"/index\",\"link_extra\":{},"
															+ "\"sort\":0,\"children\":[]}]}}"),
									@ExampleObject(
											name = "success-empty-items",
											summary = "菜单存在但无启用菜单项",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":7,\"name\":\"顶部导航\","
															+ "\"key\":\"header\",\"items\":[]}}"),
									@ExampleObject(
											name = "fail-menu-not-found",
											summary = "id 非数字/0/查无/非本公司/未启用（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：缺少 company 上下文 → "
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
	@GetMapping(value = "/wxapp/web/menus/id/{id}", name = "根据ID获取Web导航菜单树")
	public ApiResult<Map<String, Object>> byId(
			@Parameter(hidden = true) HttpServletRequest request, @PathVariable("id") String id) {
		long companyId = parseCompanyId(request);
		return ApiResult.ok(webMenuFrontReadService.byId(companyId, parsePathId(id)));
	}

	private static long parseCompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new UnauthorizedException("缺少 company 上下文");
			}
		} else {
			throw new UnauthorizedException("缺少 company 上下文");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("缺少 company 上下文");
		}
		return companyId;
	}

	private static long parsePathId(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 0L;
		}
		try {
			return Long.parseLong(raw.trim());
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}
}
