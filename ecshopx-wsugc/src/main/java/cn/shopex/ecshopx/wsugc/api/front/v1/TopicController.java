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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontParamTypeMismatch400EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTopicCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTopicCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTopicCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTopicDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTopicListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.topic.FrontUgcTopicCreateService;
import cn.shopex.ecshopx.wsugc.service.topic.FrontUgcTopicListService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicDetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true)
@RestController("wsugcFrontV1Topic")
@RequestMapping("/api/v1/h5app")
public class TopicController {

	private final FrontUgcTopicCreateService frontUgcTopicCreateService;
	private final FrontUgcTopicListService frontUgcTopicListService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final TopicDetailService topicDetailService;
	private final Environment environment;

	public TopicController(
			FrontUgcTopicCreateService frontUgcTopicCreateService,
			FrontUgcTopicListService frontUgcTopicListService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			TopicDetailService topicDetailService,
			Environment environment) {
		this.frontUgcTopicCreateService = frontUgcTopicCreateService;
		this.frontUgcTopicListService = frontUgcTopicListService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.topicDetailService = topicDetailService;
		this.environment = environment;
	}

	@Tag(name = "H5-UGC话题", description = "H5/wxapp 话题的创建、列表与详情")
	@Operation(
			summary = "创建话题",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body；"
							+ "**只提取 topic_id/topic_name/user_id/company_id 四键**。"
							+ "会员 ID 取 claims（≤0 → 嵌入 422「只有会员才可以创建话题」；local 下可 body user_id 兜底）；"
							+ "**写库 company_id 取 claims，缺省 1**；mobile 取 claims.mobile（缺失写 \"0\"，但不返回）。"
							+ "**topic_name 必填**（trim 后空白 → 422「话题名称不能为空」）；"
							+ "**同名判定按入参 company_id 范围计数**：入参 company_id 缺失/null/空白/非数字 → "
							+ "**查重条件为 company_id IS NULL**（与写库公司无关）→ 命中则 422「同名话题已存在」；"
							+ "**topic_id 虽被提取但服务侧不读取**（只新建）。"
							+ "话题名送微信文本安全检测：pass→status 1、risky→4、其它（关闭检测/token 失败/异常）→0。"
							+ "**成功为标准 ApiResult，data 恒 17 键**（键按字母序）：**不含 mobile**，"
							+ "**operator_id 恒 null**（DB 仍写 0），ai/manual_verify_time 与两个 refuse_reason 恒 null，"
							+ "is_top/p_order 恒 0、source/enabled 恒 1，user_id 输出 int，message 三态。"
							+ "**副作用**：INSERT wsugc_topic；调用微信内容安全接口。",
			operationId = "h5app.wxapp.ugc.topic.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "话题入参（topic_name 必填；topic_id 提取但不使用；company_id 仅决定查重范围）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontTopicCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "topic-create",
															value = "{\"topic_name\":\"夏日穿搭\",\"company_id\":38}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topic_name", required = false,
						description = "话题名称（**JSON 请求下被 body 覆盖**；必填语义）",
						example = "夏日穿搭", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topic_id", required = false,
						description = "话题 ID（**被提取但服务侧不读取**）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**只决定同名校验范围，不改变写库公司**；缺失/非数字 → 查 company_id IS NULL）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 17 键（含 message）。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontTopicCreateSuccessEnvelopeDoc.class,
									WsugcFrontTopicCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "检测通过（operator_id 与审核时间恒 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"ai_refuse_reason\":null,\"ai_verify_time\":null,"
															+ "\"company_id\":38,\"created\":1765123200,\"enabled\":1,"
															+ "\"is_top\":0,\"manual_refuse_reason\":null,"
															+ "\"manual_verify_time\":null,\"message\":\"创建成功\","
															+ "\"operator_id\":null,\"p_order\":0,\"source\":1,"
															+ "\"status\":1,\"topic_id\":7,\"topic_name\":\"夏日穿搭\","
															+ "\"updated\":1765123200,\"user_id\":102}}"),
									@ExampleObject(
											name = "success-review",
											summary = "待人工审核（status=0，检测关闭或失败）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_id\":8,"
															+ "\"status\":0,\"message\":\"话题已提交，人工审核中\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "topic_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"话题名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同公司同名（嵌入 422）",
											value = "{\"data\":{\"message\":\"同名话题已存在\",\"status_code\":422}}")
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
	@FrontAuth
	@PostMapping(value = "/wxapp/ugc/topic/create", name = "创建话题")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTopic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> params = extractFilterParams(merged);

		long userId = 0L;
		long companyId = parseLongFlexible(claims.get("company_id"), 1L);
		Object claimUid = claims.get("user_id");
		if (claimUid != null && authUserIdTruthy(claimUid)) {
			userId = parseLongFlexible(claimUid, 0L);
		}

		boolean local = this.environment.acceptsProfiles(Profiles.of("local"));
		if (userId <= 0L && local && params.containsKey("user_id")) {
			userId = parseLongFlexible(params.get("user_id"), 0L);
		}

		if (userId <= 0L) {
			throw new ResourceException("只有会员才可以创建话题");
		}

