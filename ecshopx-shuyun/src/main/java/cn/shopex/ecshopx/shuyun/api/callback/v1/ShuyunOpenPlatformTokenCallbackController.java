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

package cn.shopex.ecshopx.shuyun.api.callback.v1;

import cn.shopex.ecshopx.shuyun.auth.InboundPrepareResult;
import cn.shopex.ecshopx.shuyun.auth.InboundSignedCallbackPreparer;
import cn.shopex.ecshopx.shuyun.auth.InboundSignedPrepareMode;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunTokenCallbackAckDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunTokenCallbackBodyDoc;
import cn.shopex.ecshopx.shuyun.domain.CompanyShuyunOpenPlatformConfig;
import cn.shopex.ecshopx.shuyun.service.openplatform.OpenPlatformConfigService;
import cn.shopex.ecshopx.shuyun.service.openplatform.TokenCallbackService;
import cn.shopex.ecshopx.shuyun.service.openplatform.TrafficAuditWriter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C1 Token 回调（入站验签后落库，对齐 PHP）。default + third 双路径。
 * 响应体为 PHP 原样 {@code {code,msg,data}}，不加 ApiResult 包装。
 */
@Tag(name = "数云-Token回调", description = "数云开放平台 access_token 推送回调（签名校验 + 冷启动放行）")
@RestController("shuyunOpenPlatformTokenCallbackV1")
@RequestMapping("/api/v1")
public class ShuyunOpenPlatformTokenCallbackController {

	private static final Logger log = LoggerFactory.getLogger(ShuyunOpenPlatformTokenCallbackController.class);

	private final TokenCallbackService tokenCallbackService;
	private final TrafficAuditWriter trafficAuditWriter;
	private final OpenPlatformConfigService openPlatformConfigService;
	private final ObjectMapper objectMapper;
	private final InboundSignedCallbackPreparer preparer;

	public ShuyunOpenPlatformTokenCallbackController(
			TokenCallbackService tokenCallbackService,
			TrafficAuditWriter trafficAuditWriter,
			OpenPlatformConfigService openPlatformConfigService,
			ObjectMapper objectMapper,
			InboundSignedCallbackPreparer preparer) {
		this.tokenCallbackService = tokenCallbackService;
		this.trafficAuditWriter = trafficAuditWriter;
		this.openPlatformConfigService = openPlatformConfigService;
		this.objectMapper = objectMapper;
		this.preparer = preparer;
	}

