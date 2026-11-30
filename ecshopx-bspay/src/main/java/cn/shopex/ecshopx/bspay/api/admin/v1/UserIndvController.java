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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBadRequestPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserIndvCreateBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserIndvModifyBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserIndvUpdateBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserIndvWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.UserEntGetService;
import cn.shopex.ecshopx.bspay.service.UserIndvCreateService;
import cn.shopex.ecshopx.bspay.service.UserIndvModifyService;
import cn.shopex.ecshopx.bspay.service.UserIndvUpdateService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱个人用户（管理端）", description = "斗拱个人用户开户进件的查询、创建与修改")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspayUserIndvAdminV1")
@RequestMapping("/api/v1/bspay")
public class UserIndvController {

	private final UserIndvCreateService userIndvCreateService;
	private final UserEntGetService userEntGetService;
	private final UserIndvModifyService userIndvModifyService;
	private final UserIndvUpdateService userIndvUpdateService;

	public UserIndvController(
			UserIndvCreateService userIndvCreateService,
			UserEntGetService userEntGetService,
			UserIndvModifyService userIndvModifyService,
			UserIndvUpdateService userIndvUpdateService) {
		this.userIndvCreateService = userIndvCreateService;
		this.userEntGetService = userEntGetService;
		this.userIndvModifyService = userIndvModifyService;
		this.userIndvUpdateService = userIndvUpdateService;
	}

