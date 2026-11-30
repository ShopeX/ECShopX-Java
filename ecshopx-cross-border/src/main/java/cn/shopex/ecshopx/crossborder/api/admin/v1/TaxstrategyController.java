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

package cn.shopex.ecshopx.crossborder.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderShopRoutePermissionService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyAddService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyDeleteService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyInfoQueryService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyListService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyUpdateService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyAddBodyDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyGetInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyGetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderTaxstrategyUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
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

@AdminAuth
@ShopLog
@Tag(name = "管理端-跨境税费策略", description = "跨境税费策略（crossborder_taxstrategy）增删改查")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("crossborderTaxstrategyAdminV1")
@RequestMapping("/api/v1")
public class TaxstrategyController {

	private static final String MSG_NAME_INVALID = "策略名称不能为空,且长度不大于20个字。";
	private static final String MSG_CONTENT_REQUIRED = "策略内容不能为空";

	private final TaxstrategyAddService taxstrategyAddService;
	private final TaxstrategyListService taxstrategyListService;
	private final TaxstrategyUpdateService taxstrategyUpdateService;
	private final TaxstrategyDeleteService taxstrategyDeleteService;
	private final TaxstrategyInfoQueryService taxstrategyInfoQueryService;
	private final CompanysActivationService companysActivationService;
	private final CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public TaxstrategyController(
			TaxstrategyAddService taxstrategyAddService,
			TaxstrategyListService taxstrategyListService,
			TaxstrategyUpdateService taxstrategyUpdateService,
			TaxstrategyDeleteService taxstrategyDeleteService,
			TaxstrategyInfoQueryService taxstrategyInfoQueryService,
			CompanysActivationService companysActivationService,
			CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.taxstrategyAddService = taxstrategyAddService;
		this.taxstrategyListService = taxstrategyListService;
		this.taxstrategyUpdateService = taxstrategyUpdateService;
		this.taxstrategyDeleteService = taxstrategyDeleteService;
		this.taxstrategyInfoQueryService = taxstrategyInfoQueryService;
		this.companysActivationService = companysActivationService;
		this.crossBorderShopRoutePermissionService = crossBorderShopRoutePermissionService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "税费策略列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.taxstrategy.getlist）失败 → 403 嵌入。"
							+ "page/pageSize 为 String：空白/0/负数/非数值归 1/10（不报错）；keywords 非空白时"
							+ " taxstrategy_name LIKE %keywords%（未转义）。只读，无副作用。"
							+ "data 恒 2 键 list（行 4 键 id/taxstrategy_name/created/updated，state=1，created 倒序，"
							+ "**不含策略内容**）+ total_count（Integer）。无 422 业务分支。"
							+ "@Activated(crossborder.taxstrategy.getlist) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.taxstrategy.getlist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 list + total_count。"
								+ "失败也走 HTTP 200：data.status_code=403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderTaxstrategyListSuccessEnvelopeDoc.class,
													CrossborderTaxstrategyListActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 4 键，不含策略内容）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1,\"taxstrategy_name\":\"跨境综合税\","
															+ "\"created\":1700000000,\"updated\":1700086400}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.taxstrategy.getlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.taxstrategy.getlist")
	@GetMapping(value = "/crossborder/taxstrategy", name = "税费策略列表")
	public ResponseEntity<?> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（可选；String，空白/0/负数/非数值归 1）",
					example = "1",
					schema = @Schema(type = "string"))
			@RequestParam(name = "page", required = false) String pageParam,
			@Parameter(
					description = "每页条数（可选；String，空白/0/负数/非数值归 10）",
					example = "10",
					schema = @Schema(type = "string"))
			@RequestParam(name = "pageSize", required = false) String pageSizeParam,
			@Parameter(
					description = "策略名称模糊过滤（可选；非空白时 LIKE %keywords%，未转义）",
					example = "综合税",
					schema = @Schema(type = "string"))
			@RequestParam(name = "keywords", required = false) String keywords) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_TAXSTRATEGY_GETLIST);
		int page = normalizePageParam(pageParam);
		int pageSize = normalizePageSizeParam(pageSizeParam);
		return ResponseEntity.ok(
				ApiResult.ok(taxstrategyListService.list(companyId, page, pageSize, keywords)));
	}

	@Operation(
			summary = "税费策略详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.taxstrategy.getinfo）失败 → 403 嵌入。"
							+ "路径 taxstrategy_id：trim 空白/非整数/≤0 → 422「操作失败」。"
							+ "按 id+company_id+state=1 查行，不存在 → 422 操作失败。只读，无副作用（不写操作日志）。"
							+ "data 恒 7 键 company_id/id/taxstrategy_name/state（恒 1）/created/updated/taxstrategy_content；"
							+ "content 存储字符串须解析为 JSON **数组**（空/解析失败/非数组 → 422 操作失败），"
							+ "元素为对象/数组直接透传，字符串元素再解析为任意 JSON 值（解析失败 → 422），"
							+ "标量元素 → 422；内层键完全透传，无固定键。"
							+ "@Activated(crossborder.taxstrategy.getinfo) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.taxstrategy.getinfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 7 键（含 taxstrategy_content 数组）。"
								+ "失败也走 HTTP 200：data.status_code=422（操作失败：路径无效/不存在/跨公司/已删除/"
								+ "content 空・解析失败・非数组・标量元素・字符串元素解析失败）/"
								+ " 403（公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderTaxstrategyGetInfoSuccessEnvelopeDoc.class,
													CrossborderTaxstrategyGetInfoActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（恒 7 键；content 为数组，内层键透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"id\":1,"
															+ "\"taxstrategy_name\":\"跨境综合税\",\"state\":1,"
															+ "\"created\":1700000000,\"updated\":1700086400,"
															+ "\"taxstrategy_content\":[{}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "路径无效/不存在/跨公司/已删除/content 形态非法（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.taxstrategy.getinfo】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.taxstrategy.getinfo")
	@GetMapping(value = "/crossborder/taxstrategy/{taxstrategy_id}", name = "税费策略详情")
	public ResponseEntity<?> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"税费策略 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 操作失败）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("taxstrategy_id") String taxstrategyId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_TAXSTRATEGY_GETINFO);
		long id = parseTaxstrategyIdPath(taxstrategyId);
		Map<String, Object> data = taxstrategyInfoQueryService.getInfo(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "税费策略添加",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.taxstrategy.isadd）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 Content-Type → 仅 body。仅读 taxstrategy_name/taxstrategy_content 两键："
							+ "name 须 String、trim 非空、码点数 ≤20（否则 422 策略名称不能为空,且长度不大于20个字。），"
							+ "存储不 trim、无重名检查；content 须为 JSON 数组或对象"
							+ "（null/标量 → 422 策略内容不能为空），序列化为字符串存储，内层键完全透传"
							+ "（详情接口仅接受数组形态，写入对象将导致详情 422 操作失败）。"
							+ "副作用：插入 crossborder_taxstrategy（state=1，created/updated 当前秒）；"
							+ "回填 id 无效 → 422 操作失败；操作日志写库失败吞掉，"
							+ "company_id/operator_id/merchant_id 非数值 → 500。"
							+ "成功 data 恒 2 键 status=true + taxstrategy_id。"
							+ "@Activated(crossborder.taxstrategy.isadd) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.taxstrategy.isadd",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CrossborderTaxstrategyAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add",
															summary = "添加税费策略（2 键必填；content 须数组或对象，内层键透传）",
															value =
																	"{\"taxstrategy_name\":\"跨境综合税\","
																			+ "\"taxstrategy_content\":[{}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 status + taxstrategy_id。"
								+ "失败也走 HTTP 200：data.status_code=422（策略名称不能为空,且长度不大于20个字。 /"
								+ " 策略内容不能为空 / 操作失败）/ 403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderTaxstrategyAddSuccessEnvelopeDoc.class,
													CrossborderTaxstrategyAddActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（恒 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"taxstrategy_id\":1}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称缺失/非 String/空白/超长（422）",
											value =
													"{\"data\":{\"message\":\"策略名称不能为空,且长度不大于20个字。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "内容缺失/null/标量（422）",
											value = "{\"data\":{\"message\":\"策略内容不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "插入后回填 id 无效（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.taxstrategy.isadd】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/operator_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.taxstrategy.isadd")
	@PostMapping(value = "/crossborder/taxstrategy", name = "税费策略添加")
	public ResponseEntity<?> isAdd(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_TAXSTRATEGY_ISADD);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String nameRaw = validatedTaxstrategyName(merged);
		String contentJson = validatedTaxstrategyContentJson(merged, objectMapper);

		long id = taxstrategyAddService.add(companyId, nameRaw, contentJson);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);
		payload.put("taxstrategy_id", id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/taxstrategy");
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("taxstrategy_name", nameRaw);
		logParams.put("taxstrategy_content", contentJson);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "税费策略添加");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "税费策略修改",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.taxstrategy.isupdate）失败 → 403 嵌入。"
							+ "路径 taxstrategy_id：trim 空白/非整数/≤0 → 422「操作失败」。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 Content-Type → 仅 body。仅读 taxstrategy_name/taxstrategy_content 两键（与添加同校验）："
							+ "name 须 String、trim 非空、码点数 ≤20（否则 422 策略名称不能为空,且长度不大于20个字。），"
							+ "存储不 trim、无重名检查；content 须为 JSON 数组或对象"
							+ "（null/标量 → 422 策略内容不能为空），序列化为字符串存储，内层键完全透传"
							+ "（详情接口仅接受数组形态，写入对象将导致详情 422 操作失败）。"
							+ "副作用：按 id+company_id+state=1 更新 name/content/updated（当前秒）；"
							+ "**更新 0 行（不存在/已删除/跨公司）→ 422 操作失败**；操作日志写库失败吞掉，"
							+ "company_id/operator_id/merchant_id 非数值 → 500。"
							+ "成功 data 恒 1 键 status=true。"
							+ "@Activated(crossborder.taxstrategy.isupdate) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.taxstrategy.isupdate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CrossborderTaxstrategyAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "修改税费策略（2 键必填；content 须数组或对象，内层键透传）",
															value =
																	"{\"taxstrategy_name\":\"跨境综合税\",\"taxstrategy_content\":[{}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（策略名称不能为空,且长度不大于20个字。 /"
								+ " 策略内容不能为空 / 操作失败：路径无效・更新 0 行）/ 403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderTaxstrategyUpdateSuccessEnvelopeDoc.class,
													CrossborderTaxstrategyUpdateActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称缺失/非 String/空白/超长（422）",
											value =
													"{\"data\":{\"message\":\"策略名称不能为空,且长度不大于20个字。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "内容缺失/null/标量（422）",
											value = "{\"data\":{\"message\":\"策略内容不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "路径无效/不存在/已删除/跨公司（更新 0 行，422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.taxstrategy.isupdate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/operator_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.taxstrategy.isupdate")
	@PutMapping(value = "/crossborder/taxstrategy/{taxstrategy_id}", name = "税费策略修改")
	public ResponseEntity<?> isUpdate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"税费策略 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 操作失败）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("taxstrategy_id") String taxstrategyId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_TAXSTRATEGY_ISUPDATE);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String nameRaw = validatedTaxstrategyName(merged);
		String contentJson = validatedTaxstrategyContentJson(merged, objectMapper);
		long id = parseTaxstrategyIdPath(taxstrategyId);
		taxstrategyUpdateService.update(companyId, id, nameRaw, contentJson);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/taxstrategy/" + id);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("taxstrategy_name", nameRaw);
		logParams.put("taxstrategy_content", contentJson);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "税费策略修改");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "税费策略删除",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.taxstrategy.isdel）失败 → 403 嵌入。"
							+ "路径 taxstrategy_id：trim 空白/非整数/≤0 → 422「操作失败」。"
							+ "副作用：按 id+company_id 查行，不存在/state null/≠1（含已删除）→ 422 操作失败；"
							+ "软删 state=-1、updated 当前秒；更新 0 行 → 422 操作失败；无商品引用检查；"
							+ "操作日志写库失败吞掉，company_id/operator_id/merchant_id 非数值 → 500。"
							+ "成功 data 恒 1 键 status=true。无请求体。"
							+ "@Activated(crossborder.taxstrategy.isdel) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.taxstrategy.isdel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（操作失败：路径无效/不存在/已删除/跨公司/更新 0 行）/"
								+ " 403（公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderTaxstrategyDeleteSuccessEnvelopeDoc.class,
													CrossborderTaxstrategyDeleteActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "路径无效/不存在/已删除/跨公司/更新 0 行（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.taxstrategy.isdel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/operator_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.taxstrategy.isdel")
	@DeleteMapping(value = "/crossborder/taxstrategy/{taxstrategy_id}", name = "税费策略删除")
	public ResponseEntity<?> isDel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"税费策略 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 操作失败）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("taxstrategy_id") String taxstrategyId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_TAXSTRATEGY_ISDEL);

		long id = parseTaxstrategyIdPath(taxstrategyId);
		taxstrategyDeleteService.softDelete(companyId, id);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/taxstrategy/" + id);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "税费策略删除");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static int normalizePageParam(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 1;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(t);
			if (v == 0 || v < 1) {
				return 1;
			}
			return v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int normalizePageSizeParam(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 10;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 10;
		}
		try {
			int v = Integer.parseInt(t);
			if (v == 0 || v < 1) {
				return 10;
			}
			return v;
		} catch (NumberFormatException e) {
			return 10;
		}
	}

	private static long parseTaxstrategyIdPath(String raw) {
		if (raw == null) {
			throw new ResourceException("操作失败");
		}
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			throw new ResourceException("操作失败");
		}
		try {
			long v = Long.parseLong(trimmed);
			if (v <= 0) {
				throw new ResourceException("操作失败");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new ResourceException("操作失败");
		}
	}

	private static String validatedTaxstrategyName(Map<String, Object> merged) {
		Object v = merged.get("taxstrategy_name");
		if (v == null) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (!(v instanceof String s)) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (s.trim().isEmpty()) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (s.codePointCount(0, s.length()) > 20) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		return s;
	}

	private static String validatedTaxstrategyContentJson(
			Map<String, Object> merged, ObjectMapper objectMapper) {
		Object v = merged.get("taxstrategy_content");
		if (v == null) {
			throw new BadRequestException(MSG_CONTENT_REQUIRED);
		}
		JsonNode node = objectMapper.valueToTree(v);
		if (node == null || node.isNull()) {
			throw new BadRequestException(MSG_CONTENT_REQUIRED);
		}
		if (!(node.isArray() || node.isObject())) {
			throw new BadRequestException(MSG_CONTENT_REQUIRED);
		}
		try {
			return objectMapper.writeValueAsString(node);
		} catch (Exception e) {
			throw new BadRequestException(MSG_CONTENT_REQUIRED);
		}
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
