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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesTemplateSetSetRequest;
import cn.shopex.ecshopx.theme.service.PagesTemplateSetGetInfoService;
import cn.shopex.ecshopx.theme.service.PagesTemplateSetSaveService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetSetBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemePagesTemplateSetInfoActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-模板展示设置", description = "模板展示设置保存/查询（theme pagestemplate set）")
@RestController("themeAdminV1PagesTemplateSet")
@RequestMapping("/api/v1/pagestemplate")
public class PagesTemplateSetController {

	private final PagesTemplateSetSaveService pagesTemplateSetSaveService;
	private final PagesTemplateSetGetInfoService pagesTemplateSetGetInfoService;
	private final LangueProperties langueProperties;

	@Operation(
			summary = "模板展示设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody(required=false) DTO（9 键）**；各键 body 缺失时扁平 query 回填（数字宽松解析非法 → null）。*"
					+ "*定位键 regionauth_id/pages_template_id（缺省 0）upsert 唯一设置行**；6 个开关/类型键**宽松空值（null/false/0/\""
					+ "0\"/空串）不更新**（新建取实体默认 1/2）；tab_bar 非宽松空才写：**默认语种写主表，非默认语种只写语言分表（主表保留）**；响应 tab_bar 按请求语言分"
					+ "表覆盖。副作用（@Transactional）：INSERT/UPDATE pages_template_set + 非默认语种 tab_bar 分表 UPSERT；回读失败 "
					+ "→ 422「未查询到更新数据」。成功为标准 ApiResult {code:200,msg:success,data}（设置行恒 11 键）。POST 触发 @ShopLog。"
					+ "@Activated(pagestemplateset.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500"
					+ "/400002/42014）。",
			operationId = "pagestemplateset.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemePagesTemplateSetSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "设置定位开关与底部导航（键亦可走 query）",
													value =
													"{\"regionauth_id\":0,\"pages_template_id\":101,\"is_open_wechatapp_location\":1,\"tab_ba"
													+ "r\":\"{\\\"list\\\":[{\\\"text\\\":\\\"首页\\\",\\\"pagePath\\\":\\\"/pages/index\\\"}]}\""
													+ "}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 11 键设置行。"
								+ "业务失败：data.status_code=422（company_id 无效 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateSetSetSuccessEnvelopeDoc.class,
													ThemePagesTemplateSetSetBizFailEnvelopeDoc.class,
													ThemePagesTemplateSetSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（11 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"regionauth_id\":"
													+ "0,\"index_type\":1,\"pages_template_id\":101,\"is_enforce_sync\":2,\"is_open_recommend\""
													+ ":2,\"is_open_wechatapp_location\":1,\"is_open_scan_qrcode\":2,\"tab_bar\":\"{\\\"list\\"
													+ "\":[{\\\"text\\\":\\\"首页\\\",\\\"pagePath\\\":\\\"/pages/index\\\"}]}\",\"is_open_offici"
													+ "al_account\":2}}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "回读失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplateset.set】\",\"status_code\":500,\"code\":40"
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
	@Activated(routeAlias = "pagestemplateset.set")
	@PostMapping(value = "/set", name = "模板展示设置")
	public ApiResult<Map<String, Object>> set(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) PagesTemplateSetSetRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		PagesTemplateSetSetRequest payload = body != null ? body : new PagesTemplateSetSetRequest();
		mergeQueryWhereBodyAbsent(payload, FlexibleHttpServletParameterMap.toObjectMap(request));
		return ApiResult.ok(pagesTemplateSetSaveService.set(companyId, requestLang, payload));
	}

