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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeDetailService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseEmployeeExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.dto.EmployeeAdminExportQuery;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.web.DatapassBlockResolver;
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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeCreateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeUpdateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EmployeeUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-企业员工", description = "企业员工增删改查/导出（employee purchase employee）")
@RestController("employeepurchaseEmployeeAdminV1")
@RequestMapping("/api/v1")
public class EmployeeController {

	private final EmployeeCreateService employeeCreateService;
	private final EmployeeListService employeeListService;
	private final EmployeePurchaseEmployeeExportFacadeService exportFacadeService;
	private final EmployeeDetailService employeeDetailService;

	public EmployeeController(
			EmployeeCreateService employeeCreateService,
			EmployeeListService employeeListService,
			EmployeePurchaseEmployeeExportFacadeService exportFacadeService,
			EmployeeDetailService employeeDetailService) {
		this.employeeCreateService = employeeCreateService;
		this.employeeListService = employeeListService;
		this.exportFacadeService = exportFacadeService;
		this.employeeDetailService = employeeDetailService;
	}

	@Operation(
			summary = "获取企业员工列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "query：page/pageSize 必填（page<1 → 422「分页参数错误」；pageSize<1 或 >100 → 422「每页显示数量最大100」）；"
							+ "mobile/account/email/member_mobile/enterprise_id/distributor_id 可选过滤；x-datapass-block 脱敏开关（真值 → name/mobile/member_mobile 脱敏，原样回显 data.datapass_block，缺省 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 total_count + list（员工行 19 键，name/mobile 解密）+ datapass_block。"
							+ "副作用：无写库（只读 countList/selectListPage + 门店名 lookup + 解密/脱敏）。"
							+ "@Activated(employeepurchase.employee.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.employee.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count + list（员工行 19 键）+ datapass_block。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分页参数错误 / 每页显示数量最大100）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list + datapass_block）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"name\":\"张三\","
															+ "\"mobile\":\"13800000000\",\"account\":\"emp001\",\"email\":\"emp@example.com\",\"auth_code\":\"\","
															+ "\"enterprise_id\":1,\"user_id\":0,\"member_mobile\":\"13900000000\",\"created\":1700000000,"
															+ "\"updated\":1700000000,\"disabled\":false,\"enterprise_sn\":\"ENT001\",\"enterprise_name\":\"示例企业\","
															+ "\"auth_type\":\"mobile\",\"distributor_name\":\"示例门店\"}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employee.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据脱敏开关（服务层读取；真值 → name/mobile/member_mobile 脱敏；原样回显 data.datapass_block，缺省 0）",
			schema = @Schema(type = "string"), example = "0")
	@Activated(routeAlias = "employeepurchase.employee.list")
	@GetMapping(value = "/employees", name = "获取企业员工列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
					description = "页码（必填，≥1；<1 → 422「分页参数错误」）",
					schema = @Schema(type = "integer", format = "int32"), example = "1")
					@RequestParam("page") int page,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
					description = "每页条数（必填，1-100；>100 → 422「每页显示数量最大100」）",
					schema = @Schema(type = "integer", format = "int32"), example = "20")
					@RequestParam("pageSize") int pageSize,
			@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
					description = "员工手机号过滤", schema = @Schema(type = "string"), example = "13800000000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(in = ParameterIn.QUERY, name = "account", required = false,
					description = "账号过滤", schema = @Schema(type = "string"), example = "emp001")
					@RequestParam(value = "account", required = false) String account,
			@Parameter(in = ParameterIn.QUERY, name = "email", required = false,
					description = "邮箱过滤", schema = @Schema(type = "string"), example = "emp@example.com")
					@RequestParam(value = "email", required = false) String email,
			@Parameter(in = ParameterIn.QUERY, name = "member_mobile", required = false,
					description = "会员手机号过滤", schema = @Schema(type = "string"), example = "13900000000")
					@RequestParam(value = "member_mobile", required = false) String member_mobile,
			@Parameter(in = ParameterIn.QUERY, name = "enterprise_id", required = false,
					description = "企业 ID 过滤", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "enterprise_id", required = false) String enterprise_id,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "门店 ID 过滤", schema = @Schema(type = "string"), example = "0")
					@RequestParam(value = "distributor_id", required = false) String distributor_id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data =
				employeeListService.getList(
						page,
						pageSize,
						mobile,
						account,
						email,
						member_mobile,
						enterprise_id,
						distributor_id,
						operatorJwt,
						request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "路径 employeeId：空白/非正/非数字 → 无匹配 → data=[]；命中 → 员工行（15 键）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：命中 → 15 键行；未命中 → []。"
							+ "只读查询。@Activated(employeepurchase.employee.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.employee.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 → 员工行（15 键）/未命中 → []。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "命中员工（data 15 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"name\":\"张三\",\"mobile\":\"13800000000\",\"enterprise_id\":1,"
															+ "\"user_id\":0,\"created\":1700000000,\"updated\":1700000000,\"disabled\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未命中员工（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employee.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.employee.info")
	@GetMapping(value = "/employee/{employeeId}", name = "获取企业员工信息")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "employeeId",
							required = true,
							description = "员工 ID（空白/非正/非数字 → 无匹配 → data=[]）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("employeeId") String employeeId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object data = employeeDetailService.getInfoData(employeeId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "添加企业员工",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：name 必填（空白 → 422「姓名必填」）；enterprise_id 必填（不存在 → 422「企业不存在」；未开启员工校验 → 422「该企业不需要添加员工」）；"
							+ "mobile/account/email/auth_code 按企业 authType 分支校验（qr_code/mobile → 手机号；email → 邮箱；account → 账号+密码；非法/重复 → 422）；member_mobile/disabled 可选。"
							+ "company_id/distributor_id/operator_id 由 JWT 注入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即新增员工行（15 键）。"
							+ "副作用：插入 employees 行。@Activated(employeepurchase.employee.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.employee.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加企业员工入参（@FlexibleBody；name、enterprise_id 必填，其余按企业 authType）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"张三\",\"enterprise_id\":1,\"mobile\":\"13800000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即新增员工行（15 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（姓名必填 / 企业不存在 / 该企业不需要添加员工 / 验证类型有误！ / 请填写正确的手机号 / 手机号已经存在 / 请填写邮箱 / 请填写正确的邮箱 / 邮箱已经存在 / 请填写账号密码 / 账号已经存在 / distributor_id 无效）/ 403（未激活）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（data 15 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"name\":\"张三\",\"mobile\":\"13800000000\",\"enterprise_id\":1,"
															+ "\"user_id\":0,\"created\":1700000000,\"updated\":1700000000,\"disabled\":false}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "姓名必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"姓名必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employee.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.employee.create")
	@PostMapping(value = "/employee", name = "添加企业员工")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = employeeCreateService.create(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "路径 employeeId：空白/非正 → BadRequestException → 200 嵌入 422「employeeId 无效」；非数字按文本匹配（无匹配 → 422「未查询到更新数据」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：name/mobile/account/auth_code/email 均可选（仅 present 且非 null 时更新）；company_id/distributor_id/operator_id 由 JWT 注入。"
							+ "员工不存在/更新 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即更新后的员工行（15 键）。@Activated(employeepurchase.employee.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.employee.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新企业员工入参（@FlexibleBody；name/mobile/account/auth_code/email 均可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"张三\",\"mobile\":\"13800000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即更新后的员工行（15 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（employeeId 无效 / 未查询到更新数据）/ 403（未激活）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 15 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"name\":\"张三\",\"mobile\":\"13800000000\",\"enterprise_id\":1,"
															+ "\"user_id\":0,\"created\":1700000000,\"updated\":1700000000,\"disabled\":false}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employee.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.employee.update")
	@PutMapping(value = "/employee/{employeeId}", name = "更新企业员工信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(
							in = ParameterIn.PATH,
							name = "employeeId",
							required = true,
							description = "员工 ID（空白/非正 → 422「employeeId 无效」；非数字按文本匹配）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("employeeId") String employeeId,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = employeeCreateService.updateOneBy(employeeId, merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "路径 employeeId：**幂等删除**——空白/非正/非数字 → 无匹配仍 status:true（不报客户端错误）；命中按 company_id + employeeId 删除。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：删除 employees 行。@Activated(employeepurchase.employee.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.employee.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employee.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.employee.delete")
	@DeleteMapping(value = "/employee/{employeeId}", name = "删除企业员工信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(
							in = ParameterIn.PATH,
							name = "employeeId",
							required = true,
							description = "员工 ID（幂等：空白/非正/非数字 → 无匹配仍 status:true）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("employeeId") String employeeId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = employeeCreateService.deleteByCompanyAndEmployeeId(employeeId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导出企业员工信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "6 个 query 过滤参数：mobile/account/email/member_mobile/enterprise_id/distributor_id（均可选）；"
							+ "脱敏开关 x-datapass-block（query）或 X-Datapass-Block（header），真值 → 导出脱敏。"
							+ "countForExport ≤0 → 422「导出有误,暂无数据导出」；>15000 → 422「导出有误，最高导出15000条数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean，异步导出受理，非即时二进制下载）。"
							+ "副作用：submitExport 提交异步导出任务（结果经导出中心异步产出）。"
							+ "@Activated(employeepurchase.employees.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.employees.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（异步导出受理）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（导出有误,暂无数据导出 / 导出有误，最高导出15000条数据）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EmployeeExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "暂无数据导出（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过 15000 条（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误，最高导出15000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.employees.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据脱敏开关（query；真值 → 导出脱敏；与 X-Datapass-Block header 任一真值即生效）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "X-Datapass-Block", required = false,
			description = "数据脱敏开关（header；真值 → 导出脱敏；与 x-datapass-block query 任一真值即生效）",
			schema = @Schema(type = "string"), example = "0")
	@Activated(routeAlias = "employeepurchase.employees.export")
	@GetMapping(value = "/employees/export", name = "导出企业员工信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
					description = "员工手机号过滤", schema = @Schema(type = "string"), example = "13800000000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(in = ParameterIn.QUERY, name = "account", required = false,
					description = "账号过滤", schema = @Schema(type = "string"), example = "emp001")
					@RequestParam(value = "account", required = false) String account,
			@Parameter(in = ParameterIn.QUERY, name = "email", required = false,
					description = "邮箱过滤", schema = @Schema(type = "string"), example = "emp@example.com")
					@RequestParam(value = "email", required = false) String email,
			@Parameter(in = ParameterIn.QUERY, name = "member_mobile", required = false,
					description = "会员手机号过滤", schema = @Schema(type = "string"), example = "13900000000")
					@RequestParam(value = "member_mobile", required = false) String member_mobile,
			@Parameter(in = ParameterIn.QUERY, name = "enterprise_id", required = false,
					description = "企业 ID 过滤", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "enterprise_id", required = false) String enterprise_id,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "门店 ID 过滤", schema = @Schema(type = "string"), example = "0")
					@RequestParam(value = "distributor_id", required = false) String distributor_id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long operatorId = readOptionalOperatorIdForExport(ud);
		EmployeeAdminExportQuery query =
				employeeListService.resolveAdminExportQuery(mobile, account, email, member_mobile, enterprise_id,
						distributor_id, operatorJwt);
		long count = employeeListService.countForExport(query);
		if (count <= 0) {
			throw new ResourceException("导出有误,暂无数据导出");
		}
		if (count > 15000) {
			throw new ResourceException("导出有误，最高导出15000条数据");
		}
		boolean datapassBlock = DatapassBlockResolver.isBlocked(request);
		exportFacadeService.submitExport(query, operatorId, datapassBlock);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static long readOptionalOperatorIdForExport(Map<?, ?> ud) {
		Object v = ud.get("operator_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
