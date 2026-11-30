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

import cn.shopex.ecshopx.common.annotation.AdminLog;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatAuthorizeurlSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatBindMobileBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatBindMobileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatOauthLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatOauthLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWorkwechatOauthLoginUnboundEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.BindWorkWechatMobileRequest;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.WorkWechatOauthLoginRequest;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.workwechatoauth.OperatorWorkWechatOauthAuthorizeUrlService;
import cn.shopex.ecshopx.companys.service.auth.workwechatoauth.WorkWechatOauthLoginOutcome;
import cn.shopex.ecshopx.companys.service.auth.workwechatoauth.WorkWechatOauthLoginSuccess;
import cn.shopex.ecshopx.companys.service.auth.workwechatoauth.WorkWechatOauthLoginUnbound;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@Tag(name = "管理端-店务企业微信OAuth", description = "店务移动收银企业微信 OAuth 登录/绑定与授权链接")
@RestController("companysAdminV1WorkWechat")
@RequestMapping("/api/v1/operator/workwechat")
public class WorkWechatController {

	private static final Logger log = LoggerFactory.getLogger(WorkWechatController.class);

	private static final Pattern MOBILE_WORKWECHAT_BIND = Pattern.compile("^1[3456789]\\d{9}$");

	/**
	 * Ordered Bean Validation property-path names for {@link ValidationViolationOrder}: pick the first violation in
	 * this sequence instead of relying on {@link Set} iteration order. {@link #validateWorkWechatOauthLogin} passes
	 * {@code embeddedStatusCode = 400}; {@link #validateBindWorkWechatMobile} uses the two-argument overload default
	 * ({@code 422}).
	 */
	private static final List<String> BIND_WORKWECHAT_MOBILE_VIOLATION_ORDER = List.of(
			"companyId", "workUserid", "checkToken", "mobile", "vcode");

	private static final List<String> WORKWECHAT_OAUTH_LOGIN_VIOLATION_ORDER =
			List.of("code", "companyId", "token", "yzm");

	private final OperatorAuthService operatorAuthService;
	private final OperatorJwtIssuerPort operatorJwtIssuerPort;
	private final Validator validator;
	private final OperatorWorkWechatOauthAuthorizeUrlService operatorWorkWechatOauthAuthorizeUrlService;
	private final OperatorLogsWriteService operatorLogsWriteService;

	public WorkWechatController(
			OperatorAuthService operatorAuthService,
			OperatorJwtIssuerPort operatorJwtIssuerPort,
			Validator validator,
			OperatorWorkWechatOauthAuthorizeUrlService operatorWorkWechatOauthAuthorizeUrlService,
			OperatorLogsWriteService operatorLogsWriteService) {
		this.operatorAuthService = operatorAuthService;
		this.operatorJwtIssuerPort = operatorJwtIssuerPort;
		this.validator = validator;
		this.operatorWorkWechatOauthAuthorizeUrlService = operatorWorkWechatOauthAuthorizeUrlService;
		this.operatorLogsWriteService = operatorLogsWriteService;
	}

