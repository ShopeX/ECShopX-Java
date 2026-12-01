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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseDeleteService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseInfoService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseListService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseQrcodeService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseSendTestEmailService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseCreateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseQrcodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseSendTestEmailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseSendTestEmailBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseSendTestEmailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseSortBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseSortSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseStatusBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.EnterpriseStatusSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
@Tag(name = "管理端-企业", description = "企业白名单增删改查/状态/小程序码（employee purchase enterprise）")
@RestController("employeepurchaseEnterpriseAdminV1")
@RequestMapping("/api/v1")
public class EnterpriseController {

	private static final String[] ENTERPRISE_UPDATE_FIELD_KEYS = {
		"name",
		"enterprise_sn",
		"logo",
		"auth_type",
		"sort",
		"relay_host",
		"smtp_port",
		"email_user",
		"email_password",
		"email_suffix",
		"qr_code_bg_image",
		"is_employee_check_enabled"
	};

	private final EnterpriseCreateService enterpriseCreateService;
	private final EnterpriseSendTestEmailService enterpriseSendTestEmailService;
	private final EnterpriseListService enterpriseListService;
	private final EnterpriseQrcodeService enterpriseQrcodeService;
	private final EnterpriseInfoService enterpriseInfoService;
	private final EnterpriseDeleteService enterpriseDeleteService;

	public EnterpriseController(
			EnterpriseCreateService enterpriseCreateService,
			EnterpriseSendTestEmailService enterpriseSendTestEmailService,
			EnterpriseListService enterpriseListService,
			EnterpriseQrcodeService enterpriseQrcodeService,
			EnterpriseInfoService enterpriseInfoService,
			EnterpriseDeleteService enterpriseDeleteService) {
		this.enterpriseCreateService = enterpriseCreateService;
		this.enterpriseSendTestEmailService = enterpriseSendTestEmailService;
		this.enterpriseListService = enterpriseListService;
		this.enterpriseQrcodeService = enterpriseQrcodeService;
		this.enterpriseInfoService = enterpriseInfoService;
		this.enterpriseDeleteService = enterpriseDeleteService;
	}

