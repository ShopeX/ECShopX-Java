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
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntCreateBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntModifyBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntUpdateBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayUserEntWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.UserEntCreateService;
import cn.shopex.ecshopx.bspay.service.UserEntGetService;
import cn.shopex.ecshopx.bspay.service.UserEntModifyService;
import cn.shopex.ecshopx.bspay.service.UserEntUpdateService;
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

@Tag(name = "BsPay 斗拱企业用户（管理端）", description = "斗拱企业用户开户进件的查询、创建与修改")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspayUserEntAdminV1")
@RequestMapping("/api/v1/bspay")
public class UserEntController {

	private final UserEntCreateService userEntCreateService;
	private final UserEntGetService userEntGetService;
	private final UserEntModifyService userEntModifyService;
	private final UserEntUpdateService userEntUpdateService;

	public UserEntController(
			UserEntCreateService userEntCreateService,
			UserEntGetService userEntGetService,
			UserEntModifyService userEntModifyService,
			UserEntUpdateService userEntUpdateService) {
		this.userEntCreateService = userEntCreateService;
		this.userEntGetService = userEntGetService;
		this.userEntModifyService = userEntModifyService;
		this.userEntUpdateService = userEntUpdateService;
	}

	@Operation(
			summary = "获取企业用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。无显式入参（无 query/path/body）。"
							+ " 查询：按 company_id + 解析后 operator_id（distributor→distributor_id，"
							+ "merchant 主账号→merchant_id，查无账号报「没有账号信息」）取最新一条 entry_apply（created 倒序"
							+ " LIMIT 1，不分 user_type），查无报「用户信息不存在」（HTTP 200+422，无空 data 形态）；"
							+ "user_type=ent 取 bspay_user_ent（28 键）/indv 取 bspay_user_indv（17 键），其他值或 user_id"
							+ " 非法报「获取用户进件信息失败」。"
							+ " data：基底 + 派生 user_type/approved_time（entry_apply.updated 秒字符串）/ent_type"
							+ "（字符串化，indv 恒 \"\"）/disabled_type（audit_state D→user、E→all，其余 \"\"），"
							+ "再合并结算卡（user_id+company_id+user_type LIMIT 1，25 键去 id）覆盖同名键"
							+ "（audit_state/created 等变为卡值，此时 disabled_type 恒 \"\"）；"
							+ "键数 ent 无卡 31/有卡 45、indv 无卡 21/有卡 31。只读无副作用。",
			operationId = "bspay.user_ent.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=进件信息（ent/indv 变体 + 结算卡合并，"
								+ "全量键见 BsPayUserEntInfoData）；业务失败也走 HTTP 200：data.status_code=422，"
								+ "message 如 用户信息不存在 / 获取用户进件信息失败 / 没有账号信息。",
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
											name = "success-ent-card",
											summary = "ent 进件 + 结算卡命中（45 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"req_seq_id\":\"\","
															+ "\"sys_id\":\"6666000123456789\",\"huifu_id\":\"\",\"company_id\":1,"
															+ "\"is_update\":0,\"reg_name\":\"示例科技有限公司\","
															+ "\"license_code\":\"91310000MA1FL0000X\",\"license_validity_type\":0,"
															+ "\"license_begin_date\":\"20200101\",\"license_end_date\":\"20400101\","
															+ "\"reg_prov_id\":\"310000\",\"reg_area_id\":\"310100\","
															+ "\"reg_district_id\":\"310101\",\"reg_detail\":\"示例路100号\","
															+ "\"legal_name\":\"张三\",\"legal_cert_no\":\"310101199001011234\","
															+ "\"legal_cert_validity_type\":0,\"legal_cert_begin_date\":\"20150101\","
															+ "\"legal_cert_end_date\":\"20350101\",\"contact_name\":\"张三\","
															+ "\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\","
															+ "\"audit_state\":\"B\",\"audit_desc\":\"\",\"error_info\":\"\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"user_type\":\"ent\","
															+ "\"approved_time\":\"1700000000\",\"disabled_type\":\"\","
															+ "\"user_id\":1,\"card_type\":\"0\",\"card_name\":\"张三\","
															+ "\"card_no\":\"6222020200112233445\",\"prov_id\":\"310000\","
															+ "\"area_id\":\"310100\",\"bank_code\":\"01020000\","
															+ "\"branch_name\":\"示例银行上海分行\",\"cert_no\":\"310101199001011234\","
															+ "\"cert_validity_type\":0,\"cert_begin_date\":\"20150101\","
															+ "\"cert_end_date\":\"20350101\",\"mp\":\"13900139000\",\"apply_no\":\"\"}}"),
									@ExampleObject(
											name = "success-ent-nocard",
											summary = "ent 进件、无结算卡（31 键全量；audit_state=E → disabled_type=all）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"req_seq_id\":\"\","
															+ "\"sys_id\":\"6666000123456789\",\"huifu_id\":\"\",\"company_id\":1,"
															+ "\"is_update\":0,\"reg_name\":\"示例贸易有限公司\","
															+ "\"license_code\":\"91310000MA1FL0001Y\",\"license_validity_type\":1,"
															+ "\"license_begin_date\":\"20210101\",\"license_end_date\":\"\","
															+ "\"reg_prov_id\":\"310000\",\"reg_area_id\":\"310100\","
															+ "\"reg_district_id\":\"310101\",\"reg_detail\":\"示例路200号\","
															+ "\"legal_name\":\"李四\",\"legal_cert_no\":\"31010119851212001X\","
															+ "\"legal_cert_validity_type\":1,\"legal_cert_begin_date\":\"20160101\","
															+ "\"legal_cert_end_date\":\"\",\"contact_name\":\"李四\","
															+ "\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\","
															+ "\"audit_state\":\"E\",\"audit_desc\":\"\",\"error_info\":\"\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"user_type\":\"ent\","
															+ "\"approved_time\":\"1700000000\",\"disabled_type\":\"all\"}}"),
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_ent.info】\"}"))),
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
	@Activated(routeAlias = "bspay.user_ent.info")
	@GetMapping(value = "/user_ent/get", name = "获取企业用户对象")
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
			summary = "创建企业用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（Content-Type 含 application/json 时读 JSON，否则读参数 Map；缺失报「请求体不能为空」HTTP 200+422）。"
							+ " body 的 company_id 被 JWT 覆盖忽略；contact_name 入参被忽略（强制写为 legal_name）；"
							+ "legal_name 超 20 码点截断、reg_detail 超 60 码点截断；normalize 派生的 card_name 未被落库使用，"
							+ "结算卡持卡人姓名恒取 legal_name；license_regions_id（3 段）拆 reg_prov_id/reg_area_id/reg_district_id，"
							+ "card_regions_id（2 段）拆 prov_id/area_id。有效期类型/ent_type 仅校验可解析整数（不限枚举范围），"
							+ "card_type 仅 0 对公/1 对私（2 仅 update 接口接受）。"
							+ " 副作用（@Transactional 同事务三表插入）：bspay_user_ent 企业进件 + bspay_user_card 结算卡"
							+ "（user_type=ent，cert_* 取法人证件字段）+ bspay_entry_apply 开户申请（status=WAIT_APPROVE，"
							+ "operator 取 JWT：distributor→distributor_id，merchant 主账号→merchant_id，查无报「没有账号信息」）；"
							+ "sys_id 取 Redis bspaySetting 配置，缺失报「请先配置支付信息」。无第三方同步调用。"
							+ " 成功 data={status:true}。",
			operationId = "bspay.user_ent.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"企业进件字段（20 个被读取键；company_id/contact_name 入参被忽略；"
											+ "JSON 与表单/同名 query 等价）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserEntCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create-corporate",
														summary = "对公结算卡（card_type=0，须 bank_code/branch_name）",
														value =
																"{\"reg_name\":\"示例科技有限公司\",\"license_code\":\"91310000MA1FL0000X\",\"license_validity_type\":0,\"license_begin_date\":\"20200101\",\"license_end_date\":\"20400101\",\"license_regions_id\":[\"310000\",\"310100\",\"310101\"],\"reg_detail\":\"示例路100号\",\"legal_name\":\"张三\",\"legal_cert_no\":\"310101199001011234\",\"legal_cert_validity_type\":0,\"legal_cert_begin_date\":\"20150101\",\"legal_cert_end_date\":\"20350101\",\"contact_mobile\":\"13800138000\",\"ent_type\":3,\"card_no\":\"6222020200112233445\",\"card_regions_id\":[\"310000\",\"310100\"],\"card_type\":0,\"bank_code\":\"01020000\",\"branch_name\":\"示例银行上海分行\",\"mp\":\"13900139000\"}"),
												@ExampleObject(
														name = "create-personal-longterm",
														summary = "对私结算卡 + 长期有效（字符串形式类型；省市区逗号字符串）",
														value =
																"{\"reg_name\":\"示例贸易有限公司\",\"license_code\":\"91310000MA1FL0001Y\",\"license_validity_type\":\"1\",\"license_begin_date\":\"20210101\",\"license_regions_id\":\"310000,310100,310101\",\"reg_detail\":\"示例路200号\",\"legal_name\":\"李四\",\"legal_cert_no\":\"31010119851212001X\",\"legal_cert_validity_type\":\"1\",\"legal_cert_begin_date\":\"20160101\",\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":\"310000,310100\",\"card_type\":\"1\",\"mp\":\"13900139000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败（BadRequest/ResourceException，DINGO_422）也走 HTTP 200：data.status_code=422，"
								+ "message 如 企业名称必填 / 法人身份证号码格式错误 / 结算银行账户类型错误 / 请先配置支付信息 /"
								+ " 企业用户信息保存失败 / 结算卡创建失败 / 开户申请创建失败 / 没有账号信息 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserEntWriteSuccessEnvelopeDoc.class,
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
											value = "{\"data\":{\"message\":\"法人身份证号码格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-setting",
											summary = "未配置斗拱支付信息",
											value = "{\"data\":{\"message\":\"请先配置支付信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"JSON 解析失败：FlexibleBody 解析异常冒泡 → GlobalExceptionHandler.handleException"
								+ " → HTTP 500（见 500）；HttpMessageNotReadableException 才走本形态"
								+ "（ApiResult.fail(400, \"请求体格式错误\")，NON_NULL，data 省略）。",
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_ent.create】\"}"))),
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
	@Activated(routeAlias = "bspay.user_ent.create")
	@PostMapping(value = "/user_ent/create", name = "创建企业用户对象")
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
		userEntCreateService.create(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改企业用户对象(未开户)",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（缺失报「请求体不能为空」HTTP 200+422）。"
							+ " 校验与 create 同款 20 键 + id 必填（Number/数字字符串 >0，否则「Id必填」）；"
							+ "按 id+company_id 查企业进件，查无报「开户信息不存在」。"
							+ " 企业表按 26 列白名单 containsKey 更新：除校验字段外还接受 8 个可选直写键"
							+ "（req_seq_id/sys_id/huifu_id/is_update/audit_state/audit_desc/error_info/created，"
							+ "is_update/created 非数字 → HTTP 500）；原 audit_state 为 D/E 时跳过 legal_cert_no 列。"
							+ " 结算卡必存在（user_id+company_id+user_type=ent，查无报「未查询到更新数据」），"
							+ "更新卡号/省市/银行/支行/手机号及 cert_*（取法人证件字段，不受 D/E 跳过影响）；"
							+ "card_name 派生（card_type=1→legal_name，否则 reg_name），D/E 时不更新持卡人。"
							+ " contact_name 入参被忽略（强制=legal_name）；company_id 入参被 JWT 覆盖；"
							+ "reg_prov_id 等直传被 license_regions_id/card_regions_id 拆分覆盖。"
							+ " 副作用（@Transactional）：更新 bspay_user_ent + bspay_user_card，"
							+ "并新插一条 bspay_entry_apply（status=WAIT_APPROVE，重新待审核；operator 取 JWT，"
							+ "merchant 查无账号报「没有账号信息」）。不读支付配置、无第三方同步调用。成功 data={status:true}。",
			operationId = "bspay.user_ent.modify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"企业进件修改字段（29 个被读取键：id + 20 校验键 + 8 白名单可选直写键；"
											+ "company_id/contact_name/card_name 入参被忽略或派生）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserEntModifyBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "modify-corporate",
														summary = "对公结算卡修改（含可选直写 audit_desc）",
														value =
																"{\"id\":1,\"reg_name\":\"示例科技有限公司\",\"license_code\":\"91310000MA1FL0000X\",\"license_validity_type\":0,\"license_begin_date\":\"20200101\",\"license_end_date\":\"20400101\",\"license_regions_id\":[\"310000\",\"310100\",\"310101\"],\"reg_detail\":\"示例路100号\",\"legal_name\":\"张三\",\"legal_cert_no\":\"310101199001011234\",\"legal_cert_validity_type\":0,\"legal_cert_begin_date\":\"20150101\",\"legal_cert_end_date\":\"20350101\",\"contact_mobile\":\"13800138000\",\"ent_type\":3,\"card_no\":\"6222020200112233445\",\"card_regions_id\":[\"310000\",\"310100\"],\"card_type\":0,\"bank_code\":\"01020000\",\"branch_name\":\"示例银行上海分行\",\"mp\":\"13900139000\",\"audit_desc\":\"资料已补齐\"}"),
												@ExampleObject(
														name = "modify-personal-longterm",
														summary = "对私结算卡 + 长期有效（字符串形式类型；省市区逗号字符串）",
														value =
																"{\"id\":\"2\",\"reg_name\":\"示例贸易有限公司\",\"license_code\":\"91310000MA1FL0001Y\",\"license_validity_type\":\"1\",\"license_begin_date\":\"20210101\",\"license_regions_id\":\"310000,310100,310101\",\"reg_detail\":\"示例路200号\",\"legal_name\":\"李四\",\"legal_cert_no\":\"31010119851212001X\",\"legal_cert_validity_type\":\"1\",\"legal_cert_begin_date\":\"20160101\",\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":\"310000,310100\",\"card_type\":\"1\",\"mp\":\"13900139000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败（BadRequest/ResourceException，DINGO_422）也走 HTTP 200：data.status_code=422，"
								+ "message 如 Id必填 / 企业名称必填 / 开户信息不存在 / 未查询到更新数据 /"
								+ " 企业用户信息更新失败 / 结算卡更新失败 / 开户申请创建失败 / 没有账号信息 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserEntWriteSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（企业/结算卡更新，新申请待审核）",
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_ent.modify】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败与白名单 is_update/created 非数字（NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.user_ent.modify")
	@PostMapping(value = "/user_ent/modify", name = "修改企业用户对象(未开户)")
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
		userEntModifyService.modify(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新企业用户对象",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/非 Map/空/company_id 非 Number 或 ≤0"
							+ " 均按「未登录」401 包装）。双通道：@FlexibleBody 必填，JSON body 与表单/同名 query 参数等价"
							+ "（缺失报「请求体不能为空」HTTP 200+422）。"
							+ " 校验 25 键（文案与 create/modify 不同：营业执照号必填/注册地区必填/联系人手机必须是11位等）；"
							+ "card_type 允许 0/1/2；card_name 必填 ≤20 码点但随后被派生覆盖；cert_*（持卡人证件）必填校验。"
							+ " 副作用（无事务）：先把 bspay_user_ent 置 is_update=1 + 新 req_seq_id（yyyyMMddHHmmss+6 位随机）"
							+ "+ updated；再同步调汇付 V2UserBasicdataEntModify（仅企业基本资料 14 字段 + legal_cert_type=00；"
							+ "ent_type/卡字段/cert_*/legal_cert_end_date 不发送）；无论成败插 bspay_user_update_log"
							+ "（成功 audit_state=A，失败 B + 失败原因；data 为入参 JSON 快照）——失败时 is_update=1 已落库不回滚。"
							+ " 汇付失败统一报「数据更新失败: {原因}」（HTTP 200+422）；支付配置缺失报「请先配置支付信息」"
							+ "（须 sys_id/product_id/RSA 双钥）。结算卡与 entry_apply 均不更新。成功 data={status:true}。",
			operationId = "bspay.user_ent.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"企业进件更新字段（25 个被读取键：20 无条件必填 + 5 条件必填；"
											+ "仅企业基本资料发送汇付，卡字段/cert_*/ent_type 仅校验并记日志）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayUserEntUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update-corporate",
														summary = "对公卡（card_type=0，须 bank_code；持卡人证件仍需 cert_validity_type/cert_begin_date）",
														value =
																"{\"id\":1,\"reg_name\":\"示例科技有限公司\",\"license_code\":\"91310000MA1FL0000X\",\"license_validity_type\":0,\"license_begin_date\":\"20200101\",\"license_end_date\":\"20400101\",\"license_regions_id\":[\"310000\",\"310100\",\"310101\"],\"reg_detail\":\"示例路100号\",\"legal_name\":\"张三\",\"legal_cert_no\":\"310101199001011234\",\"legal_cert_validity_type\":0,\"legal_cert_begin_date\":\"20150101\",\"legal_cert_end_date\":\"20350101\",\"contact_mobile\":\"13800138000\",\"ent_type\":3,\"card_type\":0,\"card_name\":\"示例科技有限公司\",\"card_no\":\"6222020200112233445\",\"card_regions_id\":[\"310000\",\"310100\"],\"bank_code\":\"01020000\",\"cert_validity_type\":0,\"cert_begin_date\":\"20150101\",\"cert_end_date\":\"20350101\",\"mp\":\"13900139000\"}"),
												@ExampleObject(
														name = "update-personal",
														summary = "对私卡（card_type=1，须 cert_no；长期有效省结束日期；省市区逗号字符串）",
														value =
																"{\"id\":\"2\",\"reg_name\":\"示例贸易有限公司\",\"license_code\":\"91310000MA1FL0001Y\",\"license_validity_type\":\"1\",\"license_begin_date\":\"20210101\",\"license_regions_id\":\"310000,310100,310101\",\"reg_detail\":\"示例路200号\",\"legal_name\":\"李四\",\"legal_cert_no\":\"31010119851212001X\",\"legal_cert_validity_type\":\"1\",\"legal_cert_begin_date\":\"20160101\",\"contact_mobile\":\"13800138000\",\"ent_type\":\"3\",\"card_type\":\"1\",\"card_name\":\"李四\",\"card_no\":\"6217000010012345678\",\"card_regions_id\":\"310000,310100\",\"cert_no\":\"31010119851212001X\",\"cert_validity_type\":\"1\",\"cert_begin_date\":\"20160101\",\"mp\":\"13900139000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（汇付受理成功，"
								+ "审核结果异步）；业务失败也走 HTTP 200：data.status_code=422，message 如 Id必填 /"
								+ " 营业执照号必填 / 持卡人姓名必填 / 开户信息不存在 / 未查询到更新数据 /"
								+ " 数据更新失败: {汇付 resp_desc} / 请先配置支付信息 / 日志记录失败 / 请求体不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayUserEntWriteSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "汇付修改受理成功（update_log audit_state=A）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-huifu",
											summary = "汇付返回非 00000000（HTTP 仍 200，data.status_code=422；已记 B 日志）",
											value =
													"{\"data\":{\"message\":\"数据更新失败: 营业执照号与工商信息不一致\","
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.user_ent.update】\"}"))),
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
	@Activated(routeAlias = "bspay.user_ent.update")
	@PostMapping(value = "/user_ent/update", name = "更新企业用户对象")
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
		userEntUpdateService.update(companyId, jwtMap, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
