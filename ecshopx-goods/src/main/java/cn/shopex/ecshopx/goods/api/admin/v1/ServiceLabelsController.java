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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.ServiceLabelsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ServiceLabelsCreateService;
import cn.shopex.ecshopx.goods.service.ServiceLabelsListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-数值属性", description = "会员数值属性（服务标签）增删改查（goods servicelabels）")
@RestController("goodsAdminV1ServiceLabels")
@RequestMapping("/api/v1/goods/servicelabels")
public class ServiceLabelsController {

	private static final String SERVICE_LABELS_LIST_VALIDATION_MSG = "查询服务标签列表出错.";

	private final ServiceLabelsCreateService serviceLabelsCreateService;

	private final ServiceLabelsListService serviceLabelsListService;

	public ServiceLabelsController(
			ServiceLabelsCreateService serviceLabelsCreateService,
			ServiceLabelsListService serviceLabelsListService) {
		this.serviceLabelsCreateService = serviceLabelsCreateService;
		this.serviceLabelsListService = serviceLabelsListService;
	}

	@Activated(routeAlias = "goods.servicelabels.create")
	@PostMapping(name = "添加数值属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> createServiceLabels(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = serviceLabelsCreateService.createServiceLabels(companyId, merged);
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

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static BadRequestException validationFailedForLabelId(String validationRuleCode) {
		LinkedHashMap<String, List<String>> errors = new LinkedHashMap<>();
		errors.put("label_id", List.of(validationRuleCode));
		return new BadRequestException("更新会员数值属性出错.", errors);
	}

	private static BadRequestException validationFailedForDetailLabelId(String validationRuleCode) {
		LinkedHashMap<String, List<String>> errors = new LinkedHashMap<>();
		errors.put("label_id", List.of(validationRuleCode));
		return new BadRequestException("获取会员数值属性出错.", errors);
	}

	private static BadRequestException validationFailedForDeleteLabelId(String validationRuleCode) {
		LinkedHashMap<String, List<String>> errors = new LinkedHashMap<>();
		errors.put("label_id", List.of(validationRuleCode));
		return new BadRequestException("删除会员数值属性出错.", errors);
	}

	private static long parseLabelIdPath(String raw) {
		if (!StringUtils.hasText(raw)) {
			throw validationFailedForDetailLabelId("validation.required");
		}
		String trimmed = raw.trim();
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw validationFailedForDetailLabelId("validation.integer");
		}
		if (id < 1) {
			throw validationFailedForDetailLabelId("validation.min.numeric");
		}
		return id;
	}

