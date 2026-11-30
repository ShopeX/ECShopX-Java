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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayBankListParamErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayBankListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayGenerateKeySuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayIsOpenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLicenseSubmitCreateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLicenseUploadBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLicenseSubmitCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLicenseSubmitInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLicenseUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantEntryCreateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantEntryCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantEntryInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantResidentCreateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantResidentCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMerchantResidentInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayOpenAccountStepSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayOtherCatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayRegionsThirdListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayRegionsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayWxBusinessCatListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.domain.dto.AdapayAlipayIndustryCategoryTreeNodeDto;
import cn.shopex.ecshopx.adapay.domain.dto.AdapayBankCodesListRowDto;
import cn.shopex.ecshopx.adapay.domain.dto.AdapayRegionsListRowDto;
import cn.shopex.ecshopx.adapay.service.AdapayAlipayIndustryCategoryTreeService;
import cn.shopex.ecshopx.adapay.service.AdapayBankCodesQueryService;
import cn.shopex.ecshopx.adapay.service.AdapayRegionsQueryService;
import cn.shopex.ecshopx.adapay.service.AdapayRegionsThirdQueryService;
import cn.shopex.ecshopx.adapay.service.AdapayLicenseSubmitService;
import cn.shopex.ecshopx.adapay.service.AdapayMerchantEntryCreateService;
import cn.shopex.ecshopx.adapay.service.AdapayMerchantEntryInfoService;
import cn.shopex.ecshopx.adapay.service.AdapayMerchantResidentCreateService;
import cn.shopex.ecshopx.adapay.service.AdapayMerchantResidentInfoService;
import cn.shopex.ecshopx.adapay.service.AdapayOpenAccountGenerateKeyService;
import cn.shopex.ecshopx.adapay.service.AdapayOpenAccountIsOpenService;
import cn.shopex.ecshopx.adapay.service.AdapayOpenAccountOtherCatService;
import cn.shopex.ecshopx.adapay.service.AdapayOpenAccountStepService;
import cn.shopex.ecshopx.adapay.service.AdapaySubmitLicenseInfoService;
import cn.shopex.ecshopx.adapay.service.AdapayUploadLicenseFacadeService;
import cn.shopex.ecshopx.adapay.service.AdapayWxBusinessCategoryQueryService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.storage.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Adapay 开户", description = "汇付 Adapay 商户开户：证照上传、进件、结算与类目/地区基础数据")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("openAccountAdminV1")
@RequestMapping("/api/v1/adapay")
public class OpenAccountController {

	private final AdapayUploadLicenseFacadeService adapayUploadLicenseFacadeService;
	private final AdapayLicenseSubmitService adapayLicenseSubmitService;
	private final AdapayMerchantEntryCreateService adapayMerchantEntryCreateService;
	private final AdapayMerchantResidentCreateService adapayMerchantResidentCreateService;
	private final AdapayMerchantResidentInfoService adapayMerchantResidentInfoService;
	private final FileStorageService fileStorageService;
	private final AdapayAlipayIndustryCategoryTreeService adapayAlipayIndustryCategoryTreeService;
	private final AdapayBankCodesQueryService adapayBankCodesQueryService;
	private final AdapayRegionsQueryService adapayRegionsQueryService;
	private final AdapayRegionsThirdQueryService adapayRegionsThirdQueryService;
	private final AdapayOpenAccountGenerateKeyService adapayOpenAccountGenerateKeyService;
	private final AdapayOpenAccountIsOpenService adapayOpenAccountIsOpenService;
	private final AdapayOpenAccountStepService adapayOpenAccountStepService;
	private final AdapaySubmitLicenseInfoService adapaySubmitLicenseInfoService;
	private final AdapayMerchantEntryInfoService adapayMerchantEntryInfoService;
	private final AdapayOpenAccountOtherCatService adapayOpenAccountOtherCatService;
	private final AdapayWxBusinessCategoryQueryService adapayWxBusinessCategoryQueryService;

	public OpenAccountController(
			AdapayUploadLicenseFacadeService adapayUploadLicenseFacadeService,
			AdapayLicenseSubmitService adapayLicenseSubmitService,
			AdapayMerchantEntryCreateService adapayMerchantEntryCreateService,
			AdapayMerchantResidentCreateService adapayMerchantResidentCreateService,
			AdapayMerchantResidentInfoService adapayMerchantResidentInfoService,
			FileStorageService fileStorageService,
			AdapayAlipayIndustryCategoryTreeService adapayAlipayIndustryCategoryTreeService,
			AdapayBankCodesQueryService adapayBankCodesQueryService,
			AdapayRegionsQueryService adapayRegionsQueryService,
			AdapayRegionsThirdQueryService adapayRegionsThirdQueryService,
			AdapayOpenAccountGenerateKeyService adapayOpenAccountGenerateKeyService,
			AdapayOpenAccountIsOpenService adapayOpenAccountIsOpenService,
			AdapayOpenAccountStepService adapayOpenAccountStepService,
			AdapaySubmitLicenseInfoService adapaySubmitLicenseInfoService,
			AdapayMerchantEntryInfoService adapayMerchantEntryInfoService,
			AdapayOpenAccountOtherCatService adapayOpenAccountOtherCatService,
			AdapayWxBusinessCategoryQueryService adapayWxBusinessCategoryQueryService) {
		this.adapayUploadLicenseFacadeService = adapayUploadLicenseFacadeService;
		this.adapayLicenseSubmitService = adapayLicenseSubmitService;
		this.adapayMerchantEntryCreateService = adapayMerchantEntryCreateService;
		this.adapayMerchantResidentCreateService = adapayMerchantResidentCreateService;
		this.adapayMerchantResidentInfoService = adapayMerchantResidentInfoService;
		this.fileStorageService = fileStorageService;
		this.adapayAlipayIndustryCategoryTreeService = adapayAlipayIndustryCategoryTreeService;
		this.adapayBankCodesQueryService = adapayBankCodesQueryService;
		this.adapayRegionsQueryService = adapayRegionsQueryService;
		this.adapayRegionsThirdQueryService = adapayRegionsThirdQueryService;
		this.adapayOpenAccountGenerateKeyService = adapayOpenAccountGenerateKeyService;
		this.adapayOpenAccountIsOpenService = adapayOpenAccountIsOpenService;
		this.adapayOpenAccountStepService = adapayOpenAccountStepService;
		this.adapaySubmitLicenseInfoService = adapaySubmitLicenseInfoService;
		this.adapayMerchantEntryInfoService = adapayMerchantEntryInfoService;
		this.adapayOpenAccountOtherCatService = adapayOpenAccountOtherCatService;
		this.adapayWxBusinessCategoryQueryService = adapayWxBusinessCategoryQueryService;
	}

