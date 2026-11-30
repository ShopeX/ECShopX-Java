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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.distribution.service.DistributorSalesmanRoleReadService;
import cn.shopex.ecshopx.distribution.service.DistributorSalesmanRoleWriteService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionSalespersonRoleDeleteSuccessEnvelopeDoc;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@Tag(name = "管理端-门店角色", description = "门店（导购员）角色增删改查（distribution salesperson role）")
@AdminAuth
@ShopLog
@RestController("distributionAdminV1DistributorSalespersonRole")
@RequestMapping("/api/v1/distributor/salesperson/role")
public class DistributorSalespersonRoleController {

	private final DistributorSalesmanRoleWriteService distributorSalesmanRoleWriteService;
	private final DistributorSalesmanRoleReadService distributorSalesmanRoleReadService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public DistributorSalespersonRoleController(
			DistributorSalesmanRoleWriteService distributorSalesmanRoleWriteService,
			DistributorSalesmanRoleReadService distributorSalesmanRoleReadService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.distributorSalesmanRoleWriteService = distributorSalesmanRoleWriteService;
		this.distributorSalesmanRoleReadService = distributorSalesmanRoleReadService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "distribution.salesperson.role.list")
	@GetMapping(name = "获取门店角色列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRoleList(
			HttpServletRequest request,
			@RequestParam(name = "page", defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "10") int pageSize) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		if (page < 1 || pageSize < 1) {
			throw new BadRequestException("参数错误");
		}

