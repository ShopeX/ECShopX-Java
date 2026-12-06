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

package cn.shopex.ecshopx.members.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.domain.Members;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.service.email.MailSettingActivationBaseUrlResolver;
import cn.shopex.ecshopx.members.service.email.MemberEmailActivationService;
import cn.shopex.ecshopx.members.service.email.MemberEmailRegisterService;
import cn.shopex.ecshopx.members.service.email.MemberEmailVerificationService;
import cn.shopex.ecshopx.members.service.email.MemberPasswordPolicyService;
import cn.shopex.ecshopx.members.service.email.MemberPasswordResetService;
import cn.shopex.ecshopx.members.service.h5.H5LoginRequestAssembler;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivationResendBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivationResendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailActivationResendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailCodeBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetRequestBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetRequestSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailPasswordResetRequestBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailRegisterBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailRegisterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontEmailRegisterBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端会员邮箱通道（frontnoauth）：C1 发验证码/激活邮件、C2 重发激活邮件、C3 邮箱注册。
 *
 * <p>对齐 PHP {@code MembersBundle/Http/FrontApi/V1/Action/Members.php} 的
 * {@code sendMemberEmailCode} / {@code resendActivationEmail} / {@code registerMemberByEmail}
 * 行为、文案与 Redis key。</p>
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-会员邮箱", description = "邮箱验证码/激活/注册/重置密码（members front email）")
@RestController("membersFrontV1MemberEmail")
@RequiredArgsConstructor
@RequestMapping("/api/v1/h5app")
public class MemberEmailFrontController {

	private static final Logger log = LoggerFactory.getLogger(MemberEmailFrontController.class);

	private final H5LoginRequestAssembler h5LoginRequestAssembler;
	private final AdminMemberRegisterSettingService adminMemberRegisterSettingService;
	private final MemberEmailVerificationService memberEmailVerificationService;
	private final MemberEmailActivationService memberEmailActivationService;
	private final MailSettingActivationBaseUrlResolver mailSettingActivationBaseUrlResolver;
	private final MemberEmailRegisterService memberEmailRegisterService;
	private final MemberPasswordResetService memberPasswordResetService;
	private final MemberPasswordPolicyService memberPasswordPolicyService;
	private final MembersMapper membersMapper;

	@Value("${common.h5-base-url:}")
	private String commonH5BaseUrl;

