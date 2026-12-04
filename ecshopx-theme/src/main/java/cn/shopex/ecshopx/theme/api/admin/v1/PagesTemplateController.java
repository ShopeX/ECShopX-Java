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

package cn.shopex.ecshopx.theme.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesTemplateAddRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesTemplateCopyRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesTemplateModifyStatusRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesTemplateSyncRequest;
import cn.shopex.ecshopx.theme.service.PagesTemplateAddService;
import cn.shopex.ecshopx.theme.service.PagesTemplateCopyService;
import cn.shopex.ecshopx.theme.service.PagesTemplateDeleteService;
import cn.shopex.ecshopx.theme.service.PagesTemplateDetailService;
import cn.shopex.ecshopx.theme.service.PagesTemplateEditService;
import cn.shopex.ecshopx.theme.service.PagesTemplateListService;
import cn.shopex.ecshopx.theme.service.PagesTemplateModifyStatusService;
import cn.shopex.ecshopx.theme.service.PagesTemplateSyncService;
import cn.shopex.ecshopx.theme.service.PagesTemplateWidgetItemsService;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateListQuery;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateWidgetItemsQuery;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateAddBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateCopyBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateCopySuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateCopyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateCopyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateEditBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateEditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateEditBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateEditActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateModifyStatusBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateModifyStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateModifyStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateModifyStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSyncBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSyncBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSyncActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateWidgetItemsBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateWidgetItemsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateWidgetItemsActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-页面模板", description = "页面模板增删改查/复制/组件商品（theme pagestemplate）")
@RestController("themeAdminV1PagesTemplate")
@RequestMapping("/api/v1/pagestemplate")
public class PagesTemplateController {

	private final PagesTemplateAddService pagesTemplateAddService;

	private final PagesTemplateCopyService pagesTemplateCopyService;

	private final PagesTemplateDeleteService pagesTemplateDeleteService;

	private final PagesTemplateDetailService pagesTemplateDetailService;

	private final PagesTemplateListService pagesTemplateListService;

	private final ObjectMapper objectMapper;

	private final PagesTemplateEditService pagesTemplateEditService;

	private final PagesTemplateModifyStatusService pagesTemplateModifyStatusService;

	private final PagesTemplateSyncService pagesTemplateSyncService;

	private final LangueProperties langueProperties;

	private final PagesTemplateWidgetItemsService pagesTemplateWidgetItemsService;