		Object mob = claims.get("mobile");
		String mobile = mob == null ? "0" : mob.toString();

		Map<String, Object> data = frontUgcTopicCreateService.createForMember(params, userId, companyId, mobile);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> extractFilterParams(Map<String, Object> merged) {
		Map<String, Object> params = new LinkedHashMap<>();
		if (merged.containsKey("topic_id")) {
			params.put("topic_id", merged.get("topic_id"));
		}
		if (merged.containsKey("topic_name")) {
			params.put("topic_name", merged.get("topic_name"));
		}
		if (merged.containsKey("user_id")) {
			params.put("user_id", merged.get("user_id"));
		}
		if (merged.containsKey("company_id")) {
			params.put("company_id", merged.get("company_id"));
		}
		return params;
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
			summary = "话题详情",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "**company 属性须为正整数 Integer/Long**，否则真实 401。无 body。"
							+ "**topic_id 缺省/空白/非数字 → 直接 topic_info=null**（不查库）；数字 → 按 company_id 精确查 LIMIT 1。"
							+ "**成功为标准 ApiResult；data.topic_info 三形态**："
							+ "查无 → **null**；命中但 **status≠1 → 空数组 [] 且 data 追加 message「话题的状态不是已审核」**；"
							+ "status=1 → 详情对象（17 基础键 + 派生/条件键，键按字母序）。"
							+ "**不按 enabled 过滤**。派生：created>0 追加 **created_text（无 updated_text）**；"
							+ "**manual_verify_time>0 转为十进制秒字符串**（非日期文本）；"
							+ "**ai_verify_time 原样数值**（0 仍是数值 0，不转字符串）；status_text 恒「审核通过」；"
							+ "user_id≠0 追加 userInfo（会员资料非空走 H5 白名单不含 mobile；"
							+ "**会员资料为空则透传微信用户全字段**）；**user_id 为 0/null 时移除 mobile 键**。"
							+ "**语言切片硬编码 zh-CN**：命中多语言表则覆盖 topic_name/ai_refuse_reason/manual_refuse_reason，"
							+ "并追加对应 **_lang** 键（{\"zh-CN\":值}）。"
							+ "副作用：无（只读 SELECT + 多语言表 + 会员资料）。",
			operationId = "h5app.wxapp.ugc.topic.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topic_id", required = false,
						description = "话题 ID（**缺省/空白/非数字 → topic_info=null，不查库**；查无同样为 null）",
						example = "7", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；topic_info 为详情对象 / 空数组（status≠1，另带 message）/ null。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontTopicDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中且已审核（节选派生键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_info\":{"
															+ "\"topic_id\":7,\"topic_name\":\"夏日穿搭\",\"user_id\":102,"
															+ "\"company_id\":38,\"enabled\":1,\"status\":1,"
															+ "\"status_text\":\"审核通过\",\"is_top\":0,\"p_order\":0,"
															+ "\"created\":1765123200,"
															+ "\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"ai_verify_time\":0,\"manual_verify_time\":\"1765123200\","
															+ "\"mobile\":\"13800000000\","
															+ "\"topic_name_lang\":{\"zh-CN\":\"夏日穿搭\"},"
															+ "\"userInfo\":{\"nickname\":\"张三\",\"user_id\":102}}}}"),
									@ExampleObject(
											name = "success-not-approved",
											summary = "命中但 status≠1（topic_info 为空数组 + message）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"message\":\"话题的状态不是已审核\",\"topic_info\":[]}}"),
									@ExampleObject(
											name = "success-null",
											summary = "查无或 topic_id 非法（topic_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"topic_info\":null}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 属性缺失或非正整数 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/ugc/topic/detail", name = "话题详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTopicDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "topic_id", required = false) String topicId) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (cidAttr instanceof Integer i && i > 0) {
			companyId = i.longValue();
		} else if (cidAttr instanceof Long l && l > 0L) {
			companyId = l;
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		final String langTag = "zh-CN";
		LinkedHashMap<String, Object> inner = topicDetailService.buildH5TopicDetailRowMap(companyId, topicId, langTag);

		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("topic_info", null);
		if (inner != null && !inner.isEmpty()) {
			Object st = inner.get("status");
			if (!Integer.valueOf(1).equals(normalizedTopicStatus(st))) {
				body.put("topic_info", List.of());
				body.put("message", "话题的状态不是已审核");
			} else {
				body.put("topic_info", inner);
			}
		}

		Map<String, Object> data = new LinkedHashMap<>(new TreeMap<>(body));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Integer normalizedTopicStatus(Object st) {
		if (st == null) {
			return null;
		}
		if (st instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(st.toString().trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "话题列表",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "**company 属性须为正整数 Integer/Long**，否则真实 401。无 body。"
							+ "**查询恒限定 enabled=1 且 status=1**。"
							+ "**topic_name 过滤双通道**：先查 zh-CN 多语言表的 **包含匹配**（%name%），"
							+ "命中则改为 **topic_id IN (...)**；未命中才回落主表 **前缀 LIKE**（name%）。"
							+ "空白/空串视为未传；反斜杠、百分号、下划线被转义。"
							+ "**sort 格式「字段 方向」**（单空格分隔，方向大小写不敏感）；"
							+ "字段白名单 12 个：p_order/created/updated/topic_id/user_id/status/source/is_top/"
							+ "enabled/operator_id/company_id/topic_name；**非白名单或格式不符一律静默回落默认**"
							+ "（p_order 升序 + created 降序），**不报错**；除 p_order 外都追加 p_order 升序作次级排序。"
							+ "**pageSize>0 才分页**（Page 关闭 count 查询，total_count 由独立 selectCount 得出）；"
							+ "**pageSize≤0 → 不分页，返回全部命中行**；page≤0 被 MyBatis-Plus 归一为第 1 页。"
							+ "**total_count=0 → data 直接为空数组 []**；否则 {list,total_count}（键按字母序）。"
							+ "行 = toH5TopicListRowMap：**只输出 8 基础键**"
							+ "（topic_id/topic_name/user_id/p_order/created/source/status/manual_verify_time），"
							+ "**company_id 返回前被移除**，**无 mobile/enabled/is_top/updated/ai_verify_time/拒绝原因**。"
							+ "派生：created>0 追加 created_text（**无 updated_text**）；"
							+ "manual_verify_time>0 转十进制秒字符串；status_text 恒「审核通过」；"
							+ "user_id≠0 追加 userInfo（会员资料为空时透传微信用户全字段）；"
							+ "zh-CN 切片覆盖 topic_name 并追加 topic_name_lang。"
							+ "**传 topic_name 时每行追加 rank**（展示名 trim 后与入参相等 → -1，否则 topic_id），"
							+ "并按 rank、topic_id 升序**覆盖 SQL 排序**。"
							+ "副作用：无（只读 SELECT + 多语言表 + 会员资料）。",
			operationId = "h5app.wxapp.ugc.topic.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**int 绑定**，缺省 1；≤0 归一为第 1 页；非数字 → 真实 400）",
						example = "1", schema = @Schema(type = "integer", format = "int32", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**int 绑定**，缺省 30；**≤0 → 不分页返回全部命中行**；非数字 → 真实 400）",
						example = "30", schema = @Schema(type = "integer", format = "int32", defaultValue = "30")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topic_name", required = false,
						description = "话题名过滤（**多语言表包含匹配优先，命中则 topic_id IN；否则主表前缀 LIKE**；"
								+ "空白视为未传；**非空时每行追加 rank 并改为 rank/topic_id 排序**）",
						example = "夏日", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sort", required = false,
						description = "排序「字段 方向」（如 `created desc`）；字段须属 12 项白名单，方向 asc/desc；"
								+ "**非法值静默回落 p_order asc + created desc，不报错**",
						example = "created desc", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 为 {list,total_count} 或**空数组 []**（命中 0）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontTopicListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "未传 topic_name（8 基础键 + 派生；无 company_id/mobile）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"topic_id\":7,\"topic_name\":\"夏日穿搭\",\"user_id\":102,"
															+ "\"p_order\":0,\"created\":1765123200,"
															+ "\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"source\":1,\"status\":1,\"status_text\":\"审核通过\","
															+ "\"manual_verify_time\":\"1765123200\","
															+ "\"topic_name_lang\":{\"zh-CN\":\"夏日穿搭\"},"
															+ "\"userInfo\":{\"nickname\":\"张三\",\"user_id\":102}}],"
															+ "\"total_count\":12}}"),
									@ExampleObject(
											name = "success-with-name",
											summary = "传 topic_name（每行含 rank；完全同名排最前）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"topic_id\":7,\"topic_name\":\"夏日穿搭\",\"rank\":-1,"
															+ "\"user_id\":0,\"status_text\":\"审核通过\"},"
															+ "{\"topic_id\":9,\"topic_name\":\"夏日穿搭春季\",\"rank\":9}],"
															+ "\"total_count\":2}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "命中 0（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：page/pageSize 为 int 绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: {参数名}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontParamTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: pageSize\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 属性缺失或非正整数 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/ugc/topic/list", name = "话题列表")
	public ResponseEntity<ApiResult<Object>> getTopicList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "30") int pageSize,
			@RequestParam(value = "topic_name", required = false) String topicName,
			@RequestParam(value = "sort", required = false) String sort) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (cidAttr instanceof Integer i && i > 0) {
			companyId = i.longValue();
		} else if (cidAttr instanceof Long l && l > 0L) {
			companyId = l;
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Object raw = frontUgcTopicListService.buildH5TopicList(companyId, page, pageSize, topicName, sort);
		if (raw instanceof List<?>) {
			return ResponseEntity.ok(ApiResult.ok(raw));
		}
		if (raw instanceof Map<?, ?> rawMap) {
			TreeMap<String, Object> sorted = new TreeMap<>();
			for (Map.Entry<?, ?> e : rawMap.entrySet()) {
				Object k = e.getKey();
				if (k instanceof String sk) {
					sorted.put(sk, e.getValue());
				}
			}
			return ResponseEntity.ok(ApiResult.ok(new LinkedHashMap<>(sorted)));
		}
		throw new IllegalStateException("unexpected topic list payload type");
	}
}