	/**
	 * C1 — 发邮箱验证码（purpose=login）或激活链接邮件（purpose=activate）。
	 */
	@Operation(
			summary = "会员邮箱验证码/激活邮件",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001，body/query company_id 可兜底）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析同邮箱激活（claims → 属性 → body/query company_id >0 覆盖优先）。"
							+ "**purpose 双分支**：activate=激活链接邮件（email 须已注册未激活；图形码 sign 场景；activation_base_url 三级回退）；"
							+ "login=6 位登录验证码邮件（InternetAddress 校验；图形码 login 场景；验证码 Redis TTL 缺省 600s，**明文不返回**）；"
							+ "其他/缺失 → 嵌入 422 邮箱验证码用途无效。图形码 token/yzm 必填（一次性）。"
							+ "频控：冷却 login 60s / activate 缺省 90s + 邮箱/IP/设备日限（X-Forwarded-For 首段 / X-Client-Device-Id 头）；"
							+ "**冷却文案不映射**（原样 发送过于频繁，请稍后再试，区别重发端点）。"
							+ "**成功 data={message}（恒 1 键，文案随 purpose：激活邮件已发送，请查收 / 验证码已发送）**。"
							+ "副作用：图形码消费；activate 旧 token 作废+新 token 入库；SMTP 第三方发送；Redis 验证码/冷却/日限。",
			operationId = "h5app.wxapp.members.email.code",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "发送入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；purpose/email/token/yzm 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailCodeBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-login",
														summary = "登录验证码邮件",
														value = "{\"purpose\":\"login\",\"email\":\"user@example.com\",\"token\":\"img-token\",\"yzm\":\"a1b2\"}"),
												@ExampleObject(
														name = "body-activate",
														summary = "激活链接邮件",
														value = "{\"purpose\":\"activate\",\"email\":\"user@example.com\",\"token\":\"img-token\",\"yzm\":\"a1b2\",\"company_id\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={message}（文案随 purpose）；业务失败 → {data:{message,status_code:422}}"
								+ "（租户缺失/邮箱验证码用途无效/无法发送激活邮件，请确认邮箱已注册且尚未激活/邮箱格式不正确/图片验证码错误/"
								+ "发送过于频繁，请稍后再试/该邮箱今日发送次数已达上限/请求过于频繁，请稍后再试/请配置激活页基础地址（activation_base_url）/店铺邮件未配置，无法发送/邮件发送失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailCodeSuccessEnvelopeDoc.class,
													MembersFrontEmailCodeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-login",
											summary = "登录验证码已发送",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"验证码已发送\"}}"),
									@ExampleObject(
											name = "success-activate",
											summary = "激活邮件已发送",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"激活邮件已发送，请查收\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "冷却期内（HTTP 仍 200，嵌入 422，文案不映射）",
											value = "{\"data\":{\"message\":\"发送过于频繁，请稍后再试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/code",
			name = "会员邮箱验证码/激活邮件",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> sendCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String purpose = trimToNull(merged.get("purpose"));
		if (!MemberEmailVerificationService.PURPOSE_ACTIVATE.equals(purpose)
				&& !MemberEmailVerificationService.PURPOSE_LOGIN.equals(purpose)) {
			throw new ResourceException("邮箱验证码用途无效");
		}

		if (MemberEmailVerificationService.PURPOSE_ACTIVATE.equals(purpose)) {
			String email = memberEmailVerificationService.normalizeEmail(
					trimToNull(merged.get("email")));
			Members member = selectUnverifiedMember(companyId, email);
			if (member == null) {
				throw new ResourceException("无法发送激活邮件，请确认邮箱已注册且尚未激活");
			}
		}

		String imgType = MemberEmailVerificationService.PURPOSE_ACTIVATE.equals(purpose)
				? "sign"
				: "login";
		verifyImageVcode(merged, companyId, imgType);

		String clientIp = clientIp(request);
		String deviceId = request.getHeader("X-Client-Device-Id");

		if (MemberEmailVerificationService.PURPOSE_ACTIVATE.equals(purpose)) {
			String base = resolveActivationBaseUrl(merged, companyId);
			memberEmailActivationService.sendActivationLinkEmail(
					companyId, trimToNull(merged.get("email")), clientIp, deviceId, base);
			return ApiResult.ok(Map.of("message", "激活邮件已发送，请查收"));
		}

		memberEmailVerificationService.sendVerificationCode(
				companyId, trimToNull(merged.get("email")), MemberEmailVerificationService.PURPOSE_LOGIN,
				clientIp, deviceId);
		return ApiResult.ok(Map.of("message", "验证码已发送"));
	}