	@Operation(
			summary = "模板列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**distributor_id typed Integer（非整数 → 真实 400「参数类型错误: distributor_id」）**；缺省/负数 → 0，且 ≤0 时回"
					+ "退 JWT distributor_id（>0 才用）；**dist>0 且 weapp_pages=index → 自动 distributor_index**。weapp_"
					+ "pages 缺省 index；page 缺省 1（非整数/<1 → 422「page 无效」）；pageSize 缺省 50（非整数 → 422「pageSize 无效」；**"
					+ "≤0 回退 50**）。**regionauth_id 键存在即等值过滤**（空白 → 0；BigDecimal 整值解析，非法 → 422「regionauth_id 无效」"
					+ "）。header country-code 决定译文语言（缺省 zh-CN）。查询限当前公司+distributor_id+weapp_pages+未删除，created_at"
					+ " 倒序。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}；行恒 20 键（16 基础 + *_lan"
					+ "g 三键 + regionauth_name；template_content 字符串 {} 归一 \"[]\"）。@Activated(pagestemplate.lists"
					+ ") 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pagestemplate.lists",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（typed Integer；非整数 → 真实 400；缺省/负数 → 0 并回退 JWT distributor_id；>0 且 index → distributor_index）",
						example = "0", schema = @Schema(type = "integer")),
				@Parameter(name = "weapp_pages", in = ParameterIn.QUERY,
						description = "小程序页面标识（缺省 index；店铺场景 index 自动转 distributor_index）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非整数/<1 → 422「page 无效」）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 50；非整数 → 422「pageSize 无效」；≤0 回退 50）", example = "50",
						schema = @Schema(type = "string", defaultValue = "50")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域授权ID（**键存在即等值过滤**；空白 → 0；整值数字解析，非法 → 422「regionauth_id 无效」）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country-code", in = ParameterIn.HEADER,
						description = "译文语言（缺省 zh-CN；trim）", example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 20 键）。"
								+ "参数/业务失败：data.status_code=422（page 无效 / pageSize 无效 / regionauth_id 无效 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateListSuccessEnvelopeDoc.class,
													ThemePagesTemplateListBizFailEnvelopeDoc.class,
													ThemePagesTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（20 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"pages_templat"
													+ "e_id\":101,\"company_id\":1,\"regionauth_id\":0,\"distributor_id\":0,\"template_name\":"
													+ "\"default\",\"template_title\":\"默认首页模板\",\"template_pic\":\"https://cdn.example.com/tpl"
													+ "/1.png\",\"template_type\":0,\"element_edit_status\":2,\"status\":1,\"timer_status\":2,"
													+ "\"timer_time\":null,\"template_status_modify_time\":1764892800,\"weapp_pages\":\"index\""
													+ ",\"template_content\":\"[]\",\"lang\":null,\"template_name_lang\":{\"zh-CN\":\"default\""
													+ "},\"template_title_lang\":{\"zh-CN\":\"默认首页模板\"},\"template_content_lang\":{\"zh-CN\":\""
													+ "[]\"},\"regionauth_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无模板",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"page 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.lists】\",\"status_code\":500,\"code\":400"
													+ "500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（typed Integer 绑定失败）：{code:400,msg:\"参数类型错误: distributor_id\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "pagestemplate.lists")
	@GetMapping(value = "/lists", name = "模板列表")
	public ApiResult<Map<String, Object>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) Integer distributorId,
			@Parameter(hidden = true) @RequestParam(value = "weapp_pages", required = false, defaultValue = "index") String weappPages,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageStr,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeStr) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String locale = request.getHeader("country-code");
		if (!StringUtils.hasText(locale)) {
			locale = "zh-CN";
		} else {
			locale = locale.trim();
		}

		int dist = distributorId == null ? 0 : distributorId;
		if (dist < 0) {
			dist = 0;
		}
		if (dist <= 0) {
			Object jwtDist = jwt.get("distributor_id");
			if (jwtDist instanceof Number n) {
				int parsed = n.intValue();
				if (parsed > 0) {
					dist = parsed;
				}
			} else if (jwtDist != null) {
				try {
					int parsed = Integer.parseInt(String.valueOf(jwtDist).trim());
					if (parsed > 0) {
						dist = parsed;
					}
				} catch (NumberFormatException ignored) {
					// keep dist as 0
				}
			}
		}
		String we = weappPages == null ? "" : weappPages.trim();
		if (!StringUtils.hasText(we)) {
			we = "index";
		}
		if (dist > 0 && "index".equals(we)) {
			we = "distributor_index";
		}

		boolean regionauthPresent = request.getParameterMap().containsKey("regionauth_id");
		Long regionauthId = null;
		if (regionauthPresent) {
			String ridRaw = request.getParameter("regionauth_id");
			regionauthId = parseRegionauthIdQueryParam(ridRaw);
		}

		int page = parseListPage(pageStr);
		int pageSize = parseListPageSize(pageSizeStr);

		PagesTemplateListQuery query =
				new PagesTemplateListQuery(
						companyId,
						dist,
						we,
						regionauthPresent,
						regionauthPresent ? regionauthId : null,
						page,
						pageSize);
		return ApiResult.ok(pagesTemplateListService.lists(query, locale));
	}

	@Operation(
			summary = "新增模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（6 键，未知键忽略）**：template_title trim 必填（422「缺少模板名称」）；template_name t"
					+ "rim 必填（422「缺少模板展示类型」——**文案与键名义互换，实现如此**）；weapp_pages 缺省 index（**distributor_id>0 且 index"
					+ " → 自动 distributor_index**）；template_type=店铺 2/平台 0。副作用（@Transactional）：公司无 template_set "
					+ "时 INSERT（index_type=1）；INSERT pages_template（**公司首个未删除模板自动 status=1+启用时间**，否则默认 status=2"
					+ "；影响非 1 → 422「未查询到更新数据」）。成功为标准 ApiResult {code:200,msg:success,data}（新增行恒 16 键）。POST 触发 @"
					+ "ShopLog。@Activated(pagestemplate.add) 失败 → HTTP 200 + data.status_code=500 + data.code（4"
					+ "00500/400002/42014）。",
			operationId = "pagestemplate.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "新增平台首页模板",
													value =
													"{\"template_name\":\"default\",\"template_title\":\"默认首页模板\",\"template_pic\":\"https://"
													+ "cdn.example.com/tpl/1.png\",\"weapp_pages\":\"index\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 16 键新增行。"
								+ "业务/参数失败：data.status_code=422（缺少模板名称 / 缺少模板展示类型 / company_id 无效 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateAddSuccessEnvelopeDoc.class,
													ThemePagesTemplateAddBizFailEnvelopeDoc.class,
													ThemePagesTemplateAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（首个模板 status=1）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pages_template_id\":101,\"company_id\":1,"
													+ "\"regionauth_id\":0,\"distributor_id\":0,\"template_name\":\"default\",\"template_title"
													+ "\":\"默认首页模板\",\"template_pic\":\"https://cdn.example.com/tpl/1.png\",\"template_type\":0"
													+ ",\"element_edit_status\":2,\"status\":1,\"timer_status\":2,\"timer_time\":null,\"templat"
													+ "e_status_modify_time\":1764892800,\"weapp_pages\":\"index\",\"template_content\":null,\""
													+ "lang\":null}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "template_title 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少模板名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "template_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少模板展示类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.add】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.add")
	@PostMapping(value = "/add", name = "新增模板")
	public ApiResult<Map<String, Object>> add(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PagesTemplateAddRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pagesTemplateAddService.add(companyId, body));
	}

	@Operation(
			summary = "编辑模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) JsonNode，双分支**：① **元信息分支**（含 template_title/template_pic"
					+ "/regionauth_id 任一键且值非布尔 false）→ UPDATE 三字段（**未提供键置空串/0，非保留原值**；regionauth_id 非法 → 422）；②"
					+ " **装修分支**：pages_template_id 宽松解析（非法 → null 匹配 IS NULL 行）；template_name 文本必填（缺省 yykweisho"
					+ "p）；template_content 非空对象须含 content 数组（结构错误各 422）；挂件 id>0 更新（不匹配 → 422「挂件 id 与模板不匹配」）/否则新"
					+ "建回写 params.id；**未出现旧挂件删除**；meber_tags 递归校验（422「标签不存在或不可用」）；element_edit_status 须整数。副作用（@"
					+ "Transactional）：weapp_setting 差量同步（PHP 序列化+默认语言译文）+ UPDATE template_content/element_edit_"
					+ "status；0 行 → 422「未查询到更新数据」。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}。PUT"
					+ " 触发 @ShopLog。@Activated(pagestemplate.edit) 失败 → HTTP 200 + data.status_code=500 + data."
					+ "code（400500/400002/42014）。",
			operationId = "pagestemplate.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateEditBodyDoc.class),
											examples =
													@ExampleObject(
															name = "edit-body",
															summary = "装修分支：更新挂件并设编辑状态",
													value =
													"{\"pages_template_id\":101,\"template_name\":\"default\",\"template_content\":{\"content"
													+ "\":[{\"id\":5001,\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},\"meber_tags\":["
													+ "3]}]},\"element_edit_status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（双分支相同）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 ThemePagesTemplateEditBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateEditSuccessEnvelopeDoc.class,
													ThemePagesTemplateEditBizFailEnvelopeDoc.class,
													ThemePagesTemplateEditActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-match",
											summary = "挂件与模板不匹配（嵌入 422）",
											value = "{\"data\":{\"message\":\"挂件 id 与模板不匹配\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-struct",
											summary = "content 结构错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"template_content 结构错误：缺少 content 数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.edit】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）/ID 超 int 未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.edit")
	@PutMapping(value = "/edit", name = "编辑模板")
	public ApiResult<Map<String, Object>> edit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		JsonNode effective = body == null ? objectMapper.createObjectNode() : body;
		return ApiResult.ok(pagesTemplateEditService.handleEdit(companyId, effective));
	}

	@Operation(
			summary = "模板详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**pages_template_id 为 typed Long（非整数 → 真实 400「参数类型错误: pages_template_id」）**；缺失/模板不存在/已删除"
					+ "/跨公司 → **200 成功 data=[]**。version 缺省 v1.0.2（装修组件版本过滤）；**header country-code 决定译文语言（缺省 zh"
					+ "-CN）**。详情行恒 19 键：16 基础键中 **template_content 替换为对象 {list（组件行恒 6 键，params 动态装修配置+固定 user_i"
					+ "d/distributor_id/e_activity_id，goodsScroll/goodsGrid/goodsGridTab/contentpart/shop/store"
					+ " 组件富化）,config（含 name+base 的 params 深拷贝数组）}**；语言覆盖 template_name/template_title 并恒追加 *_la"
					+ "ng 三键（单键 {语言:文本}）。组件 params 解码非 Map → 422「装修配置格式无效」。只读，无写副作用。@Activated(pagestemplate.de"
					+ "tail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pagestemplate.detail",
			parameters = {
				@Parameter(name = "pages_template_id", in = ParameterIn.QUERY,
						description = "模板ID（typed Long；非整数 → 真实 400；缺失/不存在/已删除 → 200 data=[]）",
						example = "101", schema = @Schema(type = "integer", format = "int64")),
				@Parameter(name = "version", in = ParameterIn.QUERY,
						description = "装修组件版本（缺省 v1.0.2）", example = "v1.0.2",
						schema = @Schema(type = "string", defaultValue = "v1.0.2")),
				@Parameter(name = "country-code", in = ParameterIn.HEADER,
						description = "译文语言（缺省 zh-CN；trim）", example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=详情行（恒 19 键）或 []（ID 缺失/不存在）。"
								+ "业务失败：data.status_code=422（company_id 无效 / 装修配置格式无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateDetailSuccessEnvelopeDoc.class,
													ThemePagesTemplateDetailBizFailEnvelopeDoc.class,
													ThemePagesTemplateDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（19 键，template_content 对象）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pages_template_id\":101,\"company_id\":1,"
													+ "\"regionauth_id\":0,\"distributor_id\":0,\"template_name\":\"default\",\"template_title"
													+ "\":\"默认首页模板\",\"template_pic\":\"https://cdn.example.com/tpl/1.png\",\"template_type\":0"
													+ ",\"element_edit_status\":2,\"status\":1,\"timer_status\":2,\"timer_time\":null,\"templat"
													+ "e_status_modify_time\":1764892800,\"weapp_pages\":\"index\",\"template_content\":{\"list"
													+ "\":[{\"id\":5001,\"template_name\":\"default\",\"company_id\":1,\"name\":\"goodsScroll\""
													+ ",\"page_name\":\"index\",\"params\":{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品"
													+ "\"},\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,\"more\":false,\"data\":[]}}]"
													+ ",\"config\":[{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},\"user_id\":0,\"dis"
													+ "tributor_id\":0,\"e_activity_id\":0,\"more\":false,\"data\":[]}]},\"lang\":null,\"templa"
													+ "te_name_lang\":{\"zh-CN\":\"default\"},\"template_title_lang\":{\"zh-CN\":\"默认首页模板\"},\""
													+ "template_content_lang\":{\"zh-CN\":null}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "ID 缺失/不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-format",
											summary = "装修配置格式无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"装修配置格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.detail】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（typed Long 绑定失败）：{code:400,msg:\"参数类型错误: pages_template_id\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: pages_template_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/富化查询异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.detail")
	@GetMapping(value = "/detail", name = "模板详情")
	public ApiResult<Object> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "pages_template_id", required = false) Long pagesTemplateId,
			@Parameter(hidden = true) @RequestParam(value = "version", required = false, defaultValue = "v1.0.2") String version) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String locale = request.getHeader("country-code");
		if (!StringUtils.hasText(locale)) {
			locale = "zh-CN";
		} else {
			locale = locale.trim();
		}
		return ApiResult.ok(pagesTemplateDetailService.detail(companyId, pagesTemplateId, version, locale));
	}

	@Operation(
			summary = "模板组件商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**全部 query 经 request.getParameter 读取（不在签名）**：data_type 分支 main_category/category/sales/i"
					+ "tems/distributor/items_group/seckill/group/price/pointsmall_items（未知或非 sales 且 data_valu"
					+ "e 空/0 → 空结果）；data_value 支持逗号串/重复参数/data_value[]/data_value[n]；num 缺省 10（≤0 回退 10，非整数 422"
					+ "）；page 缺省 1（非法 422）；pageSize 键存在才覆盖 num（非法 422；**goods 路径上限 50 截断**）；distributor_id/regi"
					+ "onauth_id/sort_gte/e_activity_id 各有校验（见参数说明）。header country-code 决定商品译文（缺省 zh-CN）。固定查询条件"
					+ "：onsale+approved+normal+非赠品+默认 SKU；seckill 校验活动窗口；pointsmall 走积分商城行+goods_store 汇总。**成功直"
					+ "接返回 {data,filter,goodsSort}（无 code/msg 包装）**：data 复用 goods 标准行（GoodsItemsListRowDoc 全量键+"
					+ "驼峰镜像）+多语言/type_labels/药品/店铺/促销/企业购活动价富化（seckill 行另加 activity_start_time/activity_end_tim"
					+ "e）；filter 按分支回显（sales/空 → []）；goodsSort sales=1 其余 null。只读。@Activated(pagestemplate.widg"
					+ "et.items) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @Shop"
					+ "Log。",
			operationId = "pagestemplate.widget.items",
			parameters = {
				@Parameter(name = "data_type", in = ParameterIn.QUERY,
						description = "数据来源类型（main_category/category/sales/items/distributor/items_group/seckill/group/price/pointsmall_items；未知 → 空结果）",
						example = "items", schema = @Schema(type = "string")),
				@Parameter(name = "data_value", in = ParameterIn.QUERY,
						description = "来源值（逗号串/重复参数；非 sales 且空/0 → 空结果；distributor 分支须严格整数否则 422「data_value 无效」）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(name = "data_value[]", in = ParameterIn.QUERY,
						description = "同 data_value（数组后缀形态；另支持 data_value[n] 下标形态）",
						example = "3002", schema = @Schema(type = "string")),
				@Parameter(name = "num", in = ParameterIn.QUERY,
						description = "条数（缺省 10；≤0 回退 10；非整数 → 422「num 无效」；goods 路径上限 50）",
						example = "10", schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非整数/<1 → 422「page 无效」）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数覆盖（键存在才生效；非整数/≤0 → 422「pageSize 无效」；空白忽略）",
						example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（>0 生效；非整数 → 422「distributor_id 无效」）", example = "12",
						schema = @Schema(type = "string")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域授权ID（键存在即参与店铺解析；空白 → 0；非整值数字 → 422「regionauth_id 无效」）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "sort_gte", in = ParameterIn.QUERY,
						description = "排序下限（键存在须整数，否则 422「sort_gte 无效」；生效为 sort|gte 过滤）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "e_activity_id", in = ParameterIn.QUERY,
						description = "企业购活动ID（>0 时叠加活动价覆盖并参与店铺解析；非法容错 0）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country-code", in = ParameterIn.HEADER,
						description = "商品译文语言（缺省 zh-CN；trim）", example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data,filter,goodsSort}（无 code/msg 包装）**；data 行复用 goods 标准行 schema。"
								+ "参数失败：data.status_code=422（文案清单见 ThemePagesTemplateWidgetItemsBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateWidgetItemsBodyDoc.class,
													ThemePagesTemplateWidgetItemsBizFailEnvelopeDoc.class,
													ThemePagesTemplateWidgetItemsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "空结果（data_type 未知/来源值空；商品行样例见 GoodsItemsListRow schema）",
													value =
													"{\"data\":[],\"filter\":[],\"goodsSort\":null}"),
									@ExampleObject(
											name = "fail-num",
											summary = "num 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"num 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.widget.items】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/富化查询异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.widget.items")
	@GetMapping(value = "/widget/items", name = "模板组件商品")
	public ResponseEntity<Map<String, Object>> getWidgetItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String locale = request.getHeader("country-code");
		if (!StringUtils.hasText(locale)) {
			locale = "zh-CN";
		} else {
			locale = locale.trim();
		}
		PagesTemplateWidgetItemsQuery q = PagesTemplateWidgetItemsQuery.fromHttpServletRequest(request);
		return ResponseEntity.ok(pagesTemplateWidgetItemsService.getWidgetItems(companyId, locale, q, null));
	}

	@Operation(
			summary = "复制模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（仅 pages_template_id）**：宽松解析（整数/整值浮点/数字字符串；小数/非法 → null）；null/源不存"
					+ "在/已删除/跨公司 → 422「复制失败，无效的模板信息」。**header country-code 决定装修配置译文语言（缺省 zh-CN）**。副作用（@Transact"
					+ "ional）：INSERT 新模板（**标题=源标题+\"-复制\"**，status 默认 2 未启用）；按源模板复制 weapp_setting 装修配置（template"
					+ "_name+index+v1.0.2+源ID；语言译文优先；PHP 序列化编解码；插入后回写 params.id=新行ID；非 Map → 422「装修配置格式无效」）。成功为"
					+ "标准 ApiResult {code:200,msg:success,data}（新模板行恒 16 键）。POST 触发 @ShopLog。@Activated(pageste"
					+ "mplate.copy) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pagestemplate.copy",
			parameters = {
				@Parameter(name = "country-code", in = ParameterIn.HEADER,
						description = "装修配置译文语言（缺省 zh-CN；trim 后作为语言标签）",
						example = "zh-CN", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateCopyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "copy-body",
															summary = "复制模板 101",
													value =
													"{\"pages_template_id\":101}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 16 键新模板行（标题带 -复制）。"
								+ "业务失败：data.status_code=422（复制失败，无效的模板信息 / 装修配置格式无效 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateCopySuccessEnvelopeDoc.class,
													ThemePagesTemplateCopyBizFailEnvelopeDoc.class,
													ThemePagesTemplateCopyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "复制成功（status=2 未启用）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pages_template_id\":102,\"company_id\":1,"
													+ "\"regionauth_id\":0,\"distributor_id\":0,\"template_name\":\"default\",\"template_title"
													+ "\":\"默认首页模板-复制\",\"template_pic\":\"https://cdn.example.com/tpl/1.png\",\"template_type"
													+ "\":0,\"element_edit_status\":2,\"status\":2,\"timer_status\":2,\"timer_time\":null,\"tem"
													+ "plate_status_modify_time\":null,\"weapp_pages\":\"index\",\"template_content\":null,\"la"
													+ "ng\":null}}"),
									@ExampleObject(
											name = "fail-source",
											summary = "源模板无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"复制失败，无效的模板信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.copy】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）/源ID超 int（Math.toIntExact）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.copy")
	@PostMapping(value = "/copy", name = "复制模板")
	public ApiResult<Map<String, Object>> copy(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PagesTemplateCopyRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Long pagesTemplateId = body.getPagesTemplateId();
		String locale = request.getHeader("country-code");
		if (!StringUtils.hasText(locale)) {
			locale = "zh-CN";
		} else {
			locale = locale.trim();
		}
		return ApiResult.ok(pagesTemplateCopyService.copy(companyId, pagesTemplateId, locale));
	}

	@Operation(
			summary = "废弃模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "路径 pages_template_id 严格 Long>0（空白/非整数/≤0 → 422「pages_template_id 无效」）。模板须属当前公司且未删除（否则 42"
					+ "2「未查询到更新数据」）；**启用中（status=1）不可删**（422「当前模板为启用状态，无法删除」）。副作用：**软删除** deleted_at=当日零点（Asia/"
					+ "Shanghai）；成功后删除组件商品分组数据（groupKey=widget-{id}，goods 模块）；**方法无 @Transactional**。成功为标准 ApiR"
					+ "esult {code:200,msg:success,data:{status:true}}。DELETE 触发 @ShopLog。@Activated(pagestempl"
					+ "ate.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pagestemplate.delete",
			parameters = {
				@Parameter(name = "pages_template_id", in = ParameterIn.PATH, required = true,
						description = "模板ID（严格整数>0；违规 → 422「pages_template_id 无效」；须属当前公司且未删除、非启用中）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "业务/参数失败：data.status_code=422（pages_template_id 无效 / 未查询到更新数据 / 当前模板为启用状态，无法删除 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateDeleteSuccessEnvelopeDoc.class,
													ThemePagesTemplateDeleteBizFailEnvelopeDoc.class,
													ThemePagesTemplateDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "废弃成功（软删除）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-active",
											summary = "启用中不可删（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前模板为启用状态，无法删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "ID 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"pages_template_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.delete】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/分组数据删除异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.delete")
	@DeleteMapping(value = "/del/{pages_template_id}", name = "废弃模板")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("pages_template_id") String pagesTemplateIdRaw) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String trimmed = pagesTemplateIdRaw == null ? "" : pagesTemplateIdRaw.trim();
		if (!StringUtils.hasText(trimmed)) {
			throw new BadRequestException("pages_template_id 无效");
		}
		long pagesTemplateId;
		try {
			pagesTemplateId = Long.parseLong(trimmed);
			if (pagesTemplateId <= 0) {
				throw new BadRequestException("pages_template_id 无效");
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException("pages_template_id 无效");
		}
		pagesTemplateDeleteService.delete(companyId, pagesTemplateId);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "模板状态变更",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（4 键）**：status/timer_status 至少一个非 0（否则 422「无效的状态变更操作」；**值 0 的键不更新"
					+ "**）；pages_template_id 必填>0 且属当前公司未删除（422「无效的模板」）。**status=1 启用互斥**：同组（regionauth+distrib"
					+ "utor+weapp_pages）其他启用模板批量置 2，记启用时间；**status=2 停用**：平台模板（distributor=0）且组内启用数≤1 → 422「至少开"
					+ "启一套模版」；**timer_status=1 定时**：timer_time 必填（422「定时启用缺少必要参数」）；当前已启用 → 422；组内已有定时 → 422「已有启"
					+ "用的定时模版」。timer_time 多格式日期时间（Asia/Shanghai；**解析失败静默置 0**；恒写该列）。成功为标准 ApiResult {code:200,m"
					+ "sg:success,data:{status:true}}；UPDATE 0 行 → 422「未查询到更新数据」。副作用 @Transactional。PUT 触发 @Sho"
					+ "pLog。@Activated(pagestemplate.modifyStatus) 失败 → HTTP 200 + data.status_code=500 + data."
					+ "code（400500/400002/42014）。",
			operationId = "pagestemplate.modifyStatus",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateModifyStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "status-body",
															summary = "启用模板（同组互斥切换）",
													value =
													"{\"pages_template_id\":101,\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "业务失败：data.status_code=422（文案清单见 ThemePagesTemplateModifyStatusBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateModifyStatusSuccessEnvelopeDoc.class,
													ThemePagesTemplateModifyStatusBizFailEnvelopeDoc.class,
													ThemePagesTemplateModifyStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "变更成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-last",
											summary = "停用最后一套平台模板（嵌入 422）",
											value = "{\"data\":{\"message\":\"至少开启一套模版\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-timer",
											summary = "定时缺时间（嵌入 422）",
											value = "{\"data\":{\"message\":\"定时启用缺少必要参数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.modifyStatus】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.modifyStatus")
	@PutMapping(value = "/modifyStatus", name = "模板状态变更")
	public ApiResult<Map<String, Object>> modifyStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PagesTemplateModifyStatusRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		return ApiResult.ok(pagesTemplateModifyStatusService.modifyStatus(companyId, body));
	}

	@Operation(
			summary = "模板同步",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（4 键）**：pages_template_id 必填>0（否则 422「pages_template_id 无效」；**不校验"
					+ "模板存在性**）；is_all_distributor 仅 1=全部店铺（其余 → 2）；distributor_ids JSON 数组文本原样入任务；country_code"
					+ "（body 优先 query 兜底，clamp）决定任务 locale_tag。**成功直接返回 {\"data\":{\"status\":true}}（无 code/msg"
					+ " 包装）**；副作用：**ASYNC Redis slow 队列 job:37:ThemeBundle\\\\Jobs\\\\PagesTemplateSyncJob**（平台"
					+ "默认重试；payload company_id/pages_template_id/is_all_distributor/distributor_ids/locale_tag）"
					+ "。PUT 触发 @ShopLog。@Activated(pagestemplate.sync) 失败 → HTTP 200 + data.status_code=500 + d"
					+ "ata.code（400500/400002/42014）。",
			operationId = "pagestemplate.sync",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateSyncBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sync-body",
															summary = "同步到指定店铺",
													value =
													"{\"pages_template_id\":101,\"is_all_distributor\":2,\"distributor_ids\":\"[12,15]\",\"co"
													+ "untry_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{\"status\":true}}（任务受理，无 code/msg 包装）**。"
								+ "业务/参数失败：data.status_code=422（pages_template_id 无效 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateSyncSuccessEnvelopeDoc.class,
													ThemePagesTemplateSyncBizFailEnvelopeDoc.class,
													ThemePagesTemplateSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "任务已受理",
													value =
													"{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "模板ID缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"pages_template_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplate.sync】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；队列异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pagestemplate.sync")
	@PutMapping(value = "/sync", name = "模板同步")
	public ResponseEntity<Map<String, Object>> sync(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody PagesTemplateSyncRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> localeBody = new LinkedHashMap<>();
		if (body != null && StringUtils.hasText(body.getCountryCode())) {
			localeBody.put("country_code", body.getCountryCode());
		}
		String locale = RequestCountryCode.resolve(langueProperties, request.getParameter("country_code"), localeBody);
		Map<String, Object> syncResult = pagesTemplateSyncService.sync(companyId, body, locale);
		return ResponseEntity.ok(Map.of("data", syncResult));
	}

	// 与 PagesAdPlaceController 保持一致
	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static int parseListPage(String pageStr) {
		String raw = (pageStr != null && StringUtils.hasText(pageStr)) ? pageStr.trim() : "1";
		if (!StringUtils.hasText(raw)) {
			raw = "1";
		}
		try {
			int v = Integer.parseInt(raw.trim());
			if (v < 1) {
				throw new BadRequestException("page 无效");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("page 无效");
		}
	}

	private static int parseListPageSize(String pageSizeStr) {
		String raw = (pageSizeStr != null && StringUtils.hasText(pageSizeStr)) ? pageSizeStr.trim() : "50";
		int v;
		try {
			v = Integer.parseInt(raw);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("pageSize 无效");
		}
		if (v <= 0) {
			return 50;
		}
		return v;
	}

	private static long parseRegionauthIdQueryParam(String ridRaw) {
		String t = ridRaw == null ? "" : ridRaw.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		try {
			return new BigDecimal(t).longValueExact();
		} catch (ArithmeticException | NumberFormatException ex) {
			throw new BadRequestException("regionauth_id 无效");
		}
	}

	// 与 PagesAdPlaceController 保持一致
	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}
}