	@Operation(
			summary = "获取个人用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。无显式入参。"
							+ " **与 GET /user_ent/get 共用 UserEntGetService.get**：按 company_id + 解析后 operator_id"
							+ "（distributor→distributor_id，merchant 主账号→merchant_id，查无账号报「没有账号信息」）"
							+ "取最新一条 entry_apply（created 倒序 LIMIT 1，**不分 user_type**，最新申请为 ent 时本接口也返回企业变体），"
							+ "查无报「用户信息不存在」（HTTP 200+422，无空 data 形态）。"
							+ " data：indv 基底 17 键 / ent 基底 28 键 + 派生 user_type/approved_time（entry_apply.updated 秒字符串）/"
							+ "ent_type（字符串化，indv 恒 \"\"）/disabled_type（audit_state D→user、E→all，其余 \"\"），"
							+ "再合并结算卡（user_id+company_id+user_type LIMIT 1，25 键去 id）覆盖同名键"
							+ "（audit_state/created 等变为卡值，此时 disabled_type 恒 \"\"）；"
							+ "键数 indv 无卡 21/有卡 31、ent 无卡 31/有卡 45。只读无副作用。",
			operationId = "bspay.user_indv.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=进件信息（indv/ent 变体 + 结算卡合并，"
								+ "全量键见 BsPayUserEntInfoData，与 user_ent/get 相同）；业务失败也走 HTTP 200："
								+ "data.status_code=422，message 如 用户信息不存在 / 获取用户进件信息失败 / 没有账号信息。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserEntInfoSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-indv-card",
											summary = "indv 进件 + 结算卡命中（31 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":3,\"req_seq_id\":\"\","
															+ "\"sys_id\":\"6666000123456789\",\"huifu_id\":\"\",\"company_id\":1,"
															+ "\"is_update\":0,\"name\":\"王五\",\"cert_no\":\"310101199203034567\","
															+ "\"cert_validity_type\":0,\"cert_begin_date\":\"20180101\","
															+ "\"cert_end_date\":\"20380101\",\"mobile_no\":\"13700137000\","
															+ "\"audit_state\":\"B\",\"audit_desc\":\"\",\"error_info\":\"\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"user_type\":\"indv\","
															+ "\"approved_time\":\"1700000000\",\"ent_type\":\"\",\"disabled_type\":\"\","
															+ "\"user_id\":3,\"card_type\":\"1\",\"card_name\":\"王五\","
															+ "\"card_no\":\"6217000010012345678\",\"prov_id\":\"310000\","
															+ "\"area_id\":\"310100\",\"bank_code\":\"\",\"branch_name\":\"\","
															+ "\"mp\":\"13700137000\",\"apply_no\":\"\"}}"),
									@ExampleObject(
											name = "success-indv-nocard",
											summary = "indv 进件、无结算卡（21 键全量；audit_state=E → disabled_type=all）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":4,\"req_seq_id\":\"\","
															+ "\"sys_id\":\"6666000123456789\",\"huifu_id\":\"\",\"company_id\":1,"
															+ "\"is_update\":0,\"name\":\"李四\",\"cert_no\":\"31010119851212001X\","
															+ "\"cert_validity_type\":1,\"cert_begin_date\":\"20160101\","
															+ "\"cert_end_date\":\"\",\"mobile_no\":\"13800138000\","
															+ "\"audit_state\":\"E\",\"audit_desc\":\"\",\"error_info\":\"\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"user_type\":\"indv\","
															+ "\"approved_time\":\"1700000000\",\"ent_type\":\"\",\"disabled_type\":\"all\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无进件记录（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"用户信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_indv.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user_indv.info")
	@GetMapping(value = "/user_indv/get", name = "获取个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) raw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> data = userEntGetService.get(companyId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建个人用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（缺失报「请求体不能为空」HTTP 200+422）。"
							+ " body 的 company_id 被 JWT 覆盖忽略；card_type 仅用于「=1 时 cert_no 必填」判断，"
							+ "落库结算卡类型恒 \"1\" 对私；cert_no 非空时校验 18 位身份证正则；"
							+ "card_regions_id **仅接受 2 元素数组**（逗号字符串报「开户行所在省市格式错误」），拆 prov_id/area_id；"
							+ "cert_validity_type 校验阶段仅 0/1。"
							+ " 副作用（@Transactional 同事务三表插入）：bspay_user_indv 个人进件 + bspay_user_card 结算卡"
							+ "（user_type=indv，card_name=姓名，cert_* 同证件字段）+ bspay_entry_apply 开户申请"
							+ "（status=WAIT_APPROVE，operator 取 JWT：distributor→distributor_id，merchant 主账号→merchant_id，"
							+ "查无报「没有账号信息」）；sys_id 取 Redis bspaySetting 配置，缺失报「请先配置支付信息」。"
							+ "无第三方同步调用。成功 data={status:true}。",
			operationId = "bspay.user_indv.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"个人进件字段（12 个被读取键；company_id 入参被忽略；落库卡类型恒 1 对私；"
											+ "JSON 与表单/同名 query 等价，但 card_regions_id 须为数组）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserIndvCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create-indv",
														summary = "非长期身份证（cert_validity_type=0，须 cert_end_date）",
														value =
																"{\"name\":\"李四\",\"card_type\":1,\"cert_no\":\"31010119851212001X\",\"cert_validity_type\":0,\"cert_begin_date\":\"20160101\",\"cert_end_date\":\"20360101\",\"mobile_no\":\"13800138000\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":[\"310000\",\"310100\"],\"bank_code\":\"\",\"branch_name\":\"\",\"mp\":\"13900139000\"}"),
												@ExampleObject(
														name = "create-indv-longterm",
														summary = "长期有效（字符串类型；省 cert_end_date；bank_code/branch_name 可缺省）",
														value =
																"{\"name\":\"王五\",\"card_type\":\"1\",\"cert_no\":\"310101199203034567\",\"cert_validity_type\":\"1\",\"cert_begin_date\":\"20180101\",\"mobile_no\":\"13700137000\",\"card_no\":\"6217000010087654321\",\"card_regions_id\":[\"310000\",\"310100\"],\"mp\":\"13700137000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败（BadRequest/ResourceException，DINGO_422）也走 HTTP 200：data.status_code=422，"
								+ "message 如 个人姓名必填 / 个人身份证号必填 / 身份证号码格式错误 / 手机号格式错误 /"
								+ " 开户行所在省市格式错误 / 银行预留手机号格式错误 / 请先配置支付信息 /"
								+ " 个人用户信息保存失败 / 结算卡创建失败 / 开户申请创建失败 / 没有账号信息 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserIndvWriteSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（三表插入完成，申请待审核）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-validate",
											summary = "字段校验失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"身份证号码格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-regions",
											summary = "card_regions_id 传逗号字符串（本接口仅接受数组）",
											value = "{\"data\":{\"message\":\"开户行所在省市格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"HttpMessageNotReadableException → ApiResult.fail(400, \"请求体格式错误\")"
								+ "（NON_NULL，data 省略）；FlexibleBody JSON 解析异常不走本形态（见 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-body",
												summary = "请求体不可读",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_indv.create】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败（JsonProcessingException 无专用处理器）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user_indv.create")
	@PostMapping(value = "/user_indv/create", name = "创建个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) raw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		userIndvCreateService.create(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改个人用户对象(未开户)",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（缺失报「请求体不能为空」HTTP 200+422）。"
							+ " 校验与 create 同款 12 键 + id 必填（Number/数字字符串 >0，否则「Id必填」）；"
							+ "card_regions_id 仅接受 2 元素数组；按 id+company_id 查个人进件，查无报「开户信息不存在」。"
							+ " 个人表更新：name/cert_validity_type/cert_begin_date/cert_end_date/mobile_no，"
							+ "并**强制重置 audit_state=A、audit_desc=\"\"**（入参不读取）；原 audit_state 为 D/E 时跳过 cert_no 列。"
							+ " 结算卡必存在（user_id+company_id+user_type=indv，查无报「未查询到更新数据」），"
							+ "更新卡号/省市/银行/支行/mp/cert_*（cert_no 不受 D/E 跳过影响）；持卡人姓名仅非 D/E 时更新；"
							+ "卡类型不更新（保持库值）。"
							+ " 副作用（@Transactional）：更新 bspay_user_indv + bspay_user_card，"
							+ "并新插一条 bspay_entry_apply（status=WAIT_APPROVE，重新待审核；operator 取 JWT，"
							+ "merchant 查无账号报「没有账号信息」）。不读支付配置、无第三方同步调用。成功 data={status:true}。",
			operationId = "bspay.user_indv.modify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"个人进件修改字段（13 个被读取键：id + create 同款 12 键；"
											+ "company_id/audit_state 入参被忽略；card_regions_id 须为数组）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserIndvModifyBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "modify-indv",
														summary = "非长期身份证修改（cert_validity_type=0，须 cert_end_date）",
														value =
																"{\"id\":3,\"name\":\"王五\",\"card_type\":1,\"cert_no\":\"310101199203034567\",\"cert_validity_type\":0,\"cert_begin_date\":\"20180101\",\"cert_end_date\":\"20380101\",\"mobile_no\":\"13700137000\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":[\"310000\",\"310100\"],\"bank_code\":\"\",\"branch_name\":\"\",\"mp\":\"13700137000\"}"),
												@ExampleObject(
														name = "modify-indv-longterm",
														summary = "长期有效（字符串类型；省 cert_end_date；bank_code/branch_name 可缺省）",
														value =
																"{\"id\":\"4\",\"name\":\"李四\",\"card_type\":\"1\",\"cert_no\":\"31010119851212001X\",\"cert_validity_type\":\"1\",\"cert_begin_date\":\"20160101\",\"mobile_no\":\"13800138000\",\"card_no\":\"6217000010087654321\",\"card_regions_id\":[\"310000\",\"310100\"],\"mp\":\"13800138000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败（BadRequest/ResourceException，DINGO_422）也走 HTTP 200：data.status_code=422，"
								+ "message 如 Id必填 / 个人姓名必填 / 身份证号码格式错误 / 开户信息不存在 / 未查询到更新数据 /"
								+ " 个人用户信息更新失败 / 结算卡更新失败 / 开户申请创建失败 / 没有账号信息 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserIndvWriteSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（个人/结算卡更新，audit_state 重置 A，新申请待审核）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "进件不存在（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-card-missing",
											summary = "结算卡缺失",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"HttpMessageNotReadableException → ApiResult.fail(400, \"请求体格式错误\")"
								+ "（NON_NULL，data 省略）；FlexibleBody JSON 解析异常不走本形态（见 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-body",
												summary = "请求体不可读",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_indv.modify】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败（JsonProcessingException 无专用处理器）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user_indv.modify")
	@PostMapping(value = "/user_indv/modify", name = "修改个人用户对象(未开户)")
	public ResponseEntity<ApiResult<Map<String, Object>>> modify(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) raw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		userIndvModifyService.modify(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新个人用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（缺失报「请求体不能为空」HTTP 200+422）。"
							+ " **校验复用企业更新 validateEntUpdateBody（25 键，企业字段也必填）**+ 个人身份证正则"
							+ "+ card_regions_id 仅 2 元素数组（与企业更新的逗号字符串不同）。"
							+ " **发送汇付 V2UserBasicdataIndv 的 6 个资料字段（name/cert_no/cert_validity_type/"
							+ "cert_begin_date/cert_end_date/mobile_no）全部取库中现值**，入参仅校验并记入"
							+ " user_update_log.data 快照（cert_type 固定 00）。"
							+ " 副作用（无事务）：先把 bspay_user_indv 置 is_update=1 + 新 req_seq_id"
							+ "（yyyyMMddHHmmss+6 位随机）+ updated；再同步调汇付；无论成败插 bspay_user_update_log"
							+ "（成功 audit_state=A，失败 B + 失败原因）——失败时 is_update=1 已落库不回滚。"
							+ " 汇付失败统一报「数据更新失败: {原因}」（HTTP 200+422）；支付配置缺失报「请先配置支付信息」"
							+ "（须 sys_id/product_id/RSA 双钥）。结算卡与 entry_apply 均不更新。成功 data={status:true}。",
			operationId = "bspay.user_indv.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"个人进件更新字段（25 个被读取键，校验复用企业更新规则（企业字段也必填）；"
											+ "全部入参仅校验/记日志，汇付资料取库中现值；card_regions_id 须为 2 元素数组）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserIndvUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update-indv",
														summary = "对私（card_type=1，须 cert_no；企业字段按共用校验一并传）",
														value =
																"{\"id\":3,\"reg_name\":\"示例科技有限公司\",\"license_code\":\"91310000MA1FL0000X\",\"license_validity_type\":0,\"license_begin_date\":\"20200101\",\"license_end_date\":\"20400101\",\"license_regions_id\":[\"310000\",\"310100\",\"310101\"],\"reg_detail\":\"示例路100号\",\"legal_name\":\"张三\",\"legal_cert_no\":\"310101199001011234\",\"legal_cert_validity_type\":0,\"legal_cert_begin_date\":\"20150101\",\"legal_cert_end_date\":\"20350101\",\"contact_mobile\":\"13800138000\",\"ent_type\":3,\"card_type\":1,\"card_name\":\"王五\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":[\"310000\",\"310100\"],\"cert_no\":\"310101199203034567\",\"cert_validity_type\":0,\"cert_begin_date\":\"20180101\",\"cert_end_date\":\"20380101\",\"mp\":\"13700137000\"}"),
												@ExampleObject(
														name = "update-indv-longterm",
														summary = "长期有效（字符串类型；省各结束日期；license_regions_id 逗号字符串可用）",
														value =
																"{\"id\":\"4\",\"reg_name\":\"示例贸易有限公司\",\"license_code\":\"91310000MA1FL0001Y\",\"license_validity_type\":\"1\",\"license_begin_date\":\"20210101\",\"license_regions_id\":\"310000,310100,310101\",\"reg_detail\":\"示例路200号\",\"legal_name\":\"李四\",\"legal_cert_no\":\"31010119851212001X\",\"legal_cert_validity_type\":\"1\",\"legal_cert_begin_date\":\"20160101\",\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\",\"card_type\":\"1\",\"card_name\":\"李四\",\"card_no\":\"6217000010087654321\",\"card_regions_id\":[\"310000\",\"310100\"],\"cert_no\":\"31010119851212001X\",\"cert_validity_type\":\"1\",\"cert_begin_date\":\"20160101\",\"mp\":\"13800138000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（汇付受理成功，"
								+ "审核结果异步）；业务失败也走 HTTP 200：data.status_code=422，message 如 Id必填 /"
								+ " 营业执照号必填 / 持卡人姓名必填 / 身份证号码格式错误 / 开户行所在省市格式错误 /"
								+ " 开户信息不存在 / 未查询到更新数据 / 数据更新失败: {汇付 resp_desc} /"
								+ " 请先配置支付信息 / 日志记录失败 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserIndvWriteSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "汇付受理成功（update_log audit_state=A；资料取库中现值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-huifu",
											summary = "汇付返回非 00000000（HTTP 仍 200，data.status_code=422；已记 B 日志）",
											value =
													"{\"data\":{\"message\":\"数据更新失败: 用户信息校验不通过\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "进件不存在",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"HttpMessageNotReadableException → ApiResult.fail(400, \"请求体格式错误\")"
								+ "（NON_NULL，data 省略）；FlexibleBody JSON 解析异常不走本形态（见 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-body",
												summary = "请求体不可读",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非法经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_indv.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。汇付 BasePayException 已被捕获转 422，不走本形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user_indv.update")
	@PostMapping(value = "/user_indv/update", name = "更新个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (raw == null) {
			throw new UnauthorizedException("未登录");
		}
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("未登录");
		}
		if (rawMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) raw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		userIndvUpdateService.update(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
