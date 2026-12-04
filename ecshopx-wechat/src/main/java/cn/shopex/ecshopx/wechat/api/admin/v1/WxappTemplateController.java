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

	@Activated(routeAlias = "wechat.wxappTemplate.wxapp")
	@PutMapping(value = "/wxapp", name = "微信模板编辑", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateWxappTemplate(
			@FlexibleBody(required = false) Map<String, Object> body) {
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
	@PutMapping(value = "/domain", name = "设置小程序域名", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setDomain(
			@FlexibleBody(required = false) WxappTemplateSetDomainRequest body) {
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
