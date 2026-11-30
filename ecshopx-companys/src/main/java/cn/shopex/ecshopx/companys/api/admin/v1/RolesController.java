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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPermissionGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.dto.CreateDataRoleRequest;
import cn.shopex.ecshopx.companys.dto.UpdateDataRoleRequest;
import cn.shopex.ecshopx.companys.service.roles.DataRoleCreateService;
import cn.shopex.ecshopx.companys.service.roles.DataRoleDeleteService;
import cn.shopex.ecshopx.companys.service.roles.DataRoleUpdateService;
import cn.shopex.ecshopx.companys.service.roles.RolesManagementDetailService;
import cn.shopex.ecshopx.companys.service.roles.RolesManagementListService;
import cn.shopex.ecshopx.companys.service.roles.RolesPermissionQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-角色权限", description = "企业员工角色管理与权限菜单树")
@RestController("companysAdminV1Roles")
@RequestMapping("/api/v1")
public class RolesController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final DataRoleCreateService dataRoleCreateService;
	private final DataRoleDeleteService dataRoleDeleteService;
	private final DataRoleUpdateService dataRoleUpdateService;
	private final LangueProperties langueProperties;
	private final RolesPermissionQueryService rolesPermissionQueryService;
	private final RolesManagementListService rolesManagementListService;
	private final RolesManagementDetailService rolesManagementDetailService;

	public RolesController(
			DataRoleCreateService dataRoleCreateService,
			DataRoleDeleteService dataRoleDeleteService,
			DataRoleUpdateService dataRoleUpdateService,
			LangueProperties langueProperties,
			RolesPermissionQueryService rolesPermissionQueryService,
			RolesManagementListService rolesManagementListService,
			RolesManagementDetailService rolesManagementDetailService) {
		this.dataRoleCreateService = dataRoleCreateService;
		this.dataRoleDeleteService = dataRoleDeleteService;
		this.dataRoleUpdateService = dataRoleUpdateService;
		this.langueProperties = langueProperties;
		this.rolesPermissionQueryService = rolesPermissionQueryService;
		this.rolesManagementListService = rolesManagementListService;
		this.rolesManagementDetailService = rolesManagementDetailService;
	}

	@Operation(
			summary = "获取权限详情",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth（AdminAuthInterceptor 二次校验）；"
							+ "沿用分组默认 AdminBearer（Authorization: Bearer {token}）。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " query version（可选）：非空且≠\"0\" 时强制菜单版本 3 并恒序列化空 children 数组；"
							+ "否则按 operator_type 取版本（distributor=3/dealer=5/merchant=6/supplier=7/其余=1）。"
							+ " 隐含 query country_code（可选）：语种标签（zh-CN/en-CN/ar-SA 等），覆盖节点 name 并写 name_lang；"
							+ "缺省回退 RequestLangTag（query/Accept-Language）。"
							+ " jwt company_id 缺失/≤0 →「登录验证错误」422；staff/distributor/dealer 分支 operator_id 缺失/≤0 同样。"
							+ " **公司不存在或已过期 → data 恒 [{url:\"/login\"}]（单键退化形态）**；菜单无匹配行 → data=[]。"
							+ " 正常 data 为权限菜单树：节点 15 snake 基底键 + name_lang + level 恒有；"
							+ "children（可见子节点或 version query 存在时空数组，否则键移除）、isChildrenMenu（children 非空时）、"
							+ "menu_type（level 1-3，all/b2c/platform/standard/in_purchase，缺省 [\"all\"]）、"
							+ "is_super（仅第 2 层 /setting/operatorlogs，恒 \"Y\"，非 admin 移除该节点）条件出现。"
							+ " 后处理：/shopadmin/applications 无 children 移除；is_open_pc_template=2 移除 /wxapp/pcmall；"
							+ "is_open_domain_setting=2 移除 /setting/domain_setting；supplier 未审核（is_check≠1）只留 /supplier/setting "
							+ "且 children 只留含 supplier_register 项。角色分支（staff/distributor/dealer）按角色 shopmenu_alias_name 集构树。"
							+ " 失败信封：401 Dingo（缺失/非法 Authorization 固定英文句；黑名单/过期/校验失败「登录验证错误」，无 code 键）；"
							+ "控制器 jwt 属性空防御分支 → 401 包装 code=401001；403 标准信封（checkUserAuth 失败，data 省略）；"
							+ "业务失败 HTTP 200 + data.status_code=422；500 兜底。"
							+ " 副作用：DB 只读（companys、shop_menu、shop_menu_rel_type、角色/别名、supplier、common_lang_mod、menu_type）；"
							+ "Redis 只读 select_distributor（distributor 选择）；无写库、无异步、无第三方网络。",
			operationId = "companys.permission.get",
			parameters = {
				@Parameter(
						name = "country_code",
						in = ParameterIn.QUERY,
						required = false,
						description = "语种标签（可选；覆盖节点 name 译文并写 name_lang 第二键；缺省回退 Accept-Language/默认 zh-CN）",
						example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为权限菜单树数组"
								+ "（公司不存在/过期退化 [{url:\"/login\"}]；无匹配菜单 []）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（登录验证错误：jwt company_id/operator_id 缺失或≤0）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPermissionGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-tree",
											summary = "权限菜单树（真实种子键值，zh-CN 请求；叶子无 children/isChildrenMenu 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"shopmenu_id\":682,\"company_id\":0,"
															+ "\"name\":\"商品\",\"url\":\"/shopadmin/entity\",\"sort\":1,\"is_menu\":true,\"pid\":0,"
															+ "\"apis\":\"point.member.rule.info\\noperator.update.data\",\"icon\":\"shopping-bag\","
															+ "\"is_show\":true,\"alias_name\":\"entity\",\"version\":3,\"disabled\":false,"
															+ "\"created\":1792036073,\"updated\":1792036073,\"name_lang\":{\"zh-CN\":\"商品\"},"
															+ "\"level\":1,\"menu_type\":[\"all\"],\"isChildrenMenu\":true,\"children\":[{"
															+ "\"shopmenu_id\":683,\"company_id\":0,\"name\":\"商品管理\","
															+ "\"url\":\"/shopadmin/entity/goodsphysical\",\"sort\":1,\"is_menu\":true,\"pid\":682,"
															+ "\"apis\":\"goods.items.lists\\ngoods.items.detail\",\"icon\":null,\"is_show\":true,"
															+ "\"alias_name\":\"goodsphysical\",\"version\":3,\"disabled\":false,"
															+ "\"created\":1792036073,\"updated\":1792055400,"
															+ "\"name_lang\":{\"zh-CN\":\"商品管理\"},\"level\":2,\"menu_type\":[\"platform\"]}]}]}"),
									@ExampleObject(
											name = "success-expired-company",
											summary = "公司不存在/过期（单键退化形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"url\":\"/login\"}]}"),
									@ExampleObject(
											name = "fail-jwt-claims",
											summary = "jwt company_id/operator_id 缺失（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/token 过期/校验失败「登录验证错误」。控制器 jwt 属性空防御分支（实际不可达）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											summary = "黑名单/过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器防御分支（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/permission", name = "获取权限详情")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getPermission(
			@Parameter(
							name = "version",
							in = ParameterIn.QUERY,
							required = false,
							description = "菜单版本开关（可选）：非空且≠\"0\" 时强制版本 3 并恒序列化空 children；"
									+ "否则按 operator_type 取版本（distributor=3/dealer=5/merchant=6/supplier=7/其余=1）",
							example = "3",
							schema = @Schema(type = "string"))
					@RequestParam(name = "version", required = false) String version,
			HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String requestLang =
				RequestCountryCode.resolve(langueProperties, request.getParameter("country_code"));
		List<Map<String, Object>> data = rolesPermissionQueryService.getPermission(version, jwt, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "roles.create")
	@PostMapping(value = "/roles/management", name = "创建企业员工角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDataRole(
			HttpServletRequest request,
			@FlexibleBody CreateDataRoleRequest body,
			@RequestParam(name = "role_source", required = false) String roleSourceParam) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String roleSource =
				resolveRoleSource(body != null ? body.getRoleSource() : null, roleSourceParam);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = dataRoleCreateService.create(body, roleSource, requestLang, jwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "roles.list")
	@GetMapping(value = "/roles/management", name = "获取角色列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDataList(
			HttpServletRequest request,
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(name = "pageSize", required = false, defaultValue = "1000") String pageSizeRaw,
			@RequestParam(name = "role_id", required = false) String roleId,
			@RequestParam(name = "role_name", required = false) String roleName,
			@RequestParam(name = "role_source", required = false, defaultValue = "platform") String roleSource,
			@RequestParam(name = "is_decode_permission", required = false) String isDecodePermissionRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		int page = Math.max(1, parseIntLoose(pageRaw, 1));
		int pageSize = clamp(parseIntLoose(pageSizeRaw, 1000), 1, 1000);
		boolean decodePermission = resolveDecodePermission(isDecodePermissionRaw);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				rolesManagementListService.getDataList(
						page,
						pageSize,
						roleId,
						roleName,
						roleSource,
						decodePermission,
						requestLang,
						jwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseIntLoose(String raw, int defaultVal) {
		if (raw == null || raw.isBlank()) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static int clamp(int v, int min, int max) {
		return Math.max(min, Math.min(max, v));
	}

	private static boolean resolveDecodePermission(String raw) {
		if (raw == null) {
			return true;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equals(t)) {
			return false;
		}
		return true;
	}

	private static String resolveRoleSource(String bodyRoleSource, String queryRoleSource) {
		if (bodyRoleSource != null && !bodyRoleSource.isBlank()) {
			return bodyRoleSource.trim();
		}
		if (queryRoleSource != null && !queryRoleSource.isBlank()) {
			return queryRoleSource.trim();
		}
		return "platform";
	}

	@Activated(routeAlias = "roles.info")
	@GetMapping(value = "/roles/management/{role_id}", name = "获取角色详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			HttpServletRequest request, @PathVariable("role_id") String roleId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Object body = rolesManagementDetailService.getDataInfo(roleId, requestLang, jwt);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Activated(routeAlias = "roles.update")
	@PatchMapping(value = "/roles/management/{role_id}", name = "更新企业员工角色")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> updateDataRole(
			HttpServletRequest request,
			@PathVariable("role_id") String roleId,
			@RequestParam(name = "role_id", required = false) String queryRoleId,
			@FlexibleBody UpdateDataRoleRequest body,
			@RequestParam(name = "role_source", required = false) String roleSourceParam) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String roleSource =
				resolveRoleSource(body != null ? body.getRoleSource() : null, roleSourceParam);
		String requestLang = RequestLangTag.current(langueProperties);
		List<Map<String, Object>> data =
				dataRoleUpdateService.update(roleId, queryRoleId, body, roleSource, requestLang, jwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "roles.delete")
	@DeleteMapping(value = "/roles/management/{role_id}", name = "删除角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteDataRole(
			HttpServletRequest request, @PathVariable("role_id") String roleId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		dataRoleDeleteService.deleteDataRole(roleId, jwt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