	/**
	 * C2 — 重发激活链接邮件（仅已注册且未激活会员；冷却超频文案映射）。
	 */
	@Operation(
			summary = "重发激活邮件",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001，body/query company_id 可兜底）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析同邮箱激活（claims → 属性 → body/query company_id >0 覆盖优先）。"
							+ "email 必填（trim+小写归一，InternetAddress 校验）；须已注册且未激活；图形码 token/yzm 必填（sign 场景 Redis 校验，一次性）。"
							+ "**频控**：冷却缺省 90s（member_email_activation_cooldown_seconds，超频文案映射为 请勿频繁请求，稍后再做尝试）+ 邮箱/IP/设备日限"
							+ "（IP 取 X-Forwarded-For 首段，设备取 X-Client-Device-Id 头）。"
							+ "activation_base_url 回退链：请求键 → mailSetting Redis EMAIL_ACTIVATION_H5_DOMAIN → common.h5_base_url；全空 → 422。"
							+ "**成功 data={message:激活邮件已发送，请查收}（恒 1 键）**。"
							+ "副作用：图形码消费；旧未用激活 token 作废+新 token 入库；SMTP 第三方发送；Redis 冷却与日限计数。",
			operationId = "h5app.wxapp.members.email.activation.resend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重发入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；email/token/yzm 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailActivationResendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "邮箱 + 图形码对",
															value = "{\"email\":\"user@example.com\",\"token\":\"img-token\",\"yzm\":\"a1b2\",\"company_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={message:激活邮件已发送，请查收}；业务失败 → {data:{message,status_code:422}}"
								+ "（租户缺失/邮箱格式不正确/无法发送激活邮件，请确认邮箱已注册且尚未激活/图片验证码错误/请勿频繁请求，稍后再做尝试/"
								+ "该邮箱今日发送次数已达上限/请求过于频繁，请稍后再试/请配置激活页基础地址（activation_base_url）/店铺邮件未配置，无法发送/邮件发送失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailActivationResendSuccessEnvelopeDoc.class,
													MembersFrontEmailActivationResendBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"激活邮件已发送，请查收\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "冷却期内（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"请勿频繁请求，稍后再做尝试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/activation/resend",
			name = "重发激活邮件",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> resendActivation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String email = memberEmailVerificationService.normalizeEmail(trimToNull(merged.get("email")));
		if (!MemberEmailVerificationService.isValidEmail(email)) {
			throw new ResourceException("邮箱格式不正确");
		}
		if (selectUnverifiedMember(companyId, email) == null) {
			throw new ResourceException("无法发送激活邮件，请确认邮箱已注册且尚未激活");
		}

		verifyImageVcode(merged, companyId, "sign");

		String base = resolveActivationBaseUrl(merged, companyId);
		String clientIp = clientIp(request);
		String deviceId = request.getHeader("X-Client-Device-Id");

		try {
			memberEmailActivationService.sendActivationLinkEmail(
					companyId, email, clientIp, deviceId, base);
		} catch (ResourceException e) {
			if ("发送过于频繁，请稍后再试".equals(e.getMessage())) {
				throw new ResourceException("请勿频繁请求，稍后再做尝试");
			}
			throw e;
		}
		return ApiResult.ok(Map.of("message", "激活邮件已发送，请查收"));
	}

