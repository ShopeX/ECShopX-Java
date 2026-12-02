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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRulePreviewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRulePreviewBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRulePreviewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleStructureActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleStructureRowDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleStructureSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberSegmentRuleUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleCreateService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleGetService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleListService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleStructureService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleUpdateService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-人群规则", description = "会员人群规则结构/创建/编辑/详情/列表/预览（members segment rule）")
@RestController("membersAdminV1MemberTagAction")
@RequestMapping("/api/v1/member/segment-rule")
public class MemberTagActionController {

	private final MemberTagSegmentRuleCreateService segmentRuleCreateService;
	private final ObjectMapper objectMapper;
	private final MemberTagSegmentRuleUpdateService segmentRuleUpdateService;
	private final MemberTagSegmentRuleListService segmentRuleListService;
	private final MemberTagSegmentRuleGetService segmentRuleGetService;
	private final MemberTagSegmentRuleStructureService memberTagSegmentRuleStructureService;

	public MemberTagActionController(
			MemberTagSegmentRuleCreateService segmentRuleCreateService,
			ObjectMapper objectMapper,
			MemberTagSegmentRuleUpdateService segmentRuleUpdateService,
			MemberTagSegmentRuleListService segmentRuleListService,
			MemberTagSegmentRuleGetService segmentRuleGetService,
			MemberTagSegmentRuleStructureService memberTagSegmentRuleStructureService) {
		this.segmentRuleCreateService = segmentRuleCreateService;
		this.objectMapper = objectMapper;
		this.segmentRuleUpdateService = segmentRuleUpdateService;
		this.segmentRuleListService = segmentRuleListService;
		this.segmentRuleGetService = segmentRuleGetService;
		this.memberTagSegmentRuleStructureService = memberTagSegmentRuleStructureService;
	}

