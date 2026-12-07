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
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerCreateFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerStatBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontFollowerStatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerCreateService;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerListService;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerStatService;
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
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-UGC关注", description = "H5/wxapp 博主关注/取消关注、粉丝列表与统计")
@FrontAuth
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true)
@RestController("wsugcFrontV1Follower")
@RequestMapping("/api/v1/h5app")
public class FollowerController {

	private final FrontUgcFollowerCreateService frontUgcFollowerCreateService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final Environment environment;
	private final FrontUgcFollowerListService frontUgcFollowerListService;
	private final FrontUgcFollowerStatService frontUgcFollowerStatService;

	public FollowerController(
			FrontUgcFollowerCreateService frontUgcFollowerCreateService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			Environment environment,
			FrontUgcFollowerListService frontUgcFollowerListService,
			FrontUgcFollowerStatService frontUgcFollowerStatService) {
		this.frontUgcFollowerCreateService = frontUgcFollowerCreateService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.environment = environment;
		this.frontUgcFollowerListService = frontUgcFollowerListService;
		this.frontUgcFollowerStatService = frontUgcFollowerStatService;
	}

	@Operation(
			summary = "关注取消关注",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。"
							+ "**粉丝 ID 取自 claims**（≤0 → 嵌入 422「粉丝id不能为空！」；"
							+ "local profile 下允许 body follower_user_id 兜底，company_id 固定 1）。"
							+ "**user_id 是被关注的博主 ID，键必须存在**（缺失 → **嵌入 400「缺少必填字段: user_id」**）；"
							+ "等于自己 → 422「不能关注自己！」。"
							+ "**切换语义**：无记录 → INSERT 并 action=follow；已有未禁用 → disabled=true 并 unfollow；"
							+ "已有已禁用 → disabled=false 并 follow；切换回读为空 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult，data 恒 2 键 {action, followers}**（followers 为该博主有效粉丝总数）。"
							+ "**副作用**：写 follower 表；首次关注插「关注了您」消息（异常吞掉）；增减 Redis 粉丝计数。",
			operationId = "h5app.wxapp.ugc.follower.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "关注入参（user_id=博主；local 下可带 follower_user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontFollowerCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "follower-create",
															value = "{\"user_id\":101}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "**被关注的博主会员 ID**（JSON 请求下被 body 覆盖；键必须存在，否则嵌入 400）",
						example = "101", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "follower_user_id", required = false,
						description = "粉丝会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={action,followers}。"
								+ "失败同 200：{data:{message,status_code:400|422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontFollowerCreateSuccessEnvelopeDoc.class,
									WsugcFrontFollowerCreateFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-follow",
											summary = "首次关注",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"follow\",\"followers\":12}}"),
									@ExampleObject(
											name = "success-unfollow",
											summary = "再次调用取消关注",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":"
															+ "{\"action\":\"unfollow\",\"followers\":11}}"),
									@ExampleObject(
											name = "fail-missing-user-id",
											summary = "缺 user_id（**嵌入 400**）",
											value = "{\"data\":{\"message\":\"缺少必填字段: user_id\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-self",
											summary = "关注自己（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能关注自己！\",\"status_code\":422}}")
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
	@PostMapping(value = "/wxapp/ugc/follower/create", name = "关注取消关注")
	public ResponseEntity<ApiResult<Map<String, Object>>> createFollow(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		long followerUserId = 0L;
		long companyId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			followerUserId = parseLongFlexible(claimUid, 0L);
			companyId = parseLongFlexible(claims.get("company_id"), 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (followerUserId <= 0L && local && merged.containsKey("follower_user_id")) {
			followerUserId = parseLongFlexible(merged.get("follower_user_id"), 0L);
			companyId = 1L;
		}

		if (followerUserId <= 0L) {
			throw new ResourceException("粉丝id不能为空！");
		}

		if (!merged.containsKey("user_id")) {
			throw new BadRequestException("缺少必填字段: user_id");
		}

		long bloggerUserId = parseLongFlexible(merged.get("user_id"), 0L);
		if (bloggerUserId == followerUserId) {
			throw new ResourceException("不能关注自己！");
		}

		Map<String, Object> data =
				frontUgcFollowerCreateService.create(merged, bloggerUserId, followerUserId, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	@Operation(
			summary = "关注粉丝列表",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。无 body。"
							+ "**JWT 会员必需**（≤0 → 嵌入 422「会员id不能为空！」；local 下可用 query user_id 兜底）。"
							+ "**列表主体 user_id 参数三态**：**未传 → 422「用户信息不完整」**；传空串 → 用 JWT 会员；"
							+ "传值 → 用该值（解析失败回落 JWT 会员）。"
							+ "**company_id 缺省/≤0 归 1（不取 claims 公司）**；"
							+ "page_no 缺省 1（非正/非数字回落）；page_size 缺省 20（**只接受 1..50**）。"
							+ "**user_type=user → 我关注的人**（取 follower_user_id）；其它值/缺省 → 我的粉丝（取 user_id）。"
							+ "查询 disabled=false + company_id + 主体 ID，created 倒序分页。"
							+ "**成功为标准 ApiResult，data 恒 3 键 {list,pager,total_count}**；行恒 4 键"
							+ "（user_id/nickname/headimgurl/**mutal_follow 原拼写**）；"
							+ "对端 ID≤0 时用官方账号展示配置；**对端查不到 nickname → 422「用户信息不完整」**。"
							+ "副作用：无（只读 SELECT + 会员微信资料 + 官方账号配置）。",
			operationId = "h5app.wxapp.ugc.follower.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "列表主体会员 ID（**未传 → 嵌入 422「用户信息不完整」**；空串 → 用 JWT 会员；"
								+ "传值 → 用该值；local 下也用作 JWT 缺失时的兜底）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_type", required = false,
						description = "列表方向（**user=我关注的人**；其它值/缺省=我的粉丝）",
						example = "follower",
						schema = @Schema(type = "string", allowableValues = {"user", "follower"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID 过滤（**缺省/非数字/≤0 归 1**，不取 claims 公司）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_no", required = false,
						description = "页码（缺省 1；非正/非数字回落 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（缺省 20；**只接受 1..50**，越界/非数字回落 20）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data={list,pager,total_count}（行恒 4 键）。"
								+ "失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontFollowerListSuccessEnvelopeDoc.class,
									WsugcFrontFollowerListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "我的粉丝（含互关标记）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"headimgurl\":\"https://cdn.example.com/a.png\","
															+ "\"mutal_follow\":1,\"nickname\":\"王五\",\"user_id\":103}],"
															+ "\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":20},"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关注关系",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"pager\":{\"count\":0,\"page_no\":1,\"page_size\":20},"
															+ "\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-missing-user-id",
											summary = "未传 user_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户信息不完整\",\"status_code\":422}}")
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
	@GetMapping(value = "/wxapp/ugc/follower/list", name = "关注粉丝列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getFollowerList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long jwtSubjectUserId = 0L;
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			jwtSubjectUserId = parseLongFlexible(claimUid, 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (jwtSubjectUserId <= 0L && local) {
			String localUid = request.getParameter("user_id");
			if (StringUtils.hasText(localUid)) {
				jwtSubjectUserId = parseLongFlexible(localUid, 0L);
			}
		}

		if (jwtSubjectUserId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		Long listUserId = jwtSubjectUserId;
		String q = request.getParameter("user_id");
		if (!(q != null && q.isEmpty())) {
			if (q == null) {
				listUserId = null;
			} else {
				listUserId = parseLongFlexible(q.trim(), jwtSubjectUserId);
			}
		}

		long companyIdFilter = parseLongFlexible(request.getParameter("company_id"), 1L);
		if (companyIdFilter <= 0L) {
			companyIdFilter = 1L;
		}

		int pageNo = 1;
		String pno = request.getParameter("page_no");
		if (StringUtils.hasText(pno)) {
			try {
				int v = Integer.parseInt(pno.trim());
				if (v > 0) {
					pageNo = v;
				}
			} catch (NumberFormatException ignored) {
				// keep default
			}
		}
		int pageSize = 20;
		String psz = request.getParameter("page_size");
		if (StringUtils.hasText(psz)) {
			try {
				int v = Integer.parseInt(psz.trim());
				if (v > 0 && v <= 50) {
					pageSize = v;
				}
			} catch (NumberFormatException ignored) {
				// keep default
			}
		}

		String userType = "user".equals(request.getParameter("user_type")) ? "user" : "follower";

		if (listUserId == null) {
			throw new ResourceException("用户信息不完整");
		}

		Map<String, Object> data =
				frontUgcFollowerListService.buildList(listUserId, companyIdFilter, userType, pageNo, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "粉丝统计",
			description =
					"鉴权面 front：**类级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。无 body。"
							+ "**JWT 会员必需**（≤0 → 嵌入 422「会员id不能为空！」）；company_id 取 claims（≤0 归 1）。"
							+ "**统计主体**：query user_id 非空且非 \"0\" → 用其值（解析失败回落 JWT 会员）；否则用 JWT 会员。"
							+ "**成功为标准 ApiResult，data 恒 9 键**：followers/idols/likes/userInfo/post_all_nums/"
							+ "unread_nums/**mutal_follow（原拼写）**/follow_status/draft_post。"
							+ "**userInfo 双形态**：资料缺失或白名单键全缺 → **[]**；否则仅 nickname/user_id/headimgurl/unionid 中存在的键。"
							+ "**draft_post 三形态**：query user_id 缺失/空/非正/不等于 JWT 会员 → **[]**；"
							+ "命中且有草稿 → {post_id,title,cover}；命中但无草稿 → {total_count,list:[]}。"
							+ "follow_status **Redis 关注哈希优先，回落 DB**；likes 统计该用户未删除笔记收到的有效点赞。"
							+ "副作用：无（只读 SELECT + Redis + 会员微信资料）。",
			operationId = "h5app.wxapp.ugc.follower.stat",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "统计主体会员 ID（非空且非 \"0\" 时生效；否则用 JWT 会员；"
								+ "**只有等于 JWT 会员时才返回草稿信息**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 9 键。"
								+ "失败同 200：{data:{message:\"会员id不能为空！\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontFollowerStatSuccessEnvelopeDoc.class,
									WsugcFrontFollowerStatBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-self",
											summary = "看自己主页（user_id=JWT 会员，含最新草稿）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"followers\":12,"
															+ "\"idols\":8,\"likes\":36,\"userInfo\":{\"nickname\":\"张三\","
															+ "\"user_id\":102,\"headimgurl\":\"\",\"unionid\":\"oU1\"},"
															+ "\"post_all_nums\":5,\"unread_nums\":2,\"mutal_follow\":0,"
															+ "\"follow_status\":0,\"draft_post\":{\"post_id\":8010,"
															+ "\"title\":\"未完成的笔记\",\"cover\":\"\"}}}"),
									@ExampleObject(
											name = "success-other",
											summary = "看他人主页（draft_post 恒 []，userInfo 可能为 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"followers\":3,"
															+ "\"idols\":1,\"likes\":4,\"userInfo\":[],"
															+ "\"post_all_nums\":2,\"unread_nums\":0,\"mutal_follow\":1,"
															+ "\"follow_status\":1,\"draft_post\":[]}}"),
									@ExampleObject(
											name = "success-no-draft",
											summary = "看自己但无草稿（draft_post 为包装对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draft_post\":"
															+ "{\"total_count\":0,\"list\":[]}}}"),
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
	@GetMapping(value = "/wxapp/ugc/follower/stat", name = "粉丝统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> getFollowerStat(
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
			throw new ResourceException("会员id不能为空！");
		}

		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		if (companyId <= 0L) {
			companyId = 1L;
		}

		long targetUserId = authUserId;
		String q = request.getParameter("user_id");
		if (q != null) {
			String t = q.trim();
			if (!t.isEmpty() && !"0".equals(t)) {
				targetUserId = parseLongFlexible(t, authUserId);
			}
		}
		if (targetUserId <= 0L) {
			throw new ResourceException("会员id不能为空！");
		}

		Map<String, Object> data =
				frontUgcFollowerStatService.buildStat(request, authUserId, companyId, targetUserId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
