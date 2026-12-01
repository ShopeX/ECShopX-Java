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
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDetailPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRecommendRuleDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendMainItemConflictException;
import cn.shopex.ecshopx.goods.service.recommend.GoodsRecommendRuleAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品推荐规则", description = "商品推荐规则列表/详情/新增/更新/删除（goods recommend-rules）")
@RestController("goodsAdminV1GoodsRecommendRule")
@RequestMapping("/api/v1/goods/recommend-rules")
public class GoodsRecommendRuleAdminController {

	private final GoodsRecommendRuleAdminService ruleAdminService;

	public GoodsRecommendRuleAdminController(GoodsRecommendRuleAdminService ruleAdminService) {
		this.ruleAdminService = ruleAdminService;
	}

	@Activated(routeAlias = "goods.recommend.rules.list")
	@GetMapping(name = "商品推荐规则列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listRules(
			HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@RequestParam(value = "keyword", required = false) String keyword) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(ruleAdminService.listRules(companyId, page, pageSize, keyword)));
	}

	@Operation(
			summary = "商品推荐规则详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 非 Number → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "路径 id（long）与 query main_page/main_page_size/recommend_page/recommend_page_size（int）非数字 → 绑定失败 → 真实 400 plain「参数类型错误: {参数名}」。"
							+ "规则不存在/他公司 → ResourceException（多语言文案 goods.recommend.rule_not_found：zh-CN「规则不存在」/ en-US「Rule not found」等），"
							+ "经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE；控制器局部 handler 仅处理 BadRequest/冲突异常）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422。"
							+ "@Activated(goods.recommend.rules.detail) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "分页：main_page/recommend_page <1 回落 1；main_page_size/recommend_page_size ≤0 回落 20，上限 100；"
							+ "主商品关联按 id 升序，推荐商品关联按 sort+id 升序。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 11 键 id/rule_name/created/main_total/recommend_total/"
							+ "main_page/main_page_size/recommend_page/recommend_page_size/main_items/recommend_items；"
							+ "行视图 goods_id/item_id（展示商品按 goods_id 解析，缺失 null）+ 条件键 item_name/price/pics（原始 JSON 串）/distributor_id/approve_status（展示商品存在时）。只读，无写库。",
			operationId = "goods.recommend.rules.detail",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；错误文案语种；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data 恒 11 键（规则 + 双分页商品行）；规则不存在/他公司（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}（多语言）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsRecommendRuleDetailSuccessEnvelopeDoc.class,
													GoodsRecommendRuleDetailBizFailEnvelopeDoc.class,
													GoodsRecommendRuleDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "规则详情（行仅示意部分键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"rule_name\":\"口罩搭配推荐\",\"created\":1700000000,"
															+ "\"main_total\":1,\"recommend_total\":1,\"main_page\":1,\"main_page_size\":20,"
															+ "\"recommend_page\":1,\"recommend_page_size\":20,"
															+ "\"main_items\":[{\"goods_id\":11,\"item_id\":101,\"item_name\":\"口罩\",\"price\":10000,"
															+ "\"pics\":\"[]\",\"distributor_id\":0,\"approve_status\":\"onsale\"}],"
															+ "\"recommend_items\":[{\"goods_id\":12,\"item_id\":102,\"item_name\":\"消毒液\",\"price\":5000,"
															+ "\"pics\":\"[]\",\"distributor_id\":0,\"approve_status\":\"onsale\"}]}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "规则不存在/他公司（包装 422，多语言）",
											value = "{\"data\":{\"message\":\"规则不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.recommend.rules.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（路径/query 参数绑定失败，标准 ApiResult 无 data）：参数类型错误: id / main_page / main_page_size / recommend_page / recommend_page_size。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsRecommendRuleDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-id-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 非 Number → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.recommend.rules.detail")
	@GetMapping(value = "/{id}", name = "商品推荐规则详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "规则 ID（必填；long；非数字 → 真实 400「参数类型错误: id」；不存在/他公司 → 包装 422「规则不存在」多语言）", example = "1")
					@PathVariable("id") long id,
			@Parameter(description = "主商品页码（可选；缺省 1；<1 回落 1；非数字 → 真实 400）", example = "1")
					@RequestParam(value = "main_page", defaultValue = "1") int mainPage,
			@Parameter(description = "主商品每页条数（可选；缺省 20；≤0 回落 20，上限 100；非数字 → 真实 400）", example = "20")
					@RequestParam(value = "main_page_size", defaultValue = "20") int mainPageSize,
			@Parameter(description = "推荐商品页码（可选；缺省 1；<1 回落 1；非数字 → 真实 400）", example = "1")
					@RequestParam(value = "recommend_page", defaultValue = "1") int recommendPage,
			@Parameter(description = "推荐商品每页条数（可选；缺省 20；≤0 回落 20，上限 100；非数字 → 真实 400）", example = "20")
					@RequestParam(value = "recommend_page_size", defaultValue = "20") int recommendPageSize) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(
				ApiResult.ok(
						ruleAdminService.getRuleDetail(
								companyId, id, mainPage, mainPageSize, recommendPage, recommendPageSize)));
	}

	@Activated(routeAlias = "goods.recommend.rules.create")
	@PostMapping(name = "新增商品推荐规则")
	public ResponseEntity<ApiResult<Map<String, Object>>> createRule(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(
				ApiResult.ok(ruleAdminService.saveRule(companyId, mergeInput(request, body), false)));
	}

	@Activated(routeAlias = "goods.recommend.rules.update")
	@PutMapping(name = "更新商品推荐规则")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateRule(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		if (!input.containsKey("id") && StringUtils.hasText(request.getParameter("id"))) {
			input.put("id", request.getParameter("id"));
		}
		return ResponseEntity.ok(ApiResult.ok(ruleAdminService.saveRule(companyId, input, true)));
	}

	@Operation(
			summary = "删除商品推荐规则",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 非 Number → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "路径 id 为原生 long：非数字 → 绑定失败 → 真实 400 plain「参数类型错误: id」。"
							+ "规则不存在/他公司 → ResourceException（多语言文案 goods.recommend.rule_not_found：zh-CN「规则不存在」/ en-US「Rule not found」等，"
							+ "按 Accept-Language/country_code 语种），经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE；控制器局部 handler 仅处理 BadRequest/冲突异常）"
							+ "包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422。"
							+ "@Activated(goods.recommend.rules.delete) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{id}}**（路径规则 ID 原值）。"
							+ "副作用（事务）：DELETE goods_recommend_rule + 主商品关联 + 推荐商品关联（均按 company_id+rule_id）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.recommend.rules.delete",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；错误文案语种；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={id}；规则不存在/他公司（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}（多语言）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsRecommendRuleDeleteSuccessEnvelopeDoc.class,
													GoodsRecommendRuleDeleteBizFailEnvelopeDoc.class,
													GoodsRecommendRuleDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "规则不存在/他公司（包装 422，多语言）",
											value = "{\"data\":{\"message\":\"规则不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.recommend.rules.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（路径 id 绑定失败，标准 ApiResult 无 data）：参数类型错误: id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsRecommendRuleDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-id-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 非 Number → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.recommend.rules.delete")
	@DeleteMapping(value = "/{id}", name = "删除商品推荐规则")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "规则 ID（必填；long；非数字 → 真实 400「参数类型错误: id」；不存在/他公司 → 包装 422「规则不存在」多语言）", example = "1")
					@PathVariable("id") long id) {
		long companyId = readCompanyId(request);
		ruleAdminService.deleteRule(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(Map.of("id", id)));
	}

	@ExceptionHandler(GoodsRecommendMainItemConflictException.class)
	public ResponseEntity<?> handleConflict(GoodsRecommendMainItemConflictException ex) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		data.put("error_code", ex.getErrorCode());
		data.put("status_code", 409);
		data.put("conflicts", ex.getConflicts());
		return ResponseEntity.ok(Map.of("data", data));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		data.put("status_code", statusCode);
		if (ex.getFieldErrors() != null && !ex.getFieldErrors().isEmpty()) {
			data.put("errors", ex.getFieldErrors());
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v instanceof Number n) {
			return n.longValue();
		}
		throw new UnauthorizedException("未登录");
	}

	private Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>();
			request.getParameterMap().forEach((k, v) -> {
				if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
					input.put(k, v[0]);
				}
			});
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}
}