		Map<String, Object> data = distributorSalesmanRoleReadService.getRoleList(companyId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取门店角色",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException「company_id 无效」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "路径 salesmanRoleId（String，tryParsePathSalesmanRoleId）：空白/非数值/≤0 → data=[]；角色不存在 → data=[]；命中 → data=角色行（恒 4 键）。"
							+ "rule_ids 非数组/解析失败 → ResourceException「rule_ids 数据异常」→ 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：4 键角色行（salesman_role_id/company_id/role_name/rule_ids 数组）或 []（空数组）。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）。@Activated(distribution.salesperson.role.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.salesperson.role.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 4 键角色行（命中）或 []（路径 id 无效/角色不存在）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / rule_ids 数据异常）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSalespersonRoleGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionSalespersonRoleGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "命中角色（data 4 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"salesman_role_id\":1,\"company_id\":1,"
															+ "\"role_name\":\"店长\",\"rule_ids\":[1,2]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "路径 id 无效/角色不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesperson.role.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesperson.role.get")
	@GetMapping(value = "/{salesmanRoleId}", name = "获取门店角色")
	public ResponseEntity<ApiResult<Object>> getRoleInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "salesmanRoleId",
							required = true,
							description = "门店角色 ID（数字字符串；空白/非数值/≤0 或角色不存在 → data=[]）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("salesmanRoleId") String salesmanRoleId) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		OptionalLong roleIdOpt = tryParsePathSalesmanRoleId(salesmanRoleId);
		if (roleIdOpt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		Optional<Map<String, Object>> row =
				distributorSalesmanRoleReadService.getRoleInfo(companyId, roleIdOpt.getAsLong());
		if (row.isPresent()) {
			return ResponseEntity.ok(ApiResult.ok(row.get()));
		}
		return ResponseEntity.ok(ApiResult.ok(List.of()));
	}

	@Activated(routeAlias = "distribution.salesperson.role.create")
	@PostMapping(name = "保存门店角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> createRole(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		String roleName = normalizeRoleName(body == null ? null : body.get("role_name"));
		if (!StringUtils.hasText(roleName)) {
			throw new BadRequestException(resolveRoleNotEmptyMessage(request));
		}
		JsonNode ruleIdsNode = normalizeRuleIdsToArrayNode(body == null ? null : body.get("rule_ids"));

		Map<String, Object> data = distributorSalesmanRoleWriteService.createRole(companyId, roleName, ruleIdsNode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "修改门店角色",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException「company_id 无效」→ 200 嵌入 422；路径 salesmanRoleId 无效（parsePathSalesmanRoleId）→ BadRequestException「参数错误」→ 200 嵌入 422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：role_name 必填（trim 非空；空白 → BadRequestException「门店角色不能为空」/en「Store role cannot be empty」→ 200 嵌入 422）；rule_ids 可选数组（非数组 → 空数组）。"
							+ "角色不存在 → ResourceException「未查询到更新数据」/en「No update data found」→ 200 嵌入 422；rule_ids 序列化失败 →「rule_ids 数据异常」→ 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后角色行（恒 4 键 salesman_role_id/company_id/role_name/rule_ids）。"
							+ "副作用：按 company_id + salesman_role_id 更新 role_name/rule_ids。@Activated(distribution.salesperson.role.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.salesperson.role.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "修改入参（@FlexibleBody；role_name 必填，rule_ids 可选数组）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionSalespersonRoleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"role_name\":\"店长\",\"rule_ids\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后角色行（4 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：company_id 无效 / 参数错误 / 门店角色不能为空 / 未查询到更新数据 / rule_ids 数据异常。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSalespersonRoleUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionSalespersonRoleUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后角色行（4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"salesman_role_id\":1,\"company_id\":1,"
															+ "\"role_name\":\"店长\",\"rule_ids\":[1,2]}}"),
									@ExampleObject(
											name = "fail-role-name",
											summary = "role_name 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"门店角色不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "角色不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesperson.role.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesperson.role.update")
	@PutMapping(value = "/{salesmanRoleId}", name = "修改门店角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateRole(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "salesmanRoleId",
							required = true,
							description = "门店角色 ID（数字字符串；空白/非数值/≤0 → 200 嵌入 422「参数错误」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("salesmanRoleId") String salesmanRoleId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		long roleId = parsePathSalesmanRoleId(salesmanRoleId);

		String roleName = normalizeRoleName(body == null ? null : body.get("role_name"));
		if (!StringUtils.hasText(roleName)) {
			throw new BadRequestException(resolveRoleNotEmptyMessage(request));
		}
		JsonNode ruleIdsNode = normalizeRuleIdsToArrayNode(body == null ? null : body.get("rule_ids"));

		Map<String, Object> data = distributorSalesmanRoleWriteService.updateRole(
				companyId, roleId, roleName, ruleIdsNode, resolveNoUpdateDataFoundMessage(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除门店角色",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException「company_id 无效」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "路径 salesmanRoleId（String，tryParsePathSalesmanRoleId）：空白/非数值/≤0 → OptionalLong.empty → **no-op 仍 status:true**（删除 0 行）；"
							+ "有效 → 按 company_id + salesman_role_id 删除 distribution_distributor_salesman_role 行。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：删除门店角色行（无操作日志）。@Activated(distribution.salesperson.role.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.salesperson.role.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（路径 id 无效亦 no-op 成功）。"
								+ "company_id 无效也走 HTTP 200：Dingo data.status_code=422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSalespersonRoleDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionSalespersonRoleDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesperson.role.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesperson.role.delete")
	@DeleteMapping(value = "/{salesmanRoleId}", name = "删除门店角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> delRole(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "salesmanRoleId",
							required = true,
							description = "门店角色 ID（数字字符串；空白/非数值/≤0 → no-op 仍 status:true）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("salesmanRoleId") String salesmanRoleId) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		OptionalLong roleIdOpt = tryParsePathSalesmanRoleId(salesmanRoleId);
		distributorSalesmanRoleWriteService.delRole(companyId, roleIdOpt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private JsonNode normalizeRuleIdsToArrayNode(Object raw) {
		if (raw instanceof List<?>) {
			return objectMapper.valueToTree(raw);
		}
		return objectMapper.getNodeFactory().arrayNode();
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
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

	private String resolveRoleNotEmptyMessage(HttpServletRequest request) {
		String lang = RequestLangTag.current(langueProperties);
		if (lang != null && lang.toLowerCase().contains("en")) {
			return "Store role cannot be empty";
		}
		return "门店角色不能为空";
	}

	private String resolveNoUpdateDataFoundMessage(HttpServletRequest request) {
		String lang = RequestLangTag.current(langueProperties);
		if (lang != null && lang.toLowerCase().contains("en")) {
			return "No update data found";
		}
		return "未查询到更新数据";
	}

	private static long parsePathSalesmanRoleId(String salesmanRoleId) {
		OptionalLong parsed = tryParsePathSalesmanRoleId(salesmanRoleId);
		if (parsed.isEmpty()) {
			throw new BadRequestException("参数错误");
		}
		return parsed.getAsLong();
	}

	/**
	 * Same numeric rules as {@link #parsePathSalesmanRoleId} but returns empty when invalid — used by {@code getRoleInfo}
	 * no row yields {@code data: []}; path segments remain string keys (including non-numeric segments).
	 */
	private static OptionalLong tryParsePathSalesmanRoleId(String salesmanRoleId) {
		if (!StringUtils.hasText(salesmanRoleId)) {
			return OptionalLong.empty();
		}
		try {
			long id = Long.parseLong(salesmanRoleId.trim());
			if (id <= 0L) {
				return OptionalLong.empty();
			}
			return OptionalLong.of(id);
		} catch (NumberFormatException ex) {
			return OptionalLong.empty();
		}
	}

	private static String normalizeRoleName(Object raw) {
		if (raw == null) {
			return "";
		}
		if (raw instanceof Number n) {
			if (n.longValue() == 0L) {
				return "";
			}
			return Long.toString(n.longValue());
		}
		if (raw instanceof String s) {
			return s.trim();
		}
		throw new BadRequestException("参数错误");
	}
}
