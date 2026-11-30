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
import cn.shopex.ecshopx.common.annotation.AdminLog;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtBlacklistPort;
import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.OperatorOauthLoginRequest;
import cn.shopex.ecshopx.companys.service.OperatorBasicUserService;
import cn.shopex.ecshopx.companys.service.OperatorGetUserDataService;
import cn.shopex.ecshopx.companys.service.OperatorDistributorSelectionService;
import cn.shopex.ecshopx.companys.service.OperatorLogsQueryService;
import cn.shopex.ecshopx.companys.service.OperatorStatusChangeService;
import cn.shopex.ecshopx.companys.service.OperatorsCommandService;
import cn.shopex.ecshopx.companys.service.OperatorsImageVcodeService;
import cn.shopex.ecshopx.companys.service.OperatorsYdleadsService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.OperatorForgetPasswordSmsSendService;
import cn.shopex.ecshopx.companys.service.auth.OperatorPasswordResetService;
import cn.shopex.ecshopx.companys.service.auth.OperatorShopexOAuthAuthorizeUrlService;
import cn.shopex.ecshopx.companys.service.auth.OperatorTokenRefreshService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassApplyService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassApproveService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassDetailPort;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassListService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassLogQueryService;
import cn.shopex.ecshopx.companys.config.CommonApiTokenProperties;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDataPassApplyBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDataPassApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDataPassDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDataPassListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDataPassLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorAppImageVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorAuthorizeUrlSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorBasicSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorChangeStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorChangeStatusBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorChangeStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCredentialSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorGetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorImageVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorLogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorOauthLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorOauthLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorOauthLogoutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorResetPasswordBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorResetPasswordSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorSelectDistributorActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorSelectDistributorBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorSelectDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorShuyunLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorShuyunLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorSmsCodeBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorSmsCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorUpdateDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorUpdateDataBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorUpdateDataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysTokenInvalidateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysTokenRefreshSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysYdleadsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysYdleadsCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysYdleadsCreateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 运营账号（管理端）", description = "运营账号登录/凭证、验证码、密码、DataPass 与操作日志")
@RestController("companysAdminV1Operators")
@RequestMapping("/api/v1")
public class OperatorsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final Pattern RANGE_REGEX = Pattern.compile("^\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}$");
	private static final Pattern OPERATOR_SELF_PASSWORD_COMPLEXITY =
			Pattern.compile(
					"^(?!^[0-9]+$)(?!^[a-z]+$)(?!^[A-Z]+$)(?!^[^A-z0-9]+$)^[^\\s\\x{4e00}-\\x{9fa5}]{8,}$",
					Pattern.UNICODE_CHARACTER_CLASS);
	private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("uuuu-MM-dd");

	private final OperatorDataPassApplyService operatorDataPassApplyService;
	private final OperatorDataPassApproveService operatorDataPassApproveService;
	private final OperatorDataPassListService operatorDataPassListService;
	private final OperatorDataPassDetailPort operatorDataPassDetailPort;
	private final OperatorsYdleadsService operatorsYdleadsService;
	private final OperatorAuthService operatorAuthService;
	private final OperatorJwtIssuerPort operatorJwtIssuerPort;
	private final OperatorJwtBlacklistPort operatorJwtBlacklistPort;
	private final OperatorPasswordResetService operatorPasswordResetService;
	private final OperatorDistributorSelectionService operatorDistributorSelectionService;
	private final OperatorForgetPasswordSmsSendService operatorForgetPasswordSmsSendService;
	private final OperatorsImageVcodeService operatorsImageVcodeService;
	private final OperatorStatusChangeService operatorStatusChangeService;
	private final OperatorsCommandService operatorsCommandService;
	private final OperatorLogsQueryService operatorLogsQueryService;
	private final OperatorDataPassLogQueryService operatorDataPassLogQueryService;
	private final OperatorShopexOAuthAuthorizeUrlService operatorShopexOAuthAuthorizeUrlService;
	private final OperatorBasicUserService operatorBasicUserService;
	private final OperatorGetUserDataService operatorGetUserDataService;
	private final CommonApiTokenProperties commonApiTokenProperties;
	private final OperatorTokenRefreshService operatorTokenRefreshService;

	public OperatorsController(
			OperatorDataPassApplyService operatorDataPassApplyService,
			OperatorDataPassApproveService operatorDataPassApproveService,
			OperatorDataPassListService operatorDataPassListService,
			OperatorDataPassDetailPort operatorDataPassDetailPort,
			OperatorsYdleadsService operatorsYdleadsService,
			OperatorAuthService operatorAuthService,
			OperatorJwtIssuerPort operatorJwtIssuerPort,
			OperatorJwtBlacklistPort operatorJwtBlacklistPort,
			OperatorPasswordResetService operatorPasswordResetService,
			OperatorDistributorSelectionService operatorDistributorSelectionService,
			OperatorForgetPasswordSmsSendService operatorForgetPasswordSmsSendService,
			OperatorsImageVcodeService operatorsImageVcodeService,
			OperatorStatusChangeService operatorStatusChangeService,
			OperatorsCommandService operatorsCommandService,
			OperatorLogsQueryService operatorLogsQueryService,
			OperatorDataPassLogQueryService operatorDataPassLogQueryService,
			OperatorShopexOAuthAuthorizeUrlService operatorShopexOAuthAuthorizeUrlService,
			OperatorBasicUserService operatorBasicUserService,
			OperatorGetUserDataService operatorGetUserDataService,
			CommonApiTokenProperties commonApiTokenProperties,
			OperatorTokenRefreshService operatorTokenRefreshService) {
		this.operatorDataPassApplyService = operatorDataPassApplyService;
		this.operatorDataPassApproveService = operatorDataPassApproveService;
		this.operatorDataPassListService = operatorDataPassListService;
		this.operatorDataPassDetailPort = operatorDataPassDetailPort;
		this.operatorsYdleadsService = operatorsYdleadsService;
		this.operatorAuthService = operatorAuthService;
		this.operatorJwtIssuerPort = operatorJwtIssuerPort;
		this.operatorJwtBlacklistPort = operatorJwtBlacklistPort;
		this.operatorPasswordResetService = operatorPasswordResetService;
		this.operatorDistributorSelectionService = operatorDistributorSelectionService;
		this.operatorForgetPasswordSmsSendService = operatorForgetPasswordSmsSendService;
		this.operatorsImageVcodeService = operatorsImageVcodeService;
		this.operatorStatusChangeService = operatorStatusChangeService;
		this.operatorsCommandService = operatorsCommandService;
		this.operatorLogsQueryService = operatorLogsQueryService;
		this.operatorDataPassLogQueryService = operatorDataPassLogQueryService;
		this.operatorShopexOAuthAuthorizeUrlService = operatorShopexOAuthAuthorizeUrlService;
		this.operatorBasicUserService = operatorBasicUserService;
		this.operatorGetUserDataService = operatorGetUserDataService;
		this.commonApiTokenProperties = commonApiTokenProperties;
		this.operatorTokenRefreshService = operatorTokenRefreshService;
	}

	@Operation(
			summary = "登陆获取证书",
			description =
					"鉴权面：内部共享密钥（非 admin JWT 默认）。无 @AdminAuth/@Activated，"
							+ "OperatorJwtAuthenticationFilter 显式排除本路径（GET /api/v1/operator/credential），"
							+ "POS 亦不可达；security 置空（[]），实际鉴权为必填 query 参数 token，"
							+ "须与配置 ecshopx.common.api-token 完全一致（trim 后比较；未配置/缺失/不一致 →"
							+ " HTTP 200 + data.status_code=422「无权访问该API,签名错误」）。"
							+ " GET 双通道：query 与 JSON body 等价合并（同名键 body 覆盖 query）；"
							+ "OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " logintype 分发 13 种登录分支（缺省 localadmin）：localadmin/admin 走用户名+密码"
							+ "（手机号格式按 mobile 查，否则 login_name；失败计数 >5 次锁 30 分钟）；"
							+ "dealer/staff/distributor/supplier 走员工登录（禁用账号拦截）；merchant 走商户账号；"
							+ "oauthadmin 走 ShopEx OAuth code（Prism 换票，SaaS 允许自动开通）；shuyunadmin 走数云 code"
							+ "（网关换票，role=1 无账号时自动创建员工）；oauthwechat 走公众号 OAuth code；"
							+ "workwechatbind/wechatbinddistributor 走短信验证码+check_token 绑定；"
							+ "wechatbinddistributorbyusername 按姓名绑定；wechatbinddistributorbylite 按已绑定关系免密登录；"
							+ "oauthworkwechat 恒报「企业微信 OAuth 登录请走 workWeChatOauthLogin」。"
							+ " ADMIN_LOGIN_CHECK_LEVEL=img_code 时额外校验 token+yzm 图形验证码（token 与 API 密钥共用同一键）。"
							+ " 成功：data 为 getLoginToken 全新组装的证书摘要（恒 7 键 + 条件键 distributor_ids "
							+ "原始 JSON 字符串；不含密码哈希；控制器移除 merchant_id/shop_ids）；"
							+ "id 为可服务端解密的 Base64 登录证书。"
							+ " 失败信封：参数/业务失败 HTTP 200 + data.status_code=422（部分嵌入 400/403）；"
							+ "localadmin 账号不存在/密码错误嵌入 403；失败次数过多 ForbiddenException → data.status_code=403；"
							+ "staff/merchant 分支账号错误为 UnauthorizedException，经 unauthorized=true 包装为"
							+ " HTTP 401 固定英文句 + code=401001（原文案不透出）；无拦截器 401/403 形态。"
							+ " 副作用：成功登录 Redis SET select_distributor{operatorId}-{companyId}；"
							+ "失败计数 INCR/EXPIRE 1800s、成功 DEL；绑定分支 upsert distributor_wechat_rel/"
							+ "distributor_work_wechat_rel 并 DEL 校验键；oauthadmin 自动开通写 operators/companys；"
							+ "shuyunadmin 自动创建员工写 roles/operators；第三方调用：Prism OAuth/证书同步、"
							+ "数云网关、微信 sns OAuth（按分支）。",
			operationId = "companys.operator.credential.get",
			parameters = {
				@Parameter(
						name = "token",
						description =
								"内部共享密钥（必填，trim 后须与 ecshopx.common.api-token 一致）；"
										+ "ADMIN_LOGIN_CHECK_LEVEL=img_code 时同一键兼作图形验证码 token",
						example = "fixture-common-api-token",
						required = true,
						schema = @Schema(type = "string")),
				@Parameter(
						name = "logintype",
						description =
								"登录类型（可选，缺省 localadmin）：localadmin/admin/dealer/staff/distributor/"
										+ "supplier/merchant/oauthadmin/shuyunadmin/oauthworkwechat/workwechatbind/"
										+ "oauthwechat/wechatbinddistributor/wechatbinddistributorbyusername/"
										+ "wechatbinddistributorbylite",
						example = "localadmin",
						schema = @Schema(type = "string", defaultValue = "localadmin")),
				@Parameter(
						name = "username",
						description =
								"用户名（localadmin/admin/dealer/staff/distributor/supplier/merchant 分支；"
										+ "手机号格式按 mobile 查否则 login_name；byusername 分支按姓名匹配）",
						example = "admin",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "password",
						description =
								"密码（localadmin/admin/dealer/staff/distributor/supplier/merchant 分支 BCrypt 校验；"
										+ "oauthadmin 仅自动开通时可选用作初始密码）",
						schema = @Schema(type = "string", format = "password")),
				@Parameter(
						name = "yzm",
						description = "图形验证码（仅 ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填，与 token 配对校验）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "code",
						description =
								"OAuth 授权码（oauthadmin=ShopEx Prism code 必填；shuyunadmin=数云 code，键存在即触发换票；"
										+ "oauthwechat=公众号 OAuth code 必填）",
						example = "shopextest2",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "company_id",
						description =
								"租户 ID（workwechatbind/oauthwechat/wechatbinddistributor/byusername/bylite 分支必填，"
										+ "须可解析为 long；oauthwechat 缺省/非法归 0 后报「缺少参数」）",
						example = "9001",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "work_userid",
						description = "企业微信成员 ID（workwechatbind 分支必填，trim 后非空）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "mobile",
						description =
								"手机号（workwechatbind 必填；wechatbinddistributor 事实必填——空值仅导致短信校验失败）",
						example = "13100000000",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "vcode",
						description =
								"短信验证码（workwechatbind 必填；wechatbinddistributor 事实必填；"
										+ "比对 Redis operator-sms:verify:login:{mobile}，TTL 180s）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "check_token",
						description =
								"绑定校验 token（workwechatbind 必填；wechatbinddistributor 事实必填；"
										+ "比对 Redis bind:workwechat:/bind:wechat: 键，TTL 300s）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "app_id",
						description = "微信应用 appid（wechatbinddistributor/byusername/bylite 分支；缺省空串）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "app_type",
						description = "微信应用类型（wechatbinddistributor/byusername/bylite 分支；缺省空串）",
						example = "wx",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "openid",
						description = "微信 openid（wechatbinddistributor/byusername/bylite 分支；缺省空串）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "unionid",
						description = "微信 unionid（wechatbinddistributor/byusername/bylite 分支；缺省空串）",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "product_model",
						description =
								"产品模式（仅 oauthadmin 自动开通时可选；缺省 common.product-model 配置，默认 platform；"
										+ "写入新公司 menu_type）",
						example = "platform",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data=证书摘要恒 7 键"
								+ "（id/company_id/mobile/operator_type/is_authorizer/logintype/menu_type）"
								+ "+ 条件键 distributor_ids（原始 JSON 字符串）。"
								+ "业务/参数失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（无权访问该API,签名错误 / 请输入token / 请输入vcode / 图形验证码错误 /"
								+ " work_userid必填 / 请输入手机号码 / 请输入短信验证码 / check_token不能为空 /"
								+ " company_id必填 / 短信验证码错误 / 校验信息失效，请重新绑定 / 需关联云店手机号 /"
								+ " 该手机号已绑定，请更换对应的企业微信账号 / 未查询到更新数据 / 公众号信息有误！ /"
								+ " 该账号不在店务应用可见范围内 / 微信接口调用失败 / 账号未绑定 / 请先绑定账号 /"
								+ " 账号不存在 / 该账号已绑定，请更换对应的微信账号 / 登录账号异常 /"
								+ " 账号未开通，请联系客服 / 账号已开通 / 请使用授权的账号登录 /"
								+ " 接口请求超时或失败 / 管理员账号错误，请稍后重试~ / 请先设置超级管理员账号~ /"
								+ " 管理员账号类型错误~ / 企业微信 OAuth 登录请走 workWeChatOauthLogin）；"
								+ "嵌入 403：账号不存在 / 账号密码错误，请重新登录（localadmin）；"
								+ "嵌入 403：失败次数过多，请30分钟后重试；嵌入 400：缺少参数（oauthwechat）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCredentialSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "shuyunadmin 员工换票成功（data 恒 7 键 + distributor_ids）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":\"MGRhMmY5YzE4ZTdiNjQzMg==\",\"company_id\":9001,"
															+ "\"mobile\":\"13100000000\",\"operator_type\":\"staff\","
															+ "\"is_authorizer\":false,\"logintype\":\"staff\","
															+ "\"menu_type\":\"platform\",\"distributor_ids\":\"[]\"}}"),
									@ExampleObject(
											name = "fail-token",
											summary = "token 缺失/与配置不一致（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"无权访问该API,签名错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-localadmin-not-found",
											summary = "localadmin 账号不存在（嵌入 403）",
											value = "{\"data\":{\"message\":\"账号不存在\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-rate-limit",
											summary = "登录失败 >5 次锁 30 分钟（ForbiddenException，嵌入 403）",
											value =
													"{\"data\":{\"message\":\"失败次数过多，请30分钟后重试\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-login-account",
											summary = "getLoginToken 账号摘要缺失 company_id/mobile/operator_id",
											value = "{\"data\":{\"message\":\"登录账号异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shuyun-gateway",
											summary = "数云网关超时/未配置/响应异常",
											value = "{\"data\":{\"message\":\"接口请求超时或失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-workwechat-oauth",
											summary = "logintype=oauthworkwechat 恒拒绝",
											value =
													"{\"data\":{\"message\":\"企业微信 OAuth 登录请走 workWeChatOauthLogin\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"staff/dealer/distributor/supplier/merchant 分支账号错误（账号不存在 / 账号已禁用 /"
								+ " 账号密码错误，请重新登录 / 商户未开启，请确认后再重试）为 UnauthorizedException，"
								+ "经 unauthorized=true 包装为固定英文句 + code=401001（原文案不透出）；"
								+ "本路径无拦截器 Dingo 401 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "staff-account-error",
												summary = "员工/商户分支账号错误（包装形态）",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "含 merchant_id/company_id 非数值 NumberFormatException 等兜底。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/credential", name = "登陆获取证书")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCredentials(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		String apiTokenParam = stringVal(input.get("token"));
		String configured = commonApiTokenProperties.getApiToken();
		if (!StringUtils.hasText(configured)
				|| !StringUtils.hasText(apiTokenParam)
				|| !Objects.equals(apiTokenParam, configured)) {
			throw new BadRequestException("无权访问该API,签名错误");
		}
		Map<String, Object> newOperator = operatorAuthService.retrieveByCredentials(input);
		Map<String, Object> data = new LinkedHashMap<>(newOperator);
		data.remove("merchant_id");
		data.remove("shop_ids");
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取账号基本信息",
			parameters = {
				@Parameter(
						name = "id",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "账号 ID（必填：缺失/空白/非数字/查无账号/company_id 缺失均「帐号不存在」HTTP 200+422）",
						example = "3"),
				@Parameter(
						name = "token",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "内部 API 签名令牌（必填：须与配置 ecshopx.common.api-token 精确相等；"
								+ "未配置/缺失/不等 →「无权访问该API,签名错误」HTTP 200 + data.status_code=403）",
						example = "internal-api-token")
			},
			description =
					"鉴权面：**内部 API token 签名**（非 JWT、无 @AdminAuth）：query token 与 ecshopx.common.api-token"
							+ " 精确比对，失败 ForbiddenException 经方法级 Dingo 注解写 HTTP 200 + data.status_code=403。"
							+ "按 operator_id 查账号（getInfo），data 恒 17 键：id/operator_id/company_id/distributor_id 长整型；"
							+ "distributor_ids/shop_ids 恒 long 数组（Collection/JSON 字符串解析，非法元素 →"
							+ "「分销商列表格式错误」/「店铺列表格式错误」200+422；**staff 且 regionauth_id>0 时"
							+ " distributor_ids 按区域权限查询替换**）；distributor_id 仅 distributor 类型读选择记录否则 0；"
							+ "mobile/head_portrait null 归空串；username 空白归「超级管理员」；"
							+ "authorizer_appid 微信绑定命中才返回否则 null；updated epoch 秒（毫秒自动除 1000，null 透出）；"
							+ "operator_type/regionauth_id/merchant_id/is_merchant_main/is_distributor_main 存储原值透传；"
							+ "is_disable 恒 int（非法归 0）。副作用：无（只读账号/分销/微信授权）。",
			operationId = "companys.operator.basic.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=账号信息恒 17 键；"
								+ "业务失败也走 HTTP 200：data.status_code=403（无权访问该API,签名错误）"
								+ "或 422（帐号不存在/分销商列表格式错误/店铺列表格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorBasicSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "账号信息（17 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":3,\"operator_id\":3,"
															+ "\"distributor_ids\":[12,15],\"distributor_id\":0,"
															+ "\"shop_ids\":[1,2],\"mobile\":\"13800138000\",\"company_id\":1,"
															+ "\"authorizer_appid\":\"wx1234567890abcdef\","
															+ "\"operator_type\":\"staff\",\"username\":\"张三\","
															+ "\"head_portrait\":\"https://cdn.example.com/head/3.png\","
															+ "\"regionauth_id\":0,\"updated\":1700086400,\"merchant_id\":0,"
															+ "\"is_merchant_main\":0,\"is_distributor_main\":0,"
															+ "\"is_disable\":0}}"),
									@ExampleObject(
											name = "fail-signature",
											summary = "token 缺失/不等（HTTP 仍 200，data.status_code=403）",
											value =
													"{\"data\":{\"message\":\"无权访问该API,签名错误\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "id 缺失/查无账号（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"帐号不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（company_id 非数值 NumberFormatException 未捕获；DB 访问异常等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/basic", name = "获取账号基本信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBasicUserById(
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String id,
			@Parameter(hidden = true) @RequestParam(value = "token", required = false) String token) {
		return ResponseEntity.ok(ApiResult.ok(operatorBasicUserService.getBasicUserById(id, token)));
	}

	@Operation(
			summary = "获取图片验证码",
			description =
					"**公开接口**：无 @AdminAuth/@Activated/@ShopLog，OperatorJwtAuthenticationFilter 显式排除"
							+ " GET /api/v1/operator/images/code（登录前获取验证码）；security 置空（[]），无鉴权参数。"
							+ " 入参 type 可选：null/空白/不匹配 ^[a-zA-Z0-9_-]{1,48}$ 时静默归 forget（不报错），"
							+ "合法值 trim 后原样用作 Redis 键段。"
							+ " 成功 data 恒 2 键：imageToken（32 随机字节 md5 hex）、imageData（150×48 PNG data URL，"
							+ "4 位字符取自 ABCDEFGHJKLMNPQRSTUVWXYZ23456789）。"
							+ " 副作用：Redis SET admin-{type}:{token}=短语（TTL 300 秒）并 info 日志；"
							+ "短语由 checkImageVcode 大小写不敏感校验、命中即 DEL（credential img_code 校验 /"
							+ " 忘记密码短信前置）；无数据库写、无第三方调用。"
							+ " 无业务失败分支（无 401/403/422 形态）；仅 PNG writer 缺失/IO/Redis 意外异常走 500 兜底。",
			operationId = "companys.operator.image.vcode.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data 恒 2 键 imageToken/imageData。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysOperatorImageVcodeSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "验证码（type 缺省 forget）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{"
																+ "\"imageToken\":\"9f2c4a1e7b3d5f8091a2b3c4d5e6f708\","
																+ "\"imageData\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAJYAAAAwCAYAAAAa...\"}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "含 PNG ImageIO writer 缺失（IllegalStateException）/ IO（UncheckedIOException）/ Redis 意外异常。"
								+ "本接口公开且无业务校验，无 401/403/422 形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/images/code", name = "获取图片验证码")
	public ResponseEntity<ApiResult<Map<String, String>>> getImageVcode(
			@Parameter(
							name = "type",
							description =
									"验证码通道键段（可选：null/空白/不匹配 ^[a-zA-Z0-9_-]{1,48}$ 静默归 forget；"
											+ "合法值 trim 后原样用作 Redis 键段 admin-{type}:{token}）",
							example = "forget",
							schema = @Schema(type = "string", defaultValue = "forget"))
					@RequestParam(value = "type", required = false) String type) {
		Map<String, String> data = operatorsImageVcodeService.generateImageVcode(type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取手机短信验证码",
			description =
					"**公开接口**：无 @AdminAuth/@Activated/@ShopLog，OperatorJwtAuthenticationFilter 显式排除"
							+ " POST /api/v1/operator/sms/code（忘记密码短信前置）；security 置空（[]）。"
							+ " 入参 3 键：mobile（trim 后须 ^1\\d{10}$，否则「手机号码错误」）、token（图形验证码 token，"
							+ "空白「请输入token」）、yzm（图形验证码，空白「请输入vcode」）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody 缺省 required=true：空体报「请求体不能为空」。"
							+ " 图形验证码 forget 通道校验（不符「验证码错误」，命中即消费）；加密手机号查 staff 账号"
							+ "（无匹配「没有找到该手机号码」，company_id 非法「账号信息异常，请稍后重试」）；"
							+ "重发间隔 ttl>240 报「请N秒后重试发送验证码」；每日上限 send-sms-day:{mobile}>5 报"
							+ "「今日发送短信次数已达5次」；6 位验证码写 Redis 并经短信网关下发（失败「短信发送失败，请稍后重试」）。"
							+ " 成功 data 恒 1 键 status=true。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用：Redis 图形验证码消费 + admin-forget 验证码存储 + 每日计数 INCR/EXPIRE；"
							+ "短信第三方发送（Shopex SMS HTTP 或企业短信端口，按 entId/entPwd 配置选择）；无数据库写、无异步。",
			operationId = "companys.operator.sms.code",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "获取短信验证码请求体（3 键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorSmsCodeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sms-general",
															summary = "手机号 + 图形验证码换取短信",
															value =
																	"{\"mobile\":\"13800000000\","
																			+ "\"token\":\"9f2c4a1e7b3d5f8091a2b3c4d5e6f708\",\"yzm\":\"A3K9\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 手机号码错误 / 请输入token / 请输入vcode / 验证码错误 /"
								+ " 没有找到该手机号码 / 账号信息异常，请稍后重试 / 请N秒后重试发送验证码 /"
								+ " 今日发送短信次数已达5次 / 短信发送失败，请稍后重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorSmsCodeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功（data 恒 1 键 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-phone",
											summary = "手机号空白/非手机号（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"手机号码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-image",
											summary = "图形验证码不符",
											value = "{\"data\":{\"message\":\"验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-daily-cap",
											summary = "每日短信次数超限",
											value = "{\"data\":{\"message\":\"今日发送短信次数已达5次\",\"status_code\":422}}")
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(value = "/operator/sms/code", name = "获取手机短信验证码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		String mobile = stringVal(input.get("mobile"));
		String token = stringVal(input.get("token"));
		String yzm = stringVal(input.get("yzm"));
		operatorForgetPasswordSmsSendService.sendForgetSmsCode(mobile, token, yzm);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "重置密码",
			description =
					"**公开接口**：无 @AdminAuth/@Activated/@ShopLog，OperatorJwtAuthenticationFilter 显式排除"
							+ " POST /api/v1/operator/resetpassword（忘记密码重置）；security 置空（[]）。"
							+ " 入参 3 键：account（手机号，trim 后须 ^1\\d{10}$，否则「手机号码错误」）、"
							+ "code（短信验证码，须与 Redis admin-forget:{mobile} 一致，命中即消费删除，不符「验证码错误」）、"
							+ "newpassword（复杂度 ≥8 位、数字/字母/特殊字符至少两种、不含空白与中文，否则报长文案）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " 按加密手机号查 operators，无行报「未查询到更新数据」；命中首行 BCrypt 重置密码。"
							+ " 成功 data 恒 1 键 message=「密码修改成功，请重新登录」。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（手机号码错误 / 验证码错误 /"
							+ " 密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成 / 未查询到更新数据）；"
							+ "无 HTTP 401/403 形态（公开）；500 兜底。"
							+ " 副作用（@Transactional）：UPDATE operators 密码（BCrypt）/updated；消费 Redis 短信验证码；"
							+ "无异步/第三方调用（短信由 /operator/sms/code 预先发送）。",
			operationId = "companys.operator.resetpassword",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重置密码请求体（3 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorResetPasswordBodyDoc.class),
											examples =
													@ExampleObject(
															name = "reset-general",
															summary = "手机号 + 短信验证码重置密码",
															value =
																	"{\"account\":\"13800000000\",\"code\":\"123456\","
																			+ "\"newpassword\":\"Abc12345\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 message=「密码修改成功，请重新登录」。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（手机号码错误 / 验证码错误 / 密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成 /"
								+ " 未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorResetPasswordSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（data.message 固定文案）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"密码修改成功，请重新登录\"}}"),
									@ExampleObject(
											name = "fail-phone",
											summary = "account 空白/非手机号（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"手机号码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "短信验证码不符",
											value = "{\"data\":{\"message\":\"验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pwd",
											summary = "新密码复杂度不足",
											value =
													"{\"data\":{\"message\":\"密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "加密手机号无匹配账号",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(value = "/operator/resetpassword", name = "重置密码")
	public ResponseEntity<ApiResult<Map<String, Object>>> resetPassword(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String account = stringVal(input.get("account"));
		String code = stringVal(input.get("code"));
		String newpassword = stringVal(input.get("newpassword"));
		operatorPasswordResetService.resetPassword(account, code, newpassword);
		return ResponseEntity.ok(ApiResult.ok(Map.of("message", "密码修改成功，请重新登录")));
	}

	@Operation(
			summary = "App图片验证码",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，不读 Operator JWT（登录前获取验证码；"
							+ "admin 分组 security 由配置层统一附加，但本方法不做鉴权校验）。"
							+ "query type 可选：null/空白归 \"login\"；非空白 trim 后原样作为 Redis 键段"
							+ "（App 通道不做 SAFE_TYPE 拒绝，任意非空白值均接受）。"
							+ "生成 4 字符验证码（字母表 ABCDEFGHJKLMNPQRSTUVWXYZ23456789）与 32 位 hex token"
							+ "（32 字节随机熵 MD5），渲染 150x48 干扰线 PNG。"
							+ "副作用：SET Redis admin-{type}:{token} = 验证码短语，TTL 300 秒；"
							+ "校验侧 checkImageVcode 忽略大小写、命中即删（一次性）。"
							+ "成功 data 恒 2 键 {imageToken,imageData}（PNG data URL）。无业务失败分支。",
			operationId = "companys.operator.app.image.vcode.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={imageToken,imageData}"
								+ "（imageData 为 data:image/png;base64,... 完整 data URL）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysOperatorAppImageVcodeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-login",
											summary = "缺省 type（login 通道）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"imageToken\":\"098f6bcd4621d373cade4e832627b4f6\","
															+ "\"imageData\":\"data:image/png;base64,"
															+ "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==\"}}"),
									@ExampleObject(
											name = "success-custom-type",
											summary = "自定义 type（trim 后原样作键段）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"imageToken\":\"5d41402abc4b2a76b9719d911017c592\","
															+ "\"imageData\":\"data:image/png;base64,"
															+ "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==\"}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 写入异常未捕获；PNG 渲染失败 IllegalStateException/UncheckedIOException 同样未捕获）。"
								+ "本接口公开且无业务校验，无 401/403/422 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/app/image/code", name = "App图片验证码")
	public ResponseEntity<ApiResult<Map<String, String>>> getAppImageVcode(
			@Parameter(
							description = "验证码通道键段（可选：null/空白归 login；非空白 trim 后原样用作 Redis 键段，不拒绝）",
							example = "login")
					@RequestParam(value = "type", required = false) String type) {
		Map<String, String> data = operatorsImageVcodeService.generateAppImageVcode(type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "操作日志",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失「未登录」/company_id 缺失、≤0、"
							+ "非数字「无权访问该API,非法访问！」均 UnauthorizedException，经 unauthorized=true 包装为"
							+ " HTTP 401 + code=401001，原文案不透出）。"
							+ " 过滤：company_id 取自 JWT；**operator_type=merchant 时按 JWT merchant_id 过滤**"
							+ "（merchant_id 缺失/0/非法 → 仅 merchant_id IS NULL 的行）；其他类型不过滤商户。"
							+ " page/pageSize Integer：null 或 <1 归 1/20（无上限）；非整数 HTTP 400 平铺「参数类型错误」。"
							+ " 排序 created 倒序；total_count 为分页 COUNT。"
							+ " 行 8 固定键 + 条件 username（按 operator_id 查账号命中才写：admin→「超级管理员」；"
							+ "staff→员工 username；merchant→JWT 带 merchant_id 时「超级管理员」否则商户名；其他→账号 username）。"
							+ " 副作用：无写库（只读日志/账号/员工/商户）；@ShopLog 记录本次访问日志。",
			operationId = "company.get.operatorlogs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={total_count,list}；"
								+ "行 8 固定键 + 条件 username。本方法无业务失败分支（失败仅鉴权/参数类型/服务器错误形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysOperatorLogsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "日志列表（行 9 键：8 固定 + username）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":42,\"list\":[{"
															+ "\"log_id\":100,\"company_id\":1,\"operator_id\":3,"
															+ "\"ip\":\"192.168.1.10\",\"operator_name\":\"更新文章\","
															+ "\"created\":1700086400,\"log_type\":\"operator\",\"merchant_id\":0,"
															+ "\"username\":\"张三\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"page/pageSize 非整数（含空串）：MethodArgumentTypeMismatchException →"
								+ " HTTP 400 平铺 {code:400,msg:\"参数类型错误: {name}\"}（不受 DINGO 注解影响）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												summary = "page 非整数",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.get.operatorlogs】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@Activated(routeAlias = "company.get.operatorlogs")
	@GetMapping(value = "/company/operatorlogs", name = "操作日志")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCompanysLogs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（Integer，从 1 起；null/<1 归 1；非整数 HTTP 400 参数类型错误）", example = "1")
			@RequestParam(value = "page", required = false) Integer page,
			@Parameter(description = "每页条数（Integer；null/<1 归 20，无上限；非整数 HTTP 400 参数类型错误）", example = "20")
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		String operatorType = jwt.get("operator_type") == null ? "" : jwt.get("operator_type").toString();
		long merchantRaw = readMerchantIdOrZero(jwt);
		Long jwtMerchantId = merchantRaw == 0L ? null : merchantRaw;
		int p = (page == null || page < 1) ? 1 : page;
		int ps = (pageSize == null || pageSize < 1) ? 20 : pageSize;
		boolean listFilterHasNonemptyMerchantId = "merchant".equals(operatorType) && jwtMerchantId != null;
		Map<String, Object> data =
				operatorLogsQueryService.getCompanysLogs(
						companyId, jwtMerchantId, operatorType, p, ps, listFilterHasNonemptyMerchantId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更改用户名和头像",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（直接读 OperatorJwtAuthenticationFilter claims；本路径不在 PosJwtPathWhitelist，POS 不可达）。"
							+ " claims 缺失 → 401「未登录」；company_id/operator_id 缺失/≤0 → 401「无权访问该API,非法访问！」"
							+ "（均经 unauthorized=true 包装为固定英文句 + code=401001）。"
							+ " 入参 5 键：username/head_portrait 原始透传（仅 trim 非空白时落库）；"
							+ "pwd/repwd/logintype 控制密码修改——logintype=\"admin\" 跳过密码校验，"
							+ "否则 pwd 非 null 时校验复杂度（≥8 位、至少两种字符类型）与 repwd 一致（不符「密码不一致」），"
							+ "通过后 BCrypt 落库；query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody 缺省 required=true：空体报「请求体不能为空」。"
							+ " updateOperator：账号不存在/UPDATE 0 行报「未查询到更新数据」；跨公司报「无权操作该账号」（嵌入 403）。"
							+ " 成功 data 恒 1 键 status=更新后账号行恒 25 键（toStatusMap，与修改账号状态同形）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated（operator.update.data）失败"
							+ " HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
							+ " 副作用（@Transactional）：UPDATE operators（username/head_portrait/password BCrypt/updated）"
							+ "+ 语言字段同步；@ShopLog PUT 成功写审计；无异步/第三方。",
			operationId = "operator.update.data",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更改用户名和头像请求体（5 键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorUpdateDataBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-profile",
															summary = "仅改用户名与头像",
															value =
																	"{\"username\":\"店员甲\","
																			+ "\"head_portrait\":\"https://cdn.example/avatar.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=账号行恒 25 键。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成 /"
								+ " 密码不一致 / 未查询到更新数据）；跨公司：data.status_code=403（无权操作该账号）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【operator.update.data】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorUpdateDataSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorUpdateDataActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status 恒 25 键，示例节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"operator_id\":3,"
															+ "\"company_id\":100,\"username\":\"店员甲\","
															+ "\"head_portrait\":\"https://cdn.example/avatar.png\","
															+ "\"operator_type\":\"staff\",\"is_disable\":0,\"updated\":1764500000}}}"),
									@ExampleObject(
											name = "fail-pwd-complexity",
											summary = "密码复杂度不足（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pwd-mismatch",
											summary = "pwd 与 repwd 不一致",
											value = "{\"data\":{\"message\":\"密码不一致\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-company",
											summary = "跨公司操作（HTTP 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权操作该账号\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【operator.update.data】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封；claims 缺失或 company_id/operator_id 缺失/≤0"
								+ " 经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "claims 缺 company_id/operator_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@Activated(routeAlias = "operator.update.data")
	@PutMapping(value = "/operator/updatedata", name = "更改用户名和头像")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateUserData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		String pwd = stringVal(input.get("pwd"));
		String repwd = stringVal(input.get("repwd"));
		Object logintype = input.get("logintype");

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		long operatorId = readPositiveLong(jwt, "operator_id", "无权访问该API,非法访问！");

		boolean pwdTruthy = pwd != null;
		boolean skipPwd = "admin".equals(logintype == null ? null : logintype.toString());
		String plainPasswordForService = null;
		if (pwdTruthy && !skipPwd) {
			if (!OPERATOR_SELF_PASSWORD_COMPLEXITY.matcher(pwd).matches()) {
				throw new BadRequestException("密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成");
			}
			if (repwd == null || !pwd.equals(repwd)) {
				throw new BadRequestException("密码不一致");
			}
			plainPasswordForService = pwd;
		}

		LinkedHashMap<String, Object> operatorUpdatePayload = new LinkedHashMap<>();
		operatorUpdatePayload.put("username", input.get("username"));
		operatorUpdatePayload.put("head_portrait", input.get("head_portrait"));
		if (plainPasswordForService != null) {
			operatorUpdatePayload.put("password", plainPasswordForService);
		}

		Map<String, Object> status =
				operatorsCommandService.updateOperator(operatorId, companyId, operatorUpdatePayload);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "店铺端选择店铺",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（直接读 OperatorJwtAuthenticationFilter claims；本路径不在 PosJwtPathWhitelist，POS 不可达）。"
							+ " claims 缺失 → 401「未登录」；company_id/operator_id 缺失/≤0 → 401「无权访问该API,非法访问！」"
							+ "（均经 unauthorized=true 包装为固定英文句 + code=401001）。"
							+ " 入参 1 键 set_distributor_id（原始透传，无校验：null→\"0\"，其他→String.valueOf）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody 缺省 required=true：空体报「请求体不能为空」（HTTP 200 + 422）。"
							+ " 成功 data 恒 1 键 status=true。"
							+ " @Activated（operator.select.distributor）：distributor 账号跳过菜单权限校验，"
							+ "但激活/企业校验仍适用；失败 HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
							+ " 副作用：Redis SET select_distributor{operatorId}-{companyId}（无 TTL）；"
							+ "@ShopLog POST 成功写 operator_logs 审计（失败吞掉）；无数据库写、无异步/第三方。",
			operationId = "operator.select.distributor",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "店铺端选择店铺请求体（1 键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorSelectDistributorBodyDoc.class),
											examples =
													@ExampleObject(
															name = "select-shop",
															summary = "选中店铺 129",
															value = "{\"set_distributor_id\":129}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "参数失败也走 HTTP 200：data.message + data.status_code=422（请求体不能为空）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【operator.select.distributor】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorSelectDistributorSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorSelectDistributorActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "选择成功（data 恒 1 键 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty-body",
											summary = "空体（@FlexibleBody required=true，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【operator.select.distributor】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "claims 缺失或 company_id/operator_id 缺失/≤0 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "claims 缺 company_id/operator_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；含 operator_id 超 int 范围"
								+ "（Math.toIntExact ArithmeticException）等兜底。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@Activated(routeAlias = "operator.select.distributor")
	@PostMapping(value = "/operator/select/distributor", name = "店铺端选择店铺")
	public ResponseEntity<ApiResult<Map<String, Object>>> shopLoginSelectShopId(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object setDistributorIdRaw = input.get("set_distributor_id");

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		int operatorId = Math.toIntExact(readPositiveLong(jwt, "operator_id", "无权访问该API,非法访问！"));

		operatorDistributorSelectionService.persistSelection(operatorId, companyId, setDistributorIdRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改账号状态",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（直接读 OperatorJwtAuthenticationFilter 写入的 claims；本路径不在 PosJwtPathWhitelist，"
							+ "POS token 不可达）。claims 缺失 → 401；company_id/operator_id 缺失/≤0/非数值 →"
							+ " 401（unauthorized=true 包装为固定英文句 + code=401001）。"
							+ " 入参 2 键均必填：operator_id（≥1）、is_disable（仅 0/1：1=禁用，0=启用；Boolean 不接受）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=true：JSON 通道空体报「请求体不能为空」（不看 query）；"
							+ "非法 JSON 无专用处理器，落全局兜底 500；非 JSON 通道 query 参数可充当 body。"
							+ " 不能修改本人禁用状态（JWT operator_id == 目标 operator_id 报「不能操作本人禁用状态」）；"
							+ "禁用 self_delivery_staff 且其有未完成配送订单时报"
							+ "「该配送员还有未配置完的订单，所有订单配送员后可禁用！」；目标行不存在报「未查询到更新数据」。"
							+ " 成功：data.status 为 UPDATE 后重读的账号行恒 25 键（含 BCrypt 密码哈希，非明文）。"
							+ " 失败信封：参数/业务失败均 HTTP 200 + data.message/data.status_code=422"
							+ "（CompanysAdminV1ExceptionAdvice 优先于全局 DINGO_422）；"
							+ "@Activated 激活/菜单权限失败 HTTP 200 + data.status_code=500 + data.code"
							+ "（400500/400002/42014）。"
							+ " 副作用（@Transactional）：UPDATE operators 的 is_disable/updated；"
							+ "@ShopLog 请求完成后同步 INSERT operator_logs（失败仅 debug 日志，不影响响应）；"
							+ "无异步/第三方调用。",
			operationId = "operator.status.change",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description =
									"修改账号状态请求体（2 键均必填；非 JSON 通道可以 query 充当；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorChangeStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "disable-staff",
															summary = "禁用账号 2",
															value = "{\"operator_id\":2,\"is_disable\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=更新后账号行恒 25 键。"
								+ "业务/参数失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 状态不能为空 / 账号id不能为空 / 不能操作本人禁用状态 /"
								+ " 该配送员还有未配置完的订单，所有订单配送员后可禁用！ / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【operator.status.change】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorChangeStatusSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorChangeStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "禁用成功（data.status 恒 25 键，示例节选主要键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"operator_id\":2,"
															+ "\"company_id\":100,\"mobile\":\"13800000000\",\"login_name\":\"staff01\","
															+ "\"username\":\"店员甲\",\"head_portrait\":\"\","
															+ "\"password\":\"$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy\","
															+ "\"operator_type\":\"staff\",\"eid\":\"\",\"passport_uid\":\"\","
															+ "\"shopex_bind_account\":\"\",\"distributor_ids\":[129],\"shop_ids\":[],"
															+ "\"regionauth_id\":0,\"contact\":\"\",\"split_ledger_info\":\"\","
															+ "\"adapay_open_account_time\":\"\",\"merchant_id\":0,"
															+ "\"dealer_parent_id\":\"0\",\"is_dealer_main\":0,"
															+ "\"is_distributor_main\":0,\"is_merchant_main\":0,\"is_disable\":1,"
															+ "\"created\":1764000000,\"updated\":1764500000}}}"),
									@ExampleObject(
											name = "fail-empty-body",
											summary = "JSON 通道空体（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bad-status",
											summary = "is_disable 缺失/非 0/1（含 Boolean）",
											value = "{\"data\":{\"message\":\"状态不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-operator",
											summary = "operator_id 缺失/<1/非数值",
											value = "{\"data\":{\"message\":\"账号id不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-self",
											summary = "目标即当前 JWT 账号",
											value = "{\"data\":{\"message\":\"不能操作本人禁用状态\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-delivery-orders",
											summary = "配送员有未完成配送订单时禁用",
											value =
													"{\"data\":{\"message\":\"该配送员还有未配置完的订单，所有订单配送员后可禁用！\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-updated-zero",
											summary = "目标行不存在/UPDATE 命中 0 行",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【operator.status.change】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "claims 缺失或 company_id/operator_id 缺失/≤0 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "claims 缺 company_id/operator_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "含 @FlexibleBody required=true 时 JSON 通道非法 JSON（JsonProcessingException 无专用处理器）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@Activated(routeAlias = "operator.status.change")
	@PutMapping(value = "/operator/changestatus", name = "修改账号状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> changeOperatorStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		int isDisableInt = parseRequiredIsDisableInt(input.get("is_disable"));
		long targetOperatorId = parseRequiredOperatorId(input.get("operator_id"));

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		long currentOperatorId = readPositiveLong(jwt, "operator_id", "无权访问该API,非法访问！");
		if (currentOperatorId == targetOperatorId) {
			throw new ResourceException("不能操作本人禁用状态");
		}

		Map<String, Object> status =
				operatorStatusChangeService.changeOperatorStatus(
						companyId, currentOperatorId, targetOperatorId, isDisableInt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "云店留资创建",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失「未登录」/company_id 异常"
							+ "经 unauthorized=true（unauthorizedPassMessage 缺省 false）包装为 401001）。"
							+ "双通道：query 首个非空白值并入、body 覆盖。仅读 goods_name/call_name/sex/mobile 四键"
							+ "（stringVal：toString trim，null/空白 → 422 订购套餐必填 / 称呼必填 / 性别必填 /"
							+ " 手机号码必填），其余键忽略。"
							+ "副作用：按 company_id + operator_type=admin 查运营账号，**查无 → 静默跳过仍 success**；"
							+ "命中则 Prism /opa/ydleads/create 签名表单（shopexid=passport_uid、entid=eid + 4 字段）；"
							+ "**Prism 未配置/调用异常全部吞掉仍 success**——status=true 不保证留资送达。"
							+ "成功 data 恒 1 键 status=true。"
							+ "@Activated(companys.ydleads.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "companys.ydleads.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysYdleadsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "留资创建（4 键必填）",
															value =
																	"{\"goods_name\":\"云店标准版\",\"call_name\":\"张先生\","
																			+ "\"sex\":\"男\",\"mobile\":\"13800138000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true"
								+ "（admin 查无/Prism 失败均仍 true）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（订购套餐必填 / 称呼必填 / 性别必填 / 手机号码必填）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysYdleadsCreateSuccessEnvelopeDoc.class,
													CompanysYdleadsCreateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "受理成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-goods",
											summary = "订购套餐缺失/空白（422）",
											value = "{\"data\":{\"message\":\"订购套餐必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号码缺失/空白（422）",
											value = "{\"data\":{\"message\":\"手机号码必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.ydleads.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 JWT 缺失/company_id 非法（原文不透出）→"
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
											summary = "控制器 JWT/company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（方法级 AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "运营账号查询 DB 异常等未捕获也走此形态（Prism 调用异常被吞掉，不在此列）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminAuth
	@Activated(routeAlias = "companys.ydleads.create")
	@PostMapping(value = "/ydleads/create", name = "云店留资创建")
	public ResponseEntity<ApiResult<Map<String, Object>>> createYdleads(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String goodsName = stringVal(input.get("goods_name"));
		if (goodsName == null) {
			throw new BadRequestException("订购套餐必填");
		}
		String callName = stringVal(input.get("call_name"));
		if (callName == null) {
			throw new BadRequestException("称呼必填");
		}
		String sex = stringVal(input.get("sex"));
		if (sex == null) {
			throw new BadRequestException("性别必填");
		}
		String mobile = stringVal(input.get("mobile"));
		if (mobile == null) {
			throw new BadRequestException("手机号码必填");
		}

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");

		operatorsYdleadsService.createYdleadsData(
				companyId,
				Map.of(
						"goods_name", goodsName,
						"call_name", callName,
						"sex", sex,
						"mobile", mobile));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "operator oauth登录",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 显式排除"
							+ " POST /api/v1/operator/oauth/login（匿名 OAuth code 换 JWT）；security 置空（[]）。"
							+ " 请求体 DTO OperatorOauthLoginRequest（@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）；"
							+ "控制器仅转发 hasText 的 code/logintype/product_model 三键至 retrieveByCredentials，"
							+ "不转发 token/yzm/username/password。典型 logintype=oauthadmin：Prism 交换授权码 →"
							+ " 按 shopexid 查 admin 账号，SaaS 且允许在线开通时自动建档（写 operators/companys）。"
							+ " logintype 缺省 localadmin（因未转发 username/password 多报「账号不存在」嵌入 403）；"
							+ "ADMIN_LOGIN_CHECK_LEVEL=img_code 时因未转发 token 报「请输入token」。"
							+ " 成功 data 恒 1 键 token：HS256 紧凑 JWT（getLoginToken 载荷 + sub/iss/jti/iat/nbf/exp，"
							+ "TTL JWT_TTL 缺省 120 分钟），后续 Authorization: Bearer {token}。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（登录账号异常 / 账号未开通，请联系客服 /"
							+ " 账号已开通 / 请使用授权的账号登录 / 用户信息错误，checkUserAuth / 登录验证错误 / 请输入token）；"
							+ "localadmin 账号错误嵌入 403；无 HTTP 401/403 形态（公开、无拦截器鉴权）；500 兜底"
							+ "（JWT sub 空白 / JWT_SECRET 缺失 IllegalStateException 等）。"
							+ " 副作用：Prism OAuth 换票 + 证书同步（第三方）、Redis 令牌缓存与 select_distributor 会话键、"
							+ "自动开通写库；@AdminLog 成功（data 含 token）写 operator_logs 登录审计（失败吞掉）；无异步。",
			operationId = "companys.operator.oauth.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "operator oauth 登录请求体（DTO 3 键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorOauthLoginBodyDoc.class),
											examples =
													@ExampleObject(
															name = "oauthadmin",
															summary = "ShopEx OAuth code 登录",
															value =
																	"{\"code\":\"prism-auth-code\",\"logintype\":\"oauthadmin\","
																			+ "\"product_model\":\"platform\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（登录账号异常 / 账号未开通，请联系客服 / 账号已开通 / 请使用授权的账号登录 /"
								+ " 用户信息错误，checkUserAuth / 登录验证错误 / 请输入token / 请求体不能为空）；"
								+ "localadmin 账号不存在/密码错误嵌入 403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorOauthLoginSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "换票成功（data.token 为 JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\"}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "code 空白/Prism 换票失败/账号仍缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"登录账号异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-open",
											summary = "SaaS 且未允许在线开通时账号不存在",
											value = "{\"data\":{\"message\":\"账号未开通，请联系客服\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-img-token",
											summary = "img_code 校验级别下未转发 token",
											value = "{\"data\":{\"message\":\"请输入token\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "含 JWT sub 空白 / JWT_SECRET 缺失（IllegalStateException）等。本接口公开，无 HTTP 401/403 形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminLog
	@PostMapping(value = "/operator/oauth/login", name = "operator oauth登录")
	public ResponseEntity<ApiResult<Map<String, String>>> login(
			@Parameter(hidden = true) @FlexibleBody OperatorOauthLoginRequest body) {
		OperatorOauthLoginRequest b = body != null ? body : new OperatorOauthLoginRequest();
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		if (StringUtils.hasText(b.getCode())) {
			params.put("code", b.getCode());
		}
		if (StringUtils.hasText(b.getLogintype())) {
			params.put("logintype", b.getLogintype());
		}
		if (StringUtils.hasText(b.getProductModel())) {
			params.put("product_model", b.getProductModel());
		}
		Map<String, Object> newOperator = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOperator);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "数云登录",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 显式排除"
							+ " POST /api/v1/operator/shuyun/login（匿名数云 code 换 JWT）；security 置空（[]）。"
							+ " 请求体 @FlexibleBody 缺省 required=true（空体报「请求体不能为空」）；"
							+ "logintype 强制 shuyunadmin，转发 code（仅 containsKey 时）/token/yzm；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " ADMIN_LOGIN_CHECK_LEVEL=img_code 时 checkImgCode 校验 token/yzm"
							+ "（请输入token / 请输入vcode / 图形验证码错误）。"
							+ " 数云网关换票（basics 签名 POST）：失败/未配置/响应异常报「接口请求超时或失败」，"
							+ "role=0 admin 走 Prism 通行证校验（管理员账号错误，请稍后重试~），"
							+ "role=1 无员工且无超管报「请先设置超级管理员账号~」（有则自动创建员工），role 非法报「管理员账号类型错误~」。"
							+ " getLoginToken 报「登录账号异常」/「请使用授权的账号登录」；issueToken checkUserAuth 报"
							+ "「用户信息错误，checkUserAuth」/「登录验证错误」；JWT 空白 → 401「登录失败」（包装）。"
							+ " 成功 data 恒 1 键 token（HS256 JWT，TTL 缺省 120 分钟）。"
							+ " 副作用：数云网关 + Prism 通行证（第三方）、role=1 自动建档写库、Redis 会话/令牌缓存；"
							+ "@AdminLog 成功（data 含 token）写登录审计（失败吞掉）；无异步。",
			operationId = "companys.operator.shuyun.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "数云登录请求体（3 键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorShuyunLoginBodyDoc.class),
											examples =
													@ExampleObject(
															name = "shuyun-code",
															summary = "数云 code 换票（员工）",
															value = "{\"code\":\"shopextest2\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 token（HS256 JWT）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 请输入token / 请输入vcode / 图形验证码错误 / 接口请求超时或失败 /"
								+ " 管理员账号错误，请稍后重试~ / 请先设置超级管理员账号~ / 管理员账号类型错误~ /"
								+ " 登录账号异常 / 请使用授权的账号登录 / 用户信息错误，checkUserAuth / 登录验证错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorShuyunLoginSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "换票成功（data.token 为 JWT）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":"
															+ "\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature\"}}"),
									@ExampleObject(
											name = "fail-gateway",
											summary = "数云网关超时/未配置/响应异常（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"接口请求超时或失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-superadmin",
											summary = "role=1 无员工且无超管",
											value = "{\"data\":{\"message\":\"请先设置超级管理员账号~\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-img-code",
											summary = "img_code 级别验证码不符",
											value = "{\"data\":{\"message\":\"图形验证码错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"issueToken 返回空白 JWT → UnauthorizedException「登录失败」，经 unauthorized=true 包装为"
								+ "固定英文句 + code=401001。本接口公开，无拦截器 Dingo 401 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "blank-jwt",
												summary = "JWT 空白（包装形态）",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；含 JWT sub 空白 /"
								+ "JWT_SECRET 缺失（IllegalStateException）等。本接口公开，无 HTTP 403 形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@AdminLog
	@PostMapping(value = "/operator/shuyun/login", name = "数云登录")
	public ResponseEntity<ApiResult<Map<String, String>>> shuyunLogin(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("logintype", "shuyunadmin");

		if (input.containsKey("code")) {
			params.put("code", input.get("code"));
		}
		params.put("token", input.get("token"));
		params.put("yzm", input.get("yzm"));

		Map<String, Object> newOperator = operatorAuthService.retrieveByCredentials(params);
		String jwt = operatorJwtIssuerPort.issueToken(newOperator);
		if (jwt == null || jwt.isBlank()) {
			throw new UnauthorizedException("登录失败");
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "刷新token",
			description =
					"鉴权面 admin：Operator JWT 过滤器（缺失/非法/黑名单/过期 → 真实 401 Dingo 信封）；"
							+ "方法级 @DingoResponse(unauthorized=true, unauthorizedPassMessage 缺省 false)："
							+ "服务校验 Authorization 须 Bearer 前缀（忽略大小写）且 token 非空；"
							+ "签发器校验黑名单/签名解析/刷新窗口（now-iat ≤ jwtRefreshTtlMinutes 分钟），"
							+ "失败均 UnauthorizedException 经包装为 401001（原文不透出）。"
							+ "issueToken checkUserAuth 失败 → HTTP 200 + data.status_code=422"
							+ "（用户信息错误，checkUserAuth / 登录验证错误）。无 @Activated。"
							+ "副作用：旧 token 加入黑名单（TTL=旧 exp-now）、会话 operator_id 附着、签发新 JWT；"
							+ "**新 JWT 经响应头 Authorization: Bearer 返回**（body 仅 result=true）。"
							+ "JWT sub 空白/密钥缺失（IllegalStateException）/Redis 写异常 → 500。",
			operationId = "companys.token.refresh",
			parameters =
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "Bearer <当前 JWT>（须在刷新窗口内且未作废；刷新后旧 token 失效）",
							example = "Bearer eyJhbGciOiJIUzI1NiJ9.example.token",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 result=true；"
								+ "**新 JWT 在响应头 Authorization: Bearer**。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（用户信息错误，checkUserAuth / 登录验证错误，来自 issueToken）。",
				headers =
						@Header(
								name = "Authorization",
								description = "成功时返回 Bearer <新 JWT>（旧 token 已加入黑名单）",
								schema = @Schema(type = "string")),
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysTokenRefreshSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "刷新成功（新 token 见响应头）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"),
									@ExampleObject(
											name = "fail-checkuserauth",
											summary = "issueToken checkUserAuth 失败（HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"用户信息错误，checkUserAuth\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。服务/签发器 Bearer 前缀/空 token/黑名单/"
								+ "签名解析失败/超刷新窗口（原文不透出）→ 包装形态 message=Unable to authenticate user. + code=401001。",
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
											summary = "缺失/非法 Authorization（过滤器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "刷新窗口 exceeded/校验失败（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "JWT sub 空白/密钥缺失（IllegalStateException）/黑名单 Redis 写异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/token/refresh", name = "刷新token")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> tokenRefresh(
			@Parameter(hidden = true) HttpServletRequest request) {
		String newJwt = operatorTokenRefreshService.tokenRefresh(request);
		return ResponseEntity.ok()
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + newJwt)
				.body(ApiResult.ok(Map.of("result", Boolean.TRUE)));
	}

	@Operation(
			summary = "作废token",
			description =
					"鉴权面 admin：Operator JWT 过滤器（缺失/非法/黑名单/过期 → 真实 401 Dingo 信封）；"
							+ "方法级 @DingoResponse(unauthorized=true, unauthorizedPassMessage 缺省 false)："
							+ "控制器校验 Authorization 须 Bearer 前缀（忽略大小写）且 token 非空、JWT userData 非空、"
							+ "exp 为 Date/Number，否则 UnauthorizedException 经包装为 401001（原文不透出）。"
							+ "无 @Activated、无 422 业务分支。副作用：当前 JWT 加入黑名单"
							+ "（Redis key=前缀+sha256(jwt)，TTL=exp-now 最小 1 秒），此后该 token 被过滤器拒绝；"
							+ "Redis 写异常未捕获 → 500。成功 data 恒 1 键 result=true。",
			operationId = "companys.token.invalidate",
			parameters =
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "Bearer <当前 JWT>（过滤器与控制器均校验；作废后该 token 失效）",
							example = "Bearer eyJhbGciOiJIUzI1NiJ9.example.token",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 result=true"
								+ "（当前 token 已加入黑名单）。本端点无 200 业务失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysTokenInvalidateSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "作废成功",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 Bearer 前缀/空 token/userData 缺失/"
								+ "exp 类型非法（原文不透出）→ 包装形态 message=Unable to authenticate user. + code=401001。",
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
											summary = "缺失/非法 Authorization（过滤器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器校验失败（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "黑名单 Redis 写异常（DataAccessException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/token/invalidate", name = "作废token")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> tokenInvalidate(
			@Parameter(hidden = true) HttpServletRequest request) {
		String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (auth == null || !auth.regionMatches(true, 0, "Bearer ", 0, 7)) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String compactJwt = auth.substring(7).trim();
		if (compactJwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (userData == null || userData.isEmpty()) {
			throw new UnauthorizedException("登录验证错误");
		}
		Object expObj = userData.get("exp");
		long expirationEpochSeconds;
		if (expObj instanceof Date d) {
			expirationEpochSeconds = d.getTime() / 1000L;
		} else if (expObj instanceof Number n) {
			expirationEpochSeconds = n.longValue();
		} else {
			throw new UnauthorizedException("登录验证错误");
		}
		operatorJwtBlacklistPort.addToBlacklist(compactJwt, expirationEpochSeconds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("result", Boolean.TRUE)));
	}

	@ShopLog
	@Operation(
			summary = "申请查看敏感数据",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失「未登录」/company_id、operator_id"
							+ " 异常经 unauthorized=true 包装为 401001；operator_id 超 int → HTTP 500）。"
							+ " **operator_type=admin 报「账号错误」（HTTP 200+422），管理员不可申请**。"
							+ " @FlexibleBody required=true：仅 body 无 query 合并；空体「请求体不能为空」。"
							+ " 校验（控制器内，均 200+422）：start_time/end_time yyyy-MM-dd（「请输入日期」）→"
							+ " date_type 0/1（「日期类型必填」）→ range 正则/段内范围（「时间范围错误/格式错误」）。"
							+ " 服务（@Transactional）：date_type=1 周末边界报「日期存在错误」；同人非驳回申请重叠检测"
							+ "（时间段交集、周末重叠豁免）→ **冲突走成功信封 data={status:false,message:HTML 文案} 并回滚**；"
							+ "账号查无报「账号不存在」；否则 INSERT operator_data_pass（status=0 待审批、merchant_id 取账号值、"
							+ "rule=range+' '+（date_type=1?1-5:*））。成功 data={status:true,message:\"\"}。",
			operationId = "companys.datapass.apply",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "敏感数据申请请求体（5 键；start_time/end_time/date_type 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysDataPassApplyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "apply-weekday",
															summary = "申请工作日 8:00-18:00 时段",
															value =
																	"{\"start_time\":\"2023-11-15\",\"end_time\":\"2023-11-22\",\"date_type\":1,\"range\":\"8:00-18:00\",\"reason\":\"客服需要联系会员\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：data={status:true,message:\"\"}；**时间冲突同为成功信封** data={status:false,message:HTML}；"
								+ "业务失败走 data.status_code=422（请求体不能为空 / 请输入日期 / 日期类型必填 / 时间范围错误 /"
								+ " 时间范围格式错误 / 账号错误 / 日期存在错误 / 账号不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDataPassApplySuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "申请受理（待审批）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"message\":\"\"}}"),
									@ExampleObject(
											name = "success-conflict",
											summary = "时间冲突（成功信封，status=false + HTML 文案，未插入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,"
															+ "\"message\":\"申请权限开通时间重复，请核实后再试。<br />重复时间：<br />"
															+ "2023-11-15 至 2023-11-22<br />08:00至18:00\"}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "日期缺失/格式非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请输入日期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-admin",
											summary = "admin 类型账号不可申请",
											value = "{\"data\":{\"message\":\"账号错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.datapass.apply】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 JSON body 语法错误、operator_id 超 int、数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminAuth
	@Activated(routeAlias = "companys.datapass.apply")
	@PostMapping(value = "/datapass", name = "申请查看敏感数据")
	public ResponseEntity<ApiResult<Map<String, Object>>> applyDataPass(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody Map<String, Object> body) {
		Map<String, Object> b = body == null ? Map.of() : body;
		String startRaw = stringVal(b.get("start_time"));
		String endRaw = stringVal(b.get("end_time"));
		if (startRaw == null || startRaw.isEmpty() || endRaw == null || endRaw.isEmpty()) {
			throw new BadRequestException("请输入日期");
		}
		ZoneId zone = ZoneId.systemDefault();
		int startSec;
		int endSec;
		try {
			startSec = Math.toIntExact(LocalDate.parse(startRaw, YMD).atStartOfDay(zone).toEpochSecond());
			endSec = Math.toIntExact(LocalDate.parse(endRaw, YMD).atStartOfDay(zone).toEpochSecond());
		} catch (DateTimeParseException | ArithmeticException e) {
			throw new BadRequestException("请输入日期");
		}

		Object dateTypeObj = b.get("date_type");
		if (dateTypeObj == null || (dateTypeObj instanceof String s && s.isEmpty())) {
			throw new BadRequestException("日期类型必填");
		}
		int dateType;
		try {
			dateType = Integer.parseInt(dateTypeObj.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("日期类型必填");
		}
		if (dateType < 0 || dateType > 1) {
			throw new BadRequestException("日期类型必填");
		}

		String rangeRaw = stringVal(b.get("range"));
		String normalizedRange = "";
		if (rangeRaw != null) {
			if (!RANGE_REGEX.matcher(rangeRaw).matches()) {
				throw new BadRequestException("时间范围错误");
			}
			normalizedRange = normalizeRangeSegments(rangeRaw);
		}

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object typeObj = jwt.get("operator_type");
		if (typeObj != null && "admin".equalsIgnoreCase(typeObj.toString().trim())) {
			throw new ResourceException("账号错误");
		}

		String reasonStr = b.get("reason") == null ? "" : b.get("reason").toString();

		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		int operatorId = Math.toIntExact(readPositiveLong(jwt, "operator_id", "无权访问该API,非法访问！"));

		String conflict =
				operatorDataPassApplyService.apply(companyId, operatorId, startSec, endSec, dateType, normalizedRange, reasonStr);
		if (conflict == null) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true, "message", "")));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", false, "message", conflict)));
	}

	private static String stringVal(Object o) {
		if (o == null) {
			return null;
		}
		String s = o.toString().trim();
		return s.isEmpty() ? null : s;
	}

	private static String normalizeRangeSegments(String rangeRaw) {
		String[] rs = rangeRaw.split("-", 2);
		if (rs.length != 2) {
			throw new BadRequestException("时间范围错误");
		}
		String[] out = new String[2];
		for (int k = 0; k < 2; k++) {
			String r = rs[k];
			String[] hi = r.split(":", 2);
			if (hi.length != 2) {
				throw new BadRequestException("时间范围格式错误");
			}
			int h;
			int minute;
			try {
				h = Integer.parseInt(hi[0].trim());
				minute = Integer.parseInt(hi[1].trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("时间范围格式错误");
			}
			if (h < 0 || h > 24 || minute < 0 || minute >= 60) {
				throw new BadRequestException("时间范围格式错误");
			}
			out[k] = String.format("%02d", h) + ":" + minute;
		}
		return out[0] + "-" + out[1];
	}

	private static long readPositiveLong(Map<String, Object> jwt, String key, String unauthorizedMsg) {
		Object v = jwt.get(key);
		if (v == null) {
			throw new UnauthorizedException(unauthorizedMsg);
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException(unauthorizedMsg);
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException(unauthorizedMsg);
		}
	}

	private static long readMerchantIdOrZero(Map<String, Object> jwt) {
		Object v = jwt.get("merchant_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parseRequiredIsDisableInt(Object raw) {
		if (raw == null) {
			throw new BadRequestException("状态不能为空");
		}
		if (raw instanceof Number n) {
			long lv = n.longValue();
			if (lv == 0L || lv == 1L) {
				return (int) lv;
			}
			throw new BadRequestException("状态不能为空");
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("状态不能为空");
			}
			if ("0".equals(t)) {
				return 0;
			}
			if ("1".equals(t)) {
				return 1;
			}
			throw new BadRequestException("状态不能为空");
		}
		throw new BadRequestException("状态不能为空");
	}

	private static long parseRequiredOperatorId(Object raw) {
		if (raw == null) {
			throw new BadRequestException("账号id不能为空");
		}
		try {
			long v = raw instanceof Number n ? n.longValue() : Long.parseLong(raw.toString().trim());
			if (v < 1L) {
				throw new BadRequestException("账号id不能为空");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("账号id不能为空");
		}
	}

	@ShopLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminAuth
	@Activated(routeAlias = "companys.datapass.approve")
	@PutMapping(value = { "/datapass/apply/{id}", "/datapass/open/{id}", "/datapass/close/{id}" }, name = "敏感数据申请审核")
	public ResponseEntity<ApiResult<Map<String, Object>>> approveDataPass(
			HttpServletRequest request,
			@PathVariable("id") String id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		String status = stringVal(input.get("status"));
		String remarks = stringVal(input.get("remarks"));
		String isClosed =
				input.containsKey("is_closed") && input.get("is_closed") != null
						? input.get("is_closed").toString()
						: null;

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");

		long passId;
		try {
			passId = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("数据不存在");
		}

		operatorDataPassApproveService.approveDataPass(companyId, passId, status, remarks, isClosed);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@ShopLog
	@Operation(
			summary = "敏感数据申请列表",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失「未登录」/company_id、operator_id"
							+ " 缺失、≤0、非数字「无权访问该API,非法访问！」均经 unauthorized=true 包装为 401001）。"
							+ " 过滤：company_id + **merchant_id 恒等匹配 JWT merchant_id（缺失/非法归 0=总部行）**；"
							+ "operator_type 非 admin/merchant 时**仅本人申请**（operator_id 限定）；"
							+ "login_name trim 非空精确匹配（JOIN operators）；status parseInt 失败静默忽略；"
							+ "start_time/end_time **两者均传且均非 0** 才按 create_time 区间过滤。"
							+ " 分页：page/pageSize null/≤0 归 1/10；**params 为 JSON 对象字符串时其 page/page_size 覆盖分页**"
							+ "（解析失败保留 query 值；JSON 内非法/缺失归 1/10；负数原样透传）。"
							+ " 排序 create_time 倒序；行 19 键（14 基础 + ExPass 派生 range/date_type/start_time/end_time/ex，"
							+ "日期为 yyyy-MM-dd 字符串）。副作用：无（只读）。",
			operationId = "companys.datapass.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={total_count,list:[19 键行]}。"
								+ "本方法无业务失败分支（失败仅鉴权/参数类型/服务器错误形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysDataPassListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "申请列表（行 19 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":5,\"list\":[{"
															+ "\"pass_id\":10,\"company_id\":1,\"operator_id\":3,\"status\":1,"
															+ "\"is_closed\":0,\"reason\":\"客服需要联系会员\","
															+ "\"remarks\":\"同意，限本周\",\"create_time\":1700000000,"
															+ "\"approve_time\":1700003600,\"merchant_id\":0,"
															+ "\"rule\":\"8:00-18:00 1-5\",\"range\":\"8:00-18:00\",\"date_type\":1,"
															+ "\"start_time\":\"2023-11-15\",\"end_time\":\"2023-11-22\","
															+ "\"ex\":\"每周一到周五 8:00 到 18:00 有权限，生效时间：2023-11-15，结束时间：2023-11-22\","
															+ "\"login_name\":\"staff01\","
															+ "\"head_portrait\":\"https://cdn.example.com/images/avatar.jpg\","
															+ "\"operator_type\":\"staff\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"page/pageSize/start_time/end_time 非整数（含空串）：MethodArgumentTypeMismatchException →"
								+ " HTTP 400 平铺 {code:400,msg:\"参数类型错误: {name}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												summary = "start_time 非整数",
												value = "{\"code\":400,\"msg\":\"参数类型错误: start_time\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.datapass.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用；params JSON 解析失败已静默忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminAuth
	@Activated(routeAlias = "companys.datapass.list")
	@GetMapping(value = "/datapass", name = "敏感数据申请列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataPass(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（Integer；null/≤0 归 1；params JSON 的 page 覆盖；非整数 HTTP 400）", example = "1")
			@RequestParam(value = "page", required = false) Integer page,
			@Parameter(description = "每页条数（Integer；null/≤0 归 10；params JSON 的 page_size 覆盖；非整数 HTTP 400）", example = "10")
			@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(
					description = "分页 JSON 对象字符串（如 {\"page\":2,\"page_size\":20}；解析成功即覆盖 page/pageSize"
							+ "（内部非法/缺失归 1/10，负数原样）；解析失败保留 query 值）",
					example = "{\"page\":1,\"page_size\":10}")
			@RequestParam(value = "params", required = false) String params,
			@Parameter(description = "申请者登录名（trim 非空精确匹配 operators.login_name）", example = "staff01")
			@RequestParam(value = "login_name", required = false) String loginName,
			@Parameter(description = "审批状态（parseInt：0 未审批 / 1 同意 / 2 驳回；非数字静默忽略）", example = "1")
			@RequestParam(value = "status", required = false) String status,
			@Parameter(description = "创建时间下限（Unix 秒 Integer；与 end_time 均传且均非 0 才生效；非整数 HTTP 400）", example = "1700000000")
			@RequestParam(value = "start_time", required = false) Integer startTime,
			@Parameter(description = "创建时间上限（Unix 秒 Integer；同 start_time 规则）", example = "1700086400")
			@RequestParam(value = "end_time", required = false) Integer endTime) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");
		long operatorId = readPositiveLong(jwt, "operator_id", "无权访问该API,非法访问！");
		long merchantId = readMerchantIdOrZero(jwt);
		Object typeObj = jwt.get("operator_type");
		String operatorType = typeObj == null ? "" : typeObj.toString();

		Map<String, Object> data = operatorDataPassListService.listDataPass(
				companyId,
				merchantId,
				operatorId,
				operatorType,
				page,
				pageSize,
				params,
				loginName,
				status,
				startTime,
				endTime);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "敏感数据申请详情",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失经 unauthorized=true 包装 401001）。"
							+ " 路径 id trim 解析 Long，非数字报「数据不存在」（HTTP 200+422）；"
							+ "**按 pass_id 全局查询，不校验公司归属**；查无同文案。"
							+ " data=申请 16 固定键 + ExPass 派生 5 键（range/date_type/start_time/end_time/ex，日期 yyyy-MM-dd）"
							+ "+ operator_info：申请者账号 27 键（selectInfo 25 列剔 password + distributors/work_userid/role_data；"
							+ "shop_ids/distributor_ids JSON 解码；**账号查无时 operator_info=[]**）。"
							+ " distributors：按 distributor_ids 查店 created 倒序（formatStoreRow 80 键含 selfDeliveryRule/is_center=false）；"
							+ "caller=admin 且无 id 时取本公司前 100 店；含 id 0 或 caller=admin 时首插平台自营占位行"
							+ "（77 键变体，is_center=true，region/达达/闪送字段 null、无 source_from/merchant_name）。"
							+ " role_data=角色 8 键（permission JSON 解码）；work_userid=企微绑定首行。"
							+ " 副作用：无写库（@ShopLog 记录访问）。",
			operationId = "companys.datapass.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=详情 22 键（含 operator_info 嵌套）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（数据不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDataPassDetailSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（22 键；operator_info 含平台自营占位 + 门店行 + 角色）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pass_id\":10,\"company_id\":1,"
															+ "\"operator_id\":3,\"status\":1,\"is_closed\":0,"
															+ "\"reason\":\"客服需要联系会员\",\"remarks\":\"同意，限本周\","
															+ "\"create_time\":1700000000,\"approve_time\":1700003600,"
															+ "\"merchant_id\":0,\"rule\":\"8:00-18:00 1-5\",\"range\":\"8:00-18:00\","
															+ "\"date_type\":1,\"start_time\":\"2023-11-15\",\"end_time\":\"2023-11-22\","
															+ "\"ex\":\"每周一到周五 8:00 到 18:00 有权限，生效时间：2023-11-15，结束时间：2023-11-22\","
															+ "\"operator_info\":{\"operator_id\":3,\"mobile\":\"13800138000\","
															+ "\"login_name\":\"staff01\",\"operator_type\":\"staff\",\"company_id\":1,"
															+ "\"is_disable\":false,\"merchant_id\":0,"
															+ "\"distributor_ids\":[{\"distributor_id\":5}],\"shop_ids\":[],"
															+ "\"username\":\"张三\",\"head_portrait\":\"\","
															+ "\"regionauth_id\":0,\"contact\":\"\",\"split_ledger_info\":\"\","
															+ "\"adapay_open_account_time\":0,\"dealer_parent_id\":0,"
															+ "\"is_dealer_main\":false,\"is_merchant_main\":false,"
															+ "\"is_distributor_main\":false,\"passport_uid\":\"\","
															+ "\"shopex_bind_account\":\"\",\"eid\":\"\",\"created\":1700000000,"
															+ "\"updated\":1700086400,\"distributors\":[{\"distributor_id\":5,"
															+ "\"name\":\"示例门店\",\"is_center\":false,\"selfDeliveryRule\":{"
															+ "\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,"
															+ "\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0}]}}],"
															+ "\"work_userid\":\"\",\"role_data\":[{\"role_id\":2,\"company_id\":1,"
															+ "\"distributor_id\":5,\"role_name\":\"客服\",\"role_source\":\"custom\","
															+ "\"permission\":null,\"created\":1700000000,\"updated\":1700086400}]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非数字/查无（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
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
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.datapass.detail】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库/Redis 不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@ShopLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@AdminAuth
	@Activated(routeAlias = "companys.datapass.detail")
	@GetMapping(value = "/datapass/{id}", name = "敏感数据申请详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> fetchDataPassDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "审核 id（trim 解析 Long；非数字/查无报「数据不存在」HTTP 200+422；不校验公司归属）",
					required = true,
					example = "10")
			@PathVariable("id") String id) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		String callerOperatorType = jwt.get("operator_type") == null ? "" : jwt.get("operator_type").toString().trim();

		long passId;
		try {
			passId = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("数据不存在");
		}

		Map<String, Object> data = operatorDataPassDetailPort.fetchDataPassDetail(passId, callerOperatorType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "敏感数据日志",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + 控制器 Operator JWT（缺失「未登录」/company_id 异常经"
							+ " unauthorized=true 包装 401001）。operator_id **必填**：trim parseInt 且 >0，"
							+ "缺失/空白/非数字/≤0 报「操作员id必填」（HTTP 200+422）。"
							+ " page/pageSize null/≤0 归 1/**1000**（无上限）。"
							+ " 过滤 company_id+operator_id；create_time 倒序；total_count 分页 COUNT。"
							+ " **有记录但操作员查无/login_name 空白报「操作员不存在」（200+422）；无记录直接返回空 list 不校验**。"
							+ " 行 7 键：content=登录名+查看了+会员标识（URL query user_id 经 Kaquan Port）+页面名"
							+ "（path 中文映射，order.list.get 按 is_distribution/order_type 分店铺/实物/服务订单，未映射原样）。"
							+ " 副作用：无写库（@ShopLog 记录本次访问）。",
			operationId = "companys.datapass.log.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list:[7 键行]}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（操作员id必填 / 操作员不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDataPassLogListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "日志列表（行 7 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":8,\"list\":[{"
															+ "\"log_id\":20,\"company_id\":1,\"operator_id\":3,"
															+ "\"create_time\":1700086400,\"path\":\"order.info.get\","
															+ "\"url\":\"https://shop.example.com/api/v1/order/123?user_id=5\","
															+ "\"content\":\"staff01查看了订单详情\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（total_count=0，list=[]，不校验操作员）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-operator-required",
											summary = "operator_id 缺失/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"操作员id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-operator-not-found",
											summary = "有记录但操作员查无/登录名空白",
											value = "{\"data\":{\"message\":\"操作员不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"page/pageSize 非整数（含空串）：MethodArgumentTypeMismatchException →"
								+ " HTTP 400 平铺 {code:400,msg:\"参数类型错误: {name}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												summary = "page 非整数",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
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
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【companys.datapass.log.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@Activated(routeAlias = "companys.datapass.log.list")
	@GetMapping(value = "/datapasslog", produces = MediaType.APPLICATION_JSON_VALUE, name = "敏感数据日志")
	public ApiResult<Map<String, Object>> listDataPassLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "操作员 id（**必填**：trim parseInt 且 >0；缺失/空白/非数字/≤0 报「操作员id必填」HTTP 200+422）",
					required = true,
					example = "3")
			@RequestParam(value = "operator_id", required = false) String operatorIdRaw,
			@Parameter(description = "页码（Integer；null/≤0 归 1；非整数 HTTP 400 参数类型错误）", example = "1")
			@RequestParam(value = "page", required = false) Integer page,
			@Parameter(description = "每页条数（Integer；null/≤0 归 1000，无上限；非整数 HTTP 400）", example = "1000")
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readPositiveLong(jwt, "company_id", "无权访问该API,非法访问！");

		if (operatorIdRaw == null || !StringUtils.hasText(operatorIdRaw.trim())) {
			throw new BadRequestException("操作员id必填");
		}
		int operatorIdInt;
		try {
			operatorIdInt = Integer.parseInt(operatorIdRaw.trim());
			if (operatorIdInt <= 0) {
				throw new BadRequestException("操作员id必填");
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException("操作员id必填");
		}

		int p = page != null && page > 0 ? page : 1;
		int ps = pageSize != null && pageSize > 0 ? pageSize : 1000;

		Map<String, Object> data =
				operatorDataPassLogQueryService.listDataPassLog(companyId, operatorIdInt, p, ps);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "获取操作员信息",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（本路径不在 PosJwtPathWhitelist，POS 不可达；OperatorJwtAuthenticationFilter 与"
							+ " AdminAuthInterceptor 均适用）。claims 缺失 → 401；company_id 缺失/≤0/非数值 →"
							+ " 401（unauthorized=true 包装为固定英文句 + code=401001）。"
							+ " 入参：operator_id 为兼容保留参数，服务端忽略（身份取自 JWT operator_id）；"
							+ "is_app 弱真值（Boolean true / 非 0 数值 / 字符串 \"1\"・\"true\"；字符串 \"2\" 为假）；"
							+ "country_code 语言标签（缺省 zh-CN；本接口不读 Accept-Language）。"
							+ " data 按 JWT source 分两支：salesperson_workwechat → 导购信息"
							+ "（端口缺省 NoOp 恒空，data 仅 {logintype}；http-enabled=true 时签名 POST 营销中心"
							+ " basics.salesperson.info，mobile 脱敏 138******00，失败/未找到回落仅 logintype）；"
							+ "其余 → 账号行原始列 + 8 键 null 占位（eid/passport_uid/shopex_bind_account/head_portrait/"
							+ "contact/adapay_open_account_time/dealer_parent_id/distributor_ids）+ logintype（JWT claim，"
							+ "缺省 admin）；password 非空即移除；supplier 追加 supplier_check_status；"
							+ "country_code 命中翻译行时替换 username/contact/split_ledger_info 并追加 *_lang 映射；"
							+ "is_app 真值追加 distributors（店铺行 + 平台自营变体）/work_userid/role_data，"
							+ "否则仅本地解码 shop_ids/distributor_ids JSON。"
							+ " 失败面：无业务 422 分支、无 @Activated；401（拦截器 Dingo + 控制器包装）、"
							+ "403（拦截器会话/激活校验）、500 兜底。"
							+ " 副作用：全读取（operators/roles/rel/distributor 库 + Redis 自配送配置）；"
							+ "@ShopLog 对 GET 跳过，不写操作日志；salesperson HTTP 分支为第三方签名调用；无写库。",
			operationId = "companys.operator.getinfo.get",
			parameters = {
				@Parameter(
						name = "country_code",
						description =
								"语言标签（缺省 zh-CN；命中 outside_item_multi_lang_mod_lang_* 翻译行时替换"
										+ " username/contact/split_ledger_info 并追加 *_lang 映射；本接口不读 Accept-Language）",
						example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success；data 按 JWT source 分支："
								+ "salesperson_workwechat → 导购信息（NoOp/失败时仅 logintype）；"
								+ "其余 → 账号行 + 占位 + logintype（+ supplier_check_status / *_lang / is_app 富化条件键）。"
								+ "本接口无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysOperatorGetInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "普通账号（非 is_app；password 已移除，8 占位键齐全）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"operator_id\":3,"
															+ "\"company_id\":100,\"mobile\":\"13800000000\","
															+ "\"login_name\":\"staff01\",\"operator_type\":\"staff\","
															+ "\"is_disable\":false,\"merchant_id\":0,\"username\":\"店员甲\","
															+ "\"head_portrait\":\"\",\"regionauth_id\":0,\"contact\":\"\","
															+ "\"split_ledger_info\":\"\",\"adapay_open_account_time\":\"\","
															+ "\"dealer_parent_id\":\"0\",\"is_dealer_main\":false,"
															+ "\"is_merchant_main\":false,\"is_distributor_main\":false,"
															+ "\"passport_uid\":\"\",\"shopex_bind_account\":\"\",\"eid\":\"\","
															+ "\"created\":1764000000,\"updated\":1764500000,"
															+ "\"distributor_ids\":[],\"shop_ids\":[],\"logintype\":\"staff\"}}"),
									@ExampleObject(
											name = "success-app",
											summary = "is_app=1 admin（distributors 含平台自营行 + role_data，示例节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"operator_id\":3,"
															+ "\"company_id\":100,\"operator_type\":\"admin\","
															+ "\"logintype\":\"admin\",\"distributor_ids\":[{\"distributor_id\":0}],"
															+ "\"work_userid\":\"\",\"role_data\":[{\"role_id\":12,"
															+ "\"company_id\":100,\"distributor_id\":0,\"role_name\":\"普通员工\","
															+ "\"role_source\":\"platform\","
															+ "\"permission\":{\"shopmenu_alias_name\":[\"index\"]},"
															+ "\"created\":1764000000,\"updated\":1764500000}],"
															+ "\"distributors\":[{\"distributor_id\":0,\"company_id\":100,"
															+ "\"name\":\"平台自营\",\"store_name\":\"平台自营\",\"is_center\":true},"
															+ "{\"distributor_id\":129,\"company_id\":100,\"name\":\"示例门店\","
															+ "\"store_name\":\"示例门店\",\"shop_code\":\"S129\",\"is_center\":false,"
															+ "\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,"
															+ "\"freight_fee\":0,\"rule\":[{\"selected\":false,\"full\":0,"
															+ "\"freight_fee\":0},{\"selected\":false,\"full\":0,"
															+ "\"freight_fee\":0}]}}]}}"),
									@ExampleObject(
											name = "success-salesperson-noop",
											summary = "salesperson_workwechat（NoOp 缺省 / 远端失败：仅 logintype）",
											value =
													"{\"code\":200,\"msg\":\"success\","
															+ "\"data\":{\"logintype\":\"salesperson_workwechat\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "claims 缺失或 company_id 缺失/≤0 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "claims 缺 company_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；含 DB/Redis 意外异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@ShopLog
	@AdminAuth
	@GetMapping(value = "/operator/getinfo", produces = MediaType.APPLICATION_JSON_VALUE, name = "获取操作员信息")
	public ApiResult<Map<String, Object>> getUserData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							name = "operator_id",
							description = "兼容保留参数，服务端忽略（操作员身份取自 JWT operator_id）",
							schema = @Schema(type = "string"))
					@RequestParam(value = "operator_id", required = false) String ignoredOperatorId,
			@Parameter(
							name = "is_app",
							description =
									"App 详情富化开关（弱真值：Boolean true / 非 0 数值 / 字符串 \"1\"・\"true\"；"
											+ "字符串 \"2\" 为假）。真值追加 distributors/work_userid/role_data",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(value = "is_app", required = false) String isAppRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> data = operatorGetUserDataService.getUserData(request, isAppRaw);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "获取oauth登录链接",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，不读 Operator JWT（登录前获取 OAuth 授权链接）。"
							+ "无显式入参。纯配置拼接 URL（OperatorShopexOAuthAuthorizeUrlService.buildAuthorizeUrl）："
							+ "基址 common.openapi-shopex-url（缺省 https://openapi.shopex.cn，去尾部斜杠）+ /oauth/authorize，"
							+ "query 固定键（值 URL 编码）：response_type=code、client_id（仅"
							+ " ecshopx.thirdparty.prism-core.app-key 非空白时出现）、"
							+ "redirect_uri={common.shop-admin-url}iframeLogin、view=ydsaas_iframe_login、"
							+ "reg=ydsaas_login、direct_reg_uri={common.shop-admin-url}。"
							+ "成功 data 恒 {url}。副作用：无。无业务失败分支。",
			operationId = "companys.operator.authorizeurl.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={url}（完整 OAuth 授权链接）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														CompanysOperatorAuthorizeUrlSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "授权链接（含 client_id）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":"
																+ "\"https://openapi.shopex.cn/oauth/authorize?response_type=code"
																+ "&client_id=prism-app-key"
																+ "&redirect_uri=https%3A%2F%2Fshopadmin.example.com%2FiframeLogin"
																+ "&view=ydsaas_iframe_login&reg=ydsaas_login"
																+ "&direct_reg_uri=https%3A%2F%2Fshopadmin.example.com%2F\"}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（纯字符串拼接无 IO，本分支仅兜底意外异常）。本接口公开且无业务校验，无 401/403/422 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/authorizeurl", name = "获取oauth登录链接")
	public ResponseEntity<ApiResult<Map<String, String>>> getOuthorizeurl() {
		String url = operatorShopexOAuthAuthorizeUrlService.buildAuthorizeUrl();
		return ResponseEntity.ok(ApiResult.ok(Map.of("url", url)));
	}

	@Operation(
			summary = "获取oauth登出链接",
			description =
					"**公开接口**：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 显式排除"
							+ " GET /api/v1/operator/oauth/logout（登录前/登出获取 OAuth 链接）；security 置空（[]）。"
							+ " 无显式入参。纯配置拼接 URL（OperatorShopexOAuthAuthorizeUrlService.buildOauthLogoutUrl）："
							+ "基址 common.openapi-shopex-url（缺省 https://openapi.shopex.cn，去尾部斜杠）+ /oauth/logout"
							+ "?redirect_uri=URLEncode(common.shop-admin-url + \"login\")。"
							+ " 成功 data 恒 {url}。副作用：无。无业务失败分支（无 401/403/422 形态），仅 500 兜底。",
			operationId = "companys.operator.oauth.logout.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={url}（完整 OAuth 登出链接）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysOperatorOauthLogoutSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "登出链接（redirect_uri 指向 shop-admin login）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":"
																+ "\"https://openapi.shopex.cn/oauth/logout?redirect_uri="
																+ "https%3A%2F%2Fshopadmin.example.com%2Flogin\"}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案"
								+ "（纯字符串拼接无 IO，本分支仅兜底意外异常）。本接口公开且无业务校验，无 401/403/422 形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/operator/oauth/logout", name = "获取oauth登出链接")
	public ResponseEntity<ApiResult<Map<String, String>>> getOauthLogouturl() {
		String url = operatorShopexOAuthAuthorizeUrlService.buildOauthLogoutUrl();
		return ResponseEntity.ok(ApiResult.ok(Map.of("url", url)));
	}
}
