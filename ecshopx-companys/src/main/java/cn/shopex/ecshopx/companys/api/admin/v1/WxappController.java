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
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.BindWechatDistributorByMobileRequest;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.BindWechatDistributorByUsernameRequest;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.WxLiteLoginRequest;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.WxOauthLoginRequest;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.wechatoauth.OperatorWechatOauthAuthorizeUrlService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatAuthorizeUrlSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatBindAccountBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatBindAccountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatBindMobileBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatBindMobileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatJsConfigBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatJsConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatLiteLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorWechatLiteLoginSuccessEnvelopeDoc;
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
import cn.shopex.ecshopx.companys.service.auth.wechatoauth.WechatOauthLoginOutcome;
import cn.shopex.ecshopx.companys.service.auth.wechatoauth.WechatOauthLoginSuccess;
import cn.shopex.ecshopx.companys.service.auth.wechatoauth.WechatOauthLoginUnbound;
import cn.shopex.ecshopx.companys.service.operator.OperatorWechatBindSmsCodeService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.wechat.service.DistributorWechatFacade;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@Tag(name = "管理端-店务微信OAuth", description = "店务移动收银微信 OAuth 登录/绑定与公众号授权链接")
@RestController("companysAdminV1Wxapp")
@RequestMapping("/api/v1/operator/wechat")
public class WxappController {

	private static final Logger log = LoggerFactory.getLogger(WxappController.class);

	private static final Pattern MOBILE_LOCAL_ADMIN = Pattern.compile("^1[23456789]\\d{9}$");

	/** Bean Validation property paths; fixed order so the first reported violation is stable when several fields fail at once. */
	private static final List<String> BIND_WECHAT_BY_MOBILE_VIOLATION_ORDER = List.of(
			"companyId",
			"mobile",
			"vcode",
			"checkToken",
			"appId",
			"appType",
			"openid",
			"unionid");

	private static final List<String> BIND_WECHAT_BY_USERNAME_VIOLATION_ORDER = List.of(
			"companyId", "appId", "appType", "openid", "unionid", "username", "password");

	private static final List<String> WX_LITE_LOGIN_VIOLATION_ORDER =
			List.of("companyId", "appId", "appType", "openid", "unionid");

	private static final List<String> WX_OAUTH_LOGIN_VIOLATION_ORDER = List.of("token", "yzm");

	private final OperatorAuthService operatorAuthService;
	private final OperatorJwtIssuerPort operatorJwtIssuerPort;
	private final Validator validator;
	private final DistributorWechatFacade distributorWechatFacade;
	private final OperatorWechatBindSmsCodeService operatorWechatBindSmsCodeService;
	private final OperatorWechatOauthAuthorizeUrlService operatorWechatOauthAuthorizeUrlService;
	private final OperatorLogsWriteService operatorLogsWriteService;

	public WxappController(
			OperatorAuthService operatorAuthService,
			OperatorJwtIssuerPort operatorJwtIssuerPort,
			Validator validator,
			DistributorWechatFacade distributorWechatFacade,
			OperatorWechatBindSmsCodeService operatorWechatBindSmsCodeService,
			OperatorWechatOauthAuthorizeUrlService operatorWechatOauthAuthorizeUrlService,
			OperatorLogsWriteService operatorLogsWriteService) {
		this.operatorAuthService = operatorAuthService;
		this.operatorJwtIssuerPort = operatorJwtIssuerPort;
		this.validator = validator;
		this.distributorWechatFacade = distributorWechatFacade;
		this.operatorWechatBindSmsCodeService = operatorWechatBindSmsCodeService;
		this.operatorWechatOauthAuthorizeUrlService = operatorWechatOauthAuthorizeUrlService;
		this.operatorLogsWriteService = operatorLogsWriteService;
	}