	@Operation(
			summary = "企业微信oauth登录",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/workwechat/ 前缀；继承类级 @DingoResponse（unauthorized=true）；security 置空（[]）。"
							+ " 请求体 DTO WorkWechatOauthLoginRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」）："
							+ "code/company_id @NotBlank「缺少参数，登录失败」（status_code=400 + data.errors，顺序 code/companyId/token/yzm）；"
							+ "token/yzm 可选，但 ADMIN_LOGIN_CHECK_LEVEL=img_code 时 checkImgCode 要求"
							+ "（缺 token「请输入token」/ 缺 yzm「请输入vcode」/ 校验失败「图形验证码错误」，均 422）。"
							+ " 服务侧：company_id trim 后须可解析 long 且 >0（否则「缺少参数，登录失败」422）；"
							+ "读 Redis workwechat:config:{sha1(companyId)}（缺失「您还没有配置企业微信信息！」/ JSON 无效「企业微信配置无效」422），"
							+ "validateDianwuForJsSdk（未设置企业微信corpid / 未设置店务助手自建应用 / 店务助手自建应用AgentID必填 /"
							+ " 店务助手自建应用Secret必填，422）；第三方企业微信 oauth getuserinfo（corpid+dianwu.secret 直连，"
							+ "code 空白/UserId 空/WxErrorException/网络异常均「该账号不在企业通讯录中」422）→ user/get"
							+ "（access_token 不可用「企业微信 access_token 不可用，请检查配置」；userid 空「企业微信接口调用失败：userid 为空」；"
							+ "errcode≠0/WxErrorException「该账号不在店务应用可见范围内」；其他异常「企业微信接口调用失败」，422）。"
							+ " **已绑定**（distributor_work_wechat_rel.operatorId>0 且 operators 行存在）：getLoginToken"
							+ "（失败「登录账号异常」/「请使用授权的账号登录」422；写 Redis select_distributor 会话键）→ issueToken"
							+ "（checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」422）→ data 恒 5 键 status=success + token（HS256 JWT，"
							+ "TTL 缺省 120 分钟）+ company_id/work_userid/check_token 空串。"
							+ " **未绑定**：data 恒 5 键 status=unbound + token 空串 + company_id/work_userid/check_token"
							+ "（md5(code+random5)，写 Redis bind:workwechat:{cid}:{workUserid} TTL 300s，供 bind_mobile 使用）。"
							+ " issueToken 返回空白或兜底分支 → UnauthorizedException「登录失败」，类级 unauthorized=true 且不透传原文 →"
							+ " **真实 HTTP 401** Dingo 信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ " 副作用：第三方企业微信 OAuth getuserinfo + user/get；Redis 写（unbound 重绑定键 / bound 会话键）；"
							+ "DB 只读（rel、operators、公司菜单）；@AdminLog 两形态 data 均含 token 键（unbound 为空串）→ 均写登录审计"
							+ "（operator_name=login，params=完整响应 JSON，失败吞掉）；无其他数据库写。",
			operationId = "companys.operator.workwechat.oauth.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "企业微信oauth登录请求体（code/company_id 必填；token/yzm 条件必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWorkwechatOauthLoginBodyDoc.class),
											examples =
													@ExampleObject(
															name = "oauth-login",
															summary = "企业微信网页授权 code 登录",
															value =
																	"{\"code\":\"abcdef1234567890\",\"company_id\":\"100\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。业务成功两形态（ApiResult code=200、msg=success，data 均恒 5 键）："
								+ "未绑定 status=unbound/token 空串/company_id/work_userid/check_token；"
								+ "已绑定 status=success/token=JWT/company_id/work_userid/check_token 空串。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=400"
								+ "（请求体不能为空 / 缺少参数，登录失败[校验]）或 422"
								+ "（缺少参数，登录失败[company_id 解析] / 请输入token / 请输入vcode / 图形验证码错误 /"
								+ " 您还没有配置企业微信信息！ / 企业微信配置无效 / 未设置企业微信corpid / 未设置店务助手自建应用 /"
								+ " 店务助手自建应用AgentID必填 / 店务助手自建应用Secret必填 / 该账号不在企业通讯录中 /"
								+ " 企业微信 access_token 不可用，请检查配置 / 企业微信接口调用失败：userid 为空 /"
								+ " 该账号不在店务应用可见范围内 / 企业微信接口调用失败 / 登录账号异常 / 请使用授权的账号登录 /"
								+ " 用户信息错误，checkUserAuth / 登录验证错误）；Bean Validation 失败另附 data.errors（字段→消息列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWorkwechatOauthLoginSuccessEnvelopeDoc.class,
													CompanysOperatorWorkwechatOauthLoginUnboundEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "已绑定登录成功（data 恒 5 键，token 为 JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"success\",\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\","
															+ "\"company_id\":\"\",\"work_userid\":\"\",\"check_token\":\"\"}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未绑定（data 恒 5 键，check_token 供 bind_mobile 使用）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"unbound\",\"token\":\"\","
															+ "\"company_id\":\"100\",\"work_userid\":\"ZhangSan\","
															+ "\"check_token\":\"a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "code/company_id 缺失（HTTP 仍 200，status_code=400 + errors）",
											value =
													"{\"data\":{\"message\":\"缺少参数，登录失败\",\"status_code\":400,"
															+ "\"errors\":{\"code\":[\"缺少参数，登录失败\"]}}}"),
									@ExampleObject(
											name = "fail-not-in-contact",
											summary = "oauth code 换 userid 失败",
											value = "{\"data\":{\"message\":\"该账号不在企业通讯录中\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-visible",
											summary = "user/get 不在店务应用可见范围",
											value = "{\"data\":{\"message\":\"该账号不在店务应用可见范围内\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（类级 unauthorized=true、unauthorizedPassMessage=false）：issueToken 返回空白或兜底分支"
								+ " UnauthorizedException「登录失败」→ GlobalExceptionHandler.dingoStyleUnauthorized401 固定英文文案 + code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（如 JWT sub 空白 IllegalStateException）。",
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
	@AdminLog
	@PostMapping(value = "/oauth/login", name = "企业微信oauth登录")
	public ResponseEntity<ApiResult<Map<String, String>>> login(
			@Parameter(hidden = true) @FlexibleBody WorkWechatOauthLoginRequest body) {
		validateWorkWechatOauthLogin(body);
		Map<String, Object> params = new HashMap<>();
		params.put("code", body.getCode() == null ? "" : body.getCode());
		params.put("company_id", body.getCompanyId() == null ? "" : body.getCompanyId());
		if (StringUtils.hasText(body.getToken())) {
			params.put("token", body.getToken());
		}
		if (StringUtils.hasText(body.getYzm())) {
			params.put("yzm", body.getYzm());
		}
		WorkWechatOauthLoginOutcome outcome = operatorAuthService.workWeChatOauthLogin(params);
		if (outcome instanceof WorkWechatOauthLoginUnbound un) {
			Map<String, String> data = new LinkedHashMap<>();
			data.put("status", "unbound");
			data.put("token", "");
			data.put("company_id", un.companyId());
			data.put("work_userid", un.workUserid());
			data.put("check_token", un.checkToken());
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		if (outcome instanceof WorkWechatOauthLoginSuccess success) {
			String jwt = operatorJwtIssuerPort.issueToken(success.jwtClaims());
			if (!StringUtils.hasText(jwt)) {
				throw new UnauthorizedException("登录失败");
			}
			Map<String, String> data = new LinkedHashMap<>();
			data.put("status", "success");
			data.put("token", jwt);
			data.put("company_id", "");
			data.put("work_userid", "");
			data.put("check_token", "");
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		throw new UnauthorizedException("登录失败");
	}

	@Operation(
			summary = "绑定企业微信手机号",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/workwechat/ 前缀；继承类级 @DingoResponse（unauthorized=true）；security 置空（[]）。"
							+ " 请求体 DTO BindWorkWechatMobileRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」）："
							+ "5 键均 @NotBlank——company_id/work_userid/check_token/mobile/vcode；"
							+ "Bean Validation 按 companyId/workUserid/checkToken/mobile/vcode 顺序取首条违规"
							+ "（company_id必填 / work_userid必填 / check_token不能为空 / 请输入手机号码 / 请输入短信验证码），失败附 data.errors；"
							+ "mobile trim 后须 ^1[3456789]\\d{9}$（否则「请输入合法手机号码」）。"
							+ " logintype 强制 workwechatbind：ADMIN_LOGIN_CHECK_LEVEL=img_code 时本端点不接受 token/yzm，"
							+ "checkImgCode 恒报「请输入token」；company_id 须可解析（否则「company_id必填」），"
							+ "login 通道短信校验（不符「短信验证码错误」），重绑定 token 校验"
							+ "（Redis bind:workwechat:{cid}:{workUserid}，TTL 300s，不符「校验信息失效，请重新绑定」），"
							+ "按 company+mobile+operator_type=staff 查 operators（无匹配「需关联云店手机号」），"
							+ "upsert distributor_work_wechat_rel（@Transactional；该 operatorId 已绑定「该手机号已绑定，请更换对应的企业微信账号」；"
							+ "影响行≠1「未查询到更新数据」），成功后删除重绑定键；"
							+ "getLoginToken/issueToken 失败报「登录账号异常」/「请使用授权的账号登录」/"
							+ "「用户信息错误，checkUserAuth」/「登录验证错误」。"
							+ " 成功 data 恒 1 键 token（HS256 JWT，TTL 缺省 120 分钟）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（CompanysAdminV1ExceptionAdvice）；"
							+ "无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：短信验证码只读比对（不删键）+ 重绑定键校验/删除 + upsert distributor_work_wechat_rel（DB 写）"
							+ "+ Redis select_distributor 会话键；@AdminLog 成功（data 含 token）写登录审计（失败吞掉）；无第三方网络。",
			operationId = "companys.operator.workwechat.bind.mobile",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定企业微信手机号请求体（DTO 5 键均必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWorkwechatBindMobileBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-mobile",
															summary = "企业微信按手机号绑定员工账号",
															value =
																	"{\"company_id\":\"100\",\"work_userid\":\"ZhangSan\","
																			+ "\"check_token\":\"a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6\","
																			+ "\"mobile\":\"13800138000\",\"vcode\":\"123456\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / company_id必填 / work_userid必填 / check_token不能为空 / 请输入手机号码 /"
								+ " 请输入短信验证码 / 请输入合法手机号码 / 请输入token[img_code 级别] / 短信验证码错误 /"
								+ " 校验信息失效，请重新绑定 / 需关联云店手机号 / 该手机号已绑定，请更换对应的企业微信账号 /"
								+ " 未查询到更新数据 / 登录账号异常 / 请使用授权的账号登录 / 用户信息错误，checkUserAuth / 登录验证错误）；"
								+ "Bean Validation 失败另附 data.errors（字段→消息列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWorkwechatBindMobileSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功并签发 JWT（data 恒 1 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "Bean Validation 失败（HTTP 仍 200，附 data.errors）",
											value =
													"{\"data\":{\"message\":\"company_id必填\",\"status_code\":422,"
															+ "\"errors\":{\"companyId\":[\"company_id必填\"]}}}"),
									@ExampleObject(
											name = "fail-check-token",
											summary = "重绑定 token 失效（TTL 300s 过期或不符）",
											value = "{\"data\":{\"message\":\"校验信息失效，请重新绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-already-bound",
											summary = "该员工账号已绑定企业微信",
											value = "{\"data\":{\"message\":\"该手机号已绑定，请更换对应的企业微信账号\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。本接口公开，无 HTTP 401/403 形态。",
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
	@AdminLog
	@PostMapping(value = "/bind_mobile", name = "绑定企业微信手机号")
	public ResponseEntity<ApiResult<Map<String, String>>> bindMobile(
			@Parameter(hidden = true) @FlexibleBody BindWorkWechatMobileRequest body) {
		validateBindWorkWechatMobile(body);
		if (!MOBILE_WORKWECHAT_BIND.matcher(body.getMobile().trim()).matches()) {
			throw new BadRequestException("请输入合法手机号码");
		}
		Map<String, Object> params = new HashMap<>();
		params.put("company_id", body.getCompanyId());
		params.put("work_userid", body.getWorkUserid());
		params.put("mobile", body.getMobile());
		params.put("vcode", body.getVcode());
		params.put("check_token", body.getCheckToken());
		params.put("logintype", "workwechatbind");
		Map<String, Object> newOp = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOp);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	private void validateBindWorkWechatMobile(BindWorkWechatMobileRequest body) {
		Set<ConstraintViolation<BindWorkWechatMobileRequest>> violations = validator.validate(body);
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, BIND_WORKWECHAT_MOBILE_VIOLATION_ORDER);
	}

	private void validateWorkWechatOauthLogin(WorkWechatOauthLoginRequest body) {
		if (body == null) {
			throw new BadRequestException("缺少参数，登录失败", 400);
		}
		final Set<ConstraintViolation<WorkWechatOauthLoginRequest>> violations;
		try {
			violations = validator.validate(body);
		} catch (IllegalArgumentException ex) {
			if (ex.getMessage() != null && ex.getMessage().contains("HV000116")) {
				throw new BadRequestException("缺少参数，登录失败", 400);
			}
			throw ex;
		}
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, WORKWECHAT_OAUTH_LOGIN_VIOLATION_ORDER, 400);
	}

	@Operation(
			summary = "获取企业微信oauth登录链接",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/workwechat/ 前缀；security 置空（[]）。"
							+ " 方法级 @DingoResponse(resource=DINGO, badRequest=DINGO_400, unauthorized=true)；"
							+ "BadRequest/Resource 实际由 CompanysAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）统一写"
							+ " HTTP 200 + data{message,status_code=嵌入码??422}。"
							+ " GET query company_id（Spring required=false，但 null/空串/字面量 \"0\"（不 trim）即报「缺少参数」status_code=400）。"
							+ " 服务侧：trim 后须可解析为 long（否则「company_id」422），companys 行须存在（否则「company_id」422）；"
							+ "读 Redis workwechat:config:{sha1(companyId)} 视图配置（缺失回退默认空结构；"
							+ "viewConfig==null 防御分支报「company_id未配置」422，getViewConfig 实际不返回 null）；"
							+ "agents.dianwu.agent_id 须非空白（否则「您还没有配置店务端企业微信信息！」422；corpid 不校验，可为空串）。"
							+ " 成功 data 恒 1 键 url：https://open.weixin.qq.com/connect/oauth2/authorize?appid={corpid}"
							+ "&redirect_uri={回调基址(?|&)company_id= urlencode(入参原值)}&response_type=code&scope=snsapi_base"
							+ "&state=urlencode(入参原值)#wechat_redirect；回调基址取 ecshopx.work-wechat.dis-workwechat-h5-auth-uri"
							+ "（DIS_WORKWECHAT_H5_AUTHURI，缺省空串）；服务返回 null 时 url 为空串。"
							+ " 副作用：DB 只读（companys、work_wechat_verify_domain_file 最新校验文件名）；Redis 只读配置；"
							+ "**成功响应后写 operator_logs 登录审计**（log_type=login、operator_name=登录失败、"
							+ "company_id/operator_id/merchant_id=0、request_uri、ip；写失败吞掉）；无第三方网络调用（纯 URL 拼装）。"
							+ " 无 HTTP 401/403 形态（公开）；500 兜底。",
			operationId = "companys.operator.workwechat.authorizeurl.get",
			parameters = {
				@Parameter(
						name = "company_id",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = true,
						description = "租户 ID（query；null/空串/字面量 \"0\"（不 trim）报「缺少参数」status_code=400；"
								+ "trim 后须可解析为 long 且 companys 行存在，否则「company_id」422）",
						example = "100",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 url（企业微信 snsapi_base 授权链接）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=400（缺少参数）或 422"
								+ "（company_id / company_id未配置[防御分支] / 您还没有配置店务端企业微信信息！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWorkwechatAuthorizeurlSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "授权链接（data 恒 1 键 url）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":"
															+ "\"https://open.weixin.qq.com/connect/oauth2/authorize?appid=ww1234567890abcdef"
															+ "&redirect_uri=https%3A%2F%2Fh5.example.com%2Fworkwechat%3Fcompany_id%3D100"
															+ "&response_type=code&scope=snsapi_base&state=100#wechat_redirect\"}}"),
									@ExampleObject(
											name = "fail-missing-param",
											summary = "company_id 缺失/空/\"0\"（HTTP 仍 200，status_code=400）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 不可解析或公司不存在（文案即 company_id）",
											value = "{\"data\":{\"message\":\"company_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-configured",
											summary = "未配置店务端企业微信自建应用 AgentID",
											value = "{\"data\":{\"message\":\"您还没有配置店务端企业微信信息！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。本接口公开，无 HTTP 401/403 形态。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/authorizeurl", name = "获取企业微信oauth登录链接")
	public ResponseEntity<ApiResult<Map<String, String>>> getWorkwechatOuthorizeurl(
			@RequestParam(name = "company_id", required = false) String companyId, HttpServletRequest request) {
		if (isMissingCompanyId(companyId)) {
			throw new BadRequestException("缺少参数", 400);
		}
		String url = operatorWorkWechatOauthAuthorizeUrlService.getWorkwechatOuthorizeurl(companyId);
		String safeUrl = url == null ? "" : url;
		ResponseEntity<ApiResult<Map<String, String>>> resp =
				ResponseEntity.ok(ApiResult.ok(Map.of("url", safeUrl)));
		try {
			Map<String, Object> ctx = new LinkedHashMap<>();
			ctx.put("company_id", 0L);
			ctx.put("operator_id", 0);
			ctx.put("merchant_id", 0L);
			ctx.put("operator_name", "登录失败");
			ctx.put("request_uri", operatorLoginLogRequestPath(request));
			ctx.put("ip", clientIpForOperatorLog(request));
			ctx.put("log_type", "login");
			operatorLogsWriteService.addLogs(ctx);
		} catch (Exception ex) {
			log.info("getWorkwechatOuthorizeurl addLogs failed", ex);
		}
		return resp;
	}

	/**
	 * Whether the {@code company_id} query is treated as absent for this route: {@code null}, empty, or the literal
	 * {@code "0"}. Not trimmed so values such as {@code " 0 "} are not folded into the missing branch.
	 */
	private static boolean isMissingCompanyId(String companyId) {
		return companyId == null || companyId.isEmpty() || "0".equals(companyId);
	}

	private static String operatorLoginLogRequestPath(HttpServletRequest request) {
		String raw = request.getRequestURI();
		if (raw == null) {
			raw = "";
		}
		int q = raw.indexOf('?');
		if (q >= 0) {
			raw = raw.substring(0, q);
		}
		String cp = request.getContextPath();
		if (StringUtils.hasText(cp) && raw.startsWith(cp)) {
			return raw.substring(cp.length());
		}
		return raw;
	}

	private static String clientIpForOperatorLog(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			int comma = xff.indexOf(',');
			String first = comma > 0 ? xff.substring(0, comma).trim() : xff.trim();
			if (StringUtils.hasText(first)) {
				return first;
			}
		}
		String addr = request.getRemoteAddr();
		return addr != null ? addr : "";
	}
}