	@Operation(
			summary = "添加企业",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道：name/enterprise_sn/auth_type/sort 恒必填"
							+ "（空 → 422「名称不能为空」/「企业编码不能为空」/「登录类型不能为空」；sort 缺失/非整数/越界 → 422「填写的排序编号超出范围」）；"
							+ "auth_type=email 时 relay_host/smtp_port/email_user/email_password/email_suffix 必填（对应 422 文案）；logo/qr_code_bg_image 可选；"
							+ "is_employee_check_enabled 被 auth_type 覆盖（mobile/account→true，email→false，qr_code 沿用）；同公司 name/enterprise_sn/email_suffix 重复 → 422「XX不能重复」。"
							+ "company_id/distributor_id/operator_id 由 JWT 注入。**成功为标准 ApiResult {code:200,msg:success,data}**，data 即新增企业行（14 基础键；email 认证另含 5 SMTP 键，email_password 恒掩码）。"
							+ "副作用（@Transactional）：INSERT employee_purchase_enterprises +（email）INSERT enterprise_email_box。"
							+ "@Activated(employeepurchase.enterprise.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加企业入参（@FlexibleBody；name/enterprise_sn/auth_type/sort 必填，email 认证另需 5 SMTP 字段）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EnterpriseCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"auth_type\":\"mobile\",\"sort\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即新增企业行（14 基础键；email 认证另含 5 SMTP 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（名称不能为空 / 企业编码不能为空 / 登录类型不能为空 / 填写的排序编号超出范围 /"
								+ " SMTP服务器不能为空 / 邮箱端口号不能为空 / 请填写正确的发件邮箱 / 邮箱密码不能为空 / 收件邮箱后缀不能为空 / 企业名称不能重复 / 企业编码不能重复 / 企业收件邮箱后缀不能重复）/ 403（未激活）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（mobile 认证，data 14 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"qr_code_bg_image\":null,"
															+ "\"is_employee_check_enabled\":true,\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"logo\":null,"
															+ "\"auth_type\":\"mobile\",\"disabled\":false,\"sort\":0,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "企业名称不能重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业名称不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.add】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（create 内 DB 异常多被包装为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.enterprise.add")
	@PostMapping(value = "/enterprise", name = "添加企业")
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
		Map<String, Object> data = enterpriseCreateService.create(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新企业",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "路径 enterpriseId：空白/非数字/≤0/不存在/更新 0 行 → 422「未查询到更新数据」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道；仅取 12 键白名单（ENTERPRISE_UPDATE_FIELD_KEYS）："
							+ "name/enterprise_sn/auth_type/sort 恒必填（validateParams，对应 422 文案）；auth_type=email 时 relay_host/smtp_port/email_user/email_password/email_suffix 必填；"
							+ "email_password 传掩码 ****** 沿用库中原密码（原密码缺失 → 422「邮箱密码已失效，请重新输入」）；logo/qr_code_bg_image/is_employee_check_enabled 可选；同公司 name/sn/email_suffix 重复 → 422「XX不能重复」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即更新后企业行（14 基础键；email 认证另含 5 SMTP 键，email_password 恒掩码）。"
							+ "副作用（@Transactional）：UPDATE employee_purchase_enterprises +（email）saveRelEmailBox。"
							+ "@Activated(employeepurchase.enterprise.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新企业入参（@FlexibleBody；12 键白名单，name/enterprise_sn/auth_type/sort 必填，email 认证另需 5 SMTP 字段；字段集同添加企业）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EnterpriseCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"auth_type\":\"mobile\",\"sort\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即更新后企业行（14 基础键；email 认证另含 5 SMTP 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未查询到更新数据 / 名称不能为空 / 企业编码不能为空 / 登录类型不能为空 / 填写的排序编号超出范围 /"
								+ " SMTP服务器不能为空 / 邮箱端口号不能为空 / 请填写正确的发件邮箱 / 邮箱密码不能为空 / 收件邮箱后缀不能为空 / 邮箱密码已失效，请重新输入 / 企业名称不能重复 / 企业编码不能重复 / 企业收件邮箱后缀不能重复）/ 403（未激活）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（mobile 认证，data 14 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"qr_code_bg_image\":null,"
															+ "\"is_employee_check_enabled\":true,\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"logo\":null,"
															+ "\"auth_type\":\"mobile\",\"disabled\":false,\"sort\":0,\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-password",
											summary = "邮箱密码已失效（嵌入 422）",
											value = "{\"data\":{\"message\":\"邮箱密码已失效，请重新输入\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.update】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（updateEnterprise 内 DB 异常多被包装为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.enterprise.update")
	@PutMapping(value = "/enterprise/{enterpriseId}", name = "更新企业")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "enterpriseId",
							required = true,
							description = "企业 ID（数字字符串；空白/非数字/≤0/不存在 → 422「未查询到更新数据」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("enterpriseId") String enterpriseId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		LinkedHashMap<String, Object> whitelist = new LinkedHashMap<>();
		for (String k : ENTERPRISE_UPDATE_FIELD_KEYS) {
			if (merged.containsKey(k)) {
				whitelist.put(k, merged.get(k));
			}
		}
		Map<String, Object> data = enterpriseCreateService.updateEnterprise(enterpriseId, whitelist, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删企业",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 enterpriseId（**无请求体**）：该企业仍有员工 → 422「请先删除该企业的员工」；id 空白/非数字/不存在 → 不删除仍 status:true（幂等）；DB 删除异常 → 422「删除失败」或异常文案。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（@Transactional）：DELETE employee_purchase_enterprises + employee_purchase_enterprise_email_box（仅有效且无员工的企业）。"
							+ "@Activated(employeepurchase.enterprise.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（id 无效/不存在也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请先删除该企业的员工 / 删除失败）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-employees",
											summary = "请先删除该企业的员工（嵌入 422）",
											value = "{\"data\":{\"message\":\"请先删除该企业的员工\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.delete】\","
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
	@Activated(routeAlias = "employeepurchase.enterprise.delete")
	@DeleteMapping(value = "/enterprise/{enterpriseId}", name = "删企业")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(
							in = ParameterIn.PATH,
							name = "enterpriseId",
							required = true,
							description = "企业 ID（数字字符串；空白/非数字/不存在 → 不删除仍 status:true；有员工 → 422「请先删除该企业的员工」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("enterpriseId") String enterpriseId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		var target = enterpriseDeleteService.resolveForDelete(enterpriseId, operatorJwt);
		target.ifPresent(
				t -> enterpriseDeleteService.deleteEnterpriseAndEmailInTx(t.companyId(), t.enterpriseId()));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取企业列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "query：page/pageSize 必填（null 或 page<1 → 422「分页参数错误」；pageSize<1 或 >100 → 422「每页显示数量最大100」）；"
							+ "name/enterprise_sn 模糊过滤；auth_type 精确过滤；distributor_id 过滤（非数字 → 422「distributor_id 无效」；分销商操作员按 JWT 隔离）；"
							+ "disabled/is_employee_check_enabled present 即过滤；enterprise_id 多值过滤（亦接受 enterprise_id[]；非数字 → 422「enterprise_id 无效」；空列表 → 强制空结果）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count + list（企业行 20 键，email_password 恒掩码）。"
							+ "副作用：无写库（只读 selectPage + 发件邮箱/门店名 lookup）。"
							+ "@Activated(employeepurchase.enterprise.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（企业行 20 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分页参数错误 / 每页显示数量最大100 / distributor_id 无效 / enterprise_id 无效）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"qr_code_bg_image\":null,"
															+ "\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"logo\":null,\"auth_type\":\"mobile\","
															+ "\"disabled\":false,\"sort\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"is_employee_check_enabled\":\"false\",\"relay_host\":\"\",\"smtp_port\":\"\",\"email_user\":\"\","
															+ "\"email_password\":\"\",\"email_suffix\":\"\",\"distributor_name\":\"示例门店\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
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
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "disabled", required = false,
			description = "禁用过滤（服务层读取；present 即生效，归一 boolean）",
			schema = @Schema(type = "string"), example = "false")
	@Parameter(in = ParameterIn.QUERY, name = "enterprise_id", required = false,
			description = "企业 ID 过滤（服务层读取；可多值/重复，亦接受 enterprise_id[]；非数字 → 422「enterprise_id 无效」；空列表 → 强制空结果）",
			array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
	@Activated(routeAlias = "employeepurchase.enterprise.list")
	@GetMapping(value = "/enterprise", name = "获取企业列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEnterprisesList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
					description = "页码（必填，≥1；null 或 <1 → 422「分页参数错误」）",
					schema = @Schema(type = "integer", format = "int32"), example = "1")
					@RequestParam(value = "page", required = false) Integer page,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
					description = "每页条数（必填，1-100；null/<1 → 422「分页参数错误」；>100 → 422「每页显示数量最大100」）",
					schema = @Schema(type = "integer", format = "int32"), example = "20")
					@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
					description = "企业名称模糊过滤", schema = @Schema(type = "string"), example = "示例")
					@RequestParam(value = "name", required = false) String name,
			@Parameter(in = ParameterIn.QUERY, name = "enterprise_sn", required = false,
					description = "企业编码模糊过滤", schema = @Schema(type = "string"), example = "ENT001")
					@RequestParam(value = "enterprise_sn", required = false) String enterpriseSn,
			@Parameter(in = ParameterIn.QUERY, name = "auth_type", required = false,
					description = "登录类型精确过滤（mobile/account/email/qr_code）", schema = @Schema(type = "string"), example = "mobile")
					@RequestParam(value = "auth_type", required = false) String authType,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "门店 ID 过滤（非数字 → 422「distributor_id 无效」；分销商操作员忽略此过滤，按 JWT 隔离）",
					schema = @Schema(type = "string"), example = "0")
					@RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(in = ParameterIn.QUERY, name = "is_employee_check_enabled", required = false,
					description = "是否验证员工白名单过滤（present 即生效，\"true\" 匹配 true）",
					schema = @Schema(type = "string"), example = "false")
					@RequestParam(value = "is_employee_check_enabled", required = false) String isEmployeeCheckEnabled) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		if (page == null || pageSize == null) {
			throw new BadRequestException("分页参数错误");
		}
		Map<String, String[]> parameterMap = request.getParameterMap();
		Map<String, Object> data =
				enterpriseListService.getEnterprisesList(
						page,
						pageSize,
						name,
						enterpriseSn,
						authType,
						distributorId,
						parameterMap.containsKey("disabled"),
						request.getParameter("disabled"),
						resolveEnterpriseIdFilter(request),
						parameterMap.containsKey("is_employee_check_enabled"),
						isEmployeeCheckEnabled,
						operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Supports PHP-style {@code enterprise_id[]=1&enterprise_id[]=2} and repeated
	 * {@code enterprise_id=1&enterprise_id=2} (or a single value).
	 *
	 * @return {@code null} when the filter is absent; otherwise a (possibly empty) id list
	 */
	private static List<Long> resolveEnterpriseIdFilter(HttpServletRequest request) {
		Map<String, String[]> pm = request.getParameterMap();
		String[] raw;
		if (pm.containsKey("enterprise_id[]")) {
			raw = request.getParameterValues("enterprise_id[]");
		} else if (pm.containsKey("enterprise_id")) {
			raw = request.getParameterValues("enterprise_id");
		} else {
			return null;
		}
		if (raw == null || raw.length == 0) {
			return List.of();
		}
		Set<Long> ids = new LinkedHashSet<>();
		for (String s : raw) {
			if (!StringUtils.hasText(s)) {
				continue;
			}
			try {
				ids.add(Long.parseLong(s.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("enterprise_id 无效");
			}
		}
		return new ArrayList<>(ids);
	}

	@Operation(
			summary = "获取企业详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 enterpriseId（**无请求体**）：空白/非数字/不存在 → data 为空数组 []（不报错）；命中 → data 为企业行对象（14 基础键；auth_type=email 且发件邮箱存在另含 5 SMTP 键，email_password 恒掩码）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为对象或 [] 联合形态。"
							+ "副作用：无写库（只读）。"
							+ "@Activated(employeepurchase.enterprise.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为企业行对象（14 基础键 + 条件 5 SMTP 键）或空数组 []（id 无效/不存在）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 企业行对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"operator_id\":1,\"qr_code_bg_image\":null,"
															+ "\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"logo\":null,\"auth_type\":\"mobile\","
															+ "\"disabled\":false,\"sort\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"is_employee_check_enabled\":\"false\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 无效/不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.get】\","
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
	@Activated(routeAlias = "employeepurchase.enterprise.get")
	@GetMapping(value = "/enterprise/{enterpriseId}", name = "获取企业详情")
	public ResponseEntity<ApiResult<Object>> getEnterpriseInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "enterpriseId",
							required = true,
							description = "企业 ID（数字字符串；空白/非数字/不存在 → data 为空数组 []）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("enterpriseId") String enterpriseId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object payload = enterpriseInfoService.getEnterpriseInfo(enterpriseId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "获取企业小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 enterpriseId（**无请求体**）：空白/非数字/≤0 → 422「企业 ID 无效」；企业不存在 → 422「未查询到员工企业信息」；未绑定小程序 → 422「没有绑定小程序」；微信接口异常 → 422「获取小程序码失败」或异常文案。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 base64Image（data:image/jpg;base64, 前缀的小程序码图片）。"
							+ "副作用：调用微信小程序码接口（getUnlimitedCodeBytes，第三方），无写库。"
							+ "@Activated(employeepurchase.enterprise.qrcode.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.qrcode.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 base64Image。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（企业 ID 无效 / 未查询到员工企业信息 / 没有绑定小程序 / 获取小程序码失败）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseQrcodeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseQrcodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "获取成功（data.base64Image）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":\"data:image/jpg;base64,/9j/4AAQ...\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "企业 ID 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业 ID 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到员工企业信息（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到员工企业信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.qrcode.get】\","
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
	@Activated(routeAlias = "employeepurchase.enterprise.qrcode.get")
	@GetMapping(value = "/enterprise/qrcode/{enterpriseId}", name = "获取企业小程序码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEnterpriseQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "enterpriseId",
							required = true,
							description = "企业 ID（数字字符串；空白/非数字/≤0 → 422「企业 ID 无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("enterpriseId") String enterpriseId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = enterpriseQrcodeService.getEnterpriseQrcode(enterpriseId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新企业状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道；仅取 enterprise_id/disabled 两键："
							+ "enterprise_id 必填（缺失/空白/≤0 → 422「企业ID不能为空」）；disabled 必填（缺失/null/空白 → 422「状态不能为空」；boolean/\"true\"/\"false\"/0/1 兼容）；"
							+ "企业不存在 → 422「记录已经删除！」；更新 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE employee_purchase_enterprises.disabled/updated。"
							+ "@Activated(employeepurchase.enterprise.status.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.status.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新企业状态入参（@FlexibleBody；enterprise_id、disabled 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EnterpriseStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_id\":1,\"disabled\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（企业ID不能为空 / 状态不能为空 / 记录已经删除！ / 未查询到更新数据）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseStatusSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"状态不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-deleted",
											summary = "记录已经删除！（嵌入 422）",
											value = "{\"data\":{\"message\":\"记录已经删除！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.status.update】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（updateStatus 内 DB 异常多被包装为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.enterprise.status.update")
	@PostMapping(value = "/enterprise/status", name = "更新企业状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		LinkedHashMap<String, Object> whitelist = new LinkedHashMap<>();
		whitelist.put("enterprise_id", merged.get("enterprise_id"));
		whitelist.put("disabled", merged.get("disabled"));
		enterpriseCreateService.updateStatus(whitelist, operatorJwt);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新排序",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道；仅取 enterprise_id/sort 两键："
							+ "enterprise_id 必填（缺失/空白/≤0 → 422「企业ID不能为空」）；sort 必填（缺失/非整数/越界 0～2147483647 → 422「填写的排序编号超出范围」）；"
							+ "企业不存在 → 422「记录已经删除！」；更新 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE employee_purchase_enterprises.sort/updated。**本端点无 @Activated**（无激活中间件失败形态）。",
			operationId = "employeepurchase.enterprise.sort",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新排序入参（@FlexibleBody；enterprise_id、sort 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EnterpriseSortBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_id\":1,\"sort\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（企业ID不能为空 / 填写的排序编号超出范围 / 记录已经删除！ / 未查询到更新数据）/ 403（未激活，company_id 缺失/≤0）。"
								+ "本端点无 @Activated，无激活失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseSortSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "填写的排序编号超出范围（嵌入 422）",
											value = "{\"data\":{\"message\":\"填写的排序编号超出范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-deleted",
											summary = "记录已经删除！（嵌入 422）",
											value = "{\"data\":{\"message\":\"记录已经删除！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（setSort 内 DB 异常多被包装为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/enterprise/sort", name = "更新排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> setSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		LinkedHashMap<String, Object> whitelist = new LinkedHashMap<>();
		whitelist.put("enterprise_id", merged.get("enterprise_id"));
		whitelist.put("sort", merged.get("sort"));
		enterpriseCreateService.setSort(whitelist, operatorJwt);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "发送测试邮件",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道：enterprise_id 必填（缺失/非数字 → 422「企业ID不能为空」）；"
							+ "email 必填（空白/格式非法 → 422「收件邮箱格式不正确」）；企业未配置发件邮箱 → 422「企业未配置发件邮箱」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（boolean：true 发送成功；false 发件配置无效〔端口/主机/用户〕或 SMTP 失败）。"
							+ "副作用：SMTP 发送测试邮件（第三方），无写库。"
							+ "@Activated(employeepurchase.enterprise.sendtestemail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.enterprise.sendtestemail",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "发送测试邮件入参（@FlexibleBody；enterprise_id、email 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EnterpriseSendTestEmailBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_id\":1,\"email\":\"test@example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（true 发送成功 / false 配置无效或 SMTP 失败）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（企业ID不能为空 / 收件邮箱格式不正确 / 企业未配置发件邮箱）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EnterpriseSendTestEmailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EnterpriseSendTestEmailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-false",
											summary = "配置无效/SMTP 失败（data.status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-email",
											summary = "收件邮箱格式不正确（嵌入 422）",
											value = "{\"data\":{\"message\":\"收件邮箱格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.enterprise.sendtestemail】\","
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
	@Activated(routeAlias = "employeepurchase.enterprise.sendtestemail")
	@PostMapping(value = "/enterprise/sendtestemail", name = "发送测试邮件")
	public ResponseEntity<ApiResult<Map<String, Object>>> sendTestemail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = enterpriseSendTestEmailService.sendTestEmail(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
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