	/**
	 * C3 — 邮箱注册：密码策略、两次密码一致、图形码（sign）、邮件配置就绪、查重、建会员 + 异步入队激活邮件。
	 */
	@Operation(
			summary = "邮箱注册",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001，body/query company_id 可兜底）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析同邮箱激活（claims → 属性 → body/query company_id >0 覆盖优先）。"
							+ "**校验顺序**：email/password 缺失 → 确认密码（别名 password_confirm 回退）一致性 → 图形码（sign 场景，token/yzm 独立文案）→ "
							+ "密码策略 → 邮件配置就绪（SMTP+H5 激活域名，缺失 → 422 邮件激活配置缺失）→ 合成占位手机号（10 开头 11 位，80 次冲突 → 422 系统繁忙）→ "
							+ "邮箱查重（该邮箱已注册）→ 白名单（whitelist_tips 动态文案）→ 建会员（缺少默认等级/会员添加失败）→ base 三级回退（mailSetting → h5_base_url → 请求键）→ "
							+ "激活邮件异步入队（失败 → 422 激活邮件排队失败…）。api_from/unionid/open_id 由 claims 覆写。"
							+ "**成功 data={message:注册成功，请查收邮件中的激活链接完成验证后再登录, activation_email_queued:true}（恒 2 键，不返回 user_id/token）**。"
							+ "副作用：members/members_info 插入（email_verified_at=null）；afterCommit 建号成功事件+当日活跃 Redis 集合；激活邮件 job 异步入队。",
			operationId = "h5app.wxapp.members.email.register",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "注册入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；email/password/确认密码/图形码必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailRegisterBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "邮箱 + 密码对 + 图形码",
														value = "{\"email\":\"user@example.com\",\"password\":\"abc12345\",\"password_confirmation\":\"abc12345\",\"token\":\"img-token\",\"yzm\":\"a1b2\"}"),
												@ExampleObject(
														name = "body-profile",
														summary = "带资料与来源键（别名确认密码）",
														value = "{\"email\":\"user@example.com\",\"password\":\"abc12345\",\"password_confirm\":\"abc12345\",\"token\":\"img-token\",\"yzm\":\"a1b2\","
																+ "\"username\":\"小明\",\"avatar\":\"https://cdn.example.com/a.png\",\"sex\":1,\"inviter_id\":\"99\",\"source_from\":\"default\",\"company_id\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={message,activation_email_queued:true}；业务失败 → {data:{message,status_code:422}}"
								+ "（文案穷尽见 MembersFrontEmailRegisterBizFailEnvelope 类注释：参数/图形码/密码策略/邮件配置/占位手机号/查重/白名单/等级/base/入队）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailRegisterSuccessEnvelopeDoc.class,
													MembersFrontEmailRegisterBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "注册成功（激活邮件已入队）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"注册成功，请查收邮件中的激活链接完成验证后再登录\",\"activation_email_queued\":true}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "邮箱查重（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"该邮箱已注册\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/register",
			name = "邮箱注册",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> registerByEmail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String email = trimToNull(merged.get("email"));
		String password = trimToNull(merged.get("password"));
		if (email == null || password == null) {
			throw new ResourceException("请填写邮箱与密码");
		}
		Object confirmRaw = merged.get("password_confirmation");
		if (confirmRaw == null) {
			confirmRaw = merged.get("password_confirm");
		}
		String passwordConfirm = trimToNull(confirmRaw);
		if (passwordConfirm == null) {
			throw new ResourceException("请填写确认密码");
		}
		if (!password.equals(passwordConfirm)) {
			throw new ResourceException("两次输入的密码不一致");
		}

		verifyImageVcodeForRegister(merged, companyId);

		Map<String, Object> params = new java.util.HashMap<>(merged);
		params.put("company_id", companyId);
		params.put("api_from", claims != null ? claims.get("api_from") : null);
		params.put("unionid", claims != null ? claims.get("unionid") : null);
		params.put("open_id", claims != null ? claims.get("open_id") : null);
		params.put("client_ip", clientIp(request));
		String deviceId = request.getHeader("X-Client-Device-Id");
		if (deviceId != null) {
			params.put("device_id", deviceId);
		}

		Map<String, Object> result = memberEmailRegisterService.registerByEmail(companyId, params);
		return ApiResult.ok(Map.of(
				"message", "注册成功，请查收邮件中的激活链接完成验证后再登录",
				"activation_email_queued",
				Boolean.TRUE.equals(result.get("activation_email_queued"))));
	}