	@Operation(
			summary = "数云开放平台 Token 回调",
			description =
					"鉴权面：**第三方签名回调**（无 admin/front JWT 注解；`api.callback` 包不属任何 springdoc 分组，"
							+ "仅出现在默认规格 `/v3/api-docs`）。MD5 签名 = "
							+ "`md5(secret + 排序 query(去 sign) 与请求时间 KV + rawBody + secret)`，"
							+ "**raw body 默认参与签名**；时间窗默认 ±300s，Redis 防重放 TTL 600s。"
							+ "**双路径等价**：/api/v1/shuyun/... 与 /api/v1/third/shuyun/... 同一方法。"
							+ "**TOKEN 模式特殊**：数组报文**只取首个元素**做租户识别；"
							+ "**完全无 appId/platCode 线索时允许冷启动通过**（其它模式会 403 APP_ID_REQUIRED）；"
							+ "**不做线下权益那样的资格校验**。"
							+ "**报文三形状**：对象数组（主形状，空数组直接 SUCCESS）、"
							+ "**同时含 accessToken 与 authValue 的单对象**、其它 → INVALID_BODY。"
							+ "业务：所有含 authValue 的元素 **appId 须一致且非空**（MISSING_APP_ID / INCONSISTENT_APP_ID）；"
							+ "按 appId 查配置不存在 → NO_APP_CONFIG；按 authValue 找目标行（找不到且与 appId 行 authValue 不同 → "
							+ "UNKNOWN_AUTH_VALUE）；**公司不一致 → COMPANY_MISMATCH**；"
							+ "**accessToken 空串会清空已存令牌**；isOverDue 仅在字段存在时写入；authValue 为空的元素跳过。"
							+ "**HTTP 行为分两类**：前置校验失败 → **真实 400/403**；"
							+ "**业务层失败仍 HTTP 200**（body.code 为 400/403）。应答恒 {code,msg,data}，**data 恒空串**。"
							+ "**副作用**：UPDATE 配置行 access_token/is_over_due/app_id/updated（**死锁/锁等待重试**）；"
							+ "写入 Redis 防重放键；**写入站流量审计**（headers/请求体/响应体，失败静默跳过）。",
			operationId = "shuyun.open-platform.callback.token",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appId", required = false,
						description = "数云应用 ID（租户识别第一优先级；缺失时用报文首元素 appId / platCode；全缺也可冷启动）",
						example = "sy-app-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sign", required = false,
						description = "签名（**优先于 SY-Request-Sign 头**；均缺失 → 403 INVALID_SIGN）",
						example = "3f2a9c1d4e5b6a7c8d9e0f1a2b3c4d5e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "callBackTime", required = false,
						description = "legacy 请求时间（**SY-Request-Time 头优先**；秒或毫秒 epoch）",
						example = "1765123200", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "SY-Request-Sign", required = false,
						description = "签名头（query sign 缺失时使用；Sy-Request-Sign 变体同样接受）",
						example = "3f2a9c1d4e5b6a7c8d9e0f1a2b3c4d5e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "SY-Request-Time", required = false,
						description = "请求时间头（**优先于 callBackTime**；参与签名材料）",
						example = "1765123200", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "Token 推送 JSON（**主形状为对象数组**，schema 描述其元素；整个 raw body 参与验签）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunTokenCallbackBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "token-array",
														summary = "主形状：对象数组",
														value = "[{\"appId\":\"sy-app-001\",\"authValue\":\"auth-001\","
																+ "\"accessToken\":\"tk-abcdef\",\"isOverDue\":\"0\"}]"),
												@ExampleObject(
														name = "token-single-object",
														summary = "单对象（须同时含 accessToken 与 authValue）",
														value = "{\"appId\":\"sy-app-001\",\"authValue\":\"auth-001\","
																+ "\"accessToken\":\"tk-abcdef\"}"),
												@ExampleObject(
														name = "token-empty-array",
														summary = "空数组（直接 SUCCESS）",
														value = "[]")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200：成功 {code:200,msg:SUCCESS,data:\"\"}；"
								+ "**业务层失败也在此**（code 400/403，如 INVALID_BODY / NO_APP_CONFIG / COMPANY_MISMATCH）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunTokenCallbackAckDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"SUCCESS\",\"data\":\"\"}"),
									@ExampleObject(
											name = "invalid-body",
											summary = "业务层报文非法（HTTP 仍 200）",
											value = "{\"code\":400,\"msg\":\"INVALID_BODY\",\"data\":\"\"}"),
									@ExampleObject(
											name = "no-app-config",
											summary = "appId 无配置（HTTP 仍 200）",
											value = "{\"code\":403,\"msg\":\"NO_APP_CONFIG\",\"data\":\"\"}"),
									@ExampleObject(
											name = "company-mismatch",
											summary = "authValue 归属公司不一致（HTTP 仍 200）",
											value = "{\"code\":403,\"msg\":\"COMPANY_MISMATCH\",\"data\":\"\"}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：前置解析失败（既非对象也非数组）→ {code:400,msg:INVALID_JSON,data:\"\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunTokenCallbackAckDoc.class),
								examples =
										@ExampleObject(
												name = "invalid-json",
												value = "{\"code\":400,\"msg\":\"INVALID_JSON\",\"data\":\"\"}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：租户/签名/防重放校验失败 → {code:403,msg:标识,data:\"\"}"
								+ "（**完全无租户线索的冷启动不会走到这里**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunTokenCallbackAckDoc.class),
								examples = {
									@ExampleObject(
											name = "invalid-sign",
											value = "{\"code\":403,\"msg\":\"INVALID_SIGN\",\"data\":\"\"}"),
									@ExampleObject(
											name = "unknown-app",
											value = "{\"code\":403,\"msg\":\"UNKNOWN_APP\",\"data\":\"\"}")
								}))
	})
	@PostMapping(
			value = {
				"/shuyun/open-platform/callback/token",
				"/third/shuyun/open-platform/callback/token"
			},
			name = "数云开放平台 Token 回调",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> token(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		String rawBody = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
		InboundPrepareResult prepared = preparer.prepare(request, rawBody, InboundSignedPrepareMode.TOKEN);
		if (prepared instanceof InboundPrepareResult.Err err) {
			return err.response();
		}

		Map<String, Object> payload = tokenCallbackService.handle(rawBody);
		String responseJson;
		try {
			responseJson = objectMapper.writeValueAsString(payload);
		} catch (Exception e) {
			responseJson = String.valueOf(payload);
		}
		recordAudit(request, rawBody, payload, responseJson);
		return ResponseEntity.ok(payload);
	}

	private void recordAudit(
			HttpServletRequest request, String rawBody, Map<String, Object> payload, String responseJson) {
		try {
			long companyId = resolveCompanyId(rawBody);
			Object codeObj = payload.get("code");
			int code = codeObj instanceof Number n ? n.intValue() : 0;
			String outcome = code == 200 ? "success" : "business_error";
			String err = code == 200 ? null : String.valueOf(payload.get("msg"));
			trafficAuditWriter.writeInboundToken(
					companyId,
					"in_tk_" + UUID.randomUUID().toString().replace("-", ""),
					headersJson(request),
					rawBody,
					responseJson,
					200,
					outcome,
					err);
		} catch (Exception e) {
			log.debug("token inbound audit skip: {}", e.getMessage());
		}
	}

	private long resolveCompanyId(String rawBody) {
		try {
			JsonNode root = objectMapper.readTree(rawBody);
			String appId = null;
			if (root != null && root.isArray() && !root.isEmpty()) {
				JsonNode first = root.get(0);
				if (first != null && first.has("appId")) {
					appId = first.get("appId").asText("");
				}
			} else if (root != null && root.isObject() && root.has("appId")) {
				appId = root.get("appId").asText("");
			}
			if (StringUtils.hasText(appId)) {
				CompanyShuyunOpenPlatformConfig row = openPlatformConfigService.findByAppId(appId);
				if (row != null && row.getCompanyId() != null) {
					return row.getCompanyId();
				}
			}
		} catch (Exception ignored) {
			// fall through
		}
		return 0L;
	}

	private String headersJson(HttpServletRequest request) {
		Map<String, String> headers = new LinkedHashMap<>();
		Enumeration<String> names = request.getHeaderNames();
		if (names != null) {
			while (names.hasMoreElements()) {
				String name = names.nextElement();
				headers.put(name, request.getHeader(name));
			}
		}
		try {
			return objectMapper.writeValueAsString(headers);
		} catch (Exception e) {
			return "{}";
		}
	}
}
