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

package cn.shopex.ecshopx.adapay.api.front.v1;

import cn.shopex.ecshopx.adapay.service.AdapayPromoterCertService;
import cn.shopex.ecshopx.adapay.web.AdapayPromoterFrontRequestMerge;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCertGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCertBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterIdentityFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCompanyFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthDisabledEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCreateCertBodyDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCreateCertSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterCreateCertBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterBodyEmptyFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontParseFail500EnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterUpdateCertBodyDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterUpdateCertSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterUpdateCertBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayPromoterAppIdMissing400EnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-AdaPay分销员认证", description = "AdaPay 分销员实名认证（adapay promoter）")
@RestController("adapayPromoterFrontV1")
@RequestMapping("/api/v1/h5app/wxapp/adapay")
public class AdapayPromoterController {

	private final AdapayPromoterCertService adapayPromoterCertService;

	public AdapayPromoterController(AdapayPromoterCertService adapayPromoterCertService) {
		this.adapayPromoterCertService = adapayPromoterCertService;
	}

	@Operation(
			summary = "获取分销员认证信息",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（分组默认 FrontToken）：缺失/无效 → 真实 401 Dingo {code:401001"
					+ "}；disabled → 真实 403 {code:403001}。方法内：H5_COMPANY_ID 缺失/非数字/≤0 → 真实 401 Dingo {code:40100"
					+ "1}（unauthorized=true 原文不透传）；claims.user_id 缺失/0/非数字/超 int → HTTP 200 嵌入 400「用户身份无效」（**类级"
					+ " DINGO_400 非 422**）。is_data_masking：null → true；trim 空串/\"0\" → false（明文）；其他 → true（脱敏：手"
					+ "机前3+******+第10位起；银行卡前4+12星+倒数第2位起3位**末位丢弃**；身份证/姓名仅留末位/末字）。promoter 表无本租户行 → HTTP 200 嵌入"
					+ " 422「非推广员不能分销员认证」。成功响应**非标准 ApiResult：仅 {data:...}**；无认证行 → data 6 键（member_id=0、四字段空串、c"
					+ "ert_status=[]，无 settle_account_id）；有认证行 → 7 键（settle_account_id=最新结算行，无结算行空串；cert_status"
					+ " 6 键对象，audit_value 5 枚举映射）。只读无副作用；无 @ShopLog。",
			operationId = "h5app.wxapp.adapay.popularize.cert.get",
			parameters = {
				@Parameter(name = "is_data_masking", in = ParameterIn.QUERY,
						description = "是否脱敏（缺省 true；trim 空串/0 → 明文；其他值 → 脱敏）", example = "1", schema = @Schema(type = "string", defaultValue = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}（无 code/msg）**，data 6 键（无认证行）或 7 键（有认证行）。业务失败：data.status_code=422（非推广员不能分销员认证）或 400（用户身份无效，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayPromoterCertGetSuccessEnvelopeDoc.class,
													AdapayPromoterCertBizFailEnvelopeDoc.class,
													AdapayPromoterIdentityFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有认证行（7 键；缺省脱敏；cert_status 6 键对象）",
											value = "{\"data\":{\"member_id\":1,\"tel_no\":\"138******00\",\"card_id\":\"6222************000"
					+ "\",\"cert_id\":\"*****************X\",\"card_name\":\"*三\",\"settle_account_id\":\"66660"
					+ "00123456789\",\"cert_status\":{\"audit_state\":\"E\",\"audit_value\":\"AUDIT_SUCCESS\","
					+ "\"audit_desc\":\"\",\"error_info\":\"\",\"create_time\":\"1767225600\",\"update_time\":"
					+ "\"1767225600\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无认证行（6 键；member_id=0；cert_status=[]；无 settle_account_id）",
											value = "{\"data\":{\"member_id\":0,\"tel_no\":\"\",\"card_id\":\"\",\"cert_id\":\"\",\"card_name"
					+ "\":\"\",\"cert_status\":[]}}"),
									@ExampleObject(
											name = "fail-not-promoter",
											summary = "非推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"非推广员不能分销员认证\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "JWT user_id 无效（嵌入 400，DINGO_400）",
											value = "{\"data\":{\"message\":\"用户身份无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 H5_COMPANY_ID 缺失/非数字/≤0（unauthorized=true）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-interceptor",
												summary = "FrontAuth 拦截器（JWT 缺失/无效）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayPromoterCompanyFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-company",
												summary = "方法内 company_id 无效（同形态）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled=true/1/true → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthDisabledEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/popularize/cert", name = "获取分销员认证信息")
	public ResponseEntity<Map<String, Object>> getCertInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "is_data_masking", required = false) String isDataMaskingRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long promoterUserId = parsePromoterUserIdFromRequest(request);
		boolean dataMasking;
		if (isDataMaskingRaw == null) {
			dataMasking = true;
		} else {
			String s = isDataMaskingRaw.trim();
			dataMasking = !(s.isEmpty() || "0".equals(s));
		}
		Map<String, Object> body =
				adapayPromoterCertService.getCertInfo(companyId, promoterUserId, dataMasking);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "新建分销员认证信息",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT：缺失/无效 → 真实 401 Dingo {code:401001}；disabled → 真实 4"
					+ "03 {code:403001}。方法内：company_id 无效 → 真实 401 Dingo 401001；claims.user_id 无效 → HTTP 200 嵌入"
					+ " 400「用户身份无效」（DINGO_400）。**@FlexibleBody required=true**：非 JSON CT 且参数全空 → HTTP 200 嵌入 40"
					+ "0「请求体不能为空」；**JSON CT 非法 JSON → 真实 500**（JsonProcessingException → handleException 兜底，非 4"
					+ "00）；合并 query/form 折叠 + body putAll。四字段 toString+trim。校验顺序：tel_no 11 位纯数字 → card_id 非空 → "
					+ "cert_id 恰 18 位 → card_name 非空 ≤15 字符 → cert_id 格式正则（422 五种文案）。Redis 无 app_id → 422「adapa"
					+ "y 支付信息未配置」。**无 promoter 前置校验（与 GET 不同）**。副作用：事务插入 adapay_member（audit_state=0）+ adapay_s"
					+ "ettle_account；出站 AdaPay savePersonMember/createSettleAccount（settle-outbound-base-url 未配"
					+ "置 → 本地模拟成功，settle_account_id=local_settle_account）；按结果落 audit_state E/D/C + audit_desc。成"
					+ "功响应**仅 {data:{status:true}}**（**远端失败也返回成功**，真实结果查 GET cert）。无 @ShopLog。",
			operationId = "h5app.wxapp.adapay.popularize.create_cert",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "tel_no/card_id/cert_id/card_name 四字段必填（校验顺序见描述）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AdapayPromoterCreateCertBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-cert-body",
															summary = "个人实名认证",
															value = "{\"tel_no\":\"13800138000\",\"card_id\":\"6222020200112233445\",\"cert_id\":\"1101011990"
					+ "03077758\",\"card_name\":\"张三\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:{status:true}}**（远端开户失败也返回成功，结果落 audit_state）。业务失败：data.status_code=422（手机号码必须是11位 / 银行账号必填 / 身份证号必须是18位 / 开户人姓名必填且不能超过15个字符 / 身份证号码格式错误 / adapay 支付信息未配置 / 用户创建失败 / 结算账户创建失败）或 400（用户身份无效 / 请求体不能为空，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayPromoterCreateCertSuccessEnvelopeDoc.class,
													AdapayPromoterCreateCertBizFailEnvelopeDoc.class,
													AdapayPromoterIdentityFailEnvelopeDoc.class,
													AdapayPromoterBodyEmptyFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "流程完成（status=true；真实审核结果查 GET cert）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号非 11 位纯数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号码必须是11位\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cert-format",
											summary = "身份证格式正则不匹配（嵌入 422）",
											value = "{\"data\":{\"message\":\"身份证号码格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-appid",
											summary = "adapay 支付信息未配置（嵌入 422）",
											value = "{\"data\":{\"message\":\"adapay 支付信息未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "JWT user_id 无效（嵌入 400，DINGO_400）",
											value = "{\"data\":{\"message\":\"用户身份无效\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-body-empty",
											summary = "非 JSON CT 且参数全空（嵌入 400，required=true）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 company_id 无效。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-interceptor",
												summary = "FrontAuth 拦截器",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayPromoterCompanyFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-company",
												summary = "方法内 company_id 无效（同形态）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthDisabledEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500 两来源：JSON CT 非法 JSON（required=true → JsonProcessingException → handleException 兜底，**非 400**）；DB/出站未捕获异常。固定 {code:500,msg:服务器内部错误}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontParseFail500EnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "fail-parse",
												summary = "非法 JSON（真实 500，非 400）",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}"),
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")
								}))
	})
	@PostMapping(value = "/popularize/create_cert", name = "新建分销员认证信息")
	public ResponseEntity<Map<String, Object>> createCert(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = AdapayPromoterFrontRequestMerge.mergeRequestAll(request, body);
		long companyId = parseCompanyIdFromRequest(request);
		long promoterUserId = parsePromoterUserIdFromRequest(request);
		adapayPromoterCertService.createCert(companyId, promoterUserId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "编辑分销员认证信息",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）+ 方法内 compa"
					+ "ny_id 无效 → 真实 401 Dingo 401001。**不读取 user_id（与创建/查询不同）**。@FlexibleBody required=true：非 J"
					+ "SON CT 且参数全空 → 嵌入 400「请求体不能为空」；JSON CT 非法 JSON → 真实 500（handleException 兜底）；合并 query/for"
					+ "m 折叠 + body putAll。member_id 必填（缺失/null/空白 → 422「认证ID必传」；非数字/本租户无行 → 422「开户信息不存在」）。四业务字段"
					+ "校验同创建（五文案）。**Redis 无 app_id → 嵌入 400「adapay 支付信息未配置」（BadRequestException/DINGO_400，创建端点同"
					+ "文案为 422）**。副作用：事务重置 member（audit_state=0、audit_desc 清空）+ 最新结算行四字段（结算行缺失 → 422「未查询到更新数据」；"
					+ "**重置已提交，后续失败不回滚**）；出站 savePersonMember（原 audit_state=E/D → Member.update，否则 Member.creat"
					+ "e）→ 成功后旧 settle_account_id 非空非 0 先删（删除失败且 error_code≠account_not_exists → 落 D 终止）→ creat"
					+ "eSettleAccount → E/D；savePerson 失败 → C。成功响应**仅 {data:{status:true}}**（远端失败也成功，结果查 GET ce"
					+ "rt）。无 @ShopLog。",
			operationId = "h5app.wxapp.adapay.popularize.update_cert",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "member_id + 四业务字段必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AdapayPromoterUpdateCertBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-cert-body",
															summary = "修改实名与结算卡",
															value = "{\"member_id\":1,\"tel_no\":\"13800138000\",\"card_id\":\"6222020200112233445\",\"cert_i"
					+ "d\":\"110101199003077758\",\"card_name\":\"张三\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:{status:true}}**。业务失败：data.status_code=422（认证ID必传 / 开户信息不存在 / 手机号码必须是11位 / 银行账号必填 / 身份证号必须是18位 / 开户人姓名必填且不能超过15个字符 / 身份证号码格式错误 / 未查询到更新数据 / 用户更新失败 / 结算账户更新失败）或 400（adapay 支付信息未配置 / 请求体不能为空，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayPromoterUpdateCertSuccessEnvelopeDoc.class,
													AdapayPromoterUpdateCertBizFailEnvelopeDoc.class,
													AdapayPromoterAppIdMissing400EnvelopeDoc.class,
													AdapayPromoterBodyEmptyFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "流程完成（status=true）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-member-id",
											summary = "member_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"认证ID必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "member_id 非数字/本租户无行（嵌入 422）",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号非 11 位纯数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号码必须是11位\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-appid",
											summary = "adapay 支付信息未配置（**嵌入 400**，与创建端点 422 不同）",
											value = "{\"data\":{\"message\":\"adapay 支付信息未配置\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-body-empty",
											summary = "非 JSON CT 且参数全空（嵌入 400）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器（JWT 缺失/无效）；方法内 company_id 无效。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-interceptor",
												summary = "FrontAuth 拦截器",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayPromoterCompanyFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-company",
												summary = "方法内 company_id 无效（同形态）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthDisabledEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500 两来源：JSON CT 非法 JSON（required=true → handleException 兜底，非 400）；DB/出站未捕获异常。固定 {code:500,msg:服务器内部错误}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontParseFail500EnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "fail-parse",
												summary = "非法 JSON（真实 500）",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}"),
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")
								}))
	})
	@PostMapping(value = "/popularize/update_cert", name = "编辑分销员认证信息")
	public ResponseEntity<Map<String, Object>> updateCert(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = AdapayPromoterFrontRequestMerge.mergeRequestAll(request, body);
		long companyId = parseCompanyIdFromRequest(request);
		adapayPromoterCertService.updateCert(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@SuppressWarnings("unchecked")
	private static long parsePromoterUserIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("用户身份无效");
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			throw new BadRequestException("用户身份无效");
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("用户身份无效");
			}
			return v;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("用户身份无效");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("用户身份无效");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("用户身份无效");
		}
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
