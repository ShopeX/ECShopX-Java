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
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcLoginPageSettingBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcLoginPageSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcHeaderOrFooterBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcHeaderOrFooterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcTemplateContentBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPcTemplateContentSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.service.PcLoginPageSettingGetService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetDecorationContentService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetHeaderOrFooterService;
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
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-PC模板", description = "PC 站点头尾部、装修内容与登录页设置查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1PcTemplate")
@RequestMapping("/api/v1/h5app/wxapp/pctemplate")
public class PcTemplateController {

	/** PHP open {@code page_type} allow-list: home/header/footer/custom/product_list. */
	private static final Set<String> FRONT_PAGE_TYPES =
			Set.of("home", "header", "footer", "custom", "product_list");

	private final PcTemplateGetHeaderOrFooterService pcTemplateGetHeaderOrFooterService;
	private final PcTemplateGetDecorationContentService pcTemplateGetDecorationContentService;
	private final LangueProperties langueProperties;
	private final PcLoginPageSettingGetService pcLoginPageSettingGetService;

	@Operation(
			summary = "PC头尾部",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。无 body。"
							+ "**company_id 显式传入优先**：空白 → 嵌入 422「缺少company_id」；"
							+ "**非数字 → 直接返回 data=[]（不报错）**；未传则取 claims.company_id"
							+ "（缺失/非数字/<1 → 嵌入 422），无 claims 同样 422。"
							+ "**page_name 必填**（trim 后为空 → 嵌入 422「缺少page_name」）。"
							+ "类级 badRequest=DINGO_422，**参数错误一律 HTTP 200 嵌入 422**。"
							+ "匹配口径：先按请求语言在 outside 语言分表对 name 做 **LIKE %page_name%** 取 ID 集合，"
							+ "命中则按该集合取最小内容 ID 一行；无命中回落主表 **name 精确等于 page_name**；"
							+ "均按内容 ID 升序 LIMIT 1；查无 → **data=[]**。"
							+ "**成功为标准 ApiResult，命中时 data 恒 10 键**（8 列 + 恒追加 name_lang/params_lang，"
							+ "name/params 被请求语言分表非空值覆盖）。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pctemplate.getheaderorfooter",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_name", required = true,
						description = "配置名称（**必填**，如 header/footer；缺省/空白 → 嵌入 422「缺少page_name」）",
						example = "header", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**显式传入优先于 claims**；空白 → 嵌入 422；**非数字 → data=[]**；"
								+ "未传时用 claims.company_id）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定 name 的 LIKE 匹配分表与 name/params 覆盖；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为 10 键配置行或空数组 []。"
								+ "参数失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPcHeaderOrFooterSuccessEnvelopeDoc.class,
									ThemeFrontPcHeaderOrFooterBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中 header 配置（恒 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"theme_pc_template_content_id\":3001,\"company_id\":38,"
															+ "\"theme_pc_template_id\":0,\"name\":\"header\","
															+ "\"params\":\"{\\\"marker\\\":\\\"ECX_SP_WEB_DECORATION_DSL_V1\\\","
															+ "\\\"components\\\":[]}\",\"created\":1764892800,"
															+ "\"updated\":1764892800,\"sort_by\":0,"
															+ "\"name_lang\":{\"zh-CN\":\"header\"},"
															+ "\"params_lang\":{\"zh-CN\":\"{}\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无配置 / 显式非数字 company_id（**空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-page-name",
											summary = "page_name 缺省（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少page_name\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "无 company 上下文（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":422}}")
								})),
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
	@GetMapping(value = "/getHeaderOrFooter", name = "PC头尾部")
	public ApiResult<Object> getHeaderOrFooter(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page_name", required = false) String pageName) {
		CompanyIdResolve companyIdResolve = resolveCompanyIdForGetHeaderOrFooter(request);
		if (companyIdResolve.nonNumericExplicitQuery()) {
			return ApiResult.ok(Collections.emptyList());
		}
		long companyId = companyIdResolve.companyId();
		String trimmedPageName = pageName == null ? "" : pageName.trim();
		if (trimmedPageName.isEmpty()) {
			throw new BadRequestException("缺少page_name");
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Object data = pcTemplateGetHeaderOrFooterService.getHeaderOrFooter(companyId, requestLang, trimmedPageName);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "PC模板内容",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。无 body。"
							+ "**company_id 显式传入优先**（空白/非数字/≤0 → 嵌入 422「缺少company_id」）；"
							+ "未传则取 claims.company_id（缺失/非数字/<1 → 422），无 claims 同样 422。"
							+ "**page_type 缺省 home，白名单 home/header/footer/custom/product_list**，"
							+ "其余 → 嵌入 422「缺少或错误的page_type」；**custom 时 page_id 必填**"
							+ "（空或 \"0\" → 嵌入 422「缺少page_id」）。distributor_id 非数字/负数宽松归 0。"
							+ "类级 badRequest=DINGO_422，参数错误一律 **HTTP 200 嵌入 422**。"
							+ "**模板选择**：显式 theme_pc_template_id 优先（非正整数 → 空态）；"
							+ "否则 custom 用 page_id 当模板 ID；否则按 page_type（**home 映射为 index**）+ status=1 "
							+ "+ distributor_id 匹配未删除模板，按模板 ID 升序取一条。"
							+ "header/footer 走内容表 name 精确匹配。内容行优先取 **params 含 DSL 标记 "
							+ "ECX_SP_WEB_DECORATION_DSL_V1** 的一行，否则取最小内容 ID。"
							+ "**成功为标准 ApiResult，data 恒 3 键 {id,name,config}**："
							+ "**id 命中为字符串、空态为数字 0**；config 为 params 文本经存储 URL 归一后的字符串。"
							+ "**空态 {id:0,name:\"\",config:\"\"}**：模板/内容查无、ID 非正整数、header|footer 查无。"
							+ "**前台 GET 从不写库**（seedIfMissing=false，与后管编辑器不同）。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pctemplate.gettemplatecontent",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_type", required = false,
						description = "页面类型（缺省 home；白名单外 → 嵌入 422；home 在库内按 index 匹配）",
						example = "home",
						schema = @Schema(type = "string", defaultValue = "home",
								allowableValues = {"home", "header", "footer", "custom", "product_list"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "theme_pc_template_id", required = false,
						description = "模板 ID（**优先于 page_type 匹配**；非正整数 → 空态 data）",
						example = "101", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_id", required = false,
						description = "自定义页 ID（**page_type=custom 时必填**，空或 \"0\" → 嵌入 422；作为模板 ID 使用）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（非数字/负数宽松归 0；仅在按 page_type 匹配时参与筛选）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**显式传入优先于 claims**；空白/非数字/≤0 → 嵌入 422）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（内容 name/params 的语言分表覆盖；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 3 键（空态 id=0、name/config 空串）。"
								+ "参数失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPcTemplateContentSuccessEnvelopeDoc.class,
									ThemeFrontPcTemplateContentBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中装修内容（id 为字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":\"3001\","
															+ "\"name\":\"\",\"config\":\"{\\\"marker\\\":"
															+ "\\\"ECX_SP_WEB_DECORATION_DSL_V1\\\",\\\"components\\\":[]}\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "模板/内容查无（**id 为数字 0**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":0,\"name\":\"\",\"config\":\"\"}}"),
									@ExampleObject(
											name = "fail-page-type",
											summary = "page_type 不在白名单（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少或错误的page_type\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page-id",
											summary = "custom 缺 page_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少page_id\",\"status_code\":422}}")
								})),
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
	@GetMapping(value = "/getTemplateContent", name = "PC模板内容")
	public ApiResult<Map<String, Object>> getTemplateContent(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "theme_pc_template_id", required = false) String themePcTemplateId,
			@RequestParam(value = "page_type", required = false) String pageType,
			@RequestParam(value = "page_id", required = false) String pageId,
			@RequestParam(value = "distributor_id", required = false) String distributorId) {
		long companyId = resolveCompanyIdForGetTemplateContent(request);
		String effectivePageType =
				(pageType == null || pageType.isBlank()) ? "home" : pageType.trim();
		if (!FRONT_PAGE_TYPES.contains(effectivePageType)) {
			throw new BadRequestException("缺少或错误的page_type");
		}
		if ("custom".equals(effectivePageType) && isPhpEmptyId(pageId)) {
			throw new BadRequestException("缺少page_id");
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				pcTemplateGetDecorationContentService.getDecorationContent(
						companyId,
						requestLang,
						themePcTemplateId,
						effectivePageType,
						pageId,
						parseDistributorIdOrZero(distributorId),
						false);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "PC登录页设置",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。**无 query、无 body**。"
							+ "**company 只取 claims.company_id，其次 H5_COMPANY_ID 属性**"
							+ "（**本端点不读 query company_id**，与同控制器另两个方法不同）；"
							+ "缺失/空白/非数字/<1 → 嵌入 422「缺少company_id」（类级 badRequest=DINGO_422，HTTP 仍 200）。"
							+ "数据源 **Redis pc_login_page:{company_id}**：键缺失/空串/字面 \"0\"/非法 JSON → 四键空串默认值。"
							+ "**成功为标准 ApiResult，data 恒 4 键 {logo, logo_light, logo_dark, background}**；"
							+ "归一：logo_light/logo_dark 为空回落 logo，logo 为空回落 logo_light，null 一律空串。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.pctemplate.loginpage.setting")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 4 键（未配置时全空串）。"
								+ "参数失败同 200：{data:{message:\"缺少company_id\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPcLoginPageSettingSuccessEnvelopeDoc.class,
									ThemeFrontPcLoginPageSettingBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置登录页",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"logo\":\"https://cdn.example.com/logo.png\","
															+ "\"logo_light\":\"https://cdn.example.com/logo-light.png\","
															+ "\"logo_dark\":\"https://cdn.example.com/logo-dark.png\","
															+ "\"background\":\"https://cdn.example.com/login-bg.jpg\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置 / 键为 \"0\" / 非法 JSON（四键空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"logo\":\"\","
															+ "\"logo_light\":\"\",\"logo_dark\":\"\",\"background\":\"\"}}"),
									@ExampleObject(
											name = "fail-no-company",
											summary = "无 company 上下文（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":422}}")
								})),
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
	@GetMapping(value = "/loginPage/setting", name = "PC登录页设置")
	public ApiResult<Object> getLoginPageSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = resolveCompanyIdForLoginPageSetting(request);
		Map<String, Object> data = pcLoginPageSettingGetService.getLoginPageSetting(companyId);
		if (data != null && data.isEmpty()) {
			return ApiResult.ok(Collections.emptyList());
		}
		return ApiResult.ok(data);
	}

	private static long resolveCompanyIdForLoginPageSetting(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawClaims instanceof Map<?, ?> claims) {
			return parsePositiveCompanyIdFromMemberClaims(claims.get("company_id"));
		}
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (companyAttr != null) {
			return parsePositiveCompanyIdFromMemberClaims(companyAttr);
		}
		throw new BadRequestException("缺少company_id");
	}

	private static long resolveCompanyIdForGetTemplateContent(HttpServletRequest request) {
		if (request.getParameterMap().containsKey("company_id")) {
			String q = request.getParameter("company_id");
			if (q == null || q.isBlank()) {
				throw new BadRequestException("缺少company_id");
			}
			String t = q.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("缺少company_id");
			}
			try {
				long v = Long.parseLong(t);
				if (v <= 0L) {
					throw new BadRequestException("缺少company_id");
				}
				return v;
			} catch (NumberFormatException ex) {
				throw new BadRequestException("缺少company_id");
			}
		}
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawClaims instanceof Map<?, ?> claims) {
			return parsePositiveCompanyIdFromMemberClaims(claims.get("company_id"));
		}
		throw new BadRequestException("缺少company_id");
	}

	private static long parseDistributorIdOrZero(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v < 0L ? 0L : v;
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	/** Matches PHP {@code empty()} for {@code page_id} / custom required_if. */
	private static boolean isPhpEmptyId(String raw) {
		if (raw == null) {
			return true;
		}
		String t = raw.trim();
		return t.isEmpty() || "0".equals(t);
	}

	private static CompanyIdResolve resolveCompanyIdForGetHeaderOrFooter(HttpServletRequest request) {
		if (request.getParameterMap().containsKey("company_id")) {
			String q = request.getParameter("company_id");
			if (q == null || q.isEmpty()) {
				throw new BadRequestException("缺少company_id");
			}
			String t = q.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("缺少company_id");
			}
			try {
				return CompanyIdResolve.ok(Long.parseLong(t));
			} catch (NumberFormatException ex) {
				return CompanyIdResolve.nonNumericQuery();
			}
		}
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawClaims instanceof Map<?, ?> claims) {
			return CompanyIdResolve.ok(parsePositiveCompanyIdFromMemberClaims(claims.get("company_id")));
		}
		throw new BadRequestException("缺少company_id");
	}

	private static final class CompanyIdResolve {
		private final boolean nonNumericExplicitQuery;
		private final long companyId;

		private CompanyIdResolve(boolean nonNumericExplicitQuery, long companyId) {
			this.nonNumericExplicitQuery = nonNumericExplicitQuery;
			this.companyId = companyId;
		}

		static CompanyIdResolve ok(long companyId) {
			return new CompanyIdResolve(false, companyId);
		}

		static CompanyIdResolve nonNumericQuery() {
			return new CompanyIdResolve(true, 0L);
		}

		boolean nonNumericExplicitQuery() {
			return nonNumericExplicitQuery;
		}

		long companyId() {
			return companyId;
		}
	}

	private static long parsePositiveCompanyIdFromMemberClaims(Object attr) {
		if (attr == null) {
			throw new BadRequestException("缺少company_id");
		}
		if (attr instanceof Number n) {
			long v = n.longValue();
			if (v < 1L) {
				throw new BadRequestException("缺少company_id");
			}
			return v;
		}
		if (attr instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("缺少company_id");
			}
			try {
				long v = Long.parseLong(t);
				if (v < 1L) {
					throw new BadRequestException("缺少company_id");
				}
				return v;
			} catch (NumberFormatException ex) {
				throw new BadRequestException("缺少company_id");
			}
		}
		try {
			long v = Long.parseLong(String.valueOf(attr).trim());
			if (v < 1L) {
				throw new BadRequestException("缺少company_id");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("缺少company_id");
		}
	}

}
