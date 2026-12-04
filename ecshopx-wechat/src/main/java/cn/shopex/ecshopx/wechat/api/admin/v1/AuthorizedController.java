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

package cn.shopex.ecshopx.wechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBindBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBindBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBindActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDirectBindBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDirectBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDirectBindBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDirectBindActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatPreAuthUrlSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatPreAuthUrlActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.wechat.service.WechatAuthBindService;
import cn.shopex.ecshopx.wechat.service.WechatAuthQueryService;
import cn.shopex.ecshopx.wechat.service.WechatPreAuthUrlService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信授权", description = "微信公众号/小程序授权绑定与查询（wechat authorized）")
@RestController("wechatAdminV1Authorized")
@RequestMapping("/api/v1/wechat")
public class AuthorizedController {

	private final WechatAuthBindService wechatAuthBindService;
	private final WechatAuthQueryService wechatAuthQueryService;
	private final WechatPreAuthUrlService wechatPreAuthUrlService;

	public AuthorizedController(
			WechatAuthBindService wechatAuthBindService,
			WechatAuthQueryService wechatAuthQueryService,
			WechatPreAuthUrlService wechatPreAuthUrlService) {
		this.wechatAuthBindService = wechatAuthBindService;
		this.wechatAuthQueryService = wechatAuthQueryService;
		this.wechatPreAuthUrlService = wechatPreAuthUrlService;
	}

