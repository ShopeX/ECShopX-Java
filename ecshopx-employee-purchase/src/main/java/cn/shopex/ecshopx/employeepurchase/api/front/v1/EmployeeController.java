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

package cn.shopex.ecshopx.employeepurchase.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeAuthenticationService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeCheckService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeEmailVcodeSendService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeInviteListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityDataService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseInviteCodeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeRelativeBindService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityDataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeAuthBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCheckBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeEmailVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeInviteCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeInviteListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeRelativeBindBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeRelativeBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeRelativeBindFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeInviteCodeFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeEmailVcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCheckBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCheckEmail400EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeAuthSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeAuthBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeAuthEmail400EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityParam400EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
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
@Tag(name = "H5-员工内购", description = "员工认证/内购活动/邀请（employee-purchase front）")
@RestController("employeepurchaseEmployeeFrontV1")
@RequestMapping("/api/v1/h5app")
public class EmployeeController {

	private final EmployeeRelativeBindService employeeRelativeBindService;
	private final EmployeeAuthenticationService employeeAuthenticationService;
	private final EmployeeCheckService employeeCheckService;
	private final EmployeePurchaseActivityDataService employeePurchaseActivityDataService;
	private final EmployeeInviteListService employeeInviteListService;
	private final EmployeePurchaseInviteCodeService employeePurchaseInviteCodeService;
	private final EmployeeEmailVcodeSendService employeeEmailVcodeSendService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final Environment environment;

	public EmployeeController(
			EmployeeRelativeBindService employeeRelativeBindService,
			EmployeeAuthenticationService employeeAuthenticationService,
			EmployeeCheckService employeeCheckService,
			EmployeePurchaseActivityDataService employeePurchaseActivityDataService,
			EmployeeInviteListService employeeInviteListService,
			EmployeePurchaseInviteCodeService employeePurchaseInviteCodeService,
			EmployeeEmailVcodeSendService employeeEmailVcodeSendService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			Environment environment) {
		this.employeeRelativeBindService = employeeRelativeBindService;
		this.employeeAuthenticationService = employeeAuthenticationService;
		this.employeeCheckService = employeeCheckService;
		this.employeePurchaseActivityDataService = employeePurchaseActivityDataService;
		this.employeeInviteListService = employeeInviteListService;
		this.employeePurchaseInviteCodeService = employeePurchaseInviteCodeService;
		this.employeeEmailVcodeSendService = employeeEmailVcodeSendService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.environment = environment;
	}

