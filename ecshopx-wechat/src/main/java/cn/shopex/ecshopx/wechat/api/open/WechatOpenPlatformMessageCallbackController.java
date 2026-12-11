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

package cn.shopex.ecshopx.wechat.api.open;

import cn.shopex.ecshopx.common.dispatch.WechatSubscribeDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsAddDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenCallbackEventXmlDoc;
import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenCallbackMissingParam400EnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenCallbackServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenCallbackUnreadableBody400EnvelopeDoc;
import cn.shopex.ecshopx.wechat.domain.WechatAuth;
import cn.shopex.ecshopx.wechat.mapper.WechatAuthMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "微信-开放平台回调", description = "微信开放平台授权方消息与事件回调（URL 校验 + 事件推送）")
@RestController
@RequestMapping("/wechatAuth/callback")
public class WechatOpenPlatformMessageCallbackController {

	private static final Logger log = LoggerFactory.getLogger(WechatOpenPlatformMessageCallbackController.class);

	private final WechatSubscribeDispatchPublisher wechatSubscribeDispatchPublisher;
	private final WxShopsAddDispatchPublisher wxShopsAddDispatchPublisher;
	private final WxShopsUpdateDispatchPublisher wxShopsUpdateDispatchPublisher;
	private final WechatAuthMapper wechatAuthMapper;
	private final WechatOpenPlatformCallbackReplayGuard replayGuard;
	private final String callbackVerifyToken;
	private final int callbackSkewSeconds;

	public WechatOpenPlatformMessageCallbackController(
			WechatSubscribeDispatchPublisher wechatSubscribeDispatchPublisher,
			WxShopsAddDispatchPublisher wxShopsAddDispatchPublisher,
			WxShopsUpdateDispatchPublisher wxShopsUpdateDispatchPublisher,
			WechatAuthMapper wechatAuthMapper,
			WechatOpenPlatformCallbackReplayGuard replayGuard,
			@Value("${ecshopx.wechat.open-platform-message.callback-token:}") String callbackVerifyToken,
			@Value("${ecshopx.wechat.open-platform-message.callback-skew-seconds:300}") int callbackSkewSeconds) {
		this.wechatSubscribeDispatchPublisher = wechatSubscribeDispatchPublisher;
		this.wxShopsAddDispatchPublisher = wxShopsAddDispatchPublisher;
		this.wxShopsUpdateDispatchPublisher = wxShopsUpdateDispatchPublisher;
		this.wechatAuthMapper = wechatAuthMapper;
		this.replayGuard = replayGuard;
		this.callbackVerifyToken = callbackVerifyToken == null ? "" : callbackVerifyToken.trim();
		this.callbackSkewSeconds = Math.max(0, callbackSkewSeconds);
	}

