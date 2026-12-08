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
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTagCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTagCreateBodyDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTagCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTagDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontTagListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.front.v1.doc.WsugcFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wsugc.service.tag.FrontUgcTagCreateService;
import cn.shopex.ecshopx.wsugc.service.tag.FrontUgcTagListService;
import cn.shopex.ecshopx.wsugc.service.tag.TagDetailService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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

@Tag(name = "H5-UGC图片标签", description = "H5/wxapp 图片标签的创建、列表与详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true)
@RestController("wsugcFrontV1Tag")
@RequestMapping("/api/v1/h5app")
public class TagController {

	private final FrontUgcTagCreateService frontUgcTagCreateService;
	private final TagDetailService tagDetailService;
	private final FrontUgcTagListService frontUgcTagListService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final Environment environment;

	public TagController(
			FrontUgcTagCreateService frontUgcTagCreateService,
			TagDetailService tagDetailService,
			FrontUgcTagListService frontUgcTagListService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			Environment environment) {
		this.frontUgcTagCreateService = frontUgcTagCreateService;
		this.tagDetailService = tagDetailService;
		this.frontUgcTagListService = frontUgcTagListService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.environment = environment;
	}

	@Operation(
			summary = "创建图片标签",
			description =
					"鉴权面 front：**方法级 @FrontAuth（分组默认 FrontToken）**；方法内再验 Bearer JWT"
							+ "（失败 → 真实 401；claims.disabled → 真实 403）。"
							+ "**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body；"
							+ "**只提取 tag_id/tag_name/user_id 三键**。"
							+ "会员 ID 取 claims（≤0 → 嵌入 422「只有会员才可以发布图片标签」；local 下可 body user_id 兜底）；"
							+ "company_id 取 claims，缺省 1；mobile 取 claims.mobile（缺失写 \"0\"）。"
							+ "**tag_name 必填**（trim 后空白 → 422「标签名称不能为空」）；"
							+ "**同名判定是全表计数（不带 company_id）→ 422「同名标签已存在」**；"
							+ "**tag_id 虽被提取但服务侧不读取**（只新建）。"
							+ "标签名送微信文本安全检测：pass→status 1、risky→4、其它→0。"
							+ "**成功为标准 ApiResult，data 恒 16 键**（键按字母序）：**不含 mobile**，"
							+ "**source/operator_id 恒 null**（DB 仍写 1/0），user_id 输出 int，message 三态。"
							+ "**副作用**：INSERT tag；调用微信内容安全接口。",
			operationId = "h5app.wxapp.ugc.tag.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "标签入参（tag_name 必填；tag_id 提取但不使用；local 下可带 user_id）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcFrontTagCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tag-create",
															value = "{\"tag_name\":\"穿搭\"}"))),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "tag_name", required = false,
						description = "标签名称（**JSON 请求下被 body 覆盖**；必填语义）",
						example = "穿搭", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "tag_id", required = false,
						description = "标签 ID（**被提取但服务侧不读取**）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 16 键（含 message）。"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WsugcFrontTagCreateSuccessEnvelopeDoc.class,
									WsugcFrontTagCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "检测通过（source/operator_id 恒 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"ai_refuse_reason\":null,\"ai_verify_time\":null,"
															+ "\"company_id\":38,\"created\":1765123200,\"enabled\":1,"
															+ "\"manual_refuse_reason\":null,\"manual_verify_time\":null,"
															+ "\"message\":\"创建成功\",\"operator_id\":null,\"p_order\":0,"
															+ "\"source\":null,\"status\":1,\"tag_id\":5,"
															+ "\"tag_name\":\"穿搭\",\"updated\":1765123200,\"user_id\":102}}"),
									@ExampleObject(
											name = "success-review",
											summary = "待人工审核（status=0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":6,"
															+ "\"status\":0,\"message\":\"标签已提交，人工审核中\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tag_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "全表同名（嵌入 422）",
											value = "{\"data\":{\"message\":\"同名标签已存在\",\"status_code\":422}}")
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
	@PostMapping(value = "/wxapp/ugc/tag/create", name = "创建图片标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTag(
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
			throw new ResourceException("只有会员才可以发布图片标签");
		}

		Object mob = claims.get("mobile");
		String mobile = mob == null ? "0" : mob.toString();

		Map<String, Object> data = frontUgcTagCreateService.createForMember(params, userId, companyId, mobile);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> extractFilterParams(Map<String, Object> merged) {
		Map<String, Object> params = new LinkedHashMap<>();
		if (merged.containsKey("tag_id")) {
			params.put("tag_id", merged.get("tag_id"));
		}
		if (merged.containsKey("tag_name")) {
			params.put("tag_name", merged.get("tag_name"));
		}
		if (merged.containsKey("user_id")) {
			params.put("user_id", merged.get("user_id"));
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
			summary = "标签详情",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "**company 属性须为正整数 Integer/Long**，否则真实 401。无 body。"
							+ "**tag_id 解析**：缺省/空白 → 查 tag_id IS NULL；数字 → 精确；**非数字 → 查 tag_id=-1**（通常查无）。"
							+ "**成功为标准 ApiResult，data 恒 1 键 tag_info**：查无 → **null**；命中 → 16 基础键 + 派生（键按字母序）。"
							+ "派生：created>0 追加 **created_text 与 updated_text（同值）**；"
							+ "**manual_verify_time>0 被替换为 yyyy-MM-dd HH:mm:ss 文本**；status_text；"
							+ "user_id≠0 追加 userInfo（H5 白名单，**不含 mobile**）；"
							+ "**user_id 为 0/null 时移除 mobile 键**；"
							+ "**ai_verify_time：null 保持 null、0 → 字符串 \"0\"、其它数值**。"
							+ "副作用：无（只读 SELECT + 会员资料）。",
			operationId = "h5app.wxapp.ugc.tag.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "tag_id", required = false,
						description = "标签 ID（缺省/空白 → 查 IS NULL；非数字 → 查 -1；查无 → tag_info=null）",
						example = "5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult，data.tag_info 为详情对象或 null。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcFrontTagDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（节选派生键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_info\":{"
															+ "\"tag_id\":5,\"tag_name\":\"穿搭\",\"user_id\":102,"
															+ "\"company_id\":38,\"status\":1,\"status_text\":\"审核通过\","
															+ "\"created\":1765123200,\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"updated_text\":\"2026-12-07 20:00:00\","
															+ "\"ai_verify_time\":\"0\",\"manual_verify_time\":0,"
															+ "\"mobile\":\"13800000000\","
															+ "\"userInfo\":{\"nickname\":\"张三\",\"user_id\":102}}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "查无（tag_info=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_info\":null}}")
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
	@GetMapping(value = "/wxapp/ugc/tag/detail", name = "标签详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "tag_id", required = false) String tagId) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (cidAttr instanceof Integer i && i > 0) {
			companyId = i.longValue();
		} else if (cidAttr instanceof Long l && l > 0L) {
			companyId = l;
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Map<String, Object> inner = tagDetailService.buildH5TagDetailResponse(companyId, tagId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>(inner);
		Map<String, Object> data = new LinkedHashMap<>(new TreeMap<>(body));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "标签列表",
			description =
					"鉴权面：**方法级 @FrontNoAuth → security=[]**（匿名可访问）；"
							+ "**company 属性须为正整数 Integer/Long**，否则真实 401。无 body。"
							+ "**查询恒限定 enabled=1 且 status=1**（本店铺已启用的审核通过标签）。"
							+ "**tag_name 非空 → 前缀 LIKE**（`name%`，反斜杠、百分号、下划线被转义）；空串视为未传。"
							+ "**sort 格式「字段 方向」**（单空格分隔，方向大小写不敏感）；"
							+ "字段白名单 11 个：p_order/created/updated/tag_id/user_id/status/enabled/source/"
							+ "operator_id/company_id/tag_name；**非白名单或格式不符一律静默回落默认**"
							+ "（p_order 升序 + created 降序），**不报错**；除 p_order 外都追加 p_order 升序作次级排序。"
							+ "**pageSize>0 才分页**（Page 关闭 count 查询，total_count 由独立 selectCount 得出）；"
							+ "**pageSize≤0 → 不分页，返回全部命中行**；page≤0 被 MyBatis-Plus 归一为第 1 页。"
							+ "**total_count=0 → data 直接为空数组 []**；否则 {list,total_count}（键按字母序）。"
							+ "行 = toH5ListRowMap：**16 基础键 + 派生键**；"
							+ "**与详情不同：mobile 键恒在**（stripMobile=false，值可 null，user_id 为 0 也不移除）；"
							+ "created>0 追加 created_text 与 **updated_text（同值）**；"
							+ "manual_verify_time>0 被替换为文本；status_text 恒「审核通过」；"
							+ "user_id≠0 追加 userInfo（H5 白名单，**不含 mobile**）。"
							+ "**传 tag_name 时每行追加 rank**（名称完全相等 → -1，否则 tag_id），"
							+ "并按 rank、tag_id 升序**覆盖 SQL 排序**。"
							+ "副作用：无（只读 SELECT + 会员资料）。",
			operationId = "h5app.wxapp.ugc.tag.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**int 绑定**，缺省 1；≤0 归一为第 1 页；非数字 → 真实 400）",
						example = "1", schema = @Schema(type = "integer", format = "int32", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**int 绑定**，缺省 30；**≤0 → 不分页返回全部命中行**；非数字 → 真实 400）",
						example = "30", schema = @Schema(type = "integer", format = "int32", defaultValue = "30")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "tag_name", required = false,
						description = "标签名前缀过滤（**前缀 LIKE**，非模糊包含；空串视为未传；"
								+ "**非空时每行追加 rank 并改为 rank/tag_id 排序**）",
						example = "穿搭", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sort", required = false,
						description = "排序「字段 方向」（如 `created desc`）；字段须属 11 项白名单，方向 asc/desc；"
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
								schema = @Schema(implementation = WsugcFrontTagListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "未传 tag_name（无 rank；mobile 键恒在）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"tag_id\":5,\"tag_name\":\"穿搭\",\"user_id\":102,"
															+ "\"company_id\":38,\"enabled\":1,\"status\":1,"
															+ "\"status_text\":\"审核通过\",\"p_order\":0,\"source\":1,"
															+ "\"operator_id\":0,\"created\":1765123200,"
															+ "\"created_text\":\"2026-12-07 20:00:00\","
															+ "\"updated_text\":\"2026-12-07 20:00:00\","
															+ "\"updated\":1765123200,\"ai_verify_time\":\"0\","
															+ "\"manual_verify_time\":0,\"ai_refuse_reason\":null,"
															+ "\"manual_refuse_reason\":null,\"mobile\":\"13800000000\","
															+ "\"userInfo\":{\"nickname\":\"张三\",\"user_id\":102}}],"
															+ "\"total_count\":12}}"),
									@ExampleObject(
											name = "success-with-name",
											summary = "传 tag_name（每行含 rank；完全同名排最前）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"tag_id\":5,\"tag_name\":\"穿搭\",\"rank\":-1,"
															+ "\"user_id\":0,\"mobile\":null,\"status_text\":\"审核通过\"},"
															+ "{\"tag_id\":9,\"tag_name\":\"穿搭春季\",\"rank\":9}],"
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
	@GetMapping(value = "/wxapp/ugc/tag/list", name = "标签列表")
	public ResponseEntity<ApiResult<Object>> getTagList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "30") int pageSize,
			@RequestParam(value = "tag_name", required = false) String tagName,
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

		Object raw = frontUgcTagListService.buildH5TagList(companyId, page, pageSize, tagName, sort);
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
		throw new IllegalStateException("unexpected tag list payload type");
	}
}
