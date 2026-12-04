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

package cn.shopex.ecshopx.workwechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatCustomerNotifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatAppNotifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportNotifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.service.WorkWechatAppNotifyService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatCustomerNotifyService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatReportNotifyService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = false,
		notFound = false)
@Tag(name = "企业微信回调", description = "企业微信服务器回调（公开端点，企微签名校验；notify/customer/report）")
@RestController("workWechatAdminV1Callback")
@RequestMapping("/api/v1/workwechat")
public class WorkWechatCallbackController {

	private final WorkWechatAppNotifyService workWechatAppNotifyService;
	private final WorkWechatCustomerNotifyService workWechatCustomerNotifyService;
	private final WorkWechatReportNotifyService reportNotifyService;

	public WorkWechatCallbackController(
			WorkWechatAppNotifyService workWechatAppNotifyService,
			WorkWechatCustomerNotifyService workWechatCustomerNotifyService,
			WorkWechatReportNotifyService reportNotifyService) {
		this.workWechatAppNotifyService = workWechatAppNotifyService;
		this.workWechatCustomerNotifyService = workWechatCustomerNotifyService;
		this.reportNotifyService = reportNotifyService;
	}

	@Operation(
			summary = "企业微信回调",
			description =
					"**鉴权面：公开回调（非 admin JWT）**——类无 @AdminAuth，OperatorJwtAuthenticationFilter 对 /api/v1/wor"
					+ "kwechat/notify/ 前缀显式跳过；安全性由企微 WXBizMsgCrypt 签名校验（配置 agents.app.token/aes_key + corpid；"
					+ "**token/aes_key 空白 → 422「企业微信配置无效」**，与 customer 回调不同）。@RequestMapping 无 method 限定（任意 HTTP "
					+ "method）；无 @Activated；类级 DINGO/DINGO_422/unauthorized=false。"
					+ "路径 corpid → Redis configcropid 取配置（无 → 422「您还没有配置企业微信信息！」）。"
					+ "**echostr 参数存在（含空值）→ URL 验证分支**：verifyUrl 成功 → 200 text/plain 解密明文；失败 → 200 空体。"
					+ "否则 body 非空 → decryptMsg：成功 → 解析事件 XML **仅记日志，无业务处理/无写库**（解析失败也仅 warn）→ 200 空体；解密失败/无 body → 200 "
					+ "空体。无 @ShopLog。",
			operationId = "workwechat.notify",
			parameters = {
				@Parameter(name = "corpid", in = ParameterIn.PATH, required = true,
						description = "企业微信 corpid（Redis configcropid 索引键）",
						example = "ww1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "msg_signature", in = ParameterIn.QUERY,
						description = "企业微信消息签名（缺失按空串参与验签，失败 → 200 空体）",
						example = "5d197f6fa8b17cbfd29a1a4b1345b6abc1567890", schema = @Schema(type = "string")),
				@Parameter(name = "timestamp", in = ParameterIn.QUERY,
						description = "时间戳（验签参数）", example = "1767225600", schema = @Schema(type = "string")),
				@Parameter(name = "nonce", in = ParameterIn.QUERY,
						description = "随机串（验签参数）", example = "abc123", schema = @Schema(type = "string")),
				@Parameter(name = "echostr", in = ParameterIn.QUERY,
						description = "URL 验证加密串（**参数存在即走验证分支，含空值**；成功返回解密明文 text/plain）",
						example = "encrypted-echostr", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "事件推送时为企微加密 XML 原文（POST）；GET URL 验证无 body",
							content =
									@Content(
											mediaType = "application/xml",
											schema = @Schema(type = "string"),
											examples =
													@ExampleObject(
															name = "encrypted-event",
															summary = "企微加密事件 XML（Encrypt 节点；解密后仅记日志）",
															value = "<xml><Encrypt><![CDATA[encrypted-event-payload]]></Encrypt></xml>"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三种形态：URL 验证成功 → text/plain 解密明文 echostr；验证失败/解密失败/事件仅日志/无 body → 空响应体；配置缺失/无效 → Dingo 信封 data.status_code=422。",
				content = {
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string"),
								examples =
										@ExampleObject(
												name = "verify-echo",
												summary = "URL 验证成功（解密明文 echostr）",
												value = "1234567890123456")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAppNotifyBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-config",
												summary = "配置无效（嵌入 422；HTTP 仍 200）",
												value = "{\"data\":{\"message\":\"企业微信配置无效\",\"status_code\":422}}"))
						}),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；本 service 无 catch-all，运行时异常（如 Redis 故障）走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@RequestMapping(value = "/notify/{corpid}", name = "企业微信回调")
	public ResponseEntity<?> notify(
			@Parameter(hidden = true) @PathVariable("corpid") String corpid,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "msg_signature", required = false) String msgSignature,
			@Parameter(hidden = true) @RequestParam(value = "timestamp", required = false) String timestamp,
			@Parameter(hidden = true) @RequestParam(value = "nonce", required = false) String nonce,
			@Parameter(hidden = true) @RequestParam(value = "echostr", required = false) String echostr,
			@Parameter(hidden = true) @RequestBody(required = false) String rawBody) {
		boolean echostrParamPresent = request.getParameter("echostr") != null;
		Map<String, String> queryParams = new LinkedHashMap<>();
		queryParams.put("msg_signature", msgSignature);
		queryParams.put("timestamp", timestamp);
		queryParams.put("nonce", nonce);
		queryParams.put("echostr", echostr);
		return workWechatAppNotifyService.handle(corpid, echostrParamPresent, queryParams, rawBody);
	}

	@Operation(
			summary = "客户联系回调",
			description =
					"**鉴权面：公开回调（非 admin JWT）**——类无 @AdminAuth，OperatorJwtAuthenticationFilter 对 /api/v1/wor"
					+ "kwechat/customer/notify/ 前缀显式跳过；安全性由企业微信 WXBizMsgCrypt 签名校验（配置 agents.customer.token/aes_key"
					+ " + corpid）。@RequestMapping 无 method 限定（**任意 HTTP method 均可**，清单以 GET 代表）；无 @Activated；类级 DINGO/DINGO_42"
					+ "2/unauthorized=false。"
					+ "路径 corpid → Redis workwechat:configcropid:{corpid} 取配置（无 → 422「您还没有配置企业微信信息！」；JSON 非法/agents・cus"
					+ "tomer 缺失 → 422「企业微信配置无效」）。"
					+ "**echostr 参数存在（含空值）→ URL 验证分支**：verifyUrl 成功 → 200 text/plain 解密明文 echostr；失败 → 200 空体。"
					+ "否则 body 非空 → decryptMsg：成功 → 解析事件 XML（ChangeType/UserID/ExternalUserID）→ add_external_contact/a"
					+ "dd_half_external_contact 触发好友关系落库（查企微成员手机号 → 匹配导购 → 按 unionid 找会员 → upsert work_wechat_rel + 写"
					+ " work_wechat_rel_logs；del 系仅日志）→ 200 空体；解密失败/无 body → 200 空体。"
					+ "其他内部异常 → 422「error.」（原文含句点）。无 @ShopLog。",
			operationId = "workwechat.customer.notify",
			parameters = {
				@Parameter(name = "corpid", in = ParameterIn.PATH, required = true,
						description = "企业微信 corpid（Redis configcropid 索引键）",
						example = "ww1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "msg_signature", in = ParameterIn.QUERY,
						description = "企业微信消息签名（缺失按空串参与验签，失败 → 200 空体）",
						example = "5d197f6fa8b17cbfd29a1a4b1345b6abc1567890", schema = @Schema(type = "string")),
				@Parameter(name = "timestamp", in = ParameterIn.QUERY,
						description = "时间戳（验签参数）", example = "1767225600", schema = @Schema(type = "string")),
				@Parameter(name = "nonce", in = ParameterIn.QUERY,
						description = "随机串（验签参数）", example = "abc123", schema = @Schema(type = "string")),
				@Parameter(name = "echostr", in = ParameterIn.QUERY,
						description = "URL 验证加密串（**参数存在即走验证分支，含空值**；成功返回解密明文 text/plain）",
						example = "encrypted-echostr", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "事件推送时为企微加密 XML 原文（POST）；GET URL 验证无 body",
							content =
									@Content(
											mediaType = "application/xml",
											schema = @Schema(type = "string"),
											examples =
													@ExampleObject(
															name = "encrypted-event",
															summary = "企微加密事件 XML（Encrypt 节点；解密后含 ChangeType/UserID/ExternalUserID）",
															value = "<xml><Encrypt><![CDATA[encrypted-event-payload]]></Encrypt></xml>"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三种形态：URL 验证成功 → text/plain 解密明文 echostr；验证失败/解密失败/事件处理完成/无 body → 空响应体；配置缺失/无效或内部异常 → Dingo 信封 data.status_code=422。",
				content = {
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string"),
								examples =
										@ExampleObject(
												name = "verify-echo",
												summary = "URL 验证成功（解密明文 echostr）",
												value = "1234567890123456")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatCustomerNotifyBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-config",
												summary = "配置缺失（嵌入 422；HTTP 仍 200）",
												value = "{\"data\":{\"message\":\"您还没有配置企业微信信息！\",\"status_code\":422}}"))
						}),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service 已捕获绝大多数异常转 422「error.」，通常仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@RequestMapping(value = "/customer/notify/{corpid}", name = "客户联系回调")
	public ResponseEntity<?> customerNotify(
			@Parameter(hidden = true) @PathVariable("corpid") String corpid,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "msg_signature", required = false) String msgSignature,
			@Parameter(hidden = true) @RequestParam(value = "timestamp", required = false) String timestamp,
			@Parameter(hidden = true) @RequestParam(value = "nonce", required = false) String nonce,
			@Parameter(hidden = true) @RequestParam(value = "echostr", required = false) String echostr,
			@Parameter(hidden = true) @RequestBody(required = false) String rawBody) {
		boolean echostrParamPresent = request.getParameter("echostr") != null;
		Map<String, String> queryParams = new LinkedHashMap<>();
		queryParams.put("msg_signature", msgSignature);
		queryParams.put("timestamp", timestamp);
		queryParams.put("nonce", nonce);
		queryParams.put("echostr", echostr);
		return workWechatCustomerNotifyService.handle(corpid, echostrParamPresent, queryParams, rawBody);
	}

	@Operation(
			summary = "通讯录回调",
			description =
					"**鉴权面：公开回调（非 admin JWT）**——类无 @AdminAuth，OperatorJwtAuthenticationFilter 对 /api/v1/wor"
					+ "kwechat/report/notify/ 前缀显式跳过；安全性由企微 WXBizMsgCrypt 签名校验（配置 agents.report.token/aes_key + "
					+ "corpid；**token/aes_key 空白视为配置无效**）。@RequestMapping 无 method 限定（任意 HTTP method）；无 @Activated；类级 DI"
					+ "NGO/DINGO_422/unauthorized=false。"
					+ "路径 corpid → Redis configcropid 取配置。**echostr 参数存在（含空值）→ URL 验证分支**：verifyUrl 成功 → 200 text/pl"
					+ "ain 解密明文；失败 → 200 空体。否则 body 非空 → decryptMsg：成功 → 解析事件 XML → ChangeType=update_user（Status 1/2 →"
					+ " is_valid true/false）/delete_user（is_valid=delete）触发导购同步（企微 user/get 取手机号/座机，均空 → 异常；按手机号匹配导购更新 is_va"
					+ "lid/work_userid 等）；其他 ChangeType 忽略 → 200 空体；解密失败/无 body → 200 空体。"
					+ "**catch(Exception) 兜底：一切异常（含配置缺失/无效）统一 422「error.」（原文案不透传，代码原样）**。无 @ShopLog。",
			operationId = "workwechat.report.notify",
			parameters = {
				@Parameter(name = "corpid", in = ParameterIn.PATH, required = true,
						description = "企业微信 corpid（Redis configcropid 索引键）",
						example = "ww1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "msg_signature", in = ParameterIn.QUERY,
						description = "企业微信消息签名（缺失按空串参与验签，失败 → 200 空体）",
						example = "5d197f6fa8b17cbfd29a1a4b1345b6abc1567890", schema = @Schema(type = "string")),
				@Parameter(name = "timestamp", in = ParameterIn.QUERY,
						description = "时间戳（验签参数）", example = "1767225600", schema = @Schema(type = "string")),
				@Parameter(name = "nonce", in = ParameterIn.QUERY,
						description = "随机串（验签参数）", example = "abc123", schema = @Schema(type = "string")),
				@Parameter(name = "echostr", in = ParameterIn.QUERY,
						description = "URL 验证加密串（**参数存在即走验证分支，含空值**；成功返回解密明文 text/plain）",
						example = "encrypted-echostr", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "事件推送时为企微加密 XML 原文（POST）；GET URL 验证无 body",
							content =
									@Content(
											mediaType = "application/xml",
											schema = @Schema(type = "string"),
											examples =
													@ExampleObject(
															name = "encrypted-event",
															summary = "企微加密通讯录事件 XML（解密后含 ChangeType/Status/UserID）",
															value = "<xml><Encrypt><![CDATA[encrypted-event-payload]]></Encrypt></xml>"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三种形态：URL 验证成功 → text/plain 解密明文 echostr；验证失败/解密失败/事件处理完成/忽略事件/无 body → 空响应体；任何异常 → Dingo 信封 data.message=error. + status_code=422。",
				content = {
						@Content(
								mediaType = "text/plain",
								schema = @Schema(type = "string"),
								examples =
										@ExampleObject(
												name = "verify-echo",
												summary = "URL 验证成功（解密明文 echostr）",
												value = "1234567890123456")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatReportNotifyBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-error",
												summary = "任何异常统一 error.（嵌入 422；HTTP 仍 200）",
												value = "{\"data\":{\"message\":\"error.\",\"status_code\":422}}"))
						}),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service catch-all 已覆盖绝大多数异常，通常仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@RequestMapping(value = "/report/notify/{corpid}", name = "通讯录回调")
	public ResponseEntity<?> reportNotify(
			@Parameter(hidden = true) @PathVariable("corpid") String corpid,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "msg_signature", required = false) String msgSignature,
			@Parameter(hidden = true) @RequestParam(value = "timestamp", required = false) String timestamp,
			@Parameter(hidden = true) @RequestParam(value = "nonce", required = false) String nonce,
			@Parameter(hidden = true) @RequestParam(value = "echostr", required = false) String echostr,
			@Parameter(hidden = true) @RequestBody(required = false) String rawBody) {
		boolean echostrParamPresent = request.getParameter("echostr") != null;
		Map<String, String> queryParams = new LinkedHashMap<>();
		queryParams.put("msg_signature", msgSignature);
		queryParams.put("timestamp", timestamp);
		queryParams.put("nonce", nonce);
		queryParams.put("echostr", echostr);
		return reportNotifyService.handle(corpid, echostrParamPresent, queryParams, rawBody);
	}
}
