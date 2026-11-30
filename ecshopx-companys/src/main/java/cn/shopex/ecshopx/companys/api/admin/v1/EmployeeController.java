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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.dto.EmployeeAccountManagementListQuery;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysEmployeeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysEmployeeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysEmployeeUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysEmployeeUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.dto.EmployeeCreateRequest;
import cn.shopex.ecshopx.companys.dto.EmployeeUpdateRequest;
import cn.shopex.ecshopx.companys.service.employee.EmployeeCreateOrchestrationService;
import cn.shopex.ecshopx.companys.service.employee.EmployeeManagementDeleteService;
import cn.shopex.ecshopx.companys.service.employee.EmployeeManagementDetailService;
import cn.shopex.ecshopx.companys.service.employee.EmployeeManagementListService;
import cn.shopex.ecshopx.companys.service.employee.EmployeeUpdateOrchestrationService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.LinkedHashMap;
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
import org.springframework.util.StringUtils;

@Tag(name = "Companys 企业员工账号（管理端）", description = "企业员工账号的创建、列表、详情、修改与删除")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@RestController("companysAdminV1Employee")
@RequestMapping("/api/v1/account/management")
public class EmployeeController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final EmployeeCreateOrchestrationService employeeCreateOrchestrationService;
	private final EmployeeUpdateOrchestrationService employeeUpdateOrchestrationService;
	private final EmployeeManagementListService employeeManagementListService;
	private final EmployeeManagementDetailService employeeManagementDetailService;
	private final EmployeeManagementDeleteService employeeManagementDeleteService;

	public EmployeeController(
			EmployeeCreateOrchestrationService employeeCreateOrchestrationService,
			EmployeeUpdateOrchestrationService employeeUpdateOrchestrationService,
			EmployeeManagementListService employeeManagementListService,
			EmployeeManagementDetailService employeeManagementDetailService,
			EmployeeManagementDeleteService employeeManagementDeleteService) {
		this.employeeCreateOrchestrationService = employeeCreateOrchestrationService;
		this.employeeUpdateOrchestrationService = employeeUpdateOrchestrationService;
		this.employeeManagementListService = employeeManagementListService;
		this.employeeManagementDetailService = employeeManagementDetailService;
		this.employeeManagementDeleteService = employeeManagementDeleteService;
	}

	@Activated(routeAlias = "account.create")
	@PostMapping(name = "创建企业员工")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			HttpServletRequest request, @FlexibleBody EmployeeCreateRequest body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> data = employeeCreateOrchestrationService.execute(body, jwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DataPass(pathAlias = "account.list")
	@Activated(routeAlias = "account.list")
	@GetMapping(name = "获取企业员工信息列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getListData(
			HttpServletRequest request,
			@RequestParam(value = "operator_id", required = false) List<String> operatorId,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "username", required = false) String username,
			@RequestParam(value = "role_id", required = false) String roleId,
			@RequestParam(value = "page", required = false) Integer page,
			@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@RequestParam(value = "login_name", required = false) String loginName,
			@RequestParam(value = "payment_method", required = false) String paymentMethod,
			@RequestParam(value = "staff_type", required = false) String staffType,
			@RequestParam(value = "distributor_id", required = false) String distributorId,
			@RequestParam(value = "shop_code", required = false) String shopCode,
			@RequestParam(value = "shop_name", required = false) String shopName,
			@RequestParam(value = "is_disable", required = false) String isDisable,
			@RequestParam(value = "supplier_name", required = false) String supplierName,
			@RequestParam(value = "operator_type", required = false) String operatorType) {
		Map<String, Object> jwt = dualJwtClaimsForEmployeeRead(request);
		EmployeeAccountManagementListQuery query = new EmployeeAccountManagementListQuery();
		query.setOperatorId(operatorId);
		query.setMobile(mobile);
		query.setUsername(username);
		query.setRoleId(roleId);
		query.setPage(page);
		query.setPageSize(pageSize);
		query.setLoginName(loginName);
		query.setPaymentMethod(paymentMethod);
		query.setStaffType(staffType);
		query.setDistributorId(distributorId);
		query.setShopCode(shopCode);
		query.setShopName(shopName);
		query.setIsDisable(isDisable);
		query.setSupplierName(supplierName);
		query.setOperatorType(operatorType);
		int datapassBlock = parseDatapassBlock(request);
		String cc = request.getParameter("country_code");
		String requestLangTag = StringUtils.hasText(cc) ? cc.trim() : "zh-CN";
		Map<String, Object> data =
				employeeManagementListService.getListData(jwt, query, datapassBlock, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private int parseDatapassBlock(HttpServletRequest request) {
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Number n && n.intValue() != 0) {
			return 1;
		}
		if (Boolean.TRUE.equals(attr)) {
			return 1;
		}
		if (attr != null) {
			String t = attr.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return 1;
			}
		}
		String p = request.getParameter("x-datapass-block");
		if (p == null || p.trim().isEmpty() || "0".equals(p.trim()) || "false".equalsIgnoreCase(p.trim())) {
			return 0;
		}
		return 1;
	}

	@Operation(
			summary = "获取企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **双 JWT**（Operator 或 POS 会话；POS 无 operator_id 时以"
							+ " pos_store_account_id/id 填占位，均无 → 401 包装 401001）。"
							+ " 路径 operator_id：空白报「id必填」、非数字报「无效的 operator_id」（HTTP 200+422）；"
							+ "JWT company_id（snake/camel）缺失报「参数 company_id 错误」（200+422）。"
							+ " country_code 缺省 zh-CN（多语言切片：username/contact/split_ledger_info 从"
							+ " outside_item_multi_lang_mod_lang_{lang} 覆盖）。"
							+ " 查询 company_id+operator_id；**查无返回 data=[]**（成功空数组）。"
							+ " data=员工行 32 键上限：toRow 24 键（shop_ids/distributor_ids JSON 数组解析、非法 null）"
							+ "+ role_data（角色 8 键数组，role_id 升序，permission JSON 解析；distributor 非主账号"
							+ "仅匹配首店铺角色）+ self_delivery_staff 条件 7 键（distributor_id/shop_id/staff_attribute/"
							+ "staff_no/staff_type/payment_method/payment_fee；created/updated 被自配行覆盖）。"
							+ "只读无副作用。",
			operationId = "account.info",
			parameters = {
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语言标签（缺省 zh-CN；决定多语言覆盖表后缀）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=员工行（32 键上限见"
								+ " CompanysEmployeeDetailRow）或查无空数组 []；参数失败也走 HTTP 200："
								+ "data.status_code=422（id必填 / 无效的 operator_id / 参数 company_id 错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysEmployeeDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（基础 25 键全量 + role_data；自配条件键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"operator_id\":2,"
															+ "\"mobile\":\"13800138000\",\"login_name\":\"staff01\","
															+ "\"password\":null,\"eid\":null,\"passport_uid\":null,"
															+ "\"operator_type\":\"staff\",\"shop_ids\":[],"
															+ "\"distributor_ids\":[],\"company_id\":1,\"username\":\"张三\","
															+ "\"head_portrait\":null,\"regionauth_id\":0,"
															+ "\"split_ledger_info\":null,\"contact\":null,"
															+ "\"is_disable\":false,\"adapay_open_account_time\":null,"
															+ "\"dealer_parent_id\":null,\"is_dealer_main\":true,"
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"merchant_id\":0,\"is_merchant_main\":false,"
															+ "\"is_distributor_main\":false,"
															+ "\"role_data\":[{\"role_id\":3,\"company_id\":1,"
															+ "\"distributor_id\":0,\"role_name\":\"运营\","
															+ "\"role_source\":\"platform\",\"permission\":null,"
															+ "\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "operator_id 非数字（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"无效的 operator_id\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；双 JWT 均无/POS 占位 id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【account.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "account.info")
	@GetMapping(value = "/{operator_id}", name = "获取企业员工信息")
	public ResponseEntity<ApiResult<Object>> getInfoData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "员工账号 id（trim 解析 Long；空白报「id必填」、非数字报「无效的 operator_id」，均 HTTP 200+422；查无 data=[]）",
					required = true, example = "2")
					@PathVariable("operator_id") String operatorIdStr) {
		if (!StringUtils.hasText(operatorIdStr)) {
			throw new BadRequestException("id必填");
		}
		long targetOperatorId;
		try {
			targetOperatorId = Long.parseLong(operatorIdStr.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的 operator_id");
		}
		Map<String, Object> jwt = dualJwtClaimsForEmployeeRead(request);
		String cc = request.getParameter("country_code");
		String requestLangTag = StringUtils.hasText(cc) ? cc.trim() : "zh-CN";
		Map<String, Object> row =
				employeeManagementDetailService.getInfoData(jwt, targetOperatorId, requestLangTag);
		return ResponseEntity.ok(
				row == null ? ApiResult.ok(Collections.emptyList()) : ApiResult.ok(row));
	}

	/**
	 * POS JWT 无 operator_id；列表服务仍 require 该 claim。收银只读场景用 pos_store_account_id 填占位，
	 * 不走 distributor/staff 分支。
	 */
	private static Map<String, Object> dualJwtClaimsForEmployeeRead(HttpServletRequest request) {
		Map<String, Object> raw = DualJwtSupport.claims(request);
		if (raw == null || raw.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		if (!DualJwtSupport.isPosSession(request)) {
			return raw;
		}
		Map<String, Object> jwt = new LinkedHashMap<>(raw);
		if (DualJwtSupport.longClaim(jwt, "operator_id") == null) {
			Long posId = DualJwtSupport.longClaim(jwt, "pos_store_account_id");
			if (posId == null) {
				posId = DualJwtSupport.longClaim(jwt, "id");
			}
			if (posId == null || posId <= 0L) {
				throw new UnauthorizedException(
						"Failed to authenticate because of bad credentials or an invalid authorization header.");
			}
			jwt.put("operator_id", posId);
		}
		return jwt;
	}

	@Operation(
			summary = "更改企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/空经 unauthorized=true 包装为 401001）。"
							+ " 路径 operator_id 非数字报「无效的 operator_id」（HTTP 200+422）；"
							+ "JWT company_id/operator_id 缺失报「缺少企业或账号信息」。"
							+ " 双通道：@FlexibleBody DTO（EmployeeUpdateRequest，未知键忽略；**body 缺省按空 DTO**，"
							+ "仍会重置 regionauth_id=0 并刷新 updated）。"
							+ " 校验：password 复杂度（≥8 位两类组合）；operator_type=distributor 分支——平台 JWT 逐店"
							+ "主账号冲突「店铺【{name}】已经有超级管理员！」并置 is_distributor_main=1，distributor JWT "
							+ "非主账号须恰 1 店铺+至少 1 角色（「必须关联一个店铺！」「至少关联一个角色！」）、"
							+ "当前账号查无「没有账号信息」、merchant_id 取当前账号值；**distributor JWT 恒忽略 distributor_ids**。"
							+ " operator_type=self_delivery_staff 分支——5 键必填（配送员类型/编号/属性/结算方式/费用必填）、"
							+ "编号公司内查重「配送员编号已存在！」、platform 类型追加自营店、非 distributor JWT 须关联店铺；"
							+ "费用 ×100 存分。**operator_type 入参仅编排分支不改库值**。"
							+ " 落库：查无「请选择要修改的账号」、跨公司「无权操作该账号」（200+403）；"
							+ "手机号/账号名按类型查重（该手机号已被使用/该账号名已被使用；库中已有登录名忽略入参）；"
							+ "密码 bcrypt；regionauth_id 缺省写 0；role_id 非 null 删除重建绑定；"
							+ "self_delivery_staff 更新自配行。查无更新行「未查询到更新数据」。"
							+ " 副作用（事务）：更新 operators/角色/自配行 + 多语言同步；**afterCommit** 置黑名单 token 缓存"
							+ "+ 员工用户同步（synctype=update）。成功 data=更新后账号 25 键（is_* 转 0/1）。",
			operationId = "account.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"更新字段（15 键均可选；self_delivery_staff 分支 5 键必填；未知键忽略；"
											+ "JSON 与表单/同名 query 等价）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysEmployeeUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update-basic",
														summary = "改姓名/手机号/角色",
														value =
																"{\"username\":\"张三\",\"mobile\":\"13800138000\",\"role_id\":[\"3\"]}"),
												@ExampleObject(
														name = "update-delivery-staff",
														summary = "自配员工（5 键必填 + 店铺关联）",
														value =
																"{\"operator_type\":\"self_delivery_staff\",\"staff_type\":\"distributor\",\"staff_no\":\"SD001\",\"staff_attribute\":\"full_time\",\"payment_method\":\"monthly\",\"payment_fee\":100,\"distributor_ids\":[{\"distributor_id\":12,\"name\":\"示例店铺\"}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=账号 25 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无效的 operator_id / 缺少企业或账号信息 /"
								+ " 密码至少8位以上… / 店铺【…】已经有超级管理员！/ 必须关联一个店铺！/ 至少关联一个角色！/"
								+ " 没有账号信息 / 配送员类型必填 等 5 键 / 配送员编号已存在！/ 请选择要修改的账号 /"
								+ " 该手机号已被使用 / 该账号名已被使用 / 未查询到更新数据）或 403（无权操作该账号）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysEmployeeUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 25 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"operator_id\":2,"
															+ "\"company_id\":1,\"mobile\":\"13800138000\","
															+ "\"login_name\":\"staff01\",\"username\":\"张三\","
															+ "\"head_portrait\":null,\"password\":null,"
															+ "\"operator_type\":\"staff\",\"eid\":null,\"passport_uid\":null,"
															+ "\"shopex_bind_account\":null,\"distributor_ids\":[],"
															+ "\"shop_ids\":[],\"regionauth_id\":0,\"contact\":null,"
															+ "\"split_ledger_info\":null,\"adapay_open_account_time\":null,"
															+ "\"merchant_id\":0,\"dealer_parent_id\":null,"
															+ "\"is_dealer_main\":1,\"is_distributor_main\":0,"
															+ "\"is_merchant_main\":0,\"is_disable\":0,"
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-password",
											summary = "密码复杂度不足（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "跨公司越权（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权操作该账号\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【account.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 DTO 绑定失败（类型不匹配）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "account.update")
	@PatchMapping(value = "/{operator_id}", name = "更改企业员工信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "员工账号 id（trim 解析 Long；非数字报「无效的 operator_id」HTTP 200+422）",
					required = true, example = "2")
					@PathVariable("operator_id") String operatorIdStr,
			@Parameter(hidden = true)
					@FlexibleBody EmployeeUpdateRequest body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long operatorId;
		try {
			operatorId = Long.parseLong(operatorIdStr.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的 operator_id");
		}
		if (body == null) {
			body = new EmployeeUpdateRequest();
		}
		Map<String, Object> data = employeeUpdateOrchestrationService.execute(body, jwt, operatorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/空经 unauthorized=true 包装为 401001，"
							+ "控制器抛固定英文文案亦被替换为 Unable to authenticate user.）。"
							+ " 路径 operator_id：空白报「id必填」、非数字报「无效的 operator_id」（HTTP 200+422）；"
							+ "JWT company_id/operator_id（snake 或 camel）缺失报「缺少企业或账号信息」（200+422）。"
							+ " 业务：按 operator_id+company_id 查账号，查无报「请选择要删除的账号」（200+422）；"
							+ "行 company_id 与 JWT 不符报「无权操作该账号」（**HTTP 200 + data.status_code=403**）。"
							+ " 副作用（事务）：self_delivery_staff 类型先删自配员工行；删 employee_rel_roles 绑定"
							+ "（**删除数 <1 报「删除账号失败」回滚**）；删 operators 行；**事务提交后**发布员工用户同步"
							+ "（synctype=delete，含 mobile）；dealer 类型另记 adapay 操作日志（merchant+dealer 双条，"
							+ "子账号用 dealer_parent_id）。成功 data 恒为空数组 []。",
			operationId = "account.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=[]（恒空数组）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（id必填 / 无效的 operator_id /"
								+ " 缺少企业或账号信息 / 请选择要删除的账号 / 删除账号失败）或 403（无权操作该账号）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysEmployeeDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "账号不存在（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请选择要删除的账号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "跨公司越权（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权操作该账号\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【account.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "account.delete")
	@DeleteMapping(value = "/{operator_id}", name = "删除企业员工信息")
	public ResponseEntity<ApiResult<Object>> deleteData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "员工账号 id（trim 解析 Long；空白报「id必填」、非数字报「无效的 operator_id」，均 HTTP 200+422）",
					required = true, example = "2")
					@PathVariable("operator_id") String operatorId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		employeeManagementDeleteService.deleteData(operatorId, jwt);
		return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
	}
}
