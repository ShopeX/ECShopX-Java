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

package cn.shopex.ecshopx.wechat.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.promotions.port.WxaNewTmplListPort;
import cn.shopex.ecshopx.common.wechat.WxappCommonSettingFacade;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.wechat.service.WxappOAuthGetOpenIdService;
import cn.shopex.ecshopx.wechat.service.WxappOAuthRedirectUrlService;
import cn.shopex.ecshopx.wechat.service.WxappOauthLoginAuthorizeService;
import cn.shopex.ecshopx.wechat.service.WxappOpenIdUnionidService;
import cn.shopex.ecshopx.wechat.service.WxappGetByShareIdService;
import cn.shopex.ecshopx.wechat.service.WxappShareSettingService;
import cn.shopex.ecshopx.wechat.service.WxappWxaUrlLinkService;
import cn.shopex.ecshopx.wechat.service.WxappWxaUrlSchemeService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaCartremindSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappMemberCenterSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPageParamsSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPagestemplateBaseinfoService;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontCartremindSettingBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontCommonSettingBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontGetByShareIdBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontGetByShareIdBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontGetOpenidBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontGetOpenidUnionidBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontGetOpenidUnionidFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontMemberCenterSettingBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontNewTemplateBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthAuthorizeBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthAuthorizeFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthAuthorizeRespDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthLoginCheckBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthLoginCheckFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthLoginCheckRespDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthOpenIdBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthOpenIdFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthRedirectUrlBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthRedirectUrlBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontOauthValidBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPageParamsSettingBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPageParamsSettingFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPagestemplateBaseinfoBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPagestemplateMembercenterBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPromotionArticlesBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPromotionArticlesFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPromotionArticlesInfoBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontShareSettingBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontShareSettingFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontWxaUrlLinkBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontWxaUrlLinkFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontWxaUrlLinkRespDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontWxaUrlSchemaFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontWxaUrlSchemaRespDoc;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPromotionArticlesService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-微信小程序", description = "H5/wxapp 微信授权、分享、装修与推广文章等查询")
@RestController("wechatFrontV1Wxapp")
@RequestMapping("/api/v1/h5app")
public class WxappController {

	private final WxappOauthLoginAuthorizeService wxappOauthLoginAuthorizeService;
	private final WxappOAuthGetOpenIdService wxappOAuthGetOpenIdService;
	private final WxappOAuthRedirectUrlService wxappOAuthRedirectUrlService;
	private final WxappOpenIdUnionidService wxappOpenIdUnionidService;
	private final WxappShareSettingService wxappShareSettingService;
	private final WxappWxaUrlLinkService wxappWxaUrlLinkService;
	private final WxappWxaUrlSchemeService wxappWxaUrlSchemeService;
	private final WxappPromotionArticlesService wxappPromotionArticlesService;
	private final WxaCartremindSettingService wxaCartremindSettingService;
	private final WxappCommonSettingFacade wxappCommonSettingFacade;
	private final WxappGetByShareIdService wxappGetByShareIdService;
	private final WxappMemberCenterSettingService wxappMemberCenterSettingService;
	private final WxaNewTmplListPort wxaNewTmplListPort;
	private final WxappPageParamsSettingService wxappPageParamsSettingService;
	private final WxappPagestemplateBaseinfoService wxappPagestemplateBaseinfoService;

