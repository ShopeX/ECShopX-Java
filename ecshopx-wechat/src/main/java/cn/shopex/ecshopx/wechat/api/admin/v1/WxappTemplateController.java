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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateDomainGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateDomainGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateDomainSetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateDomainSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateDomainSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateWxappBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateWxappSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateWxappBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxappTemplateWxappActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.dto.WxappTemplateSetDomainRequest;
import cn.shopex.ecshopx.wechat.service.wxa.WxaTemplateDomainInfoService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappTemplateDomainRedisPayload;
import cn.shopex.ecshopx.wechat.service.wxa.WxappTemplateUpdateService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-小程序模板配置", description = "微信小程序模板元数据与全局域名配置（wxappTemplate）")
@RestController("wechatAdminV1WxappTemplate")
@RequestMapping("/api/v1/wxappTemplate")
public class WxappTemplateController {

	private static final List<String> UPDATE_WXAPP_MERGE_KEYS = List.of(
			"id",
			"key_name",
			"name",
			"tag",
			"template_id",
			"template_id_2",
			"version",
			"description",
			"is_only",
			"domain",
			"is_disabled",
			"created",
			"updated");

	private final WxaTemplateDomainInfoService wxaTemplateDomainInfoService;
	private final WxappTemplateUpdateService wxappTemplateUpdateService;

	public WxappTemplateController(
			WxaTemplateDomainInfoService wxaTemplateDomainInfoService,
			WxappTemplateUpdateService wxappTemplateUpdateService) {
		this.wxaTemplateDomainInfoService = wxaTemplateDomainInfoService;
		this.wxappTemplateUpdateService = wxappTemplateUpdateService;
	}