	@AdminLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = false,
			notFound = false)
	@PostMapping(value = "/oauth/login", name = "微信oauth登录")
	public ResponseEntity<ApiResult<Map<String, Object>>> login(@FlexibleBody WxOauthLoginRequest body) {
		validateWxOauthLogin(body);
		Map<String, Object> params = new HashMap<>();
		params.put("code", body.getCode() == null ? "" : body.getCode());
		params.put("company_id", body.getCompanyId() == null ? "" : body.getCompanyId());
		params.put("logintype", "oauthwechat");
		if (StringUtils.hasText(body.getToken())) {
			params.put("token", body.getToken());
		}
		if (StringUtils.hasText(body.getYzm())) {
			params.put("yzm", body.getYzm());
		}
		WechatOauthLoginOutcome outcome = operatorAuthService.wechatOauthLogin(params);
		if (outcome instanceof WechatOauthLoginUnbound un) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("status", "unbound");
			data.put("company_id", String.valueOf(un.companyId()));
			data.put("app_id", un.appId());
			data.put("app_type", un.appType());
			data.put("openid", un.openid());
			data.put("unionid", un.unionid());
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		if (outcome instanceof WechatOauthLoginSuccess success) {
			String jwt = operatorJwtIssuerPort.issueToken(success.jwtClaims());
			if (!StringUtils.hasText(jwt)) {
				throw new UnauthorizedException("登录失败");
			}
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("status", "success");
			data.put("token", jwt);
			data.put("company_id", "");
			data.put("app_id", "");
			data.put("app_type", "wx");
			data.put("openid", "");
			data.put("unionid", "");
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		throw new UnauthorizedException("登录失败");
	}

	@Operation(
			summary = "小程序登录",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/wechat/ 前缀；继承类级 @DingoResponse（unauthorized=true）；security 置空（[]）。"
							+ " 请求体 DTO WxLiteLoginRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」）："
							+ "5 键均 @NotBlank——company_id/app_id/app_type/openid/unionid；"
							+ "Bean Validation 按 companyId/appId/appType/openid/unionid 顺序取首条违规"
							+ "（company_id必填 / app_id不能为空 / app_type不能为空 / openid不能为空 / unionid不能为空），失败附 data.errors。"
							+ " logintype 强制 wechatbinddistributorbylite：company_id 须可解析（否则「company_id必填」），"
							+ "按 company+app_id+app_type+openid+unionid 查已绑定关系（无关系/operator_id≤0 报「请先绑定账号」），"
							+ "再查 operators（platform 模式取 distributor 否则 staff，无匹配报「账号不存在」）；"
							+ "getLoginToken/issueToken 失败报「登录账号异常」/「请使用授权的账号登录」/「用户信息错误，checkUserAuth」/「登录验证错误」。"
							+ " 成功 data 恒 1 键 token（HS256 JWT，TTL 缺省 120 分钟）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：只读（绑定关系 + operators lookup）+ Redis select_distributor 会话键；"
							+ "@AdminLog 成功（data 含 token）写登录审计（失败吞掉）；无数据库写、无异步/第三方网络。",
			operationId = "companys.operator.wechat.lite.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "小程序登录请求体（DTO 5 键均必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWechatLiteLoginBodyDoc.class),
											examples =
													@ExampleObject(
															name = "lite-login",
															summary = "小程序按已绑定关系免密登录",
															value =
																	"{\"company_id\":\"100\",\"app_id\":\"wx123\",\"app_type\":\"wx\","
																			+ "\"openid\":\"oABC123\",\"unionid\":\"uABC123\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / company_id必填 / app_id不能为空 / app_type不能为空 / openid不能为空 /"
								+ " unionid不能为空 / 请先绑定账号 / 账号不存在 / 登录账号异常 / 请使用授权的账号登录 /"
								+ " 用户信息错误，checkUserAuth / 登录验证错误）；Bean Validation 失败另附 data.errors（字段→消息列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWechatLiteLoginSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（data.token 为 JWT）",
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
											name = "fail-not-bound",
											summary = "无已绑定关系",
											value = "{\"data\":{\"message\":\"请先绑定账号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-operator",
											summary = "绑定关系对应账号不存在",
											value = "{\"data\":{\"message\":\"账号不存在\",\"status_code\":422}}")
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
	@PostMapping(value = "/lite/login", name = "小程序登录")
	public ResponseEntity<ApiResult<Map<String, String>>> wxLiteLogin(
			@Parameter(hidden = true) @FlexibleBody WxLiteLoginRequest body) {
		validateWxLiteLogin(body);
		Map<String, Object> params = new HashMap<>();
		params.put("company_id", body.getCompanyId().trim());
		params.put("app_id", body.getAppId().trim());
		params.put("app_type", body.getAppType().trim());
		params.put("openid", body.getOpenid().trim());
		params.put("unionid", body.getUnionid().trim());
		params.put("logintype", "wechatbinddistributorbylite");
		Map<String, Object> newOp = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOp);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "绑定微信手机号",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/wechat/ 前缀；继承类级 @DingoResponse（unauthorized=true）；security 置空（[]）。"
							+ " 请求体 DTO BindWechatDistributorByMobileRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」）："
							+ "8 键均 @NotBlank——company_id/app_id/app_type/openid/unionid/mobile/vcode/check_token；"
							+ "Bean Validation 按 companyId/mobile/vcode/checkToken/appId/appType/openid/unionid 顺序取首条违规"
							+ "（company_id必填 / 请输入手机号码 / 请输入短信验证码 / check_token不能为空 / app_id不能为空 /"
							+ " app_type不能为空 / openid不能为空 / unionid不能为空），失败附 data.errors；"
							+ "mobile trim 后须 ^1[23456789]\\d{9}$（否则「请输入合法手机号码」）。"
							+ " logintype 强制 wechatbinddistributor：company_id 须可解析（否则「company_id必填」），"
							+ "login 通道短信校验（不符「短信验证码错误」），重绑定 token 校验（不符「校验信息失效，请重新绑定」），"
							+ "按手机号查 distributor（无匹配「需关联云店手机号」），已绑定「该手机号已绑定，请更换对应的企业微信账号」，"
							+ "upsert distributor_wechat_rel；getLoginToken/issueToken 失败报「登录账号异常」/「请使用授权的账号登录」/"
							+ "「用户信息错误，checkUserAuth」/「登录验证错误」。"
							+ " 成功 data 恒 1 键 token（HS256 JWT，TTL 缺省 120 分钟）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：短信验证码消费 + 重绑定键校验/删除 + upsert distributor_wechat_rel + Redis select_distributor 会话键；"
							+ "@AdminLog 成功（data 含 token）写登录审计（失败吞掉）；无异步/第三方网络。",
			operationId = "companys.operator.wechat.bind.mobile",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定微信手机号请求体（DTO 8 键均必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWechatBindMobileBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-mobile",
															summary = "微信按手机号绑定分销商",
															value =
																	"{\"company_id\":\"100\",\"app_id\":\"wx123\",\"app_type\":\"wx\","
																			+ "\"openid\":\"oABC123\",\"unionid\":\"uABC123\","
																			+ "\"mobile\":\"13800000000\",\"vcode\":\"123456\","
																			+ "\"check_token\":\"md5token\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / company_id必填 / 请输入手机号码 / 请输入短信验证码 / check_token不能为空 /"
								+ " app_id不能为空 / app_type不能为空 / openid不能为空 / unionid不能为空 / 请输入合法手机号码 /"
								+ " 短信验证码错误 / 校验信息失效，请重新绑定 / 需关联云店手机号 / 该手机号已绑定，请更换对应的企业微信账号 /"
								+ " 登录账号异常 / 请使用授权的账号登录 / 用户信息错误，checkUserAuth / 登录验证错误）；"
								+ "Bean Validation 失败另附 data.errors（字段→消息列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWechatBindMobileSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（data.token 为 JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "Bean Validation 失败（HTTP 仍 200，附 data.errors）",
											value =
													"{\"data\":{\"message\":\"请输入手机号码\",\"status_code\":422,"
															+ "\"errors\":{\"mobile\":[\"请输入手机号码\"]}}}"),
									@ExampleObject(
											name = "fail-sms",
											summary = "短信验证码不符",
											value = "{\"data\":{\"message\":\"短信验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-mobile",
											summary = "手机号无匹配 distributor",
											value = "{\"data\":{\"message\":\"需关联云店手机号\",\"status_code\":422}}")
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
	@PostMapping(value = "/bind_mobile", name = "绑定微信手机号")
	public ResponseEntity<ApiResult<Map<String, String>>> bindMobile(
			@Parameter(hidden = true) @FlexibleBody BindWechatDistributorByMobileRequest body) {
		validateBindWechatDistributorByMobile(body);
		if (!MOBILE_LOCAL_ADMIN.matcher(body.getMobile().trim()).matches()) {
			throw new BadRequestException("请输入合法手机号码");
		}
		Map<String, Object> params = new HashMap<>();
		params.put("company_id", body.getCompanyId());
		params.put("app_id", body.getAppId());
		params.put("app_type", body.getAppType());
		params.put("openid", body.getOpenid());
		params.put("unionid", body.getUnionid());
		params.put("mobile", body.getMobile());
		params.put("vcode", body.getVcode());
		params.put("check_token", body.getCheckToken());
		params.put("logintype", "wechatbinddistributor");
		Map<String, Object> newOp = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOp);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "绑定账号",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/wechat/ 前缀；继承类级 @DingoResponse（unauthorized=true）；security 置空（[]）。"
							+ " 请求体 DTO BindWechatDistributorByUsernameRequest（@FlexibleBody 缺省 required=true，空体「请求体不能为空」）："
							+ "7 键均 @NotBlank——company_id/app_id/app_type/openid/unionid/username/password；"
							+ "Bean Validation 按固定顺序取首条违规（company_id必填 / app_id不能为空 / app_type不能为空 /"
							+ " openid不能为空 / unionid不能为空 / 请输入账号 / 请输入密码），失败附 data.errors（字段→消息列表）。"
							+ " logintype 强制 wechatbinddistributorbyusername：company_id 须可解析（否则「company_id必填」），"
							+ "按 username 匹配 distributor 账号（无匹配「账号不存在」），已绑定「该账号已绑定，请更换对应的微信账号」，"
							+ "upsert distributor_wechat_rel；getLoginToken/issueToken 失败报「登录账号异常」/「请使用授权的账号登录」/"
							+ "「用户信息错误，checkUserAuth」/「登录验证错误」。"
							+ " 成功 data 恒 1 键 token（HS256 JWT，TTL 缺省 120 分钟）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：upsert distributor_wechat_rel（绑定）+ Redis select_distributor 会话键；"
							+ "@AdminLog 成功（data 含 token）写登录审计（失败吞掉）；无异步/第三方网络。",
			operationId = "companys.operator.wechat.bind.account",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定账号请求体（DTO 7 键均必填；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWechatBindAccountBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-account",
															summary = "微信按用户名绑定分销商账号",
															value =
																	"{\"company_id\":\"100\",\"app_id\":\"wx123\",\"app_type\":\"wx\","
																			+ "\"openid\":\"oABC123\",\"unionid\":\"uABC123\","
																			+ "\"username\":\"店员甲\",\"password\":\"Abc12345\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / company_id必填 / app_id不能为空 / app_type不能为空 / openid不能为空 /"
								+ " unionid不能为空 / 请输入账号 / 请输入密码 / 账号不存在 / 该账号已绑定，请更换对应的微信账号 /"
								+ " 登录账号异常 / 请使用授权的账号登录 / 用户信息错误，checkUserAuth / 登录验证错误）；"
								+ "Bean Validation 失败另附 data.errors（字段→消息列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWechatBindAccountSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（data.token 为 JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "Bean Validation 失败（HTTP 仍 200，附 data.errors）",
											value =
													"{\"data\":{\"message\":\"请输入账号\",\"status_code\":422,"
															+ "\"errors\":{\"username\":[\"请输入账号\"]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "username 无匹配 distributor 账号",
											value = "{\"data\":{\"message\":\"账号不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-already-bound",
											summary = "该账号已绑定微信",
											value =
													"{\"data\":{\"message\":\"该账号已绑定，请更换对应的微信账号\",\"status_code\":422}}")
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
	@PostMapping(value = "/bind_account", name = "绑定账号")
	public ResponseEntity<ApiResult<Map<String, String>>> bindAccountLogin(
			@Parameter(hidden = true) @FlexibleBody BindWechatDistributorByUsernameRequest body) {
		validateBindWechatDistributorByUsername(body);
		Map<String, Object> params = new HashMap<>();
		params.put("company_id", body.getCompanyId());
		params.put("app_id", body.getAppId());
		params.put("app_type", body.getAppType());
		params.put("openid", body.getOpenid());
		params.put("unionid", body.getUnionid());
		params.put("username", body.getUsername());
		params.put("password", body.getPassword());
		params.put("logintype", "wechatbinddistributorbyusername");
		Map<String, Object> newOp = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOp);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	private void validateWxLiteLogin(WxLiteLoginRequest body) {
		Set<ConstraintViolation<WxLiteLoginRequest>> violations = validator.validate(body);
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, WX_LITE_LOGIN_VIOLATION_ORDER);
	}

	private void validateWxOauthLogin(WxOauthLoginRequest body) {
		if (body == null) {
			throw new BadRequestException("缺少参数，登录失败", 400);
		}
		String code = body.getCode();
		String companyId = body.getCompanyId();
		if (code == null || code.isEmpty() || companyId == null || companyId.isEmpty()) {
			throw new BadRequestException("缺少参数，登录失败", 400);
		}
		final Set<ConstraintViolation<WxOauthLoginRequest>> violations;
		try {
			violations = validator.validate(body);
		} catch (IllegalArgumentException ex) {
			// Hibernate Validator: HV000116 The object to be validated must not be null
			if (ex.getMessage() != null && ex.getMessage().contains("HV000116")) {
				throw new BadRequestException("缺少参数，登录失败", 400);
			}
			throw ex;
		}
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, WX_OAUTH_LOGIN_VIOLATION_ORDER, 400);
	}

	private void validateBindWechatDistributorByMobile(BindWechatDistributorByMobileRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		final Set<ConstraintViolation<BindWechatDistributorByMobileRequest>> violations;
		try {
			violations = validator.validate(body);
		} catch (IllegalArgumentException ex) {
			// Hibernate Validator: HV000116 The object to be validated must not be null
			if (ex.getMessage() != null && ex.getMessage().contains("HV000116")) {
				throw new BadRequestException("请求体不能为空");
			}
			throw ex;
		}
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, BIND_WECHAT_BY_MOBILE_VIOLATION_ORDER);
	}

	private void validateBindWechatDistributorByUsername(BindWechatDistributorByUsernameRequest body) {
		Set<ConstraintViolation<BindWechatDistributorByUsernameRequest>> violations = validator.validate(body);
		if (violations.isEmpty()) {
			return;
		}
		throw ValidationViolationOrder.buildOrderedConstraintViolationException(
				violations, BIND_WECHAT_BY_USERNAME_VIOLATION_ORDER);
	}

	@Operation(
			summary = "获取微信oauth登录链接",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 排除"
							+ " /api/v1/operator/wechat/ 前缀；方法级 @DingoResponse unauthorized=false；security 置空（[]）。"
							+ " 入参 company_id（query，必填：null/空串/字面量 \"0\" 报「缺少参数」，不 trim，\" 0 \" 不算缺省）。"
							+ " getWoaApp(company_id, weixin, touch) 取公众号上下文（mode=authorized/direct），"
							+ "配置缺失/模式非法报「公众号信息有误！」；buildSnsapiUserinfoAuthorizeUrl 纯拼接"
							+ " snsapi_userinfo 授权 URL（authorized 含 component_appid，direct 仅 appid），不请求微信接口；"
							+ "入参不足拼链时 url 为空串。成功 data 恒 1 键 url。"
							+ " 失败信封：badRequest=DINGO_400 →「缺少参数」HTTP 200 + data.status_code=400；"
							+ "「公众号信息有误！」HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：成功路径写 operator_logs 登录审计（operator_name=登录失败、company_id/operator_id=0，"
							+ "失败吞掉）；getWoaApp 读公众号配置；无异步/第三方网络调用。",
			operationId = "companys.operator.wechat.authorizeurl.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 url（可空串）。"
								+ "参数失败也走 HTTP 200：data.message + data.status_code=400（缺少参数）；"
								+ "公众号配置失败：data.status_code=422（公众号信息有误！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWechatAuthorizeUrlSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "授权链接（direct 模式）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":"
															+ "\"https://open.weixin.qq.com/connect/oauth2/authorize?appid=wx123"
															+ "&redirect_uri=https%3A%2F%2Fh5.example.com%2Fauth&response_type=code"
															+ "&scope=snsapi_userinfo&state=uuid&connect_redirect=1#wechat_redirect\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "入参不足拼链（url 空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"\"}}"),
									@ExampleObject(
											name = "fail-missing-company",
											summary = "company_id 缺失/空/\"0\"（HTTP 仍 200，data.status_code=400）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-woa",
											summary = "公众号配置缺失/模式非法（HTTP 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"公众号信息有误！\",\"status_code\":422}}")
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
			unauthorized = false,
			notFound = false)
	@GetMapping(value = "/authorizeurl", name = "获取微信oauth登录链接")
	public ResponseEntity<ApiResult<Map<String, String>>> getWechatOuthorizeurl(
			@Parameter(
							name = "company_id",
							description = "租户 ID（必填：null/空串/字面量 \"0\" 报「缺少参数」；不 trim）",
							required = true,
							example = "100",
							schema = @Schema(type = "string"))
					@RequestParam(name = "company_id", required = false) String companyId,
			@Parameter(hidden = true) HttpServletRequest request) {
		if (isMissingCompanyId(companyId)) {
			throw new BadRequestException("缺少参数", 400);
		}
		String url = operatorWechatOauthAuthorizeUrlService.getWechatOuthorizeurl(companyId);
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
			log.info("getWechatOuthorizeurl addLogs failed", ex);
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

	@AdminLog
	@PostMapping(value = "/sms/code", name = "发送手机短信验证码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsCode(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		operatorWechatBindSmsCodeService.sendWechatBindSmsCode(input);
		return ResponseEntity.ok(ApiResult.ok(Map.<String, Object>of("status", true)));
	}

	@Operation(
			summary = "前台获取JsSDK",
			description =
					"**公开接口**：无 @AdminAuth，OperatorJwtAuthenticationFilter 排除 /api/v1/operator/wechat/ 前缀；"
							+ "security 置空（[]）。@Activated（wechat.distributor.js.config）存在，但匿名请求无 Operator claims"
							+ "→ ActivatedMiddlewareService.handle 早退跳过（仅携带 JWT 时才校验菜单权限）。"
							+ " 入参 2 键：url（必填，body=null/url=null/trim 空白均报「当前页面url必填」）、"
							+ "company_id（必填正整数：null/≤0/空白/\"0\" 报「当前页面companyId必填」，非数值报「companyId 格式错误」）。"
							+ " @FlexibleBody required=false：解析器允许空体/非法 JSON 静默忽略，但控制器空体即报 url 必填。"
							+ " getWoaApp(company_id, weixin, touch) 取公众号上下文（authorized/direct），配置缺失/模式非法报「公众号信息有误！」；"
							+ "jsapi_ticket 走 Redis 缓存（wechat:mp:jssdk:jsapi_ticket:，TTL 7000s），未命中调微信接口（失败「微信接口调用失败」）；"
							+ "sha1 签名产出 JsSDK 配置。成功 data 恒 8 键 beta/debug/jsApiList([\"scanQRCode\"])/appId/nonceStr/timestamp/url/signature。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：读公众号配置 + jsapi_ticket Redis 缓存读写 + 微信第三方接口（缓存未命中）；无数据库写、无异步。",
			operationId = "wechat.distributor.js.config",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "前台获取 JsSDK 请求体（2 键；body 事实必填，空体报「当前页面url必填」；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorWechatJsConfigBodyDoc.class),
											examples =
													@ExampleObject(
															name = "js-config",
															summary = "页面 URL + 租户 ID 换取 JsSDK 配置",
															value = "{\"url\":\"https://h5.example.com/page?a=1\",\"company_id\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 8 键 JsSDK 配置。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（当前页面url必填 / 当前页面companyId必填 / companyId 格式错误 / 公众号信息有误！ / 微信接口调用失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorWechatJsConfigSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "JsSDK 配置（data 恒 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"beta\":false,\"debug\":false,"
															+ "\"jsApiList\":[\"scanQRCode\"],\"appId\":\"wx123\","
															+ "\"nonceStr\":\"aB3xY9kLmN2pQrSt\",\"timestamp\":1700000000,"
															+ "\"url\":\"https://h5.example.com/page?a=1\","
															+ "\"signature\":\"e10adc3949ba59abbe56e057f20f883e\"}}"),
									@ExampleObject(
											name = "fail-url",
											summary = "url 缺失/空白（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"当前页面url必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 缺失/≤0",
											value = "{\"data\":{\"message\":\"当前页面companyId必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-woa",
											summary = "公众号配置缺失/模式非法",
											value = "{\"data\":{\"message\":\"公众号信息有误！\",\"status_code\":422}}")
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
	@Activated(routeAlias = "wechat.distributor.js.config")
	@PostMapping(value = "/distributor/js/config", name = "前台获取JsSDK")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorJsConfig(
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException("当前页面url必填");
		}
		Object urlRaw = body.get("url");
		if (urlRaw == null) {
			throw new BadRequestException("当前页面url必填");
		}
		String url = String.valueOf(urlRaw).trim();
		if (!StringUtils.hasText(url)) {
			throw new BadRequestException("当前页面url必填");
		}
		long companyId = parseRequiredCompanyId(body.get("company_id"));
		Map<String, Object> result = distributorWechatFacade.buildDistributorJsConfig(companyId, url);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static long parseRequiredCompanyId(Object raw) {
		if (raw == null) {
			throw new BadRequestException("当前页面companyId必填");
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("当前页面companyId必填");
			}
			return v;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "0".equals(t)) {
				throw new BadRequestException("当前页面companyId必填");
			}
			try {
				long v = Long.parseLong(t);
				if (v <= 0L) {
					throw new BadRequestException("当前页面companyId必填");
				}
				return v;
			} catch (NumberFormatException e) {
				throw new BadRequestException("companyId 格式错误");
			}
		}
		throw new BadRequestException("companyId 格式错误");
	}
}
