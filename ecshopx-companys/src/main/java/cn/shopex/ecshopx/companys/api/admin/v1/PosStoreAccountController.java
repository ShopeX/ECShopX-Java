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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountExportService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountPasswordService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountQueryService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountStatusService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountWriteService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountBatchStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountBatchStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountBatchStatusBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountBatchStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeRoleActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeRoleBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeRoleBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeRoleSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeShopActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeShopBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeShopBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeShopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeStatusBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountChangeStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountDetailParamTypeFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountExportBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountResetPasswordActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountResetPasswordBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountResetPasswordSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPosAccountUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-POS账号", description = "门店 POS 账号（pos_store_account）增删改查、密码/状态/角色/调店、导出")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@RestController("companysAdminV1PosStoreAccount")
@RequestMapping("/api/v1/store/pos-accounts")
public class PosStoreAccountController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PosStoreAccountPasswordService passwordService;
	private final PosStoreAccountQueryService queryService;
	private final PosStoreAccountWriteService writeService;
	private final PosStoreAccountStatusService statusService;
	private final PosStoreAccountExportService exportService;

	public PosStoreAccountController(
			PosStoreAccountPasswordService passwordService,
			PosStoreAccountQueryService queryService,
			PosStoreAccountWriteService writeService,
			PosStoreAccountStatusService statusService,
			PosStoreAccountExportService exportService) {
		this.passwordService = passwordService;
		this.queryService = queryService;
		this.writeService = writeService;
		this.statusService = statusService;
		this.exportService = exportService;
	}

	@DataPass(pathAlias = "store.pos_account")
	@Activated(routeAlias = "store.pos_account")
	@GetMapping(name = "POS账号列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			HttpServletRequest request,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "role", required = false) String role,
			@RequestParam(value = "distributor_id", required = false) Long distributorId,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "page", required = false) Integer page,
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		return ResponseEntity.ok(
				ApiResult.ok(
						queryService.list(
								requireJwt(request), keyword, role, distributorId, status, page, pageSize)));
	}

	@Operation(
			summary = "POS账号详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读，无写副作用；"
							+ "@DataPass(store.pos_account) 敏感数据放行审计（拦截器恒放行，未授权时置"
							+ " x-datapass-block 请求属性并记录审计，本端点响应字段不因此脱敏）。"
							+ "JWT company_id/companyId 缺失/不可解析 → HTTP 200 + data.status_code=422"
							+ "「缺少企业或账号信息」。账号不存在/跨公司/非 admin 且门店不在 JWT distributor_ids →"
							+ " HTTP 200 + data.status_code=403「无访问权限」（ForbiddenException，非真实 403）。"
							+ "路径 id 非数值 → 真实 HTTP 400「参数类型错误: id」。"
							+ "成功 data 恒 12 键公开字段（不含密码；字符串 null 归空串；门店名回填）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 12 键公开字段。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（缺少企业或账号信息）/"
								+ " 403（无访问权限：账号不存在・跨公司・门店越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountDetailSuccessEnvelopeDoc.class,
													CompanysPosAccountDetailBizFailEnvelopeDoc.class,
													CompanysPosAccountDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（恒 12 键，不含密码）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,"
															+ "\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\","
															+ "\"role\":\"clerk\",\"distributor_id\":10,\"shop_code\":\"S001\","
															+ "\"shop_name\":\"示例门店\",\"status\":\"enabled\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号不存在/跨公司/门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-claim",
											summary = "JWT 缺少企业/账号信息（422）",
											value = "{\"data\":{\"message\":\"缺少企业或账号信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass(pathAlias = "store.pos_account")
	@Activated(routeAlias = "store.pos_account")
	@GetMapping(value = "/{id}", name = "POS账号详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id) {
		return ResponseEntity.ok(ApiResult.ok(queryService.detail(requireJwt(request), id)));
	}

	@Operation(
			summary = "导出POS账号",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 keyword/role/distributor_id/status 四个过滤键（均可选，原值透传），其余键忽略。"
							+ "**仅 operator_type=admin 可导出**（否则 HTTP 200 + data.status_code=403"
							+ "「仅超级管理员可导出账号」）；JWT company_id 缺失 → 422 缺少企业或账号信息。"
							+ "成功响应为**原始 {data:{status:true}}，无 ApiResult code/msg 外层**。"
							+ "副作用：异步导出任务入队（EXPORT_FILE_JOB，Redis dispatch，slow 队列，平台默认重试）；"
							+ "任务 CSV 含解密明文密码列（仅 admin 可触发）；入队异常未捕获 → 500。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountExportBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "filtered",
														summary = "按角色/状态过滤导出",
														value = "{\"role\":\"clerk\",\"status\":\"enabled\"}"),
												@ExampleObject(
														name = "all",
														summary = "空体（全量导出）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：原始 {data:{status:true}}（无 code/msg 外层，异步任务已入队）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=403"
								+ "（仅超级管理员可导出账号）/ 422（缺少企业或账号信息）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountExportSuccessEnvelopeDoc.class,
													CompanysPosAccountExportBizFailEnvelopeDoc.class,
													CompanysPosAccountExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "受理成功（原始信封，无 code/msg）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-admin-only",
											summary = "非 admin 账号（嵌入 403，HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"仅超级管理员可导出账号\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-claim",
											summary = "JWT 缺少企业信息（422）",
											value = "{\"data\":{\"message\":\"缺少企业或账号信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意非 admin 导出走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "异步入队异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/export", name = "导出POS账号", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> export(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		exportService.enqueue(requireJwt(request), body);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("data", Map.of("status", true)));
	}

	@Activated(routeAlias = "store.pos_account")
	@PostMapping(name = "新建POS账号")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(ApiResult.ok(writeService.create(requireJwt(request), body)));
	}

	@Operation(
			summary = "编辑POS账号",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**"
							+ "（控制器未合并 query）。仅读 updated/status/distributor_id/role/name/email/mobile 七键"
							+ "（containsKey 门控，均可选），employee_no/password 等其余键忽略。"
							+ "updated 乐观锁：与库值不一致 → 422 数据已变更，请刷新后重试。"
							+ "status 枚举 enabled/disabled/resigned（空白保留原值；离职账号不可恢复）。"
							+ "distributor_id 携带时须 >0 且门店存在、JWT 有权。role 枚举 store_manager/supervisor/clerk。"
							+ "name ≤30 仅中文/英文字母/数字；email/mobile 空白允许、非空须格式合法。"
							+ "账号不存在/跨公司/门店越权 → HTTP 200 + data.status_code=403「无访问权限」；"
							+ "JWT company_id 缺失 → 422 缺少企业或账号信息；路径 id 非数值 → 真实 HTTP 400。"
							+ "副作用：pos_store_account 行更新（updated 置当前秒；无第三方调用、无事件发布）。"
							+ "成功 data 恒 12 键公开字段回显（不含密码）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "携带乐观锁与全部可编辑键",
														value =
																"{\"updated\":1700086400,\"status\":\"enabled\","
																		+ "\"distributor_id\":10,\"role\":\"clerk\",\"name\":\"张三\","
																		+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\"}"),
												@ExampleObject(
														name = "partial",
														summary = "仅改姓名（其余键保留原值）",
														value = "{\"name\":\"李四\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 12 键公开字段回显。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少企业或账号信息 / 数据已变更，请刷新后重试 / 状态无效 / 离职账号不可恢复 /"
								+ " 请选择调入门店 / 请选择新角色 / 姓名不能超过30个字符 /"
								+ " 姓名仅支持中文、英文字母和数字 / 邮箱格式不正确 / 手机号格式不正确）/"
								+ " 403（无访问权限）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountUpdateSuccessEnvelopeDoc.class,
													CompanysPosAccountUpdateBizFailEnvelopeDoc.class,
													CompanysPosAccountUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（恒 12 键回显，updated 为当前秒）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,"
															+ "\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\","
															+ "\"role\":\"clerk\",\"distributor_id\":10,\"shop_code\":\"S001\","
															+ "\"shop_name\":\"示例门店\",\"status\":\"enabled\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-conflict",
											summary = "乐观锁冲突（422）",
											value =
													"{\"data\":{\"message\":\"数据已变更，请刷新后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-resigned",
											summary = "离职账号不可恢复（422）",
											value = "{\"data\":{\"message\":\"离职账号不可恢复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号不存在/跨公司/门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PutMapping(value = "/{id}", name = "编辑POS账号")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(ApiResult.ok(writeService.update(requireJwt(request), id, body)));
	}

	@Operation(
			summary = "重置POS账号密码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。无请求体；路径 id 非数值 →"
							+ " 真实 HTTP 400「参数类型错误: id」。JWT company_id 缺失 → 422 缺少企业或账号信息。"
							+ "账号不存在/跨公司/门店越权 → HTTP 200 + data.status_code=403「无访问权限」；"
							+ "**离职账号 → 422「账号已离职，无法重置密码」**；生成/加密失败 → 422「密码生成失败请重试」"
							+ "（不覆盖原密文）。副作用：password_cipher 更新为可逆密文、updated 置当前秒。"
							+ "成功 data 恒 2 键 id + password（**新明文密码仅本次响应返回**）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.reset_password")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 id + password（新明文）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少企业或账号信息 / 账号已离职，无法重置密码 / 密码生成失败请重试）/"
								+ " 403（无访问权限）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountResetPasswordSuccessEnvelopeDoc.class,
													CompanysPosAccountResetPasswordBizFailEnvelopeDoc.class,
													CompanysPosAccountResetPasswordActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（新明文密码仅本次返回）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"password\":\"Xk9mP2qL\"}}"),
									@ExampleObject(
											name = "fail-resigned",
											summary = "离职账号（422）",
											value =
													"{\"data\":{\"message\":\"账号已离职，无法重置密码\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-generate",
											summary = "密码生成/加密失败（422，不覆盖原密文）",
											value = "{\"data\":{\"message\":\"密码生成失败请重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号不存在/跨公司/门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/{id}/reset-password", name = "重置POS账号密码")
	public ResponseEntity<ApiResult<Map<String, Object>>> resetPassword(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id) {
		return ResponseEntity.ok(ApiResult.ok(passwordService.reset(requireJwt(request), id)));
	}

	@Operation(
			summary = "变更POS账号状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 action 一键（null 归空串），其余键忽略。action 必填枚举"
							+ " enable（→enabled）/ disable（→disabled）/ resign（→resigned），"
							+ "缺失/空白/非法 → 422 状态无效。**离职账号不可恢复**（resigned → enable/disable → 422）；"
							+ "同状态动作幂等（仍更新 updated）。账号不存在/跨公司/门店越权 →"
							+ " HTTP 200 + data.status_code=403「无访问权限」；JWT company_id 缺失 → 422；"
							+ "路径 id 非数值 → 真实 HTTP 400。"
							+ "副作用：pos_store_account 行 status/updated 更新。"
							+ "成功 data 恒 12 键回显，**shop_code/shop_name 恒空串**（本端点不回填门店）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.change_status",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountChangeStatusBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "disable",
														summary = "禁用账号",
														value = "{\"action\":\"disable\"}"),
												@ExampleObject(
														name = "resign",
														summary = "离职账号（不可逆）",
														value = "{\"action\":\"resign\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 12 键回显"
								+ "（shop_code/shop_name 恒空串）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少企业或账号信息 / 状态无效 / 离职账号不可恢复）/ 403（无访问权限）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountChangeStatusSuccessEnvelopeDoc.class,
													CompanysPosAccountChangeStatusBizFailEnvelopeDoc.class,
													CompanysPosAccountChangeStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "变更成功（恒 12 键回显，门店字段空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,"
															+ "\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\","
															+ "\"role\":\"clerk\",\"distributor_id\":10,\"shop_code\":\"\","
															+ "\"shop_name\":\"\",\"status\":\"disabled\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-action",
											summary = "action 缺失/非法（422）",
											value = "{\"data\":{\"message\":\"状态无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-resigned",
											summary = "离职账号不可恢复（422）",
											value = "{\"data\":{\"message\":\"离职账号不可恢复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号不存在/跨公司/门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/{id}/status", name = "变更POS账号状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> changeStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(
				ApiResult.ok(statusService.change(requireJwt(request), id, str(body, "action"))));
	}

	@Operation(
			summary = "批量变更POS账号状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 ids/action 两键，其余键忽略。action 必填枚举 enable/disable/resign"
							+ "（先校验，非法 → 422 状态无效）。ids 单值或数组，元素 >0 入选"
							+ "（null/≤0/非数值静默丢弃；缺失/空/全无效 → 422 请选择账号）。"
							+ "**部分失败仍走成功信封**：data 恒 3 键 success/skipped/failed——"
							+ "逐 id 越权 → failed[{id,reason}]；同状态幂等 / 离职不可恢复 → skipped；"
							+ "全 skipped → 422 无可操作账号。副作用：入选账号 status/updated 逐行更新。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.batch_status",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountBatchStatusBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-disable",
														summary = "批量禁用",
														value = "{\"ids\":[1,2,3],\"action\":\"disable\"}"),
												@ExampleObject(
														name = "single-id",
														summary = "单值 ids（非数组亦接受）",
														value = "{\"ids\":1,\"action\":\"enable\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 3 键"
								+ " success/skipped/failed（部分失败仍为成功信封）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（状态无效 / 请选择账号 / 无可操作账号）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountBatchStatusSuccessEnvelopeDoc.class,
													CompanysPosAccountBatchStatusBizFailEnvelopeDoc.class,
													CompanysPosAccountBatchStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-partial",
											summary = "部分成功（越权进 failed，同状态/离职进 skipped）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":[1,2],"
															+ "\"skipped\":[3],\"failed\":[{\"id\":4,\"reason\":\"无访问权限\"}]}}"),
									@ExampleObject(
											name = "fail-ids",
											summary = "ids 缺失/空/全无效（422）",
											value = "{\"data\":{\"message\":\"请选择账号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-all-skipped",
											summary = "全部跳过（422）",
											value = "{\"data\":{\"message\":\"无可操作账号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意逐 id 越权走成功信封 failed 列表，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/batch-status", name = "批量变更POS账号状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(
				ApiResult.ok(statusService.batch(requireJwt(request), ids(body.get("ids")), str(body, "action"))));
	}

	@Operation(
			summary = "变更POS账号角色",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 role 一键（null 归空串），其余键忽略。role 必填枚举"
							+ " store_manager/supervisor/clerk（缺失/空白/非法 → 422 请选择新角色）。"
							+ "前置：账号不存在/跨公司/门店越权 → HTTP 200 + data.status_code=403「无访问权限」；"
							+ "**离职 → 422「账号已离职，无法操作」**；JWT company_id 缺失 → 422 缺少企业或账号信息；"
							+ "门店行缺失 → 422 请选择调入门店；路径 id 非数值 → 真实 HTTP 400。"
							+ "副作用：pos_store_account 行 role/updated 更新（无第三方调用、无事件发布）。"
							+ "成功 data 恒 12 键公开字段回显（不含密码）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.change_role",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountChangeRoleBodyDoc.class),
											examples =
													@ExampleObject(
															name = "change-role",
															summary = "变更为店长",
															value = "{\"role\":\"store_manager\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 12 键公开字段回显。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少企业或账号信息 / 账号已离职，无法操作 / 请选择新角色 / 请选择调入门店）/"
								+ " 403（无访问权限）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountChangeRoleSuccessEnvelopeDoc.class,
													CompanysPosAccountChangeRoleBizFailEnvelopeDoc.class,
													CompanysPosAccountChangeRoleActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "变更成功（恒 12 键回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,"
															+ "\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\","
															+ "\"role\":\"store_manager\",\"distributor_id\":10,"
															+ "\"shop_code\":\"S001\",\"shop_name\":\"示例门店\","
															+ "\"status\":\"enabled\",\"created\":1700000000,"
															+ "\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-role",
											summary = "role 缺失/非法（422）",
											value = "{\"data\":{\"message\":\"请选择新角色\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-resigned",
											summary = "离职账号（422）",
											value = "{\"data\":{\"message\":\"账号已离职，无法操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号不存在/跨公司/门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/{id}/role", name = "变更POS账号角色")
	public ResponseEntity<ApiResult<Map<String, Object>>> changeRole(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(
				ApiResult.ok(writeService.changeRole(requireJwt(request), id, str(body, "role"))));
	}

	@Operation(
			summary = "POS账号调店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（requireJwt 缺失经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。**仅 body 通道**；"
							+ "仅读 distributor_id 一键，其余键忽略。distributor_id 必填 >0"
							+ "（Number 或可解析字符串；缺失/null/0/负数/非数值 → 422 请选择调入门店）。"
							+ "前置：账号不存在/跨公司/原门店越权 → HTTP 200 + data.status_code=403「无访问权限」；"
							+ "**离职 → 422「账号已离职，无法操作」**；目标门店非 admin 须在 JWT distributor_ids 内"
							+ "（否则 403）；门店不存在/越公司 → 422 请选择调入门店；JWT company_id 缺失 → 422；"
							+ "路径 id 非数值 → 真实 HTTP 400。"
							+ "副作用：pos_store_account 行 distributor_id/updated 更新（无第三方调用、无事件发布）。"
							+ "成功 data 恒 12 键公开字段回显（shop_code/shop_name 为新门店）。"
							+ "@Activated(store.pos_account) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "store.pos_account.change_shop",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysPosAccountChangeShopBodyDoc.class),
											examples =
													@ExampleObject(
															name = "change-shop",
															summary = "调入门店 10",
															value = "{\"distributor_id\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 12 键公开字段回显（新门店）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少企业或账号信息 / 账号已离职，无法操作 / 请选择调入门店）/"
								+ " 403（无访问权限：账号・原门店・目标门店越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPosAccountChangeShopSuccessEnvelopeDoc.class,
													CompanysPosAccountChangeShopBizFailEnvelopeDoc.class,
													CompanysPosAccountChangeShopActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "调店成功（恒 12 键回显，门店为新店）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,"
															+ "\"employee_no\":\"A01\",\"name\":\"张三\","
															+ "\"email\":\"zhangsan@example.com\",\"mobile\":\"13800138000\","
															+ "\"role\":\"clerk\",\"distributor_id\":10,\"shop_code\":\"S001\","
															+ "\"shop_name\":\"示例门店\",\"status\":\"enabled\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "distributor_id 缺失/无效/门店不存在（422）",
											value = "{\"data\":{\"message\":\"请选择调入门店\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-resigned",
											summary = "离职账号（422）",
											value = "{\"data\":{\"message\":\"账号已离职，无法操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "账号/原门店/目标门店越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无访问权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【store.pos_account】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：路径 id 非数值（Spring MethodArgumentTypeMismatchException →"
								+ " GlobalExceptionHandler.handleTypeMismatch），ApiResult.fail(400, \"参数类型错误: id\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysPosAccountDetailParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失（原文不透出）→"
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
											summary = "控制器 JWT 缺失（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意业务越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "store.pos_account")
	@PostMapping(value = "/{id}/shop", name = "POS账号调店")
	public ResponseEntity<ApiResult<Map<String, Object>>> changeShop(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "POS账号自增 id（long；非数值 → 真实 HTTP 400 参数类型错误: id）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer", format = "int64"))
			@PathVariable("id") long id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		return ResponseEntity.ok(
				ApiResult.ok(writeService.changeShop(requireJwt(request), id, body.get("distributor_id"))));
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> requireJwt(HttpServletRequest request) {
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		return jwt;
	}

	private static String str(Map<String, Object> body, String key) {
		if (body == null || body.get(key) == null) {
			return "";
		}
		return body.get(key).toString();
	}

	private static List<Long> ids(Object raw) {
		List<Long> out = new ArrayList<>();
		if (raw instanceof List<?> list) {
			for (Object o : list) {
				addId(out, o);
			}
		} else {
			addId(out, raw);
		}
		return out;
	}

	private static void addId(List<Long> out, Object o) {
		if (o instanceof Number n && n.longValue() > 0) {
			out.add(n.longValue());
			return;
		}
		if (o == null) {
			return;
		}
		try {
			long v = Long.parseLong(o.toString().trim());
			if (v > 0) {
				out.add(v);
			}
		} catch (NumberFormatException ignored) {
		}
	}
}
