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

package cn.shopex.ecshopx.wsugc.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageDashboardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageDashboardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageMarkReadBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageMarkReadBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontMessageMarkReadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageDashboardService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageDetailService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageListService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageMarkReadService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-UGC消息", description = "H5/wxapp 消息桌面、列表、详情与标记已读")
@FrontAuth
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true)
@RestController("wsugcFrontV1Message")
@RequestMapping("/api/v1/h5app")
public class MessageController {

	private final FrontUgcMessageMarkReadService frontUgcMessageMarkReadService;
	private final FrontUgcMessageDashboardService frontUgcMessageDashboardService;
	private final FrontUgcMessageDetailService frontUgcMessageDetailService;
	private final FrontUgcMessageListService frontUgcMessageListService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final Environment environment;

	public MessageController(
			FrontUgcMessageMarkReadService frontUgcMessageMarkReadService,
			FrontUgcMessageDashboardService frontUgcMessageDashboardService,
			FrontUgcMessageDetailService frontUgcMessageDetailService,
			FrontUgcMessageListService frontUgcMessageListService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			Environment environment) {
		this.frontUgcMessageMarkReadService = frontUgcMessageMarkReadService;
		this.frontUgcMessageDashboardService = frontUgcMessageDashboardService;
		this.frontUgcMessageDetailService = frontUgcMessageDetailService;
		this.frontUgcMessageListService = frontUgcMessageListService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.environment = environment;
	}