	public WxappController(
			WxappOauthLoginAuthorizeService wxappOauthLoginAuthorizeService,
			WxappOAuthGetOpenIdService wxappOAuthGetOpenIdService,
			WxappOAuthRedirectUrlService wxappOAuthRedirectUrlService,
			WxappOpenIdUnionidService wxappOpenIdUnionidService,
			WxappShareSettingService wxappShareSettingService,
			WxappWxaUrlLinkService wxappWxaUrlLinkService,
			WxappWxaUrlSchemeService wxappWxaUrlSchemeService,
			WxappPromotionArticlesService wxappPromotionArticlesService,
			WxaCartremindSettingService wxaCartremindSettingService,
			WxappCommonSettingFacade wxappCommonSettingFacade,
			WxappGetByShareIdService wxappGetByShareIdService,
			WxappMemberCenterSettingService wxappMemberCenterSettingService,
			WxaNewTmplListPort wxaNewTmplListPort,
			WxappPageParamsSettingService wxappPageParamsSettingService,
			WxappPagestemplateBaseinfoService wxappPagestemplateBaseinfoService) {
		this.wxappOauthLoginAuthorizeService = wxappOauthLoginAuthorizeService;
		this.wxappOAuthGetOpenIdService = wxappOAuthGetOpenIdService;
		this.wxappOAuthRedirectUrlService = wxappOAuthRedirectUrlService;
		this.wxappOpenIdUnionidService = wxappOpenIdUnionidService;
		this.wxappShareSettingService = wxappShareSettingService;
		this.wxappWxaUrlLinkService = wxappWxaUrlLinkService;
		this.wxappWxaUrlSchemeService = wxappWxaUrlSchemeService;
		this.wxappPromotionArticlesService = wxappPromotionArticlesService;
		this.wxaCartremindSettingService = wxaCartremindSettingService;
		this.wxappCommonSettingFacade = wxappCommonSettingFacade;
		this.wxappGetByShareIdService = wxappGetByShareIdService;
		this.wxappMemberCenterSettingService = wxappMemberCenterSettingService;
		this.wxaNewTmplListPort = wxaNewTmplListPort;
		this.wxappPageParamsSettingService = wxappPageParamsSettingService;
		this.wxappPagestemplateBaseinfoService = wxappPagestemplateBaseinfoService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "oauth登录校验",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；不解析 company，无 401）。"
							+ "**合并规则：query/form 同名键覆盖 body**。"
							+ "**appid 为 null/空串/\"0\" → 嵌入 422「缺少参数，登录失败！」**；"
							+ "**code 键缺失/为 null/trim 后空 → 嵌入 400 + 400001**"
							+ "「当前公众号或小程序未绑定或已解绑，请重新授权」；"
							+ "appid 查无密钥、微信 jscode2session 业务错误同该文案；"
							+ "无 openid → **嵌入 400 + 400001**「小程序信息错误，请联系供应商！」。"
							+ "随后按 openid 查 unionid 并调 accessTokenSweep："
							+ "Redis 键不存在/非法 JSON → 422「授权失败」；已过 exp → 422「授权码已过期」；"
							+ "状态非 0 → 422「授权码已被使用」；"
							+ "**无 unionid 或无会员关联 → 返回 status=false（不报错）**。"
							+ "**响应为裸 {\"data\":{\"status\":bool}}，无 code/msg**；"
							+ "**status 是真实布尔结果**（与 authorize 端点恒 true 不同）。"
							+ "**副作用**：调用微信 jscode2session；把 Redis 授权码状态 0→1 并写 union_id（保留 TTL）。",
			operationId = "h5app.wxapp.oauthlogin",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "oauth 登录校验入参（appid/code/token；**query/form 覆盖 body**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFrontOauthLoginCheckBodyDoc.class),
											examples =
													@ExampleObject(
															name = "oauthlogin-check",
															value =
																	"{\"appid\":\"wx1234567890abcdef\","
																			+ "\"code\":\"081Kj0Ga1rXXXX\","
																			+ "\"token\":\"b1f2c3d4e5\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序 appid（**覆盖 body**；null/空串/\"0\" → 嵌入 422）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "code", required = false,
						description = "wx.login 的 code（**覆盖 body**；缺失/空白 → 嵌入 400 + 400001）",
						example = "081Kj0Ga1rXXXX", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "token", required = false,
						description = "授权码 token（**覆盖 body**；缺省空串）",
						example = "b1f2c3d4e5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{status}}**（真实布尔）。"
								+ "失败同 200：{data:{message,status_code:422}} 或 {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontOauthLoginCheckRespDoc.class,
									WechatFrontOauthLoginCheckFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-true",
											summary = "已登记扫码（状态 0→1）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-false",
											summary = "无 unionid 或无会员关联（不报错）",
											value = "{\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "appid 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少参数，登录失败！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "授权码已过期（嵌入 422）",
											value = "{\"data\":{\"message\":\"授权码已过期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "code 缺失 / 未绑定 / 微信业务错误（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\","
															+ "\"code\":400001,\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/wxapp/oauthlogin", name = "oauth登录校验")
	public ResponseEntity<Map<String, Object>> checkOauthLogin(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		boolean status = wxappOauthLoginAuthorizeService.checkOauthLogin(
				request, body == null ? Collections.emptyMap() : body);
		return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("status", status)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "openid与unionid",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**带非空 H5 claims 时直接返回 claims.open_id / claims.unionid，忽略 appid/code 且不调微信**；"
							+ "无 claims 才走参数分支。"
							+ "**合并规则：query/form 同名键覆盖 body**（先 body 后请求参数）。"
							+ "appid/code 缺失判定为 null/空串/**字面 \"0\"**（不 trim）→ 嵌入 400「缺少appid」/「缺少code」。"
							+ "按 appid 查 wechat_auth.authorizer_appsecret，为空或查无 → "
							+ "**嵌入 400 + 业务码 400001**「当前公众号或小程序未绑定或已解绑，请重新授权」；"
							+ "微信 jscode2session 返回业务错误同样命中该文案。"
							+ "**响应为裸 {\"data\":{openid,unionid}}，无 code/msg**；缺失一律空串。"
							+ "**副作用**：无 claims 分支调用微信 jscode2session；其余只读 DB。",
			operationId = "h5app.wxapp.getopenid",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "openid/unionid 入参（appid/code；**query/form 同名键覆盖 body**；带 claims 时忽略）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFrontGetOpenidBodyDoc.class),
											examples =
													@ExampleObject(
															name = "getopenid-body",
															value =
																	"{\"appid\":\"wx1234567890abcdef\","
																			+ "\"code\":\"081Kj0Ga1rXXXX0FkJGa1XXXXX1Kj0Gx\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/公众号 appid（**覆盖 body 同名键**；无 claims 时必填）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "code", required = false,
						description = "wx.login 的 code（**覆盖 body 同名键**；无 claims 时必填）",
						example = "081Kj0Ga1rXXXX0FkJGa1XXXXX1Kj0Gx", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**裸 {data:{openid,unionid}}**。"
								+ "失败同 200：{data:{message,status_code:400[,code:400001]}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontGetOpenidUnionidBodyDoc.class,
									WechatFrontGetOpenidUnionidFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "jscode2session 命中",
											value =
													"{\"data\":{\"openid\":\"oABC1234567890\","
															+ "\"unionid\":\"oUNION1234567890\"}}"),
									@ExampleObject(
											name = "success-no-unionid",
											summary = "未绑定开放平台：unionid 为空串",
											value = "{\"data\":{\"openid\":\"oABC1234567890\",\"unionid\":\"\"}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "缺少 code（嵌入 400，无业务码）",
											value = "{\"data\":{\"message\":\"缺少code\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定/已解绑（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\","
															+ "\"code\":400001,\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/wxapp/getopenid", name = "openid与unionid")
	public ResponseEntity<Map<String, Object>> getUserOpentIdAndUnionid(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> data = wxappOpenIdUnionidService.getUserOpentIdAndUnionid(request, body);
		return ResponseEntity.ok(wrapFrontDataEnvelope(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "微信登录跳转",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "按公司查公众号授权行：查无或 authorizer_appid 空白 → "
							+ "**嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」**。"
							+ "**is_direct≠0 → direct 模式**（app_id+secret）；否则 authorized 模式（URL 带 component_appid）。"
							+ "生成 **snsapi_base** 授权页 URL（随机 state、connect_redirect=1#wechat_redirect）。"
							+ "**url 缺省/空白不报错**，此时 redirect_url 为空串；appid 或平台 component_appid 缺失同样返回空串。"
							+ "**响应为裸 {\"data\":{\"redirect_url\":...}}，无 code/msg**。"
							+ "副作用：无（只读 DB/配置，纯 URL 拼接，不调用微信）。",
			operationId = "h5app.wxapp.oauth.getredirecturl",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "url", required = false,
						description = "授权完成后的回跳地址（**空白不报错，返回 redirect_url=\"\"**；非空时 trim 后 URL 编码）",
						example = "https://m.example.com/member", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{redirect_url}}**（可为空串）。"
								+ "失败同 200：{data:{message,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontOauthRedirectUrlBodyDoc.class,
									WechatFrontOauthRedirectUrlBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "第三方平台授权模式（带 component_appid）",
											value =
													"{\"data\":{\"redirect_url\":\"https://open.weixin.qq.com/connect/oauth2/"
															+ "authorize?appid=wx1234567890abcdef&redirect_uri="
															+ "https%3A%2F%2Fm.example.com%2Fmember&response_type=code"
															+ "&scope=snsapi_base&component_appid=wxCOMPONENT&state=uuid"
															+ "&connect_redirect=1#wechat_redirect\"}}"),
									@ExampleObject(
											name = "success-empty-url",
											summary = "url 空白 / appid 缺失（空串，不报错）",
											value = "{\"data\":{\"redirect_url\":\"\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（嵌入 400）",
											value =
													"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\","
															+ "\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/oauth/getredirecturl", name = "微信登录跳转")
	public ResponseEntity<Map<String, Object>> oauthRedirectUrl(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "url", required = false) String url) {
		long companyId = requireCompanyId(request);
		String redirectUrl = wxappOAuthRedirectUrlService.oauthRedirectUrl(companyId, url);
		return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("redirect_url", redirectUrl)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "获取openid",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "**code 为 null/空串/字面 \"0\" → 嵌入 422「缺少参数」**（在 company 解析之后）。"
							+ "流程：getWoaApp(companyId, weixin, touch) 取公众号上下文 → 调微信 sns/oauth2/access_token"
							+ "（第三方平台模式带 component）换 openid。"
							+ "**未绑定公众号**（getWoaApp 抛「公众号信息有误！」）→ 转 BadRequest → **嵌入 400**"
							+ "「当前账号未绑定公众号或小程序，请先授权绑定」；"
							+ "其余公众号配置错误 → 嵌入 422「公众号信息有误！」；"
							+ "微信非 2xx/网络异常 → 422「微信接口调用失败」；"
							+ "无 openid 且微信无 errmsg → 422「该账号不在店务应用可见范围内」；"
							+ "**errcode≠0 且 errmsg 非空时原样透传微信文案**（同为 422）。"
							+ "**响应为裸 {\"data\":{\"open_id\":...}}，无 code/msg**，成功时 open_id 恒非空。"
							+ "**副作用**：调用微信 OAuth 接口（外部 HTTP GET）。",
			operationId = "h5app.wxapp.oauth.getopenid",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "code", required = true,
						description = "公众号 OAuth 回调 code（**必填语义**；null/空串/\"0\" → 嵌入 422「缺少参数」）",
						example = "081Kj0Ga1rXXXX0FkJGa1XXXXX1Kj0Gx", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{open_id}}**。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontOauthOpenIdBodyDoc.class,
									WechatFrontOauthOpenIdFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"open_id\":\"oABC1234567890\"}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "code 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（**嵌入 400**）",
											value =
													"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\","
															+ "\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-visible",
											summary = "无 openid 且微信无 errmsg（嵌入 422）",
											value = "{\"data\":{\"message\":\"该账号不在店务应用可见范围内\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/oauth/getopenid", name = "获取openid")
	public ResponseEntity<Map<String, Object>> getOpenId(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "code", required = false) String code) {
		long companyId = requireCompanyId(request);
		String openId = wxappOAuthGetOpenIdService.getOpenId(companyId, code);
		if (!StringUtils.hasText(openId)) {
			throw new ResourceException("该账号不在店务应用可见范围内");
		}
		return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("open_id", openId)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "oauth授权",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；本方法不解析 company）。"
							+ "**合并规则：query/form 同名键覆盖 body**。"
							+ "**两条分支**：给出 openid/open_id（键存在且非 null）→ 直接用（open_id 空白回落 openid），不调微信；"
							+ "否则换票：**token/code/appid 任一键缺失或为 null → 嵌入 422「授权失败」**"
							+ "（键存在且非 null 时空串不触发），按 appid 查密钥调微信 jscode2session；"
							+ "微信业务错误 → **嵌入 400 + 400001**「当前公众号或小程序未绑定或已解绑，请重新授权」；"
							+ "无 openid → 422「小程序信息错误，请联系供应商！」。"
							+ "**请求 status 真值**（true/非 0 数字/非空非 \"0\" 字符串）→ 成功流程：要求 Redis 授权码状态为已扫码(1)，"
							+ "否则 422「授权码已被使用」；随后走 H5 登录编排签发 JWT 并写回 Redis（状态 2）；"
							+ "**假值 → 失败流程**（状态置 3）。Redis 键不存在/解析失败 → 422「授权失败」。"
							+ "**响应为裸 {\"data\":{\"status\":true}}，无 code/msg，status 恒 true**。"
							+ "**副作用**：更新 Redis member:oauth:login:{token}（保留 TTL）、签发登录 JWT、可能调用微信 jscode2session。",
			operationId = "h5app.wxapp.oauth.login.authorize",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "oauth 授权入参（token/status/openid|open_id/appid/code；**query/form 覆盖 body**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFrontOauthAuthorizeBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "authorize-openid",
														summary = "已知 openid：跳过换票",
														value =
																"{\"token\":\"b1f2c3d4e5\",\"status\":true,"
																		+ "\"openid\":\"oABC1234567890\","
																		+ "\"appid\":\"wx1234567890abcdef\"}"),
												@ExampleObject(
														name = "authorize-code",
														summary = "换票分支：token/code/appid 必须给出",
														value =
																"{\"token\":\"b1f2c3d4e5\",\"status\":true,"
																		+ "\"appid\":\"wx1234567890abcdef\","
																		+ "\"code\":\"081Kj0Ga1rXXXX\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "token", required = false,
						description = "授权码 token（**覆盖 body 同名键**；Redis 键 member:oauth:login:{token}）",
						example = "b1f2c3d4e5", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "授权结果（**覆盖 body**；真值走成功流程，假值走失败落库流程）",
						example = "true", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "openid", required = false,
						description = "微信 openid（**覆盖 body**；给出即跳过换票）",
						example = "oABC1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "open_id", required = false,
						description = "openid 别名（**覆盖 body**；优先于 openid）",
						example = "oABC1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序 appid（**覆盖 body**；换票分支必须给出）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "code", required = false,
						description = "wx.login 的 code（**覆盖 body**；换票分支必须给出）",
						example = "081Kj0Ga1rXXXX", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{status:true}}**。"
								+ "失败同 200：{data:{message,status_code:422}} 或 {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontOauthAuthorizeRespDoc.class,
									WechatFrontOauthAuthorizeFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-authorize",
											summary = "换票缺参 / 授权码不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"授权失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-used",
											summary = "授权码状态非已扫码（嵌入 422）",
											value = "{\"data\":{\"message\":\"授权码已被使用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "微信业务错误（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\","
															+ "\"code\":400001,\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/wxapp/oauth/login/authorize", name = "oauth授权")
	public ResponseEntity<Map<String, Object>> authorizeOauthLogin(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		wxappOauthLoginAuthorizeService.authorizeOauthLogin(request, body == null ? Collections.emptyMap() : body);
		return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("status", Boolean.TRUE)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "oauth校验",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；**不解析 company，无 401**）。"
							+ "**无 body、无 HttpServletRequest 依赖**，只读 query token。"
							+ "数据源 Redis member:oauth:login:{token}（token 为 null 用空串拼键）。"
							+ "**响应为裸 {\"data\":{status,msg[,token]}}，无 code/msg 外层**；"
							+ "status/msg 恒在，**token 仅 status=2 时出现**（Redis 缺失则 null）。"
							+ "**状态机**：0 待扫码 / 1 已扫码 / 2 登录成功 / 3 未授权 / "
							+ "**4 验证过期（仅已过 exp 且状态仍为 0）** / 5 二维码信息出错"
							+ "（键缺失/非法 JSON/缺 status 或 exp/exp 不可解析/未知状态）。"
							+ "**本端点不抛业务错误**，异常路径一律 status=5 的成功响应。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.oauth.login.valid",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "token", required = false,
						description = "授权码 token（缺省时用空串拼 Redis 键，通常落到 status=5）",
						example = "b1f2c3d4e5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。**裸 {data:{status,msg[,token]}}**；所有异常路径均为 status=5。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontOauthValidBodyDoc.class),
								examples = {
									@ExampleObject(
											name = "success-login",
											summary = "status=2：附登录 JWT",
											value =
													"{\"data\":{\"status\":2,\"msg\":\"登录成功\","
															+ "\"token\":\"eyJhbGciOiJIUzI1NiJ9.example.token\"}}"),
									@ExampleObject(
											name = "success-scanned",
											summary = "status=1：已扫码待确认（无 token 键）",
											value = "{\"data\":{\"status\":1,\"msg\":\"扫描成功\"}}"),
									@ExampleObject(
											name = "success-expired",
											summary = "status=4：已过期且仍待扫码",
											value = "{\"data\":{\"status\":4,\"msg\":\"验证过期\"}}"),
									@ExampleObject(
											name = "success-invalid",
											summary = "status=5：键缺失/非法 JSON/缺字段",
											value = "{\"data\":{\"status\":5,\"msg\":\"二维码信息出错\"}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/oauth/login/valid", name = "oauth校验")
	public ResponseEntity<Map<String, Object>> validOauthLogin(
			@RequestParam(value = "token", required = false) String token) {
		return ResponseEntity.ok(
				wrapFrontDataEnvelope(wxappOauthLoginAuthorizeService.validOauthLogin(token)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "小程序url链接",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。"
							+ "**合并规则：query/form 同名键覆盖 body**，只取 path/query/env_version。"
							+ "**三键均必填**：path 空白 → 嵌入 422「小程序页面路径必填」；"
							+ "query 为 null/空串/空 Map/空集合/空数组 → 422「进入小程序时的query必填」；"
							+ "env_version 缺失/空白/非 release|trial|develop → 422「请填写正确的小程序版本」。"
							+ "**query 发微信的实际取值**：Map 按键排序编码、集合/数组按下标编码；"
							+ "**字符串/数字/布尔虽通过校验但发空 query**。"
							+ "appid 取 yykweishop 授权 appid 且须已绑定，否则 422「没有绑定小程序」。"
							+ "微信调用异常/响应空/JSON 非法 → **嵌入 400 + 400001**"
							+ "「当前公众号或小程序未绑定或已解绑，请重新授权」；errcode≠0 → 同形态透传 errmsg"
							+ "（errmsg 空时用「生成小程序 URL Link 失败」）。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg；data 是微信 generateUrlLink 响应整体透传**"
							+ "（errcode/errmsg/url_link 等）。"
							+ "**副作用**：调用微信 generateUrlLink（占用微信侧生成配额）。",
			operationId = "h5app.wxapp.urllink",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "URL Link 入参（path/query/env_version；**query/form 覆盖 body**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFrontWxaUrlLinkBodyDoc.class),
											examples =
													@ExampleObject(
															name = "urllink-body",
															value =
																	"{\"path\":\"pages/item/espier-detail\","
																			+ "\"query\":{\"id\":\"3001\"},"
																			+ "\"env_version\":\"release\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "path", required = false,
						description = "小程序页面路径（**覆盖 body**；必填语义，空白 → 嵌入 422）",
						example = "pages/item/espier-detail", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "query", required = false,
						description = "进入小程序的 query（**覆盖 body**；query 通道为字符串，"
								+ "通过校验但实际发空 query，需要真实 query 请用 JSON body 的对象/数组）",
						example = "id=3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "env_version", required = false,
						description = "小程序版本（**覆盖 body**；只接受 release/trial/develop）",
						example = "release",
						schema = @Schema(type = "string", allowableValues = {"release", "trial", "develop"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data}**（微信响应透传，含 url_link）。"
								+ "失败同 200：{data:{message,status_code:422}} 或 {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontWxaUrlLinkRespDoc.class,
									WechatFrontWxaUrlLinkFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"errcode\":0,\"errmsg\":\"ok\","
															+ "\"url_link\":\"https://wxaurl.cn/abcd1234\"}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "path 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面路径必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-env",
											summary = "env_version 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的小程序版本\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "微信调用失败（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\","
															+ "\"code\":400001,\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/wxapp/urllink", name = "小程序url链接")
	public ResponseEntity<Map<String, Object>> wxaUrlLink(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		Map<String, Object> full =
				WxappOpenIdUnionidService.mergeJsonBodyWithRequestParams(
						body == null ? Collections.emptyMap() : body, request);
		Map<String, Object> mergedParams = new LinkedHashMap<>();
		for (String k : List.of("path", "query", "env_version")) {
			mergedParams.put(k, full.get(k));
		}
		Map<String, Object> wechatData = wxappWxaUrlLinkService.wxaUrlLink(companyId, mergedParams);
		return ResponseEntity.ok(wrapFrontDataEnvelope(wechatData));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "小程序schema链接",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。"
							+ "**合并规则：query/form 同名键覆盖 body**，只取 path/query/env_version（**复用 urllink 的请求体契约**）。"
							+ "**三键均必填**：path 空白 → 422「小程序页面路径必填」；query 空值 → 422「进入小程序时的query必填」；"
							+ "env_version 非 release|trial|develop → 422「请填写正确的小程序版本」。"
							+ "**query 发微信的实际取值**：Map 按键排序编码、集合/数组按下标编码；字符串/数字/布尔通过校验但发空 query。"
							+ "appid 取 yykweishop 授权 appid 且须已绑定，否则 422「没有绑定小程序」。"
							+ "**与 urllink 的差异**：固定传 **expire_time = 当前秒 + 86400**（24 小时过期），"
							+ "微信返回字段是 **openlink**（weixin://dl/business/?t=...）而非 url_link。"
							+ "微信调用异常/响应空/JSON 非法 → **嵌入 400 + 400001**；errcode≠0 透传 errmsg"
							+ "（空时用「生成小程序 URL Scheme 失败」）。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg；data 为微信 generateScheme 响应整体透传**。"
							+ "**副作用**：调用微信 generateScheme（占用微信侧生成配额）。",
			operationId = "h5app.wxapp.urlschema",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "URL Scheme 入参（path/query/env_version；**与 urllink 同一契约**，query/form 覆盖 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFrontWxaUrlLinkBodyDoc.class),
											examples =
													@ExampleObject(
															name = "urlschema-body",
															value =
																	"{\"path\":\"pages/item/espier-detail\","
																			+ "\"query\":{\"id\":\"3001\"},"
																			+ "\"env_version\":\"release\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "path", required = false,
						description = "小程序页面路径（**覆盖 body**；必填语义，空白 → 嵌入 422）",
						example = "pages/item/espier-detail", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "query", required = false,
						description = "进入小程序的 query（**覆盖 body**；query 通道为字符串，通过校验但实际发空 query）",
						example = "id=3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "env_version", required = false,
						description = "小程序版本（**覆盖 body**；只接受 release/trial/develop）",
						example = "release",
						schema = @Schema(type = "string", allowableValues = {"release", "trial", "develop"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data}**（微信响应透传，含 openlink）。"
								+ "失败同 200：{data:{message,status_code:422}} 或 {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontWxaUrlSchemaRespDoc.class,
									WechatFrontWxaUrlSchemaFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"errcode\":0,\"errmsg\":\"ok\","
															+ "\"openlink\":\"weixin://dl/business/?t=abcd1234\"}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "path 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面路径必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定小程序（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有绑定小程序\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "微信调用失败（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\","
															+ "\"code\":400001,\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/wxapp/urlschema", name = "小程序schema链接")
	public ResponseEntity<Map<String, Object>> wxaUrlSchema(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		Map<String, Object> full =
				WxappOpenIdUnionidService.mergeJsonBodyWithRequestParams(
						body == null ? Collections.emptyMap() : body, request);
		Map<String, Object> mergedParams = new LinkedHashMap<>();
		for (String k : List.of("path", "query", "env_version")) {
			mergedParams.put(k, full.get(k));
		}
		Map<String, Object> wechatData = wxappWxaUrlSchemeService.wxaUrlSchema(companyId, mergedParams);
		return ResponseEntity.ok(wrapFrontDataEnvelope(wechatData));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "推广文章",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id**，"
							+ "三者都无正整数 → **真实 401**（固定英文文案）。无 body。"
							+ "**template_name 必填语义**：trim 后须为 pc/h5/app 或存在于 wxapp_template.key_name，"
							+ "否则（**含缺省/空白**）→ 嵌入 400「小程序模板不存在」。"
							+ "page_name 缺省 index；name 非空白时按配置名精确过滤；country_code 决定 params 语言分表覆盖。"
							+ "查询恒限定 **version=v1.0.0**，按 sort_by → id 升序；无命中 → data=[]。"
							+ "params 解码非对象 → 嵌入 422「装修配置格式无效」；"
							+ "goodsScroll/goodsGrid（data 非空）与 goodsGridTab（list 为容器）会富化商品键并按公司 base 设置加 merchant_status"
							+ "（OEM 数云模式不加）。"
							+ "**响应为裸 {\"data\":[...]}，无 code/msg**；行恒 6 键。"
							+ "**首行裁剪**：仅 data[0].params 为**数组**时移除其元素的 viewcontent 与 content；"
							+ "params 为对象或其余行不裁剪。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxa.promotion.articles",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；pc/h5/app 直通，其余须存在于模板表；缺省 → 嵌入 400）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "name", required = false,
						description = "配置名精确过滤（空白视为不过滤）",
						example = "promotionArticles", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_name", required = false,
						description = "页面标识（缺省 index；精确匹配）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（params 语言分表覆盖；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**属性与 claims 都缺失时的兜底来源**；仍取不到正整数 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:[...]}**（行恒 6 键，无命中为 []）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPromotionArticlesBodyDoc.class,
									WechatFrontPromotionArticlesFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中一行（params 为对象，不裁剪）",
											value =
													"{\"data\":[{\"id\":7001,\"template_name\":\"default\",\"company_id\":38,"
															+ "\"name\":\"promotionArticles\",\"page_name\":\"index\","
															+ "\"params\":{\"content\":\"<p>正文</p>\","
															+ "\"viewcontent\":\"<p>预览</p>\"}}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "装修配置解码非对象（嵌入 422）",
											value = "{\"data\":{\"message\":\"装修配置格式无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxa/promotion/articles", name = "推广文章")
	public ResponseEntity<Map<String, Object>> getPromotionArticles(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "template_name", required = false) String templateName,
			@RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "page_name", defaultValue = "index") String pageName,
			@RequestParam(name = "country_code", required = false) String countryCodeRaw) {
		long companyId = requireCompanyId(request);
		List<Map<String, Object>> list =
				wxappPromotionArticlesService.getPromotionArticles(
						companyId, templateName, name, pageName, countryCodeRaw);
		stripViewContentAndContentFromFirstSettingsParams(list);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", list);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "推广文章详情",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id**，"
							+ "都取不到正整数 → **真实 401**。无 body。"
							+ "template_name / name / page_name / country_code 语义与列表端点一致"
							+ "（**template_name 缺省或未知 → 嵌入 400「小程序模板不存在」**；version 恒 v1.0.0；"
							+ "params 解码非对象 → 嵌入 422「装修配置格式无效」）。"
							+ "**index 按首行 params 形态分流**：数组 → 整数下标（0 起）；"
							+ "对象 → 依次尝试原始字符串键、String.valueOf、整数键。"
							+ "**响应为裸 {\"data\": ...}，三形态**：列表无命中 → **[]**；"
							+ "取不到目标块（index 缺失/非整数/越界/键不存在/元素非对象/params 非容器）→ **null**；"
							+ "命中 → 目标块浅拷贝，**仅移除 viewcontent，保留 content**"
							+ "（列表端点是首行同时移除 viewcontent 与 content）。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxa.promotion.articles.info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；缺省或未知 → 嵌入 400「小程序模板不存在」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "index", required = false,
						description = "目标块定位（**params 为数组时是整数下标；为对象时是键名**；缺失/非法 → data=null）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "name", required = false,
						description = "配置名精确过滤（空白视为不过滤）",
						example = "promotionArticles", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_name", required = false,
						description = "页面标识（缺省 index；精确匹配）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（params 语言分表覆盖；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data}**（对象 / null / []）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPromotionArticlesInfoBodyDoc.class,
									WechatFrontPromotionArticlesFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中块（viewcontent 已移除，content 保留）",
											value = "{\"data\":{\"content\":\"<p>正文</p>\",\"title\":\"活动说明\"}}"),
									@ExampleObject(
											name = "success-null",
											summary = "index 缺失/越界/键不存在（**data 为 null**）",
											value = "{\"data\":null}"),
									@ExampleObject(
											name = "success-empty",
											summary = "列表本身无命中（**data 为 []**）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxa/promotion/articles/info", name = "推广文章详情")
	public ResponseEntity<Map<String, Object>> getPromotionArticlesInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "template_name", required = false) String templateName,
			@RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "page_name", defaultValue = "index") String pageName,
			@RequestParam(name = "index", required = false) String indexRaw,
			@RequestParam(name = "country_code", required = false) String countryCodeRaw) {
		long companyId = requireCompanyId(request);
		Object data =
				wxappPromotionArticlesService.getPromotionArticlesInfo(
						companyId, templateName, name, pageName, countryCodeRaw, indexRaw);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "页面参数配置",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；claims.user_id/distributor_id 参与富化）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "**data 双模式由 name 决定**：**name 缺省/空白/\"0\" → 聚合模式** {list,config}，"
							+ "**page_name 含 custom_ 且解析出有效 ID 时追加 share**；"
							+ "**name 为其它非空值 → 明细模式，data 直接是行数组**。"
							+ "page_name 缺省 index；**custom_ 后缀支持 salesperson / my / 数字 ID**，解析为 0 → {list:[],config:[]}；"
							+ "version 缺省 v1.0.0；country_code 缺省 zh-CN；distributor_id/regionauth_id 非数字宽松归 0。"
							+ "**template_name 缺省或未知 → 嵌入 400「小程序模板不存在」**；"
							+ "params 解码非对象 → 422「装修配置格式无效」；聚合模式自定义页查无 → 422「自定义页面不存在」。"
							+ "params 处理：商品组件富化；**is_open 松散为假（false/0/\"0\"）时 data 置 []**；"
							+ "**page_name=category 且 distributor_id>0 时首行 params.data 换成分类树**（节点追加 name/img）。"
							+ "**响应为裸 {\"data\": ...}，无 code/msg**；行恒 6 键。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pageparams.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "name", required = false,
						description = "组件名（**缺省/空白/\"0\" → 聚合模式**；其它值 → 精确过滤且 data 直接为数组）",
						example = "goodsScroll", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；缺省或未知 → 嵌入 400「小程序模板不存在」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_name", required = false,
						description = "页面标识（缺省 index；**custom_salesperson / custom_my / custom_{id}** 走自定义页解析）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（缺省/空白 → v1.0.0）",
						example = "v1.0.0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（非数字宽松归 0；**>0 且 page_name=category 时首行 data 换分类树**）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（非数字宽松归 0；用于 custom_my 页面解析）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（params 与自定义页语言覆盖；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data}**（聚合模式 {list,config[,share]}；明细模式行数组）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPageParamsSettingBodyDoc.class,
									WechatFrontPageParamsSettingFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-aggregate",
											summary = "聚合模式（name 缺省）",
											value =
													"{\"data\":{\"list\":[{\"id\":7001,\"template_name\":\"default\","
															+ "\"company_id\":38,\"name\":\"goodsScroll\",\"page_name\":\"index\","
															+ "\"params\":{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐\"},"
															+ "\"data\":[]}}],\"config\":[{\"name\":\"goodsScroll\","
															+ "\"base\":{\"title\":\"推荐\"},\"data\":[]}]}}"),
									@ExampleObject(
											name = "success-detail",
											summary = "明细模式（name=goodsScroll）：**data 直接是数组**",
											value =
													"{\"data\":[{\"id\":7001,\"template_name\":\"default\",\"company_id\":38,"
															+ "\"name\":\"goodsScroll\",\"page_name\":\"index\",\"params\":{}}]}"),
									@ExampleObject(
											name = "success-custom-share",
											summary = "聚合 + custom_my：追加 share",
											value =
													"{\"data\":{\"list\":[],\"config\":[],\"share\":{\"id\":88,"
															+ "\"template_name\":\"default\",\"company_id\":38,"
															+ "\"regionauth_id\":0,\"page_name\":\"我的页面\","
															+ "\"page_description\":\"\",\"page_share_title\":\"快来看看\","
															+ "\"page_share_desc\":\"\",\"page_share_imageUrl\":\"\","
															+ "\"is_open\":1,\"page_type\":\"my\"}}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/pageparams/setting", name = "页面参数配置")
	public ResponseEntity<Map<String, Object>> getParamByTempName(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "template_name", required = false) String templateName,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "page_name", required = false) String pageName,
			@RequestParam(value = "version", required = false) String version,
			@RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@RequestParam(value = "regionauth_id", required = false) String regionauthIdRaw,
			@RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyId(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		long distributorId = parsePositiveLongOrZero(distributorIdRaw);
		long regionauthId = parsePositiveLongOrZero(regionauthIdRaw);
		long jwtDistributorId = parsePositiveLongOrZero(claims.get("distributor_id"));
		String locale = (countryCode == null || countryCode.isBlank()) ? "zh-CN" : countryCode.trim();
		Object payload =
				wxappPageParamsSettingService.getParamByTempName(
						companyId,
						userId,
						templateName,
						name,
						pageName,
						version,
						distributorId,
						regionauthId,
						locale,
						jwtDistributorId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "分享设置",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "数据源 **Redis shareSetting:{company_id}**，结构 {语言标签:{场景键:{title,desc,imageUrl}}}；"
							+ "取 country_code（缺省 zh-CN）切片下 **shareindex（缺省 index）** 场景。"
							+ "**命中场景 → 场景对象键原样透传**；键缺失/非法 JSON/语言切片缺失/场景非对象 → "
							+ "**默认 {title:\"\",desc:\"\",imageUrl:\"\"}**。"
							+ "保存端场景键：index / planting / itemlist / group / seckill / coupon（其它值回落默认）。"
							+ "**服务未配置多语言列表 → 嵌入 422「不存在的多语言配置…」**（先于 Redis 读取）。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg**。副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.share.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shareindex", required = false,
						description = "分享场景键（缺省 index；未配置的场景回落默认三键空串）",
						example = "index",
						schema = @Schema(type = "string", defaultValue = "index",
								allowableValues = {"index", "planting", "itemlist", "group", "seckill", "coupon"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（取对应语言切片；缺省/空白 → zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{title,desc,imageUrl}}**（命中场景时按配置透传）。"
								+ "失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontShareSettingBodyDoc.class,
									WechatFrontShareSettingFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中 index 场景",
											value =
													"{\"data\":{\"title\":\"示例商城\",\"desc\":\"精选好物\","
															+ "\"imageUrl\":\"https://cdn.example.com/share.png\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置 / 非法 JSON / 场景缺失（三键空串）",
											value = "{\"data\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"}}"),
									@ExampleObject(
											name = "fail-lang-config",
											summary = "服务未配置多语言（嵌入 422）",
											value =
													"{\"data\":{\"message\":"
															+ "\"不存在的多语言配置,请检查 application.yml 中 langue.list 配置\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/share/setting", name = "分享设置")
	public ResponseEntity<Map<String, Object>> getShareSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@org.springframework.web.bind.annotation.RequestParam(name = "country_code", required = false) String countryCode,
			@org.springframework.web.bind.annotation.RequestParam(name = "shareindex", defaultValue = "index") String shareIndex) {
		long companyId = requireCompanyId(request);
		Map<String, Object> data = wxappShareSettingService.getFrontShareScene(companyId, countryCode, shareIndex);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	private static void stripViewContentAndContentFromFirstSettingsParams(List<Map<String, Object>> list) {
		if (list == null || list.isEmpty()) {
			return;
		}
		Map<String, Object> first = list.get(0);
		if (first == null) {
			return;
		}
		Object paramsObj = first.get("params");
		if (!(paramsObj instanceof List<?> rawList)) {
			return;
		}
		List<Object> newList = new ArrayList<>();
		for (Object el : rawList) {
			if (el instanceof Map<?, ?> m) {
				LinkedHashMap<String, Object> copy = new LinkedHashMap<>();
				for (Map.Entry<?, ?> e : m.entrySet()) {
					copy.put(String.valueOf(e.getKey()), e.getValue());
				}
				copy.remove("viewcontent");
				copy.remove("content");
				newList.add(copy);
			} else {
				newList.add(el);
			}
		}
		first.put("params", newList);
	}

	private static LinkedHashMap<String, Object> wrapFrontDataEnvelope(Map<String, Object> data) {
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return body;
	}

	/**
	 * Query 字符串判定：null、空串或完全等于 "0" 时返回 true（短路返回空列表）；不对入参 trim。
	 */
	private static boolean isAbsentOrZeroLikeString(String s) {
		if (s == null) {
			return true;
		}
		if (s.isEmpty()) {
			return true;
		}
		return "0".equals(s);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "订阅消息模板",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**短路空态先于 company 校验**：source_type 或 temp_name 为 null/空串/字面 \"0\"（**不 trim**）→ "
							+ "直接返回 {\"data\":{\"template_id\":[]}}；否则 company 依次取属性 → claims → 请求参数，都无 → **真实 401**。"
							+ "查询：company_id + template_name=temp_name + is_open=true + "
							+ "scenes_name ∈ source_type 映射集合（未知 source_type → []）。"
							+ "**source_type 允许值**：logistics_order / ziti_order / after_refund / activity / member / "
							+ "coupon / goods / member_signin（各自映射到固定 scenes，见 schema 描述）。"
							+ "**响应为裸 {\"data\":{\"template_id\":[...]}}，无 code/msg**；无命中 → []。"
							+ "本方法无参数/业务失败分支（缺参走空态而非报错）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.newtemplate",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "source_type", required = false,
						description = "来源类型（**null/空串/\"0\" → 空态短路**；未知值 → template_id=[]）",
						example = "logistics_order",
						schema = @Schema(type = "string", allowableValues = {
							"logistics_order", "ziti_order", "after_refund", "activity", "member",
							"coupon", "goods", "member_signin"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "temp_name", required = false,
						description = "小程序模板标识（**null/空串/\"0\" → 空态短路**；否则精确匹配 template_name）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；短路空态时不校验）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。**裸 {data:{template_id:[...]}}**（短路/未知类型/无命中均为 []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontNewTemplateBodyDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "物流订单场景命中两个模板",
											value =
													"{\"data\":{\"template_id\":[\"tmplAAA111\",\"tmplBBB222\"]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "缺参短路 / 未知 source_type / 无命中",
											value = "{\"data\":{\"template_id\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：非短路分支且属性/claims/参数都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/newtemplate", name = "订阅消息模板")
	public ResponseEntity<Map<String, Object>> getWxaNewTmpl(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "source_type", required = false) String sourceType,
			@RequestParam(name = "temp_name", required = false) String tempName,
			@RequestParam(name = "presale_type", required = false) String presaleType) {
		if (isAbsentOrZeroLikeString(sourceType) || isAbsentOrZeroLikeString(tempName)) {
			return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("template_id", List.of())));
		}
		long companyId = requireCompanyId(request);
		List<String> ids =
				wxaNewTmplListPort.listTemplateIds(companyId, sourceType, tempName, presaleType);
		return ResponseEntity.ok(wrapFrontDataEnvelope(Map.of("template_id", ids)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "会员中心参数",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；claims.user_id 会写入各页面 params）。"
							+ "**company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id**，都无 → **真实 401**。"
							+ "**template_name 缺省或未知 → 嵌入 400「小程序模板不存在」**（pc/h5/app 直通，其余查模板表）；"
							+ "version 缺省/空白 → v1.0.0；country_code 缺省 zh-CN。"
							+ "查询固定三个页面：member_center_setting / member_center_redirect_setting / "
							+ "member_center_menu_setting（sort_by → id 升序）；params 解码非对象 → 嵌入 422「装修配置格式无效」。"
							+ "**响应为裸 {\"data\":{\"list\":[{\"params\":{\"data\":{...}}}]}}**："
							+ "**list 恒 1 元素**，最内层 data 是三页面 params.data **按顺序合并**（同名键后者覆盖）；"
							+ "**缺 member_center_menu_setting 行时补 9 个布尔菜单开关（全 true）**。"
							+ "各页面 params 另写入 user_id/distributor_id=0/e_activity_id 缺省 0，但**不出现在最内层 data**。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.membercenter.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；缺省或未知 → 嵌入 400「小程序模板不存在」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（缺省/空白 → v1.0.0）",
						example = "v1.0.0", schema = @Schema(type = "string", defaultValue = "v1.0.0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（params 语言分表覆盖；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**裸 {data:{list:[{params:{data:{...}}}]}}**（list 恒 1 元素）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontMemberCenterSettingBodyDoc.class,
									WechatFrontPromotionArticlesFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-default-menu",
											summary = "无菜单配置行：补 9 个默认开关",
											value =
													"{\"data\":{\"list\":[{\"params\":{\"data\":{"
															+ "\"ziti_order\":true,\"ext_info\":true,\"group\":true,"
															+ "\"boost_activity\":true,\"boost_order\":true,"
															+ "\"complaint\":true,\"activity\":true,\"recharge\":true,"
															+ "\"member_code\":true}}}]}}"),
									@ExampleObject(
											name = "success-merged",
											summary = "三页面合并（菜单开关被配置覆盖）",
											value =
													"{\"data\":{\"list\":[{\"params\":{\"data\":{"
															+ "\"ziti_order\":false,\"recharge\":false,"
															+ "\"member_code\":true}}}]}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "装修配置解码非对象（嵌入 422）",
											value = "{\"data\":{\"message\":\"装修配置格式无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/membercenter/setting", name = "会员中心参数")
	public ResponseEntity<Map<String, Object>> getMemberCenterParamByTempName(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "template_name", required = false) String templateName,
			@RequestParam(name = "version", defaultValue = "v1.0.0") String version,
			@RequestParam(name = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyId(request);
		long userId = parsePositiveLongOrZero(readH5AuthClaimsMap(request).get("user_id"));
		Map<String, Object> result =
				wxappMemberCenterSettingService.getMemberCenterParamByTempName(
						companyId, userId, templateName, version, countryCode);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", result);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "首页配置",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id**，"
							+ "都取不到正整数 → **真实 401**。无 body。"
							+ "country_code 仅用于积分名称的语言覆盖（缺省 zh-CN）。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg；data 恒 10 键**："
							+ "meiqia（美洽 4 键，含 6 端链接）、echat（一洽 2 键）、nostores_status、whitelist_status、"
							+ "distributor_param_status、disk_driver、point_rule_name、category_style、dmcrm_is_open、currency。"
							+ "各子块读 Redis 失败或非法 JSON 时**各自回落默认值**（不抛错）："
							+ "nostores/category_style 异常回落 false/category，白名单缺失 false，分类样式缺省 category，"
							+ "存储驱动 DISK_DRIVER > storage.driver > local。"
							+ "**currency 取公司默认汇率行，查无时会 INSERT 一条 CNY 默认行**（￥/rate 1/normal），"
							+ "响应省略 null 字段，rate 为整数时输出整数。"
							+ "**副作用**：默认货币缺失时的 INSERT；其余只读。",
			operationId = "h5app.wxapp.common.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（**仅影响 point_rule_name 的语言覆盖**；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。**裸 {data:{...}}**（恒 10 键；子块异常各自回落默认值）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontCommonSettingBodyDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认态（客服未开启、货币为默认 CNY）",
											value =
													"{\"data\":{\"meiqia\":{\"channel\":\"single\",\"meiqia_url\":{"
															+ "\"common\":\"\",\"wxapp\":\"\",\"h5\":\"\",\"app\":\"\","
															+ "\"aliapp\":\"\",\"pc\":\"\"},\"is_open\":false,"
															+ "\"is_distributor_open\":false},\"echat\":{\"is_open\":false,"
															+ "\"echat_url\":\"\"},\"nostores_status\":false,"
															+ "\"whitelist_status\":false,\"distributor_param_status\":false,"
															+ "\"disk_driver\":\"local\",\"point_rule_name\":\"积分\","
															+ "\"category_style\":\"category\",\"dmcrm_is_open\":false,"
															+ "\"currency\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
															+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
															+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-enabled",
											summary = "已开启美洽与白名单（节选）",
											value =
													"{\"data\":{\"meiqia\":{\"channel\":\"single\",\"meiqia_url\":{"
															+ "\"common\":\"https://example.com/meiqia\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},"
															+ "\"is_open\":true,\"is_distributor_open\":false},"
															+ "\"whitelist_status\":true,\"disk_driver\":\"oss\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/common/setting", name = "首页配置")
	public ResponseEntity<Map<String, Object>> getCommonSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyId(request);
		Map<String, Object> data = wxappCommonSettingFacade.getCommonSetting(companyId, countryCode);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "购物车提醒",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id**，"
							+ "都取不到正整数 → **真实 401**（固定英文文案）。**无其它 query、无 body**。"
							+ "数据源 **Redis Hash wxaCartremind:{company_id} 的 field {company_id}**；"
							+ "缺失/空白/非法 JSON → 默认 {is_open:false, remind_content:\"\"}。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg**；data 至少 2 键，"
							+ "is_open 恒布尔（数字非 0、字符串 true/1/yes 为真），remind_content 恒字符串；"
							+ "保存端写入的其它键原样透传。"
							+ "本方法无业务失败分支（参数错误与业务错误均不产生）。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.cartremind.setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**属性与 claims 都缺失时的兜底来源**；仍取不到正整数 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。**裸 {data:{is_open,remind_content}}**（未配置时为 false/空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontCartremindSettingBodyDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已开启提醒",
											value =
													"{\"data\":{\"is_open\":true,\"remind_content\":\"您有商品还未结算哦\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置 / 非法 JSON（默认值）",
											value = "{\"data\":{\"is_open\":false,\"remind_content\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/cartremind/setting", name = "购物车提醒")
	public ResponseEntity<Map<String, Object>> getCartremindSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireCompanyId(request);
		Map<String, Object> data = wxaCartremindSettingService.getCartremindSetting(companyId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "share_id参数",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**share_id 必填且先于 company 校验**：缺省/空白/字面 \"0\" → 嵌入 400「参数错误」。"
							+ "company 依次取 H5_COMPANY_ID 属性 → claims.company_id → 请求参数 company_id，都无 → **真实 401**。"
							+ "数据源 **Redis 键 {company_id}_{share_id}** 的分享载荷 JSON。"
							+ "**响应为裸 {\"data\": ...}，无 code/msg**；形态：键缺失/空串/解码为空对象 → **[]**；"
							+ "JSON 解析失败 → **null**；解码非对象 → 原样 JSON 值；对象 → 透传键 + 导购富化键。"
							+ "**导购富化**：载荷含非 null gu 时取 \"_\" 前段作 work_userid，调营销中心签名接口 "
							+ "basics.salesperson.info；非空则把 distributor_id/dtid/name 等合并到顶层，"
							+ "并追加 salespersonInfo（接口原始返回）与 distributorInfo（按 infodata.store_bn 命中的门店行）。"
							+ "**副作用**：调用外部营销中心 OpenAPI；其余只读 Redis/DB。",
			operationId = "h5app.wxapp.getbyshareid",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "share_id", required = true,
						description = "分享 ID（**必填**；缺省/空白/\"0\" → 嵌入 400「参数错误」；trim 后拼 Redis 键）",
						example = "abc123", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**裸 {data}**（分享载荷对象 / [] / null / 原样 JSON 值）。"
								+ "参数失败同 200：{data:{message:\"参数错误\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontGetByShareIdBodyDoc.class,
									WechatFrontGetByShareIdBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-salesperson",
											summary = "含 gu 且导购接口命中（追加富化键）",
											value =
													"{\"data\":{\"gu\":\"zhangsan_1\",\"distributor_id\":12,\"dtid\":34,"
															+ "\"name\":\"张三\",\"salespersonInfo\":{\"work_userid\":\"zhangsan\","
															+ "\"infodata\":{\"store_bn\":\"S001\"}},"
															+ "\"distributorInfo\":{\"distributor_id\":12,\"company_id\":38,"
															+ "\"name\":\"示例门店\"}}}"),
									@ExampleObject(
											name = "success-plain",
											summary = "无 gu：载荷原样透传",
											value = "{\"data\":{\"distributor_id\":12,\"user_id\":102}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "键缺失 / 空对象（**[]**）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-share-id",
											summary = "share_id 缺省或 \"0\"（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/getbyshareid", name = "share_id参数")
	public ResponseEntity<Map<String, Object>> getByShareId(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "share_id", required = false) String shareId) {
		if (shareId == null
				|| !StringUtils.hasText(shareId.trim())
				|| "0".equals(shareId.trim())) {
			throw new BadRequestException("参数错误");
		}
		long companyId = requireCompanyId(request);
		Object payload = wxappGetByShareIdService.getByShareId(companyId, shareId.trim());
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "模板基础信息",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；claims.user_id/distributor_id 透传）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg**，由三部分组装："
							+ "**color_style 恒 3 键**（内部以 name=\"\"、page_name=color_style 调页面参数配置，"
							+ "取 list[0].params.data[0] 的 primary/accent/marketing；任一层缺失 → 三键空串）；"
							+ "**模板设置行命中时把 11 键 + 条件 tab_bar_lang 直接平铺进 data**"
							+ "（按 company_id + regionauth_id + pages_template_id=0 查，查无则这些键不出现）；"
							+ "**title 恒在**（微信小店 brand_name，缺失空串）。"
							+ "regionauth_id 非数字/≤0 归 0；country_code 缺省 zh-CN；version 缺省 v1.0.0。"
							+ "**template_name 缺省或未知 → 嵌入 400「小程序模板不存在」**（内部页面参数配置抛出）；"
							+ "params 解码非对象 → 嵌入 422「装修配置格式无效」。"
							+ "副作用：无（只读 SELECT/Redis + 语言分表读）。",
			operationId = "h5app.wxapp.pagestemplate.baseinfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；缺省或未知 → 嵌入 400「小程序模板不存在」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（透传给内部页面参数配置；缺省/空白 → v1.0.0）",
						example = "v1.0.0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（非数字/≤0 归 0；用于查模板设置行）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（主题色/设置行/品牌名的语言覆盖；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data}**（color_style/title 恒在 + 设置行条件平铺）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPagestemplateBaseinfoBodyDoc.class,
									WechatFrontPageParamsSettingFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置行命中：平铺 11 键",
											value =
													"{\"data\":{\"color_style\":{\"primary\":\"#FF6600\","
															+ "\"accent\":\"#00A0E9\",\"marketing\":\"#E4393C\"},"
															+ "\"id\":7,\"company_id\":38,\"regionauth_id\":0,"
															+ "\"index_type\":1,\"pages_template_id\":0,"
															+ "\"is_enforce_sync\":2,\"is_open_recommend\":2,"
															+ "\"is_open_wechatapp_location\":1,\"is_open_scan_qrcode\":2,"
															+ "\"tab_bar\":\"{\\\"list\\\":[]}\","
															+ "\"is_open_official_account\":2,\"title\":\"示例商城\"}}"),
									@ExampleObject(
											name = "success-minimal",
											summary = "设置行查无 + 无主题色配置（仅 color_style/title）",
											value =
													"{\"data\":{\"color_style\":{\"primary\":\"\",\"accent\":\"\","
															+ "\"marketing\":\"\"},\"title\":\"\"}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/pagestemplate/baseinfo", name = "模板基础信息")
	public ResponseEntity<Map<String, Object>> getPagestemplateBaseinfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "template_name", required = false) String templateName,
			@RequestParam(value = "version", required = false) String version,
			@RequestParam(value = "regionauth_id", required = false) String regionauthIdRaw,
			@RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyId(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		long jwtDistributorId = parsePositiveLongOrZero(claims.get("distributor_id"));
		Map<String, Object> data =
				wxappPagestemplateBaseinfoService.getPagestemplateBaseinfo(
						companyId,
						userId,
						jwtDistributorId,
						templateName,
						version,
						regionauthIdRaw,
						countryCode);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@Operation(
			summary = "会员中心模板",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问；claims.user_id 写入各页面 params）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "**template_name 缺省或未知 → 嵌入 400「小程序模板不存在」**；version 缺省 v1.0.0；"
							+ "country_code 缺省 zh-CN；params 解码非对象 → 嵌入 422「装修配置格式无效」。"
							+ "**与 /wxapp/membercenter/setting 的差异**：本端点 **data 直接是合并后的配置对象**"
							+ "（无 list/params/data 三层包装），且**只查 member_center_setting 与 member_center_redirect_setting "
							+ "两个页面**；但缺菜单行时同样补 9 个布尔开关（全 true）。"
							+ "合并按 sort_by → id 升序，同名键后者覆盖；params 上的 user_id/distributor_id/e_activity_id "
							+ "**不出现在 data 中**。"
							+ "**响应为裸 {\"data\":{...}}，无 code/msg**。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pagestemplate.membercenter",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "小程序模板标识（**必填语义**；缺省或未知 → 嵌入 400「小程序模板不存在」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（缺省/空白 → v1.0.0）",
						example = "v1.0.0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（params 语言分表覆盖；缺省 zh-CN）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{...}}**（合并配置直接平铺）。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPagestemplateMembercenterBodyDoc.class,
									WechatFrontPromotionArticlesFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-default-menu",
											summary = "无菜单配置行：补 9 个默认开关（**无 list 包装**）",
											value =
													"{\"data\":{\"ziti_order\":true,\"ext_info\":true,\"group\":true,"
															+ "\"boost_activity\":true,\"boost_order\":true,"
															+ "\"complaint\":true,\"activity\":true,\"recharge\":true,"
															+ "\"member_code\":true}}"),
									@ExampleObject(
											name = "success-merged",
											summary = "两页面合并（开关被配置覆盖）",
											value = "{\"data\":{\"ziti_order\":false,\"recharge\":false}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "template_name 缺省或未知（嵌入 400）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/pagestemplate/membercenter", name = "会员中心模板")
	public ResponseEntity<Map<String, Object>> getPagestemplateMembercenter(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "template_name", required = false) String templateName,
			@RequestParam(value = "version", required = false) String version,
			@RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyId(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		Map<String, Object> flat = wxappMemberCenterSettingService.getPagestemplateMembercenter(
				companyId, userId, templateName, version, countryCode);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", flat);
		return ResponseEntity.ok(body);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long requireCompanyId(HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long fromAttr = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		long fromQuery = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
		if (fromQuery > 0L) {
			return fromQuery;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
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
}
