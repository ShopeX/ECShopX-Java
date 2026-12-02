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

package cn.shopex.ecshopx.hfpay.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.hfpay.HfpayEnterapplyOpenSplitPort;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyApplyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyApplyEmptyEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyApplyPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyGetListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyGetListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyGetListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfFileActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfFileBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfFileBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfFileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfKaiHuActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfKaiHuBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfKaiHuBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyHfKaiHuSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyOpenSplitActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyOpenSplitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyOpenSplitBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyOpenSplitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplySaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplySaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplySaveBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplySaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayEnterapplyKaiHuService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayEnterapplyReadService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayEnterapplySaveService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileFacadeService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileRequestMergeService;
import cn.shopex.ecshopx.hfpay.service.payment.HfPayPaymentSettingService;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-汇付入驻", description = "汇付天下入驻申请信息读写与开户/文件/分账（hfpay enterapply）")
@RestController("hfpayEnterapplyAdminV1")
@RequestMapping("/api/v1")
public class HfpayEnterapplyController {

	private final HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService;
	private final HfpayHfFileFacadeService hfpayHfFileFacadeService;
	private final HfpayEnterapplyKaiHuService hfpayEnterapplyKaiHuService;
	private final HfpayEnterapplySaveService hfpayEnterapplySaveService;
	private final HfpayEnterapplyReadService hfpayEnterapplyReadService;
	private final HfpayEnterapplyOpenSplitPort hfpayEnterapplyOpenSplitPort;
	private final HfPayPaymentSettingService hfPayPaymentSettingService;
	private final LangueProperties langueProperties;