	@Operation(
			summary = "是否开通",
			description =
					"按 JWT 租户 company_id 计算 Adapay 开户完成态（无 query/body 入参）："
							+ " 综合进件（merchant_entry.status=succeeded）、入驻（merchant_resident.status=succeeded）、"
							+ "证照审核（submit_license.audit_status=P）三段计算 step，step=4 → data.status=true。"
							+ " 写副作用（@Transactional）：step=3 且入驻 update_time 距今超 5 天（5×24h）且审核态非 I 时，"
							+ "回退 step=1 并把进件/入驻 status 置 failed（进件 error_msg="
							+ "「入驻成功后5个工作日内没有提交证照」）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 成功 data 固定 {status:布尔}。",
			operationId = "adapay.is_open")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success、data={status}（布尔开通态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayIsOpenSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-open",
											summary = "已完成开户",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-not-open",
											summary = "未完成开户（含超时回退）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.is_open")
	@GetMapping(value = "/is_open", name = "是否开通")
	public ResponseEntity<ApiResult<Map<String, Object>>> isOpen(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		boolean ok = adapayOpenAccountIsOpenService.isOpen(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", ok)));
	}

	@Operation(
			summary = "创建开户进件申请",
			description =
					"按 JWT 租户 company_id 创建 Adapay 开户进件（@FlexibleBody，JSON/form 双通道；"
							+ "全键 toString、null → 空串、不 trim）。"
							+ " 校验 24 键（见 schema）：手机号类 11 位纯数字、邮箱正则、身份证 18 位正则、"
							+ "其余非空白；entry_mer_type 强制覆盖为 \"1\"（企业），故 license_code 与"
							+ " mer_start_valid_date/mer_valid_date 必填，小微对私限制分支不可达。"
							+ " **代码现状**：校验通过后组装 request_id=merchant_entry_{company_id}_{ts} 并读支付配置，"
							+ "随后恒抛「暂不支持开户流程」——本接口当前不可能返回成功，无落库/出站副作用。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（DINGO/DINGO_422）。",
			operationId = "adapay.merchant_entry.create",
			requestBody =
					@RequestBody(
							description = "开户进件字段（JSON 或 form 双通道）；25 键语义与校验见 schema",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayMerchantEntryCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "entry-create",
															summary = "企业进件（字段值取自测试夹具/种子数据/演示形态）",
															value =
																	"{\"usr_phone\":\"13800138000\",\"cont_name\":\"张三\","
																			+ "\"cont_phone\":\"13800138000\",\"customer_email\":\"a@b.com\","
																			+ "\"mer_name\":\"示例科技有限公司\",\"mer_short_name\":\"示例科技\","
																			+ "\"license_code\":\"91110000123456789X\","
																			+ "\"reg_addr\":\"北京市东城区示例路1号\","
																			+ "\"cust_addr\":\"北京市东城区示例路1号\",\"cust_tel\":\"010-12345678\","
																			+ "\"mer_start_valid_date\":\"20231127\","
																			+ "\"mer_valid_date\":\"20991231\",\"legal_name\":\"李四\","
																			+ "\"legal_idno\":\"110101199001011234\","
																			+ "\"legal_mp\":\"13800138000\","
																			+ "\"legal_start_cert_id_expires\":\"20231127\","
																			+ "\"legal_id_expires\":\"20991231\",\"card_id_mask\":\"622200\","
																			+ "\"bank_code\":\"01020000\",\"card_name\":\"示例科技有限公司\","
																			+ "\"bank_acct_type\":\"1\",\"prov_code\":\"0011\","
																			+ "\"area_code\":\"1100\",\"is_sms\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。代码保留成功形态：ApiResult code=200、msg=success、data={status:true}"
								+ "（当前不可达）；实际失败均走 HTTP 200：Dingo 信封 data.message +"
								+ " data.status_code=422（注册手机号格式不正确 / 商户名必填 / 营业执照编码 企业时必填 /"
								+ " 暂不支持开户流程 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMerchantEntryCreateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-supported",
											summary = "当前实现恒报（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"暂不支持开户流程\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-phone",
											summary = "注册手机号非 11 位",
											value = "{\"data\":{\"message\":\"注册手机号格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-license",
											summary = "营业执照编码缺失",
											value = "{\"data\":{\"message\":\"营业执照编码 企业时必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "success-reserved",
											summary = "代码保留成功形态（当前不可达）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.merchant_entry.create")
	@PostMapping(value = "/merchant_entry/create", name = "创建开户进件申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> merchantEntryCreate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		long operatorId = 0L;
		Object operatorIdRaw = jwtMap.get("operator_id");
		if (operatorIdRaw instanceof Number) {
			operatorId = ((Number) operatorIdRaw).longValue();
		}

		Map<String, String> params = normalizeMerchantEntryBody(body == null ? Map.of() : body);
		adapayMerchantEntryCreateService.createOrThrowDisabled(companyId, operatorId, params);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static Map<String, String> normalizeMerchantEntryBody(Map<String, Object> body) {
		Map<String, String> out = new LinkedHashMap<>();
		for (Map.Entry<String, Object> e : body.entrySet()) {
			Object v = e.getValue();
			if (v == null) {
				out.put(e.getKey(), "");
			} else if (v instanceof String s) {
				out.put(e.getKey(), s);
			} else {
				out.put(e.getKey(), String.valueOf(v));
			}
		}
		return out;
	}

	@Operation(
			summary = "开户进件详情",
			description =
					"按 JWT 租户 company_id 查询 adapay_merchant_entry 首条（无 query/body 入参）："
							+ " 查无返回 data=[]（空数组）；有记录返回 42 键：敏感字段 usr_phone/cont_name/"
							+ "cont_phone/cust_tel/legal_name/legal_idno/legal_mp/card_id_mask/card_name 解密后明文；"
							+ "test_api_key/live_api_key/login_pwd 等库值原样；bank_name/prov_name/area_name"
							+ " 按 code 反查（查无空串）。status 枚举 succeeded/failed/pending。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.merchant_entry.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success；data 为 42 键详情对象或查无记录的 []。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayMerchantEntryInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（字段值取自测试夹具/种子数据/演示形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"request_id\":\"merchant_entry_1_1700000000\","
															+ "\"usr_phone\":\"13800138000\",\"cont_name\":\"张三\","
															+ "\"cont_phone\":\"13800138000\",\"customer_email\":\"a@b.com\","
															+ "\"mer_name\":\"示例科技有限公司\",\"mer_short_name\":\"示例科技\","
															+ "\"license_code\":\"91110000123456789X\","
															+ "\"reg_addr\":\"北京市东城区示例路1号\","
															+ "\"cust_addr\":\"北京市东城区示例路1号\",\"cust_tel\":\"010-12345678\","
															+ "\"mer_start_valid_date\":\"20231127\",\"mer_valid_date\":\"20991231\","
															+ "\"legal_name\":\"李四\",\"legal_type\":\"0\","
															+ "\"legal_idno\":\"110101199001011234\",\"legal_mp\":\"13800138000\","
															+ "\"legal_start_cert_id_expires\":\"20231127\","
															+ "\"legal_id_expires\":\"20991231\",\"card_id_mask\":\"622200\","
															+ "\"bank_code\":\"01020000\",\"card_name\":\"示例科技有限公司\","
															+ "\"bank_acct_type\":\"1\",\"prov_code\":\"0011\",\"area_code\":\"1100\","
															+ "\"rsa_public_key\":null,\"entry_mer_type\":\"1\","
															+ "\"test_api_key\":null,\"live_api_key\":null,\"login_pwd\":null,"
															+ "\"app_id_list\":null,\"sign_view_url\":null,\"is_sms\":\"1\","
															+ "\"status\":\"succeeded\",\"error_msg\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"bank_name\":\"中国工商银行\","
															+ "\"prov_name\":\"北京市\",\"area_name\":\"北京市\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无进件记录（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.merchant_entry.info")
	@GetMapping(value = "/merchant_entry/info", name = "开户进件详情")
	public ResponseEntity<ApiResult<Object>> merchantEntryInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Object data = adapayMerchantEntryInfoService.merchantEntryInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取结算银行列表",
			description =
					"查询 adapay_bank_codes 银行代码表（全局静态字典，不按租户过滤），"
							+ " 返回行仅 id/bank_name/bank_code 三键（snake_case），无 total_count。"
							+ " bank_name 非空时 LIKE %值% 模糊过滤（空串不过滤，不 trim）。"
							+ " 分页：page 缺省 1；page_size 缺省 20；page_size≤0 时不分页返回全量；"
							+ " page/page_size 须为整数，否则 HTTP 400「参数类型错误: {参数名}」。"
							+ " 鉴权面 admin：Operator JWT（Authorization: Bearer），POS JWT 白名单同样放行；"
							+ " 鉴权失败由过滤器/拦截器直接写 401 Dingo 信封（data.message/data.status_code），"
							+ " 租户/账号校验失败写 403 ApiResult。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.bank.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success，data 为银行数组"
								+ "（当前页；page_size≤0 时全量；无匹配时 []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = AdapayBankListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（bank_name=工商银行 模糊匹配示例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":8,"
															+ "\"bank_name\":\"中国工商银行\",\"bank_code\":\"01020000\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配银行",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "page/page_size 非整数（GlobalExceptionHandler.handleTypeMismatch），data 省略。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = AdapayBankListParamErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"租户/账号校验失败（CompanysActivationService.checkUserAuth 抛 ResourceException，"
								+ "拦截器转 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												summary = "校验失败（缺省文案）",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.bank.list")
	@GetMapping(value = "/bank/list", name = "获取结算银行列表")
	public ResponseEntity<ApiResult<List<AdapayBankCodesListRowDto>>> getBanksLists(
			@Parameter(
							description = "银行名称模糊过滤（LIKE %值%）；可选，空串不过滤，不 trim",
							example = "工商银行")
					@RequestParam(value = "bank_name", required = false) String bankName,
			@Parameter(description = "页码；可选，缺省 1；须为整数，否则 400", example = "1")
					@RequestParam(value = "page", required = false) Integer page,
			@Parameter(
							description = "每页条数；可选，缺省 20；≤0 时不分页返回全量；须为整数，否则 400",
							example = "20")
					@RequestParam(value = "page_size", required = false) Integer pageSize) {
		return ResponseEntity.ok(
				ApiResult.ok(adapayBankCodesQueryService.getBanksLists(bankName, page, pageSize)));
	}

	@Operation(
			summary = "获取省市列表(四位码)",
			description =
					"按父级记录 id（query pid）查询 adapay_regions 子地区（id 升序，全量不分页，"
							+ "全局静态字典不按租户过滤）：pid 宽松解析——trim 后 Long.parseLong，"
							+ "空白/非数字归 0（即返回顶级省列表）；缺省 \"0\"。"
							+ " 行 4 键 snake_case：id/area_name/pid/area_code（四位码，如 0011 北京市/1100 北京市）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth，本方法不读取 JWT 业务字段）。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.regions.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success，data 为子地区数组（无匹配 []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayRegionsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-provinces",
											summary = "pid=0（顶级省，节选首条）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,"
															+ "\"area_name\":\"北京市\",\"pid\":0,\"area_code\":\"0011\"}]}"),
									@ExampleObject(
											name = "success-cities",
											summary = "pid=1（北京的下级市）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,"
															+ "\"area_name\":\"北京市\",\"pid\":1,\"area_code\":\"1100\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无子地区",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.regions.list")
	@GetMapping(value = "/regions/list", name = "获取省市列表(四位码)")
	public ResponseEntity<ApiResult<List<AdapayRegionsListRowDto>>> getRegionsLists(
			@Parameter(
							description =
									"父级记录 id（adapay_regions.pid 匹配值）；缺省 \"0\"=顶级省；"
											+ "宽松解析：空白/非数字归 0",
							example = "0")
					@RequestParam(value = "pid", required = false, defaultValue = "0") String pid) {
		return ResponseEntity.ok(ApiResult.ok(adapayRegionsQueryService.getRegionsLists(pid)));
	}

	@Operation(
			summary = "获取省市区列表(六位码或九位码)",
			description =
					"按父级记录 id（query pid）查询 adapay_regions_third 子地区（id 升序，全量不分页，"
							+ "全局静态字典不按租户过滤）：pid 宽松解析——trim 后 Long.parseLong，"
							+ "空白/非数字归 0（即返回顶级省列表）；缺省 \"0\"。"
							+ " 行 4 键 snake_case：id/area_name/pid/area_code（六位码，如 310000 上海/"
							+ "310100 上海市/310114 嘉定区）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth，本方法不读取 JWT 业务字段）。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.regions_third.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success，data 为子地区数组（无匹配 []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayRegionsThirdListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-provinces",
											summary = "pid=0（顶级省，节选首条；真实数据含全部省级）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,"
															+ "\"area_name\":\"上海\",\"pid\":0,\"area_code\":\"310000\"}]}"),
									@ExampleObject(
											name = "success-cities",
											summary = "pid=1（上海的下级市）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,"
															+ "\"area_name\":\"上海市\",\"pid\":1,\"area_code\":\"310100\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无子地区",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.regions_third.list")
	@GetMapping(value = "/regions_third/list", name = "获取省市区列表(六位码或九位码)")
	public ResponseEntity<ApiResult<List<AdapayRegionsListRowDto>>> getRegionsThirdLists(
			@Parameter(
							description =
									"父级记录 id（adapay_regions_third.pid 匹配值）；缺省 \"0\"=顶级省；"
											+ "宽松解析：空白/非数字归 0",
							example = "0")
					@RequestParam(value = "pid", required = false, defaultValue = "0") String pid) {
		return ResponseEntity.ok(ApiResult.ok(adapayRegionsThirdQueryService.getRegionsThirdLists(pid)));
	}

	@Operation(
			summary = "商户入驻申请",
			description =
					"按 JWT 租户 company_id 提交 Adapay 商户入驻（@FlexibleBody 9 键，JSON/form 双通道）："
							+ " fee_type/wx_category/model_type/mer_type/province_code/city_code/district_code/"
							+ "adapay_fee_mode 必填（trim）；wx_category 按 fee_type+名称查表换类目 id；"
							+ "add_value_list 渠道归一（wx_lite 须 appid 且自动补 wx_pub；wx_pub 须 appid+path；"
							+ "alipay/alipay_wap/alipay_qr 归一空串；空数组→{}；其余「未支持支付渠道」）。"
							+ " 前置：须已有进件（查无「请先完成开户进件」）且 app_id_list 非空 JSON 数组"
							+ "（「应用ID列表不能为空」/「app_id_list JSON格式错误」/「应用ID列表数据不完整」）。"
							+ " **代码现状**：组装 MerchantConf.create 出站参数（request_id="
							+ "merchant_resident_{company_id}_{ts}）后恒抛「暂不支持开户流程」——当前不可能返回成功，"
							+ "无落库/出站副作用。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。",
			operationId = "adapay.merchant_resident.create",
			requestBody =
					@RequestBody(
							description = "商户入驻字段（JSON 或 form 双通道）；9 键语义与渠道归一见 schema",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayMerchantResidentCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "resident-create",
															summary = "线上服务商入驻（编码取自种子数据；appid 为演示形态）",
															value =
																	"{\"fee_type\":\"01\",\"wx_category\":\"企业\",\"model_type\":\"1\","
																			+ "\"mer_type\":\"3\",\"province_code\":\"310000\","
																			+ "\"city_code\":\"310100\",\"district_code\":\"310114\","
																			+ "\"adapay_fee_mode\":\"I\","
																			+ "\"add_value_list\":{\"wx_lite\":{\"appid\":\"wx1234567890abcdef\"},"
																			+ "\"alipay\":\"\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。代码保留成功形态：ApiResult code=200、msg=success、data={status:true}"
								+ "（当前不可达）；实际失败均走 HTTP 200：Dingo 信封 data.message +"
								+ " data.status_code=422（费率类型必填 / 微信经营类目不存在 / 请先完成开户进件 /"
								+ " 小程序appi必填 / 暂不支持开户流程 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMerchantResidentCreateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-supported",
											summary = "当前实现恒报（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"暂不支持开户流程\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-entry",
											summary = "未完成开户进件",
											value = "{\"data\":{\"message\":\"请先完成开户进件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-category",
											summary = "微信经营类目查无",
											value = "{\"data\":{\"message\":\"微信经营类目不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "success-reserved",
											summary = "代码保留成功形态（当前不可达）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.merchant_resident.create")
	@PostMapping(value = "/merchant_resident/create", name = "商户入驻申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> merchantResidentCreate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		adapayMerchantResidentCreateService.apply(companyId, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商户入驻详情",
			description =
					"按 JWT 租户 company_id 查询 adapay_merchant_resident 首条（无 query/body 入参）："
							+ " 查无返回 data=[]（空数组）；有记录返回 23 固定键（字符串 null → 空串）+ 条件键："
							+ "authorizer_appid（add_value_list 合法 JSON 且 wx_lite.appid 非空文本）、"
							+ "wx_category_name（wx_category 非空白，按类目 id 反查名称）、"
							+ "province_name/city_name/district_name（对应六位码非空白，反查 adapay_regions_third，"
							+ "查无空串）。add_value_list 为 JSON 字符串原样透传。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.merchant_resident.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success；data 为详情对象或查无记录的 []。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayMerchantResidentInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（编码/名称取自种子数据；appid 为演示形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"request_id\":\"merchant_resident_1_1700000000\","
															+ "\"sub_api_key\":\"\",\"fee_type\":\"01\",\"app_id\":\"app-x\","
															+ "\"wx_category\":\"756\",\"alipay_category\":\"\",\"cls_id\":\"\","
															+ "\"model_type\":\"1\",\"mer_type\":\"3\","
															+ "\"province_code\":\"310000\",\"city_code\":\"310100\","
															+ "\"district_code\":\"310114\","
															+ "\"add_value_list\":\"{\\\"wx_lite\\\":{\\\"appid\\\":"
															+ "\\\"wx1234567890abcdef\\\"},\\\"wx_pub\\\":{\\\"appid\\\":"
															+ "\\\"wx1234567890abcdef\\\"}}\",\"status\":\"succeeded\","
															+ "\"adapay_fee_mode\":\"I\",\"alipay_stat\":\"\",\"alipay_stat_msg\":\"\","
															+ "\"wx_stat\":\"\",\"wx_stat_msg\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,"
															+ "\"authorizer_appid\":\"wx1234567890abcdef\","
															+ "\"wx_category_name\":\"企业\",\"province_name\":\"上海\","
															+ "\"city_name\":\"上海市\",\"district_name\":\"嘉定区\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无入驻记录（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.merchant_resident.info")
	@GetMapping(value = "/merchant_resident/info", name = "商户入驻详情")
	public ResponseEntity<ApiResult<Object>> merchantResidentInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Object data = adapayMerchantResidentInfoService.merchantResidentInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取微信经营类目",
			description =
					"查询 adapay_wx_business_category 微信经营类目（全局静态字典，全量不分页）："
							+ " fee_type 非空精确过滤（01 线上/02 线下）；merchant_type_name 非空 LIKE 模糊"
							+ "（商户种类名称，如 企业/个体户/小微商户）。"
							+ " 行按 merchant_type_name+business_category_id 去重（保留首条）；"
							+ "data={total_count,list}，total_count 为去重前计数（可能大于 list 长度）。"
							+ " 行 5 键：id/fee_type/fee_type_name/merchant_type_name/business_category_id"
							+ "（merchant_type_name 即入驻接口 wx_category 传值）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth，本方法不读取 JWT 业务字段）。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.wx_business_cat.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success、data={total_count,list}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayWxBusinessCatListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "fee_type=01&merchant_type_name=企业（种子数据首条）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"fee_type\":\"01\","
															+ "\"fee_type_name\":\"标准费率线上\","
															+ "\"merchant_type_name\":\"企业\","
															+ "\"business_category_id\":\"756\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配类目",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.wx_business_cat.list")
	@GetMapping(value = "/wx_business_cat/list", name = "获取微信经营类目")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxBusinessCatList(
			@Parameter(description = "费率类型精确过滤：01 线上 / 02 线下；可选（空串不过滤）", example = "01")
					@RequestParam(value = "fee_type", required = false) String feeType,
			@Parameter(description = "商户种类名称模糊过滤（LIKE）；可选（空串不过滤）", example = "企业")
					@RequestParam(value = "merchant_type_name", required = false) String merchantTypeName) {
		Map<String, Object> data =
				adapayWxBusinessCategoryQueryService.getWxBusinessCatList(feeType, merchantTypeName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取支付宝行业类目",
			description =
					"全量读取 adapay_alipay_industry_category 表并按 parent_id 组装三级类目树"
							+ "（顶级 parent_id=0；category_level=3 的叶子节点省略 children 键，"
							+ "其余层级 children 恒有键、无子分类时为 []）。"
							+ " 节点字段 snake_case：id/category_name/parent_id/category_level/"
							+ "alipay_cls_id/alipay_category_id；一、二级节点 alipay_cls_id 与"
							+ " alipay_category_id 为 null，三级叶子才有值；种子数据部分名称含尾随空格，原样返回。"
							+ " 无 query/path/body 入参；不按租户过滤（全局静态字典）。"
							+ " 鉴权面 admin：Operator JWT（Authorization: Bearer），POS JWT 白名单同样放行；"
							+ " 鉴权失败由过滤器/拦截器直接写 401 Dingo 信封（data.message/data.status_code），"
							+ " 租户/账号校验失败写 403 ApiResult。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.alipay_industry_cat.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success，data 为顶级类目数组"
								+ "（children 逐级嵌套；表空时 data=[]）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（节选「零售业」分支至三级叶子；真实数据共约 300 条）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,"
															+ "\"category_name\":\"零售业 \",\"parent_id\":0,"
															+ "\"category_level\":1,\"alipay_cls_id\":null,"
															+ "\"alipay_category_id\":null,\"children\":[{\"id\":2,"
															+ "\"category_name\":\"综合零售 \",\"parent_id\":1,"
															+ "\"category_level\":2,\"alipay_cls_id\":null,"
															+ "\"alipay_category_id\":null,\"children\":[{\"id\":3,"
															+ "\"category_name\":\"百货商店 \",\"parent_id\":2,"
															+ "\"category_level\":3,\"alipay_cls_id\":207,"
															+ "\"alipay_category_id\":\"5311\"}]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "类目表为空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"租户/账号校验失败（CompanysActivationService.checkUserAuth 抛 ResourceException，"
								+ "拦截器转 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												summary = "校验失败（缺省文案）",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.alipay_industry_cat.list")
	@GetMapping(value = "/alipay_industry_cat/list", name = "获取支付宝行业类目")
	public ResponseEntity<ApiResult<List<AdapayAlipayIndustryCategoryTreeNodeDto>>> getAlipayIndustryCatList() {
		return ResponseEntity.ok(
				ApiResult.ok(adapayAlipayIndustryCategoryTreeService.getAlipayIndustryCatList()));
	}

	@Operation(
			summary = "上传商户证照",
			description =
					"multipart 上传证照图片（part file 必填 + query/form file_type 必填）："
							+ " file 空报「请上传图片」；file_type 空白报「证照类型必传」；读文件失败报「读取上传文件失败」。"
							+ " file_type 枚举（adapay_upload_license.file_type）：01 三证合一码 / 02 法人（小微负责人）"
							+ "身份证正面 / 03 反面 / 04 门店 / 05 开户许可证（小微银行卡正面）/ 06 股东身份证正面 /"
							+ " 07 反面 / 08 结算账号开户证明 / 09 网站截图 / 10 行业资质 / 11 ICP 备案 / 12 租赁合同 /"
							+ " 13 交易测试记录 / 14 业务场景证明。"
							+ " 副作用：文件先落存储 adapay/{毫秒时间戳}{6位随机}{原文件名}（原名缺失用 upload.bin），"
							+ "生成私有下载 URL（3600 秒）。"
							+ " **代码现状**：随后 facade 校验进件（查无报「请先完成开户进件」）并恒抛「暂不支持开户流程」"
							+ "——成功响应（data={}）为代码保留路径当前不可达，且已上传文件不回滚、不落 adapay_upload_license。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（DINGO_422）。",
			operationId = "adapay.license.upload",
			requestBody =
					@RequestBody(
							description =
									"multipart/form-data 全量请求体：文件 part file（必填）+ 字段 part file_type"
											+ "（file_type 也可经 query 提供）",
							required = true,
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema =
													@Schema(
															implementation =
																	AdapayLicenseUploadBodyDoc.class),
											examples =
													@ExampleObject(
															name = "license-upload",
															summary = "multipart 示例（file 为二进制图片）",
															value = "{\"file_type\":\"02\",\"file\":\"(binary)\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。代码保留成功形态：ApiResult code=200、msg=success、data={}（当前不可达）；"
								+ "实际失败均走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（请上传图片 / 证照类型必传 / 读取上传文件失败 / 图片url必传 / 请先完成开户进件 /"
								+ " 暂不支持开户流程）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayLicenseUploadSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-supported",
											summary = "当前实现恒报（HTTP 200，Dingo 422 信封；文件已落存储）",
											value = "{\"data\":{\"message\":\"暂不支持开户流程\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-entry",
											summary = "未完成开户进件",
											value = "{\"data\":{\"message\":\"请先完成开户进件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-file-type",
											summary = "file_type 缺失",
											value = "{\"data\":{\"message\":\"证照类型必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "success-reserved",
											summary = "代码保留成功形态（当前不可达）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.license.upload")
	@PostMapping(value = "/license/upload", name = "上传商户证照")
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadLicense(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@RequestPart("file") MultipartFile file,
			@Parameter(
							description =
									"证照类型；必填；01 三证合一码/02 身份证正面/03 反面/04 门店/05 开户许可证/06 股东正面/"
											+ "07 股东反面/08 结算证明/09 网站截图/10 行业资质/11 ICP/12 租赁/13 交易测试/14 业务证明",
							required = true,
							example = "02")
					@RequestParam(value = "file_type", required = false) String fileType) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		if (file == null || file.isEmpty()) {
			throw new BadRequestException("请上传图片");
		}
		if (!StringUtils.hasText(fileType)) {
			throw new BadRequestException("证照类型必传");
		}

		String originalFilename = file.getOriginalFilename();
		if (!StringUtils.hasText(originalFilename)) {
			originalFilename = "upload.bin";
		}
		String fileDir =
				"adapay/"
						+ System.currentTimeMillis()
						+ ThreadLocalRandom.current().nextInt(100000, 1000000)
						+ originalFilename;

		byte[] bytes;
		try {
			bytes = file.getBytes();
		} catch (IOException e) {
			throw new BadRequestException("读取上传文件失败");
		}
		fileStorageService.put("file", fileDir, bytes);

		String fileUrl = fileStorageService.privateDownloadUrl("file", fileDir, 3600);
		if (!StringUtils.hasText(fileUrl)) {
			throw new BadRequestException("图片url必传");
		}
		if (!StringUtils.hasText(fileType)) {
			throw new BadRequestException("证照类型必传");
		}

		adapayUploadLicenseFacadeService.uploadLicense(companyId, fileUrl, fileType, fileDir);
		return ResponseEntity.ok(ApiResult.ok(Map.of()));
	}

	@Operation(
			summary = "提交商户证照",
			description =
					"按 JWT 租户 company_id 提交商户证照审核（@FlexibleBody 19 键，JSON/form 双通道；"
							+ "值 toString、null → 空串、不 trim）。"
							+ " 校验：法人身份证正/反面与开户许可证 URL、is_sms 必填；企业商户（entry_mer_type=1）"
							+ "须三证合一码 URL；线上费率（fee_type=01）须 business_add、线下（02）须 store_url；"
							+ "股东四字段（cert_back_image_url/cert_front_image_url/cert_id/cert_name）任一非空则全必填，"
							+ "cert_id 须 18 位身份证正则。URL 须与 adapay_upload_license.file_url trim 后一致"
							+ "（否则「证照图片未匹配，请确认已上传且 URL 与上传返回一致」）。"
							+ " **代码现状**：服务组装出站报文（MerchantProfile.merProfileForAudit）后恒抛"
							+ "「暂不支持开户流程」——本接口当前不可能返回成功，无落库/出站副作用。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（DINGO/DINGO_422）。",
			operationId = "adapay.license_submit.create",
			requestBody =
					@RequestBody(
							description = "商户证照字段（JSON 或 form 双通道）；19 键语义与校验见 schema",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayLicenseSubmitCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "license-submit",
															summary = "线上企业商户提交（URL 为演示形态，须与上传返回一致）",
															value =
																	"{\"legal_certId_front_url\":\"https://example.com/storage/adapay/license/front.jpg\","
																			+ "\"legal_cert_id_back_url\":\"https://example.com/storage/adapay/license/back.jpg\","
																			+ "\"account_opening_permit_url\":\"https://example.com/storage/adapay/license/permit.jpg\","
																			+ "\"is_sms\":\"1\","
																			+ "\"social_credit_code_url\":\"https://example.com/storage/adapay/license/social.jpg\","
																			+ "\"business_add\":\"https://shop.example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。代码保留成功形态：ApiResult code=200、msg=success、data={status:true}"
								+ "（当前实现不可达）；实际失败均走 HTTP 200：Dingo 信封 data.message +"
								+ " data.status_code=422（法人身份证正面必传 / 是否短信提醒必传 / 股东信息必填 /"
								+ " 证照图片未匹配，请确认已上传且 URL 与上传返回一致 / 暂不支持开户流程 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayLicenseSubmitCreateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-not-supported",
											summary = "当前实现恒报（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"暂不支持开户流程\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-front-required",
											summary = "法人身份证正面缺失",
											value = "{\"data\":{\"message\":\"法人身份证正面必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pic-match",
											summary = "URL 未匹配到已上传证照",
											value =
													"{\"data\":{\"message\":\"证照图片未匹配，请确认已上传且 URL 与上传返回一致\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "success-reserved",
											summary = "代码保留成功形态（当前不可达）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.license_submit.create")
	@PostMapping(value = "/license_submit/create", name = "提交商户证照")
	public ResponseEntity<ApiResult<Map<String, Object>>> submitLicense(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, String> params = normalizeSubmitLicenseBody(body == null ? Map.of() : body);
		adapayLicenseSubmitService.submit(companyId, params);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static Map<String, String> normalizeSubmitLicenseBody(Map<String, Object> body) {
		Map<String, String> out = new LinkedHashMap<>();
		putNorm(out, body, "legal_certId_front_url");
		putNorm(out, body, "legal_cert_id_back_url");
		putNorm(out, body, "account_opening_permit_url");
		putNorm(out, body, "is_sms");
		putNorm(out, body, "social_credit_code_url");
		putNorm(out, body, "business_add");
		putNorm(out, body, "store_url");
		putNorm(out, body, "transaction_test_record_url");
		putNorm(out, body, "web_pic_url");
		putNorm(out, body, "lease_contract_url");
		putNorm(out, body, "settle_account_certificate_url");
		putNorm(out, body, "buss_support_materials_url");
		putNorm(out, body, "icp_registration_license_url");
		putNorm(out, body, "industry_qualify_doc_type");
		putNorm(out, body, "industry_qualify_doc_license_url");
		putNorm(out, body, "cert_back_image_url");
		putNorm(out, body, "cert_front_image_url");
		putNorm(out, body, "cert_id");
		putNorm(out, body, "cert_name");
		return out;
	}

	private static void putNorm(Map<String, String> out, Map<String, Object> body, String key) {
		Object v = body.get(key);
		if (v == null) {
			out.put(key, "");
		} else if (v instanceof String s) {
			out.put(key, s);
		} else {
			out.put(key, String.valueOf(v));
		}
	}

	@Operation(
			summary = "商户证照详情",
			description =
					"按 JWT 租户 company_id 查询 adapay_submit_license 首条："
							+ " 查无返回 data=[]（空数组）；有记录返回 23 固定列 + 条件键："
							+ " shareholder_info_list truthy（非空白且非\"0\"）且为非空 JSON 数组时派生"
							+ " cert_id/cert_name（首个股东）与 cert_back_image_url/cert_front_image_url"
							+ "（匹配上传记录才出现）；非法 JSON 报「股东信息格式错误」。"
							+ " 12 个 pic_id 列 truthy 且按 pic_id 匹配 adapay_upload_license 后，按上传 file_type"
							+ "（01 三证合一/02 身份证正面/03 反面/04 门店/05 开户许可/08 结算证明/09 网站截图/"
							+ "10 行业资质/11 ICP/12 租赁/13 交易测试/14 业务辅助；06/07 忽略）追加对应 *_url"
							+ "（私有下载链接 3600 秒）并汇总 file_dir（URL 键→存储路径，至少一个 URL 才出现）。"
							+ " 无 query/body 入参。鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.license_submit.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 为详情对象或 []；"
								+ "股东 JSON 非法也走 HTTP 200：Dingo 信封 data.message=股东信息格式错误 +"
								+ " data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayLicenseSubmitInfoSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（含股东信息与已解析 URL；样例值按代码规则构造）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"sub_api_key\":\"api_live_x\",\"social_credit_code_id\":\"pic_social\","
															+ "\"legal_certId_front_id\":\"pic_front\",\"legal_cert_id_back_id\":\"pic_back\","
															+ "\"account_opening_permit_id\":\"pic_permit\","
															+ "\"business_add\":\"https://shop.example.com\",\"store_id\":null,"
															+ "\"transaction_test_record_id\":null,\"web_pic_id\":null,"
															+ "\"lease_contract_id\":null,\"settle_account_certificate_id\":null,"
															+ "\"buss_support_materials_id\":null,\"icp_registration_license_id\":null,"
															+ "\"industry_qualify_doc_type\":\"4\",\"industry_qualify_doc_license_id\":null,"
															+ "\"shareholder_info_list\":\"[{\\\"certId\\\":\\\"110101199001011234\\\","
															+ "\\\"certName\\\":\\\"李四\\\",\\\"certBackImageId\\\":\\\"pic_sh_back\\\","
															+ "\\\"certFrontImageId\\\":\\\"pic_sh_front\\\"}]\",\"is_sms\":\"1\","
															+ "\"audit_status\":\"P\",\"audit_desc\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"cert_id\":\"110101199001011234\","
															+ "\"cert_name\":\"李四\","
															+ "\"cert_back_image_url\":\"https://example.com/storage/adapay/license/sh-back.jpg\","
															+ "\"cert_front_image_url\":\"https://example.com/storage/adapay/license/sh-front.jpg\","
															+ "\"social_credit_code_url\":\"https://example.com/storage/adapay/license/social.jpg\","
															+ "\"legal_certId_front_url\":\"https://example.com/storage/adapay/license/front.jpg\","
															+ "\"legal_cert_id_back_url\":\"https://example.com/storage/adapay/license/back.jpg\","
															+ "\"account_opening_permit_url\":\"https://example.com/storage/adapay/license/permit.jpg\","
															+ "\"file_dir\":{\"cert_back_image_url\":\"adapay/license/sh-back.jpg\","
															+ "\"cert_front_image_url\":\"adapay/license/sh-front.jpg\","
															+ "\"social_credit_code_url\":\"adapay/license/social.jpg\","
															+ "\"legal_certId_front_url\":\"adapay/license/front.jpg\","
															+ "\"legal_cert_id_back_url\":\"adapay/license/back.jpg\","
															+ "\"account_opening_permit_url\":\"adapay/license/permit.jpg\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无提交记录（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-shareholder",
											summary = "股东 JSON 非法（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"股东信息格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.license_submit.info")
	@GetMapping(value = "/license_submit/info", name = "商户证照详情")
	public ResponseEntity<ApiResult<Object>> submitLicenseInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Object data = adapaySubmitLicenseInfoService.submitLicenseInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商户开户步骤",
			description =
					"按 JWT 租户 company_id 汇总开户三段详情并计算步骤（@Transactional）："
							+ " data={step,info:{MerchantEntry,MerchantResident,SubmitLicense}}；"
							+ "子对象分别复用进件/入驻/证照详情键集（见对应 schema）；查无时前两者为 null"
							+ "（NON_NULL 下键省略）、SubmitLicense 为 []。"
							+ " step：1 未进件成功→2 进件 succeeded→3 入驻 succeeded→4 证照审核 P；"
							+ "step=3 且入驻超 5 天（5×24h）未提交证照且审核态非 I 时回退 1 并把进件/入驻 status 置"
							+ " failed（进件 error_msg=「入驻成功后5个工作日内没有提交证照」，写副作用）。"
							+ " @DataPass：x-datapass-block 属性/query truthy 或 demo 租户"
							+ "（ecshopx.common.demo-company-ids）时脱敏进件姓名/手机号/身份证/银行卡与证照"
							+ " cert_name/cert_id，证照 5 个 URL 键替换固定占位图。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。",
			operationId = "adapay.open_account.step")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success、data={step,info}；"
								+ "股东 JSON 非法等失败走 HTTP 200 Dingo 422 信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayOpenAccountStepSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-not-started",
											summary = "未开始开户（三段查无；NON_NULL 下 null 子对象键省略）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"step\":1,"
															+ "\"info\":{\"SubmitLicense\":[]}}}"),
									@ExampleObject(
											name = "success-step2",
											summary = "进件成功、未入驻（MerchantEntry 完整键集见 AdapayMerchantEntryInfoData）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"step\":2,"
															+ "\"info\":{\"MerchantEntry\":{\"id\":1,\"company_id\":1,"
															+ "\"request_id\":\"merchant_entry_1_1700000000\","
															+ "\"usr_phone\":\"13800138000\",\"cont_name\":\"张三\","
															+ "\"cont_phone\":\"13800138000\",\"customer_email\":\"a@b.com\","
															+ "\"mer_name\":\"示例科技有限公司\",\"mer_short_name\":\"示例科技\","
															+ "\"license_code\":\"91110000123456789X\","
															+ "\"reg_addr\":\"北京市东城区示例路1号\","
															+ "\"cust_addr\":\"北京市东城区示例路1号\",\"cust_tel\":\"010-12345678\","
															+ "\"mer_start_valid_date\":\"20231127\",\"mer_valid_date\":\"20991231\","
															+ "\"legal_name\":\"李四\",\"legal_type\":\"0\","
															+ "\"legal_idno\":\"110101199001011234\",\"legal_mp\":\"13800138000\","
															+ "\"legal_start_cert_id_expires\":\"20231127\","
															+ "\"legal_id_expires\":\"20991231\",\"card_id_mask\":\"622200\","
															+ "\"bank_code\":\"01020000\",\"card_name\":\"示例科技有限公司\","
															+ "\"bank_acct_type\":\"1\",\"prov_code\":\"0011\",\"area_code\":\"1100\","
															+ "\"rsa_public_key\":null,\"entry_mer_type\":\"1\","
															+ "\"test_api_key\":null,\"live_api_key\":null,\"login_pwd\":null,"
															+ "\"app_id_list\":null,\"sign_view_url\":null,\"is_sms\":\"1\","
															+ "\"status\":\"succeeded\",\"error_msg\":\"\",\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"bank_name\":\"中国工商银行\","
															+ "\"prov_name\":\"北京市\",\"area_name\":\"北京市\"},"
															+ "\"SubmitLicense\":[]}}}"),
									@ExampleObject(
											name = "fail-shareholder",
											summary = "证照股东 JSON 非法（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"股东信息格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "adapay.open_account.step")
	@GetMapping(value = "/open_account/step", name = "商户开户步骤")
	public ResponseEntity<ApiResult<Map<String, Object>>> openAccountStep(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> data = adapayOpenAccountStepService.openAccountStep(companyId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "生成RSA密钥",
			description =
					"生成一次性 1024 位 RSA 密钥对（KeyPairGenerator，无入参、不落库）："
							+ " data 固定两键 private_key（PKCS#8 DER Base64）与 public_key（X.509 SPKI DER Base64），"
							+ "均无 PEM 头尾。生成失败报「密钥生成失败」（HTTP 200 + Dingo 422）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth，本方法不读取 JWT 业务字段）。"
							+ " 无写库/异步/第三方副作用（密钥仅返回给调用方，服务端不保存）。",
			operationId = "adapay.generate.key")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={private_key,public_key}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message=密钥生成失败 + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayGenerateKeySuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "生成成功（example 为一次性 1024 位演示密钥对，勿在任何环境使用）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"private_key\":"
															+ "\"MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAOja9kTZxcgJZCoVCfjOFu/MaVxkAg03glbkueIa6zO3Zmlg"
															+ "y8b9A2SgpSOrByM++9/QM3d8ovou8h9u5oUYtdT2wU4SFAbaRSo72fdN57ptbwNfeBwg6Y7lGw4gS/58h2xMCCAnXdB0kEmm"
															+ "rGMuoyhKcd6VD68Qcg/6sEed+9s3AgMBAAECgYAJmMSfj84b8W8kYNuZWn0NgwIwoZqICuqfRCv5Cpz4860P2MJtQA48vnYv"
															+ "4yOXK0hcMAt++C8LWpX1/68Wey87NJQ1YuaE3gGfCwkuGpNhXVO7wWnpyr0IIS7pMM6UiCdi6PlowHLkrof5pjOzVt3NbUoR"
															+ "AvltZJS4ck/rA/eiyQJBAPTkR0PLeEhfaZLRXRKHrBpFyOZ3hxDJZX6zzfyBlFuku8eUGaIIpJEoYPjr+aoj73yriF/2VuqJ"
															+ "MiLB7Fw4bisCQQDzaupESwsPh3EsMASAzYg9QfVE/+Y6OXr8JsPQyQ43o/B1oyguW8ssOq6P3OO6ytQLVbW90xPn6beMpDUq"
															+ "k00lAkEArzt1nxZGQIs9cRgs4CiCxt3ujrMyy5lA7fPdTnSuYxEyaPIZkW9byp65HQVFxjAmmu/nCrurn/GCFYrsBWU/twJA"
															+ "cZ0cfQW9wuDH3QUIhQnpphXsIemDDvgXRCvfx8qf/S5ipLWjooervBgjs/g4vs2+zQ+TRWeI6fz3dAiM3DNmlQJAAmomtp97"
															+ "8z0cBzQL2k7AUWxEntWFtTgHCjh6zrYddERQ2VFUN/q8Bm6BaWI0v9HC4cd+IyUPCOPiEdmfM0TNXg==\","
															+ "\"public_key\":"
															+ "\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDo2vZE2cXICWQqFQn4zhbvzGlcZAINN4JW5LniGuszt2ZpYMvG/QNkoKUj"
															+ "qwcjPvvf0DN3fKL6LvIfbuaFGLXU9sFOEhQG2kUqO9n3Tee6bW8DX3gcIOmO5RsOIEv+fIdsTAggJ13QdJBJpqxjLqMoSnHe"
															+ "lQ+vEHIP+rBHnfvbNwIDAQAB\"}}"),
									@ExampleObject(
											name = "fail-generate",
											summary = "密钥生成失败（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"密钥生成失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.generate.key")
	@GetMapping(value = "/generate/key", name = "生成RSA密钥")
	public ResponseEntity<ApiResult<Map<String, String>>> generateKey() {
		Map<String, String> data = adapayOpenAccountGenerateKeyService.generateKey();
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "费率 入驻 商户分类",
			description =
					"返回开户静态枚举字典（无租户过滤，只读）：data 固定三键 fee_type（01 标准费率线上/"
							+ "02 标准费率线下）、model_type（1 服务商模式）、mer_type（按 query "
							+ "merchant_type_name 精确过滤：企业→2 国营/3 私营；个体户→5；政府事业单位→1/7；"
							+ "小微商户→8；其他组织→4 外资；其余值/缺失→[]）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth，本方法不读取 JWT 业务字段）。"
							+ " 无写库/异步/第三方副作用。",
			operationId = "adapay.other.cat")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success、data={fee_type,model_type,mer_type}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = AdapayOtherCatSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-enterprise",
											summary = "merchant_type_name=企业",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"fee_type\":[{\"code\":\"01\",\"name\":\"标准费率线上\"},"
															+ "{\"code\":\"02\",\"name\":\"标准费率线下\"}],"
															+ "\"model_type\":[{\"code\":\"1\",\"name\":\"服务商模式\"}],"
															+ "\"mer_type\":[{\"code\":\"2\",\"name\":\"国营企业\"},"
															+ "{\"code\":\"3\",\"name\":\"私营企业\"}]}}"),
									@ExampleObject(
											name = "success-no-filter",
											summary = "merchant_type_name 缺失/未知（mer_type 为空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"fee_type\":[{\"code\":\"01\",\"name\":\"标准费率线上\"},"
															+ "{\"code\":\"02\",\"name\":\"标准费率线下\"}],"
															+ "\"model_type\":[{\"code\":\"1\",\"name\":\"服务商模式\"}],"
															+ "\"mer_type\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败（OperatorJwtAuthenticationFilter / AdminAuthInterceptor 直接写出）："
								+ "缺失/非法 Authorization 为固定英文句；token 过期或校验失败为「登录验证错误」。"
								+ " Dingo 信封 data.message + data.status_code=401，无业务 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.other.cat")
	@GetMapping(value = "/other/cat", name = "费率 入驻 商户分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> otherCat(
			@Parameter(
							description =
									"商户种类名称过滤：企业 / 个体户 / 政府事业单位 / 小微商户 / 其他组织；可选；其余值 mer_type=[]",
							example = "企业")
					@RequestParam(value = "merchant_type_name", required = false) String merchantTypeName) {
		Map<String, Object> data = adapayOpenAccountOtherCatService.otherCat(merchantTypeName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