	@Operation(
			summary = "消息桌面",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。**无 query、无 body**。"
							+ "**JWT 会员必需**（≤0 → 嵌入 422「会员id不能为空！」，**无 local 兜底**）；"
							+ "company_id 取 claims（≤0 归 1）。"
							+ "**成功为标准 ApiResult，data 恒 2 键**：**dashboard_info 恒 null**（占位），"
							+ "**message_info 恒 5 元素**，顺序固定 system → reply → like → favoritePost → followerUser。"
							+ "每元素 3 键 {type, unread_nums, recent_message}；recent_message 恒 2 键 {total_count, list}，"
							+ "**list 最多 1 条**（该类型 created 最新一条，无消息 → []），消息行恒 11 键"
							+ "（message_id/from_user_id/to_user_id 为**字符串**，created 数值，另有 created_text=MM-dd 与 created_moment 相对时间）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.ugc.message.dashboard")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={dashboard_info:null, message_info:[5 组]}。"
								+ "失败同 200：{data:{message:\"会员id不能为空！\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontMessageDashboardSuccessEnvelopeDoc.class,
									WsugcFrontMessageDashboardBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "reply 有消息、其余为空（节选 2 组，实际恒 5 组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"dashboard_info\":null,"
															+ "\"message_info\":[{\"type\":\"system\",\"unread_nums\":0,"
															+ "\"recent_message\":{\"total_count\":0,\"list\":[]}},"
															+ "{\"type\":\"reply\",\"unread_nums\":2,\"recent_message\":{"
															+ "\"total_count\":5,\"list\":[{\"message_id\":\"7001\","
															+ "\"from_nickname\":\"张三\",\"from_user_id\":\"102\","
															+ "\"to_nickname\":\"李四\",\"to_user_id\":\"101\","
															+ "\"title\":\"回复了您\",\"content\":\"写得真好\",\"type\":\"reply\","
															+ "\"created\":1765123200,\"created_text\":\"12-07\","
															+ "\"created_moment\":\"5分钟前\"}]}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无任何消息（5 组的 list 均为 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"dashboard_info\":null,"
															+ "\"message_info\":[{\"type\":\"system\",\"unread_nums\":0,"
															+ "\"recent_message\":{\"total_count\":0,\"list\":[]}}]}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "claims 无有效会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员id不能为空！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/ugc/message/dashboard", name = "消息桌面")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMessageDashboard(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long authUserId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			authUserId = parseLongFlexible(claimUid, 0L);
		}

		if (authUserId <= 0L) {
			throw new ResourceException("会员id不能为空！", 422);
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		if (companyId <= 0L) {
			companyId = 1L;
		}

		List<Map<String, Object>> messageInfo =
				frontUgcMessageDashboardService.buildMessageDashboard(companyId, authUserId);

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("dashboard_info", null);
		data.put("message_info", messageInfo);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "消息列表",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。无 body。"
							+ "**JWT 会员必需**（≤0 → 嵌入 422「会员id不能为空！」）；company_id 取 claims（≤0 归 1）。"
							+ "**page 缺省 1、pageSize 缺省 30**（非正/非数字回落缺省，**无上限截断**）；"
							+ "type 非空白时按消息类型精确过滤。"
							+ "**sort 格式「{字段} [asc|desc]」**，字段白名单 created/updated/message_id；"
							+ "**created 恒倒序（忽略方向）**；其它字段按方向排序后追加 created 倒序；非法/缺省 → created 倒序。"
							+ "**成功为标准 ApiResult，data 双形态**：**无命中 → 空数组 []**；否则 {list,total_count}。"
							+ "行与消息详情格式化行同源（18 固定键 + 条件 from_userInfo/postInfo/commentInfo），"
							+ "**但本端点把 type 作为 filterTopType**：**type=followerUser 追加 mutal_follow**；"
							+ "**type=system 且 sub_type=refusePost/refuseComment 时改写 title/content**。"
							+ "副作用：无（只读 SELECT + 会员资料）。",
			operationId = "h5app.wxapp.ugc.message.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；非正/非数字回落 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（缺省 30；非正/非数字回落 30；**无上限截断**）",
						example = "30", schema = @Schema(type = "string", defaultValue = "30")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "type", required = false,
						description = "消息类型过滤（**同时决定行内追加键**：followerUser → mutal_follow；system → 拒绝文案改写）",
						example = "reply",
						schema = @Schema(type = "string", allowableValues = {
							"system", "reply", "like", "favoritePost", "followerUser"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sort", required = false,
						description = "排序（「{字段} [asc|desc]」；字段白名单 created/updated/message_id；"
								+ "**created 恒倒序**；非法/缺省 → created 倒序）",
						example = "updated desc", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={list,total_count} 或空数组 []。"
								+ "失败同 200：{data:{message:\"会员id不能为空！\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontMessageListSuccessEnvelopeDoc.class,
									WsugcFrontMessageListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "reply 列表（行键按字母序，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"comment_id\":9001,\"company_id\":38,\"content\":\"写得真好\","
															+ "\"created\":1765123200,\"created_moment\":\"5分钟前\","
															+ "\"created_text\":\"2026-12-07\",\"from_nickname\":\"张三\","
															+ "\"from_user_id\":\"102\",\"hasread\":false,"
															+ "\"message_id\":\"7001\",\"post_id\":8001,\"source\":1,"
															+ "\"sub_type\":\"replyComment\",\"title\":\"回复了您\","
															+ "\"to_nickname\":\"李四\",\"to_user_id\":\"101\",\"type\":\"reply\","
															+ "\"updated\":1765123200}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-follower",
											summary = "type=followerUser：行内追加 mutal_follow",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"message_id\":\"7002\",\"type\":\"followerUser\","
															+ "\"mutal_follow\":1}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（**data 为空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-member",
											summary = "claims 无有效会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员id不能为空！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/ugc/message/list", name = "消息列表")
	public ResponseEntity<ApiResult<Object>> getMessageList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "pageSize", required = false) String pageSize,
			@RequestParam(value = "type", required = false) String type,
			@RequestParam(value = "sort", required = false) String sort) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long authUserId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			authUserId = parseLongFlexible(claimUid, 0L);
		}

		if (authUserId <= 0L) {
			throw new ResourceException("会员id不能为空！", 422);
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		if (companyId <= 0L) {
			companyId = 1L;
		}

		int pageNo = parsePageQueryInt(page, 1);
		int pageSz = parsePageQueryInt(pageSize, 30);

		String typeFilter = null;
		if (type != null && StringUtils.hasText(type.trim())) {
			typeFilter = type.trim();
		}

		Object data =
				frontUgcMessageListService.buildMessageList(
						companyId, authUserId, typeFilter, pageNo, pageSz, sort, "zh-CN");

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置已读",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "**会员 ID 取自 claims**（local profile 下允许 body user_id 兜底）；"
							+ "仍 ≤0 → UnauthorizedException「只有会员才可以设置已读」→ **真实 401 固定英文文案**（原文案不出现）。"
							+ "**type 必填**（trim 后空白 → **嵌入 400「消息类型type不能为空」**）。"
							+ "**成功为标准 ApiResult，data 恒 4 键 {hasread:1, message:\"设置已读成功\", to_user_id, type}**"
							+ "（hasread 是**整数 1**，不是布尔）。"
							+ "**副作用**：UPDATE message SET has_read=true WHERE type=? AND to_user_id=?；"
							+ "**不带 company_id 条件、不校验影响行数**（无匹配也返回成功）。",
			operationId = "h5app.wxapp.ugc.message.settohasread",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置已读入参（type；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontMessageMarkReadBodyDoc.class),
											examples =
													@ExampleObject(
															name = "mark-read",
															value = "{\"type\":\"reply\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "type", required = false,
						description = "消息类型（**JSON 请求下被 body 覆盖**；必填语义，空白 → 嵌入 400）",
						example = "reply",
						schema = @Schema(type = "string", allowableValues = {
							"system", "reply", "like", "favoritePost", "followerUser"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 4 键。"
								+ "参数失败同 200：{data:{message:\"消息类型type不能为空\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontMessageMarkReadSuccessEnvelopeDoc.class,
									WsugcFrontMessageMarkReadBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hasread\":1,"
															+ "\"message\":\"设置已读成功\",\"to_user_id\":102,"
															+ "\"type\":\"reply\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "type 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"消息类型type不能为空\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法，或**无有效会员 ID**（「只有会员才可以设置已读」被固定英文覆盖）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/ugc/message/setTohasRead", name = "设置已读")
	public ResponseEntity<ApiResult<Map<String, Object>>> setTohasRead(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long userId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local && merged.containsKey("user_id")) {
			userId = parseLongFlexible(merged.get("user_id"), 0L);
		}

		if (userId <= 0L) {
			throw new UnauthorizedException("只有会员才可以设置已读");
		}

		Object typeRaw = merged.get("type");
		String type = typeRaw == null ? "" : typeRaw.toString().trim();
		if (!StringUtils.hasText(type)) {
			throw new BadRequestException("消息类型type不能为空");
		}

		frontUgcMessageMarkReadService.markRead(userId, type);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("hasread", 1);
		data.put("message", "设置已读成功");
		data.put("to_user_id", userId);
		data.put("type", type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "消息详情",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。无 body。"
							+ "**JWT 会员必需**（≤0 → 嵌入 422「会员id不能为空！」）；company_id 取 claims（≤0 归 1）。"
							+ "**message_id 缺省/空白/非数字/查无都不报错**，返回 message_info=null。"
							+ "**成功为标准 ApiResult，data 恒 1 键 message_info，三形态**："
							+ "null；**message_id 解析为 0 且命中 → 原始列 16 键**；否则**格式化 18 键 + 条件嵌入**"
							+ "（from_userInfo / postInfo / commentInfo，键按字母序）。"
							+ "**本端点 filterTopType=null**：不做 system 拒绝文案改写，也不追加 mutal_follow。"
							+ "副作用：无（只读 SELECT + 会员资料；**不标记已读**）。",
			operationId = "h5app.wxapp.ugc.message.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "message_id", required = false,
						description = "消息 ID（缺省/空白/非数字/查无 → message_info=null；"
								+ "**解析为 0 且命中时返回原始列形态**）",
						example = "7001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data.message_info 为格式化行 / 原始列行 / null。"
								+ "失败同 200：{data:{message:\"会员id不能为空！\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontMessageDetailSuccessEnvelopeDoc.class,
									WsugcFrontMessageDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "格式化行 + 评论嵌入（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message_info\":{"
															+ "\"comment_id\":9001,\"commentInfo\":{\"comment_id\":9001,"
															+ "\"content\":\"写得真好\",\"like_status\":0,\"child\":[]},"
															+ "\"company_id\":38,\"content\":\"写得真好\",\"created\":1765123200,"
															+ "\"created_moment\":\"5分钟前\",\"created_text\":\"2026-12-07\","
															+ "\"from_nickname\":\"张三\",\"from_user_id\":\"102\","
															+ "\"from_userInfo\":{\"nickname\":\"张三\",\"user_id\":102},"
															+ "\"hasread\":false,\"message_id\":\"7001\",\"post_id\":8001,"
															+ "\"source\":1,\"sub_type\":\"replyComment\",\"title\":\"回复了您\","
															+ "\"to_nickname\":\"李四\",\"to_user_id\":\"101\",\"type\":\"reply\","
															+ "\"updated\":1765123200}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "message_id 缺省/非法/查无（**null**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message_info\":null}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "claims 无有效会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员id不能为空！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：Bearer JWT 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403：claims.disabled 为真 → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/ugc/message/detail", name = "消息详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMessageDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "message_id", required = false) String messageId) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long authUserId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			authUserId = parseLongFlexible(claimUid, 0L);
		}

		if (authUserId <= 0L) {
			throw new ResourceException("会员id不能为空！", 422);
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		if (companyId <= 0L) {
			companyId = 1L;
		}

		Map<String, Object> messageInfo =
				frontUgcMessageDetailService.buildMessageDetail(companyId, messageId, "zh-CN");

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("message_info", messageInfo);
		Map<String, Object> sorted = new LinkedHashMap<>(new TreeMap<>(data));
		return ResponseEntity.ok(ApiResult.ok(sorted));
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static int parsePageQueryInt(String raw, int defaultVal) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return defaultVal;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			return v <= 0 ? defaultVal : v;
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}
}