	@Operation(
			summary = "发送邮箱验证码",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]，无 403 面）：H5_COMPANY_ID 缺失/非数字/≤0 → 401"
					+ " Dingo 401001。email 必填（宽松正则、恰一个 @，否则嵌入 422 收件邮箱格式不正确）；distributor_id/enterprise_"
					+ "id 宽松整数（缺省 0，>0 过滤）。按邮箱后缀匹配企业（auth_type=email）：无 → 422 企业不存在；非 email → 422 请选择其他"
					+ "验证方式；SMTP 配置缺失/端口非数字 → 422 企业发件箱配置错误。**限频**：同邮箱 60 秒冷却 → 422 发送过于频繁；日 >5 次 → 422"
					+ " 该邮箱今日发送次数已达上限；同 IP 日 >200 → 422 请求过于频繁（X-Forwarded-For 首段/RemoteAddr）。**副作用**：冷"
					+ "却/计数 Redis 写入（日计数 TTL 24h）+ 6 位 CSPRNG 验证码存 Redis TTL 1800 秒 + 企业 SMTP 出站发信（465 "
					+ "SSL/587 STARTTLS）。data={status:Boolean}（SMTP 异常 false 仍 200）。",
			operationId = "h5app.wxapp.employee.email.vcode",
			parameters = {
				@Parameter(name = "email", in = ParameterIn.QUERY, required = true,
						description = "收件邮箱（必填；宽松正则恰一个 @；后缀匹配企业）", example = "staff@example.com", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id 过滤（宽松整数缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY,
						description = "企业 id 过滤（宽松 Long 缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "X-Forwarded-For", in = ParameterIn.HEADER,
						description = "鉴权隐含：IP 限频来源（首段；无则 RemoteAddr）", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:Boolean}（SMTP 异常 false 仍 200）。业务失败：data.status_code=422（收件邮箱格式不正确 / 企业不存在 / 请选择其他验证方式 / 企业发件箱配置错误 / 发送过于频繁，请稍后再试 / 该邮箱今日发送次数已达上限 / 请求过于频繁，请稍后再试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeEmailVcodeSuccessEnvelopeDoc.class,
													EmployeeEmailVcodeFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-smtp-fail",
											summary = "SMTP 发送异常（status=false 仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-cooldown",
											summary = "60 秒冷却（嵌入 422）",
											value = "{\"data\":{\"message\":\"发送过于频繁，请稍后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-daily",
											summary = "邮箱日限 5 次（嵌入 422）",
											value = "{\"data\":{\"message\":\"该邮箱今日发送次数已达上限\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析失败或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态（SMTP 异常已被 gateway 捕获）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employee/email/vcode")
	@FrontNoAuth
	public ResponseEntity<ApiResult<Map<String, Object>>> sendEmailVcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "email", required = false) String email,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false, defaultValue = "0") String enterpriseIdRaw) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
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

		int dist;
		try {
			dist = Integer.parseInt(distributorIdRaw == null ? "0" : distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			dist = 0;
		}
		long ent;
		try {
			ent = Long.parseLong(enterpriseIdRaw == null ? "0" : enterpriseIdRaw.trim());
		} catch (NumberFormatException e) {
			ent = 0L;
		}

		boolean ok =
				employeeEmailVcodeSendService.sendEmailVcode(
						companyId, email == null ? "" : email, dist, ent, clientIp(request));
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", ok);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "员工身份校验",
			description =
					"鉴权面 front 公开（**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**，security=[]，无 403 面）：H5_COMPAN"
					+ "Y_ID 缺失/非数字/≤0 → 401 Dingo 401001。auth_type 必填（缺失 → 嵌入 422 验证方式必填；大小写归一）。**分支**："
					+ "email → email/vcode 必填、须含 @（否则嵌入 400 请填写正确的邮箱）、Redis 验证码校验即消耗（错误 → 422 验证码错误）、按邮"
					+ "箱后缀匹配企业（无 → 422 未关联企业信息…），命中恒 1 行 6 键；mobile/qr_code → mobile 必填（member_mobile 占"
					+ "位替换 claims.mobile，加密后匹配）；account → account/auth_code 必填（**auth_code 明文比对且原样透出**）"
					+ "；其他 → 422 请选择正确的验证方式。activity_id>0 → 活动企业集合；否则 enterprise_id/distributor_id 过滤；*"
					+ "*仅 account 且无活动/企业时限定未绑定 user_id=0**。无命中 → 422（不返回空 list）。员工行 19 键（name/mobile 解"
					+ "密明文）+ distributor_name（0 → 总店名）。副作用：email 验证码消耗删 Redis。",
			operationId = "h5app.wxapp.employee.check",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；键按 auth_type 分支必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeCheckBodyDoc.class),
											examples = {
													@ExampleObject(
															name = "check-mobile",
															summary = "手机号校验",
															value = "{\"auth_type\":\"mobile\",\"mobile\":\"13800138000\",\"enterprise_id\":\"2\"}"),
													@ExampleObject(
															name = "check-email",
															summary = "邮箱验证码校验",
															value = "{\"auth_type\":\"email\",\"email\":\"staff@example.com\",\"vcode\":\"123456\"}")
											})))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（email 分支 6 键企业行恒 1 / 员工分支 19 键行）。业务失败：data.status_code=422（验证方式必填 / 请选择正确的验证方式 / 手机号必填 / 账号必填 / 密码必填 / 邮箱必填 / 验证码必填 / 验证码错误 / 未关联企业信息，请确认后再操作）或 400（请填写正确的邮箱）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCheckSuccessEnvelopeDoc.class,
													EmployeeCheckBizFailEnvelopeDoc.class,
													EmployeeCheckEmail400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-mobile",
											summary = "员工行命中（19 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":8,\"comp"
											+ "any_id\":11,\"distributor_id\":1,\"operator_id\":0,\"name\":\"张三\",\"mobile\":\"13800138"
											+ "000\",\"account\":\"staff01\",\"email\":null,\"auth_code\":\"pass123\",\"enterprise_id\""
											+ ":2,\"user_id\":0,\"member_mobile\":null,\"created\":1767225600,\"updated\":1767225600,\""
											+ "disabled\":false,\"enterprise_sn\":\"ENT001\",\"enterprise_name\":\"示例企业\",\"auth_type\""
											+ ":\"mobile\",\"distributor_name\":\"示例店铺\"}]}}"),
									@ExampleObject(
											name = "success-email",
											summary = "邮箱后缀命中企业（6 键恒 1 行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"enterprise_id"
											+ "\":2,\"enterprise_name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"auth_type\":\"email\","
											+ "\"distributor_id\":1,\"operator_id\":0}]}}"),
									@ExampleObject(
											name = "fail-no-enterprise",
											summary = "无命中/活动企业空（嵌入 422）",
											value = "{\"data\":{\"message\":\"未关联企业信息，请确认后再操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-vcode",
											summary = "邮箱验证码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"验证码错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析失败或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（类级 unauthorized=true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/employee/check")
	@FrontNoAuth
	public ResponseEntity<ApiResult<Map<String, Object>>> employeeCheck(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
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

		Object rawAuthType = merged.get("auth_type");
		String authTypeStr = rawAuthType == null ? "" : rawAuthType.toString().trim();
		if (!StringUtils.hasText(authTypeStr)) {
			throw new ResourceException("验证方式必填");
		}

		replaceMemberMobilePlaceholderFromH5Claims(request, merged);

		merged.put("company_id", companyId);

		Map<String, Object> data = employeeCheckService.doEmployeeCheck(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "员工认证绑定",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内 verify 失败 → 401；claims.disabled → **真实 401 Dingo 401002**。company_id"
					+ "/user_id/member_mobile 服务端自 claims 覆写。**双通道**：JSON CT query+body 覆盖；非 JSON CT bo"
					+ "dy 或空（required=false 吞非法 JSON）。校验顺序：enterprise_id 正 Long → auth_type 非空 → mobile"
					+ "/account 需 employee_id、email 需 email、qr_code 需 mobile（缺失均嵌入 422）。mobile=字面 membe"
					+ "r_mobile → claims.mobile 替换。**事务**：企业按 company+id+auth_type 查（不匹配 → 422 企业不存在）；已"
					+ "绑定 → 422；免校验企业（is_employee_check_enabled=false）→ INSERT employees（email 分支 URL 解"
					+ "码落 name/email，非法编码 → 嵌入 400 请填写正确的邮箱；其余落 member_mobile）；开启校验 → employee_id 定位预置行"
					+ "（无/已绑他人 → 422）UPDATE 绑定；**同企业亲友记录全部置 disabled**；activity_id 存在则写绑定行为日志。其余异常 → 42"
					+ "2 原文透传。成功恒 {status:true}。",
			operationId = "h5app.wxapp.employee.auth",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；键与 query 等价 body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeAuthBodyDoc.class),
											examples =
													@ExampleObject(
															name = "auth-body",
															summary = "手机号认证",
															value = "{\"enterprise_id\":\"2\",\"auth_type\":\"mobile\",\"employee_id\":\"8\",\"activity_id\":\"5\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}。业务失败：data.status_code=422（企业ID必填 / 认证方式必填 / 员工ID必填 / 邮箱必填 / 手机号必填 / 企业不存在 / 已经是该企业员工，不需要重复绑定 / 企业员工验证失败 / 企业员工已绑定其他用户 / 异常原文）或 400（请填写正确的邮箱）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeAuthSuccessEnvelopeDoc.class,
													EmployeeAuthBizFailEnvelopeDoc.class,
													EmployeeAuthEmail400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业不存在/auth_type 不匹配（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bound",
											summary = "重复绑定（嵌入 422）",
											value = "{\"data\":{\"message\":\"已经是该企业员工，不需要重复绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-email",
											summary = "邮箱 URL 编码非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"请填写正确的邮箱\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service 已归一业务异常，仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/employee/auth")
	public ResponseEntity<ApiResult<Map<String, Object>>> authentication(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Map<String, Object> claims = h5BearerJwtClaimsService
				.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		long userId = resolveH5AuthenticatedUserId(request, claims, merged);

		Object mob = claims.get("mobile");
		String memberMobile = mob == null ? "0" : mob.toString();

		replaceMemberMobilePlaceholder(merged, memberMobile);

		merged.put("company_id", companyId);
		merged.put("user_id", userId);
		merged.put("member_mobile", memberMobile);

		long enterpriseId = requirePositiveLongField(merged.get("enterprise_id"), "企业ID必填");
		merged.put("enterprise_id", enterpriseId);

		String authType = requireNonBlankTrimmedForResource(merged.get("auth_type"), "认证方式必填");
		merged.put("auth_type", authType);

		String authLower = authType.toLowerCase(Locale.ROOT);
		if ("mobile".equals(authLower) || "account".equals(authLower)) {
			requireNonBlankTrimmedForResource(merged.get("employee_id"), "员工ID必填");
		}
		if ("email".equalsIgnoreCase(authType)) {
			requireNonBlankTrimmedForResource(merged.get("email"), "邮箱必填");
		}
		if ("qr_code".equalsIgnoreCase(authType)) {
			requireNonBlankTrimmedForResource(merged.get("mobile"), "手机号必填");
		}

		employeeAuthenticationService.authenticate(merged);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取内购活动数据",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内 verify 失败 → 401 401001（原文不透传）；claims.disabled → **真实 401 Dingo 40100"
					+ "2**。company_id 宽松解析（缺省 1）；user_id claims 优先（local profile 才接受 query 兜底）。activity"
					+ "_id/enterprise_id 必填：缺失 → 嵌入 422 活动ID必填/企业ID必填；非 Long → 嵌入 400 活动ID格式错误/企业ID格式错误"
					+ "（DINGO_400）。活动不存在/企业不参与（enterprise_id CSV）→ 嵌入 422。**口令准入软失败**：ensurePassphrase "
					+ "异常被捕获写 extraTips（额度三元组全 0，展示字段仍返回）。额度：新契约（purchase_mode 非空）取企业 per_capita_limitf"
					+ "ee；if_share_limitfee → 员工+亲友共享合计；亲友无共享用 relative_limitfee。data 19 固定键 + 条件 enter"
					+ "prise_id/invited_num（员工）或 enterprise_id（亲友）/extraTips。只读（口令验证态读 Redis）。",
			operationId = "h5app.wxapp.employee.activitydata",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填 Long；缺失 → 422；非 Long → 400）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填 Long；须在活动 enterprise_id CSV 中）", example = "2", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=活动数据（20 固定键 + 条件键；口令软失败附 extraTips 且额度全 0）。业务失败：data.status_code=422（活动ID必填 / 企业ID必填 / 活动不存在 / 企业不参与该活动 / 企业额度配置缺失）或 400（活动ID格式错误 / 企业ID格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityDataSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-employee",
											summary = "员工命中（含 enterprise_id/invited_num）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_fee\":100000,\"aggregate_fee\":20000"
											+ ",\"left_fee\":80000,\"activity_id\":5,\"name\":\"员工内购节\",\"title\":\"内购专场\",\"pic\":\"ht"
											+ "tps://cdn.example.com/act.png\",\"share_pic\":\"https://cdn.example.com/share.png\",\"pu"
											+ "rchase_mode\":\"cash\",\"purchase_mode_desc\":\"现金\",\"if_relative_join\":1,\"invite_lim"
											+ "it\":3,\"relative_begin_time\":1767225600,\"relative_end_time\":1767830400,\"is_passphra"
											+ "se_enabled\":0,\"passphrase_participate_quota\":null,\"passphrase_limitfee\":null,\"pass"
											+ "phrase_user_verified\":0,\"is_employee\":1,\"is_relative\":0,\"enterprise_id\":2,\"invit"
											+ "ed_num\":1}}"),
									@ExampleObject(
											name = "success-passphrase-tips",
											summary = "口令未准入（extraTips + 额度全 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_fee\":0,\"aggregate_fee\":0,\"left_f"
											+ "ee\":0,\"activity_id\":5,\"name\":\"员工内购节\",\"title\":\"内购专场\",\"pic\":null,\"share_pic"
											+ "\":null,\"purchase_mode\":\"cash\",\"purchase_mode_desc\":\"现金\",\"if_relative_join\":1,"
											+ "\"invite_limit\":3,\"relative_begin_time\":null,\"relative_end_time\":null,\"is_passphra"
											+ "se_enabled\":1,\"passphrase_participate_quota\":100,\"passphrase_limitfee\":50000,\"pass"
											+ "phrase_user_verified\":0,\"is_employee\":0,\"is_relative\":0,\"extraTips\":\"请先验证口令\"}}"),
									@ExampleObject(
											name = "fail-activity",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "活动 id 非 Long（嵌入 400）",
											value = "{\"data\":{\"message\":\"活动ID格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002，真实 401 非 403）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employee/activitydata")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw) {
		Map<String, Object> claims = h5BearerJwtClaimsService
				.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, null);
		long userId = resolveH5AuthenticatedUserId(request, claims, merged);

		if (activityIdRaw == null || !StringUtils.hasText(activityIdRaw.trim())) {
			throw new ResourceException("活动ID必填");
		}
		if (enterpriseIdRaw == null || !StringUtils.hasText(enterpriseIdRaw.trim())) {
			throw new ResourceException("企业ID必填");
		}

		long activityId;
		try {
			activityId = Long.parseLong(activityIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID格式错误");
		}
		long enterpriseId;
		try {
			enterpriseId = Long.parseLong(enterpriseIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("企业ID格式错误");
		}

		Object mobileClaim = claims.get("mobile");
		String memberMobile = mobileClaim == null ? "" : mobileClaim.toString().trim();
		Map<String, Object> data =
				employeePurchaseActivityDataService.buildActivityData(
						companyId, userId, activityId, enterpriseId, memberMobile);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取邀请亲友列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 ve"
					+ "rify 失败 → 401；claims.disabled → 真实 401 401002。activity_id/enterprise_id 必填（**缺失 "
					+ "→ 嵌入 400**，区别 activitydata 的 422；非 Long → 400 格式错误）。活动不存在/企业不参与 → 嵌入 422。page 缺省"
					+ " 1（<1 归一）、pageSize 缺省 20（**≤0 → 不分页全量**；非法回落缺省）。查询固定 JWT user_id 作邀请人，created DE"
					+ "SC。行基础 11 键（disabled 0/1）；会员信息命中追加 username/avatar/limit_fee/used_limitfee/left_"
					+ "fee（算费异常三额度归 0）。只读。",
			operationId = "h5app.wxapp.employee.invitelist",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填 Long；缺失/非 Long → 嵌入 400）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填 Long）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非法 → 1）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；**≤0 → 不分页全量**；非法 → 20）", example = "20", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 11 或 16 键）。业务失败：data.status_code=422（活动不存在 / 企业不参与该活动）或 400（活动ID必填 / 企业ID必填 / 活动ID格式错误 / 企业ID格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeInviteListSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "亲友命中（16 键含额度）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":9,\"comp"
											+ "any_id\":11,\"distributor_id\":1,\"enterprise_id\":2,\"user_id\":102,\"member_mobile\":"
											+ "\"13900139000\",\"activity_id\":5,\"employee_id\":8,\"employee_user_id\":101,\"created\""
											+ ":1767225600,\"disabled\":0,\"username\":\"李四\",\"avatar\":\"https://cdn.example.com/a.pn"
											+ "g\",\"limit_fee\":50000,\"used_limitfee\":10000,\"left_fee\":40000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无邀请记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "活动 id 缺失（嵌入 400，区别 activitydata 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activity",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（行内算费异常已捕获归 0）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employee/invitelist")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInviteList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		Map<String, Object> claims = h5BearerJwtClaimsService
				.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, null);
		long userId = resolveH5AuthenticatedUserId(request, claims, merged);

		if (activityIdRaw == null || !StringUtils.hasText(activityIdRaw.trim())) {
			throw new BadRequestException("活动ID必填");
		}
		if (enterpriseIdRaw == null || !StringUtils.hasText(enterpriseIdRaw.trim())) {
			throw new BadRequestException("企业ID必填");
		}

		long activityId;
		try {
			activityId = Long.parseLong(activityIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID格式错误");
		}
		long enterpriseId;
		try {
			enterpriseId = Long.parseLong(enterpriseIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("企业ID格式错误");
		}

		Map<String, Object> data =
				employeeInviteListService.buildInviteList(
						companyId, userId, activityId, enterpriseId, pageRaw, pageSizeRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取亲友邀请码",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 ve"
					+ "rify 失败 → 401；claims.disabled → 真实 401 401002。activity_id/enterprise_id 必填（缺失 → "
					+ "嵌入 422；非 Long → 嵌入 400 格式错误，DINGO_400）。守卫（422）：活动不存在 / 企业不参与（CSV）/ if_relative_j"
					+ "oin 非 true → 活动不可以邀请亲友 / 无启用员工行 → 只有员工可以邀请 / 已邀亲友数 ≥ invite_limit（null 缺省 0 恒拒）→"
					+ " 已达到邀请上限。**副作用**：7 位随机码 Redis setNX 认领（ticket=hashids 企业+活动+用户；最多 5 万次，碰撞尽 → 422"
					+ " 邀请码生成失败，请重试）。data 恒 {invite_code:7 位数字字符串}。",
			operationId = "h5app.wxapp.employee.invitecode",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填 Long）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填 Long；须在活动 CSV 中）", example = "2", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={invite_code:7 位数字字符串}。业务失败：data.status_code=422（活动ID必填 / 企业ID必填 / 活动不存在 / 企业不参与该活动 / 活动不可以邀请亲友 / 只有员工可以邀请 / 已达到邀请上限 / 邀请码生成失败，请重试）或 400（活动ID格式错误 / 企业ID格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeInviteCodeSuccessEnvelopeDoc.class,
													EmployeeInviteCodeFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"invite_code\":\"1234567\"}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "邀请数达上限（嵌入 422）",
											value = "{\"data\":{\"message\":\"已达到邀请上限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-employee",
											summary = "非员工（嵌入 422）",
											value = "{\"data\":{\"message\":\"只有员工可以邀请\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "id 非 Long（嵌入 400）",
											value = "{\"data\":{\"message\":\"活动ID格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employee/invitecode")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInviteCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw) {
		Map<String, Object> claims = h5BearerJwtClaimsService
				.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, null);
		long userId = resolveH5AuthenticatedUserId(request, claims, merged);

		if (activityIdRaw == null || !StringUtils.hasText(activityIdRaw.trim())) {
			throw new ResourceException("活动ID必填");
		}
		if (enterpriseIdRaw == null || !StringUtils.hasText(enterpriseIdRaw.trim())) {
			throw new ResourceException("企业ID必填");
		}

		long activityId;
		try {
			activityId = Long.parseLong(activityIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID格式错误");
		}
		long enterpriseId;
		try {
			enterpriseId = Long.parseLong(enterpriseIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("企业ID格式错误");
		}

		String code =
				employeePurchaseInviteCodeService.generateInviteCode(companyId, enterpriseId, activityId, userId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("invite_code", code);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "绑定成为亲友",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 ve"
					+ "rify 失败 → 401；claims.disabled → 真实 401 401002。invite_code 必填（缺失 → 嵌入 422 邀请码必填）。"
					+ "**副作用（Redis 锁 + INSERT）**：邀请码加锁 → ticket hashids 解码（企业/活动/邀请人；无效 → 422 分享链接已失效）→"
					+ " 活动存在 → 邀请人启用员工 → 当前用户非该企业员工（是 → 422 已经是员工，不可以绑定）→ 非既有亲友（是 → 422 已经是亲友，不需要重复绑定）→"
					+ " 邀请数 < invite_limit → INSERT relatives（disabled=false）→ **删除邀请码（一次性消耗）**；任何失败解锁邀"
					+ "请码。其余异常 → 422 原文透传。成功恒 {status:true}。",
			operationId = "h5app.wxapp.employee.relative.bind",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；唯一键 invite_code",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeRelativeBindBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-body",
															value = "{\"invite_code\":\"1234567\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}。业务失败：data.status_code=422（邀请码必填 / 分享链接已失效 / 活动不存在 / 已经是员工，不可以绑定 / 已经是亲友，不需要重复绑定 / 已达到邀请上限 / 绑定成为亲友失败 / 异常原文）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeRelativeBindSuccessEnvelopeDoc.class,
													EmployeeRelativeBindFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "邀请码失效（嵌入 422）",
											value = "{\"data\":{\"message\":\"分享链接已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-is-employee",
											summary = "已是员工（嵌入 422）",
											value = "{\"data\":{\"message\":\"已经是员工，不可以绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "邀请数达上限（嵌入 422）",
											value = "{\"data\":{\"message\":\"已达到邀请上限\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service 已归一业务异常，仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/employee/relative/bind")
	public ResponseEntity<ApiResult<Map<String, Object>>> bindRelative(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService
				.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long userId = resolveH5AuthenticatedUserId(request, claims, merged);

		Object mob = claims.get("mobile");
		String memberMobile = mob == null ? "0" : mob.toString();

		Object rawInvite = merged.get("invite_code");
		String inviteCode = rawInvite == null ? "" : rawInvite.toString().trim();
		if (!StringUtils.hasText(inviteCode)) {
			throw new ResourceException("邀请码必填");
		}

		employeeRelativeBindService.executeBindWithInviteLock(companyId, userId, memberMobile, inviteCode);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private long resolveH5AuthenticatedUserId(
			HttpServletRequest request, Map<String, Object> claims, Map<String, Object> mergedInput) {
		long userId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
		}
		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local) {
			if (mergedInput != null && mergedInput.containsKey("user_id")) {
				userId = parseLongFlexible(mergedInput.get("user_id"), 0L);
			} else {
				String q = request.getParameter("user_id");
				if (StringUtils.hasText(q)) {
					userId = parseLongFlexible(q, 0L);
				}
			}
		}
		return userId;
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static void replaceMemberMobilePlaceholderFromH5Claims(
			HttpServletRequest request, Map<String, Object> merged) {
		if (!merged.containsKey("mobile")) {
			return;
		}
		Object raw = merged.get("mobile");
		if (raw == null) {
			return;
		}
		String s;
		if (raw instanceof CharSequence) {
			s = raw.toString().trim();
		} else if (raw instanceof Number) {
			s = raw.toString().trim();
		} else {
			s = String.valueOf(raw).trim();
		}
		if (!"member_mobile".equals(s)) {
			return;
		}
		Object claims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		String replacement;
		if (claims instanceof Map<?, ?> map) {
			replacement =
					Optional.ofNullable(map.get("mobile")).map(Object::toString).orElse("");
		} else {
			replacement = "";
		}
		merged.put("mobile", replacement);
	}

	private static void replaceMemberMobilePlaceholder(Map<String, Object> merged, String memberMobileFromClaims) {
		if (!merged.containsKey("mobile")) {
			return;
		}
		Object raw = merged.get("mobile");
		if (raw == null) {
			return;
		}
		String s;
		if (raw instanceof CharSequence) {
			s = raw.toString().trim();
		} else if (raw instanceof Number) {
			s = raw.toString().trim();
		} else {
			s = String.valueOf(raw).trim();
		}
		if ("member_mobile".equals(s)) {
			merged.put("mobile", memberMobileFromClaims);
		}
	}

	private static long requirePositiveLongField(Object raw, String errMsg) {
		if (raw == null) {
			throw new ResourceException(errMsg);
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new ResourceException(errMsg);
			}
			return v;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new ResourceException(errMsg);
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new ResourceException(errMsg);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException(errMsg);
		}
	}

	private static String clientIp(HttpServletRequest request) {
		String forwarded = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(forwarded)) {
			return forwarded.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private static String requireNonBlankTrimmedForResource(Object raw, String errMsg) {
		if (raw == null) {
			throw new ResourceException(errMsg);
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new ResourceException(errMsg);
		}
		return s;
	}
}