	@Operation(
			summary = "模板展示设置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "pages_template_id/regionauth_id 宽松 Long 解析（缺省/非法 → 0）定位唯一设置行；**无记录 → 200 成功 data=[]**。命中"
					+ " → 行 11 键 + **条件键 tab_bar_lang**（非默认语种且语言分表 tab_bar 非宽松空时 {规范化语言:分表值}，tab_bar 同步显示分表值；默认"
					+ "语种读主表）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data}。@Activated(pagestemplateset."
					+ "getInfo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopL"
					+ "og。",
			operationId = "pagestemplateset.getInfo",
			parameters = {
				@Parameter(name = "pages_template_id", in = ParameterIn.QUERY,
						description = "模板ID（宽松 Long 解析；缺省/非法 → 0）", example = "101",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域授权ID（宽松 Long 解析；缺省/非法 → 0）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=设置行（11 键+条件键 tab_bar_lang）或 []（无记录）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemePagesTemplateSetInfoSuccessEnvelopeDoc.class,
													ThemePagesTemplateSetSetBizFailEnvelopeDoc.class,
													ThemePagesTemplateSetInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（默认语种，11 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"regionauth_id\":"
													+ "0,\"index_type\":1,\"pages_template_id\":101,\"is_enforce_sync\":2,\"is_open_recommend\""
													+ ":2,\"is_open_wechatapp_location\":1,\"is_open_scan_qrcode\":2,\"tab_bar\":\"{\\\"list\\"
													+ "\":[{\\\"text\\\":\\\"首页\\\",\\\"pagePath\\\":\\\"/pages/index\\\"}]}\",\"is_open_offici"
													+ "al_account\":2}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pagestemplateset.getInfo】\",\"status_code\":500,\"code"
													+ "\":400500}}")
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
	@Activated(routeAlias = "pagestemplateset.getInfo")
	@GetMapping(value = "/setInfo", name = "模板展示设置信息")
	public ApiResult<Object> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "pages_template_id", required = false, defaultValue = "0") String pagesTemplateIdParam,
			@Parameter(hidden = true) @RequestParam(name = "regionauth_id", required = false, defaultValue = "0") String regionauthIdParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		String requestLang = RequestLangTag.current(langueProperties);
		long pagesTemplateId = parseQueryLongDefaultZero(pagesTemplateIdParam);
		long regionauthId = parseQueryLongDefaultZero(regionauthIdParam);
		Optional<Map<String, Object>> optional =
				pagesTemplateSetGetInfoService.getInfo(companyId, requestLang, pagesTemplateId, regionauthId);
		return optional
				.map(rowMap -> ApiResult.<Object>ok(rowMap))
				.orElseGet(() -> ApiResult.<Object>ok(Collections.emptyList()));
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parseQueryLongDefaultZero(String raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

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

	private static void mergeQueryWhereBodyAbsent(PagesTemplateSetSetRequest payload, Map<String, Object> queryMap) {
		if (queryMap == null || queryMap.isEmpty()) {
			return;
		}
		if (payload.getRegionauthId() == null && queryMap.containsKey("regionauth_id")) {
			payload.setRegionauthId(parseLongNullable(queryMap.get("regionauth_id")));
		}
		if (payload.getPagesTemplateId() == null && queryMap.containsKey("pages_template_id")) {
			payload.setPagesTemplateId(parseLongNullable(queryMap.get("pages_template_id")));
		}
		if (payload.getIndexType() == null && queryMap.containsKey("index_type")) {
			payload.setIndexType(parseIntegerNullable(queryMap.get("index_type")));
		}
		if (payload.getIsEnforceSync() == null && queryMap.containsKey("is_enforce_sync")) {
			payload.setIsEnforceSync(parseIntegerNullable(queryMap.get("is_enforce_sync")));
		}
		if (payload.getIsOpenRecommend() == null && queryMap.containsKey("is_open_recommend")) {
			payload.setIsOpenRecommend(parseIntegerNullable(queryMap.get("is_open_recommend")));
		}
		if (payload.getIsOpenWechatappLocation() == null && queryMap.containsKey("is_open_wechatapp_location")) {
			payload.setIsOpenWechatappLocation(parseIntegerNullable(queryMap.get("is_open_wechatapp_location")));
		}
		if (payload.getIsOpenScanQrcode() == null && queryMap.containsKey("is_open_scan_qrcode")) {
			payload.setIsOpenScanQrcode(parseIntegerNullable(queryMap.get("is_open_scan_qrcode")));
		}
		if (payload.getIsOpenOfficialAccount() == null && queryMap.containsKey("is_open_official_account")) {
			payload.setIsOpenOfficialAccount(parseIntegerNullable(queryMap.get("is_open_official_account")));
		}
		if (payload.getTabBar() == null && queryMap.containsKey("tab_bar")) {
			Object v = queryMap.get("tab_bar");
			if (v == null) {
				payload.setTabBar(null);
			} else if (v instanceof String s) {
				payload.setTabBar(s);
			} else {
				payload.setTabBar(String.valueOf(v));
			}
		}
	}

	private static Long parseLongNullable(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		if (o instanceof String s) {
			if (!StringUtils.hasText(s)) {
				return null;
			}
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				return null;
			}
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private static Integer parseIntegerNullable(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		if (o instanceof String s) {
			if (!StringUtils.hasText(s)) {
				return null;
			}
			try {
				return Integer.parseInt(s.trim());
			} catch (NumberFormatException ex) {
				return null;
			}
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException ex) {
			return null;
		}
	}
}