	public HfpayEnterapplyController(
			HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService,
			HfpayHfFileFacadeService hfpayHfFileFacadeService,
			HfpayEnterapplyKaiHuService hfpayEnterapplyKaiHuService,
			HfpayEnterapplySaveService hfpayEnterapplySaveService,
			HfpayEnterapplyReadService hfpayEnterapplyReadService,
			HfpayEnterapplyOpenSplitPort hfpayEnterapplyOpenSplitPort,
			HfPayPaymentSettingService hfPayPaymentSettingService,
			LangueProperties langueProperties) {
		this.hfpayHfFileRequestMergeService = hfpayHfFileRequestMergeService;
		this.hfpayHfFileFacadeService = hfpayHfFileFacadeService;
		this.hfpayEnterapplyKaiHuService = hfpayEnterapplyKaiHuService;
		this.hfpayEnterapplySaveService = hfpayEnterapplySaveService;
		this.hfpayEnterapplyReadService = hfpayEnterapplyReadService;
		this.hfpayEnterapplyOpenSplitPort = hfpayEnterapplyOpenSplitPort;
		this.hfPayPaymentSettingService = hfPayPaymentSettingService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取入驻信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）。distributor_id 可选（Long 绑定，非数字/越界 → 真实 400「参数类型错误: distributor_id」；"
							+ "缺省 → 查 distributor_id IS NULL 的平台入驻行）；apply_type 缺省 \"1\"（trim，空白回落 \"1\"；1 企业/2 个体户/3 个人；其他值原样查询）。"
							+ "查询：company_id + distributor_id（IS NULL/eq）+ apply_type，LIMIT 1。"
							+ "**data 双形态**（ApiResult<Object>）：命中 → 84 键详情行（72 列键 + 9 图片完整 URL（base=ecshopx.filesystem.import-image-public-base，"
							+ "local/base 空白 → \"\"）+ 3 控股股东展开键（JSON 数组首元素 custName/idCardType/idCard，空/非法 → \"\"）；见 HfpayEnterapplyApplyRow）；"
							+ "无命中 → **空形态 data=[]**（仍 HTTP 200 成功）。"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态；**ecshopx-hfpay 无包级 ExceptionAdvice**，"
							+ "@Activated(hfpay.enterapply.apply) 失败 → GlobalExceptionHandler 类级 Dingo(resource=DINGO) 分支包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:行|[]}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.enterapply.apply",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；Long 绑定，非数字/越界 → 真实 400「参数类型错误: distributor_id」；缺省 → 查平台入驻行 distributor_id IS NULL）", example = "1"),
				@Parameter(name = "apply_type", in = ParameterIn.QUERY, description = "入驻类型（可选，缺省 1；trim，空白回落 1；1 企业/2 个体户/3 个人；其他值原样查询，无命中 → data=[]）", example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=84 键详情行（见 HfpayEnterapplyApplyRow）；无命中 → 空形态 data=[]；"
								+ "@Activated 失败（类级 Dingo 包装）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplyApplySuccessEnvelopeDoc.class,
													HfpayEnterapplyApplyEmptyEnvelopeDoc.class,
													HfpayEnterapplyApplyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行仅示意部分键，全量 84 键见 HfpayEnterapplyApplyRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_enterapply_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":null,\"apply_type\":\"1\",\"corp_name\":\"示例企业\","
															+ "\"social_credit_code\":\"91310000MA1FL0000X\",\"status\":\"1\","
															+ "\"business_code_img_full_url\":\"\",\"controlling_shareholder_cust_name\":\"\","
															+ "\"created_at\":\"2026-01-01 00:00:00\",\"updated_at\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（空形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.apply】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query distributor_id 非数字/超 Long 范围"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayEnterapplyApplyPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.enterapply.apply")
	@GetMapping(value = "/hfpay/enterapply/apply", name = "获取入驻信息")
	public ResponseEntity<ApiResult<Object>> apply(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "distributor_id", required = false) Long distributorId,
			@RequestParam(value = "apply_type", defaultValue = "1") String applyType) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String at = applyType == null ? "1" : applyType.trim();
		if (at.isEmpty()) {
			at = "1";
		}
		Map<String, Object> data = hfpayEnterapplyReadService.getEnterapplyForApply(companyId, distributorId, at);
		if (data == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存入驻信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖；company_id 强制取 JWT。"
							+ "distributor_id 必填（null/空白/非数字 → 包装 422「缺少必填参数: distributor_id」；平台入驻传 0）；"
							+ "apply_type 必填 1 企业/2 个体户/3 个人（其他 → 包装 422「未知的入驻类型」）；按类型条件必填（见 schema 各键说明，缺失 → 包装 422 对应「XX必填」文案）。"
							+ "已有行 status=2/3 → 包装 422「该状态下不允许编辑」；已有行注入 hfpay_enterapply_id 走更新（客户端传入非空 ID 亦强制更新；行不存在 → 包装 422「未查询到更新数据」）；"
							+ "无行 → insert（status=1）。apply_type=1 时 controlling_shareholder 由控股股东 3 展开键序列化覆写；"
							+ "其余 hfpay_enterapply 列键（图片/汇付回执等）经 applyColumnData 白名单可选透传写入，未知键忽略。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 400/422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.enterapply.save) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:保存后入驻行}**（columnNamesData 72 列键，无详情扩展键；序列化/重查失败 → 包装 422「保存数据失败」）。"
							+ "副作用：hfpay_enterapply insert/update；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.enterapply.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存入驻信息入参（@FlexibleBody；distributor_id/apply_type 必填；按类型条件必填；其余列键可选透传）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayEnterapplySaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "corp",
														summary = "企业入驻（三证合一，仅示意部分必填键）",
														value =
																"{\"distributor_id\":1,\"apply_type\":\"1\",\"corp_license_type\":\"2\","
																		+ "\"corp_name\":\"示例企业\",\"social_credit_code\":\"91310000MA1FL0000X\","
																		+ "\"license_start_date\":\"2020-01-01\",\"license_end_date\":\"2040-01-01\","
																		+ "\"controlling_shareholder_cust_name\":\"张三\","
																		+ "\"controlling_shareholder_id_card_type\":\"1\","
																		+ "\"controlling_shareholder_id_card\":\"310101199001010000\","
																		+ "\"legal_name\":\"李四\",\"legal_id_card_type\":\"1\","
																		+ "\"legal_id_card\":\"310101199001010001\","
																		+ "\"legal_cert_start_date\":\"2020-01-01\",\"legal_cert_end_date\":\"2040-01-01\","
																		+ "\"legal_mobile\":\"13800000000\",\"contact_name\":\"王五\","
																		+ "\"contact_mobile\":\"13800000001\",\"contact_email\":\"a@example.com\","
																		+ "\"bank_acct_name\":\"示例企业\",\"bank_id\":\"102\","
																		+ "\"bank_acct_num\":\"6222020000000000000\",\"bank_prov\":\"310000\","
																		+ "\"bank_area\":\"310100\",\"bank_branch\":\"示例支行\"}"),
												@ExampleObject(
														name = "user",
														summary = "个人入驻",
														value =
																"{\"distributor_id\":1,\"apply_type\":\"3\",\"user_name\":\"张三\","
																		+ "\"id_card_type\":\"1\",\"id_card\":\"310101199001010000\","
																		+ "\"user_mobile\":\"13800000000\",\"bank_acct_num\":\"6222020000000000000\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=保存后入驻行（72 列键，见 HfpayEnterapplySaveRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplySaveSuccessEnvelopeDoc.class,
													HfpayEnterapplySaveBizFailEnvelopeDoc.class,
													HfpayEnterapplySaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（行仅示意部分键，全量 72 键见 HfpayEnterapplySaveRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_enterapply_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":1,\"apply_type\":\"1\",\"corp_license_type\":\"2\","
															+ "\"corp_name\":\"示例企业\",\"status\":\"1\","
															+ "\"controlling_shareholder\":\"[{\\\"custName\\\":\\\"张三\\\",\\\"idCardType\\\":\\\"1\\\",\\\"idCard\\\":\\\"310101199001010000\\\"}]\","
															+ "\"created_at\":\"2026-01-01 00:00:00\",\"updated_at\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "biz-distributor-missing",
											summary = "distributor_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"缺少必填参数: distributor_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-apply-type",
											summary = "apply_type 非法（包装 422）",
											value = "{\"data\":{\"message\":\"未知的入驻类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-status-locked",
											summary = "status=2/3 拒绝编辑（包装 422）",
											value = "{\"data\":{\"message\":\"该状态下不允许编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-required",
											summary = "条件必填缺失（包装 422，示例）",
											value = "{\"data\":{\"message\":\"企业名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.enterapply.save")
	@PostMapping(value = "/hfpay/enterapply/save", name = "保存入驻信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveEnterapply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		merged.put("company_id", companyId);
		Map<String, Object> data = hfpayEnterapplySaveService.saveEnterapply(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取店铺入驻列表信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）。page 缺省 1（<1 按 1）；pageSize 缺省 20（>0 → LIMIT/OFFSET 分页；≤0 → 不分页全量）；"
							+ "page/pageSize/distributor_id 非数字/越界 → 真实 400「参数类型错误: {name}」（Spring 绑定，先于方法体）。"
							+ "name → 店铺名 LIKE 模糊；province/city/area → 店铺省/市/区 eq；distributor_id → 店铺 eq（平台行 distributor_id NULL 不命中）；"
							+ "**mobile 仅兼容接收，不参与过滤**。固定过滤：company_id + apply_type IN ('1','2','3')。"
							+ "行 = JOIN 4 列（hfpay_enterapply_id/distributor_id/status/name=distribution_distributor.name LEFT JOIN）+ status_msg"
							+ "（1 未提交开户信息/2 审核中/3 审核成功/4 审核失败/其他 \"\"）；distributor_id/name 恒出现（NULL 保留 null）；hfpay_enterapply_id 倒序。"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态；**ecshopx-hfpay 无包级 ExceptionAdvice**，"
							+ "@Activated(hfpay.enterapply.getlist) 失败 → GlobalExceptionHandler 类级 Dingo(resource=DINGO) 分支包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**（无命中 list=[]、total_count=0）。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.enterapply.getlist",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（可选，缺省 1；<1 按 1；int 绑定，非数字/越界 → 真实 400「参数类型错误: page」）", example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（可选，缺省 20；>0 分页；≤0 不分页全量；int 绑定，非数字/越界 → 真实 400）", example = "20"),
				@Parameter(name = "name", in = ParameterIn.QUERY, description = "店铺名关键词（可选；trim；distribution_distributor.name LIKE 模糊）"),
				@Parameter(name = "province", in = ParameterIn.QUERY, description = "店铺省（可选；trim；eq 过滤）"),
				@Parameter(name = "city", in = ParameterIn.QUERY, description = "店铺市（可选；trim；eq 过滤）"),
				@Parameter(name = "area", in = ParameterIn.QUERY, description = "店铺区（可选；trim；eq 过滤）"),
				@Parameter(name = "mobile", in = ParameterIn.QUERY, description = "手机号（可选；**仅兼容接收，不参与过滤**）"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；Long 绑定，非数字/越界 → 真实 400；eq 过滤，平台行 NULL 不命中）", example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={total_count,list}（行见 HfpayEnterapplyGetListRow；无命中 list=[]、total_count=0）；"
								+ "@Activated 失败（类级 Dingo 包装）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplyGetListSuccessEnvelopeDoc.class,
													HfpayEnterapplyGetListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"hfpay_enterapply_id\":1,\"distributor_id\":1,\"status\":\"1\","
															+ "\"name\":\"示例店铺\",\"status_msg\":\"未提交开户信息\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.getlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query page/pageSize/distributor_id 非数字/越界"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayEnterapplyGetListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.enterapply.getlist")
	@GetMapping(value = "/hfpay/enterapply/getList", name = "获取店铺入驻列表信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getApplyList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "province", required = false) String province,
			@RequestParam(value = "city", required = false) String city,
			@RequestParam(value = "area", required = false) String area,
			@RequestParam(value = "mobile", required = false) String mobileIgnored,
			@RequestParam(value = "distributor_id", required = false) Long distributorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> result = hfpayEnterapplyReadService.getApplyList(
				companyId, page, pageSize, name, province, city, area, distributorId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "企业个体户开户",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖。"
							+ "**仅读取 distributor_id**（null/空白 → 包装 422「缺少 distributor_id」；非数字 → 包装 422「distributor_id 格式错误」；无正数校验）；"
							+ "开户 payload 全部取自已保存的 hfpay_enterapply 行与汇付配置，其余请求键不读取。"
							+ "流程：company_id+distributor_id 查资质行（无 → 包装 422「请先提交资质信息」）；status=2/3 → 包装 422「请勿重复开户」；"
							+ "operate_type=hf_order_id 空 ? A : M；loadForCompany（配置/证书缺失 → 包装 422「汇付天下参数未配置」）；"
							+ "按行 apply_type 调汇付：1 → corp01 企业（corp_license_type 非 1/2 → 包装 422「未知的企业证照类型」）；2 → solo01 个体户；"
							+ "3 → bind01 绑卡（card_num=bank_acct_num，card_type 缺省 1）；其他 → 包装 422「该类型暂不支持开户」。"
							+ "汇付 resp_code 非 C00000/C00001/C00002 → 包装 422（resp_desc 透传，null → 空串）；调用/签名验签失败 → 包装 422「解密错误」/「签名错误」。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 400/422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.enterapply.hfkaihu) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:开户后入驻行}**（columnNamesData 72 列键，无详情扩展键；"
							+ "汇付返回 order_id/order_date 时写 hf_order_id/hf_order_date/hf_apply_id；C00001/C00002 → status=2；C00000 → user_cust_id/acct_id/status=3；"
							+ "行不存在/重查失败 → 包装 422「未查询到更新数据」）。"
							+ "副作用：同步第三方汇付开户调用；DB 更新 hfpay_enterapply；证书文件 MD5 差异时本地同步写入；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.enterapply.hfkaihu",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "企业个体户开户入参（@FlexibleBody；仅 distributor_id 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayEnterapplyHfKaiHuBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "kaihu",
														summary = "按店铺发起开户",
														value = "{\"distributor_id\":1}"),
												@ExampleObject(
														name = "platform",
														summary = "平台入驻开户（distributor_id=0）",
														value = "{\"distributor_id\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=开户后入驻行（72 列键，见 HfpayEnterapplyHfKaiHuRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplyHfKaiHuSuccessEnvelopeDoc.class,
													HfpayEnterapplyHfKaiHuBizFailEnvelopeDoc.class,
													HfpayEnterapplyHfKaiHuActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开户受理（行仅示意部分键，全量 72 键见 HfpayEnterapplyHfKaiHuRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_enterapply_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":1,\"apply_type\":\"1\",\"status\":\"2\","
															+ "\"hf_order_id\":\"2026010112000012345\",\"hf_apply_id\":\"A20260101120000\","
															+ "\"created_at\":\"2026-01-01 00:00:00\",\"updated_at\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "biz-distributor-missing",
											summary = "distributor_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"缺少 distributor_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-no-qualification",
											summary = "无资质行（包装 422）",
											value = "{\"data\":{\"message\":\"请先提交资质信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-duplicate",
											summary = "status=2/3 重复开户（包装 422）",
											value = "{\"data\":{\"message\":\"请勿重复开户\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-setting",
											summary = "汇付配置缺失（包装 422）",
											value = "{\"data\":{\"message\":\"汇付天下参数未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.hfkaihu】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.enterapply.hfkaihu")
	@PostMapping(value = "/hfpay/enterapply/hfkaihu", name = "企业个体户开户")
	public ResponseEntity<ApiResult<Map<String, Object>>> hfKaiHu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		Map<String, Object> result = hfpayEnterapplyKaiHuService.kaiHu(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "汇付文件上传",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**multipart/form-data**（操作级 requestBody 声明，@RequestPart file 与 @FlexibleBody Map 参数 hidden）："
							+ "file part 必填（null/空 → 包装 422「文件不能为空」；扩展名取原文件名，无类型/大小校验；上传汇付时重命名为 当前Unix秒.ext）；"
							+ "trans_type/attach_type 必填（form part/query/JSON body 合并：query/form 每键首值 + body 非 null 键覆盖；trim；"
							+ "缺失 → 包装 422「缺少必填参数: trans_type」/「缺少必填参数: attach_type」）。其余合并键不读取。"
							+ "校验顺序：先 loadForCompany（storageRoot/Redis 汇付配置缺失・解析失败・证书材料缺失/写入失败 → 包装 422「汇付天下参数未配置」）再文件校验。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**"
							+ "（ecshopx-hfpay 无包级 ExceptionAdvice）；文案另含：解密错误（文件 IO/汇付 HTTP 4xx・5xx/网络/空响应/验签・PKIX 失败）、"
							+ "签名错误（PKCS7 签名失败/cfca 配置缺失）、汇付 resp_desc 透传（resp_code 非 C00000/C00001/C00002；desc null → 汇付接口返回失败）。"
							+ "@Activated(hfpay.enterapply.hffile) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：data = 汇付 file01 解密响应透传（固定键 resp_code/resp_desc）"
							+ "+ attach_no（本地生成 yyyyMMddHHmmss+5 位随机，后续开户接口引用）；其余键由汇付侧决定。"
							+ "副作用：同步第三方调用（HTTPS multipart + PKCS7 签名/验签解密）；证书文件 MD5 差异时本地同步写入；无 DB 写；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.enterapply.hffile",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "汇付文件上传 multipart 入参（file/trans_type/attach_type 必填）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = HfpayEnterapplyHfFileBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=汇付解密响应透传+attach_no（见 HfpayEnterapplyHfFileSuccessEnvelope）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplyHfFileSuccessEnvelopeDoc.class,
													HfpayEnterapplyHfFileBizFailEnvelopeDoc.class,
													HfpayEnterapplyHfFileActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（仅示意代码证实键；其余汇付透传键未列出）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"resp_code\":\"C00000\","
															+ "\"resp_desc\":\"成功\",\"attach_no\":\"2026010112000012345\"}}"),
									@ExampleObject(
											name = "biz-file-empty",
											summary = "file 缺失/空（包装 422）",
											value = "{\"data\":{\"message\":\"文件不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-trans-type",
											summary = "trans_type 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"缺少必填参数: trans_type\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-setting",
											summary = "汇付配置缺失（包装 422）",
											value = "{\"data\":{\"message\":\"汇付天下参数未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-decrypt",
											summary = "汇付调用/验签失败（包装 422）",
											value = "{\"data\":{\"message\":\"解密错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.hffile】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.enterapply.hffile")
	@PostMapping(value = "/hfpay/enterapply/hffile", name = "汇付文件上传")
	public ResponseEntity<ApiResult<Map<String, Object>>> hfFile(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) @RequestPart(value = "file", required = false) MultipartFile file) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		// Loads payment settings before binary file validation (ordering matches legacy wizard).
		hfPayPaymentSettingService.loadForCompany(companyId);

		if (file == null || file.isEmpty()) {
			throw new BadRequestException("文件不能为空");
		}

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		String transType = toTrimmedString(merged.get("trans_type"));
		String attachType = toTrimmedString(merged.get("attach_type"));
		if (!StringUtils.hasText(transType)) {
			throw new BadRequestException("缺少必填参数: trans_type");
		}
		if (!StringUtils.hasText(attachType)) {
			throw new BadRequestException("缺少必填参数: attach_type");
		}

		Map<String, Object> result = hfpayHfFileFacadeService.upload(companyId, merged, file);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String toTrimmedString(Object v) {
		if (v == null) {
			return null;
		}
		String s = String.valueOf(v).trim();
		return s.isEmpty() ? null : s;
	}

	@Operation(
			summary = "店铺分账开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖。"
							+ "**仅读取 distributor_id/is_open 两键**：distributor_id null/空白/非数字 → 0 宽松回落（不报错）；"
							+ "is_open **仅字符串 \"true\"/\"false\"（大小写敏感）写入店铺补丁**（boolean/其他值忽略）；"
							+ "字符串 \"true\" 且 company_id+distributor_id 无 hfpay_enterapply 行 → 插入初始行（apply_type=1/status=1）。其余请求键不读取。"
							+ "前置：公司分账基础配置 hfpay_ledger_config.is_open=true（否则包装 422「请先在分账及结算-基础配置中开启分账」）。"
							+ "更新经 DistributorUpdateOrchestrator.update（事务，distribution 实现）：店铺行不存在 → 包装 422「请确认修改数据是否正确」；"
							+ "仅更新 distribution_distributor.is_open 列；afterCommit 异步派发 distributionEditEvent/distributorUpdateEvent。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 400/422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.enterapply.opensplit) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:更新后店铺行}**（DistributorRowMaps.toApiRow 73 键，见 HfpayEnterapplyOpenSplitRow；仅 is_open 变化）。"
							+ "副作用（事务）：条件插入 hfpay_enterapply 初始行；店铺 is_open 更新；afterCommit 异步事件 ×2；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.enterapply.opensplit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "店铺分账开关入参（@FlexibleBody；仅 distributor_id/is_open 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayEnterapplyOpenSplitBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "open",
														summary = "开启店铺分账（字符串 true）",
														value = "{\"distributor_id\":1,\"is_open\":\"true\"}"),
												@ExampleObject(
														name = "close",
														summary = "关闭店铺分账（字符串 false）",
														value = "{\"distributor_id\":1,\"is_open\":\"false\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=更新后店铺行（73 键，见 HfpayEnterapplyOpenSplitRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayEnterapplyOpenSplitSuccessEnvelopeDoc.class,
													HfpayEnterapplyOpenSplitBizFailEnvelopeDoc.class,
													HfpayEnterapplyOpenSplitActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开关更新成功（行仅示意部分键，全量 73 键见 HfpayEnterapplyOpenSplitRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"company_id\":1,"
															+ "\"name\":\"示例店铺\",\"is_valid\":\"true\",\"is_open\":\"true\","
															+ "\"merchant_id\":0,\"merchant_name\":\"\",\"regionauth_id\":0,"
															+ "\"distributor_category_id\":0,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "biz-ledger-closed",
											summary = "公司分账基础配置未开启（包装 422）",
											value = "{\"data\":{\"message\":\"请先在分账及结算-基础配置中开启分账\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-shop-missing",
											summary = "店铺行不存在（包装 422）",
											value = "{\"data\":{\"message\":\"请确认修改数据是否正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.enterapply.opensplit】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.enterapply.opensplit")
	@PostMapping(value = "/hfpay/enterapply/opensplit", name = "店铺分账开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> openSplit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> operatorUser = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : jwtMap.entrySet()) {
			operatorUser.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> data = hfpayEnterapplyOpenSplitPort.openSplit(companyId, merged, operatorUser, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

}