	@Operation(
			summary = "微信开放平台回调URL校验",
			description =
					"鉴权面：**公开端点**（`/wechatAuth/**` 被 OperatorJwtAuthenticationFilter 直接放行）；"
							+ "`api.open` 包不属任何 springdoc 分组，仅出现在默认规格 `/v3/api-docs`。"
							+ "**四个 query 全部必填**（缺失 → 真实 400「缺少参数: {名}」）。"
							+ "**路径 authorizerAppId 在本 GET 中不参与任何逻辑**（仅用于路由区分授权方）。"
							+ "**校验算法**：把 **token、timestamp、nonce、echostr 四者字典序排序后拼接**取 SHA-1 小写，"
							+ "与 signature **忽略大小写**比较（注意：**echostr 参与签名**，与常规微信 three-arg 校验不同）。"
							+ "**平台配置 `ecshopx.wechat.open-platform-message.callback-token` 为空时跳过校验**，直接回显。"
							+ "**成功 HTTP 200，text/plain，原样回显 echostr**；校验不通过 → **HTTP 403 且响应体为空串**。"
							+ "副作用：无。",
			operationId = "wechatAuth.callback.verify",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "authorizerAppId",
						required = true,
						description = "授权方 appid（**本 GET 不读取其值**，仅路由占位）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "signature", required = true,
						description = "微信签名（SHA-1(sort(token,timestamp,nonce,echostr))，忽略大小写比较）",
						example = "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "timestamp", required = true,
						description = "时间戳（参与签名排序）", example = "1765123200", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "nonce", required = true,
						description = "随机串（参与签名排序）", example = "nonce-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "echostr", required = true,
						description = "随机回显串（**参与签名**；校验通过后原样返回）",
						example = "1234567890123456", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**text/plain，body 即 echostr 原值**（未配置 token 时无条件回显）。",
				content =
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string", description = "原样回显的 echostr"),
								examples = @ExampleObject(name = "echo", value = "1234567890123456"))),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（标准 ApiResult）：四个必填 query 任一缺失 → 「缺少参数: {名}」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenCallbackMissingParam400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "missing-echostr",
												value = "{\"code\":400,\"msg\":\"缺少参数: echostr\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "**HTTP 403 且响应体为空串**：已配置 token 且签名不匹配。",
				content = @Content),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenCallbackServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/{authorizerAppId}")
	public ResponseEntity<String> verifyCallbackUrl(
			@PathVariable String authorizerAppId,
			@RequestParam("signature") String signature,
			@RequestParam("timestamp") String timestamp,
			@RequestParam("nonce") String nonce,
			@RequestParam("echostr") String echostr) {
		if (callbackVerifyToken.isEmpty()) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}
		if (!sha1SignatureMatches(callbackVerifyToken, timestamp, nonce, echostr, signature)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}
		String sig = signature == null ? "" : signature.trim();
		if (!replayGuard.assertFreshAndOnce(
				nonce, timestamp, sig, callbackSkewSeconds, Math.max(1, callbackSkewSeconds * 2))) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}
		return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(echostr);
	}

	@Operation(
			summary = "微信开放平台事件推送",
			description =
					"鉴权面：**公开端点**（`/wechatAuth/**` 被过滤器放行）；`api.open` 包不属任何分组，"
							+ "仅出现在默认规格 `/v3/api-docs`。"
							+ "**先按路径 authorizerAppId 查 wechat_auth**：查不到或 company_id 为空 → "
							+ "**HTTP 404，body 为文本 fail**（早于签名校验）。"
							+ "**签名双模式**（配置 callback-token 为空则整体跳过）："
							+ "报文含 `<Encrypt>` → 用 **msg_signature = SHA1(sort(token,timestamp,nonce,encrypt))**；"
							+ "否则用 **signature = SHA1(sort(token,timestamp,nonce))**；"
							+ "对应签名参数缺失或不匹配 → **HTTP 403 空响应体**。"
							+ "**只处理明文 event**：加密报文（有 Encrypt 且无 MsgType）、解析失败、"
							+ "MsgType≠event、以及非订阅/门店审核事件 → **一律 HTTP 200 文本 success 且不做任何事**。"
							+ "字段别名：audit_id/AuditId、status/Status、reason/Reason、is_upgrade/IsUpgrade、"
							+ "poiid/PoiId/poi_id（取首个非空）。"
							+ "**分发**：modify_store_audit_info → 门店更新事件（audit_id/status/reason，空串转 null）；"
							+ "add_store_audit_info → 门店新增事件（另含 is_upgrade/poiid）；"
							+ "subscribe/unsubscribe → 关注事件（openId=FromUserName、authorizerAppId、company_id、event 小写）。"
							+ "**应答恒为 text/plain 的 success**（除 404/403）。"
							+ "**副作用**：向 dispatch 总线投递上述三类事件（异步消费）。",
			operationId = "wechatAuth.callback.message",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "微信推送 XML（明文 event；加密报文被忽略）",
							content = {
								@Content(
										mediaType = "application/xml",
										schema = @Schema(implementation = WechatOpenCallbackEventXmlDoc.class),
										examples = {
											@ExampleObject(
													name = "subscribe",
													value = "<xml><MsgType><![CDATA[event]]></MsgType>"
															+ "<Event><![CDATA[subscribe]]></Event>"
															+ "<FromUserName><![CDATA[oUpF8uMuAJO_M2pxb1Q9zNjWeS6o]]></FromUserName></xml>"),
											@ExampleObject(
													name = "store-audit",
													value = "<xml><MsgType><![CDATA[event]]></MsgType>"
															+ "<Event><![CDATA[add_store_audit_info]]></Event>"
															+ "<audit_id><![CDATA[123456]]></audit_id>"
															+ "<status><![CDATA[2]]></status><reason><![CDATA[]]></reason>"
															+ "<is_upgrade><![CDATA[0]]></is_upgrade>"
															+ "<poiid><![CDATA[poi-001]]></poiid></xml>")
										}),
								@Content(
										mediaType = "text/xml",
										schema = @Schema(implementation = WechatOpenCallbackEventXmlDoc.class)),
								@Content(
										mediaType = "text/plain",
										schema = @Schema(implementation = WechatOpenCallbackEventXmlDoc.class))
							}),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "authorizerAppId",
						required = true,
						description = "授权方 appid（**查 wechat_auth 主键**；查不到或无 company_id → 404 fail）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "signature", required = false,
						description = "明文推送签名 SHA1(sort(token,timestamp,nonce))（**报文无 Encrypt 时使用**）",
						example = "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "msg_signature", required = false,
						description = "加密推送签名 SHA1(sort(token,timestamp,nonce,encrypt))（**报文含 Encrypt 时使用**）",
						example = "b94a8fe5ccb19ba61c4c0873d391e987982fbbd4", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "timestamp", required = false,
						description = "时间戳（参与签名排序；trim 后使用）", example = "1765123200",
						schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "nonce", required = false,
						description = "随机串（参与签名排序；trim 后使用）", example = "nonce-001",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，**text/plain 文本 success**（已分发、或加密/非 event/未知事件被忽略，均返回 success）。",
				content =
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string", description = "固定 success", allowableValues = {"success"}),
								examples = @ExampleObject(name = "success", value = "success"))),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（标准 ApiResult）：@RequestBody 必填，报文缺失/不可读 → 「请求体格式错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenCallbackUnreadableBody400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unreadable-body",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "**HTTP 403 且响应体为空串**：已配置 token 且对应模式的签名缺失/不匹配。",
				content = @Content),
		@ApiResponse(
				responseCode = "404",
				description = "**HTTP 404，text/plain 文本 fail**：路径 appid 查不到 wechat_auth 或其 company_id 为空。",
				content =
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string", description = "固定 fail", allowableValues = {"fail"}),
								examples = @ExampleObject(name = "unknown-app", value = "fail"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenCallbackServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/{authorizerAppId}",
			consumes = {MediaType.APPLICATION_XML_VALUE, "text/xml", MediaType.TEXT_PLAIN_VALUE},
			produces = MediaType.TEXT_PLAIN_VALUE)
	public ResponseEntity<String> handleMessage(
			@PathVariable String authorizerAppId,
			@RequestParam(value = "signature", required = false) String signature,
			@RequestParam(value = "msg_signature", required = false) String msgSignature,
			@RequestParam(value = "timestamp", required = false) String timestamp,
			@RequestParam(value = "nonce", required = false) String nonce,
			@RequestBody String body,
			@Parameter(hidden = true) HttpServletRequest request) {
		String appId = authorizerAppId == null ? "" : authorizerAppId.trim();
		WechatAuth auth = wechatAuthMapper.selectById(appId);
		if (auth == null || auth.getCompanyId() == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("fail");
		}

		if (callbackVerifyToken.isEmpty()) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}
		if (!postCallbackSignatureMatches(body, signature, msgSignature, timestamp, nonce)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}
		String replaySig = resolveReplaySignature(body, signature, msgSignature);
		if (!replayGuard.assertFreshAndOnce(
				nonce, timestamp, replaySig, callbackSkewSeconds, Math.max(1, callbackSkewSeconds * 2))) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
		}

		Optional<WechatOpenPlatformCallbackXmlSupport.ParsedEventXml> parsed =
				WechatOpenPlatformCallbackXmlSupport.tryParsePlaintextEventXml(body);
		if (parsed.isEmpty()) {
			log.debug("wechat callback: unsupported or encrypted payload, uri={}", request.getRequestURI());
			return ResponseEntity.ok("success");
		}
		WechatOpenPlatformCallbackXmlSupport.ParsedEventXml p = parsed.get();
		if (!"event".equalsIgnoreCase(p.msgType())) {
			return ResponseEntity.ok("success");
		}
		String ev = p.event();
		if ("modify_store_audit_info".equalsIgnoreCase(ev)) {
			Map<String, Object> wxPayload = new LinkedHashMap<>();
			wxPayload.put("audit_id", p.auditId());
			wxPayload.put("status", p.status().isEmpty() ? null : p.status());
			wxPayload.put("reason", p.reason());
			wxShopsUpdateDispatchPublisher.publish(wxPayload);
			return ResponseEntity.ok("success");
		}
		if ("add_store_audit_info".equalsIgnoreCase(ev)) {
			Map<String, Object> wxPayload = new LinkedHashMap<>();
			wxPayload.put("audit_id", p.auditId());
			wxPayload.put("status", p.status().isEmpty() ? null : p.status());
			wxPayload.put("reason", p.reason());
			wxPayload.put("is_upgrade", p.isUpgrade().isEmpty() ? null : p.isUpgrade());
			wxPayload.put("poiid", p.poiid());
			wxShopsAddDispatchPublisher.publish(wxPayload);
			return ResponseEntity.ok("success");
		}
		if (!"subscribe".equalsIgnoreCase(ev) && !"unsubscribe".equalsIgnoreCase(ev)) {
			return ResponseEntity.ok("success");
		}

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("openId", p.fromUserName());
		payload.put("authorizerAppId", appId);
		payload.put("company_id", auth.getCompanyId());
		payload.put("event", ev.toLowerCase());
		wechatSubscribeDispatchPublisher.publish(payload);
		return ResponseEntity.ok("success");
	}

	/**
	 * Plaintext push: {@code signature} = SHA1(sort(token, timestamp, nonce)).
	 * Encrypted push (openid platform): {@code msg_signature} = SHA1(sort(token, timestamp, nonce,
	 * encrypt)).
	 */
	private boolean postCallbackSignatureMatches(
			String body,
			String signature,
			String msgSignature,
			String timestamp,
			String nonce) {
		String ts = timestamp == null ? "" : timestamp.trim();
		String n = nonce == null ? "" : nonce.trim();
		String encrypt = extractEncryptPayload(body);
		if (!encrypt.isEmpty()) {
			String ms = msgSignature == null ? "" : msgSignature.trim();
			if (ms.isEmpty()) {
				return false;
			}
			return sha1SignatureMatchesFour(callbackVerifyToken, ts, n, encrypt, ms);
		}
		String sig = signature == null ? "" : signature.trim();
		if (sig.isEmpty()) {
			return false;
		}
		return sha1SignatureMatchesThree(callbackVerifyToken, ts, n, sig);
	}

	private static String resolveReplaySignature(String body, String signature, String msgSignature) {
		String encrypt = extractEncryptPayload(body);
		if (!encrypt.isEmpty()) {
			return msgSignature == null ? "" : msgSignature.trim();
		}
		return signature == null ? "" : signature.trim();
	}

	private static String extractEncryptPayload(String rawBody) {
		if (rawBody == null || rawBody.isBlank()) {
			return "";
		}
		int open = rawBody.indexOf("<Encrypt>");
		if (open < 0) {
			return "";
		}
		int close = rawBody.indexOf("</Encrypt>", open);
		if (close < 0) {
			return "";
		}
		String inner = rawBody.substring(open + "<Encrypt>".length(), close).trim();
		if (inner.startsWith("<![CDATA[")) {
			int end = inner.indexOf("]]>");
			if (end > "<![CDATA[".length()) {
				return inner.substring("<![CDATA[".length(), end).trim();
			}
		}
		return inner;
	}

	private static boolean sha1SignatureMatches(
			String token, String timestamp, String nonce, String echostr, String signature) {
		String[] arr = new String[] {token, timestamp, nonce, echostr};
		Arrays.sort(arr);
		String plain = arr[0] + arr[1] + arr[2] + arr[3];
		String computed = sha1HexLower(plain);
		return computed.equalsIgnoreCase(signature == null ? "" : signature.trim());
	}

	private static boolean sha1SignatureMatchesThree(
			String token, String timestamp, String nonce, String signature) {
		String[] arr = new String[] {token, timestamp, nonce};
		Arrays.sort(arr);
		String plain = arr[0] + arr[1] + arr[2];
		String computed = sha1HexLower(plain);
		return computed.equalsIgnoreCase(signature == null ? "" : signature.trim());
	}

	private static boolean sha1SignatureMatchesFour(
			String token, String timestamp, String nonce, String encrypt, String msgSignature) {
		String[] arr = new String[] {token, timestamp, nonce, encrypt};
		Arrays.sort(arr);
		String plain = arr[0] + arr[1] + arr[2] + arr[3];
		String computed = sha1HexLower(plain);
		return computed.equalsIgnoreCase(msgSignature == null ? "" : msgSignature.trim());
	}

	private static String sha1HexLower(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-1");
			byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(digest.length * 2);
			for (byte b : digest) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new ResourceException("SHA-1 algorithm not available");
		}
	}
}