	private static long parsePathLabelId(String labelId) {
		if (!StringUtils.hasText(labelId)) {
			throw validationFailedForLabelId("validation.required");
		}
		String trimmed = labelId.trim();
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw validationFailedForLabelId("validation.integer");
		}
		if (id < 1) {
			throw validationFailedForLabelId("validation.min.numeric");
		}
		return id;
	}

	private static long parseLabelIdForDelete(String raw) {
		if (!StringUtils.hasText(raw)) {
			throw validationFailedForDeleteLabelId("validation.required");
		}
		String trimmed = raw.trim();
		long id;
		try {
			id = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw validationFailedForDeleteLabelId("validation.integer");
		}
		if (id < 1) {
			throw validationFailedForDeleteLabelId("validation.min.numeric");
		}
		return id;
	}

	@Activated(routeAlias = "goods.servicelabels.lists")
	@GetMapping(name = "数值属性列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getServiceLabelsList(
			HttpServletRequest request,
			@RequestParam(name = "page", required = false) String pageStr,
			@RequestParam(name = "pageSize", required = false) String pageSizeStr,
			@RequestParam(name = "service_type", required = false) String serviceTypeStr,
			@RequestParam(name = "label_name", required = false) String labelName,
			@RequestParam(name = "keywords", required = false) String keywords) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");

		LinkedHashMap<String, List<String>> errors = new LinkedHashMap<>();
		appendPageListErrors(pageStr, pageSizeStr, errors);
		appendServiceTypeListErrors(serviceTypeStr, errors);
		if (!errors.isEmpty()) {
			throw new BadRequestException(SERVICE_LABELS_LIST_VALIDATION_MSG, errors);
		}

		long page = Long.parseLong(pageStr.trim());
		long pageSize = Long.parseLong(pageSizeStr.trim());
		String serviceTypeTrimmed = serviceTypeStr.trim();

		String labelNameExact = null;
		String keywordsContains = null;
		if (StringUtils.hasText(keywords)) {
			keywordsContains = keywords.trim();
			labelNameExact = null;
		} else if (StringUtils.hasText(labelName)) {
			labelNameExact = labelName.trim();
		}

		Map<String, Object> data = serviceLabelsListService.getServiceLabelsList(
				companyId, serviceTypeTrimmed, labelNameExact, keywordsContains, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void appendPageListErrors(
			String pageStr, String pageSizeStr, LinkedHashMap<String, List<String>> errors) {
		if (!StringUtils.hasText(pageStr)) {
			errors.put("page", List.of("validation.required"));
		} else {
			String t = pageStr.trim();
			try {
				long p = Long.parseLong(t);
				if (p < 1L) {
					errors.put("page", List.of("validation.min.numeric"));
				}
			} catch (NumberFormatException e) {
				errors.put("page", List.of("validation.integer"));
			}
		}
		if (!StringUtils.hasText(pageSizeStr)) {
			errors.put("pageSize", List.of("validation.required"));
		} else {
			String t = pageSizeStr.trim();
			try {
				long ps = Long.parseLong(t);
				if (ps < 1L) {
					errors.put("pageSize", List.of("validation.min.numeric"));
				} else if (ps > 100L) {
					errors.put("pageSize", List.of("validation.max.numeric"));
				}
			} catch (NumberFormatException e) {
				errors.put("pageSize", List.of("validation.integer"));
			}
		}
	}

	private static void appendServiceTypeListErrors(
			String serviceTypeStr, LinkedHashMap<String, List<String>> errors) {
		if (serviceTypeStr == null || !StringUtils.hasText(serviceTypeStr.trim())) {
			errors.put("service_type", List.of("validation.required"));
			return;
		}
		String st = serviceTypeStr.trim();
		if (!"point".equals(st) && !"deposit".equals(st) && !"timescard".equals(st)) {
			errors.put("service_type", List.of("validation.in"));
		}
	}

	@Operation(
			summary = "数值属性详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "路径 label_id：空白 → 包装 422「获取会员数值属性出错.」+ errors{label_id:[validation.required]}；非数字 → validation.integer；<1 → validation.min.numeric。"
							+ "行不存在 → 包装 422「label_id={id}的会员数值属性不存在」；他公司 → 包装 422「获取会员数值属性信息有误，请确认您的ID.」。"
							+ "BadRequest 经控制器局部 @ExceptionHandler、Resource 经 GoodsAdminV1ExceptionAdvice，均包装 HTTP 200 {data:{message,status_code:422[,errors]}}，无真实 400/422；"
							+ "@Activated(goods.servicelabels.detail) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键 label_id/label_name/label_price（分）/label_desc/service_type/company_id/created/updated。只读，无写库。",
			operationId = "goods.servicelabels.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data 恒 8 键；业务/参数失败 → {data:{message,status_code:422[,errors]}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ServiceLabelsDetailSuccessEnvelopeDoc.class,
													ServiceLabelsDetailBizFailEnvelopeDoc.class,
													ServiceLabelsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "数值属性详情",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"label_id\":1,\"label_name\":\"次卡次数\","
															+ "\"label_price\":10000,\"label_desc\":\"\",\"service_type\":\"timescard\","
															+ "\"company_id\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "biz-label-id-required",
											summary = "label_id 空白（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取会员数值属性出错.\",\"status_code\":422,"
															+ "\"errors\":{\"label_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "行不存在（包装 422）",
											value = "{\"data\":{\"message\":\"label_id=1的会员数值属性不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-mismatch",
											summary = "他公司（包装 422）",
											value = "{\"data\":{\"message\":\"获取会员数值属性信息有误，请确认您的ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.servicelabels.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.servicelabels.detail")
	@GetMapping(value = "/{label_id}", name = "数值属性详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getServiceLabelsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "数值属性 ID（必填；≥1 整数；空白 → 包装 422 errors.label_id validation.required；非数字 → validation.integer；<1 → validation.min.numeric）", example = "1")
					@PathVariable("label_id") String labelId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long id = parseLabelIdPath(labelId);
		Map<String, Object> data = serviceLabelsCreateService.getServiceLabelsDetail(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除数值属性",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "路径 label_id：空白 → 包装 422「删除会员数值属性出错.」+ errors{label_id:[validation.required]}；非数字 → validation.integer；<1 → validation.min.numeric。"
							+ "行不存在/删除 0 行 → 包装 422「label_id={id}的会员数值属性不存在」；他公司 → 包装 422「删除会员数值属性信息有误.」。"
							+ "BadRequest 经控制器局部 @ExceptionHandler、Resource 经 GoodsAdminV1ExceptionAdvice，均包装 HTTP 200 {data:{message,status_code:422[,errors]}}，无真实 400/422；"
							+ "@Activated(goods.servicelabels.delete) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:null}}**（服务返回 status=null，键保留）。"
							+ "副作用（事务）：DELETE service_labels（按 label_id）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.servicelabels.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:null}；业务/参数失败 → {data:{message,status_code:422[,errors]}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ServiceLabelsDeleteSuccessEnvelopeDoc.class,
													ServiceLabelsDeleteBizFailEnvelopeDoc.class,
													ServiceLabelsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status 固定 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":null}}"),
									@ExampleObject(
											name = "biz-label-id-required",
											summary = "label_id 空白（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除会员数值属性出错.\",\"status_code\":422,"
															+ "\"errors\":{\"label_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-label-id-min",
											summary = "label_id <1（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除会员数值属性出错.\",\"status_code\":422,"
															+ "\"errors\":{\"label_id\":[\"validation.min.numeric\"]}}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "行不存在/删除 0 行（包装 422）",
											value = "{\"data\":{\"message\":\"label_id=1的会员数值属性不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-mismatch",
											summary = "他公司（包装 422）",
											value = "{\"data\":{\"message\":\"删除会员数值属性信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.servicelabels.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.servicelabels.delete")
	@DeleteMapping(value = "/{label_id}", name = "删除数值属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteServiceLabels(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "数值属性 ID（必填；≥1 整数；空白 → 包装 422 errors.label_id validation.required；非数字 → validation.integer；<1 → validation.min.numeric）", example = "1")
					@PathVariable("label_id") String labelId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long id = parseLabelIdForDelete(labelId);
		Map<String, Object> data = serviceLabelsCreateService.deleteServiceLabels(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新数值属性",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "路径 label_id：空白 → 包装 422「更新会员数值属性出错.」+ errors{label_id:[validation.required]}；非数字 → validation.integer；<1 → validation.min.numeric；"
							+ "**label_id 由路径值注入覆盖 body 同名键**。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "label_name 必填 trim 非空白（否则 errors.label_name validation.required）；label_price 必填元值（×100 HALF_UP 转分；缺失 → validation.required；"
							+ "非数字/溢出 → validation.numeric；<0 → validation.min.numeric）；service_type 必填仅 point/deposit/timescard（缺失 → validation.required；其他 → validation.in）；"
							+ "label_desc 可选（缺省/null → \"\"）；校验文案均「更新会员数值属性出错.」+ errors。"
							+ "行不存在 → 包装 422「label_id={id}的会员数值属性不存在」；他公司 → 包装 422「请确认您的会员数值属性信息后再提交.」。"
							+ "BadRequest 经控制器局部 @ExceptionHandler、Resource 经 GoodsAdminV1ExceptionAdvice，均包装 HTTP 200 {data:{message,status_code:422[,errors]}}，无真实 400/422；"
							+ "@Activated(goods.servicelabels.update) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（更新后行，同详情）。"
							+ "副作用（事务）：UPDATE service_labels（label_name/label_price/label_desc/service_type/updated）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.servicelabels.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新数值属性入参（@FlexibleBody；label_name/label_price/service_type 必填；label_id 以路径为准；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ServiceLabelsUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "全字段更新",
														value =
																"{\"label_name\":\"次卡次数\",\"label_price\":\"100.00\","
																		+ "\"service_type\":\"timescard\",\"label_desc\":\"10 次卡\"}"),
												@ExampleObject(
														name = "minimal",
														summary = "必填字段（label_desc 缺省 → \"\"）",
														value =
																"{\"label_name\":\"次卡次数\",\"label_price\":100,\"service_type\":\"timescard\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data 恒 8 键（更新后行）；业务/参数失败 → {data:{message,status_code:422[,errors]}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ServiceLabelsUpdateSuccessEnvelopeDoc.class,
													ServiceLabelsUpdateBizFailEnvelopeDoc.class,
													ServiceLabelsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"label_id\":1,\"label_name\":\"次卡次数\","
															+ "\"label_price\":10000,\"label_desc\":\"10 次卡\",\"service_type\":\"timescard\","
															+ "\"company_id\":1,\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "biz-price-numeric",
											summary = "label_price 非数字（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"更新会员数值属性出错.\",\"status_code\":422,"
															+ "\"errors\":{\"label_price\":[\"validation.numeric\"]}}}"),
									@ExampleObject(
											name = "biz-service-type",
											summary = "service_type 非法（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"更新会员数值属性出错.\",\"status_code\":422,"
															+ "\"errors\":{\"service_type\":[\"validation.in\"]}}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "行不存在（包装 422）",
											value = "{\"data\":{\"message\":\"label_id=1的会员数值属性不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-mismatch",
											summary = "他公司（包装 422）",
											value = "{\"data\":{\"message\":\"请确认您的会员数值属性信息后再提交.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.servicelabels.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.servicelabels.update")
	@PutMapping(value = "/{label_id}", name = "更新数值属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateServiceLabels(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "数值属性 ID（必填；≥1 整数；空白 → 包装 422 errors.label_id validation.required；非数字 → validation.integer；<1 → validation.min.numeric；覆盖 body 同名键）", example = "1")
					@PathVariable("label_id") String labelId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long pathLabelId = parsePathLabelId(labelId);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("label_id", pathLabelId);
		Map<String, Object> data = serviceLabelsCreateService.updateServiceLabels(companyId, pathLabelId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