	@Operation(
			summary = "微信模板编辑",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级 DINGO/DINGO_422）。"
					+ "**@FlexibleBody(required=false) Map**：13 键白名单逐键 **body containsKey 优先（含 null）否则 query**；request 经 Re"
					+ "questContextHolder 获取（避免 Undertow 空体问题，代码原样）；JSON body 非法 → 真实 400。**common.system-is-saas"
					+ "=true → 422「当前系统无权限」**。id 必填（null/false/0/空串/0串/集合/Map → 422「参数错误」；非整数串/行不存在 → 422「未查询到更新数"
					+ "据」）。文本/数字键 falsy（null/false/0/空串/0串/空集合）跳过不更新；template_id 系/created/updated 整数解析失败 → 422「参数错误」。"
					+ "is_only 非 null 即更新（1/true/yes/on→true；0/false/no/off/空串→false；其他串→true）；is_disabled 非 null 即更新（**值取反**，f"
					+ "alsy 含字符串 false → false）。domain truthy 才更新（字符串须 JSON 对象/数组；Map/List 序列化；否则 422「参数错误」）。updated 缺省"
					+ "自动当前秒。副作用：UPDATE wxapp_template + 重查返回 **恒 13 键**（domain DB JSON 解码：对象 Map/数组 List/空白・null→null/标量・非法→{}）。"
					+ "PUT 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxappTemplate.wxapp) 失败 → HTTP"
					+ " 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxappTemplate.wxapp",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "13 键白名单；body containsKey 优先（含 null）否则 query；id 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxappTemplateWxappBodyDoc.class),
											examples =
													@ExampleObject(
															name = "wxapp-edit-body",
															summary = "编辑模板名/版本/域名",
															value =
													"{\"id\":3,\"name\":\"默认商城模板\",\"version\":\"v1.0.1\",\"is_disabled\":false,\"domain\":{"
													+ "\"requestdomain\":[\"https://api.example.com\"]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=更新后模板行（恒 13 键）。业务失败：data.status_code=422（当前系统无权限 / 参数错误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxappTemplateWxappSuccessEnvelopeDoc.class,
													WechatWxappTemplateWxappBizFailEnvelopeDoc.class,
													WechatWxappTemplateWxappActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后模板行（13 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":3,\"key_name\":\"yykweishop\",\"name"
													+ "\":\"默认商城模板\",\"tag\":\"default\",\"template_id\":12,\"template_id_2\":0,\"version\":\"v"
													+ "1.0.1\",\"is_only\":false,\"description\":\"默认模板\",\"is_disabled\":false,\"created\":176"
													+ "7225600,\"updated\":1767225600,\"domain\":{\"requestdomain\":[\"https://api.example.com"
													+ "\"]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-saas",
											summary = "SaaS 模式禁写（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前系统无权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxappTemplate.wxapp】\",\"status_code\":500,\"code\":400500}}")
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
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
	@Activated(routeAlias = "wechat.wxappTemplate.wxapp")
	@PutMapping(value = "/wxapp", name = "微信模板编辑", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateWxappTemplate(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		// Avoid HttpServletRequest as a method parameter with @FlexibleBody here: Undertow can return 200 with an empty body.
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Map<String, Object> bodyMap = body;
		LinkedHashMap<String, Object> effectiveBody = new LinkedHashMap<>();
		for (String k : UPDATE_WXAPP_MERGE_KEYS) {
			if (bodyMap != null && bodyMap.containsKey(k)) {
				effectiveBody.put(k, bodyMap.get(k));
			} else if (request.getParameterMap().containsKey(k)) {
				effectiveBody.put(k, request.getParameter(k));
			}
		}
		return ApiResult.ok(wxappTemplateUpdateService.updateWxappTemplate(effectiveBody));
	}

	@Activated(routeAlias = "wechat.wxappTemplate.domain")
	@Operation(
			summary = "设置小程序域名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级 DINGO/DINGO_422）。"
					+ "**@FlexibleBody(required=false) 类型 DTO（WxappTemplateSetDomainRequest，非 Map）**：body.domain 5 键 String；"
					+ "JSON body 非法 → 真实 400「请求体格式错误」。**common.system-is-saas=true → 422「当前系统无权限」**。"
					+ "requestdomain 必填（domain 缺席/null/trim 空白/字符串0 → 422「request合法域名必填」）；其余 4 键 null → 空串，值 trim。"
					+ "副作用：**5 个共享 Redis 键覆盖写**（缺席键写空串，非增量）；无 DB 写。成功为标准 ApiResult {code:200,msg:succ"
					+ "ess,data:{status:true}}。PUT 触发类级 @ShopLog；produces=application/json。"
					+ "@Activated(wechat.wxappTemplate.domain，与 GET /domain 共用) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "wechat.wxappTemplate.domain.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "domain 5 键 String；requestdomain 必填；缺席键覆盖写空串",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxappTemplateDomainSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "domain-set-body",
															summary = "覆盖写五列全局域名",
															value =
													"{\"domain\":{\"requestdomain\":\"https://api.example.com\",\"wsrequestdomain\":\"wss://w"
													+ "s.example.com\",\"uploaddomain\":\"https://api.example.com\",\"downloaddomain\":\"https:"
													+ "//cdn.example.com\",\"webviewdomain\":\"https://m.example.com\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。业务失败：data.status_code=422（当前系统无权限 / request合法域名必填）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxappTemplateDomainSetSuccessEnvelopeDoc.class,
													WechatWxappTemplateDomainSetBizFailEnvelopeDoc.class,
													WechatWxappTemplateDomainGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-request-required",
											summary = "request合法域名必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"request合法域名必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-saas",
											summary = "SaaS 模式禁写（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前系统无权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxappTemplate.domain】\",\"status_code\":500,\"code\":400500}}")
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/domain", name = "设置小程序域名", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setDomain(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) @FlexibleBody(required = false) WxappTemplateSetDomainRequest body) {
		WxappTemplateSetDomainRequest.Domain domain = body == null ? null : body.getDomain();
		wxaTemplateDomainInfoService.setDomain(new WxappTemplateDomainRedisPayload(
				domain == null ? null : domain.getRequestdomain(),
				domain == null ? null : domain.getWsrequestdomain(),
				domain == null ? null : domain.getUploaddomain(),
				domain == null ? null : domain.getDownloaddomain(),
				domain == null ? null : domain.getWebviewdomain()));
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Activated(routeAlias = "wechat.wxappTemplate.domain")
	@Operation(
			summary = "获取小程序域名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级 DINGO/DINGO_422）。无入参、不读取 JWT。"
					+ "data 恒 5 键 String：共享 Redis 全局模板域名（wxappTemplateRequestdomain/Wsrequestdomain/Upload"
					+ "domain/Downloaddomain/WebViewdomain；**非按模板 key**）；缺失 → 空串，值 trim。只读 Redis，无写副作用；GET 不触发类级"
					+ " @ShopLog；produces=application/json。@Activated(wechat.wxappTemplate.domain，与 PUT /domain 共用) 失"
					+ "败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxappTemplate.domain.get"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键 String（Redis 缺失 → 空串）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxappTemplateDomainGetSuccessEnvelopeDoc.class,
													WechatWxappTemplateDomainGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "五列域名（示例值为构造样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"requestdomain\":\"https://api.example.com"
													+ "\",\"wsrequestdomain\":\"wss://ws.example.com\",\"uploaddomain\":\"https://api.example.c"
													+ "om\",\"downloaddomain\":\"https://cdn.example.com\",\"webviewdomain\":\"https://m.exampl"
													+ "e.com\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "Redis 全部缺失（五列空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"requestdomain\":\"\",\"wsrequestdomain\":"
													+ "\"\",\"uploaddomain\":\"\",\"downloaddomain\":\"\",\"webviewdomain\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxappTemplate.domain】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/domain", name = "获取小程序域名", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, String>> getDomain() {
		return ApiResult.ok(wxaTemplateDomainInfoService.getDomain());
	}
}
