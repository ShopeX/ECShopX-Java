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
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitBatchSendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitBatchSendBodyDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitBatchSendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitCreateBodyDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitPrepareFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitSingleSendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitSingleSendBodyDoc;
import cn.shopex.ecshopx.shuyun.api.callback.v1.doc.ShuyunOfflineBenefitSingleSendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.service.openplatform.OfflineBenefitCallbackService;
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
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "数云-线下权益回调", description = "数云线下权益创建、单笔发放与批量发放回调（签名校验 + 幂等）")
@RestController("shuyunOfflineBenefitCallbackV1")
@RequestMapping("/api/v1")
public class ShuyunOfflineBenefitCallbackController {

	private final InboundSignedCallbackPreparer preparer;
	private final OfflineBenefitCallbackService offlineBenefitCallbackService;

	public ShuyunOfflineBenefitCallbackController(
			InboundSignedCallbackPreparer preparer,
			OfflineBenefitCallbackService offlineBenefitCallbackService) {
		this.preparer = preparer;
		this.offlineBenefitCallbackService = offlineBenefitCallbackService;
	}

	@Operation(
			summary = "数云线下权益创建回调",
			description =
					"鉴权面：**第三方签名回调**（无 admin/front JWT 注解；`api.callback` 包不属任何 springdoc 分组，"
							+ "仅出现在默认规格 `/v3/api-docs`）。MD5 签名 = "
							+ "`md5(secret + 排序 query(去 sign) 与请求时间 KV + rawBody + secret)`，"
							+ "**raw body 默认参与签名**；时间窗默认 ±300s，Redis 防重放 TTL 600s。"
							+ "**双路径等价**：/api/v1/shuyun/... 与 /api/v1/third/shuyun/... 同一方法。"
							+ "租户识别：query appId → body appId → platCode / limitShops[].platCode → benefitId 影子反查"
							+ "（**创建报文通常无 benefitId**，故一般须带 appId 或 platCode）；"
							+ "资格校验（auth_value/is_enabled=1/app_id+app_secret/access_token/is_over_due≠1）不过 → "
							+ "403 SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE。"
							+ "**benefitId 不由入参决定**：按 benefitName（trim）在 kaquan_discount_cards 查 "
							+ "company_id + title + kq_status=0，唯一命中后 **benefitId = 本地 card_id**；"
							+ "无命中 → NO_MATCHING_COUPON_TEMPLATE，多命中 → AMBIGUOUS_COUPON_TEMPLATE_MATCH。"
							+ "startTime/endTime 必填，接受 **Unix 秒 / ISO 日期时间 / yyyy-MM-dd HH:mm:ss**（系统时区）；"
							+ "getStartTime/getEndTime 可选，不可解析写 null 不报错。"
							+ "conditionGroup/limitShops/limitCustomers/actionType/actionValue/quantity/"
							+ "canGiftGiving/limitExchangeNum **原样序列化为 condition_limits_json**（无字段级校验）。"
							+ "**成功恒 HTTP 200，code=10000、message 空串、data.benefitId 为 card_id 字符串**；"
							+ "同公司同 benefitId 已存在则 UPDATE（幂等 upsert）。"
							+ "业务错误 → **真实 422**（data 为**空对象**）；前置校验失败 → **真实 400/403，仅 {code,msg}**。"
							+ "**副作用**：INSERT 或 UPDATE shuyun_offline_benefit；写入 Redis 防重放键。",
			operationId = "shuyun.open-platform.callback.offline-benefit.create",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appId", required = false,
						description = "数云应用 ID（租户识别第一优先级；缺失时用 body.appId 或 platCode）",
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
							description = "权益创建 JSON（benefitName + startTime/endTime；整个 raw body 参与验签）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunOfflineBenefitCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "benefit-create",
															value = "{\"appId\":\"sy-app-001\",\"benefitName\":\"门店满减券\","
																	+ "\"startTime\":\"2026-12-08 00:00:00\","
																	+ "\"endTime\":\"2026-12-31 23:59:59\","
																	+ "\"clientId\":\"client-001\",\"quantity\":1,"
																	+ "\"limitShops\":[{\"platCode\":\"TMALL\",\"shopCode\":\"S001\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200：{code:10000, message:\"\", data:{benefitId}}；benefitId 为本地 card_id 字符串。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitCreateSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "created",
												value = "{\"code\":10000,\"message\":\"\",\"data\":{\"benefitId\":\"88\"}}"))),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 不是 JSON 对象 → {code:400,msg:INVALID_JSON}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "invalid-json",
												value = "{\"code\":400,\"msg\":\"INVALID_JSON\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403：租户/签名/防重放/资格校验失败 → {code:403,msg:标识}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "app-id-required",
											value = "{\"code\":403,\"msg\":\"APP_ID_REQUIRED\"}"),
									@ExampleObject(
											name = "not-eligible",
											value = "{\"code\":403,\"msg\":\"SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description = "真实 HTTP 422：业务错误 → {code:422,message:异常文案,data:{}}（**data 为空对象**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitCreateBizFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "no-template",
											value = "{\"code\":422,\"message\":\"NO_MATCHING_COUPON_TEMPLATE\",\"data\":{}}"),
									@ExampleObject(
											name = "ambiguous-template",
											value = "{\"code\":422,\"message\":\"AMBIGUOUS_COUPON_TEMPLATE_MATCH\",\"data\":{}}"),
									@ExampleObject(
											name = "invalid-time",
											value = "{\"code\":422,\"message\":\"invalid startTime or endTime\",\"data\":{}}")
								}))
	})
	@PostMapping(
			value = {
				"/shuyun/open-platform/callback/offline-benefit/create",
				"/third/shuyun/open-platform/callback/offline-benefit/create"
			},
			name = "数云线下权益创建回调",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> create(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		InboundPrepareResult prepared = prepare(request);
		if (prepared instanceof InboundPrepareResult.Err err) {
			return err.response();
		}
		PreparedInboundCallback ctx = ((InboundPrepareResult.Ok) prepared).prepared();
		try {
			String benefitId = offlineBenefitCallbackService.create(ctx.companyId(), ctx.body());
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("benefitId", benefitId);
			return ResponseEntity.ok(mapOf(10000, "", data));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(422).body(mapOf(422, e.getMessage(), new LinkedHashMap<>()));
		}
	}

	@Operation(
			summary = "数云线下权益单笔发放回调",
			description =
					"鉴权面：**第三方签名回调**（无 admin/front JWT 注解；`api.callback` 包不属任何 springdoc 分组，"
							+ "仅出现在默认规格 `/v3/api-docs`）。MD5 签名 = "
							+ "`md5(secret + 排序 query(去 sign) 与请求时间 KV + rawBody + secret)`，"
							+ "**raw body 默认参与签名**；时间窗默认 ±300s，Redis 防重放 TTL 600s。"
							+ "**双路径等价**：/api/v1/shuyun/... 与 /api/v1/third/shuyun/... 同一方法。"
							+ "租户识别：query appId → body appId → platCode / limitShops[].platCode → benefitId 影子反查；"
							+ "资格校验不过 → 403 SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE。"
							+ "业务必填：requestId（**幂等键**）、benefitId（须已登记）、**customerId（标量，非数组）**。"
							+ "**与批量发放不同：发放同步执行**（sendBatchProcessor.process）；"
							+ "同 requestId 已存在且仍 pending 时**会再执行一次发放**再回放结果。"
							+ "**HTTP 200 的 code 由结果推导**：benefitCode 非空 → 10000；"
							+ "为空且 message 含「异步发放处理中」→ 10001；其它 → **50001（发券失败也返回 200）**。"
							+ "data 恒 2 键：batchId（**回显 requestId**）、benefitCode（未出券为空串）；"
							+ "失败 message 取**首条明细 fail_reason**，无则「发券失败」。"
							+ "业务参数错误 → **真实 422**（data 两键均空串）；前置校验失败 → **真实 400/403，仅 {code,msg}**。"
							+ "**副作用**：事务内 INSERT 批次与单条明细（初始 status=FAILURE），同步发券并回写明细/批次；"
							+ "写入 Redis 防重放键。",
			operationId = "shuyun.open-platform.callback.offline-benefit.single-send",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appId", required = false,
						description = "数云应用 ID（租户识别第一优先级；缺失时用 body.appId / platCode / benefitId 反查）",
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
							description = "单笔发放 JSON（requestId + benefitId + customerId；整个 raw body 参与验签）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunOfflineBenefitSingleSendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "single-send",
															value = "{\"appId\":\"sy-app-001\",\"requestId\":\"req-20261208-0002\","
																	+ "\"benefitId\":\"88\",\"customerId\":\"102\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200：{code,message,data:{batchId,benefitCode}}；"
								+ "code 10000 成功 / 10001 处理中 / **50001 发券失败（仍 200）**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitSingleSendSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "sent",
											summary = "发券成功（含券码）",
											value = "{\"code\":10000,\"message\":\"发送成功\","
													+ "\"data\":{\"batchId\":\"req-20261208-0002\",\"benefitCode\":\"KQ202612080001\"}}"),
									@ExampleObject(
											name = "processing",
											summary = "仍在处理（10001）",
											value = "{\"code\":10001,\"message\":\"异步发放处理中，请稍后重试本接口或依赖数云明细推送获取结果\","
													+ "\"data\":{\"batchId\":\"req-20261208-0002\",\"benefitCode\":\"\"}}"),
									@ExampleObject(
											name = "send-failed",
											summary = "发券失败（50001，HTTP 仍 200）",
											value = "{\"code\":50001,\"message\":\"发券失败\","
													+ "\"data\":{\"batchId\":\"req-20261208-0002\",\"benefitCode\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 不是 JSON 对象 → {code:400,msg:INVALID_JSON}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "invalid-json",
												value = "{\"code\":400,\"msg\":\"INVALID_JSON\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403：租户/签名/防重放/资格校验失败 → {code:403,msg:标识}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "invalid-sign",
											value = "{\"code\":403,\"msg\":\"INVALID_SIGN\"}"),
									@ExampleObject(
											name = "replay",
											value = "{\"code\":403,\"msg\":\"REPLAY_OR_STALE\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422：业务参数错误 → {code:422,message,data:{batchId:\"\",benefitCode:\"\"}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitSingleSendBizFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-customer",
											value = "{\"code\":422,\"message\":\"customerId required\","
													+ "\"data\":{\"batchId\":\"\",\"benefitCode\":\"\"}}"),
									@ExampleObject(
											name = "benefit-not-found",
											value = "{\"code\":422,\"message\":\"benefit not found\","
													+ "\"data\":{\"batchId\":\"\",\"benefitCode\":\"\"}}")
								}))
	})
	@PostMapping(
			value = {
				"/shuyun/open-platform/callback/offline-benefit/single-send",
				"/third/shuyun/open-platform/callback/offline-benefit/single-send"
			},
			name = "数云线下权益单笔发放回调",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> singleSend(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		InboundPrepareResult prepared = prepare(request);
		if (prepared instanceof InboundPrepareResult.Err err) {
			return err.response();
		}
		PreparedInboundCallback ctx = ((InboundPrepareResult.Ok) prepared).prepared();
		try {
			Map<String, String> data = offlineBenefitCallbackService.singleSend(ctx.companyId(), ctx.body());
			String benefitCode = data.getOrDefault("benefitCode", "");
			String msg = data.getOrDefault("message", "");
			int code = 10000;
			if (!StringUtils.hasText(benefitCode)) {
				code = msg.contains("异步发放处理中") ? 10001 : 50001;
			}
			Map<String, Object> payload = new LinkedHashMap<>();
			payload.put("batchId", data.get("batchId"));
			payload.put("benefitCode", benefitCode);
			return ResponseEntity.ok(mapOf(code, msg, payload));
		} catch (IllegalArgumentException e) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("batchId", "");
			data.put("benefitCode", "");
			return ResponseEntity.status(422).body(mapOf(422, e.getMessage(), data));
		}
	}

	@Operation(
			summary = "数云线下权益批量发放回调",
			description =
					"鉴权面：**第三方签名回调**（无 admin/front JWT 注解；`api.callback` 包不属任何 springdoc 分组，"
							+ "仅出现在默认规格 `/v3/api-docs`）。MD5 签名 = "
							+ "`md5(secret + 排序 query(去 sign) 与请求时间 KV + rawBody + secret)`，"
							+ "secret 为平台级 callback-identity-secret，**raw body 默认参与签名**；"
							+ "时间窗默认 ±300s，Redis 防重放 TTL 600s。"
							+ "**双路径等价**：/api/v1/shuyun/... 与 /api/v1/third/shuyun/... 同一方法。"
							+ "租户识别：query appId → body appId → platCode / limitShops[].platCode → "
							+ "**benefitId 影子反查**（shuyun_offline_benefit；多条 → 403 AMBIGUOUS_BENEFIT_ID，"
							+ "有 benefitId 但查无登记 → 403 OFFLINE_BENEFIT_NOT_REGISTERED）。"
							+ "**资格校验在防重放之后**：auth_value、is_enabled=1、app_id/app_secret、access_token 均须非空"
							+ "且 is_over_due≠1，否则 **403 SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE**。"
							+ "业务：requestId 必填且为**幂等键**（同公司同 requestId 直接回放已有批次状态）；"
							+ "benefitId 须已登记；**customerList 须为 1..1000 条数组，元素只能是字符串或数字且非空**。"
							+ "**成功恒 HTTP 200 且 code=10000**，data.batchId **回显 requestId**；"
							+ "message 随批次状态：pending/processing → 异步处理中提示，其它 → 发送成功。"
							+ "业务参数错误 → **真实 HTTP 422**（code 422，data.batchId 空串）；"
							+ "前置校验失败 → **真实 400/403，仅 {code,msg} 两键、无 data**。"
							+ "**副作用**：事务内 INSERT 批次与逐条明细（明细初始 status=FAILURE），"
							+ "随后**异步线程池执行发放**；写入 Redis 防重放键。",
			operationId = "shuyun.open-platform.callback.offline-benefit.batch-send",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appId", required = false,
						description = "数云应用 ID（租户识别第一优先级；缺失时用 body.appId / platCode / benefitId 反查）",
						example = "sy-app-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sign", required = false,
						description = "签名（**优先于 SY-Request-Sign 头**；均缺失 → 403 INVALID_SIGN）",
						example = "3f2a9c1d4e5b6a7c8d9e0f1a2b3c4d5e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "callBackTime", required = false,
						description = "legacy 请求时间（**SY-Request-Time 头优先**；秒或毫秒 epoch；缺失 → 403 REPLAY_OR_STALE）",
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
							description = "批量发放 JSON（requestId + benefitId + customerList；整个 raw body 参与验签）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShuyunOfflineBenefitBatchSendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "batch-send",
															value = "{\"appId\":\"sy-app-001\",\"requestId\":\"req-20261208-0001\","
																	+ "\"benefitId\":\"88\",\"customerList\":[\"102\",\"103\"],"
																	+ "\"sendRemark\":\"门店周年庆\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200：{code:10000, message, data:{batchId}}；batchId 回显 requestId。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitBatchSendSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "accepted",
											summary = "已建批次，异步发放中",
											value = "{\"code\":10000,\"message\":\"异步批量发放处理中，请稍后重试或依赖数云明细推送获取结果\","
													+ "\"data\":{\"batchId\":\"req-20261208-0001\"}}"),
									@ExampleObject(
											name = "finished",
											summary = "批次已完成（含同 requestId 幂等回放）",
											value = "{\"code\":10000,\"message\":\"发送成功\","
													+ "\"data\":{\"batchId\":\"req-20261208-0001\"}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 不是 JSON 对象 → {code:400,msg:INVALID_JSON}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "invalid-json",
												value = "{\"code\":400,\"msg\":\"INVALID_JSON\"}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：租户/签名/防重放/资格校验失败 → {code:403,msg:标识}（**无 data 键**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitPrepareFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "invalid-sign",
											value = "{\"code\":403,\"msg\":\"INVALID_SIGN\"}"),
									@ExampleObject(
											name = "not-eligible",
											value = "{\"code\":403,\"msg\":\"SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE\"}"),
									@ExampleObject(
											name = "not-registered",
											value = "{\"code\":403,\"msg\":\"OFFLINE_BENEFIT_NOT_REGISTERED\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422：业务参数错误 → {code:422,message:异常文案,data:{batchId:\"\"}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunOfflineBenefitBatchSendBizFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "empty-list",
											value = "{\"code\":422,\"message\":\"customerList must not be empty\","
													+ "\"data\":{\"batchId\":\"\"}}"),
									@ExampleObject(
											name = "benefit-not-found",
											value = "{\"code\":422,\"message\":\"benefit not found\",\"data\":{\"batchId\":\"\"}}")
								}))
	})
	@PostMapping(
			value = {
				"/shuyun/open-platform/callback/offline-benefit/batch-send",
				"/third/shuyun/open-platform/callback/offline-benefit/batch-send"
			},
			name = "数云线下权益批量发放回调",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> batchSend(
			@Parameter(hidden = true) HttpServletRequest request) throws IOException {
		InboundPrepareResult prepared = prepare(request);
		if (prepared instanceof InboundPrepareResult.Err err) {
			return err.response();
		}
		PreparedInboundCallback ctx = ((InboundPrepareResult.Ok) prepared).prepared();
		try {
			Map<String, String> data = offlineBenefitCallbackService.batchSend(ctx.companyId(), ctx.body());
			Map<String, Object> payload = new LinkedHashMap<>();
			payload.put("batchId", data.get("batchId"));
			return ResponseEntity.ok(mapOf(10000, data.getOrDefault("message", ""), payload));
		} catch (IllegalArgumentException e) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("batchId", "");
			return ResponseEntity.status(422).body(mapOf(422, e.getMessage(), data));
		}
	}

	private InboundPrepareResult prepare(HttpServletRequest request) throws IOException {
		String raw = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
		return preparer.prepare(request, raw, InboundSignedPrepareMode.OFFLINE_BENEFIT);
	}

	private static Map<String, Object> mapOf(int code, String message, Map<String, Object> data) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("code", code);
		body.put("message", message == null ? "" : message);
		body.put("data", data);
		return body;
	}
}
