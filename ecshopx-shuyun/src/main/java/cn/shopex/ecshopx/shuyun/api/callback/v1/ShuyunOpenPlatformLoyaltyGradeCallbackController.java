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
import cn.shopex.ecshopx.shuyun.auth.PreparedInboundCallback;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunLoyaltyGradeCallbackAckDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunLoyaltyGradeCallbackBodyDoc;
import cn.shopex.ecshopx.shuyun.service.openplatform.LoyaltyGradeCallbackService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "数云-开放平台回调", description = "数云开放平台入站签名回调（等级变更、线下权益、token）")
@RestController("shuyunOpenPlatformLoyaltyGradeCallbackV1")
@RequestMapping("/api/v1")
public class ShuyunOpenPlatformLoyaltyGradeCallbackController {

	private final InboundSignedCallbackPreparer preparer;
	private final LoyaltyGradeCallbackService loyaltyGradeCallbackService;

	public ShuyunOpenPlatformLoyaltyGradeCallbackController(
			InboundSignedCallbackPreparer preparer, LoyaltyGradeCallbackService loyaltyGradeCallbackService) {
		this.preparer = preparer;
		this.loyaltyGradeCallbackService = loyaltyGradeCallbackService;
	}

	@Operation(
			summary = "数云会员等级变更回调",
			description =
					"鉴权面：**第三方签名回调**（无 admin/front JWT 注解；`api.callback` 包不属任何 springdoc 分组，"
							+ "仅出现在默认规格 `/v3/api-docs`）。真实性由 **MD5 签名 + 时间窗 + Redis 防重放**保证："
							+ "`md5(secret + 排序后的 query(去 sign) 与请求时间 KV + rawBody + secret)`，"
							+ "secret 取平台配置 callback-identity-secret（**≠ 公司 app_secret**），"
							+ "**raw body 默认参与签名**（callback-sign-include-body=true）。"
							+ "**双路径等价**：/api/v1/shuyun/... 与 /api/v1/third/shuyun/... 指向同一方法。"
							+ "**入参为原始 JSON body**（自行读 inputStream，无 @RequestBody）：顶层须为对象。"
							+ "租户识别：query appId → body appId → body platCode / limitShops[].platCode（多条启用配置 → 40307）；"
							+ "**等级回调要求配置 is_enabled=1**（否则 40303，且该检查在验签之前）。"
							+ "时间窗默认 ±300s，防重放 TTL 600s（键 sha256(sign|time)，秒/毫秒 epoch 均可）。"
							+ "业务：id 须纯数字会员 ID；grade 缺失回落 gradeId；数字 grade 先匹配 "
							+ "membercard_grade.promotion_condition.total_consumption 再回落 external_id，非数字只匹配 external_id。"
							+ "**等级未变化直接返回成功（不写库）**；会员不存在 → 42201 MEMBER_NOT_FOUND。"
							+ "**应答恒 HTTP 200**，三键 {msg,code,success}（**均为字符串**）：成功 code=10000、success=true；"
							+ "失败 40001/40301..40307/42201/42203，msg 超 200 字符截断。"
							+ "**副作用**：UPDATE members.grade_id/updated；写入 Redis 防重放键。",
			operationId = "shuyun.open-platform.callback.loyalty-grade",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appId", required = false,
						description = "数云应用 ID（**租户识别第一优先级**；缺失时用 body.appId 或 platCode）",
						example = "sy-app-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sign", required = false,
						description = "签名（**优先于 SY-Request-Sign 头**；与 header 二选一，均缺失 → 40305 INVALID_SIGN）",
						example = "3f2a9c1d4e5b6a7c8d9e0f1a2b3c4d5e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "callBackTime", required = false,
						description = " legacy 请求时间（**SY-Request-Time 头优先**；秒或毫秒 epoch；缺失 → 40306 REPLAY_OR_STALE）",
						example = "1765123200", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "SY-Request-Sign", required = false,
						description = "签名头（query sign 缺失时使用；大小写变体 Sy-Request-Sign 同样接受）",
						example = "3f2a9c1d4e5b6a7c8d9e0f1a2b3c4d5e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "SY-Request-Time", required = false,
						description = "请求时间头（**优先于 callBackTime**；参与签名材料；超出时间窗 → 40306）",
						example = "1765123200", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "等级变更 JSON（id + grade/gradeId；**整个 raw body 参与验签**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunLoyaltyGradeCallbackBodyDoc.class),
											examples =
													@ExampleObject(
															name = "grade-change",
															value = "{\"appId\":\"sy-app-001\",\"id\":\"102\",\"grade\":\"2\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"**恒 HTTP 200**（含全部失败）：{msg,code,success}，值均为字符串。"
								+ "成功 10000/true；失败 40001/40301-40307/42201/42203 且 success=false。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunLoyaltyGradeCallbackAckDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已落库或等级未变化",
											value = "{\"msg\":\"\",\"code\":\"10000\",\"success\":\"true\"}"),
									@ExampleObject(
											name = "invalid-sign",
											summary = "验签失败",
											value = "{\"msg\":\"INVALID_SIGN\",\"code\":\"40305\",\"success\":\"false\"}"),
									@ExampleObject(
											name = "disabled",
											summary = "该公司未启用等级回调",
											value = "{\"msg\":\"LOYALTY_GRADE_CALLBACK_DISABLED\",\"code\":\"40303\",\"success\":\"false\"}"),
									@ExampleObject(
											name = "grade-not-mapped",
											summary = "等级未映射（业务失败）",
											value = "{\"msg\":\"GRADE_NOT_MAPPED\",\"code\":\"42201\",\"success\":\"false\"}")
								}))
	})
	@PostMapping(
			value = {
				"/shuyun/open-platform/callback/loyalty-grade",
				"/third/shuyun/open-platform/callback/loyalty-grade"
			},
			name = "数云会员等级变更回调",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> callback(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		String raw = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
		InboundPrepareResult prepared =
				preparer.prepare(request, raw, InboundSignedPrepareMode.LOYALTY_MEMBER_GRADE_CHANGE);
		if (prepared instanceof InboundPrepareResult.Err err) {
			return err.response();
		}
		PreparedInboundCallback ctx = ((InboundPrepareResult.Ok) prepared).prepared();
		try {
			loyaltyGradeCallbackService.applyGradeChange(ctx.companyId(), ctx.body());
		} catch (IllegalArgumentException e) {
			return fail("42201", truncate(e.getMessage()));
		} catch (Exception e) {
			return fail("42203", truncate(e.getClass().getSimpleName() + ": " + e.getMessage()));
		}
		Map<String, Object> ok = new LinkedHashMap<>();
		ok.put("msg", "");
		ok.put("code", "10000");
		ok.put("success", "true");
		return ResponseEntity.ok(ok);
	}

	private static ResponseEntity<Map<String, Object>> fail(String code, String msg) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("msg", msg == null ? "" : msg);
		body.put("code", code);
		body.put("success", "false");
		return ResponseEntity.ok(body);
	}

	private static String truncate(String msg) {
		if (msg == null) {
			return "";
		}
		return msg.length() > 200 ? msg.substring(0, 200) : msg;
	}
}