	@Operation(
			summary = "规则结构",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 Authorization → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），类级 unauthorized=true → 另有真实 401 包装形态"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "**无显式入参**（company_id 由 JWT 注入）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为顶层节点数组（恒 2 个：member/order）；"
							+ "member.sub=[birthday,grade,point]，order.sub=[perOrder,sumaryOrder,orderItem,hasOrder]；"
							+ "grade.map_value 为会员等级选项 [{id,name}]（来自 getGradeListByCompanyId），hasOrder.map_value 为 [{id,name,is_default}]，"
							+ "sumaryOrder/orderItem.map_value 为字符串；键名 lebel 为源码原样拼写。"
							+ "异常 → 422「获取规则结构失败：{msg}」。副作用：只读查询会员等级，无写库。"
							+ "@Activated(member.segment.rule.structure) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.segment.rule.structure")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为规则结构树（member/order 两顶层节点）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（获取规则结构失败：{msg}）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberSegmentRuleStructureSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberSegmentRuleStructureActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "规则结构成功（member/order 两顶层节点）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"type\":\"member\",\"total_condition\":[],\"sub\":["
															+ "{\"type\":\"birthday\",\"lebel\":\"生日\",\"condition_type\":\"timeRange\"},"
															+ "{\"type\":\"grade\",\"lebel\":\"会员等级\",\"condition_type\":\"mapping\",\"map_value\":[{\"id\":1,\"name\":\"普通会员\"}]},"
															+ "{\"type\":\"point\",\"lebel\":\"会员积分\",\"condition_type\":\"number_rang\",\"unit\":\"积分\"}]},"
															+ "{\"type\":\"order\",\"total_condition\":[{\"condition_type\":\"timeRange\",\"lebel\":\"订单时间范围\",\"unit\":\"\"}],\"sub\":["
															+ "{\"type\":\"perOrder\",\"lebel\":\"单笔金额\",\"condition_type\":\"number_rang\",\"unit\":\"元\"},"
															+ "{\"type\":\"sumaryOrder\",\"lebel\":\"累计金额\",\"condition_type\":\"number_rang\",\"map_value\":\"元\"},"
															+ "{\"type\":\"orderItem\",\"lebel\":\"下单商品\",\"condition_type\":\"number_items\",\"map_value\":\"\"},"
															+ "{\"type\":\"hasOrder\",\"lebel\":\"商城有下单\",\"condition_type\":\"radio\",\"map_value\":[{\"id\":0,\"name\":\"否\",\"is_default\":1},{\"id\":1,\"name\":\"是\",\"is_default\":0}]}]}]}"),
									@ExampleObject(
											name = "fail-structure",
											summary = "获取规则结构失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取规则结构失败：详情\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.segment.rule.structure】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：① AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized（缺失/非法 Authorization）→ Dingo 信封"
								+ " {data:{message,status_code:401}}（无 code 键）；② 本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），"
								+ "类级 unauthorized=true → 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "过滤器/拦截器 401（Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 UnauthorizedException 包装 401（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.segment.rule.structure")
	@GetMapping(value = "/structure", name = "规则结构", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<java.util.List<java.util.Map<String, Object>>>> getRuleStructure(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		List<Map<String, Object>> body = memberTagSegmentRuleStructureService.getRuleStructure(companyId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "预览人群规则",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 Authorization → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），类级 unauthorized=true → 另有真实 401 包装形态"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体仅 2 键：condition（**必填非空数组**；null/字符串/非数组 → 422「规则配置必填且必须是数组」，空数组 → 422「规则配置不能为空」；"
							+ "动态嵌套结构 type=member|order + sub + total_condition，不支持的类型 → 422「不支持的规则类型: {type}」）、"
							+ "distributor_id（可选，宽松 int；operator_type=distributor 时用 JWT distributor_id，否则用本值）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 matched_count（int）/user_ids（long 数组，多顶层条件交集去重升序）。"
							+ "查询异常 → 422「查询失败：{msg}」。"
							+ "副作用：只读查询（JdbcTemplate 跨 members/point_member/orders_normal_orders 等表），无写库。"
							+ "@Activated(member.segment.rule.preview) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.segment.rule.preview",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "预览人群规则请求体（condition 必填非空数组；distributor_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberSegmentRulePreviewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"condition\":[{\"type\":\"member\",\"sub\":[{\"type\":\"grade\",\"params\":[1]}]}],\"distributor_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（matched_count int / user_ids long 数组）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（规则配置必填且必须是数组 / 规则配置不能为空 /"
								+ " 不支持的规则类型: {type} / 查询失败：{msg}）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberSegmentRulePreviewSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberSegmentRulePreviewActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "预览成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"matched_count\":2,\"user_ids\":[101,102]}}"),
									@ExampleObject(
											name = "fail-condition",
											summary = "规则配置非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"规则配置必填且必须是数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "规则配置为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"规则配置不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.segment.rule.preview】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：① AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized（缺失/非法 Authorization）→ Dingo 信封"
								+ " {data:{message,status_code:401}}（无 code 键）；② 本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），"
								+ "类级 unauthorized=true → 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "过滤器/拦截器 401（Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 UnauthorizedException 包装 401（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID（可选；宽松 int；与 body distributor_id 等价、body 覆盖；operator_type=distributor 时用 JWT distributor_id）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "member.segment.rule.preview")
	@PostMapping(value = "/preview", name = "预览人群规则", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> previewSegmentRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		String operatorType = trimToEmpty(jwt.get("operator_type"));
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));

		Map<String, Object> serviceResult =
				segmentRuleCreateService.previewSegmentRule(companyId, operatorType, jwtDistributorId, merged);

		Map<String, Object> ordered = new LinkedHashMap<>();
		ordered.put("matched_count", serviceResult.get("matched_count"));
		ordered.put("user_ids", serviceResult.get("user_ids"));

		return ResponseEntity.ok(ApiResult.ok(ordered));
	}

	@Activated(routeAlias = "member.segment.rule.list")
	@GetMapping(name = "人群规则列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSegmentRuleList(
			HttpServletRequest request,
			@RequestParam(name = "page", required = false) String page,
			@RequestParam(name = "page_size", required = false) String pageSize,
			@RequestParam(name = "status", required = false) String status,
			@RequestParam(name = "rule_name", required = false) String ruleName,
			@RequestParam(name = "tag_name", required = false) String tagName,
			@RequestParam(name = "created_start", required = false) String createdStart,
			@RequestParam(name = "created_end", required = false) String createdEnd,
			@RequestParam(name = "distributor_id", required = false) String distributorId) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		String operatorType = trimToEmpty(jwt.get("operator_type"));
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));

		Map<String, Object> data =
				segmentRuleListService.getSegmentRuleList(
						companyId,
						operatorType,
						jwtDistributorId,
						page,
						pageSize,
						status,
						tagName,
						ruleName,
						createdStart,
						createdEnd,
						distributorId);

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "member.segment.rule.create")
	@PostMapping(name = "创建人群规则", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createSegmentRule(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		JsonNode conditionJson = preprocessCondition(merged);

		String operatorType = trimToEmpty(jwt.get("operator_type"));
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));

		Map<String, Object> serviceResult =
				segmentRuleCreateService.createSegmentRule(
						companyId, operatorType, jwtDistributorId, merged, conditionJson);

		Map<String, Object> ordered = new LinkedHashMap<>();
		ordered.put("rule_id", serviceResult.get("rule_id"));
		ordered.put("rule_name", serviceResult.get("rule_name"));
		ordered.put("description", serviceResult.get("description"));
		ordered.put("matched_count", serviceResult.get("matched_count"));
		ordered.put("tagged_count", serviceResult.get("tagged_count"));
		ordered.put("status", serviceResult.get("status"));

		return ResponseEntity.ok(ApiResult.ok(ordered));
	}

	private JsonNode preprocessCondition(Map<String, Object> merged) {
		Object raw = merged.get("condition");
		if (raw == null) {
			return null;
		}
		if (raw instanceof String str) {
			if (!StringUtils.hasText(str)) {
				return null;
			}
			try {
				return objectMapper.readTree(str);
			} catch (JsonProcessingException e) {
				throw new BadRequestException("规则配置必填且必须是数组");
			}
		}
		if (raw instanceof Map<?, ?> || raw instanceof List<?>) {
			return objectMapper.valueToTree(raw);
		}
		if (raw instanceof JsonNode j) {
			return j;
		}
		throw new BadRequestException("规则配置必填且必须是数组");
	}

	private static String trimToEmpty(Object v) {
		if (v == null) {
			return "";
		}
		return String.valueOf(v).trim();
	}

	private static long parseLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "编辑人群规则",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 Authorization → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），类级 unauthorized=true → 另有真实 401 包装形态"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "path 参数 rule_id（须 ^-?\\d+$ 且 >0，否则 422「规则不存在或无权限编辑」）；"
							+ "query distributor_id 可选（分销商范围：键存在与否 + 原始值分别传入 service；operator_type=distributor 时用 JWT distributor_id）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 5 键均可选：rule_name（字符串 ≤100）/description（字符串 ≤255）/condition（须 Map/List 非空）/tag_ids（数组）/status（宽松 int），"
							+ "**至少提交一项否则 422「没有需要更新的数据」**；各键 submitted（存在且非 null）才更新。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 rule_id/rule_name/description/status（均字符串；description null→空串；status 固定字符串 success）。"
							+ "行查无 → 422「规则不存在或无权限编辑」；更新 0 行/回读缺失 → 422「更新规则失败：未查询到更新数据」。"
							+ "副作用：UPDATE member_segment_rule（rule_name/description/rule_config/tag_ids/status/updated）。"
							+ "@Activated(member.segment.rule.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.segment.rule.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "编辑人群规则请求体（rule_name/description/condition/tag_ids/status 均可选，至少一项）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberSegmentRuleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"rule_name\":\"高价值人群\",\"description\":\"近30天消费≥1000\",\"condition\":[],\"tag_ids\":[1,2],\"status\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键（rule_id/rule_name/description/status，均字符串；status=success）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（规则不存在或无权限编辑 / 没有需要更新的数据 /"
								+ " 规则名称不能超过100个字符 / 人群说明不能超过255个字符 / 规则配置不能为空 / 标签ID数组必须是数组 / 更新规则失败：未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberSegmentRuleUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberSegmentRuleUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rule_id\":\"1\",\"rule_name\":\"高价值人群\",\"description\":\"\",\"status\":\"success\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "规则不存在或无权限（嵌入 422）",
											value = "{\"data\":{\"message\":\"规则不存在或无权限编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "没有需要更新的数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有需要更新的数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.segment.rule.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：① AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized（缺失/非法 Authorization）→ Dingo 信封"
								+ " {data:{message,status_code:401}}（无 code 键）；② 本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字），"
								+ "类级 unauthorized=true → 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "过滤器/拦截器 401（Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 UnauthorizedException 包装 401（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID 范围（键存在与否 + 原始值分别传入 service；operator_type=distributor 时用 JWT distributor_id）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "member.segment.rule.update")
	@PutMapping(value = "/{rule_id}", name = "编辑人群规则", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSegmentRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "规则主键 ID（须 ^-?\\d+$ 且 >0；非法 → 422「规则不存在或无权限编辑」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("rule_id") String ruleId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String t = ruleId == null ? "" : ruleId.trim();
		if (!StringUtils.hasText(t) || !t.matches("^-?\\d+$")) {
			throw new ResourceException("规则不存在或无权限编辑");
		}
		long rid = Long.parseLong(t);
		if (rid <= 0) {
			throw new ResourceException("规则不存在或无权限编辑");
		}

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		boolean distributorIdQueryKeyPresent = request.getParameterMap().containsKey("distributor_id");
		String distributorIdQueryParamRaw = request.getParameter("distributor_id");

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		String operatorType = trimToEmpty(jwt.get("operator_type"));
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));

		Map<String, Object> serviceResult =
				segmentRuleUpdateService.updateSegmentRule(
						companyId,
						operatorType,
						jwtDistributorId,
						rid,
						distributorIdQueryKeyPresent,
						distributorIdQueryParamRaw,
						merged);

		Map<String, Object> ordered = new LinkedHashMap<>();
		ordered.put("rule_id", String.valueOf(serviceResult.get("rule_id")));
		ordered.put("rule_name", String.valueOf(serviceResult.get("rule_name")));
		ordered.put(
				"description",
				serviceResult.get("description") != null
						? String.valueOf(serviceResult.get("description"))
						: "");
		ordered.put("status", "success");

		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(ordered));
	}

	@Operation(
			summary = "人群规则详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException（company_id 宽松解析，非法 → 0），故无包装 401001 形态。"
							+ "path 参数 rule_id（须 ^-?\\d+$ 且 >0，否则 422「规则不存在或无权限查看」）；"
							+ "query distributor_id 可选（operator_type=distributor 用 JWT distributor_id，否则用 query 值作分销商范围过滤）。"
							+ "行查无 → 422「规则不存在或无权限查看」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为规则行（9 键：rule_id/rule_name/description/condition/tag_ids/tags/status/created/updated；"
							+ "condition 解析自 rule_config 动态结构 + 订单项富化；tags 2 键明细；updated null/≤0 → null）。"
							+ "副作用：只读查询 + 标签明细/订单项参数富化。"
							+ "@Activated(member.segment.rule.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.segment.rule.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为规则行（9 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（规则不存在或无权限查看）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberSegmentRuleGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberSegmentRuleGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "规则详情成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rule_id\":1,\"rule_name\":\"高价值人群\",\"description\":\"\","
															+ "\"condition\":[],\"tag_ids\":[1],\"tags\":[{\"tag_id\":1,\"tag_name\":\"高价值\"}],"
															+ "\"status\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "规则不存在或无权限（嵌入 422）",
											value = "{\"data\":{\"message\":\"规则不存在或无权限查看\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.segment.rule.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID 过滤（operator_type=distributor 时用 JWT distributor_id，否则用本 query 值）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "member.segment.rule.get")
	@GetMapping(value = "/{rule_id}", name = "人群规则详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSegmentRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "规则主键 ID（须 ^-?\\d+$ 且 >0；非法 → 422「规则不存在或无权限查看」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("rule_id") String ruleId) {
		String t = ruleId == null ? "" : ruleId.trim();
		if (!StringUtils.hasText(t) || !t.matches("^-?\\d+$")) {
			throw new ResourceException("规则不存在或无权限查看");
		}
		long rid = Long.parseLong(t);
		if (rid <= 0) {
			throw new ResourceException("规则不存在或无权限查看");
		}

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		long companyId = 0L;
		String operatorType = "";
		long jwtDistributorId = 0L;
		if (attr instanceof Map<?, ?> jwt) {
			Object companyIdObj = jwt.get("company_id");
			if (companyIdObj != null) {
				try {
					companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
				} catch (NumberFormatException e) {
					companyId = 0L;
				}
			}
			operatorType = trimToEmpty(jwt.get("operator_type"));
			jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));
		}

		boolean distributorIdQueryKeyPresent = request.getParameterMap().containsKey("distributor_id");
		String distributorIdQueryParamRaw = request.getParameter("distributor_id");

		Map<String, Object> body =
				segmentRuleGetService.getSegmentRule(
						companyId,
						operatorType,
						jwtDistributorId,
						rid,
						distributorIdQueryKeyPresent,
						distributorIdQueryParamRaw);

		return ResponseEntity.ok(ApiResult.ok(body));
	}
}