	/**
	 * C4 — 邮箱激活：校验 token + 消费 + 写 email_verified_at。
	 */
	@Operation(
			summary = "邮箱激活",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问；拦截器租户解析失败 → 真实 401 Dingo 401001，"
							+ "但 body/query company_id 可兜底租户）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析：claims.company_id → 拦截器属性 → **body/query company_id >0 覆盖优先**；均无效 → 嵌入 422 请提供激活链接中的 company_id（与邮件 URL 中一致）。"
							+ "token 必填（缺失 → 422 请提供激活链接中的 token）；SHA-256 查 member_email_activation_token，未命中/已用/过期 → 422 激活链接无效或已过期；"
							+ "会员行不存在 → 422 该邮箱未注册；email_verified_at 非空 → 422 该邮箱已激活。"
							+ "**成功 data={message:邮箱已激活，请使用密码登录}（恒 1 键）**。"
							+ "副作用：token 消费（used_at 写入，一次性）；members.email_verified_at=now。无异步/第三方。",
			operationId = "h5app.wxapp.members.email.activate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "激活入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；token 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailActivateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "邮件链接 token + company_id",
														value = "{\"token\":\"act-token-plain\",\"company_id\":\"1\"}"),
												@ExampleObject(
														name = "body-token-only",
														summary = "仅 token（租户由 Origin/appid 解析）",
														value = "{\"token\":\"act-token-plain\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={message:邮箱已激活，请使用密码登录}；业务失败 → {data:{message,status_code:422}}"
								+ "（请提供激活链接中的 company_id（与邮件 URL 中一致）/请提供激活链接中的 token/激活链接无效或已过期/该邮箱未注册/该邮箱已激活）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailActivateSuccessEnvelopeDoc.class,
													MembersFrontEmailActivateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "激活成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"邮箱已激活，请使用密码登录\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "token 无效（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"激活链接无效或已过期\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/activate",
			name = "邮箱激活",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> activateMemberByEmail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String plainToken = trimToNull(merged.get("token"));
		if (plainToken == null) {
			throw new ResourceException("请提供激活链接中的 token");
		}

		Long userId = memberEmailActivationService.validateToken(companyId, plainToken);
		if (userId == null) {
			throw new ResourceException("激活链接无效或已过期");
		}

		Members member = membersMapper.selectOne(new LambdaQueryWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getUserId, userId)
				.last("LIMIT 1"));
		if (member == null) {
			throw new ResourceException("该邮箱未注册");
		}
		if (member.getEmailVerifiedAt() != null) {
			throw new ResourceException("该邮箱已激活");
		}

		memberEmailActivationService.consumeToken(companyId, plainToken);

