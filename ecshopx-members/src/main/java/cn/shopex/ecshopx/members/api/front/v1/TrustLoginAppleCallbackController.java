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

import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAppleCallbackBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.service.trustlogin.SocialTrustLoginService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Apple form_post 回调（无 FrontNoAuth；对齐 PHP routes/frontapi/member.php L124–126）。 */
@Tag(name = "H5-第三方登录", description = "Apple OAuth 回调（members front trustlogin）")
@RestController("membersFrontV1TrustLoginAppleCallback")
@RequestMapping("/api/v1/h5app/wxapp/trustlogin/apple")
public class TrustLoginAppleCallbackController {

	private final SocialTrustLoginService socialTrustLoginService;

	public TrustLoginAppleCallbackController(SocialTrustLoginService socialTrustLoginService) {
		this.socialTrustLoginService = socialTrustLoginService;
	}

	@Operation(
			summary = "Apple授权回调",
			description =
					"鉴权面公开：**类/方法均无 @FrontAuth/@FrontNoAuth**（拦截器不介入，security=[] 文档标注；匿名 Apple form_post 回调）。"
							+ "**GET/POST 双方法同映射同契约**（POST 为 Apple response_mode=form_post 主通道，参数在 application/x-www-form-urlencoded body；springdoc 仅输出 GET operation，POST 见 x-method-alias）；参数 query 与 form 等价（@RequestParam 与 getParameter 双读，query 非空白优先）。"
							+ "**流程**：h5_host 解析——state 经 Redis getAndDelete（一次性）召回绑定 host，须与 common.h5_base_url 忽略大小写一致；"
							+ "配置缺失/召回失败 → **真实 500 纯文本 Missing H5_BASE_URL configuration**；"
							+ "error 非空 → 302 重定向 H5 落地页（携 trustlogin_tag=apple&error[&error_description]）；"
							+ "code 归一（循环 URL 解码）后空 → **真实 400 纯文本 Missing authorization code**；"
							+ "否则 → **302 Location: {h5_host}/subpages/auth/auth-social-loading?trustlogin_tag=apple&code=...**（body 空串）。"
							+ "重定向构建 host 校验失败 → ResourceException 缺少 H5 域名配置 → Advice HTTP 200 嵌入 422。"
							+ "副作用：Redis state 键消费（getAndDelete）；无写库/第三方调用（code 交换在 H5 后续登录接口）。",
			operationId = "h5app.wxapp.trustlogin.apple.callback",
			extensions = @io.swagger.v3.oas.annotations.extensions.Extension(
					properties = @io.swagger.v3.oas.annotations.extensions.ExtensionProperty(
							name = "x-method-alias", value = "POST（Apple form_post 同映射同契约，springdoc 单 operation 输出）")),
			parameters = {
				@Parameter(name = "state", in = ParameterIn.QUERY, required = true,
						description = "OAuth state（Redis 一次性召回绑定 h5_host；缺失/过期 → 500 纯文本）",
						schema = @Schema(type = "string"), example = "opaque-state"),
				@Parameter(name = "code", in = ParameterIn.QUERY, required = false,
						description = "Apple 授权码（error 分支可缺；归一后空 → 400 纯文本；form_post 时可在 form body）",
						schema = @Schema(type = "string"), example = "auth-code"),
				@Parameter(name = "error", in = ParameterIn.QUERY, required = false,
						description = "Apple 错误码（非空 → 302 携 error 落地，不校验 code）",
						schema = @Schema(type = "string"), example = "user_cancelled_authorize"),
				@Parameter(name = "error_description", in = ParameterIn.QUERY, required = false,
						description = "Apple 错误描述（error 分支透传落地页）",
						schema = @Schema(type = "string")),
				@Parameter(name = "h5_host", in = ParameterIn.QUERY, required = false,
						description = "H5 域名（**接收但解析仅按 state Redis 召回**，本参数不直接生效）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "302",
				description = "重定向 H5 落地页（成功携 code；error 分支携 error[&error_description]）；body 空串。",
				headers = @Header(
						name = "Location",
						description = "{h5_host}/subpages/auth/auth-social-loading?trustlogin_tag=apple&code=...（或 error 形态）",
						schema = @Schema(type = "string"))),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400 **纯文本**：Missing authorization code（code 归一后空）。",
				content = @Content(
						mediaType = "text/plain",
						schema = @Schema(type = "string"),
						examples = @ExampleObject(value = "Missing authorization code"))),
		@ApiResponse(
				responseCode = "500",
				description = "真实 HTTP 500 **纯文本**：Missing H5_BASE_URL configuration（配置缺失/state 召回失败或不匹配）。",
				content = @Content(
						mediaType = "text/plain",
						schema = @Schema(type = "string"),
						examples = @ExampleObject(value = "Missing H5_BASE_URL configuration"))),
		@ApiResponse(
				responseCode = "200",
				description = "业务失败（HTTP 200）：重定向构建 host 校验失败 → {data:{message:缺少 H5 域名配置,status_code:422}}（Advice）。",
				content = @Content(
						mediaType = "application/json",
						schema = @Schema(implementation = MembersFrontAppleCallbackBizFailEnvelopeDoc.class),
						examples = @ExampleObject(
								value = "{\"data\":{\"message\":\"缺少 H5 域名配置\",\"status_code\":422}}")))
	})
	@SecurityRequirements
	@RequestMapping(value = "/callback", method = {RequestMethod.GET, RequestMethod.POST})
	public ResponseEntity<String> appleOAuthCallback(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "h5_host", required = false) String queryH5Host,
			@Parameter(hidden = true) @RequestParam(name = "state", required = false) String state,
			@Parameter(hidden = true) @RequestParam(name = "code", required = false) String code,
			@Parameter(hidden = true) @RequestParam(name = "error", required = false) String error,
			@Parameter(hidden = true) @RequestParam(name = "error_description", required = false) String errorDescription) {
		String bodyState = request.getParameter("state");
		String bodyCode = request.getParameter("code");
		String effectiveState = StringUtils.hasText(state) ? state : bodyState;
		String effectiveCode = StringUtils.hasText(code) ? code : bodyCode;
		String bodyError = request.getParameter("error");
		String effectiveError = StringUtils.hasText(error) ? error : bodyError;
		String bodyErrorDesc = request.getParameter("error_description");
		String effectiveErrorDesc =
				StringUtils.hasText(errorDescription) ? errorDescription : bodyErrorDesc;

		String h5Host = socialTrustLoginService.resolveAppleCallbackH5Host(queryH5Host, effectiveState);
		if (!StringUtils.hasText(h5Host)) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Missing H5_BASE_URL configuration");
		}
		if (StringUtils.hasText(effectiveError)) {
			Map<String, String> extra = new LinkedHashMap<>();
			extra.put("error", effectiveError);
			if (StringUtils.hasText(effectiveErrorDesc)) {
				extra.put("error_description", effectiveErrorDesc);
			}
			String landing = socialTrustLoginService.buildAppleH5LandingUrl(h5Host, "", extra);
			return redirect(landing);
		}
		String normalized = SocialTrustLoginService.normalizeOAuthCode(effectiveCode);
		if (!StringUtils.hasText(normalized)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing authorization code");
		}
		String landing = socialTrustLoginService.buildAppleH5LandingUrl(h5Host, normalized, Map.of());
		return redirect(landing);
	}

	private static ResponseEntity<String> redirect(String url) {
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.LOCATION, url);
		return new ResponseEntity<>("", headers, HttpStatus.FOUND);
	}
}