	@Operation(
			summary = "预授权URL",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**方法不读取 JWT**（无登录上下文校验）。query c"
					+ "allback_url：null → 200 {url:\"\"}；非 null → 微信 create_preauthcode + component_appid 拼 htt"
					+ "ps://mp.weixin.qq.com/cgi-bin/componentloginpage?component_appid=…&pre_auth_code=…&redir"
					+ "ect_uri={callback_url 原样}。**任何异常 → url 空串（静默仍 200）**。副作用：微信预授权码第三方调用。成功为标准 ApiResult {co"
					+ "de:200,msg:success,data:{url}}（恒 1 键 String）。类级 @ShopLog；produces=application/json。@Acti"
					+ "vated(wechat.pre_auth_url) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/40000"
					+ "2/42014）。",
			operationId = "wechat.pre_auth_url",
			parameters = {
				@Parameter(name = "callback_url", in = ParameterIn.QUERY,
						description = "授权回调地址（原样作 redirect_uri；null → url 空串）",
						example = "https://admin.example.com/wechat/callback", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={url}（callback_url null/异常 → 空串）。本端点无"
						+ "业务 422 分支。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatPreAuthUrlSuccessEnvelopeDoc.class,
													WechatPreAuthUrlActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "预授权页 URL",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://mp.weixin.qq.com/cgi-bin/c"
													+ "omponentloginpage?component_appid=wxcomponentdemo&pre_auth_code=preauthcode-demo&redirec"
													+ "t_uri=https://admin.example.com/wechat/callback\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "callback_url null/异常（url 空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.pre_auth_url】\",\"status_code\":500,\"code\":400"
													+ "500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内无 JWT 校验。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务内异常已捕获转 url 空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.pre_auth_url")
	@GetMapping(value = "/pre_auth_url", name = "预授权URL", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, String>>> getPreAuthUrl(
			@Parameter(hidden = true) @RequestParam(value = "callback_url", required = false) String callbackUrl) {
		String url = wechatPreAuthUrlService.getPreAuthUrl(callbackUrl);
		return ResponseEntity.ok(ApiResult.ok(Map.of("url", url)));
	}

	@Operation(
			summary = "回调绑定授权",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d/operator_id 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**@FlexibleBody(required=false) "
					+ "Map**：query/表单参数与 body **恒合并**（body 同名覆盖，非仅 jsonLike）；JSON body 非法 → 真实 400「请求体格式错误」。aut"
					+ "h_code trim 后交开放平台 queryAuthByAuthorizationCode（authorization_info 缺失/空/appid 空白/authori"
					+ "zer_info 非对象 → 422「授权数据无效」）；auth_type 可选 woa/wxa 方向校验。校验链：跨公司既有 bind → 422「当前公众号已绑定其他账号，"
					+ "请解绑后在绑定」（原文错字保留）；仅服务号/小程序（否则「只支持服务号或小程序授权」）；woa+小程序 →「请授权公众号账号」；wxa+公众号 →「请授权小程序账号」；prin"
					+ "cipal_name=个人 →「不支持个人账号授权，请使用企业账号」；verify id=-1 →「当前账号未认证，不支持绑定」。副作用：既有 appid 刷新 token；本"
					+ "公司旧服务号换绑置 unbind；wechat_auth INSERT（新）/UPDATE（旧）bind 行；第三方开放平台两次调用。成功为标准 ApiResult {code"
					+ ":200,msg:success,data}（17 恒有键 + updated_at 条件 + created_at 仅新插入 + authorizer_appid；busin"
					+ "ess_info/miniprograminfo **JSON 文本原样**）。POST 触发类级 @ShopLog；produces=application/json。@Ac"
					+ "tivated(wechat.bind) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4201"
					+ "4）。",
			operationId = "wechat.bind",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query/表单参数与 body 恒合并（body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatBindBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-body",
															summary = "公众号授权回调绑定",
															value = "{\"auth_code\":\"queryauthcode-demo\",\"auth_type\":\"woa\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=绑定行（17 恒有+2 条件+appid，最多 20 键）。参数/业务失败"
						+ "：data.status_code=422（文案清单见 WechatBindBizFailData）。@Activated 失败：data.status_code=500 + "
						+ "code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatBindSuccessEnvelopeDoc.class,
													WechatBindBizFailEnvelopeDoc.class,
													WechatBindActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新绑定服务号（20 键含 created_at）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_refresh_token\":\"refresh-token"
													+ "-demo\",\"nick_name\":\"示例公众号\",\"user_name\":\"gh_demo12345678\",\"alias\":\"demo-wecha"
													+ "t-id\",\"qrcode_url\":\"https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=demo\",\"head"
													+ "_img\":\"https://wx.qlogo.cn/mmopen/demo/0\",\"service_type_info\":2,\"verify_type_info"
													+ "\":0,\"business_info\":\"{\\\"open_store\\\":0,\\\"open_scan\\\":0,\\\"open_pay\\\":1,\\"
													+ "\"open_card\\\":0,\\\"open_shake\\\":0}\",\"principal_name\":\"示例科技有限公司\",\"signature\":"
													+ "null,\"func_info\":\"1,2,7\",\"miniprograminfo\":null,\"authorizer_appsecret\":null,\"bi"
													+ "nd_status\":\"bind\",\"company_id\":1,\"operator_id\":10,\"updated_at\":\"2026-12-04 12:"
													+ "00:00\",\"created_at\":\"2026-12-04 12:00:00\",\"authorizer_appid\":\"wx1234567890abcdef"
													+ "\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "非服务号/小程序（嵌入 422）",
											value = "{\"data\":{\"message\":\"只支持服务号或小程序授权\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
"{\"data\":{\"message\":\"您没有操作权限【wechat.bind】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；开放平台调用/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.bind")
	@PostMapping(value = "/bind", name = "回调绑定授权", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> authorizedBind(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String authCode = merged.get("auth_code") == null ? null : String.valueOf(merged.get("auth_code")).trim();
		String authType = merged.get("auth_type") == null ? null : String.valueOf(merged.get("auth_type")).trim();
		long companyId;
		long operatorId;
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		Object operatorIdObj = map.get("operator_id");
		if (companyIdObj == null || operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wechatAuthBindService.authorizedBind(companyId, operatorId, authCode, authType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "直连小程序",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d/operator_id 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**@FlexibleBody(required=false) "
					+ "Map**：query/表单参数与 body **恒合并**（body 覆盖）；JSON body 非法 → 真实 400「请求体格式错误」。bind_type 必填仅 min"
					+ "iprogram/offiaccount（否则「您传入的绑定小程序或者公众号类型有误！」）；offiaccount 必填 nick_name/appid/appsecret；m"
					+ "iniprogram 另必填 template_name（文案随类型「请输入小程序/公众号…」）。校验链：跨公司占用 →「绑定失败，{小程序|公众号}已被占用」；既有非直连 →"
					+ "「{label}已经绑定过第三方授权，不能改为直连」；miniprogram 历史模板绑定非直连 →「历史绑定的小程序不是直连绑定，不能更换为直连」；换 appid 且旧小程序"
					+ "有会员授权 →「小程序已有用户授权信息，不可更换绑定」；换绑新 appid 已存在 →「更换直连{label}有误，新的{label}已存在」；原绑定行缺失 →「更换直连授权失"
					+ "败，原绑定不存在」。副作用：wechat_auth INSERT/换绑 UPDATE（is_direct=1，固定空串/「{}」字段）；miniprogram 事务内另 UPS"
					+ "ERT weapp（template_id=0/template_ver=1/audit_status=0/release_status=0/visit_status=1）。成"
					+ "功为标准 ApiResult {code:200,msg:success,data}（17 恒有键 + updated_at/created_at 条件 + **is_dire"
					+ "ct 恒 1** + authorizer_appid，最多 21 键）。POST 触发类级 @ShopLog；produces=application/json。@Activ"
					+ "ated(wechat.bind.direct) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/"
					+ "42014）。",
			operationId = "wechat.bind.direct",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query/表单参数与 body 恒合并（body 覆盖）；bind_type 决定必填集",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatDirectBindBodyDoc.class),
											examples =
													@ExampleObject(
															name = "directbind-body",
															summary = "直连绑定小程序",
															value =
															"{\"bind_type\":\"miniprogram\",\"template_name\":\"default\",\"nick_name\":\"示例小程序\",\"a"
															+ "uthorizer_appid\":\"wx1234567890abcdef\",\"authorizer_appsecret\":\"demo-appsecret\",\"s"
															+ "ignature\":\"示例小程序介绍\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=绑定行（最多 21 键，is_direct 恒 1）。参数/业务失败：da"
						+ "ta.status_code=422（文案清单见 WechatDirectBindBizFailData）。@Activated 失败：data.status_code=500"
						+ " + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatDirectBindSuccessEnvelopeDoc.class,
													WechatDirectBindBizFailEnvelopeDoc.class,
													WechatDirectBindActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新直连小程序（21 键含 created_at）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_refresh_token\":\"\",\"nick_nam"
													+ "e\":\"示例小程序\",\"user_name\":\"\",\"alias\":\"\",\"qrcode_url\":\"\",\"head_img\":\"\",\""
													+ "service_type_info\":3,\"verify_type_info\":-1,\"business_info\":\"{}\",\"principal_name"
													+ "\":\"\",\"signature\":\"示例小程序介绍\",\"func_info\":\"\",\"miniprograminfo\":\"{}\",\"author"
													+ "izer_appsecret\":\"demo-appsecret\",\"bind_status\":\"bind\",\"company_id\":1,\"operator"
													+ "_id\":10,\"updated_at\":\"2026-12-04 12:00:00\",\"created_at\":\"2026-12-04 12:00:00\","
													+ "\"is_direct\":1,\"authorizer_appid\":\"wx1234567890abcdef\"}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "跨公司占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"绑定失败，小程序已被占用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.bind.direct】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.bind.direct")
	@PostMapping(value = "/directbind", name = "直连小程序", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> directBind(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String bindType = merged.get("bind_type") == null ? null : String.valueOf(merged.get("bind_type")).trim();
		long companyId;
		long operatorId;
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		Object operatorIdObj = map.get("operator_id");
		if (companyIdObj == null || operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wechatAuthBindService.directBind(companyId, operatorId, merged, bindType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "公众帐号基础信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**，非 401）。无 query/path/body 入参。appid 来源：JWT auth"
					+ "orizer_appid（trim 空白→null）→ 回退本公司 bind+service_type_info=2 公众号（查询异常按未绑定处理）。命中 wechat_aut"
					+ "h（appid+deleted_at IS NULL LIMIT 1，**不过滤 company_id**）→ data 15 键 + menu_type；未命中 → **仅 "
					+ "{menu_type}**。business_info/miniprograminfo DB JSON 解码（空白/非法→null）。menu_type 恒有：companys"
					+ ".menu_type 映射 1=all/2=b2c/3=platform/4=standard/5=in_purchase，缺失回退产品模型 key（ShopMenuServi"
					+ "ce）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data}。produces=application/json；类级 @S"
					+ "hopLog。@Activated(wechat.authorizerInfo) 失败 → HTTP 200 + data.status_code=500 + data.cod"
					+ "e（400500/400002/42014）。",
			operationId = "wechat.authorizerInfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=15 键+menu_type（命中）或仅 {menu_type}（未命中）"
						+ "。参数失败：data.status_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400"
						+ "002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthorizerInfoSuccessEnvelopeDoc.class,
													WechatAuthorizerInfoBizFailEnvelopeDoc.class,
													WechatAuthorizerInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中服务号（16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_appid\":\"wx1234567890abcdef\","
													+ "\"authorizer_appsecret\":null,\"nick_name\":\"示例公众号\",\"head_img\":\"https://wx.qlogo.cn"
													+ "/mmopen/demo/0\",\"service_type_info\":2,\"verify_type_info\":0,\"user_name\":\"gh_demo1"
													+ "2345678\",\"signature\":null,\"principal_name\":\"示例科技有限公司\",\"alias\":\"demo-wechat-id"
													+ "\",\"qrcode_url\":\"https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=demo\",\"func_inf"
													+ "o\":\"1,2,7\",\"is_direct\":0,\"business_info\":{\"open_store\":0,\"open_scan\":0,\"open"
													+ "_pay\":1,\"open_card\":0,\"open_shake\":0},\"miniprograminfo\":null,\"menu_type\":\"b2c"
													+ "\"}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未命中（仅 menu_type）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"menu_type\":\"b2c\"}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.authorizerInfo】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（wechat_auth 查询 DataAccessException 已捕获按未绑定处理）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.authorizerInfo")
	@GetMapping(value = "/authorizerinfo", name = "公众帐号基础信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getAuthorizerInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object raw = map.get("authorizer_appid");
		String authorizerAppid = raw == null ? null : String.valueOf(raw).trim();
		if (authorizerAppid != null && authorizerAppid.isEmpty()) {
			authorizerAppid = null;
		}
		Map<String, Object> data = wechatAuthQueryService.getAuthorizerInfo(companyId, authorizerAppid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