		long now = Instant.now().getEpochSecond();
		membersMapper.update(null, new LambdaUpdateWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getUserId, userId)
				.set(Members::getEmailVerifiedAt, now));

		return ApiResult.ok(Map.of("message", "邮箱已激活，请使用密码登录"));
	}

	/**
	 * C5 — 重置密码请求：发送含 token 的链接（防枚举，统一文案）。
	 */
	@Operation(
			summary = "重置密码请求",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001，body/query company_id 可兜底）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析同邮箱激活（claims → 属性 → body/query company_id >0 覆盖优先）。"
							+ "email 必填（trim+小写归一，InternetAddress 校验，非法 → 嵌入 422 邮箱格式不正确）。"
							+ "**防枚举**：邮箱未注册、reset_base_url/common.h5_base_url 全空、邮件未配置、链接协议非法、SMTP 失败等"
							+ "发送链路 RuntimeException 一律吞掉仅告警——响应恒统一文案，不暴露会员存在性。"
							+ "**成功 data={message:若邮箱已注册，您将收到重置邮件}（恒 1 键）**。"
							+ "副作用（仅已注册时）：旧未用 reset token 作废+新 token 入库（TTL 缺省 1200s）；SMTP 第三方发送。",
			operationId = "h5app.wxapp.members.email.password.resetrequest",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "请求入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；email 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailPasswordResetRequestBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "邮箱 + 可选重置页 base",
															value = "{\"email\":\"user@example.com\",\"reset_base_url\":\"https://h5.example.com\",\"company_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功（含防枚举吞错）data={message:若邮箱已注册，您将收到重置邮件}；"
								+ "租户缺失/邮箱格式非法 → {data:{message,status_code:422}}（仅 2 条文案，发送链路错误不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailPasswordResetRequestSuccessEnvelopeDoc.class,
													MembersFrontEmailPasswordResetRequestBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统一文案（防枚举）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"若邮箱已注册，您将收到重置邮件\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "邮箱格式非法（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"邮箱格式不正确\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；发送链路 RuntimeException 已被防枚举吞掉，此形态罕见。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/password/reset-request",
			name = "重置密码请求",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> requestMemberPasswordResetEmail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String email = memberEmailVerificationService.normalizeEmail(trimToNull(merged.get("email")));
		if (!MemberEmailVerificationService.isValidEmail(email)) {
			throw new ResourceException("邮箱格式不正确");
		}

		Members member = membersMapper.selectOne(new LambdaQueryWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getLoginEmail, email)
				.last("LIMIT 1"));
		if (member != null) {
			try {
				String plain = memberPasswordResetService.createToken(companyId, member.getUserId());
				String resetBase = trimToNull(merged.get("reset_base_url"));
				if (resetBase == null) {
					resetBase = commonH5BaseUrl == null ? "" : commonH5BaseUrl.trim();
				}
				if (resetBase.isEmpty()) {
					throw new ResourceException("请配置重置页基础地址");
				}
				String url = rtrimSlashes(resetBase) + "/reset-password?token="
						+ java.net.URLEncoder.encode(plain, java.nio.charset.StandardCharsets.UTF_8)
						+ "&company_id=" + companyId;
				memberPasswordResetService.sendResetEmail(companyId, email, url);
			} catch (RuntimeException e) {
				// 防枚举：不向前端暴露会员是否存在的信息
				log.warn("C5 reset email send failed companyId={} email={}", companyId, email, e);
			}
		}

		return ApiResult.ok(Map.of("message", "若邮箱已注册，您将收到重置邮件"));
	}

	/**
	 * C6 — 使用邮件中的 token 重置密码。
	 */
	@Operation(
			summary = "重置密码",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001，body/query company_id 可兜底）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。"
							+ "租户解析同邮箱激活（claims → 属性 → body/query company_id >0 覆盖优先）。"
							+ "入参：token 必填（SHA-256 查 member_password_reset_token，未命中/已用/过期 → 422 链接无效或已过期）；"
							+ "password 必填（策略：≥8 位+字母与数字+非弱口令）；确认密码 password_confirmation（**别名 password_confirm 回退**）须与 password 一致。"
							+ "**校验顺序**：参数缺失/一致性 → 密码策略 → token 校验 → consumeToken → 会员存在性（该邮箱未注册）。"
							+ "**成功 data={message:ok}（恒 1 键）**。"
							+ "副作用：reset token 消费（used_at，一次性）；members.password 以 DelegatingPasswordEncoder 加密更新。无异步/第三方。",
			operationId = "h5app.wxapp.members.email.password.reset",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重置入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；token/password/确认密码必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontEmailPasswordResetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "token + 新密码对",
														value = "{\"token\":\"reset-token-plain\",\"password\":\"abc12345\",\"password_confirmation\":\"abc12345\",\"company_id\":\"1\"}"),
												@ExampleObject(
														name = "body-alias",
														summary = "确认密码别名 password_confirm",
														value = "{\"token\":\"reset-token-plain\",\"password\":\"abc12345\",\"password_confirm\":\"abc12345\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={message:ok}；业务失败 → {data:{message,status_code:422}}"
								+ "（租户缺失/请提供重置链接中的 token/请填写邮箱与密码/请填写确认密码/两次输入的密码不一致/"
								+ "密码至少 8 位/密码需同时包含字母与数字/密码过于简单，请更换/链接无效或已过期/该邮箱未注册）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontEmailPasswordResetSuccessEnvelopeDoc.class,
													MembersFrontEmailPasswordResetBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"ok\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "token 无效（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"链接无效或已过期\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001；body company_id 可兜底避免）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/email/password/reset",
			name = "重置密码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> resetMemberPasswordByEmailToken(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveFrontNoAuthTenantCompanyId(request, claims, merged);

		String token = trimToNull(merged.get("token"));
		if (token == null) {
			throw new ResourceException("请提供重置链接中的 token");
		}
		String password = trimToNull(merged.get("password"));
		if (password == null) {
			throw new ResourceException("请填写邮箱与密码");
		}
		Object confirmRaw = merged.get("password_confirmation");
		if (confirmRaw == null) {
			confirmRaw = merged.get("password_confirm");
		}
		String passwordConfirm = trimToNull(confirmRaw);
		if (passwordConfirm == null) {
			throw new ResourceException("请填写确认密码");
		}
		if (!password.equals(passwordConfirm)) {
			throw new ResourceException("两次输入的密码不一致");
		}

		// 密码策略
		memberPasswordPolicyService.validateOrFail(password);

		Long userId = memberPasswordResetService.validateToken(companyId, token);
		if (userId == null) {
			throw new ResourceException("链接无效或已过期");
		}

		memberPasswordResetService.consumeToken(companyId, token);

		Members member = membersMapper.selectOne(new LambdaQueryWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getUserId, userId)
				.last("LIMIT 1"));
		if (member == null) {
			throw new ResourceException("该邮箱未注册");
		}

		String encoded = org.springframework.security.crypto.factory.PasswordEncoderFactories
				.createDelegatingPasswordEncoder().encode(password);
		membersMapper.update(null, new LambdaUpdateWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getUserId, userId)
				.set(Members::getPassword, encoded));

		return ApiResult.ok(Map.of("message", "ok"));
	}

	private void verifyImageVcodeForRegister(Map<String, Object> merged, long companyId) {
		String token = trimToNull(merged.get("token"));
		if (token == null) {
			throw new ResourceException("请输入图片验证码token");
		}
		String yzm = trimToNull(merged.get("yzm"));
		if (yzm == null) {
			throw new ResourceException("请输入图片验证码");
		}
		if (!adminMemberRegisterSettingService.verifyAndConsumeMemberImageVcode(token, companyId, yzm, "sign")) {
			throw new ResourceException("图片验证码错误");
		}
	}

	private void verifyImageVcode(Map<String, Object> merged, long companyId, String type) {
		String token = trimToNull(merged.get("token"));
		String yzm = trimToNull(merged.get("yzm"));
		if (!adminMemberRegisterSettingService.verifyAndConsumeMemberImageVcode(token, companyId, yzm, type)) {
			throw new ResourceException("图片验证码错误");
		}
	}

	private Members selectUnverifiedMember(long companyId, String email) {
		if (email == null || email.isEmpty()) {
			return null;
		}
		return membersMapper.selectOne(new LambdaQueryWrapper<Members>()
				.eq(Members::getCompanyId, companyId)
				.eq(Members::getLoginEmail, email)
				.last("LIMIT 1"));
	}

	/**
	 * 激活链接 base 地址回退顺序（对齐 PHP）：请求 {@code activation_base_url} →
	 * {@code mailSetting:{companyId}} 的 {@code EMAIL_ACTIVATION_H5_DOMAIN} →
	 * {@code common.h5_base_url}。
	 */
	private String resolveActivationBaseUrl(Map<String, Object> merged, long companyId) {
		String base = trimToNull(merged.get("activation_base_url"));
		if (base == null || base.isEmpty()) {
			base = mailSettingActivationBaseUrlResolver.getH5ActivationBaseUrl(companyId);
		}
		if (base == null || base.isEmpty()) {
			base = commonH5BaseUrl == null ? "" : commonH5BaseUrl.trim();
		}
		return base;
	}

	/**
	 * 无鉴权租户解析（对齐 PHP {@code resolveFrontNoAuthTenantCompanyId}）：
	 * auth claims company_id → 请求属性 → body/query company_id 覆盖；最终无有效值抛错。
	 */
	private static long resolveFrontNoAuthTenantCompanyId(
			HttpServletRequest request, Map<String, Object> claims, Map<String, Object> merged) {
		long authCompanyId = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (authCompanyId <= 0L) {
			authCompanyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		long bodyCompanyId = parsePositiveLongOrZero(merged != null ? merged.get("company_id") : null);
		long companyId = bodyCompanyId > 0L ? bodyCompanyId : authCompanyId;
		if (companyId <= 0L) {
			throw new ResourceException("请提供激活链接中的 company_id（与邮件 URL 中一致）");
		}
		return companyId;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String trimToNull(Object raw) {
		if (raw == null) {
			return null;
		}
		String s = String.valueOf(raw).trim();
		return s.isEmpty() ? null : s;
	}

	private static String rtrimSlashes(String value) {
		if (value == null) {
			return "";
		}
		String s = value.trim();
		int end = s.length();
		while (end > 0 && s.charAt(end - 1) == '/') {
			end--;
		}
		return s.substring(0, end);
	}
}
