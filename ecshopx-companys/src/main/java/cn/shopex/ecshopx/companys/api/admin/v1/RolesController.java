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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRolesManagementUpdateSuccessEnvelopeDoc;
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

	@Operation(
			summary = "创建企业员工角色",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=roles.create)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " jwt 属性空防御分支 / 服务侧 company_id 缺失/≤0 → UnauthorizedException"
							+ "（unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 请求体 DTO CreateDataRoleRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」；忽略未知键）："
							+ "role_name（必填，null/空白「角色名称不能为空」422）、permission（必填 Map，null/空「permission 不能为空」422；"
							+ "**必含 shopmenu_alias_name**[字符串数组或单值]，缺失/null「请选中角色菜单权限」422；其余键自由透传）、"
							+ "role_source（可选，body 非空白优先于 query role_source，缺省 platform）。"
							+ " 语种经 RequestLangTag（Accept-Language/过滤器 Locale）：非默认语种主表 role_name 占位空串，"
							+ "译文写 common_lang_mod；默认语种写主表。distributor 运营类型 distributor_id 取 JWT（缺省 0）。"
							+ " @Transactional：INSERT companys_roles（permission JSON 序列化，失败「权限数据格式错误」422；"
							+ "影响行≠1「角色保存失败」422）+ 条件 common_lang_mod saveLang。"
							+ " 成功 data 为新建角色行恒 8 键：role_id/company_id/distributor_id/role_name/role_source/"
							+ "permission[JSON 解码]/created/updated。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器/服务）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_roles INSERT + 条件 common_lang_mod 译文**；无 Redis、无第三方网络。",
			operationId = "companys.roles.management.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建企业员工角色请求体（role_name/permission 必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRolesManagementCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "创建平台角色",
															value =
																	"{\"role_name\":\"运营专员\",\"role_source\":\"platform\","
																			+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为新建角色行恒 8 键。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 角色名称不能为空 / permission 不能为空 / 角色来源不能为空 /"
								+ " 请选中角色菜单权限 / 权限数据格式错误 / 角色保存失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRolesManagementCreateSuccessEnvelopeDoc.class,
													CompanysRolesManagementCreateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 恒 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"role_id\":1,\"company_id\":100,"
															+ "\"distributor_id\":0,\"role_name\":\"运营专员\",\"role_source\":\"platform\","
															+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]},"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name-empty",
											summary = "角色名称为空（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"角色名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-menu-permission",
											summary = "permission 缺 shopmenu_alias_name",
											value = "{\"data\":{\"message\":\"请选中角色菜单权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 jwt 属性空 / 服务 company_id 缺失/非法（原文不透出）→"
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
											name = "unauthorized-wrapped",
											summary = "控制器/服务 company_id 非法（code=401001）",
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
	@Activated(routeAlias = "roles.create")
	@PostMapping(value = "/roles/management", name = "创建企业员工角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDataRole(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody CreateDataRoleRequest body,
			@Parameter(
							name = "role_source",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色平台来源（query 等价通道，body role_source 非空白优先；缺省 platform）",
							example = "platform",
							schema = @Schema(type = "string"))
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

	@Operation(
			summary = "获取角色列表",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=roles.list)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " jwt 属性空防御分支 → UnauthorizedException 固定英文句 → 401 包装 code=401001；"
							+ "jwt company_id 缺失/≤0 →「登录验证错误」422。"
							+ " 6 个 query：page（缺省 1，parseIntLoose 非法按 1，Math.max(1)）、"
							+ "pageSize（缺省 1000，clamp 1..1000）、role_id（非空白 trim 解析 long 等值过滤，"
							+ "**不可解析时静默忽略过滤**）、role_name（非空白 trim 精确过滤）、"
							+ "role_source（缺省 platform，trim 等值过滤）、is_decode_permission（缺省开启；"
							+ "trim 空串/\"0\" 关闭，其余开启）。语种经 RequestLangTag（Accept-Language/过滤器 Locale）。"
							+ " distributor 运营类型额外按 JWT distributor_id 过滤（缺省 0）；role_id 升序；Page 计数。"
							+ " 成功 data 恒 2 键 total_count/list；行 9 固定键（role_id/company_id/distributor_id[null→0]/"
							+ "role_name[非默认语种译文覆盖]/role_source/created/updated[可 null]/role_name_lang[恒补 zh-CN]/"
							+ "permission[JSON 解码：null/空→null，合法 JSON→对象/数组/标量，非法→原样串]）"
							+ "条件 permission_tree（开启解码且 permission 为非空 Map 含非空 shopmenu_alias_name 时，"
							+ "按 role_source 取版本 platform=1/其余=3 别名闭包构树，节点同权限详情树）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：DB 只读（companys_roles 分页、common_lang_mod 译文、条件 shop_menu 树）；"
							+ "无写库、无 Redis、无第三方网络。",
			operationId = "companys.roles.management.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count/list"
								+ "（行 9 固定键 + 条件 permission_tree）。业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（登录验证错误：jwt company_id 缺失/≤0）；@Activated 失败 data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRolesManagementListSuccessEnvelopeDoc.class,
													CompanysRolesManagementListActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "角色列表（行 9 固定键 + 条件 permission_tree）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":["
															+ "{\"role_id\":1,\"company_id\":100,\"distributor_id\":0,\"role_name\":\"运营专员\","
															+ "\"role_source\":\"platform\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"role_name_lang\":{\"zh-CN\":\"运营专员\"},"
															+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\"]},"
															+ "\"permission_tree\":[{\"shopmenu_id\":682,\"company_id\":0,\"name\":\"商品\","
															+ "\"url\":\"/shopadmin/entity\",\"sort\":1,\"is_menu\":true,\"pid\":0,"
															+ "\"apis\":null,\"icon\":\"shopping-bag\",\"is_show\":true,\"alias_name\":\"entity\","
															+ "\"version\":1,\"disabled\":false,\"created\":1792036073,\"updated\":1792036073,"
															+ "\"name_lang\":{\"zh-CN\":\"商品\"},\"level\":1,\"menu_type\":[\"all\"]}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空结果",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-jwt-claims",
											summary = "jwt company_id 缺失（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 jwt 属性空防御分支（原文不透出）→"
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
	@Activated(routeAlias = "roles.list")
	@GetMapping(value = "/roles/management", name = "获取角色列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDataList(
			HttpServletRequest request,
			@Parameter(
							name = "page",
							in = ParameterIn.QUERY,
							required = false,
							description = "页码（缺省 1；非法/空白按 1；小于 1 按 1）",
							example = "1",
							schema = @Schema(type = "string", defaultValue = "1"))
					@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(
							name = "pageSize",
							in = ParameterIn.QUERY,
							required = false,
							description = "每页条数（缺省 1000；非法/空白按 1000；clamp 1..1000）",
							example = "1000",
							schema = @Schema(type = "string", defaultValue = "1000"))
					@RequestParam(name = "pageSize", required = false, defaultValue = "1000") String pageSizeRaw,
			@Parameter(
							name = "role_id",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色 ID 过滤（非空白 trim 解析 long 等值；不可解析时静默忽略过滤）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "role_id", required = false) String roleId,
			@Parameter(
							name = "role_name",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色名称过滤（非空白 trim 后精确匹配 DB 原名）",
							example = "运营专员",
							schema = @Schema(type = "string"))
					@RequestParam(name = "role_name", required = false) String roleName,
			@Parameter(
							name = "role_source",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色平台来源过滤（缺省 platform；trim 等值；platform 平台 / distributor 店铺管理）",
							example = "platform",
							schema = @Schema(type = "string", defaultValue = "platform"))
					@RequestParam(name = "role_source", required = false, defaultValue = "platform") String roleSource,
			@Parameter(
							name = "is_decode_permission",
							in = ParameterIn.QUERY,
							required = false,
							description = "是否附权限菜单树（缺省开启；trim 空串/\"0\" 关闭，其余开启）",
							example = "1",
							schema = @Schema(type = "string"))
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

	@Operation(
			summary = "获取角色详情",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=roles.info)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " jwt 属性空防御分支 → UnauthorizedException 固定英文句 → 401 包装 code=401001；"
							+ "jwt company_id 缺失/≤0 →「登录验证错误」422。"
							+ " path role_id（String；**空白/非数字/无匹配 → data=[] 空数组，非错误**）。"
							+ " 语种经 RequestLangTag（Accept-Language/过滤器 Locale）：非默认语种译文非空覆盖 role_name。"
							+ " 命中 data 为单行对象恒 9 键：role_id/company_id/distributor_id[null→0]/role_name/role_source/"
							+ "created/updated[可 null]/role_name_lang[恒补 zh-CN]/permission[JSON 解码]；"
							+ "**无 permission_tree**（与列表行不同）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：DB 只读（companys_roles selectOne、common_lang_mod 译文）；无写库、无 Redis、无第三方网络。",
			operationId = "companys.roles.management.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 命中为单行对象恒 9 键，"
								+ "空白/非数字/无匹配为 [] 空数组（非错误）。业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（登录验证错误：jwt company_id 缺失/≤0）；@Activated 失败 data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRolesManagementInfoSuccessEnvelopeDoc.class,
													CompanysRolesManagementInfoActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（data 单行恒 9 键，无 permission_tree）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"role_id\":1,\"company_id\":100,"
															+ "\"distributor_id\":0,\"role_name\":\"运营专员\",\"role_source\":\"platform\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"role_name_lang\":{\"zh-CN\":\"运营专员\"},"
															+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空白/非数字/无匹配（data=[]，非错误）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-jwt-claims",
											summary = "jwt company_id 缺失（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 jwt 属性空防御分支（原文不透出）→"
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
	@Activated(routeAlias = "roles.info")
	@GetMapping(value = "/roles/management/{role_id}", name = "获取角色详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			HttpServletRequest request,
			@Parameter(
							name = "role_id",
							in = ParameterIn.PATH,
							required = true,
							description = "角色 ID（String；空白/非数字/无匹配 → data=[] 空数组，非错误）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("role_id") String roleId) {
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

	@Operation(
			summary = "更新企业员工角色",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 写店铺日志（非 GET）。"
							+ " @Activated(routeAlias=roles.update)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " jwt 属性空防御分支 / 服务侧 company_id 缺失/≤0 → UnauthorizedException"
							+ "（unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " path role_id（必填；trim 解析失败「role_id 格式错误」/≤0「role_id 无效」422）。"
							+ " 请求体 DTO UpdateDataRoleRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」；忽略未知键）："
							+ "permission（必填 Map，null/空「permission 不能为空」422；必含 shopmenu_alias_name，缺失/null「请选中角色菜单权限」422）、"
							+ "role_id（可选 Object，body 非 null 优先于 query role_id；两者皆无「未查询到更新数据」422；"
							+ "解析失败/≤0/与 path 不一致分别报「role_id 格式错误」/「role_id 无效」/「role_id 与路径不一致」422）、"
							+ "role_name（可选，有效值才更新主表）、role_source（可选，body 非空白优先于 query，缺省 platform）。"
							+ " 语种经 RequestLangTag：非默认语种主表不写 role_name，译文走 common_lang_mod updateLangData。"
							+ " distributor 运营类型按 JWT distributor_id 过滤（缺省 0）。"
							+ " @Transactional：selectList 无匹配「未查询到更新数据」422；逐行 updateById"
							+ "（permission JSON 序列化失败「权限数据格式错误」422；影响行 0「角色更新失败」422）+ 条件译文更新。"
							+ " 成功 data 为更新后角色行数组（通常 1 行），行恒 8 键：role_id/company_id/distributor_id/role_name/"
							+ "role_source/permission[JSON 解码]/created/updated[本次刷新]。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器/服务）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_roles UPDATE + 条件 common_lang_mod 译文更新**；无 Redis、无第三方网络。",
			operationId = "companys.roles.management.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新企业员工角色请求体（permission 必填；role_id 可经等价 query 提供；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRolesManagementUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "更新角色权限与名称",
															value =
																	"{\"role_id\":1,\"role_name\":\"运营专员\","
																			+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为更新后角色行数组（行恒 8 键）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / permission 不能为空 / 请选中角色菜单权限 / 未查询到更新数据 /"
								+ " role_id 格式错误 / role_id 无效 / role_id 与路径不一致 / 权限数据格式错误 / 角色更新失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRolesManagementUpdateSuccessEnvelopeDoc.class,
													CompanysRolesManagementUpdateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 行数组，行恒 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"role_id\":1,\"company_id\":100,"
															+ "\"distributor_id\":0,\"role_name\":\"运营专员\",\"role_source\":\"platform\","
															+ "\"permission\":{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]},"
															+ "\"created\":1700000000,\"updated\":1700000100}]}"),
									@ExampleObject(
											name = "fail-role-id-mismatch",
											summary = "body/query role_id 与 path 不一致（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"role_id 与路径不一致\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无匹配角色",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 jwt 属性空 / 服务 company_id 缺失/非法（原文不透出）→"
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
											name = "unauthorized-wrapped",
											summary = "控制器/服务 company_id 非法（code=401001）",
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
	@Activated(routeAlias = "roles.update")
	@PatchMapping(value = "/roles/management/{role_id}", name = "更新企业员工角色")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> updateDataRole(
			HttpServletRequest request,
			@Parameter(
							name = "role_id",
							in = ParameterIn.PATH,
							required = true,
							description = "角色 ID（path；trim 解析失败「role_id 格式错误」/≤0「role_id 无效」422；"
									+ "须与 body/query role_id 解析值一致）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("role_id") String roleId,
			@Parameter(
							name = "role_id",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色 ID（query 等价通道，body role_id 非 null 优先；两者皆无「未查询到更新数据」422）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "role_id", required = false) String queryRoleId,
			@Parameter(hidden = true) @FlexibleBody UpdateDataRoleRequest body,
			@Parameter(
							name = "role_source",
							in = ParameterIn.QUERY,
							required = false,
							description = "角色平台来源（query 等价通道，body role_source 非空白优先；缺省 platform）",
							example = "platform",
							schema = @Schema(type = "string"))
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

	@Operation(
			summary = "删除角色",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 写店铺日志（非 GET）。"
							+ " @Activated(routeAlias=roles.delete)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " jwt 属性空防御分支 → UnauthorizedException 固定英文句 → 401 包装 code=401001；"
							+ "jwt company_id 缺失/≤0 →「登录验证错误」422。"
							+ " path role_id（String；trim 后空/非数字/≤0 →「删除的数据不存在」422）。"
							+ " distributor 运营类型且 JWT distributor_id>0 时额外按 distributor_id 过滤。"
							+ " **关联拦截**：employee_rel_roles 按 company+role_id 计数>0 →「该角色有账号关联，不可删除」422。"
							+ " @Transactional **硬删除**：分页扫描（500/页）匹配行，逐行清理 common_lang_mod 全配置语种译文，"
							+ "再 DELETE companys_roles；首页空/影响行 0 →「删除的数据不存在」422。"
							+ " 成功 data 恒 1 键 status=true。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_roles 硬 DELETE + common_lang_mod 全语种译文删除**；"
							+ "DB 只读 employee_rel_roles 计数；无 Redis、无第三方网络。",
			operationId = "companys.roles.management.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（删除的数据不存在 / 该角色有账号关联，不可删除 / 登录验证错误）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRolesManagementDeleteSuccessEnvelopeDoc.class,
													CompanysRolesManagementDeleteActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-associated",
											summary = "角色有账号关联（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"该角色有账号关联，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无匹配角色",
											value = "{\"data\":{\"message\":\"删除的数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 jwt 属性空防御分支（原文不透出）→"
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
	@Activated(routeAlias = "roles.delete")
	@DeleteMapping(value = "/roles/management/{role_id}", name = "删除角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteDataRole(
			HttpServletRequest request,
			@Parameter(
							name = "role_id",
							in = ParameterIn.PATH,
							required = true,
							description = "角色 ID（String；trim 后空/非数字/≤0 →「删除的数据不存在」422；"
									+ "有账号关联 →「该角色有账号关联，不可删除」422）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("role_id") String roleId) {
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
