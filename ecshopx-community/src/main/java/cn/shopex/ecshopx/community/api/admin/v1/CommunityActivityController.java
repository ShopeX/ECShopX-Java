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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityActivityRowSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefDeliverBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefDeliverSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityConfirmDeliveryBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.community.dto.CommunityActivityAdminListQuery;
import cn.shopex.ecshopx.community.service.CommunityActivityService;
import cn.shopex.ecshopx.community.service.admin.CommunityActivityAdminListQuerySupport;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 社区团购活动（管理端）", description = "社区团购活动列表、确认发货与店铺发货")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("communityAdminV1Activity")
@RequestMapping("/api/v1/community")
public class CommunityActivityController {

	private final CommunityActivityService communityActivityService;

	public CommunityActivityController(CommunityActivityService communityActivityService) {
		this.communityActivityService = communityActivityService;
	}

	@Operation(
			summary = "活动列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字经 unauthorized=true"
							+ " 包装为 401001）。过滤/分页从 query 读取：page 缺省/非法/＜1 归 1；"
							+ "pageSize 缺省/非法/＜1 归 20（无上限）。"
							+ " 归属：非 distributor JWT 固定 distributor_id=0 平台活动；distributor JWT 读 distributor_id"
							+ "（缺失/非法 → **distributor_id IS NULL**，整数等值）。"
							+ " 时间：time_start_begin 非空才启用——含 \"-\" 按 yyyy-MM-dd 解析（起日 00:00:00，"
							+ "止=time_start_end 或**今天** 23:59:59；解析失败静默不加时间条件）；"
							+ "纯数字按 Unix 秒（止缺省时条件为 created_at <= NULL **恒不匹配**）。"
							+ " activity_status：waiting 未开始（start≥now 且 end≥now）/ ongoing 进行中（start≤now≤end）/"
							+ " end 已结束（start≤now 且 end≤now），其他值不加条件；is_success 键出现且值非 0/false/no/off"
							+ "（忽略大小写）→ 仅 activity_status=success；activity_name trim 模糊 LIKE。"
							+ " data={total_count,list:[行 33 键 + 条件 activity_process = 34]}：17 列（start_time/end_time"
							+ " 非 0 覆盖为 yyyy-MM-dd HH:mm:ss 字符串）+ items（活动商品 95+spec_items 键，快照被 items"
							+ " 现值覆盖、多规格聚合）+ ziti（22 键合并自提点）+ 价格区间/状态文案/订单聚合/核销标记等；"
							+ "activity_id 倒序。只读无副作用。",
			operationId = "community.list",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省/非整数/＜1 归 1）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省/非整数/＜1 归 20；无上限）", example = "20"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT；缺失/非法 → 匹配 distributor_id IS NULL；整数等值；非 distributor 固定 0）",
						example = "12"),
				@Parameter(name = "time_start_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间下界（yyyy-MM-dd 或 Unix 秒；非空才启用；日期解析失败静默忽略）",
						example = "2026-11-01"),
				@Parameter(name = "time_start_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（日期模式缺省今天 23:59:59；数字模式缺省 created_at<=NULL 恒不匹配）",
						example = "2026-11-28"),
				@Parameter(name = "activity_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "进程过滤（waiting 未开始 / ongoing 进行中 / end 已结束；其他值不过滤）", example = "ongoing"),
				@Parameter(name = "is_success", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "仅已成团（键出现且值非 0/false/no/off（忽略大小写）→ activity_status=success）",
						example = "1"),
				@Parameter(name = "activity_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动名称（trim 模糊 LIKE）", example = "团购")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行键见"
								+ " CommunityActivityListRow）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityActivityListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个进行中活动（行展示代表键，全量见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"activity_id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"chief_id\":5,\"activity_name\":\"示例社区团购活动\","
															+ "\"activity_pics\":null,\"activity_desc\":null,\"activity_intro\":null,"
															+ "\"start_time\":\"2023-11-15 06:13:20\","
															+ "\"end_time\":\"2023-11-16 06:13:20\","
															+ "\"activity_status\":\"public\",\"delivery_status\":\"PENDING\","
															+ "\"delivery_time\":null,\"aftersales_setting\":\"ban\","
															+ "\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"share_image_url\":null,\"items\":[],\"min_price\":0,"
															+ "\"max_price\":0,\"price_range\":\"¥ 0.00\",\"ziti\":[],"
															+ "\"activity_status_msg\":\"跟团中\","
															+ "\"activity_delivery_status_msg\":\"未发货\","
															+ "\"total_fee\":0,\"order_num\":0,\"user_num\":0,"
															+ "\"last_second\":0,\"created_at_time\":\"2023-11-15 06:13:20\","
															+ "\"save_time\":\"100天前\",\"activity_process_msg\":\"已结束\","
															+ "\"activity_process\":\"end\",\"payed_order_num\":0,"
															+ "\"can_writeoff\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.list")
	@GetMapping(value = "/list", name = "活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) ud;
		CommunityActivityAdminListQuery query = CommunityActivityAdminListQuerySupport.buildQuery(jwtMap, request);

		int[] pp = parsePageParams(request);
		Map<String, Object> data = communityActivityService.getActivityList(companyId, query, pp[0], pp[1]);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "确认发货",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字均按「未登录」"
							+ "经 unauthorized=true 包装为 401001）。双通道：@FlexibleBody(required=false)，"
							+ "JSON 时 query 参数与 body 合并（body 同名键优先），键缺失再兜底读 query。"
							+ " activity_id 必填 >0（缺失/空白 → The given data was invalid. + "
							+ "errors.activity_id=[validation.required]；非数字/≤0 → validation.integer；"
							+ "均 HTTP 200+422，由**控制器内 @ExceptionHandler(BadRequestException)** 优先写出，"
							+ "含 errors 字段键）。"
							+ " 归属过滤：非 distributor JWT 固定 distributor_id=0（仅平台活动）；"
							+ "distributor JWT 取入参 distributor_id（整数解析，缺失/非法按 null → distributor_id IS NULL），"
							+ "**不校验 JWT 授权集合**。查无匹配报「未查询到更新数据」（200+422）。"
							+ " 副作用（@Transactional）：community_activity 置 delivery_status=DONE、delivery_time=当前秒"
							+ "（不更新 updated_at），重载后返回。成功 data=活动对象 17 键（列名直映射）。",
			operationId = "community.activity.confirm.delivery",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"确认发货字段（activity_id 必填；distributor_id 仅 distributor JWT 生效；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityConfirmDeliveryBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "platform-activity",
														summary = "平台活动确认发货（非 distributor JWT）",
														value = "{\"activity_id\":1}"),
												@ExampleObject(
														name = "shop-activity",
														summary = "店铺活动确认发货（distributor JWT）",
														value = "{\"activity_id\":\"2\",\"distributor_id\":\"12\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=活动对象 17 键（delivery_status=DONE）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（未查询到更新数据 /"
								+ " The given data was invalid. + errors.activity_id）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityActivityRowSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认发货成功（data 17 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,"
															+ "\"company_id\":1,\"distributor_id\":0,\"chief_id\":5,"
															+ "\"activity_name\":\"示例社区团购活动\",\"activity_pics\":null,"
															+ "\"activity_desc\":null,\"activity_intro\":null,"
															+ "\"start_time\":1700000000,\"end_time\":1700086400,"
															+ "\"activity_status\":\"success\",\"delivery_status\":\"DONE\","
															+ "\"delivery_time\":1700086400,\"aftersales_setting\":\"ban\","
															+ "\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"share_image_url\":null}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "activity_id 缺失（HTTP 仍 200，data.status_code=422 + errors）",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"activity_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动不存在/归属不符",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.activity.confirm.delivery】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.activity.confirm.delivery")
	@PostMapping(value = "/activity/confirm/delivery", name = "确认发货")
	public ResponseEntity<ApiResult<Map<String, Object>>> confirmDeliveryStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		boolean distributorBranch = "distributor".equals(operatorType);
		Integer distributorIdWhenBranch = null;
		if (distributorBranch) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorIdWhenBranch = CommunityActivityAdminListQuerySupport.parseShopBranchDistributorIdOrNull(d);
		}

		Object rawAid = merged.get("activity_id");
		if (rawAid == null && StringUtils.hasText(request.getParameter("activity_id"))) {
			rawAid = request.getParameter("activity_id");
		}
		long activityId = requirePositiveActivityId(rawAid);

		Map<String, Object> data =
				communityActivityService.updateConfirmStatus(companyId, distributorBranch, distributorIdWhenBranch, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long requirePositiveActivityId(Object raw) {
		if (raw == null) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("activity_id", List.of("validation.required")));
		}
		if (raw instanceof String s && !StringUtils.hasText(s.trim())) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("activity_id", List.of("validation.required")));
		}
		Long id = toPositiveLong(raw);
		if (id == null) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("activity_id", List.of("validation.integer")));
		}
		return id;
	}

	private static Long toPositiveLong(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? v : null;
		}
		try {
			long v = Long.parseLong(o.toString().trim());
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long parseCompanyId(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private int[] parsePageParams(HttpServletRequest request) {
		int page = 1;
		int pageSize = 20;
		String p = request.getParameter("page");
		if (p != null) {
			try {
				page = Integer.parseInt(p.trim());
			} catch (NumberFormatException e) {
				page = 1;
			}
		}
		String ps = request.getParameter("pageSize");
		if (ps != null) {
			try {
				pageSize = Integer.parseInt(ps.trim());
			} catch (NumberFormatException e) {
				pageSize = 20;
			}
		}
		if (page < 1) {
			page = 1;
		}
		if (pageSize < 1) {
			pageSize = 20;
		}
		return new int[] {page, pageSize};
	}

	@Operation(
			summary = "店铺发货",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先），键缺失兜底读 query。"
							+ " activity_id 必填 >0（validation.required/integer + The given data was invalid.，200+422）；"
							+ "distributor JWT 时 distributor_id 必填整数（缺失/非法 → errors.distributor_id + "
							+ "**200 + data.status_code=400 嵌入码**，控制器内 advice 写出）；非 distributor 恒 0 平台活动。"
							+ " 业务校验：活动查无报「无效的活动」；活动 distributor_id（null 按 0）与入参不一致报"
							+ "「没有当前活动的操作权限」（**HTTP 200 + data.status_code=403**）；"
							+ "activity_status≠success 报「未成团的活动不能发货」（均 200+422 除 403 外）。"
							+ " 副作用（@Transactional）：community_activity 置 delivery_status=DONE、delivery_time=当前秒"
							+ "（**不校验当前发货状态，可重复发货覆盖时间**；不更新 updated_at）。"
							+ "成功顶层仅 {status:true}（**无 code/msg 包装**）。",
			operationId = "community.activity.deliver",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"发货字段（activity_id 必填；distributor_id 仅 distributor JWT 必填；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefDeliverBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "platform-deliver",
														summary = "平台活动发货（非 distributor JWT）",
														value = "{\"activity_id\":1}"),
												@ExampleObject(
														name = "shop-deliver",
														summary = "店铺活动发货（distributor JWT）",
														value = "{\"activity_id\":\"2\",\"distributor_id\":\"12\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {status:true}（无 code/msg）；业务失败也走 HTTP 200："
								+ "data.status_code=422（The given data was invalid.+errors.activity_id / 无效的活动 /"
								+ " 未成团的活动不能发货 / 未查询到更新数据）、400（errors.distributor_id 嵌入码）、"
								+ "403（没有当前活动的操作权限）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefDeliverSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发货成功（顶层单键）",
											value = "{\"status\":true}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor JWT 缺 distributor_id（HTTP 仍 200，data.status_code=400 + errors）",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":400,"
															+ "\"errors\":{\"distributor_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "活动归属不符（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"没有当前活动的操作权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-not-success",
											summary = "未成团（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"未成团的活动不能发货\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.activity.deliver】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.activity.deliver")
	@PostMapping(value = "/chief/deliver", name = "店铺发货")
	public ResponseEntity<Map<String, Object>> deliver(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		boolean distributorBranch = "distributor".equals(operatorType);

		int distributorIdParam;
		if (!distributorBranch) {
			distributorIdParam = 0;
		} else {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			if (d == null || (d instanceof String s && !StringUtils.hasText(s.trim()))) {
				throw new BadRequestException(
						"The given data was invalid.",
						Map.of("distributor_id", List.of("validation.required")),
						400);
			}
			try {
				if (d instanceof Number n) {
					distributorIdParam = n.intValue();
				} else {
					distributorIdParam = Integer.parseInt(d.toString().trim());
				}
			} catch (NumberFormatException e) {
				throw new BadRequestException(
						"The given data was invalid.",
						Map.of("distributor_id", List.of("validation.integer")),
						400);
			}
		}

		Object rawAid = merged.get("activity_id");
		if (rawAid == null && StringUtils.hasText(request.getParameter("activity_id"))) {
			rawAid = request.getParameter("activity_id");
		}
		long activityId = requirePositiveActivityId(rawAid);

		communityActivityService.deliverChief(distributorIdParam, activityId);
		return ResponseEntity.ok(Map.of("status", Boolean.TRUE));
	}
}
