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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1;

import cn.shopex.ecshopx.common.saaserp.inbound.SaasErpActHandler;
import cn.shopex.ecshopx.common.saaserp.inbound.SaasErpInboundResult;
import cn.shopex.ecshopx.common.systemlink.OmsQueueLogWritePort;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartyOperatorFilter401EnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartySaasErpInboundAckDoc;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartySaasErpInboundBodyDoc;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpAcVerifier;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpActDispatcher;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpCompanyResolver;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpInboundResponseWriter;
import cn.shopex.ecshopx.thirdparty.web.SaasErpInboundParameterMerge;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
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
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "第三方-SaaS ERP入站", description = "SaaS ERP 入站网关（ac 签名 + act 分发）")
@RestController
public class SaasErpInboundController {

	private final SaasErpAcVerifier verifier;
	private final SaasErpCompanyResolver resolver;
	private final SaasErpActDispatcher dispatcher;
	private final SaasErpInboundResponseWriter responseWriter;
	private final OmsQueueLogWritePort logPort;
	private final ObjectMapper objectMapper;

	public SaasErpInboundController(
			SaasErpAcVerifier verifier,
			SaasErpCompanyResolver resolver,
			SaasErpActDispatcher dispatcher,
			SaasErpInboundResponseWriter responseWriter,
			OmsQueueLogWritePort logPort,
			ObjectMapper objectMapper) {
		this.verifier = verifier;
		this.resolver = resolver;
		this.dispatcher = dispatcher;
		this.responseWriter = responseWriter;
		this.logPort = logPort;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "SaaS ERP 入站网关",
			description =
					"鉴权面：**业务层为 ac 签名校验**（公司证书 token）；但**当前 "
							+ "`OperatorJwtAuthenticationFilter.shouldNotFilter` 未豁免 `/api/thirdparty/saaserp`**，"
							+ "该路径也不在 AdminAuthInterceptor exclude 中 —— 因此运行期请求仍先被运营 JWT 过滤器拦截，"
							+ "**缺少 Authorization: Bearer 时直接真实 401**（详见 401 响应）。"
							+ "`api.thirdapi` 包不属 admin/front/openapi 分组，仅出现在默认规格 `/v3/api-docs`。"
							+ "**入参合并**：JSON Content-Type 读原始 body（空 body → 空 Map），否则取参数表首值；"
							+ "随后**仅来自 query string 的同名参数覆盖 body**（query 优先）。"
							+ "**公司定位**：to_node_id（须为字符串）→ Redis `prism:{sha1(nodeId_SaasCert)}` 取 company_id，"
							+ "缺失/异常回落 `common.system-companys-id`；再按 passport uid + companyId 取证书 token，"
							+ "并**回写节点镜像键**（副作用）。"
							+ "**验签**：除 ac 外全部键按字典序**拼接其值**（null 跳过；**List/Map 拼字面量 \"Array\"**）"
							+ "+ token，整串 trim → MD5 小写；ac 需 trim+小写后相等，空 ac 直接失败。"
							+ "**验签失败 → HTTP 200 且 Content-Type: application/json**，info 为**原始入参 JSON 字符串**。"
							+ "**验签通过后若存在任何非字符串值（数组/对象/数字/布尔/null）→ HTTP 500 且空响应体**。"
							+ "act 未注册或找不到处理器 → 「接口不存在」；目标配置损坏 → 「方法不存在」（均 HTTP 200）。"
							+ "**正常应答 HTTP 200，Content-Type `text/html;charset=utf-8`（body 是 JSON 文本）**，"
							+ "恒 5 键 result/code/shopex_time/msg/info；result 由 \"true\" 映射为 success；code 恒 0。"
							+ "**副作用**：写 OMS 队列日志（先 insertResponseFail 占位、再 updateResult），"
							+ "回写 prism 节点镜像键；各 act 自身的业务写入。"
							+ "**序列化失败 / 日志插入抛异常 → HTTP 500 空响应体**。",
			operationId = "thirdparty.saaserp.inbound",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "入站参数（ac + act + to_node_id 及各 act 业务字段；**所有值必须是字符串**）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = ThirdPartySaasErpInboundBodyDoc.class),
										examples =
												@ExampleObject(
														name = "inbound-json",
														value = "{\"act\":\"update_store\",\"to_node_id\":\"node-001\","
																+ "\"ac\":\"9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = ThirdPartySaasErpInboundBodyDoc.class),
										examples =
												@ExampleObject(
														name = "inbound-form",
														value = "act=update_store&to_node_id=node-001&ac=9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e"))
							}),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "act", required = false,
						description = "接口名（**query 覆盖同名 body 键**）",
						example = "update_store", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "ac", required = false,
						description = "签名（**query 覆盖同名 body 键**；不参与自身拼接）",
						example = "9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "to_node_id", required = false,
						description = "目标节点 ID（**query 覆盖同名 body 键**；用于定位公司）",
						example = "node-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "**运行期实际需要**：运营 JWT `Bearer {token}`"
								+ "（过滤器未豁免本路径；缺失 → 真实 401，业务 ac 校验不会被执行）",
						example = "Bearer eyJhbGciOiJIUzI1NiJ9.e30.signature", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。正常应答 **text/html;charset=utf-8**（JSON 文本，5 键）；"
								+ "**验签失败分支为 application/json**，msg=sign error 且 info 是原始入参 JSON 字符串。",
				content = {
					@Content(
							mediaType = "text/html",
							schema = @Schema(implementation = ThirdPartySaasErpInboundAckDoc.class),
							examples = {
								@ExampleObject(
										name = "success",
										summary = "act 处理成功（info 为该 act 的业务数据）",
										value = "{\"result\":\"success\",\"code\":0,\"shopex_time\":1765123200,"
												+ "\"msg\":\"操作成功\",\"info\":{\"status\":true}}"),
								@ExampleObject(
										name = "unknown-act",
										summary = "act 未注册（info 为 null）",
										value = "{\"result\":\"fail\",\"code\":0,\"shopex_time\":1765123200,"
												+ "\"msg\":\"接口不存在\",\"info\":null}"),
								@ExampleObject(
										name = "broken-target",
										summary = "目标配置损坏",
										value = "{\"result\":\"fail\",\"code\":0,\"shopex_time\":1765123200,"
												+ "\"msg\":\"方法不存在\",\"info\":null}")
							}),
					@Content(
							mediaType = "application/json",
							schema = @Schema(implementation = ThirdPartySaasErpInboundAckDoc.class),
							examples =
									@ExampleObject(
											name = "sign-error",
											summary = "验签失败（info 回显原始入参 JSON 字符串）",
											value = "{\"result\":\"fail\",\"code\":0,\"shopex_time\":1765123200,"
													+ "\"msg\":\"sign error\","
													+ "\"info\":\"{\\\"act\\\":\\\"update_store\\\",\\\"ac\\\":\\\"\\\"}\"}"))
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**运营 JWT 过滤器直写，先于业务 ac 校验**）："
								+ "{data:{message,status_code:401}}，**无 code 字段**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyOperatorFilter401EnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-bearer",
											value = "{\"data\":{\"message\":\"Failed to authenticate because of bad credentials "
													+ "or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"**HTTP 500 且响应体为空**（控制器直接 setStatus，不写 body）：验签后存在非字符串值、"
								+ "params 序列化失败、或 OMS 日志插入抛异常。",
				content = @Content)
	})
	@PostMapping("/api/thirdparty/saaserp")
	public void saasErp(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) HttpServletResponse response) throws IOException {
		Map<String, Object> body = readBody(request);
		Map<String, String> query = queryParametersOnly(request);
		LinkedHashMap<String, Object> raw = SaasErpInboundParameterMerge.merge(body, query);

		Object toNodeIdObj = raw.get("to_node_id");
		String toNodeId = toNodeIdObj instanceof String s ? s : null;
		SaasErpCompanyResolver.Resolved resolved = resolver.resolve(toNodeId);

		if (!verifier.matches(raw, resolved.token())) {
			writeSignError(response, raw);
			return;
		}

		for (Object value : raw.values()) {
			if (!(value instanceof String)) {
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				return;
			}
		}

		Map<String, String> trimmed = new LinkedHashMap<>();
		for (Map.Entry<String, Object> entry : raw.entrySet()) {
			trimmed.put(entry.getKey(), ((String) entry.getValue()).trim());
		}

		String act = trimmed.get("act");
		if (dispatcher.targetOf(act) == null) {
			responseWriter.write(response, SaasErpInboundResult.fail("接口不存在"), 0L);
			return;
		}
		if (dispatcher.isBroken(act)) {
			responseWriter.write(response, SaasErpInboundResult.fail("方法不存在"), 0L);
			return;
		}
		Optional<SaasErpActHandler> handlerOpt = dispatcher.find(act);
		if (handlerOpt.isEmpty()) {
			responseWriter.write(response, SaasErpInboundResult.fail("接口不存在"), 0L);
			return;
		}

		long companyId = resolved.companyId();
		String paramsJson;
		try {
			paramsJson = serializeParamsJson(trimmed);
		} catch (JsonProcessingException e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return;
		}

		long logId;
		try {
			logId = logPort.insertResponseFail(companyId, act, paramsJson);
		} catch (RuntimeException e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return;
		}

		SaasErpActHandler handler = handlerOpt.get();
		SaasErpInboundResult result = handler.handle(trimmed, companyId);
		responseWriter.write(response, result, logId);
	}

	private Map<String, Object> readBody(HttpServletRequest request) throws IOException {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			byte[] bytes = StreamUtils.copyToByteArray(request.getInputStream());
			if (bytes.length == 0) {
				return new LinkedHashMap<>();
			}
			return objectMapper.readValue(bytes, new TypeReference<LinkedHashMap<String, Object>>() {});
		}
		Map<String, Object> fromForm = new LinkedHashMap<>();
		request.getParameterMap().forEach((key, values) -> {
			if (values != null && values.length > 0) {
				fromForm.put(key, values[0]);
			}
		});
		return fromForm;
	}

	private static Map<String, String> queryParametersOnly(HttpServletRequest request) {
		String qs = request.getQueryString();
		if (qs == null || qs.isEmpty()) {
			return Map.of();
		}
		Map<String, String[]> paramMap = request.getParameterMap();
		Map<String, String> query = new LinkedHashMap<>();
		for (String pair : qs.split("&")) {
			if (pair.isEmpty()) {
				continue;
			}
			int eq = pair.indexOf('=');
			String encodedKey = eq >= 0 ? pair.substring(0, eq) : pair;
			String key = URLDecoder.decode(encodedKey, StandardCharsets.UTF_8);
			if (!paramMap.containsKey(key)) {
				continue;
			}
			String[] values = paramMap.get(key);
			if (values != null && values.length > 0) {
				query.put(key, values[0]);
			}
		}
		return query;
	}

	private void writeSignError(HttpServletResponse response, Map<String, Object> raw) throws IOException {
		Map<String, Object> infoMap = new LinkedHashMap<>(raw);
		Object acVal = infoMap.get("ac");
		String acStr = acVal == null ? "" : String.valueOf(acVal);
		if (acStr.trim().isEmpty()) {
			infoMap.put("ac", "");
		}

		String infoJson = objectMapper.writeValueAsString(infoMap);
		Map<String, Object> envelope = new LinkedHashMap<>();
		envelope.put("result", "fail");
		envelope.put("code", 0);
		envelope.put("shopex_time", Instant.now().getEpochSecond());
		envelope.put("msg", "sign error");
		envelope.put("info", infoJson);

		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		response.getWriter().write(objectMapper.writeValueAsString(envelope));
	}

	private String serializeParamsJson(Map<String, String> trimmed) throws JsonProcessingException {
		return objectMapper
				.writer()
				.without(JsonGenerator.Feature.ESCAPE_NON_ASCII)
				.writeValueAsString(trimmed);
	}
}
